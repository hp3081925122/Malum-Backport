package com.hp.malumbackport.content.item;

import com.google.common.collect.ImmutableMultimap;
import com.hp.malumbackport.content.entity.EntropicFlameBoltEntity;
import com.hp.malumbackport.core.system.StaffChargeBridge;
import com.hp.malumbackport.network.ModNetwork;
import com.hp.malumbackport.network.SpawnBackportParticlePacket;
import com.hp.malumbackport.registry.ModAttributes;
import com.hp.malumbackport.registry.ModDamageTypes;
import com.hp.malumbackport.registry.ModSounds;
import com.sammy.malum.common.capability.MalumLivingEntityDataCapability;
import com.sammy.malum.common.entity.bolt.AbstractBoltProjectileEntity;
import com.sammy.malum.common.entity.nitrate.EthericNitrateEntity;
import com.sammy.malum.common.item.ISpiritAffiliatedItem;
import com.sammy.malum.common.item.curiosities.weapons.staff.AbstractStaffItem;
import com.sammy.malum.core.systems.spirit.MalumSpiritType;
import com.sammy.malum.registry.client.ParticleRegistry;
import com.sammy.malum.registry.common.SpiritTypeRegistry;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Tier;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.living.LivingDamageEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import team.lodestar.lodestone.handlers.RenderHandler;
import team.lodestar.lodestone.helpers.RandomHelper;
import team.lodestar.lodestone.helpers.SoundHelper;
import team.lodestar.lodestone.registry.common.LodestoneAttributeRegistry;
import team.lodestar.lodestone.registry.common.tag.LodestoneDamageTypeTags;
import team.lodestar.lodestone.systems.easing.Easing;
import team.lodestar.lodestone.systems.particle.builder.WorldParticleBuilder;
import team.lodestar.lodestone.systems.particle.data.GenericParticleData;
import team.lodestar.lodestone.systems.particle.data.color.ColorParticleData;
import team.lodestar.lodestone.systems.particle.data.spin.SpinParticleData;
import team.lodestar.lodestone.systems.particle.render_types.LodestoneWorldParticleRenderType;
import team.lodestar.lodestone.systems.particle.world.behaviors.components.DirectionalBehaviorComponent;

import java.util.List;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;

/**
 * 解缚混沌法杖（Unwinding Chaos）：
 * 满蓄力消耗全部备用法杖充能，发射 3 + charges * 2 发熵焰法弹齐射；
 * 造成火焰伤害缩减 40 点充能冷却，击杀着火且可掉落精魂的目标缩减 160 点充能冷却。
 */
public class UnwindingChaosStaffItem extends AbstractStaffItem implements ISpiritAffiliatedItem {

    private static final UUID BASE_CHARGE_CAPACITY_UUID = UUID.fromString("a3e10984-21fd-47b1-a431-912200000001");

    public static final List<MalumSpiritType> SPIRITS = List.of(
            SpiritTypeRegistry.INFERNAL_SPIRIT,
            SpiritTypeRegistry.SACRED_SPIRIT,
            SpiritTypeRegistry.AQUEOUS_SPIRIT,
            SpiritTypeRegistry.EARTHEN_SPIRIT
    );

    public static final ColorParticleData AURIC_COLOR_DATA = EthericNitrateEntity.AURIC_COLOR_DATA;

    public final int chargeCapacityBonus;

    public UnwindingChaosStaffItem(Tier tier, float magicDamage, int chargeDuration, int chargeCapacityBonus, Properties properties) {
        super(tier, 0.0f, chargeDuration, magicDamage, properties);
        this.chargeCapacityBonus = chargeCapacityBonus;
    }

    public static MalumSpiritType getUnwindingChaosSpirit() {
        return SPIRITS.get(ThreadLocalRandom.current().nextInt(SPIRITS.size()));
    }

    @Override
    public ImmutableMultimap.Builder<Attribute, AttributeModifier> createExtraAttributes() {
        ImmutableMultimap.Builder<Attribute, AttributeModifier> builder = super.createExtraAttributes();
        if (chargeCapacityBonus > 0) {
            builder.put(ModAttributes.CHARGE_CAPACITY.get(),
                    new AttributeModifier(BASE_CHARGE_CAPACITY_UUID, "Unwinding chaos charge capacity",
                            chargeCapacityBonus, AttributeModifier.Operation.ADDITION));
        }
        return builder;
    }

