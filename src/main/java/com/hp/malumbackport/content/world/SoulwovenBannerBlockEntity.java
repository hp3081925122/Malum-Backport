package com.hp.malumbackport.content.world;

import com.hp.malumbackport.network.ModNetwork;
import com.hp.malumbackport.network.SpawnBackportParticlePacket;
import com.hp.malumbackport.network.SpawnBackportParticlePacket.EffectId;
import com.sammy.malum.common.item.spirit.SpiritShardItem;
import com.sammy.malum.common.item.spirit.UmbralSpiritShardItem;
import com.sammy.malum.core.systems.spirit.MalumSpiritType;
import com.sammy.malum.registry.common.SoundRegistry;
import com.sammy.malum.registry.common.SpiritTypeRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.common.ToolActions;
import team.lodestar.lodestone.helpers.BlockHelper;
import team.lodestar.lodestone.systems.blockentity.LodestoneBlockEntity;

import javax.annotation.Nullable;
import java.util.Objects;
import java.util.function.Supplier;

/**
 * 灵魂织锦旗帜方块实体：
 * 存储旗帜纹样（pattern）、附魔精魂（spirit，可空）与强化发光标记（intense），
 * 支持右键精魂碎片赋予/升级发光、手持剪刀清除发光并同步至客户端。
 */
public class SoulwovenBannerBlockEntity extends LodestoneBlockEntity {

    private static final String NBT_SPIRIT = "spirit";
    private static final String NBT_INTENSE = "intense";

    /** 供主线程注册阶段绑定的 BlockEntityType 提供器，也支持直接使用三参构造器。 */
    private static Supplier<BlockEntityType<SoulwovenBannerBlockEntity>> blockEntityTypeSupplier;

    public SoulwovenBannerPattern pattern = SoulwovenBannerPattern.DEFAULT;
    @Nullable
    public MalumSpiritType spirit;
    public boolean intense;

    public SoulwovenBannerBlockEntity(BlockEntityType<? extends SoulwovenBannerBlockEntity> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    public SoulwovenBannerBlockEntity(BlockPos pos, BlockState state) {
        this(requireBlockEntityType(), pos, state);
    }

    /**
     * 绑定主线程注册表中的 SOULWOVEN_BANNER 方块实体类型。
     */
    public static void setBlockEntityType(Supplier<BlockEntityType<SoulwovenBannerBlockEntity>> supplier) {
        blockEntityTypeSupplier = supplier;
    }

    private static BlockEntityType<SoulwovenBannerBlockEntity> requireBlockEntityType() {
        return Objects.requireNonNull(
                blockEntityTypeSupplier,
                "SoulwovenBannerBlockEntity type supplier has not been bound"
        ).get();
    }

    /**
     * 设置旗帜纹样并同步到客户端。
     */
    public void setPattern(@Nullable SoulwovenBannerPattern newPattern) {
        this.pattern = newPattern != null ? newPattern : SoulwovenBannerPattern.DEFAULT;
        setChanged();
        if (level != null && !level.isClientSide) {
            BlockHelper.updateAndNotifyState(level, worldPosition);
        }
    }

    @Override
    public InteractionResult onUse(Player player, InteractionHand hand) {
        ItemStack heldStack = player.getItemInHand(hand);

        if (heldStack.getItem() instanceof SpiritShardItem shardItem) {
            if (isUmbralSpirit(shardItem)) {
                return super.onUse(player, hand);
            }
            if (spirit != null && spirit == shardItem.type && intense) {
                return super.onUse(player, hand);
            }
            if (level instanceof ServerLevel serverLevel) {
                if (!player.isCreative()) {
                    heldStack.shrink(1);
                }
                setSpirit(serverLevel, shardItem.type);
            }
            player.swing(hand, true);
            return InteractionResult.sidedSuccess(level != null && level.isClientSide);
        }

        if (heldStack.canPerformAction(ToolActions.SHEARS_DISARM)) {
            if (spirit != null) {
                if (level instanceof ServerLevel serverLevel) {
                    setSpirit(serverLevel, null);
                }
                player.swing(hand, true);
                return InteractionResult.sidedSuccess(level != null && level.isClientSide);
            }
        }

        return super.onUse(player, hand);
    }

    private static boolean isUmbralSpirit(SpiritShardItem shardItem) {
        return shardItem instanceof UmbralSpiritShardItem
                || shardItem.type == SpiritTypeRegistry.UMBRAL_SPIRIT;
    }

    /**
     * 赋予、升级或清除旗帜上的精魂辉光，并派发粒子特效与音效。
     */
    public void setSpirit(ServerLevel serverLevel, @Nullable MalumSpiritType newSpirit) {
        MalumSpiritType particleSpirit = newSpirit != null ? newSpirit : this.spirit;
        EffectId effectId = newSpirit != null ? EffectId.BANNER_APPLY_GLOW : EffectId.BANNER_REMOVE_GLOW;

        CompoundTag extra = new CompoundTag();
        if (particleSpirit != null) {
            extra.putString(NBT_SPIRIT, particleSpirit.identifier);
        }
        ModNetwork.sendToNear(serverLevel, worldPosition, 64.0D, new SpawnBackportParticlePacket(
                effectId,
                worldPosition.getX() + 0.5D,
                worldPosition.getY() + 0.5D,
                worldPosition.getZ() + 0.5D,
                extra
        ));

        this.intense = newSpirit != null && this.spirit == newSpirit;
        this.spirit = newSpirit;

        serverLevel.playSound(
                null,
                worldPosition,
                SoundRegistry.TOTEM_ENGRAVE.get(),
                SoundSource.BLOCKS,
                1.0f,
                Mth.nextFloat(serverLevel.random, 0.9f, 1.1f)
        );
        serverLevel.playSound(
                null,
                worldPosition,
                SoundEvents.SHEEP_SHEAR,
                SoundSource.BLOCKS,
                1.0f,
                Mth.nextFloat(serverLevel.random, 0.9f, 1.1f)
        );

        setChanged();
        BlockHelper.updateAndNotifyState(serverLevel, worldPosition);
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        if (spirit != null) {
            tag.putString(NBT_SPIRIT, spirit.identifier);
        }
        tag.putBoolean(NBT_INTENSE, intense);
        pattern.saveToTag(tag);
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        if (tag.contains(NBT_SPIRIT, Tag.TAG_STRING)) {
            this.spirit = SpiritTypeRegistry.SPIRITS.get(tag.getString(NBT_SPIRIT));
        } else {
            this.spirit = null;
        }
        this.intense = tag.getBoolean(NBT_INTENSE);
        this.pattern = SoulwovenBannerPattern.loadFromTag(tag);
    }

    @Override
    public AABB getRenderBoundingBox() {
        return new AABB(
                worldPosition.getX(),
                worldPosition.getY() - 1,
                worldPosition.getZ(),
                worldPosition.getX() + 1,
                worldPosition.getY() + 1,
                worldPosition.getZ() + 1
        );
    }
}
