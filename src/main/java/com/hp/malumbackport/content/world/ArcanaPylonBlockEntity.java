package com.hp.malumbackport.content.world;

import com.hp.malumbackport.registry.ModBlockEntities;
import com.hp.malumbackport.registry.ModBlocks;
import com.sammy.malum.common.block.curiosities.obelisk.ObeliskCoreBlockEntity;
import com.sammy.malum.common.block.curiosities.spirit_altar.IAltarAccelerator;
import com.sammy.malum.common.block.curiosities.spirit_altar.SpiritAltarBlockEntity;
import com.sammy.malum.common.item.spirit.SpiritShardItem;
import com.sammy.malum.core.systems.spirit.MalumSpiritType;
import com.sammy.malum.registry.common.SpiritTypeRegistry;
import com.sammy.malum.visual_effects.SpiritLightSpecs;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import team.lodestar.lodestone.helpers.BlockHelper;
import team.lodestar.lodestone.systems.blockentity.LodestoneBlockEntityInventory;
import team.lodestar.lodestone.systems.multiblock.MultiBlockStructure;

import javax.annotation.Nullable;
import java.util.List;
import java.util.function.Supplier;

/**
 * 奥术塔尖方块实体（对应 1.8.2 ArcanaPylonBlockEntity）：
 * 1. 嵌入奥术精魂时作为精魂祭坛加速器（+0.5x，最多 4 座）；
 * 2. 嵌入风/水/地/火精魂时周期性消耗燃料向周围玩家施加对应元素强化光环。
 */
public class ArcanaPylonBlockEntity extends ObeliskCoreBlockEntity implements IAltarAccelerator {

    public static final Supplier<MultiBlockStructure> STRUCTURE = () -> MultiBlockStructure.of(
            new MultiBlockStructure.StructurePiece(0, 1, 0, ModBlocks.ARCANA_PYLON_COMPONENT.get().defaultBlockState()));

    private static final AltarAcceleratorType ARCANA_PYLON = new AltarAcceleratorType(4, "arcana_pylon");
    private static final Vec3 ITEM_OFFSET = new Vec3(0.5D, 2.25D, 0.5D);
    private static final int WARMUP_DURATION = 20;

    public final LodestoneBlockEntityInventory inventory;
    private MalumSpiritType spirit;
    private int unspentSpiritFuel;
    private int visualEffectStrength;
    private int timer;