    @Override
    public MalumSpiritType getDefiningSpiritType() {
        return getUnwindingChaosSpirit();
    }

    @Override
    public int getCooldownDuration(Level level, LivingEntity livingEntity) {
        return 160;
    }

    @Override
    public int getProjectileCount(Level level, LivingEntity livingEntity, float pct) {
        if (pct >= 1.0f) {
            int consumed = livingEntity instanceof Player player ? StaffChargeBridge.consumeAllStaffCharges(player) : 0;
            return 3 + consumed * 2;
        }
        return 0;
    }

    @Override
    public void fireProjectile(LivingEntity player, ItemStack stack, Level level, InteractionHand hand, float chargePercentage, int count) {
        int ceil = Mth.ceil(count / 2.0f);
        int spawnDelay = 1 + ceil * 2;
        ceil = ceil % 7;
        float spread = count > 0 ? ceil * 0.1f * (count % 2L == 0 ? 1 : -1) : 0.0f;
        float pitchOffset = count > 4 ? 2.0f + (2.0f - ceil * 1.5f) : 0.5f;
        float velocity = 3.0f;
        float magic = (float) player.getAttributes().getValue(LodestoneAttributeRegistry.MAGIC_DAMAGE.get());
        Vec3 pos = getProjectileSpawnPos(player, hand, 0.5f, 0.5f);
        EntropicFlameBoltEntity entity = new EntropicFlameBoltEntity(level, pos.x, pos.y, pos.z);
        entity.setData(player, magic, spawnDelay);
        entity.setItem(stack.copy());
        entity.shootFromRotation(player, player.getXRot(), player.getYRot(), -pitchOffset, velocity, 0.0f);

        Vec3 projectileDirection = entity.getDeltaMovement();
        float yRot = (float) (Mth.atan2(projectileDirection.x, projectileDirection.z) * (180.0D / Math.PI));
        float yaw = (float) Math.toRadians(yRot);
        Vec3 left = new Vec3(-Math.cos(yaw), 0.0D, Math.sin(yaw));
        entity.setDeltaMovement(entity.getDeltaMovement().add(left.scale(spread)));
        level.addFreshEntity(entity);
    }

    @Override
    public void hurtEvent(LivingHurtEvent event, LivingEntity attacker, LivingEntity target, ItemStack stack) {
        super.hurtEvent(event, attacker, target, stack);
        if (!(attacker.level() instanceof ServerLevel serverLevel)) {
            return;
        }
        DamageSource source = event.getSource();
        boolean canTriggerMagic = source.is(LodestoneDamageTypeTags.CAN_TRIGGER_MAGIC);
        if (canTriggerMagic || source.is(ModDamageTypes.INVERTED_HEART_PROPAGATION)) {
            target.setSecondsOnFire(5);
        }
        if (canTriggerMagic && !(source.getDirectEntity() instanceof AbstractBoltProjectileEntity)) {
            float pitch = RandomHelper.randomBetween(serverLevel.getRandom(), 0.75f, 2.0f);
            SoundHelper.playSound(attacker, ModSounds.UNWINDING_CHAOS_FIRE.get(), 2.0f, pitch);
        }
    }

    @Override
    public void killEvent(LivingEntity attacker, LivingEntity target, ItemStack stack) {
        if (attacker.level() instanceof ServerLevel serverLevel) {
            onFireKillEntity(serverLevel, attacker, target);
        }
    }

    /**
     * 在主事件总线注册火焰伤害与着火目标击杀的法杖冷却缩减监听。
     */
    public static void registerEvents() {
        MinecraftForge.EVENT_BUS.addListener(UnwindingChaosStaffItem::onLivingDamage);
        MinecraftForge.EVENT_BUS.addListener(UnwindingChaosStaffItem::onLivingDeath);
    }

    private static void onLivingDamage(LivingDamageEvent event) {
        LivingEntity target = event.getEntity();
        if (!(target.level() instanceof ServerLevel serverLevel) || event.getAmount() <= 0.0f) {
            return;
        }
        DamageSource source = event.getSource();
        if (source.getEntity() instanceof LivingEntity attacker && isHoldingUnwindingChaos(attacker)) {
            if (source.is(DamageTypeTags.IS_FIRE)) {
                addStaffCharges(serverLevel, attacker, target, 40);
            }
            if (source.is(ModDamageTypes.INVERTED_HEART_PROPAGATION)) {
                target.setSecondsOnFire(5);
            }
        }
    }

