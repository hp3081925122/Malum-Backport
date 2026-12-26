package com.hp.malumbackport.capability;

import com.hp.malumbackport.network.ModNetwork;
import com.hp.malumbackport.network.SyncMalignantInfluencePacket;
import com.hp.malumbackport.registry.ModAttributes;
import com.hp.malumbackport.registry.ModSounds;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.common.capabilities.AutoRegisterCapability;
import team.lodestar.lodestone.helpers.SoundHelper;

/**
 * 恶毒护盾（Malignant Aegis）能力数据，对应 1.8.2 MalignantInfluenceData。
 */
@AutoRegisterCapability
public class MalignantInfluenceCapability {

    /** 基础恶毒护盾恢复间隔（单位：tick，与 1.8.2 默认值 400 一致）。 */
    public static final int BASE_RECOVERY_RATE_TICKS = 400;

    private int malignantAegis;
    private int aegisCooldown;
    private boolean dirty;

    public int getMalignantAegis() {
        return malignantAegis;
    }

    public int getAegisCooldown() {
        return aegisCooldown;
    }

    public void setAegis(int amount) {
        int clamped = Math.max(0, amount);
        if (this.malignantAegis != clamped) {
            this.malignantAegis = clamped;
            this.dirty = true;
        }
    }

    public void addAegis(int added) {
        setAegis(this.malignantAegis + added);
    }

    public void reduceAegis(int removed) {
        setAegis(this.malignantAegis - removed);
    }

    public static int getMalignantAegisCapacity(LivingEntity entity) {
        AttributeInstance attr = entity.getAttribute(ModAttributes.MALIGNANT_AEGIS_CAPACITY.get());
        if (attr == null) {
            return 0;
        }
        return Mth.ceil(attr.getValue());
    }

    public float getMalignantAegisCooldown(LivingEntity entity) {
        AttributeInstance rateAttr = entity.getAttribute(ModAttributes.MALIGNANT_AEGIS_RECOVERY_RATE.get());
        double recoveryRate = rateAttr != null ? Math.max(0.05D, rateAttr.getValue()) : 1.0D;
        return Mth.floor(BASE_RECOVERY_RATE_TICKS / recoveryRate);
    }

    public void addCooldown(LivingEntity entity, float multiplier) {
        int newCooldown = Mth.floor(getMalignantAegisCooldown(entity) * multiplier);
        if (this.aegisCooldown < newCooldown) {
            this.aegisCooldown = newCooldown;
            this.dirty = true;
        }
    }

    public void recoverAegis(LivingEntity entity, double amount) {
        int capacity = getMalignantAegisCapacity(entity);
        if (capacity <= 0) {
            return;
        }
        if (malignantAegis < capacity) {
            AttributeInstance gainAttr = entity.getAttribute(ModAttributes.MALIGNANT_AEGIS_RECOVERY_GAIN.get());
            double multiplier = gainAttr != null ? gainAttr.getValue() : 1.0D;
            int previous = malignantAegis;
            addAegis(Math.min(capacity - malignantAegis, Mth.ceil(amount * multiplier)));
            if (malignantAegis > previous) {
                if (!(entity instanceof Player player) || !player.isCreative()) {
                    var sound = malignantAegis >= capacity ? ModSounds.MALIGNANT_AEGIS_FULLY_CHARGED.get() : ModSounds.MALIGNANT_AEGIS_GROW.get();
                    double pitchOffset = ((double) malignantAegis / capacity) * 0.5D;
                    SoundHelper.playSound(entity, sound, 0.75f, (float) (1.0f + pitchOffset));
                }
            }
        }
        addCooldown(entity, 1.0f);
    }

    public void tick(LivingEntity entity) {
        int limit = getMalignantAegisCapacity(entity);
        if (limit <= 0) {
            if (malignantAegis > 0) {
                setAegis(0);
            }
        } else {
            if (malignantAegis < limit) {
                if (aegisCooldown > 0) {
                    aegisCooldown--;
                }
                if (aegisCooldown <= 0) {
                    recoverAegis(entity, 1.0D);
                }
            } else if (malignantAegis > limit) {
                setAegis(limit);
            }
        }
        if (dirty && !entity.level().isClientSide) {
            syncToClients(entity);
            dirty = false;
        }
    }

    public void syncToClients(LivingEntity entity) {
        if (!entity.level().isClientSide) {
            ModNetwork.sendToTrackingAndSelf(entity, new SyncMalignantInfluencePacket(entity.getId(), malignantAegis, aegisCooldown));
        }
    }

    public void applyClientSync(int aegis, int cooldown) {
        this.malignantAegis = aegis;
        this.aegisCooldown = cooldown;
    }

    public CompoundTag serializeNBT() {
        CompoundTag tag = new CompoundTag();
        tag.putInt("MalignantAegis", malignantAegis);
        tag.putInt("AegisCooldown", aegisCooldown);
        return tag;
    }

    public void deserializeNBT(CompoundTag tag) {
        this.malignantAegis = tag.getInt("MalignantAegis");
        this.aegisCooldown = tag.getInt("AegisCooldown");
    }

    public void copyFrom(MalignantInfluenceCapability source) {
        this.malignantAegis = source.malignantAegis;
        this.aegisCooldown = source.aegisCooldown;
        this.dirty = true;
    }
}
