package com.hp.malumbackport.content.item;

import com.hp.malumbackport.content.entity.LocalizedMaelstromEntity;
import com.hp.malumbackport.registry.ModDamageTypes;
import com.hp.malumbackport.registry.ModItems;
import com.sammy.malum.common.entity.scythe.AbstractScytheProjectileEntity;
import com.sammy.malum.common.entity.scythe.ScytheBoomerangEntity;
import com.sammy.malum.common.item.IMalumEventResponderItem;
import com.sammy.malum.common.item.curiosities.curios.MalumCurioItem;
import com.sammy.malum.registry.common.DamageTypeRegistry;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.AABB;
import team.lodestar.lodestone.helpers.CurioHelper;
import team.lodestar.lodestone.helpers.DamageTypeHelper;

import java.lang.reflect.Field;
import java.util.function.Consumer;

/**
 * 呼啸旋涡之戒（Ring of the Howling Maelstrom）：
 * 回旋镰刀命中或飞行停留时生成局部旋涡，每 5 tick 对周围 2 格内目标造成 20% 物理与魔法伤害并减速 0.7 倍。
 */
public class CurioHowlingMaelstromRing extends MalumCurioItem implements IMalumEventResponderItem {

    private static Field cachedDamageField;
    private static Field cachedMagicDamageField;

    public CurioHowlingMaelstromRing(Properties builder) {
        super(builder, MalumTrinketType.METALLIC);
    }

    @Override
    public void addExtraTooltipLines(Consumer<Component> consumer) {
        consumer.accept(Component.translatable("malum_backport.gui.curio.positive",
                Component.translatable("malum_backport.gui.curio.effect.rebound_maelstrom")).withStyle(ChatFormatting.BLUE));
        consumer.accept(Component.translatable("malum_backport.gui.curio.negative",
                Component.translatable("malum_backport.gui.curio.effect.longer_rebound_cooldown")).withStyle(ChatFormatting.RED));
    }

    public static boolean hasHowlingMaelstrom(LivingEntity entity) {
        return entity != null && CurioHelper.hasCurioEquipped(entity, ModItems.RING_OF_THE_HOWLING_MAELSTROM.get());
    }

    /**
     * 供 ScytheBoomerangEntityMixin 在狭刃回旋镰刀击中目标时生成局部旋涡实体。
     */
    public static void trySpawnMaelstrom(ScytheBoomerangEntity boomerang, Entity target) {
        if (boomerang.level().isClientSide || target == null) {
            return;
        }
        if (!(boomerang.getOwner() instanceof LivingEntity owner) || !hasHowlingMaelstrom(owner)) {
            return;
        }
        if (boomerang.returnTimer <= 0) {
            return;
        }
        float physicalDamage = getScytheDamage(boomerang);
        float magicDamage = getScytheMagicDamage(boomerang);
        LocalizedMaelstromEntity maelstrom = new LocalizedMaelstromEntity(
                boomerang.level(),
                target.getX(),
                target.getY() + target.getBbHeight() * 0.75D,
                target.getZ()
        );
        maelstrom.setData(owner, physicalDamage, magicDamage, 0, 40);
        maelstrom.setItem(boomerang.getItem().copy());
        boomerang.level().addFreshEntity(maelstrom);
    }

    /**
     * 供 ScytheBoomerangEntityMixin 在常规回旋镰刀飞行/停留期间直接触发周围旋涡伤害。
     */
    public static void tickBoomerangMaelstrom(ScytheBoomerangEntity boomerang) {
        if (boomerang.level() instanceof ServerLevel serverLevel
                && boomerang.getOwner() instanceof LivingEntity owner
                && hasHowlingMaelstrom(owner)
                && !boomerang.isEnhanced()) {
            handleMaelstrom(serverLevel, owner, boomerang);
        }
    }

    /**
     * 每 5 tick 对周围 inflate(2) 范围内敌人造成 20% 物理 + 20% 魔法伤害并减速 0.7 倍。
     */
    public static void handleMaelstrom(ServerLevel serverLevel, LivingEntity scytheOwner, AbstractScytheProjectileEntity entity) {
        if (serverLevel.getGameTime() % 5L != 0L) {
            return;
        }
        boolean dealtDamage = false;
        AABB aabb = entity.getBoundingBox().inflate(2.0D);
        float physicalDamage = getScytheDamage(entity) * 0.2f;
        float magicDamage = getScytheMagicDamage(entity) * 0.2f;
        for (Entity target : serverLevel.getEntities(entity, aabb, t -> maelstromCanHitEntity(scytheOwner, t))) {
            DamageSource damageSource = ModDamageTypes.create(serverLevel, ModDamageTypes.SCYTHE_MAELSTROM, entity, scytheOwner);
            target.invulnerableTime = 0;
            boolean success = target.hurt(damageSource, physicalDamage);
            if (success && target instanceof LivingEntity livingEntity) {
                if (magicDamage > 0.0f && !livingEntity.isDeadOrDying()) {
                    livingEntity.invulnerableTime = 0;
                    livingEntity.hurt(DamageTypeHelper.create(serverLevel, DamageTypeRegistry.VOODOO, entity, scytheOwner), magicDamage);
                }
                dealtDamage = true;
            }
        }
        if (dealtDamage) {
            entity.returnTimer += 1;
            entity.setDeltaMovement(entity.getDeltaMovement().scale(0.7f));
        }
    }

    protected static boolean maelstromCanHitEntity(LivingEntity scytheOwner, Entity target) {
        if (!target.isPickable() || target.isSpectator()) {
            return false;
        }
        return target != scytheOwner && !scytheOwner.isPassengerOfSameVehicle(target);
    }

    private static float getScytheDamage(AbstractScytheProjectileEntity entity) {
        if (entity instanceof LocalizedMaelstromEntity maelstrom) {
            return maelstrom.getScytheDamage();
        }
        return readFloatField(entity, true);
    }

    private static float getScytheMagicDamage(AbstractScytheProjectileEntity entity) {
        if (entity instanceof LocalizedMaelstromEntity maelstrom) {
            return maelstrom.getScytheMagicDamage();
        }
        return readFloatField(entity, false);
    }

    private static float readFloatField(AbstractScytheProjectileEntity entity, boolean isPhysical) {
        try {
            if (isPhysical) {
                if (cachedDamageField == null) {
                    cachedDamageField = AbstractScytheProjectileEntity.class.getDeclaredField("damage");
                    cachedDamageField.setAccessible(true);
                }
                return cachedDamageField.getFloat(entity);
            } else {
                if (cachedMagicDamageField == null) {
                    cachedMagicDamageField = AbstractScytheProjectileEntity.class.getDeclaredField("magicDamage");
                    cachedMagicDamageField.setAccessible(true);
                }
                return cachedMagicDamageField.getFloat(entity);
            }
        } catch (ReflectiveOperationException ignored) {
            return 0.0f;
        }
    }
}
