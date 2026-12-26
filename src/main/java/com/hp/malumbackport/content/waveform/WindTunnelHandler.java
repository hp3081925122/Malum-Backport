package com.hp.malumbackport.content.waveform;

import com.hp.malumbackport.capability.ModCapabilities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.fml.DistExecutor;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import team.lodestar.lodestone.helpers.BlockHelper;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.function.Predicate;

/**
 * 风洞网络拓扑与实体运动驱动处理器：
 * 负责广度优先搜索相邻同向风洞、计算联合风区、检测实体命中，并在实体刻中驱动 WindTunnelCapability。
 */
public class WindTunnelHandler {

    public static final float MAX_STRENGTH = 32.0f;
    private static final int MAX_TUNNEL_CLUSTER_SIZE = 256;

    /**
     * 向 Forge 主事件总线注册生物刻与世界刻监听，驱动全部实体的风洞运动逻辑。
     */
    public static void registerEvents() {
        MinecraftForge.EVENT_BUS.addListener(WindTunnelHandler::onLivingTick);
        MinecraftForge.EVENT_BUS.addListener(WindTunnelHandler::onLevelTick);
    }

    private static void onLivingTick(LivingEvent.LivingTickEvent event) {
        LivingEntity living = event.getEntity();
        ModCapabilities.getWindTunnel(living).ifPresent(cap -> cap.tick(living));
    }

