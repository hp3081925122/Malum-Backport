package com.hp.malumbackport.content.waveform;

import com.hp.malumbackport.core.system.WaveformNetInterfaces;
import com.hp.malumbackport.network.ModNetwork;
import com.hp.malumbackport.network.SpiritDiodeVisualUpdatePacket;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.NotNull;

import java.util.Locale;

/**
 * 波形灵能二极管方块实体基类：管理调谐周期、时间单位、输入输出信号及客户端视觉插值状态。
 */
public class SpiritDiodeBlockEntity extends OpenStateBlockEntity implements WaveformNetInterfaces.ISpiritDiodeReceiver {

    public record SpiritDiodeInfo(TimeIntervalType type, int frequency) implements InboundInfo<SpiritDiodeBlockEntity> {
        @Override
        public void sync(SpiritDiodeBlockEntity entity) {
            entity.type = type;
            entity.frequency = Mth.clamp(frequency, 1, 360);
        }
    }

    /**
     * 波形二极管调谐时间单位枚举：红石刻（2 tick）、秒（20 tick）、分钟（1200 tick）。
     */
    public enum TimeIntervalType implements StringRepresentable {
        REDSTONE_TICK("redstone_tick", 0, 2),
        SECOND("second", 1, 20),
        MINUTE("minute", 2, 1200);

        public static final StringRepresentable.EnumCodec<TimeIntervalType> CODEC =
                StringRepresentable.fromEnum(TimeIntervalType::values);

        public final String name;
        public final int id;
        public final int timeScale;

        TimeIntervalType(String name, int id, int timeScale) {
            this.name = name;
            this.id = id;
            this.timeScale = timeScale;
        }

        public static TimeIntervalType byOrdinal(int ordinal) {
            TimeIntervalType[] values = values();
            if (ordinal < 0 || ordinal >= values.length) {
                return REDSTONE_TICK;
            }
            return values[ordinal];
        }

        public String getName() {
            return name().toLowerCase(Locale.ROOT);
        }

        public Component getText(SpiritDiodeBlockEntity blockEntity) {
            return getText(blockEntity.frequency > 1);
        }

        public Component getText(boolean plural) {
            String key = plural ? getPluralLangKey() : getLangKey();
            return Component.translatable(key);
        }

        public String getLangKey() {
            return "malum.waveform_artifice." + getName();
        }

        public String getPluralLangKey() {
            return getLangKey() + "_plural";
        }

        @Override
        public @NotNull String getSerializedName() {
            return name;
        }
    }

    public TimeIntervalType type = TimeIntervalType.REDSTONE_TICK;
    public int frequency = 20;

    public int cachedInputSignal = -1;
    public int outputSignal;

    /** 客户端发光面过渡插值状态字段。 */
    public long visualStartTime;
    public int visualTransitionDuration;
    public int visualTransitionStart;
    public int visualTransitionEnd;

    public SpiritDiodeBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public SpiritDiodeInfo resetState() {
        return new SpiritDiodeInfo(type, frequency);
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        if (tag.contains("type")) {
            String rawType = tag.getString("type");
            try {
                this.type = TimeIntervalType.valueOf(rawType);
            } catch (IllegalArgumentException ignored) {
                TimeIntervalType parsed = TimeIntervalType.CODEC.byName(rawType);
                this.type = parsed != null ? parsed : TimeIntervalType.REDSTONE_TICK;
            }
        }
        int loadedFreq = tag.getInt("frequency");
        this.frequency = loadedFreq > 0 ? Mth.clamp(loadedFreq, 1, 360) : 20;
        this.cachedInputSignal = tag.contains("cachedInputSignal") ? tag.getInt("cachedInputSignal") : -1;
        this.outputSignal = tag.getInt("outputSignal");
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        tag.putString("type", type.name());
        tag.putInt("frequency", frequency);
        tag.putInt("cachedInputSignal", cachedInputSignal);
        tag.putInt("outputSignal", outputSignal);
    }

    public int getAdjustedFrequency() {
        return Math.max(1, frequency * type.timeScale);
    }

    public int getOutputSignal() {
        return Mth.clamp(outputSignal, 0, 15);
    }

    public void updateVisuals(int outputSignal, int inputSignal, boolean isPowering, long startTime) {
        this.outputSignal = outputSignal;
        this.cachedInputSignal = inputSignal;
        this.visualStartTime = startTime;
        this.visualTransitionDuration = getAdjustedFrequency();
        this.visualTransitionStart = isPowering ? 0 : 1;
        this.visualTransitionEnd = 1 - visualTransitionStart;
    }

    public void updateAnimation(ServerLevel serverLevel, BlockPos pos, int inputSignal) {
        int currentOutput = getOutputSignal();
        ModNetwork.sendToNear(serverLevel, pos, 64.0D,
                new SpiritDiodeVisualUpdatePacket(pos, currentOutput, inputSignal, serverLevel.getGameTime()));
    }

    @Override
    public void applyServerDiodeUpdate(ServerPlayer sender, int frequency, int timeIntervalOrdinal, boolean keepOpen) {
        if (!(level instanceof ServerLevel serverLevel)) {
            return;
        }
        int clampedFrequency = Mth.clamp(frequency, 1, 360);
        TimeIntervalType newType = TimeIntervalType.byOrdinal(timeIntervalOrdinal);
        toggleState(serverLevel, keepOpen, new SpiritDiodeInfo(newType, clampedFrequency));
    }

    @Override
    public void applyClientDiodeVisual(int outputSignal, int cachedInputSignal, long visualStartTime) {
        long start = visualStartTime > 0L ? visualStartTime : (level != null ? level.getGameTime() : 0L);
        updateVisuals(outputSignal, cachedInputSignal, outputSignal == 0, start);
    }
}
