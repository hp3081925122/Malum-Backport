package com.hp.malumbackport.client.renderer;

import com.hp.malumbackport.MalumBackport;
import com.hp.malumbackport.content.entity.BackportChestBoatEntity;
import com.mojang.datafixers.util.Pair;
import net.minecraft.client.model.ChestBoatModel;
import net.minecraft.client.model.ListModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.BoatRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.vehicle.Boat;

/**
 * 符文木/魂木带箱船渲染器。
 */
public class BackportChestBoatRenderer extends BoatRenderer {

    private static final ResourceLocation RUNEWOOD_TEX = MalumBackport.id("textures/entity/chest_boat/runewood.png");
    private static final ResourceLocation SOULWOOD_TEX = MalumBackport.id("textures/entity/chest_boat/soulwood.png");

    private final Pair<ResourceLocation, ListModel<Boat>> runewoodModel;
    private final Pair<ResourceLocation, ListModel<Boat>> soulwoodModel;

    public BackportChestBoatRenderer(EntityRendererProvider.Context context) {
        super(context, true);
        ChestBoatModel model = new ChestBoatModel(context.bakeLayer(ModelLayers.createChestBoatModelName(Boat.Type.OAK)));
        this.runewoodModel = Pair.of(RUNEWOOD_TEX, model);
        this.soulwoodModel = Pair.of(SOULWOOD_TEX, model);
    }

    @Override
    public Pair<ResourceLocation, ListModel<Boat>> getModelWithLocation(Boat boat) {
        if (boat instanceof BackportChestBoatEntity backportBoat && backportBoat.isSoulwood()) {
            return soulwoodModel;
        }
        return runewoodModel;
    }
}
