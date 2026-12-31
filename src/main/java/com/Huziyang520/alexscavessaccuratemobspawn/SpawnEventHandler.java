package com.Huziyang520.alexscavessaccuratemobspawn;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.biome.MobSpawnSettings;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.MobSpawnEvent;
import net.minecraftforge.event.world.WorldEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.server.ServerLifecycleHooks;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Queue;
import java.util.Set;
import java.util.UUID;
import java.util.WeakHashMap;

@Mod.EventBusSubscriber(modid = alexscavessaccuratemobspawn.MOD_ID)
public class SpawnEventHandler {

    private static final ThreadLocal<Boolean> SPAWNING_COPY = ThreadLocal.withInitial(() -> false);

    private static final Map<ServerLevel, PendingState> PENDING = new WeakHashMap<>();
    private static final Map<ServerLevel, Set<UUID>> TRACKED = new WeakHashMap<>();

    @SubscribeEvent
    public static void onFinalizeSpawn(MobSpawnEvent.FinalizeSpawn event) {
        if (SPAWNING_COPY.get() || !isNatural(event.getSpawnType())) {
            return;
        }
        Mob mob = event.getEntity();
        double multiplier = Config.getMultiplier(mob.getType());
        if (multiplier == 1.0D) {
            return;
        }

        if (multiplier <= 0.0D) {
            event.setSpawnCancelled(true);
            return;
        }
        if (multiplier < 1.0D && mob.getRandom().nextDouble() > multiplier) {
            event.setSpawnCancelled(true);
            return;
        }

        if (multiplier > 1.0D && event.getLevel() instanceof ServerLevel level) {
            CompoundTag tag = new CompoundTag();
            mob.saveWithoutId(tag);
            PENDING.computeIfAbsent(level, k -> new PendingState()).queue.add(new PendingSpawn(
                    mob.getType(),
                    mob.blockPosition().immutable(),
                    event.getDifficulty(),
                    event.getSpawnData(),
                    event.getSpawnType(),
                    multiplier,
                    tag));
        }
    }

    @SubscribeEvent
    public static void onServerTick(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        int budget = Config.MAX_EXTRA_ATTEMPTS_PER_TICK.get();
        var server = ServerLifecycleHooks.getCurrentServer();
        if (server == null) {
            return;
        }
        for (ServerLevel level : server.getAllLevels()) {
            Set<UUID> tracked = TRACKED.computeIfAbsent(level, k -> new HashSet<>());
            tracked.removeIf(id -> level.getEntity(id) == null);
            PendingState state = PENDING.get(level);
            if (state == null) {
                continue;
            }
            int used = 0;
            while (used < budget && !state.queue.isEmpty()) {
                PendingSpawn pending = state.queue.poll();
                used += processPending(level, pending, tracked);
            }
        }
    }

    @SubscribeEvent
    public static void onWorldUnload(WorldEvent.Unload event) {
        if (event.getWorld() instanceof ServerLevel level) {
            PENDING.remove(level);
            TRACKED.remove(level);
        }
    }

    public static void onConfigReload() {
        SpawnWeightManager.apply();
    }

    private static boolean isNatural(MobSpawnType type) {
        return type == MobSpawnType.NATURAL || type == MobSpawnType.CHUNK_GENERATION || type == MobSpawnType.STRUCTURE;
    }

