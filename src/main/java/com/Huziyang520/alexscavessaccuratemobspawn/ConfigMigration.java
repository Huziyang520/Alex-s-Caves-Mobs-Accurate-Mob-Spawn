package com.Huziyang520.alexscavessaccuratemobspawn;

import com.electronwill.nightconfig.core.CommentedConfig;
import com.electronwill.nightconfig.core.file.CommentedFileConfig;
import com.electronwill.nightconfig.core.io.WritingMode;
import net.minecraftforge.common.ForgeConfigSpec;
import net.minecraftforge.fml.loading.FMLPaths;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

final class ConfigMigration {

    private static final String LEGACY_FILE = "alexscavessaccuratemobspawn-common.toml";

    private ConfigMigration() {
    }

    static void run() {
        Path configDir = FMLPaths.CONFIGDIR.get();
        Path current = configDir.resolve(alexscavessaccuratemobspawn.MOD_ID + "-common.toml");
        Path legacy = configDir.resolve(LEGACY_FILE);
        if (!Files.exists(legacy) || Files.exists(current)) {
            return;
        }
        Map<String, Double> values = readLegacy(legacy);
        if (values.isEmpty()) {
            return;
        }
        try {
            CommentedFileConfig file = CommentedFileConfig.builder(current).sync().autosave()
                    .writingMode(WritingMode.REPLACE).build();
            file.load();
            CommentedConfig root = file;
            CommentedConfig multipliers = root.get("spawn_multipliers");
            if (multipliers == null) {
                return;
            }
            int applied = 0;
            for (Map.Entry<String, ForgeConfigSpec.DoubleValue> entry : Config.entries().entrySet()) {
                String key = entry.getKey().substring("alexscaves:".length());
                Double value = values.get(key);
                if (value == null) {
                    continue;
                }
                String last = key;
                String section = null;
                int dot = key.lastIndexOf('.');
                if (dot >= 0) {
                    section = key.substring(0, dot);
                    last = key.substring(dot + 1);
                }
                CommentedConfig target = multipliers;
                if (section != null) {
                    target = multipliers.get(section);
                    if (target == null) {
                        continue;
                    }
                }
                if (target.contains(last)) {
                    target.set(last, value);
                    applied++;
                }
            }
            file.save();
            file.close();
            if (applied > 0) {
                alexscavessaccuratemobspawn.LOGGER.info("Inherited {} multiplier values from {}", applied, LEGACY_FILE);
            }
        } catch (RuntimeException e) {
            alexscavessaccuratemobspawn.LOGGER.warn("Could not inherit legacy config values", e);
        }
    }

    private static Map<String, Double> readLegacy(Path legacy) {
        Map<String, Double> result = new HashMap<>();
        try (CommentedFileConfig file = CommentedFileConfig.builder(legacy).build()) {
            file.load();
            CommentedConfig multipliers = file.get("spawn_multipliers");
            if (multipliers == null) {
                return result;
            }
            for (com.electronwill.nightconfig.core.UnmodifiableConfig.Entry section : multipliers.entrySet()) {
                Object child = section.getValue();
                if (!(child instanceof CommentedConfig group)) {
                    continue;
                }
                for (com.electronwill.nightconfig.core.UnmodifiableConfig.Entry key : group.entrySet()) {
                    Object value = key.getValue();
                    if (value instanceof Number number) {
                        result.put(section.getKey() + "." + key.getKey(), number.doubleValue());
                    }
                }
            }
        } catch (RuntimeException e) {
            alexscavessaccuratemobspawn.LOGGER.warn("Could not read legacy config {}", legacy, e);
        }
        return result;
    }
}
