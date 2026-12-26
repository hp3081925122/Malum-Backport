package com.hp.malumbackport.core.system;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * 线程局部方块掉落捕获上下文，配合 BlockDropMixin 拦截 Block.popResource。
 * 同时服务于织咒精魂体（回传掉落物）与贪欲系统（标记矿藏/爆炸掉落物）。
 */
public class BlockDropCapture {

    private static final ThreadLocal<List<ItemStack>> SPELLWEAVER_CAPTURE = new ThreadLocal<>();
    private static final ThreadLocal<AvariceContext> AVARICE_CAPTURE = new ThreadLocal<>();

    public static void beginSpellweaverCapture(List<ItemStack> targetList) {
        SPELLWEAVER_CAPTURE.set(targetList);
    }

    public static void endSpellweaverCapture() {
        SPELLWEAVER_CAPTURE.remove();
    }

    /**
     * 若当前处于织咒精魂体挖掘上下文中，截获物品栈并返回 true（阻止落地生成 ItemEntity）。
     */
    public static boolean tryCaptureForSpellweaver(ItemStack stack) {
        List<ItemStack> list = SPELLWEAVER_CAPTURE.get();
        if (list != null && !stack.isEmpty()) {
            list.add(stack.copy());
            return true;
        }
        return false;
    }

    public static void beginAvariceContext(@Nullable LivingEntity breaker, boolean forceMark, int carriedAvarice) {
        AVARICE_CAPTURE.set(new AvariceContext(breaker, forceMark, carriedAvarice));
    }

    public static void endAvariceContext() {
        AVARICE_CAPTURE.remove();
    }

    @Nullable
    public static AvariceContext getAvariceContext() {
        return AVARICE_CAPTURE.get();
    }

    public record AvariceContext(@Nullable LivingEntity breaker, boolean forceMark, int carriedAvarice) {
    }
}