    private static void onLevelTick(TickEvent.LevelTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        Level level = event.level;
        if (level instanceof ServerLevel serverLevel) {
            for (Entity entity : serverLevel.getAllEntities()) {
                if (!(entity instanceof LivingEntity)) {
                    ModCapabilities.getWindTunnel(entity).ifPresent(cap -> {
                        if (cap.isInWindTunnel()) {
                            cap.tick(entity);
                        }
                    });
                }
            }
        } else {
            DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> ClientTicker.tickClientNonLiving(level));
        }
    }

    /**
     * 客户端非生物实体风洞同步步进隔离类，避免专用服务端类加载 ClientLevel。
     */
    private static final class ClientTicker {
        private static void tickClientNonLiving(Level level) {
            if (level instanceof net.minecraft.client.multiplayer.ClientLevel clientLevel) {
                for (Entity entity : clientLevel.entitiesForRendering()) {
                    if (!(entity instanceof LivingEntity)) {
                        ModCapabilities.getWindTunnel(entity).ifPresent(cap -> {
                            if (cap.isInWindTunnel()) {
                                cap.tick(entity);
                            }
                        });
                    }
                }
            }
        }
    }

    /**
     * 刷新阵风点火器所驱动的全部相邻风洞状态并重新计算联合风区。
     */
    public static boolean modifyTunnels(Level level, GustIgniterBlockEntity igniter, Function<BlockState, BlockState> stateModifier) {
        ArrayList<WindTunnelBlockEntity> unboundTunnels = new ArrayList<>();
        for (BlockPos tunnelPos : igniter.windTunnels) {
            if (level.getBlockEntity(tunnelPos) instanceof WindTunnelBlockEntity boundTunnel) {
                boundTunnel.unbind();
                unboundTunnels.add(boundTunnel);
            }
        }
        igniter.windTunnels.clear();

        Map<BlockPos, WindTunnelBlockEntity> windTunnels = findWindTunnels(level, igniter);
        if (windTunnels.isEmpty()) {
            revertTunnels(level, unboundTunnels);
            igniter.windArea = null;
            igniter.windDirection = null;
            igniter.setChanged();
            return false;
        }

        HashSet<BlockPos> tunnelPositions = new HashSet<>();
        Direction windDirection = null;
        igniter.limiter = windTunnels.values().stream()
                .mapToInt(e -> e.findLimit(igniter.strength))
                .min()
                .orElse(igniter.strength);

        for (Map.Entry<BlockPos, WindTunnelBlockEntity> entry : windTunnels.entrySet()) {
            BlockPos tunnelPos = entry.getKey();
            WindTunnelBlockEntity tunnel = entry.getValue();
            BlockState tunnelState = level.getBlockState(tunnelPos);
            BlockState modifiedState = stateModifier.apply(tunnelState);
            level.setBlock(tunnelPos, modifiedState, 2);
            if (WindTunnelBlock.isActive(modifiedState)) {
                igniter.bind(tunnel);
                tunnelPositions.add(tunnelPos);
            } else {
                igniter.unbind(tunnel);
            }
            unboundTunnels.remove(tunnel);
            windDirection = modifiedState.getValue(WindTunnelBlock.FACING);
        }

        revertTunnels(level, unboundTunnels);
        if (tunnelPositions.isEmpty() || windDirection == null) {
            igniter.windArea = null;
            igniter.windDirection = null;
            igniter.setChanged();
            BlockHelper.updateState(level, igniter.getBlockPos());
            return false;
        }

        igniter.windArea = getWindArea(igniter, tunnelPositions, windDirection);
        igniter.windDirection = windDirection;
        igniter.setChanged();
        BlockHelper.updateState(level, igniter.getBlockPos());
        return true;
    }

    public static void revertTunnels(Level level, ArrayList<WindTunnelBlockEntity> tunnels) {
        for (WindTunnelBlockEntity tunnel : tunnels) {
            if (!tunnel.isRemoved()) {
                level.setBlock(tunnel.getBlockPos(), tunnel.getBlockState().setValue(WindTunnelBlock.POWERED, false), 2);
            }
        }
    }

    public static boolean isInArea(Entity entity, AABB windArea, Direction windDirection, Set<BlockPos> windTunnels) {
        return findMatchingTunnel(entity, windArea, windDirection, windTunnels) != null;
    }

    /**
     * 判断实体是否处于任一绑定风洞的投射横截面内，并返回距离最近的匹配风洞坐标以作为向心聚拢轴心。
     */
    public static @Nullable BlockPos findMatchingTunnel(Entity entity, AABB windArea, Direction windDirection, Set<BlockPos> windTunnels) {
        if (windArea == null || windDirection == null || windTunnels.isEmpty()) {
            return null;
        }
        Vec3 center = entity.position().add(0.0D, entity.getBbHeight() / 2.0D, 0.0D);
        Direction.Axis axis = windDirection.getAxis();
        BlockPos bestTunnel = null;
        double bestDist = 0.75D;
        for (BlockPos tunnel : windTunnels) {
            Vec3 tunnelCenter = Vec3.atCenterOf(tunnel);
            double x = axis.equals(Direction.Axis.X) ? tunnelCenter.x : center.x;
            double y = axis.equals(Direction.Axis.Y) ? tunnelCenter.y : center.y;
            double z = axis.equals(Direction.Axis.Z) ? tunnelCenter.z : center.z;
            double dist = new Vec3(x, y, z).distanceTo(tunnelCenter);
            if (dist < bestDist) {
                bestDist = dist;
                bestTunnel = tunnel;
            }
        }
        return bestTunnel;
    }

    public static @NotNull AABB getWindArea(GustIgniterBlockEntity igniter, Set<BlockPos> tunnelPositions, Direction tunnelDirection) {
        int minX = Integer.MAX_VALUE;
        int minY = Integer.MAX_VALUE;
        int minZ = Integer.MAX_VALUE;
        int maxX = Integer.MIN_VALUE;
        int maxY = Integer.MIN_VALUE;
        int maxZ = Integer.MIN_VALUE;

        for (BlockPos tunnelPosition : tunnelPositions) {
            int x = tunnelPosition.getX();
            int y = tunnelPosition.getY();
            int z = tunnelPosition.getZ();

            if (x < minX) minX = x;
            if (y < minY) minY = y;
            if (z < minZ) minZ = z;

            if (x > maxX) maxX = x;
            if (y > maxY) maxY = y;
            if (z > maxZ) maxZ = z;
        }

        AABB area = new AABB(minX, minY, minZ, maxX + 1, maxY + 1, maxZ + 1);
        Vec3 offset = new Vec3(
                tunnelDirection.getStepX(),
                tunnelDirection.getStepY(),
                tunnelDirection.getStepZ()
        ).scale(igniter.getTunnelLength());
        return area.expandTowards(offset).inflate(0.25D);
    }

    public static Map<BlockPos, WindTunnelBlockEntity> findWindTunnels(Level level, GustIgniterBlockEntity igniter) {
        BlockState igniterState = igniter.getBlockState();
        BlockPos igniterPos = igniter.getBlockPos();
        Direction facing = igniterState.getValue(AbstractGustGizmoBlock.FACING);
        BlockPos startPos = igniterPos.relative(facing);

        if (level.getBlockEntity(startPos) instanceof WindTunnelBlockEntity startingTunnel) {
            if (!startingTunnel.isRemoved()) {
                return findWindTunnels(level, startingTunnel, t -> t.canIgnite(igniter));
            }
        }
        return Collections.emptyMap();
    }

    /**
     * 从起始风洞出发，沿垂直于风向的 4 个平面方向进行广度优先搜索，收集所有同向相连的风洞。
     */
    public static HashMap<BlockPos, WindTunnelBlockEntity> findWindTunnels(
            Level level, WindTunnelBlockEntity startingTunnel, Predicate<WindTunnelBlockEntity> condition) {
        BlockPos startPos = startingTunnel.getBlockPos();
        Direction facing = startingTunnel.getBlockState().getValue(AbstractGustGizmoBlock.FACING);
        HashSet<BlockPos> visited = new HashSet<>();
        HashMap<BlockPos, WindTunnelBlockEntity> result = new HashMap<>();
        ArrayDeque<BlockPos> queue = new ArrayDeque<>();

        if (condition.test(startingTunnel)) {
            result.put(startPos, startingTunnel);
            queue.add(startPos);
            visited.add(startPos);
        }

        ArrayList<Direction> directionsToCheck = new ArrayList<>(List.of(Direction.values()));
        directionsToCheck.remove(facing);
        directionsToCheck.remove(facing.getOpposite());

        BlockPos.MutableBlockPos mutable = startPos.mutable();
        while (!queue.isEmpty() && result.size() < MAX_TUNNEL_CLUSTER_SIZE) {
            BlockPos pos = queue.poll();
            for (Direction direction : directionsToCheck) {
                mutable.set(pos).move(direction);
                if (!visited.contains(mutable) && level.getBlockEntity(mutable) instanceof WindTunnelBlockEntity nextTunnel) {
                    if (nextTunnel.isRemoved()) {
                        continue;
                    }
                    Direction otherFacing = nextTunnel.getBlockState().getValue(WindTunnelBlock.FACING);
                    if (otherFacing != facing) {
                        continue;
                    }
                    if (condition.test(nextTunnel)) {
                        BlockPos immutable = mutable.immutable();
                        visited.add(immutable);
                        result.put(immutable, nextTunnel);
                        queue.add(immutable);
                    }
                }
            }
        }
        return result;
    }
}
