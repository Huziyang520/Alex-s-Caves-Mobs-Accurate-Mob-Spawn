package com.Huziyang520.alexscavessaccuratemobspawn;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraftforge.common.ForgeConfigSpec;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.config.ModConfigEvent;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.HashMap;
import java.util.Map;

@Mod.EventBusSubscriber(modid = alexscavessaccuratemobspawn.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD)
public class Config {

    private static final ForgeConfigSpec.Builder BUILDER = new ForgeConfigSpec.Builder();

    // ==================== Magnetic Caves ====================
    public static final ForgeConfigSpec.DoubleValue MAGNETRON;
    public static final ForgeConfigSpec.DoubleValue TELETOR;
    public static final ForgeConfigSpec.DoubleValue BOUNDROID;
    public static final ForgeConfigSpec.DoubleValue FERROUSLIME;
    public static final ForgeConfigSpec.DoubleValue NOTOR;

    // ==================== Toxic Caves ====================
    public static final ForgeConfigSpec.DoubleValue GAMMAROACH;
    public static final ForgeConfigSpec.DoubleValue BRAINIAC;
    public static final ForgeConfigSpec.DoubleValue NUCLEEPER;
    public static final ForgeConfigSpec.DoubleValue RAYCAT;
    public static final ForgeConfigSpec.DoubleValue RADGILL;

    // ==================== Primordial Caves ====================
    public static final ForgeConfigSpec.DoubleValue SUBTERRANODON;
    public static final ForgeConfigSpec.DoubleValue VALLUMRAPTOR;
    public static final ForgeConfigSpec.DoubleValue GROTTOCERATOPS;
    public static final ForgeConfigSpec.DoubleValue TREMORSAURUS;
    public static final ForgeConfigSpec.DoubleValue RELICHEIRUS;
    public static final ForgeConfigSpec.DoubleValue ATLATITAN;
    public static final ForgeConfigSpec.DoubleValue TRILOCARIS;

    // ==================== Abyssal Chasm ====================
    public static final ForgeConfigSpec.DoubleValue DEEP_ONE;
    public static final ForgeConfigSpec.DoubleValue DEEP_ONE_KNIGHT;
    public static final ForgeConfigSpec.DoubleValue DEEP_ONE_MAGE;
    public static final ForgeConfigSpec.DoubleValue LANTERNFISH;
    public static final ForgeConfigSpec.DoubleValue HULLBREAKER;
    public static final ForgeConfigSpec.DoubleValue TRIPODFISH;
    public static final ForgeConfigSpec.DoubleValue SEA_PIG;
    public static final ForgeConfigSpec.DoubleValue GOSSAMER_WORM;
    public static final ForgeConfigSpec.DoubleValue MINE_GUARDIAN;

    // ==================== Forlorn Hollows ====================
    public static final ForgeConfigSpec.DoubleValue GLOOMOTH;
    public static final ForgeConfigSpec.DoubleValue UNDERZEALOT;
    public static final ForgeConfigSpec.DoubleValue CORRODENT;
    public static final ForgeConfigSpec.DoubleValue VESPER;
    public static final ForgeConfigSpec.DoubleValue WATCHER;
    public static final ForgeConfigSpec.DoubleValue FORSAKEN;

    // ==================== Candy Cavity ====================
    public static final ForgeConfigSpec.DoubleValue CANDICORN;
    public static final ForgeConfigSpec.DoubleValue GUMMY_BEAR;
    public static final ForgeConfigSpec.DoubleValue CANIAC;
    public static final ForgeConfigSpec.DoubleValue GUMBEEPER;
    public static final ForgeConfigSpec.DoubleValue GUM_WORM;
    public static final ForgeConfigSpec.DoubleValue CARAMEL_CUBE;
    public static final ForgeConfigSpec.DoubleValue LICOWITCH;
    public static final ForgeConfigSpec.DoubleValue GINGERBREAD_MAN;
    public static final ForgeConfigSpec.DoubleValue SWEETISH_FISH;

    // ==================== Special Mobs ====================
    public static final ForgeConfigSpec.DoubleValue LUXTRUCTOSAURUS;
    public static final ForgeConfigSpec.DoubleValue TREMORZILLA;

    public static final ForgeConfigSpec.BooleanValue REAL_FREQUENCY;
    public static final ForgeConfigSpec.IntValue MAX_EXTRA_COPIES;
    public static final ForgeConfigSpec.IntValue MAX_NEARBY_EXTRA_MOBS;
    public static final ForgeConfigSpec.IntValue MAX_EXTRA_GROUP_SIZE;
    public static final ForgeConfigSpec.IntValue MAX_EXTRA_ATTEMPTS_PER_TICK;
    public static final ForgeConfigSpec.IntValue EXTRA_SPAWN_RADIUS;
    public static final ForgeConfigSpec.IntValue CONFIG_VERSION;

