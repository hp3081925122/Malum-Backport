package com.hp.malumbackport.client.vfx;

import com.hp.malumbackport.network.SpawnBackportParticlePacket;
import com.sammy.malum.core.systems.spirit.MalumSpiritType;
import com.sammy.malum.registry.client.ParticleRegistry;
import com.sammy.malum.registry.common.SpiritTypeRegistry;
import com.sammy.malum.visual_effects.SpiritLightSpecs;
import net.minecraft.client.Minecraft;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import team.lodestar.lodestone.registry.common.particle.LodestoneParticleRegistry;
import team.lodestar.lodestone.systems.easing.Easing;
import team.lodestar.lodestone.systems.particle.builder.WorldParticleBuilder;
import team.lodestar.lodestone.systems.particle.data.GenericParticleData;
import team.lodestar.lodestone.systems.particle.data.color.ColorParticleData;
import team.lodestar.lodestone.systems.particle.data.spin.SpinParticleData;
import team.lodestar.lodestone.systems.particle.render_types.LodestoneWorldParticleRenderType;
import team.lodestar.lodestone.systems.particle.world.options.WorldParticleOptions;

import java.awt.Color;

/**
 * 附属客户端粒子与视觉特效总分发器（全部基于 Lodestone 1.6.4 与 Malum 1.6.7 粒子管线构建）。
 */
public class BackportVfxHandler {

    private static final Color GOLD_BRIGHT = new Color(255, 224, 102);
    private static final Color GOLD_DEEP = new Color(214, 128, 32);
    private static final Color CRIMSON = new Color(220, 38, 68);
    private static final Color CRIMSON_DARK = new Color(110, 12, 34);
    private static final Color ELDRITCH_LIGHT = new Color(215, 92, 255);
    private static final Color ELDRITCH_DARK = new Color(70, 22, 168);
    private static final Color CHAOS_FLAME = new Color(255, 138, 42);
    private static final Color CHAOS_VOID = new Color(162, 30, 198);
    private static final Color WIND_CYAN = new Color(175, 250, 245);
    private static final Color WIND_PALE = new Color(105, 196, 225);

    public static void handlePacket(SpawnBackportParticlePacket packet) {
        Minecraft mc = Minecraft.getInstance();
        Level level = mc.level;
        if (level == null) {
            return;
        }
        Vec3 pos = new Vec3(packet.x, packet.y, packet.z);
        CompoundTag extra = packet.extra;
        switch (packet.effectId) {
            case BRAZIER_START -> spawnBrazierStart(level, pos, extra.getBoolean("unbinding"));
            case BRAZIER_SACRIFICE -> spawnBrazierSacrifice(level, pos, extra);
            case BRAZIER_END -> spawnBrazierEnd(level, pos, extra.getBoolean("unbinding"));
            case BERSERKER_IMPACT -> spawnRadialSpiritImpact(level, pos, SpiritTypeRegistry.WICKED_SPIRIT, CRIMSON, 18, 0.28f);
            case WARLOCK_IMPACT -> spawnRadialSpiritImpact(level, pos, SpiritTypeRegistry.ELDRITCH_SPIRIT, ELDRITCH_LIGHT, 20, 0.32f);
            case COMBUSTION_BURN -> spawnCombustionBurst(level, pos);
            case HIGH_PRIEST_PENANCE -> spawnRadialSpiritImpact(level, pos, SpiritTypeRegistry.AQUEOUS_SPIRIT, new Color(90, 185, 255), 16, 0.22f);
            case INVERTED_HEART_IMPACT -> spawnInvertedHeartImpact(level, pos);
            case HEALING_BEAM -> spawnHealingBeam(level, pos, extra);
            case PATIENCE_REPAID -> spawnPatienceRepaid(level, pos);
            case PROSPECTORS_STREAK_BURN -> spawnAvariceBurst(level, pos, 16);
            case WYRD_RECONSTRUCTION_REVIVE -> spawnWyrdRevive(level, pos);
            case SCYTHE_SLASH -> spawnSlashArc(level, pos, extra, ELDRITCH_LIGHT, ELDRITCH_DARK);
            case SUNDERING_ANCHOR_SLASH -> spawnSlashArc(level, pos, extra, new Color(245, 86, 128), new Color(96, 18, 122));
            case SUNDERING_ANCHOR_SWEEP -> spawnAnchorSweep(level, pos);
            case UNWINDING_CHAOS_CHARGE -> spawnChaosCharge(level, pos);
            case ENTROPIC_BOLT_IMPACT -> spawnEntropicImpact(level, pos);
            case AVARICE_FORTUNE -> spawnAvariceBurst(level, pos, 12);
            case WIND_BURST -> spawnWindBurst(level, pos, extra.contains("radius") ? extra.getFloat("radius") : 3.0f);
            case SPIRIT_DIODE_OPEN -> spawnDiodeToggle(level, pos, true);
            case SPIRIT_DIODE_CLOSE -> spawnDiodeToggle(level, pos, false);
            case WIND_TRAIL -> spawnWindTrail(level, pos, extra);
            case BANNER_APPLY_GLOW -> spawnBannerGlow(level, pos, extra, true);
            case BANNER_REMOVE_GLOW -> spawnBannerGlow(level, pos, extra, false);
            case SCARSTONE_FORMS -> spawnRadialSpiritImpact(level, pos, SpiritTypeRegistry.ELDRITCH_SPIRIT, new Color(138, 124, 165), 18, 0.16f);
            case SUSPICIOUS_DEVICE_PRIMER -> spawnSuspiciousPrimer(level, pos);
        }
    }

