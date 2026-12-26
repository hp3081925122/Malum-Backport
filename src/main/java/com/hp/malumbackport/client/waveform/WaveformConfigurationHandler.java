package com.hp.malumbackport.client.waveform;

import com.hp.malumbackport.content.waveform.AbstractGustGizmoBlockEntity;
import com.hp.malumbackport.content.waveform.GustIgniterBlockEntity;
import com.hp.malumbackport.content.waveform.OpenStateBlockEntity;
import com.hp.malumbackport.content.waveform.SpiritDiodeBlockEntity;
import com.hp.malumbackport.registry.ModTags;
import com.sammy.malum.registry.common.item.ItemRegistry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;

/**
 * 客户端波形调谐交互处理器：
 * 监听手持红石调谐工具（#malum_backport:redstone_tool 或 Malum 调音叉）长按右键 5 tick 打开配置界面，
 * 同时追踪手持调谐工具的渐显权重以驱动二极管上方悬浮数值显示。
 */
public class WaveformConfigurationHandler {

    private static final int HOLD_TICKS_TO_OPEN = 5;
    private static final int TOOL_FADE_MAX_TICKS = 10;

    public static BlockPos interactionPos;
    public static InteractionHand interactionHand;
    public static int interactionTime;

    private static int heldToolTicks;
    private static int prevHeldToolTicks;

    /**
     * 向 Forge 主事件总线注册客户端刻与方块右键交互监听。
     */
    public static void registerEvents() {
        MinecraftForge.EVENT_BUS.addListener(WaveformConfigurationHandler::onClientTick);
        MinecraftForge.EVENT_BUS.addListener(WaveformConfigurationHandler::onBlockActivated);
    }

    /**
     * 判断物品栈是否为合法的波形调谐工具（工匠之爪标签或 Malum 原版调音叉）。
     */
    public static boolean isRedstoneTool(ItemStack stack) {
        if (stack.isEmpty()) {
            return false;
        }
        return stack.is(ModTags.Items.REDSTONE_TOOL) || stack.is(ItemRegistry.TUNING_FORK.get());
    }

    /**
     * 返回当前客户端玩家手持调谐工具的平滑可见度（0~1），用于二极管悬浮信息淡入淡出。
     */
    public static float getHeldToolDelta(float partialTicks) {
        float lerped = Mth.lerp(partialTicks, prevHeldToolTicks, heldToolTicks);
        return Mth.clamp(lerped / (float) TOOL_FADE_MAX_TICKS, 0.0f, 1.0f);
    }

    public static boolean isToolOverlayVisible() {
        return heldToolTicks > 0 || prevHeldToolTicks > 0;
    }

    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        Minecraft minecraft = Minecraft.getInstance();
        Player player = minecraft.player;

        // 1. 更新手持调谐工具渐显计数
        prevHeldToolTicks = heldToolTicks;
        if (player != null && (isRedstoneTool(player.getMainHandItem()) || isRedstoneTool(player.getOffhandItem()))) {
            if (heldToolTicks < TOOL_FADE_MAX_TICKS) {
                heldToolTicks++;
            }
        } else if (heldToolTicks > 0) {
            heldToolTicks--;
        }

        // 2. 处理长按右键 5 tick 打开波形配置界面
        if (interactionPos == null) {
            return;
        }
        if (minecraft.level == null || player == null || minecraft.screen != null) {
            resetInteraction();
            return;
        }
        HitResult hitResult = minecraft.hitResult;
        if (!(hitResult instanceof BlockHitResult blockHitResult)) {
            resetInteraction();
            return;
        }
        BlockPos blockPos = blockHitResult.getBlockPos();
        if (!blockPos.equals(interactionPos)) {
            resetInteraction();
            return;
        }
        if (!(minecraft.level.getBlockEntity(blockPos) instanceof OpenStateBlockEntity entity)) {
            resetInteraction();
            return;
        }
        if (!entity.canTinker()) {
            resetInteraction();
            return;
        }
        if (!minecraft.options.keyUse.isDown()) {
            resetInteraction();
            return;
        }

        interactionTime++;
        if (interactionTime >= HOLD_TICKS_TO_OPEN) {
            Screen screen = null;
            if (entity instanceof AbstractGustGizmoBlockEntity gustGizmo) {
                if (gustGizmo.getTinkeredBlock() instanceof GustIgniterBlockEntity igniter) {
                    screen = new GustGizmoConfigurationScreen(igniter, igniter != gustGizmo);
                }
            } else if (entity instanceof SpiritDiodeBlockEntity spiritDiode) {
                screen = new DiodeValueConfigurationScreen(spiritDiode);
            }
            if (screen != null) {
                minecraft.setScreen(screen);
            }
            resetInteraction();
        }
    }

    public static void onBlockActivated(PlayerInteractEvent.RightClickBlock event) {
        Level world = event.getLevel();
        BlockPos pos = event.getPos();
        Player player = event.getEntity();
        InteractionHand hand = event.getHand();
        ItemStack stack = player.getItemInHand(hand);

        if (!isRedstoneTool(stack)) {
            return;
        }
        if (!canInteract(player)) {
            return;
        }
        if (!(world.getBlockEntity(pos) instanceof OpenStateBlockEntity openEntity) || !openEntity.canTinker()) {
            return;
        }

        // 双端取消默认右键放置/使用行为，客户端记录长按开始
        event.setCancellationResult(InteractionResult.SUCCESS);
        event.setCanceled(true);

        if (!world.isClientSide) {
            return;
        }
        if (interactionPos != null) {
            return;
        }
        interactionPos = pos.immutable();
        interactionHand = hand;
        interactionTime = 0;
        player.swing(hand);
    }

    public static void resetInteraction() {
        interactionPos = null;
        interactionHand = null;
        interactionTime = 0;
    }

    public static boolean canInteract(Player player) {
        return player != null && !player.isSpectator() && !player.isShiftKeyDown() && player.mayBuild();
    }
}
