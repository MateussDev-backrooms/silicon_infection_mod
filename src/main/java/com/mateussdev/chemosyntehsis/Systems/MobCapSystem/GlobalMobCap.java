package com.mateussdev.chemosyntehsis.Systems.MobCapSystem;

import com.mateussdev.chemosyntehsis.Chemosynthesis;
import com.mateussdev.chemosyntehsis.Core.ModEntities;
import com.mateussdev.chemosyntehsis.Entities.generic.BaseSiliconite;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.entity.EntityLeaveLevelEvent;
import net.minecraftforge.event.server.ServerStoppedEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.*;

@Mod.EventBusSubscriber(modid = Chemosynthesis.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class GlobalMobCap {

    public static final int GENERAL_CAP = 400;

    //TODO: Convert this to the individual mob map
    public static final int BULB_CAP = 180;

    private static Map<EntityType<?>, Integer> caps;

    private static Map<EntityType<?>, Integer> caps() {
        if (caps == null) {
            Map<EntityType<?>, Integer> map = new HashMap<>();
            map.put(ModEntities.VEG_BULB.get(), BULB_CAP);
            //More mobs added here
            //TODO: Config config
            caps = map;
        }
        return caps;
    }

    public static int capFor(EntityType<?> type) {
        return caps().getOrDefault(type, Integer.MAX_VALUE);
    }

    private static final Map<ResourceKey<Level>, Map<EntityType<?>, Set<BaseSiliconite>>> TRACKED = new HashMap<>();

    private static Map<EntityType<?>, Set<BaseSiliconite>> forLevel(Level level) {
        return TRACKED.computeIfAbsent(level.dimension(), k -> new HashMap<>());
    }

    @SubscribeEvent
    public static void onJoin(EntityJoinLevelEvent e) {
        if (e.getLevel().isClientSide() || !(e.getEntity() instanceof BaseSiliconite mob)) return;
        forLevel(e.getLevel())
                .computeIfAbsent(mob.getType(), k -> Collections.newSetFromMap(new IdentityHashMap<>()))
                .add(mob);
    }

    @SubscribeEvent
    public static void onLeave(EntityLeaveLevelEvent e) {
        if (e.getLevel().isClientSide() || !(e.getEntity() instanceof BaseSiliconite mob)) return;
        Set<BaseSiliconite> set = forLevel(e.getLevel()).get(mob.getType());
        if (set != null) set.remove(mob);
    }

    @SubscribeEvent
    public static void onServerStopped(ServerStoppedEvent e) {
        TRACKED.clear();
    }

    public static int count(ServerLevel level, EntityType<?> type) {
        Set<BaseSiliconite> set = forLevel(level).get(type);
        return set == null ? 0 : set.size();
    }

    public static int countAll(ServerLevel level) {
        int total = 0;
        for (Set<BaseSiliconite> set : forLevel(level).values()) total += set.size();
        return total;
    }

    public static boolean canSpawnUnique(ServerLevel level, EntityType<?> type, int maxCount) {
        if(maxCount > capFor(type)) return count(level, type) < maxCount;
        return count(level, type) < capFor(type);
    }

    public static boolean canSpawnGeneral(ServerLevel level, int maxCount) {
        return countAll(level) < GENERAL_CAP;
    }
}