    public ArcanaPylonBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.ARCANA_PYLON.get(), STRUCTURE.get(), pos, state);
        this.inventory = new LodestoneBlockEntityInventory(1, 64, stack -> stack.getItem() instanceof SpiritShardItem) {
            @Override
            public void onContentsChanged(int slot) {
                super.onContentsChanged(slot);
                updateSpirit();
                BlockHelper.updateAndNotifyState(level, worldPosition);
            }
        };
    }

    @Override
    protected void saveAdditional(CompoundTag compound) {
        inventory.save(compound);
        if (spirit != null) {
            compound.putString("spirit", spirit.identifier);
        }
        compound.putInt("unspentSpiritFuel", unspentSpiritFuel);
        compound.putInt("visualEffectStrength", visualEffectStrength);
        compound.putInt("timer", timer);
        super.saveAdditional(compound);
    }

    @Override
    public void load(CompoundTag compound) {
        inventory.load(compound);
        spirit = compound.contains("spirit") ? SpiritTypeRegistry.SPIRITS.get(compound.getString("spirit")) : null;
        unspentSpiritFuel = compound.getInt("unspentSpiritFuel");
        visualEffectStrength = compound.getInt("visualEffectStrength");
        timer = compound.getInt("timer");
        super.load(compound);
    }

    @Override
    public AltarAcceleratorType getAcceleratorType() {
        return ARCANA_PYLON;
    }

    @Override
    public float getAcceleration() {
        return 0.5f;
    }

    @Override
    public boolean canAccelerate() {
        return spirit == SpiritTypeRegistry.ARCANE_SPIRIT && (!inventory.isEmpty() || unspentSpiritFuel > 0);
    }

    @OnlyIn(Dist.CLIENT)
    @Override
    public void addParticles(SpiritAltarBlockEntity blockEntity, MalumSpiritType activeSpiritType) {
        if (level != null && spirit != null) {
            SpiritLightSpecs.rotatingLightSpecs(level, getItemPos(), spirit, 0.55f, 2);
        }
    }

    @Override
    public InteractionResult onUse(Player player, InteractionHand hand) {
        if (level == null || level.isClientSide) {
            return InteractionResult.CONSUME;
        }
        ItemStack result = inventory.interact(level, player, hand);
        if (!result.isEmpty() || player.getItemInHand(hand).isEmpty()) {
            updateSpirit();
            BlockHelper.updateAndNotifyState(level, worldPosition);
            return InteractionResult.SUCCESS;
        }
        return InteractionResult.PASS;
    }

    @Override
    public void onBreak(@Nullable Player player) {
        if (level != null && !level.isClientSide) {
            inventory.dumpItems(level, worldPosition);
        }
        super.onBreak(player);
    }

    @Override
    public void tick() {
        super.tick();
        if (level == null) {
            return;
        }
        if (level instanceof ServerLevel serverLevel) {
            if (spirit != null) {
                if (timer <= 0) {
                    triggerElementalAura(serverLevel);
                    timer = 100;
                } else {
                    timer--;
                }
            }
        }
        if (spirit != null) {
            ItemStack stack = inventory.getStackInSlot(0);
            if (stack.getItem() instanceof SpiritShardItem) {
                if (level.isClientSide) {
                    SpiritLightSpecs.rotatingLightSpecs(level, getItemPos(), spirit, 0.55f, 2);
                }
                if (visualEffectStrength < WARMUP_DURATION) {
                    visualEffectStrength++;
                }
            } else if (unspentSpiritFuel <= 0) {
                if (visualEffectStrength > 0) {
                    visualEffectStrength--;
                    if (visualEffectStrength == 0) {
                        spirit = null;
                        BlockHelper.updateAndNotifyState(level, worldPosition);
                    }
                }
            }
        }
    }

    private void updateSpirit() {
        ItemStack stack = inventory.getStackInSlot(0);
        if (stack.getItem() instanceof SpiritShardItem shard) {
            if (spirit != shard.type) {
                unspentSpiritFuel = 0;
            }
            spirit = shard.type;
        } else if (unspentSpiritFuel <= 0) {
            spirit = null;
        }
    }

    private void triggerElementalAura(ServerLevel serverLevel) {
        if (spirit == null || spirit == SpiritTypeRegistry.ARCANE_SPIRIT) {
            return;
        }
        AABB range = new AABB(worldPosition).inflate(8.0D);
        List<Player> players = serverLevel.getEntitiesOfClass(Player.class, range, p -> p.isAlive() && !p.isSpectator());
        if (players.isEmpty()) {
            return;
        }
        boolean applied = false;
        for (Player player : players) {
            if (spirit == SpiritTypeRegistry.AERIAL_SPIRIT) {
                player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 160, 0, true, false, true));
                player.addEffect(new MobEffectInstance(MobEffects.JUMP, 160, 0, true, false, true));
                applied = true;
            } else if (spirit == SpiritTypeRegistry.AQUEOUS_SPIRIT) {
                player.addEffect(new MobEffectInstance(MobEffects.WATER_BREATHING, 160, 0, true, false, true));
                player.addEffect(new MobEffectInstance(MobEffects.DOLPHINS_GRACE, 160, 0, true, false, true));
                applied = true;
            } else if (spirit == SpiritTypeRegistry.EARTHEN_SPIRIT) {
                player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 160, 0, true, false, true));
                player.addEffect(new MobEffectInstance(MobEffects.DIG_SPEED, 160, 0, true, false, true));
                applied = true;
            } else if (spirit == SpiritTypeRegistry.INFERNAL_SPIRIT) {
                player.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 160, 0, true, false, true));
                player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, 160, 0, true, false, true));
                applied = true;
            } else if (spirit == SpiritTypeRegistry.SACRED_SPIRIT) {
                player.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 140, 0, true, false, true));
                applied = true;
            }
        }
        if (applied) {
            spendSpiritFuel(4);
        }
    }

    private void spendSpiritFuel(int fuelPerSpirit) {
        if (unspentSpiritFuel <= 0) {
            ItemStack stack = inventory.getStackInSlot(0);
            if (!stack.isEmpty()) {
                stack.shrink(1);
                unspentSpiritFuel = fuelPerSpirit;
            }
        }
        if (unspentSpiritFuel > 0) {
            unspentSpiritFuel--;
        }
        BlockHelper.updateAndNotifyState(level, worldPosition);
    }

    public MalumSpiritType getSpirit() {
        return spirit;
    }

    public float getGlowDelta() {
        return visualEffectStrength / (float) WARMUP_DURATION;
    }

    public Vec3 getItemPos() {
        return new Vec3(worldPosition.getX() + ITEM_OFFSET.x, worldPosition.getY() + ITEM_OFFSET.y, worldPosition.getZ() + ITEM_OFFSET.z);
    }

    public Vec3 getCentralItemOffset() {
        return ITEM_OFFSET;
    }
}
