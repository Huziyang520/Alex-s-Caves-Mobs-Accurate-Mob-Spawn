package com.Huziyang520.alexscavessaccuratemobspawn;

import com.Huziyang520.alexscavessaccuratemobspawn.spawn.ExtraSpawnDriver;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.WorldGenRegion;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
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
    private static final int PENDING_PER_TICK = 8;
    private static final ThreadLocal<Boolean> SPAWNING_COPY = ThreadLocal.withInitial(() -> false);
    private static final Map<Entity, MobSpawnType> ORIGINS = Collections.synchronizedMap(new WeakHashMap<>());
    private static final Set<Entity> MODULE_SPAWNS = Collections.synchronizedSet(Collections.newSetFromMap(new WeakHashMap<>()));
    private static final Set<Entity> PRE_JUDGED = Collections.synchronizedSet(Collections.newSetFromMap(new WeakHashMap<>()));
    private static final Set<Entity> WORLDGEN_CREATED = Collections.synchronizedSet(Collections.newSetFromMap(new WeakHashMap<>()));
    private static final ThreadLocal<Integer> WORLDGEN_DEPTH = ThreadLocal.withInitial(() -> 0);
    private static final Queue<PendingExtra> PENDING = new ConcurrentLinkedQueue<>();

    private SpawnEventHandler() {
    }

    public static void beginModuleSpawn(Mob mob) {
        MODULE_SPAWNS.add(mob);
    }

    public static void endModuleSpawn(Mob mob) {
        MODULE_SPAWNS.remove(mob);
    }

    public static void beginWorldgenSpawn() {
        WORLDGEN_DEPTH.set(WORLDGEN_DEPTH.get() + 1);
    }

    public static void endWorldgenSpawn() {
        WORLDGEN_DEPTH.set(Math.max(0, WORLDGEN_DEPTH.get() - 1));
    }

    public static void recordWorldgenCreated(Entity entity) {
        if (entity != null && WORLDGEN_DEPTH.get() > 0) {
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
        recordOrigin(event.getEntity(), event.getSpawnType());
    }

    @SubscribeEvent
    public static void onEntityJoinLevel(EntityJoinLevelEvent event) {
        if (event.getLevel().isClientSide()) {
            return;
        }
        if (!(event.getEntity() instanceof Mob mob)) {
            return;
        }
        MobSpawnType origin = ORIGINS.remove(mob);
        if (origin == null && (WORLDGEN_DEPTH.get() > 0 || WORLDGEN_CREATED.remove(mob))) {
            origin = MobSpawnType.CHUNK_GENERATION;
        }
        if (PRE_JUDGED.remove(mob)) {
            if (!MODULE_SPAWNS.contains(mob)) {
                applyMultiplier(event, mob);
            }
            return;
        }
        if (!MODULE_SPAWNS.contains(mob) && applyNaturalFrequency(event, mob, origin)) {
            return;
        }
        applyMultiplier(event, mob);
    }

    public static boolean shouldVoidBeforeAdding(Mob mob, net.minecraft.world.level.LevelAccessor level,
                                                 MobSpawnType spawnType) {
        if (!isNatural(spawnType)) {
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
            return mob.getRandom().nextDouble() > multiplier;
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
        extra = Math.min(extra, ExtraSpawnDriver.MAX_EXTRA_PER_SPAWN);
        if (extra <= 0) {
            return;
        }
        ServerLevel serverLevel = asServerLevel(level);
        if (serverLevel != null && PENDING.size() < MAX_PENDING) {
            PENDING.add(new PendingExtra(serverLevel, mob.getType(), mob.blockPosition().immutable(), extra));
        }
    }

    private static void applyMultiplier(EntityJoinLevelEvent event, Mob mob) {
        if (SPAWNING_COPY.get()) {
            return;
        }
        if (!(event.getLevel() instanceof ServerLevel level)) {
            return;
        }
        CompoundTag tag = new CompoundTag();
        mob.saveWithoutId(tag);
        PENDING.add(new PendingCopies(level, mob.getType(), mob.blockPosition().immutable(), tag,
                Config.getMultiplier(mob.getType())));
    }

    @SubscribeEvent
    public static void onServerTick(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        int budget = Math.min(Config.MAX_EXTRA_ATTEMPTS_PER_TICK.get(), PENDING_PER_TICK + 8);
        for (int i = 0; i < budget; i++) {
            Object task = PENDING.poll();
            if (task == null) {
                return;
            }
            if (task instanceof PendingExtra extra) {
                ExtraSpawnDriver.spawnExtra(extra.level, extra.type, extra.anchor, extra.count);
            } else if (task instanceof PendingCopies copies) {
                spawnCopies(copies);
            }
        }
    }

    private static void spawnCopies(PendingCopies task) {
        if (task.multiplier <= 1.0D) {
            return;
        }
        int copies = Math.min((int) task.multiplier - 1, Config.MAX_EXTRA_COPIES.get());
        if (task.multiplier - (int) task.multiplier > 0.0D && levelRandom(task.level).nextDouble() < task.multiplier - (int) task.multiplier) {
            copies++;
        }
        if (copies <= 0) {
            return;
        }
        SPAWNING_COPY.set(true);
        try {
            for (int i = 0; i < copies; i++) {
                Entity created = task.type.create(task.level);
                if (!(created instanceof Mob copy)) {
                    if (created != null) {
                        created.discard();
                    }
                    continue;
                }
                copy.load(task.tag);
                copy.moveTo(task.pos.getX() + 0.5D + (task.level.random.nextDouble() - 0.5D) * 2.0D,
                        task.pos.getY() + 0.5D, task.pos.getZ() + 0.5D + (task.level.random.nextDouble() - 0.5D) * 2.0D,
                        task.level.random.nextFloat() * 360.0F, 0.0F);
                beginModuleSpawn(copy);
                try {
                    if (task.level.addFreshEntity(copy)) {
                        ExtraSpawnDriver.markExtra(copy);
                    }
                } finally {
                    endModuleSpawn(copy);
                }
            }
        } finally {
            SPAWNING_COPY.set(false);
        }
    }

    private static net.minecraft.util.RandomSource levelRandom(ServerLevel level) {
        return level.random;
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

    private record PendingExtra(ServerLevel level, net.minecraft.world.entity.EntityType<?> type,
                                BlockPos anchor, int count) {
    }

    private record PendingCopies(ServerLevel level, net.minecraft.world.entity.EntityType<?> type,
                                 BlockPos pos, CompoundTag tag, double multiplier) {
    }
}
