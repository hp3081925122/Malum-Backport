package com.hp.malumbackport.content.entity;

import com.hp.malumbackport.registry.ModItems;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.vehicle.ChestBoat;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;

/**
 * 符文木与魂木带箱船实体（对应 1.8.2 runewood_chest_boat / soulwood_chest_boat）。
 */
public class BackportChestBoatEntity extends ChestBoat {

    private static final EntityDataAccessor<Boolean> DATA_SOULWOOD =
            SynchedEntityData.defineId(BackportChestBoatEntity.class, EntityDataSerializers.BOOLEAN);

    public BackportChestBoatEntity(EntityType<? extends ChestBoat> type, Level level) {
        super(type, level);
    }

    public BackportChestBoatEntity(EntityType<? extends ChestBoat> type, Level level, double x, double y, double z, boolean soulwood) {
        super(type, level);
        this.setPos(x, y, z);
        this.xo = x;
        this.yo = y;
        this.zo = z;
        this.setSoulwood(soulwood);
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(DATA_SOULWOOD, false);
    }

    public boolean isSoulwood() {
        return this.entityData.get(DATA_SOULWOOD);
    }

    public void setSoulwood(boolean soulwood) {
        this.entityData.set(DATA_SOULWOOD, soulwood);
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putBoolean("Soulwood", isSoulwood());
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        setSoulwood(tag.getBoolean("Soulwood"));
    }

    @Override
    public Item getDropItem() {
        return isSoulwood() ? ModItems.SOULWOOD_CHEST_BOAT.get() : ModItems.RUNEWOOD_CHEST_BOAT.get();
    }
}
