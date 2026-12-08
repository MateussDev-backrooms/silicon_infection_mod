package com.mateussdev.chemosyntehsis.Events;

import com.mateussdev.chemosyntehsis.Chemosynthesis;
import com.mateussdev.chemosyntehsis.Core.ModEntities;
import com.mateussdev.chemosyntehsis.Systems.GlobalWarming.GlobalWarmingData;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraftforge.event.entity.SpawnPlacementRegisterEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = Chemosynthesis.MODID, bus = Mod.EventBusSubscriber.Bus.MOD)
public class EventMobSpawnPlacements {
    private static final int MAX_Y = 20;

    public static final SpawnRule EARLY_GAME = new SpawnRule( 2, 3, 0);
    public static final SpawnRule OFFENCE = new SpawnRule( 2, 3, 1);
    public static final SpawnRule OFFENCE2 = new SpawnRule( 2, 3, 2);
    public static final SpawnRule TETHERED = new SpawnRule( 2, 3, 3);

    @SubscribeEvent
    public static void registerMobSpawning(SpawnPlacementRegisterEvent event) {
        event.register(
                ModEntities.VEG_BULB.get(),
                SpawnPlacements.Type.ON_GROUND,
                Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                (type, level, reason, pos, random) ->
                        EARLY_GAME.shouldSpawn(level.getLevel(), pos, random, reason)
                                && Mob.checkMobSpawnRules(type, level, reason, pos, random),
                SpawnPlacementRegisterEvent.Operation.REPLACE
        );
        event.register(
                ModEntities.SILICON_ROLLER.get(),
                SpawnPlacements.Type.ON_GROUND,
                Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                (type, level, reason, pos, random) ->
                        OFFENCE.shouldSpawn(level.getLevel(), pos, random, reason)
                                && Mob.checkMobSpawnRules(type, level, reason, pos, random),
                SpawnPlacementRegisterEvent.Operation.REPLACE
        );
        event.register(
                ModEntities.CLUSTER_OF_FLESH.get(),
                SpawnPlacements.Type.ON_GROUND,
                Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                (type, level, reason, pos, random) ->
                        OFFENCE2.shouldSpawn(level.getLevel(), pos, random, reason)
                                && Mob.checkMobSpawnRules(type, level, reason, pos, random),
                SpawnPlacementRegisterEvent.Operation.REPLACE
        );
        event.register(
                ModEntities.TETH_COW.get(),
                SpawnPlacements.Type.ON_GROUND,
                Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                (type, level, reason, pos, random) ->
                        TETHERED.shouldSpawn(level.getLevel(), pos, random, reason)
                                && Mob.checkMobSpawnRules(type, level, reason, pos, random),
                SpawnPlacementRegisterEvent.Operation.REPLACE
        );
        event.register(
                ModEntities.TETH_SHEEP.get(),
                SpawnPlacements.Type.ON_GROUND,
                Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                (type, level, reason, pos, random) ->
                        TETHERED.shouldSpawn(level.getLevel(), pos, random, reason)
                                && Mob.checkMobSpawnRules(type, level, reason, pos, random),
                SpawnPlacementRegisterEvent.Operation.REPLACE
        );
        event.register(
                ModEntities.TETH_PIG.get(),
                SpawnPlacements.Type.ON_GROUND,
                Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                (type, level, reason, pos, random) ->
                        TETHERED.shouldSpawn(level.getLevel(), pos, random, reason)
                                && Mob.checkMobSpawnRules(type, level, reason, pos, random),
                SpawnPlacementRegisterEvent.Operation.REPLACE
        );
        event.register(
                ModEntities.TETH_ZOMBIE.get(),
                SpawnPlacements.Type.ON_GROUND,
                Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                (type, level, reason, pos, random) ->
                        TETHERED.shouldSpawn(level.getLevel(), pos, random, reason)
                                && Mob.checkMobSpawnRules(type, level, reason, pos, random),
                SpawnPlacementRegisterEvent.Operation.REPLACE
        );
        event.register(
                ModEntities.TETH_SKELETON.get(),
                SpawnPlacements.Type.ON_GROUND,
                Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                (type, level, reason, pos, random) ->
                        TETHERED.shouldSpawn(level.getLevel(), pos, random, reason)
                                && Mob.checkMobSpawnRules(type, level, reason, pos, random),
                SpawnPlacementRegisterEvent.Operation.REPLACE
        );
        event.register(
                ModEntities.TETH_VILLAGER.get(),
                SpawnPlacements.Type.ON_GROUND,
                Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                (type, level, reason, pos, random) ->
                        TETHERED.shouldSpawn(level.getLevel(), pos, random, reason)
                                && Mob.checkMobSpawnRules(type, level, reason, pos, random),
                SpawnPlacementRegisterEvent.Operation.REPLACE
        );
        event.register(
                ModEntities.TETH_ENDERMAN.get(),
                SpawnPlacements.Type.ON_GROUND,
                Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                (type, level, reason, pos, random) ->
                        TETHERED.shouldSpawn(level.getLevel(), pos, random, reason)
                                && Mob.checkMobSpawnRules(type, level, reason, pos, random),
                SpawnPlacementRegisterEvent.Operation.REPLACE
        );
    }



    private static class SpawnRule {
        public int canSpawnAfter;
        public int spawnAnywhereAfter;
        public int dontRequireDarknessAfter;

        public SpawnRule(int spawnAnywhereAfter, int dontRequireDarknessAfter, int canSpawnAfter) {
            this.canSpawnAfter = canSpawnAfter;
            this.spawnAnywhereAfter = spawnAnywhereAfter;
            this.dontRequireDarknessAfter = dontRequireDarknessAfter;
        }

        public boolean shouldSpawn(ServerLevel slvl, BlockPos pos, RandomSource random, MobSpawnType reason) {
            if(reason != MobSpawnType.NATURAL) return false;
            GlobalWarmingData data = GlobalWarmingData.get(slvl);
            int phaseIndex = data.getPhase();
            int spawnBelow = slvl.getSeaLevel();
            if(phaseIndex < canSpawnAfter) return false;

            boolean flag1 = phaseIndex < dontRequireDarknessAfter;
            boolean flag2 = phaseIndex < spawnAnywhereAfter;

            boolean shouldSpawn = true;

            if(flag2) shouldSpawn = shouldSpawn && pos.getY() < spawnBelow;
            if(flag1) shouldSpawn = shouldSpawn && Monster.isDarkEnoughToSpawn(slvl, pos, random);

            return shouldSpawn;
        }
    }
}
