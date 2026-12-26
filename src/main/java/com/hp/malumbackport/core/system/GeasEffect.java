package com.hp.malumbackport.core.system;

import com.google.common.collect.ArrayListMultimap;
import com.google.common.collect.Multimap;
import com.hp.malumbackport.MalumBackport;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraftforge.event.entity.living.LivingDamageEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;

import java.nio.charset.StandardCharsets;
import java.util.UUID;
import java.util.function.Consumer;

/**
 * 誓约（Geas）运行时效果基类，定义属性修饰与全生命周期战斗/采集回调。
 */
public abstract class GeasEffect {

    public final GeasEffectType type;
    protected boolean dirty = true;
    private Multimap<Attribute, AttributeModifier> activeModifiers;

    protected GeasEffect(GeasEffectType type) {
        this.type = type;
    }

    public void setDirty() {
        this.dirty = true;
    }

    public boolean isDirty() {
        return this.dirty;
    }

    /**
     * 每 tick 同步实体属性修饰符：仅在标记为 dirty 时先移除旧修饰再重算应用。
     */
    public final void syncAttributeModifiers(LivingEntity entity) {
        if (!dirty) {
            return;
        }
        removeAttributeModifiers(entity);
        Multimap<Attribute, AttributeModifier> map = ArrayListMultimap.create();
        addAttributeModifiers(entity, map);
        if (!map.isEmpty()) {
            entity.getAttributes().addTransientAttributeModifiers(map);
            activeModifiers = map;
        }
        dirty = false;
    }

    public void removeAttributeModifiers(LivingEntity entity) {
        if (activeModifiers != null && !activeModifiers.isEmpty()) {
            entity.getAttributes().removeAttributeModifiers(activeModifiers);
            activeModifiers = null;
        }
    }

    /**
     * 子类覆写此方法向实体提供静态或动态属性修饰符。
     */
    public void addAttributeModifiers(LivingEntity entity, Multimap<Attribute, AttributeModifier> modifiers) {
    }

    /**
     * 工具方法：基于誓约 ID 与键名生成稳定 UUID，防止跨重启修饰符冲突。
     */
    protected void addAttributeModifier(Multimap<Attribute, AttributeModifier> map, Attribute attribute, double amount, AttributeModifier.Operation operation) {
        addAttributeModifier(map, attribute, "default", amount, operation);
    }

    protected void addAttributeModifier(Multimap<Attribute, AttributeModifier> map, Attribute attribute, String suffix, double amount, AttributeModifier.Operation operation) {
        if (attribute == null || amount == 0.0D) {
            return;
        }
        String key = MalumBackport.MOD_ID + ":geas:" + type.getId().getPath() + ":" + attribute.getDescriptionId() + ":" + suffix;
        UUID uuid = UUID.nameUUIDFromBytes(key.getBytes(StandardCharsets.UTF_8));
        map.put(attribute, new AttributeModifier(uuid, key, amount, operation));
    }

    /**
     * 客户端/Tooltip 展示的正负面效果说明（与 1.8.2 保持一致）。
     */
    public void addTooltipComponents(LivingEntity entity, Consumer<Component> tooltipAcceptor) {
    }

    public static Component positiveEffect(String key, Object... args) {
        return Component.translatable("malum_backport.gui.geas.positive",
                Component.translatable("malum_backport.gui.geas.effect." + key, args)).withStyle(ChatFormatting.BLUE);
    }

    public static Component negativeEffect(String key, Object... args) {
        return Component.translatable("malum_backport.gui.geas.negative",
                Component.translatable("malum_backport.gui.geas.effect." + key, args)).withStyle(ChatFormatting.RED);
    }

    // ======================== 生命周期与战斗回调 ========================

    /** 每 tick 触发（服务端优先，由 GeasEffectHandler 调度）。 */
    public void update(LivingEntity entity) {
    }

    /** 受到伤害前（LivingHurtEvent，可修改伤害或取消）。 */
    public void incomingDamageEvent(LivingHurtEvent event, LivingEntity attacker, LivingEntity target, ItemStack stack) {
    }

    /** 造成伤害前（LivingHurtEvent，可修改伤害）。 */
    public void outgoingDamageEvent(LivingHurtEvent event, LivingEntity attacker, LivingEntity target, ItemStack stack) {
    }

    /** 受到伤害最终结算阶段（LivingDamageEvent，护甲/抗性计算后）。 */
    public void finalizedIncomingDamageEvent(LivingDamageEvent event, LivingEntity attacker, LivingEntity target, ItemStack stack) {
    }

    /** 造成伤害最终结算阶段（LivingDamageEvent，护甲/抗性计算后）。 */
    public void finalizedOutgoingDamageEvent(LivingDamageEvent event, LivingEntity attacker, LivingEntity target, ItemStack stack) {
    }

    /** 即将死亡时（LivingDeathEvent，可取消以触发复生或延时惩罚）。 */
    public void incomingDeathEvent(LivingDeathEvent event, LivingEntity attacker, LivingEntity target) {
    }

    /** 收集精魂时回调（返回额外修正后的精魂数量或触发附加效果）。 */
    public void spiritCollectionEvent(LivingEntity collector, double arcaneResonance, int spiritCount) {
    }

    /** 修改精魂掉落加成（返回增量）。 */
    public int modifySpiritSpoils(LivingEntity attacker, LivingEntity target, int currentBonus) {
        return currentBonus;
    }

    /** 修改浓缩暴食属性（时长与等级修正）。 */
    public void modifyGluttonyProperties(LivingEntity eater, GluttonyContext context) {
    }

    /** 恶毒暴击前回调（可取消或改伤）。 */
    public void malignantCritEvent(MalignantCritEvent.Pre event, LivingEntity attacker) {
    }

    /** 恶毒暴击结算后回调。 */
    public void finalizedMalignantCritEvent(MalignantCritEvent.Post event, LivingEntity attacker) {
    }

    /** 解除誓约时的清理回调。 */
    public void onRemoved(LivingEntity entity) {
        removeAttributeModifiers(entity);
    }

    /** 暴食属性上下文，用于在 Mixin 拦截浓缩暴食时传递参数。 */
    public static class GluttonyContext {
        public int duration;
        public int amplifier;
        public int amplifierLimit;

        public GluttonyContext(int duration, int amplifier, int amplifierLimit) {
            this.duration = duration;
            this.amplifier = amplifier;
            this.amplifierLimit = amplifierLimit;
        }
    }

    protected static boolean isServer(LivingEntity entity) {
        Level level = entity.level();
        return !level.isClientSide;
    }
}
