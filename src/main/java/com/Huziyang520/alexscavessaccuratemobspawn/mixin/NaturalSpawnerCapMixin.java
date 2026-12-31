package com.Huziyang520.alexscavessaccuratemobspawn.mixin;

import com.Huziyang520.alexscavessaccuratemobspawn.spawn.ExtraSpawnDriver;
import net.minecraft.world.entity.Entity;
import net.minecraft.server.level.ServerChunkCache;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

import java.util.ArrayList;
import java.util.List;

@Mixin(ServerChunkCache.class)
public abstract class NaturalSpawnerCapMixin {

    @ModifyArg(method = "tick", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/level/NaturalSpawner;createState(ILjava/lang/Iterable;Lnet/minecraft/world/level/NaturalSpawner$ChunkGetter;Lnet/minecraft/world/level/LocalMobCapCalculator;)Lnet/minecraft/world/level/NaturalSpawner$SpawnState;",
            remap = true), index = 1)
    private static Iterable<Entity> filterOurExtras(Iterable<Entity> entities) {
        List<Entity> filtered = new ArrayList<>();
        for (Entity entity : entities) {
            if (!ExtraSpawnDriver.isExtra(entity)) {
                filtered.add(entity);
            }
        }
        return filtered;
    }
}