    /** 魂缚火盆待机/运行时的环境粒子，供客户端 BlockEntity tick 调用。 */
    public static void spawnPassiveBrazierParticles(Level level, Vec3 center, boolean active, boolean unbinding, MalumSpiritType spirit) {
        RandomSource rand = level.random;
        Color c1 = unbinding ? ELDRITCH_LIGHT : (spirit != null ? spirit.getPrimaryColor() : GOLD_BRIGHT);
        Color c2 = unbinding ? CRIMSON_DARK : (spirit != null ? spirit.getSecondaryColor() : GOLD_DEEP);
        if (active || rand.nextFloat() < 0.35f) {
            double angle = rand.nextDouble() * Math.PI * 2.0D;
            double radius = active ? 0.35D + rand.nextDouble() * 0.25D : 0.22D;
            Vec3 p = center.add(Math.cos(angle) * radius, 0.85D + rand.nextDouble() * 0.2D, Math.sin(angle) * radius);
            WorldParticleBuilder.create(LodestoneParticleRegistry.WISP_PARTICLE)
                    .setScaleData(GenericParticleData.create(active ? 0.24f : 0.14f, 0.0f).setEasing(Easing.SINE_OUT).build())
                    .setTransparencyData(GenericParticleData.create(0.75f, 0.0f).build())
                    .setColorData(ColorParticleData.create(c1, c2).setEasing(Easing.CIRC_OUT).build())
                    .setSpinData(SpinParticleData.createRandomDirection(rand, 0.08f).build())
                    .setLifetime(active ? 26 : 18)
                    .setMotion(0.0D, active ? 0.055D : 0.02D, 0.0D)
                    .enableNoClip()
                    .spawn(level, p.x, p.y, p.z);
        }
        if (active && level.getGameTime() % 3L == 0L) {
            SpiritLightSpecs.rotatingLightSpecs(level, center.add(0, 1.35D, 0),
                    spirit != null ? spirit : SpiritTypeRegistry.ARCANE_SPIRIT, 0.65f, 2);
        }
    }

