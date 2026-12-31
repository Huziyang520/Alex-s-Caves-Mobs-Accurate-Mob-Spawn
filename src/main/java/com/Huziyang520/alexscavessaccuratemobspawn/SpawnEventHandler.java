package com.Huziyang520.alexscavessaccuratemobspawn;

import com.Huziyang520.alexscavessaccuratemobspawn.spawn.ExtraSpawnDriver;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.WorldGenRegion;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.entity.living.MobSpawnEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.Collections;
import java.util.Map;
import java.util.Queue;
import java.util.Set;
import java.util.WeakHashMap;
import java.util.concurrent.ConcurrentLinkedQueue;

@Mod.EventBusSubscriber(modid = alexscavessaccuratemobspawn.MOD_ID)
public final class SpawnEventHandler {

    private static final int MAX_PENDING = 4096;
    private static final Map<Entity, MobSpawnType> ORIGINS = Collections.synchronizedMap(new WeakHashMap<>());
    private static final Set<Entity> MODULE_SPAWNS = Collections.synchronizedSet(Collections.newSetFromMap(new WeakHashMap<>()));
    private static final Set<Entity> PRE_JUDGED = Collections.synchronizedSet(Collections.newSetFromMap(new WeakHashMap<>()));
    private static final Set<Entity> WORLDGEN_CREATED = Collections.synchronizedSet(Collections.newSetFromMap(new WeakHashMap<>()));
    private static final ThreadLocal<Integer> WORLDGEN_DEPTH = ThreadLocal.withInitial(() -> 0);
    private static final ThreadLocal<Boolean> MODULE_CHECK = ThreadLocal.withInitial(() -> false);
    private static final Queue<PendingExtra> PENDING = new ConcurrentLinkedQueue<>();

    private SpawnEventHandler() {
    }

    public static void beginModuleSpawn(Mob mob) {
        MODULE_SPAWNS.add(mob);
    }

    public static void endModuleSpawn(Mob mob) {
        MODULE_SPAWNS.remove(mob);
    }

    public static void beginModuleCheck() {
        MODULE_CHECK.set(true);
    }

    public static void endModuleCheck() {
        MODULE_CHECK.set(false);
    }

    public static void beginWorldgenSpawn() {
        WORLDGEN_DEPTH.set(WORLDGEN_DEPTH.get() + 1);
    }

    public static void endWorldgenSpawn() {
        WORLDGEN_DEPTH.set(Math.max(0, WORLDGEN_DEPTH.get() - 1));
    }

    public static void recordWorldgenCreated(Entity entity) {
        if (entity != null && WORLDGEN_DEPTH.get() > 0 && !MODULE_CHECK.get()) {
            WORLDGEN_CREATED.add(entity);
        }
    }

    public static void recordOrigin(Mob mob, MobSpawnType type) {
        if (mob != null && type != null) {
            ORIGINS.put(mob, type);
        }
    }

    @SubscribeEvent
    public static void onPositionCheck(MobSpawnEvent.PositionCheck event) {
        if (!MODULE_CHECK.get()) {
            recordOrigin(event.getEntity(), event.getSpawnType());
        }
    }

    @SubscribeEvent
    public static void onEntityJoinLevel(EntityJoinLevelEvent event) {
        if (event.getLevel().isClientSide() || event.loadedFromDisk()) {
            return;
        }
        if (!(event.getEntity() instanceof Mob mob) || MODULE_SPAWNS.contains(mob)) {
            return;
        }
        MobSpawnType origin = ORIGINS.remove(mob);
        if (origin == null && (WORLDGEN_DEPTH.get() > 0 || WORLDGEN_CREATED.remove(mob))) {
            origin = MobSpawnType.CHUNK_GENERATION;
        }
        if (PRE_JUDGED.remove(mob)) {
            return;
        }
        applyNaturalFrequency(event, mob, origin);
    }

    public static boolean shouldVoidBeforeAdding(Mob mob, net.minecraft.world.level.LevelAccessor level,
                                                 MobSpawnType spawnType) {
        if (MODULE_CHECK.get() || MODULE_SPAWNS.contains(mob) || !isNatural(spawnType)) {
            return false;
        }
        double multiplier = Config.getMultiplier(mob.getType());
        if (multiplier == 1.0D) {
            return false;
        }
        if (multiplier <= 0.0D) {
            return true;
        }
        if (multiplier < 1.0D) {
            boolean cancel = mob.getRandom().nextDouble() > multiplier;
            if (!cancel) {
                PRE_JUDGED.add(mob);
            }
            return cancel;
        }
        queueExtraSpawns(level, mob, multiplier);
        PRE_JUDGED.add(mob);
        return false;
    }

    private static boolean applyNaturalFrequency(EntityJoinLevelEvent event, Mob mob, MobSpawnType origin) {
        if (!isNatural(origin)) {
            return false;
        }
        double multiplier = Config.getMultiplier(mob.getType());
        if (multiplier == 1.0D) {
            return false;
        }
        if (multiplier <= 0.0D) {
            event.setCanceled(true);
            return true;
        }
        if (multiplier < 1.0D) {
            if (mob.getRandom().nextDouble() > multiplier) {
                event.setCanceled(true);
                return true;
            }
            return false;
        }
        queueExtraSpawns(event.getLevel(), mob, multiplier);
        return false;
    }

    private static void queueExtraSpawns(net.minecraft.world.level.LevelAccessor level, Mob mob,
                                         double multiplier) {
        int extra = Mth.floor(multiplier) - 1;
        if (mob.getRandom().nextDouble() < (multiplier - Mth.floor(multiplier))) {
            extra++;
        }
        extra = Math.min(extra, Config.MAX_EXTRA_COPIES.get());
        if (extra <= 0) {
            return;
        }
        ServerLevel serverLevel = asServerLevel(level);
        if (serverLevel != null && PENDING.size() < MAX_PENDING) {
            PENDING.add(new PendingExtra(serverLevel, mob.getType(), mob.blockPosition().immutable(), extra));
        }
    }

    @SubscribeEvent
    public static void onServerTick(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        int budget = Config.MAX_EXTRA_ATTEMPTS_PER_TICK.get();
        for (int i = 0; i < budget; i++) {
            PendingExtra task = PENDING.poll();
            if (task == null) {
                return;
            }
            ExtraSpawnDriver.spawnExtra(task.level, task.type, task.anchor, task.count);
        }
    }

    private static boolean isNatural(MobSpawnType type) {
        return type == MobSpawnType.NATURAL || type == MobSpawnType.CHUNK_GENERATION || type == MobSpawnType.STRUCTURE;
    }

    private static ServerLevel asServerLevel(net.minecraft.world.level.LevelAccessor level) {
        if (level instanceof ServerLevel serverLevel) {
            return serverLevel;
        }
        if (level instanceof WorldGenRegion region) {
            return region.getLevel();
        }
        return null;
    }

    private record PendingExtra(ServerLevel level, EntityType<?> type, BlockPos anchor, int count) {
    }
}
