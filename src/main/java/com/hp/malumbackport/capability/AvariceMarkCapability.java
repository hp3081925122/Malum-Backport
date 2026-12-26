package com.hp.malumbackport.capability;

import com.hp.malumbackport.network.ModNetwork;
import com.hp.malumbackport.network.SyncAvariceMarkPacket;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraftforge.common.capabilities.AutoRegisterCapability;

/**
 * 掉落物贪欲标记能力（对应 1.8.2 AvariceMarkData）。
 */
@AutoRegisterCapability
public class AvariceMarkCapability {

    private boolean hasAvariceMark;
    private int carriedAvarice;

    public boolean hasAvariceMark() {
        return hasAvariceMark;
    }

    public int getCarriedAvarice() {
        return carriedAvarice;
    }

    public void enableAvariceMark(ItemEntity itemEntity, int carried) {
        this.hasAvariceMark = true;
        this.carriedAvarice = Math.max(1, carried);
        syncToClients(itemEntity);
    }

    public void applyClientSync(boolean marked, int carried) {
        this.hasAvariceMark = marked;
        this.carriedAvarice = carried;
    }

    public void syncToClients(ItemEntity itemEntity) {
        if (!itemEntity.level().isClientSide) {
            ModNetwork.sendToTracking(itemEntity, new SyncAvariceMarkPacket(itemEntity.getId(), hasAvariceMark, carriedAvarice));
        }
    }

    public CompoundTag serializeNBT() {
        CompoundTag tag = new CompoundTag();
        tag.putBoolean("HasAvariceMark", hasAvariceMark);
        tag.putInt("CarriedAvarice", carriedAvarice);
        return tag;
    }

    public void deserializeNBT(CompoundTag tag) {
        this.hasAvariceMark = tag.getBoolean("HasAvariceMark");
        this.carriedAvarice = tag.getInt("CarriedAvarice");
    }
}