    /** 贪欲标记掉落物的金色微光环境粒子。 */
    public static void spawnAvariceItemParticle(Level level, Vec3 pos) {
        RandomSource rand = level.random;
        if (rand.nextFloat() > 0.35f) {
            return;
        }
        WorldParticleBuilder.create(ParticleRegistry.LIGHT_SPEC_SMALL)
                .setScaleData(GenericParticleData.create(0.12f, 0.0f).build())
                .setTransparencyData(GenericParticleData.create(0.85f, 0.0f).build())
                .setColorData(ColorParticleData.create(GOLD_BRIGHT, GOLD_DEEP).build())
                .setLifetime(14)
                .setRandomOffset(0.2D, 0.2D, 0.2D)
                .setMotion(0.0D, 0.025D, 0.0D)
                .enableNoClip()
                .spawn(level, pos.x, pos.y + 0.2D, pos.z);
    }

    private static void spawnBrazierStart(Level level, Vec3 pos, boolean unbinding) {
        Color c1 = unbinding ? ELDRITCH_LIGHT : GOLD_BRIGHT;
        Color c2 = unbinding ? CRIMSON : GOLD_DEEP;
        RandomSource rand = level.random;
        for (int i = 0; i < 24; i++) {
            double angle = (Math.PI * 2.0D * i) / 24.0D;
            double speed = 0.08D + rand.nextDouble() * 0.06D;
            WorldParticleBuilder.create(LodestoneParticleRegistry.STAR_PARTICLE)
                    .setScaleData(GenericParticleData.create(0.32f, 0.0f).setEasing(Easing.QUAD_OUT).build())
                    .setTransparencyData(GenericParticleData.create(0.9f, 0.0f).build())
                    .setColorData(ColorParticleData.create(c1, c2).build())
                    .setSpinData(SpinParticleData.create(0.15f).build())
                    .setLifetime(26)
                    .setMotion(Math.cos(angle) * speed, 0.06D + rand.nextDouble() * 0.05D, Math.sin(angle) * speed)
                    .enableNoClip()
                    .spawn(level, pos.x, pos.y + 1.0D, pos.z);
        }
    }

    private static void spawnBrazierSacrifice(Level level, Vec3 brazierPos, CompoundTag extra) {
        Vec3 targetPos = new Vec3(
                extra.contains("tx") ? extra.getDouble("tx") : brazierPos.x,
                extra.contains("ty") ? extra.getDouble("ty") : brazierPos.y + 1.0D,
                extra.contains("tz") ? extra.getDouble("tz") : brazierPos.z
        );
        for (int i = 0; i <= 16; i++) {
            float t = i / 16.0f;
            Vec3 p = targetPos.lerp(brazierPos.add(0, 1.3D, 0), t);
            WorldParticleBuilder.create(LodestoneParticleRegistry.WISP_PARTICLE)
                    .setScaleData(GenericParticleData.create(0.25f, 0.0f).build())
                    .setTransparencyData(GenericParticleData.create(0.9f, 0.0f).build())
                    .setColorData(ColorParticleData.create(CRIMSON, CRIMSON_DARK).build())
                    .setLifetime(18 + i)
                    .setRandomOffset(0.1D, 0.1D, 0.1D)
                    .enableNoClip()
                    .spawn(level, p.x, p.y, p.z);
        }
    }

    private static void spawnBrazierEnd(Level level, Vec3 pos, boolean unbinding) {
        Color c1 = unbinding ? ELDRITCH_LIGHT : new Color(255, 240, 165);
        Color c2 = unbinding ? CRIMSON_DARK : new Color(235, 118, 45);
        RandomSource rand = level.random;
        for (int i = 0; i < 36; i++) {
            double theta = rand.nextDouble() * Math.PI * 2.0D;
            double phi = (rand.nextDouble() - 0.3D) * Math.PI;
            double speed = 0.14D + rand.nextDouble() * 0.14D;
            WorldParticleBuilder.create(LodestoneParticleRegistry.SPARK_PARTICLE)
                    .setScaleData(GenericParticleData.create(0.36f, 0.0f).setEasing(Easing.EXPO_OUT).build())
                    .setTransparencyData(GenericParticleData.create(1.0f, 0.0f).build())
                    .setColorData(ColorParticleData.create(c1, c2).build())
                    .setLifetime(28)
                    .setMotion(Math.cos(theta) * Math.cos(phi) * speed,
                            Math.sin(phi) * speed + 0.05D,
                            Math.sin(theta) * Math.cos(phi) * speed)
                    .enableNoClip()
                    .spawn(level, pos.x, pos.y + 1.5D, pos.z);
        }
    }