    public static final ForgeConfigSpec SPEC;

    private static final Map<String, ForgeConfigSpec.DoubleValue> MULTIPLIER_MAP = new HashMap<>();

    private static ForgeConfigSpec.DoubleValue define(String key, String comment) {
        return BUILDER.comment(comment).defineInRange(key, 1.0D, 0.0D, 10.0D);
    }

    static {
        BUILDER.push("general");
        CONFIG_VERSION = BUILDER.comment("Internal marker for one-time config migration.").defineInRange("configVersion", 2, 0, Integer.MAX_VALUE);
        REAL_FREQUENCY = BUILDER.comment("When true, values above 1.0 also scale natural spawn frequency via spawn weights.").define("realFrequency", true);
        MAX_EXTRA_COPIES = BUILDER.comment("Cap on extra copies per natural spawn.").defineInRange("maxExtraCopies", 16, 0, 50);
        MAX_NEARBY_EXTRA_MOBS = BUILDER.comment("Cap on extra living mobs near a spawn point.").defineInRange("maxNearbyExtraMobs", 64, 0, 256);
        MAX_EXTRA_GROUP_SIZE = BUILDER.comment("Cap on extra individuals allowed in one natural spawn group.").defineInRange("maxExtraGroupSize", 32, 0, 100);
        MAX_EXTRA_ATTEMPTS_PER_TICK = BUILDER.comment("Maximum extra natural spawn attempts per server tick.").defineInRange("maxExtraAttemptsPerTick", 8, 1, 64);
        EXTRA_SPAWN_RADIUS = BUILDER.comment("Radius in blocks around the origin for extra placement attempts.").defineInRange("extraSpawnRadius", 24, 2, 64);
        BUILDER.pop();

        BUILDER.push("spawn_multipliers");
        BUILDER.comment("Spawn multiplier per entity: 0 disables, 1 keeps vanilla, above 1 spawns extra copies.");
        BUILDER.push("magnetic_caves");
        MAGNETRON = define("magnetron", "Spawn rate multiplier for Magnetron (magnetic caves). Default: 1.0");
        TELETOR = define("teletor", "Spawn rate multiplier for Teletor (magnetic caves). Default: 1.0");
        BOUNDROID = define("boundroid", "Spawn rate multiplier for Boundroid (magnetic caves). Default: 1.0");
        FERROUSLIME = define("ferrouslime", "Spawn rate multiplier for Ferrouslime (magnetic caves). Default: 1.0");
        NOTOR = define("notor", "Spawn rate multiplier for Notor (magnetic caves). Default: 1.0");
        BUILDER.pop();

        BUILDER.push("toxic_caves");
        GAMMAROACH = define("gammaroach", "Spawn rate multiplier for Gammaroach (toxic caves). Default: 1.0");
        BRAINIAC = define("brainiac", "Spawn rate multiplier for Brainiac (toxic caves). Default: 1.0");
        NUCLEEPER = define("nucleeper", "Spawn rate multiplier for Nucleeper (toxic caves). Default: 1.0");
        RAYCAT = define("raycat", "Spawn rate multiplier for Raycat (toxic caves). Default: 1.0");
        RADGILL = define("radgill", "Spawn rate multiplier for Radgill (toxic caves). Default: 1.0");
        BUILDER.pop();

        BUILDER.push("primordial_caves");
        SUBTERRANODON = define("subterranodon", "Spawn rate multiplier for Subterranodon (primordial caves). Default: 1.0");
        VALLUMRAPTOR = define("vallumraptor", "Spawn rate multiplier for Vallumraptor (primordial caves). Default: 1.0");
        GROTTOCERATOPS = define("grottoceratops", "Spawn rate multiplier for Grottoceratops (primordial caves). Default: 1.0");
        TREMORSAURUS = define("tremorsaurus", "Spawn rate multiplier for Tremorsaurus (primordial caves). Default: 1.0");
        RELICHEIRUS = define("relicheirus", "Spawn rate multiplier for Relicheirus (primordial caves). Default: 1.0");
        ATLATITAN = define("atlatitan", "Spawn rate multiplier for Atlatitan (primordial caves). Default: 1.0");
        TRILOCARIS = define("trilocaris", "Spawn rate multiplier for Trilocaris (primordial caves). Default: 1.0");
        BUILDER.pop();

        BUILDER.push("abyssal_chasm");
        DEEP_ONE = define("deep_one", "Spawn rate multiplier for Deep One (abyssal chasm). Default: 1.0");
        DEEP_ONE_KNIGHT = define("deep_one_knight", "Spawn rate multiplier for Deep One Knight (abyssal chasm). Default: 1.0");
        DEEP_ONE_MAGE = define("deep_one_mage", "Spawn rate multiplier for Deep One Mage (abyssal chasm). Default: 1.0");
        LANTERNFISH = define("lanternfish", "Spawn rate multiplier for Lanternfish (abyssal chasm). Default: 1.0");
        HULLBREAKER = define("hullbreaker", "Spawn rate multiplier for Hullbreaker (abyssal chasm). Default: 1.0");
        TRIPODFISH = define("tripodfish", "Spawn rate multiplier for Tripodfish (abyssal chasm). Default: 1.0");
        SEA_PIG = define("sea_pig", "Spawn rate multiplier for Sea Pig (abyssal chasm). Default: 1.0");
        GOSSAMER_WORM = define("gossamer_worm", "Spawn rate multiplier for Gossamer Worm (abyssal chasm). Default: 1.0");
        MINE_GUARDIAN = define("mine_guardian", "Spawn rate multiplier for Mine Guardian (abyssal chasm). Default: 1.0");
        BUILDER.pop();

        BUILDER.push("forlorn_hollows");
        GLOOMOTH = define("gloomoth", "Spawn rate multiplier for Gloomoth (forlorn hollows). Default: 1.0");
        UNDERZEALOT = define("underzealot", "Spawn rate multiplier for Underzealot (forlorn hollows). Default: 1.0");
        CORRODENT = define("corrodent", "Spawn rate multiplier for Corrodent (forlorn hollows). Default: 1.0");
        VESPER = define("vesper", "Spawn rate multiplier for Vesper (forlorn hollows). Default: 1.0");
        WATCHER = define("watcher", "Spawn rate multiplier for Watcher (forlorn hollows). Default: 1.0");
        FORSAKEN = define("forsaken", "Spawn rate multiplier for Forsaken (forlorn hollows). Default: 1.0");
        BUILDER.pop();

        BUILDER.push("candy_cavity");
        CANDICORN = define("candicorn", "Spawn rate multiplier for Candicorn (candy cavity). Default: 1.0");
        GUMMY_BEAR = define("gummy_bear", "Spawn rate multiplier for Gummy Bear (candy cavity). Default: 1.0");
        CANIAC = define("caniac", "Spawn rate multiplier for Caniac (candy cavity). Default: 1.0");
        GUMBEEPER = define("gumbeeper", "Spawn rate multiplier for Gumbeeper (candy cavity). Default: 1.0");
        GUM_WORM = define("gum_worm", "Spawn rate multiplier for Gum Worm (candy cavity). Default: 1.0");
        CARAMEL_CUBE = define("caramel_cube", "Spawn rate multiplier for Caramel Cube (candy cavity). Default: 1.0");
        LICOWITCH = define("licowitch", "Spawn rate multiplier for Licowitch (candy cavity). Default: 1.0");
        GINGERBREAD_MAN = define("gingerbread_man", "Spawn rate multiplier for Gingerbread Man (candy cavity). Default: 1.0");
        SWEETISH_FISH = define("sweetish_fish", "Spawn rate multiplier for Sweetish Fish (candy cavity). Default: 1.0");
        BUILDER.pop();

        BUILDER.push("special");
        LUXTRUCTOSAURUS = define("luxtructosaurus", "Spawn rate multiplier for Luxtructosaurus (surface boss). Default: 1.0");
        TREMORZILLA = define("tremorzilla", "Spawn rate multiplier for Tremorzilla (primordial boss). Default: 1.0");
        BUILDER.pop();

        BUILDER.pop(); // spawn_multipliers

        SPEC = BUILDER.build();

        MULTIPLIER_MAP.put("alexscaves:magnetron", MAGNETRON);
        MULTIPLIER_MAP.put("alexscaves:teletor", TELETOR);
        MULTIPLIER_MAP.put("alexscaves:boundroid", BOUNDROID);
        MULTIPLIER_MAP.put("alexscaves:ferrouslime", FERROUSLIME);
        MULTIPLIER_MAP.put("alexscaves:notor", NOTOR);

        MULTIPLIER_MAP.put("alexscaves:gammaroach", GAMMAROACH);
        MULTIPLIER_MAP.put("alexscaves:brainiac", BRAINIAC);
        MULTIPLIER_MAP.put("alexscaves:nucleeper", NUCLEEPER);
        MULTIPLIER_MAP.put("alexscaves:raycat", RAYCAT);
        MULTIPLIER_MAP.put("alexscaves:radgill", RADGILL);

        MULTIPLIER_MAP.put("alexscaves:subterranodon", SUBTERRANODON);
        MULTIPLIER_MAP.put("alexscaves:vallumraptor", VALLUMRAPTOR);
        MULTIPLIER_MAP.put("alexscaves:grottoceratops", GROTTOCERATOPS);
        MULTIPLIER_MAP.put("alexscaves:tremorsaurus", TREMORSAURUS);
        MULTIPLIER_MAP.put("alexscaves:relicheirus", RELICHEIRUS);
        MULTIPLIER_MAP.put("alexscaves:atlatitan", ATLATITAN);
        MULTIPLIER_MAP.put("alexscaves:trilocaris", TRILOCARIS);

        MULTIPLIER_MAP.put("alexscaves:deep_one", DEEP_ONE);
        MULTIPLIER_MAP.put("alexscaves:deep_one_knight", DEEP_ONE_KNIGHT);
        MULTIPLIER_MAP.put("alexscaves:deep_one_mage", DEEP_ONE_MAGE);
        MULTIPLIER_MAP.put("alexscaves:lanternfish", LANTERNFISH);
        MULTIPLIER_MAP.put("alexscaves:hullbreaker", HULLBREAKER);
        MULTIPLIER_MAP.put("alexscaves:tripodfish", TRIPODFISH);
        MULTIPLIER_MAP.put("alexscaves:sea_pig", SEA_PIG);
        MULTIPLIER_MAP.put("alexscaves:gossamer_worm", GOSSAMER_WORM);
        MULTIPLIER_MAP.put("alexscaves:mine_guardian", MINE_GUARDIAN);

        MULTIPLIER_MAP.put("alexscaves:gloomoth", GLOOMOTH);
        MULTIPLIER_MAP.put("alexscaves:underzealot", UNDERZEALOT);
        MULTIPLIER_MAP.put("alexscaves:corrodent", CORRODENT);
        MULTIPLIER_MAP.put("alexscaves:vesper", VESPER);
        MULTIPLIER_MAP.put("alexscaves:watcher", WATCHER);
        MULTIPLIER_MAP.put("alexscaves:forsaken", FORSAKEN);

        MULTIPLIER_MAP.put("alexscaves:candicorn", CANDICORN);
        MULTIPLIER_MAP.put("alexscaves:gummy_bear", GUMMY_BEAR);
        MULTIPLIER_MAP.put("alexscaves:caniac", CANIAC);
        MULTIPLIER_MAP.put("alexscaves:gumbeeper", GUMBEEPER);
        MULTIPLIER_MAP.put("alexscaves:gum_worm", GUM_WORM);
        MULTIPLIER_MAP.put("alexscaves:caramel_cube", CARAMEL_CUBE);
        MULTIPLIER_MAP.put("alexscaves:licowitch", LICOWITCH);
        MULTIPLIER_MAP.put("alexscaves:gingerbread_man", GINGERBREAD_MAN);
        MULTIPLIER_MAP.put("alexscaves:sweetish_fish", SWEETISH_FISH);

        MULTIPLIER_MAP.put("alexscaves:luxtructosaurus", LUXTRUCTOSAURUS);
        MULTIPLIER_MAP.put("alexscaves:tremorzilla", TREMORZILLA);
    }

    public static Map<String, ForgeConfigSpec.DoubleValue> entries() {
        return MULTIPLIER_MAP;
    }

    public static double getMultiplier(EntityType<?> entityType) {
        ForgeConfigSpec.DoubleValue config = getEntry(entityType);
        return config == null ? 1.0D : config.get();
    }

    private static ForgeConfigSpec.DoubleValue getEntry(EntityType<?> entityType) {
        ResourceLocation id = ForgeRegistries.ENTITY_TYPES.getKey(entityType);
        return id == null ? null : MULTIPLIER_MAP.get(id.toString());
    }

    @SubscribeEvent
    public static void onLoad(final ModConfigEvent event) {
        if (event.getConfig().getModId().equals(alexscavessaccuratemobspawn.MOD_ID)
                && event instanceof ModConfigEvent.Reloading) {
            SpawnEventHandler.onConfigReload();
            alexscavessaccuratemobspawn.LOGGER.info("Spawn multipliers config reloaded. Changes take effect for next spawns.");
        }
    }
}