    private static void onLivingDeath(LivingDeathEvent event) {
        LivingEntity target = event.getEntity();
        if (!(target.level() instanceof ServerLevel serverLevel)) {
            return;
        }
        if (event.getSource().getEntity() instanceof LivingEntity attacker && isHoldingUnwindingChaos(attacker)) {
            onFireKillEntity(serverLevel, attacker, target);
        }
    }

    public static void onFireKillEntity(ServerLevel serverLevel, LivingEntity attacker, LivingEntity target) {
        if (!target.isOnFire()) {
            return;
        }
        boolean soulless = MalumLivingEntityDataCapability.getCapability(target).soulData.soulless;
        if (soulless) {
            return;
        }
        addStaffCharges(serverLevel, attacker, target, 160);
    }

    public static boolean isHoldingUnwindingChaos(LivingEntity entity) {
        return entity.getMainHandItem().getItem() instanceof UnwindingChaosStaffItem
                || entity.getOffhandItem().getItem() instanceof UnwindingChaosStaffItem;
    }

    public static void addStaffCharges(ServerLevel serverLevel, LivingEntity attacker, LivingEntity target, int chargeBonus) {
        if (attacker instanceof Player player) {
            StaffChargeBridge.reduceChargeCooldown(player, chargeBonus);
        }
        float pitch = RandomHelper.randomBetween(attacker.getRandom(), 0.75f, 1.25f);
        SoundHelper.playSound(target, ModSounds.UNWINDING_CHAOS_CHARGE.get(), attacker.getSoundSource(), 1.5f, pitch);
        CompoundTag extra = new CompoundTag();
        extra.putInt("attackerId", attacker.getId());
        extra.putString("spirit", getUnwindingChaosSpirit().identifier);
        ModNetwork.sendToNear(serverLevel, target.getX(), target.getY() + target.getBbHeight() * 0.5D, target.getZ(), 48.0D,
                new SpawnBackportParticlePacket(SpawnBackportParticlePacket.EffectId.UNWINDING_CHAOS_CHARGE,
                        target.getX(), target.getY() + target.getBbHeight() * 0.5D, target.getZ(), extra));
    }

    @OnlyIn(Dist.CLIENT)
    @Override
    public void spawnChargeParticles(Level level, LivingEntity livingEntity, Vec3 pos, ItemStack stack, float pct) {
        Vec3 look = livingEntity.getLookAngle().normalize();
        WorldParticleBuilder builder = WorldParticleBuilder.create(ParticleRegistry.HEXAGON, new DirectionalBehaviorComponent(look))
                .setTransparencyData(GenericParticleData.create(0.7f * pct, 0.0f).setEasing(Easing.SINE_IN_OUT, Easing.SINE_IN).build())
                .setScaleData(GenericParticleData.create(0.3f * pct, 0.0f).setEasing(Easing.SINE_IN_OUT).build())
                .setMotion(look.scale(0.2f * pct))
                .setRenderTarget(RenderHandler.LATE_DELAYED_RENDER)
                .enableForcedSpawn()
                .setLifetime(4)
                .enableNoClip();
        for (int i = 0; i < 2; i++) {
            var spin = SpinParticleData.create(0.05f, 0.1f);
            long delta = (i == 1 ? 1L : -1L) * (level.getGameTime() + i * 5L);
            float offset = 0.4f * Mth.sin((delta / 8.0f) % 6.28f);
            MalumSpiritType spirit = i == 0 ? SpiritTypeRegistry.AQUEOUS_SPIRIT : SpiritTypeRegistry.INFERNAL_SPIRIT;
            builder.setColorData(spirit.createColorData().build())
                    .setLifeDelay(i == 0 ? 2 : 4)
                    .setSpinData(spin.setSpinOffset(i * 1.57f + offset).build())
                    .setRenderType(LodestoneWorldParticleRenderType.ADDITIVE)
                    .spawn(level, pos.x, pos.y, pos.z)
                    .setRenderType(LodestoneWorldParticleRenderType.LUMITRANSPARENT)
                    .spawn(level, pos.x, pos.y, pos.z);
        }
    }
}