    private static void spawnRadialSpiritImpact(Level level, Vec3 pos, MalumSpiritType spirit, Color accent, int count, float speed) {
        RandomSource rand = level.random;
        Color primary = spirit != null ? spirit.getPrimaryColor() : accent;
        for (int i = 0; i < count; i++) {
            double angle = (Math.PI * 2.0D * i) / count + rand.nextDouble() * 0.2D;
            double vy = (rand.nextDouble() - 0.3D) * speed;
            WorldParticleBuilder.create(LodestoneParticleRegistry.SPARK_PARTICLE)
                    .setScaleData(GenericParticleData.create(0.28f, 0.0f).setEasing(Easing.QUAD_OUT).build())
                    .setTransparencyData(GenericParticleData.create(0.95f, 0.0f).build())
                    .setColorData(ColorParticleData.create(primary, accent).build())
                    .setLifetime(16 + rand.nextInt(10))
                    .setMotion(Math.cos(angle) * speed, vy, Math.sin(angle) * speed)
                    .enableNoClip()
                    .spawn(level, pos.x, pos.y, pos.z);
        }
    }

    private static void spawnCombustionBurst(Level level, Vec3 pos) {
        spawnRadialSpiritImpact(level, pos, SpiritTypeRegistry.INFERNAL_SPIRIT, new Color(255, 76, 20), 22, 0.25f);
    }

    private static void spawnInvertedHeartImpact(Level level, Vec3 pos) {
        spawnRadialSpiritImpact(level, pos, SpiritTypeRegistry.ELDRITCH_SPIRIT, CRIMSON, 20, 0.26f);
    }

    private static void spawnHealingBeam(Level level, Vec3 start, CompoundTag extra) {
        Vec3 end = new Vec3(
                extra.contains("tx") ? extra.getDouble("tx") : start.x,
                extra.contains("ty") ? extra.getDouble("ty") : start.y + 1.0D,
                extra.contains("tz") ? extra.getDouble("tz") : start.z
        );
        Color sacred1 = SpiritTypeRegistry.SACRED_SPIRIT.getPrimaryColor();
        Color sacred2 = SpiritTypeRegistry.SACRED_SPIRIT.getSecondaryColor();
        int steps = Math.max(8, (int) (start.distanceTo(end) * 4.0D));
        for (int i = 0; i <= steps; i++) {
            float t = (float) i / steps;
            Vec3 p = start.lerp(end, t);
            WorldParticleBuilder.create(LodestoneParticleRegistry.WISP_PARTICLE)
                    .setScaleData(GenericParticleData.create(0.22f, 0.0f).build())
                    .setTransparencyData(GenericParticleData.create(0.85f, 0.0f).build())
                    .setColorData(ColorParticleData.create(sacred1, sacred2).build())
                    .setLifetime(15)
                    .setRandomOffset(0.06D, 0.06D, 0.06D)
                    .enableNoClip()
                    .spawn(level, p.x, p.y, p.z);
        }
    }

    private static void spawnPatienceRepaid(Level level, Vec3 pos) {
        spawnRadialSpiritImpact(level, pos, SpiritTypeRegistry.AQUEOUS_SPIRIT, new Color(36, 130, 215), 24, 0.20f);
    }

