package com.hp.malumbackport.content.effect;

import com.hp.malumbackport.network.ModNetwork;
import com.hp.malumbackport.network.SpawnBackportParticlePacket;
import com.hp.malumbackport.registry.ModMobEffects;
import com.hp.malumbackport.registry.ModSounds;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
import team.lodestar.lodestone.helpers.ColorHelper;
import team.lodestar.lodestone.helpers.SoundHelper;

/**
 * 贪欲（Avarice）状态效果：按等级提供额外时运掉落加成，并伴随音效与粒子反馈。
 */
public class AvariceEffect extends MobEffect {

    public AvariceEffect() {
        super(MobEffectCategory.BENEFICIAL, ColorHelper.getColor(255, 230, 93));
    }

    /**
     * 按 1.8.2 规则计算贪欲提供的额外时运等级增量。
     */
    public static int addFortune(LivingEntity entity, @Nullable Vec3 position, int enchantmentLevel) {
        if (!(entity.level() instanceof ServerLevel serverLevel)) {
            return 0;
        }
        MobEffectInstance instance = entity.getEffect(ModMobEffects.AVARICE.get());
        if (instance == null) {
            return 0;
        }
        float chance = 0.1f * (instance.getAmplifier() + 1);
        int bonus = 0;
        RandomSource random = serverLevel.getRandom();
        while (chance > 0.0f) {
            if (chance >= 1.0f || random.nextFloat() < chance) {
                bonus++;
            }
            chance -= 1.0f;
        }
        if (bonus > 0) {
            if (enchantmentLevel < 3) {
                bonus += 3 - enchantmentLevel;
            }
            if (position != null) {
                ModNetwork.sendToNear(serverLevel, position.x, position.y, position.z, 48.0D,
                        new SpawnBackportParticlePacket(SpawnBackportParticlePacket.EffectId.AVARICE_FORTUNE,
                                position.x, position.y, position.z));
            }
            SoundHelper.playSound(entity, ModSounds.AVARICE_FORTUNE.get(), 1.0f, 0.8f + random.nextFloat() * 0.4f);
        }
        return bonus;
    }
}
