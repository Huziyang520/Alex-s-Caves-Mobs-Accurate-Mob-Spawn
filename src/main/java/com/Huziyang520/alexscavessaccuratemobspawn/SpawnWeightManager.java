package com.Huziyang520.alexscavessaccuratemobspawn;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.level.biome.MobSpawnSettings;
import net.minecraftforge.event.level.LevelEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Mod.EventBusSubscriber(modid = alexscavessaccuratemobspawn.MOD_ID)
public final class SpawnWeightManager {

    private static Map<ResourceLocation, Double> weights = new HashMap<>();

    private SpawnWeightManager() {
    }

    static void apply() {
        boolean realFrequency = Config.REAL_FREQUENCY.get();
        Map<ResourceLocation, Double> next = new HashMap<>();
        for (Map.Entry<String, net.minecraftforge.common.ForgeConfigSpec.DoubleValue> entry : Config.entries()) {
            double value = entry.getValue().get();
            next.put(new ResourceLocation(entry.getKey()), realFrequency && value > 1.0D ? value : 1.0D);
        }
        weights = next;
    }

    @SubscribeEvent
    public static void onPotentialSpawns(LevelEvent.PotentialSpawns event) {
        if (weights.isEmpty()) {
            return;
        }
        List<MobSpawnSettings.SpawnerData> entries = event.getSpawnerDataList();
        boolean changed = false;
        List<MobSpawnSettings.SpawnerData> replacements = new ArrayList<>();
        for (MobSpawnSettings.SpawnerData data : entries) {
            ResourceLocation id = ForgeRegistries.ENTITY_TYPES.getKey(data.type);
            Double factor = id == null ? null : weights.get(id);
            if (factor != null && factor > 1.0D) {
                int weight = Math.max(1, (int) Math.round(data.getWeight() * factor));
                replacements.add(new MobSpawnSettings.SpawnerData(data.type, weight, data.minCount, data.maxCount));
                changed = true;
            } else {
                replacements.add(data);
            }
        }
        if (!changed) {
            return;
        }
        for (MobSpawnSettings.SpawnerData data : entries) {
            event.removeSpawnerData(data);
        }
        for (MobSpawnSettings.SpawnerData data : replacements) {
            event.addSpawnerData(data);
        }
    }
}