    private static int processPending(ServerLevel level, PendingSpawn pending, Set<UUID> tracked) {
        int radius = Config.EXTRA_SPAWN_RADIUS.get();
        int nearby = 0;
        for (Entity entity : level.getEntities(pending.type, new AABB(pending.pos).inflate(radius),
                e -> tracked.contains(e.getUUID()))) {
            if (++nearby >= Config.MAX_NEARBY_EXTRA_MOBS.get()) {
                return 1;
            }
        }

        int groupBudget = Config.MAX_EXTRA_GROUP_SIZE.get();
        int copies = Math.min((int) pending.multiplier - 1, Config.MAX_EXTRA_COPIES.get(), groupBudget);
        if (RandomSource.create().nextDouble() < pending.multiplier - (int) pending.multiplier && copies < groupBudget) {
            copies++;
        }
        if (copies <= 0) {
            return 1;
        }

        MobSpawnSettings settings = level.getBiome(pending.pos).value().getMobSettings();
        List<MobSpawnSettings.SpawnerData> entries = new ArrayList<>();
        for (MobCategory category : MobCategory.values()) {
            for (MobSpawnSettings.SpawnerData data : settings.getMobs(category).unwrap()) {
                if (data.type == pending.type) {
                    entries.add(data);
                }
            }
        }
        if (entries.isEmpty()) {
            return 1;
        }

        int attempts = 0;
        for (int i = 0; i < copies; i++) {
            MobSpawnSettings.SpawnerData data = entries.get(level.random.nextInt(entries.size()));
            if (!trySpawnCopy(level, pending, data, radius, tracked)) {
                attempts++;
            }
        }
        return attempts;
    }

    private static boolean trySpawnCopy(ServerLevel level, PendingSpawn pending, MobSpawnSettings.SpawnerData data,
                                        int radius, Set<UUID> tracked) {
        int x = pending.pos.getX() + level.random.nextInt(radius * 2 + 1) - radius;
        int z = pending.pos.getZ() + level.random.nextInt(radius * 2 + 1) - radius;
        int y = pending.pos.getY() + level.random.nextInt(7) - 3;
        BlockPos pos = new BlockPos(x, y, z);
        ChunkPos chunkPos = new ChunkPos(pos);
        if (!level.hasChunk(chunkPos.x, chunkPos.z)) {
            return false;
        }

        EntityType<?> type = pending.type;
        SpawnPlacements.Type placement = SpawnPlacements.getPlacementType(type);
        if (!SpawnPlacements.isSpawnPositionOk(placement, level, pos, type)
                || !SpawnPlacements.checkSpawnRules(type, level, pending.spawnType, pos, level.random)
                || !level.noCollision(type.getAABB(pos.getX() + 0.5D, pos.getY(), pos.getZ() + 0.5D))) {
            return false;
        }

        Entity created = type.create(level);
        if (!(created instanceof Mob copy)) {
            return false;
        }
        copy.moveTo(pos.getX() + 0.5D, pos.getY(), pos.getZ() + 0.5D,
                level.random.nextFloat() * 360.0F, 0.0F);
        copy.load(pending.tag);
        copy.moveTo(pos.getX() + 0.5D, pos.getY(), pos.getZ() + 0.5D,
                level.random.nextFloat() * 360.0F, 0.0F);
        SPAWNING_COPY.set(true);
        boolean added;
        try {
            copy.finalizeSpawn(level, pending.difficulty, pending.spawnType, pending.spawnData, null);
            added = level.addFreshEntity(copy);
        } finally {
            SPAWNING_COPY.set(false);
        }
        if (!added) {
            return false;
        }
        tracked.add(copy.getUUID());
        return true;
    }

    private static final class PendingState {
        final Queue<PendingSpawn> queue = new ArrayDeque<>();
    }

    private static final class PendingSpawn {
        final EntityType<?> type;
        final BlockPos pos;
        final DifficultyInstance difficulty;
        final SpawnGroupData spawnData;
        final MobSpawnType spawnType;
        final double multiplier;
        final CompoundTag tag;

        PendingSpawn(EntityType<?> type, BlockPos pos, DifficultyInstance difficulty, SpawnGroupData spawnData,
                     MobSpawnType spawnType, double multiplier, CompoundTag tag) {
            this.type = type;
            this.pos = pos;
            this.difficulty = difficulty;
            this.spawnData = spawnData;
            this.spawnType = spawnType;
            this.multiplier = multiplier;
            this.tag = tag;
        }
    }
}