    private static void spawnWyrdRevive(Level level, Vec3 pos) {
        RandomSource rand = level.random;
        for (int i = 0; i < 40; i++) {
            double angle = (Math.PI * 2.0D * i) / 40.0D;
            double speed = 0.16D + rand.nextDouble() * 0.12D;
            WorldParticleBuilder.create(LodestoneParticleRegistry.STAR_PARTICLE)
                    .setScaleData(GenericParticleData.create(0.4f, 0.0f).setEasing(Easing.SINE_OUT).build())
                    .setTransparencyData(GenericParticleData.create(1.0f, 0.0f).build())
                    .setColorData(ColorParticleData.create(SpiritTypeRegistry.INFERNAL_SPIRIT.getPrimaryColor(), SpiritTypeRegistry.SACRED_SPIRIT.getPrimaryColor()).build())
                    .setSpinData(SpinParticleData.create(0.2f).build())
                    .setLifetime(30)
                    .setMotion(Math.cos(angle) * speed, 0.08D + rand.nextDouble() * 0.15D, Math.sin(angle) * speed)
                    .enableNoClip()
                    .spawn(level, pos.x, pos.y + 0.8D, pos.z);
        }
    }

    private static void spawnSlashArc(Level level, Vec3 pos, CompoundTag extra, Color c1, Color c2) {
        float yaw = extra.contains("yaw") ? extra.getFloat("yaw") : level.random.nextFloat() * 360.0f;
        float radBase = (float) Math.toRadians(yaw);
        for (int i = -6; i <= 6; i++) {
            double angle = radBase + i * 0.16D;
            Vec3 p = pos.add(-Math.sin(angle) * 1.15D, (i * 0.04D), Math.cos(angle) * 1.15D);
            WorldParticleBuilder.create(LodestoneParticleRegistry.SPARK_PARTICLE)
                    .setScaleData(GenericParticleData.create(0.28f - Math.abs(i) * 0.02f, 0.0f).build())
                    .setTransparencyData(GenericParticleData.create(0.95f, 0.0f).build())
                    .setColorData(ColorParticleData.create(c1, c2).build())
                    .setLifetime(10)
                    .setMotion(-Math.sin(angle) * 0.08D, 0.01D, Math.cos(angle) * 0.08D)
                    .enableNoClip()
                    .spawn(level, p.x, p.y, p.z);
        }
    }

    private static void spawnAnchorSweep(Level level, Vec3 pos) {
        for (int i = 0; i < 24; i++) {
            double angle = (Math.PI * 2.0D * i) / 24.0D;
            Vec3 p = pos.add(Math.cos(angle) * 1.35D, 0.0D, Math.sin(angle) * 1.35D);
            WorldParticleBuilder.create(LodestoneParticleRegistry.WISP_PARTICLE)
                    .setScaleData(GenericParticleData.create(0.26f, 0.0f).build())
                    .setTransparencyData(GenericParticleData.create(0.9f, 0.0f).build())
                    .setColorData(ColorParticleData.create(new Color(250, 96, 138), ELDRITCH_DARK).build())
                    .setLifetime(14)
                    .setMotion(Math.cos(angle) * 0.14D, 0.02D, Math.sin(angle) * 0.14D)
                    .enableNoClip()
                    .spawn(level, p.x, p.y, p.z);
        }
    }

    private static void spawnChaosCharge(Level level, Vec3 pos) {
        RandomSource rand = level.random;
        for (int i = 0; i < 5; i++) {
            double angle = rand.nextDouble() * Math.PI * 2.0D;
            double dist = 0.65D + rand.nextDouble() * 0.35D;
            Vec3 start = pos.add(Math.cos(angle) * dist, (rand.nextDouble() - 0.5D) * 0.6D, Math.sin(angle) * dist);
            Vec3 vel = pos.subtract(start).scale(0.14D);
            WorldParticleBuilder.create(LodestoneParticleRegistry.WISP_PARTICLE)
                    .setScaleData(GenericParticleData.create(0.22f, 0.0f).build())
                    .setTransparencyData(GenericParticleData.create(0.85f, 0.0f).build())
                    .setColorData(ColorParticleData.create(CHAOS_FLAME, CHAOS_VOID).build())
                    .setLifetime(10)
                    .setMotion(vel)
                    .enableNoClip()
                    .spawn(level, start.x, start.y, start.z);
        }
    }

