package com.hp.malumbackport.content.waveform;

import com.hp.malumbackport.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
import team.lodestar.lodestone.helpers.BlockHelper;

import java.util.Optional;

/**
 * 风洞方块实体：记录所绑定的阵风点火器位置、动态探测前方遮挡长度并扩展渲染包围盒。
 */
public class WindTunnelBlockEntity extends AbstractGustGizmoBlockEntity {

    private BlockPos igniterPos;

    public WindTunnelBlockEntity(BlockEntityType<? extends WindTunnelBlockEntity> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    public WindTunnelBlockEntity(BlockPos pos, BlockState state) {
        this(ModBlockEntities.WIND_TUNNEL.get(), pos, state);
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        if (igniterPos != null) {
            tag.put("igniterPos", NbtUtils.writeBlockPos(igniterPos));
        }
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        if (tag.contains("igniterPos")) {
            igniterPos = NbtUtils.readBlockPos(tag.getCompound("igniterPos"));
        } else {
            igniterPos = null;
        }
    }

    @Override
    public void setInfo(GustGizmoInfo info) {
        getIgniter().ifPresent(g -> g.setInfo(info));
    }

    @Override
    public InboundInfo<? extends OpenStateBlockEntity> resetState() {
        return getIgniter().map(GustIgniterBlockEntity::resetState)
                .orElse(new GustGizmoInfo(1, false));
    }

    @Override
    public boolean canTinker() {
        return getIgniter().isPresent();
    }

    @Override
    public OpenStateBlockEntity getTinkeredBlock() {
        Optional<GustIgniterBlockEntity> optional = getIgniter();
        if (optional.isPresent()) {
            return optional.get();
        }
        return super.getTinkeredBlock();
    }

    @Override
    public void onBreak(@Nullable Player player) {
        if (level == null) {
            return;
        }
        getIgniter().ifPresent(igniter ->
                level.scheduleTick(igniterPos, igniter.getBlockState().getBlock(), 2));
    }

    @Override
    public AABB getRenderBoundingBox() {
        BlockPos pos = getBlockPos();
        Direction facing = getBlockState().getValue(WindTunnelBlock.FACING);
        int length = Math.max(1, getTunnelLength());
        Vec3 offset = new Vec3(facing.getStepX(), facing.getStepY(), facing.getStepZ()).scale(length);
        return new AABB(pos.getX(), pos.getY(), pos.getZ(), pos.getX() + 1, pos.getY() + 1, pos.getZ() + 1)
                .expandTowards(offset);
    }

    public boolean isActive() {
        return WindTunnelBlock.isActive(getBlockState());
    }

    public Optional<GustIgniterBlockEntity> getIgniter() {
        if (igniterPos == null || level == null) {
            return Optional.empty();
        }
        if (level.getBlockEntity(igniterPos) instanceof GustIgniterBlockEntity igniter) {
            return Optional.of(igniter);
        }
        return Optional.empty();
    }

    public boolean canIgnite(GustIgniterBlockEntity igniter) {
        if (igniterPos == null) {
            return true;
        }
        return igniter.getBlockPos().equals(igniterPos);
    }

    public int getTunnelLength() {
        return getIgniter().map(GustIgniterBlockEntity::getTunnelLength).orElse(0);
    }

    public boolean isModified() {
        return getIgniter().map(i -> i.modified).orElse(false);
    }

    public void bind(GustIgniterBlockEntity igniter) {
        igniterPos = igniter.getBlockPos();
        setChanged();
        if (level != null && !level.isClientSide) {
            BlockHelper.updateState(level, worldPosition);
        }
    }

    public void unbind() {
        igniterPos = null;
        setChanged();
        if (level != null && !level.isClientSide) {
            BlockHelper.updateState(level, worldPosition);
        }
    }

    /**
     * 沿风洞朝向向前扫描实心遮挡面，计算允许延伸的最大无遮挡长度。
     */
    public int findLimit(int igniterStrength) {
        if (level == null) {
            return igniterStrength;
        }
        Direction direction = getBlockState().getValue(WindTunnelBlock.FACING);
        BlockPos.MutableBlockPos mutable = new BlockPos.MutableBlockPos();
        BlockPos.MutableBlockPos next = new BlockPos.MutableBlockPos();
        int limiter = 0;
        while (limiter < igniterStrength) {
            mutable.set(getBlockPos()).move(direction, limiter);
            next.set(mutable).move(direction);
            boolean canRender = Block.shouldRenderFace(getBlockState(), level, mutable, direction, next);
            if (!canRender) {
                break;
            }
            limiter++;
        }
        return limiter;
    }
}
