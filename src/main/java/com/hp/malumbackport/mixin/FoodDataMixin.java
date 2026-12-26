package com.hp.malumbackport.mixin;

import com.hp.malumbackport.core.geas.pacts.aqueous.SelfCareGeas;
import com.hp.malumbackport.core.geas.pacts.sacred.DefianceGeas;
import com.hp.malumbackport.core.system.GeasEffectHandler;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodData;
import net.minecraft.world.level.GameRules;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 食物系统钩子：处理亵渎苦行者禁自然回血、反抗契约加速自然回血、自爱契约加速饥饿节奏。
 */
@Mixin(FoodData.class)
public class FoodDataMixin {

    @Shadow
    private int tickTimer;

    @Shadow
    private int foodLevel;

    @Unique
    private Player malumBackport$currentPlayer;

    @Unique
    private boolean malumBackport$canNaturalHeal;

    @Inject(method = "tick", at = @At("HEAD"))
    private void malumBackport$onTickHead(Player player, CallbackInfo ci) {
        this.malumBackport$currentPlayer = player;
        if (this.malumBackport$canNaturalHeal) {
            this.tickTimer += DefianceGeas.accelerateNaturalHealing(player);
        }
        this.tickTimer += SelfCareGeas.accelerateHunger(player, this.foodLevel);
    }

    @Redirect(
            method = "tick",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/level/GameRules;getBoolean(Lnet/minecraft/world/level/GameRules$Key;)Z"
            )
    )
    private boolean malumBackport$interceptNaturalRegen(GameRules rules, GameRules.Key<GameRules.BooleanValue> key) {
        boolean original = rules.getBoolean(key);
        if (this.malumBackport$currentPlayer != null && GeasEffectHandler.isProfaneAscetic(this.malumBackport$currentPlayer)) {
            this.malumBackport$canNaturalHeal = false;
            return false;
        }
        this.malumBackport$canNaturalHeal = original;
        return original;
    }
}