    private static void spawnEntropicImpact(Level level, Vec3 pos) {
        spawnRadialSpiritImpact(level, pos, SpiritTypeRegistry.INFERNAL_SPIRIT, CHAOS_VOID, 22, 0.28f);
    }

    private static void spawnAvariceBurst(Level level, Vec3 pos, int count) {
        RandomSource rand = level.random;
        for (int i = 0; i < count; i++) {
            double angle = rand.nextDouble() * Math.PI * 2.0D;
            double speed = 0.06D + rand.nextDouble() * 0.10D;
            WorldParticleBuilder.create(LodestoneParticleRegistry.STAR_PARTICLE)
                    .setScaleData(GenericParticleData.create(0.24f, 0.0f).setEasing(Easing.SINE_OUT).build())
                    .setTransparencyData(GenericParticleData.create(0.95f, 0.0f).build())
                    .setColorData(ColorParticleData.create(GOLD_BRIGHT, GOLD_DEEP).build())
                    .setSpinData(SpinParticleData.createRandomDirection(rand, 0.12f).build())
                    .setLifetime(18)
                    .setMotion(Math.cos(angle) * speed, 0.07D + rand.nextDouble() * 0.06D, Math.sin(angle) * speed)
                    .enableNoClip()
                    .spawn(level, pos.x, pos.y + 0.3D, pos.z);
        }
    }

    private static void spawnWindBurst(Level level, Vec3 pos, float radius) {
        int ringCount = Mth.clamp((int) (radius * 8), 16, 36);
        for (int i = 0; i < ringCount; i++) {
            double angle = (Math.PI * 2.0D * i) / ringCount;
            double speed = 0.18D * (radius / 3.0D);
            WorldParticleBuilder.create(new WorldParticleOptions(LodestoneParticleRegistry.SMOKE_PARTICLE.get()))
                    .setRenderType(LodestoneWorldParticleRenderType.TRANSPARENT)
                    .setScaleData(GenericParticleData.create(0.42f, 0.05f).setEasing(Easing.QUAD_OUT).build())
                    .setTransparencyData(GenericParticleData.create(0.65f, 0.0f).build())
                    .setColorData(ColorParticleData.create(WIND_CYAN, WIND_PALE).build())
                    .setSpinData(SpinParticleData.create(0.18f).build())
                    .setLifetime(16)
                    .setMotion(Math.cos(angle) * speed, 0.04D, Math.sin(angle) * speed)
                    .enableNoClip()
                    .spawn(level, pos.x, pos.y, pos.z);
        }
    }

    private static void spawnDiodeToggle(Level level, Vec3 pos, boolean open) {
        Color c1 = open ? new Color(255, 198, 92) : new Color(180, 125, 235);
        Color c2 = open ? new Color(235, 92, 58) : new Color(86, 48, 138);
        RandomSource rand = level.random;
        for (int i = 0; i < 14; i++) {
            double angle = (Math.PI * 2.0D * i) / 14.0D;
            double speed = open ? 0.07D : -0.04D;
            Vec3 spawnPos = open ? pos : pos.add(Math.cos(angle) * 0.45D, 0.0D, Math.sin(angle) * 0.45D);
            WorldParticleBuilder.create(LodestoneParticleRegistry.SPARK_PARTICLE)
                    .setScaleData(GenericParticleData.create(0.18f, 0.0f).build())
                    .setTransparencyData(GenericParticleData.create(0.9f, 0.0f).build())
                    .setColorData(ColorParticleData.create(c1, c2).build())
                    .setLifetime(14 + rand.nextInt(6))
                    .setMotion(Math.cos(angle) * speed, open ? 0.03D : 0.01D, Math.sin(angle) * speed)
                    .enableNoClip()
                    .spawn(level, spawnPos.x, spawnPos.y, spawnPos.z);
        }
    }

