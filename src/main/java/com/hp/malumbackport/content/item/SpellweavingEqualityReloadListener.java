package com.hp.malumbackport.content.item;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.hp.malumbackport.MalumBackport;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.AddReloadListenerEvent;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * 织咒方块等价组数据监听器：读取数据包中 spellweaving_data/*.json 构建等价方块集合，
 * 使织咒镐/斧能够将不同变体（如符文木原木与去皮/裸露变体）视作同一种方块进行连锁采集。
 */
public class SpellweavingEqualityReloadListener extends SimpleJsonResourceReloadListener {

    private static final Gson GSON = new GsonBuilder().create();
    public static final List<SpellweavingEqualityData> EQUALITY_DATA = new ArrayList<>();

    public SpellweavingEqualityReloadListener() {
        super(GSON, "spellweaving_data");
    }

    public static void registerEvents() {
        MinecraftForge.EVENT_BUS.addListener(SpellweavingEqualityReloadListener::register);
    }

    public static void register(AddReloadListenerEvent event) {
        event.addListener(new SpellweavingEqualityReloadListener());
    }

    @Override
    protected void apply(Map<ResourceLocation, JsonElement> objectIn, ResourceManager resourceManager, ProfilerFiller profiler) {
        EQUALITY_DATA.clear();
        for (Map.Entry<ResourceLocation, JsonElement> entry : objectIn.entrySet()) {
            JsonElement root = entry.getValue();
            JsonArray array = null;
            if (root.isJsonArray()) {
                array = root.getAsJsonArray();
            } else if (root.isJsonObject() && root.getAsJsonObject().has("blocks")) {
                array = root.getAsJsonObject().getAsJsonArray("blocks");
            }
            if (array == null) {
                continue;
            }
            Set<Block> blocks = new HashSet<>();
            for (JsonElement element : array) {
                if (!element.isJsonPrimitive()) {
                    continue;
                }
                ResourceLocation blockId = ResourceLocation.tryParse(element.getAsString());
                if (blockId == null) {
                    continue;
                }
                Block block = ForgeRegistries.BLOCKS.getValue(blockId);
                if (block != null && ForgeRegistries.BLOCKS.containsKey(blockId)) {
                    blocks.add(block);
                } else {
                    MalumBackport.LOGGER.debug("Skipping unknown block {} in spellweaving_data {}", blockId, entry.getKey());
                }
            }
            if (!blocks.isEmpty()) {
                EQUALITY_DATA.add(new SpellweavingEqualityData(Collections.unmodifiableSet(blocks)));
            }
        }
    }

    /**
     * 判断两个方块状态是否属于同一个等价组或为同一方块。
     */
    public static boolean areEqual(BlockState first, BlockState second) {
        if (second.isAir()) {
            return false;
        }
        Block firstBlock = first.getBlock();
        Block secondBlock = second.getBlock();
        if (firstBlock == secondBlock) {
            return true;
        }
        for (SpellweavingEqualityData datum : EQUALITY_DATA) {
            if (datum.equalBlocks().contains(firstBlock) && datum.equalBlocks().contains(secondBlock)) {
                return true;
            }
        }
        return false;
    }

    public record SpellweavingEqualityData(Set<Block> equalBlocks) {
    }
}