    private static void spawnWindTrail(Level level, Vec3 pos, CompoundTag extra) {
        double vx = extra.getDouble("vx");
        double vy = extra.getDouble("vy");
        double vz = extra.getDouble("vz");
        RandomSource rand = level.random;
        for (int i = 0; i < 4; i++) {
            WorldParticleBuilder.create(LodestoneParticleRegistry.WISP_PARTICLE)
                    .setScaleData(GenericParticleData.create(0.22f, 0.0f).setEasing(Easing.SINE_OUT).build())
                    .setTransparencyData(GenericParticleData.create(0.6f, 0.0f).build())
                    .setColorData(ColorParticleData.create(WIND_CYAN, WIND_PALE).build())
                    .setLifetime(12 + rand.nextInt(6))
                    .setRandomOffset(0.35D, 0.35D, 0.35D)
                    .setMotion(vx, vy, vz)
                    .enableNoClip()
                    .spawn(level, pos.x, pos.y, pos.z);
        }
    }

    private static void spawnBannerGlow(Level level, Vec3 pos, CompoundTag extra, boolean apply) {
        String spiritId = extra.getString("spirit");
        MalumSpiritType spirit = SpiritTypeRegistry.SPIRITS.getOrDefault(spiritId, SpiritTypeRegistry.ARCANE_SPIRIT);
        Color c1 = spirit.getPrimaryColor();
        Color c2 = apply ? spirit.getSecondaryColor() : Color.WHITE;
        RandomSource rand = level.random;
        for (int i = 0; i < 18; i++) {
            double angle = rand.nextDouble() * Math.PI * 2.0D;
            double speed = 0.05D + rand.nextDouble() * 0.06D;
            WorldParticleBuilder.create(apply ? LodestoneParticleRegistry.STAR_PARTICLE : LodestoneParticleRegistry.WISP_PARTICLE)
                    .setScaleData(GenericParticleData.create(0.22f, 0.0f).build())
                    .setTransparencyData(GenericParticleData.create(0.9f, 0.0f).build())
                    .setColorData(ColorParticleData.create(c1, c2).build())
                    .setLifetime(18)
                    .setRandomOffset(0.25D, 0.45D, 0.25D)
                    .setMotion(Math.cos(angle) * speed, apply ? 0.04D : -0.02D, Math.sin(angle) * speed)
                    .enableNoClip()
                    .spawn(level, pos.x, pos.y, pos.z);
        }
    }

    private static void spawnSuspiciousPrimer(Level level, Vec3 pos) {
        RandomSource rand = level.random;
        for (int i = 0; i < 26; i++) {
            double angle = (Math.PI * 2.0D * i) / 26.0D;
            double speed = 0.10D + rand.nextDouble() * 0.14D;
            WorldParticleBuilder.create(LodestoneParticleRegistry.STAR_PARTICLE)
                    .setScaleData(GenericParticleData.create(0.38f, 0.0f).setEasing(Easing.EXPO_OUT).build())
                    .setTransparencyData(GenericParticleData.create(1.0f, 0.0f).build())
                    .setColorData(ColorParticleData.create(ELDRITCH_LIGHT, CHAOS_FLAME).build())
                    .setSpinData(SpinParticleData.createRandomDirection(rand, 0.22f).build())
                    .setLifetime(24)
                    .setMotion(Math.cos(angle) * speed, 0.08D + rand.nextDouble() * 0.12D, Math.sin(angle) * speed)
                    .enableNoClip()
                    .spawn(level, pos.x, pos.y + 0.6D, pos.z);
        }
    }
}
