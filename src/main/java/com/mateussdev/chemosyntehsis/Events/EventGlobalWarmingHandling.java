package com.mateussdev.chemosyntehsis.Events;

import com.mateussdev.chemosyntehsis.Chemosynthesis;
import com.mateussdev.chemosyntehsis.Core.ModNetworking;
import com.mateussdev.chemosyntehsis.Systems.GlobalWarming.GlobalWarmingClientState;
import com.mateussdev.chemosyntehsis.Systems.GlobalWarming.GlobalWarmingConsequences;
import com.mateussdev.chemosyntehsis.Systems.GlobalWarming.GlobalWarmingData;
import com.mateussdev.chemosyntehsis.Systems.GlobalWarming.GlobalWarmingPacket;
import com.mateussdev.chemosyntehsis.Util.StaticSiliconiteMethods;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import it.unimi.dsi.fastutil.longs.LongSet;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.level.ChunkEvent;
import net.minecraftforge.event.server.ServerStoppedEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.network.PacketDistributor;
import org.openjdk.nashorn.internal.objects.Global;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

@Mod.EventBusSubscriber(modid = Chemosynthesis.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public class EventGlobalWarmingHandling
{
    //Constants
    private static final int ALL_HELL_BREAKS_LOOSE = 500;
    private static final int GLOBAL_WARMING_EFFECT_SPEED = 1;
    private static final int MIN_RADIUS = 5;

    //Packet thingamajigs
    private static final Map<ResourceKey<Level>, Float> lastSent = new HashMap<>();


    @SubscribeEvent
    public static void onLogin(PlayerEvent.PlayerLoggedInEvent e) {
        if (!(e.getEntity() instanceof ServerPlayer player)) return;
        for (ServerLevel level : player.server.getAllLevels()) {
            float pts = GlobalWarmingData.get(level).getPoints();
            ModNetworking.CHANNEL.send(PacketDistributor.PLAYER.with(() -> player),
                    new GlobalWarmingPacket(level.dimension(), pts));
        }
    }

    @SubscribeEvent
    public static void onServerTick(TickEvent.ServerTickEvent e) {
        if (e.phase != TickEvent.Phase.END) return;
        boolean syncTick = e.getServer().getTickCount() % 40 == 0;

        for (ServerLevel slvl : e.getServer().getAllLevels()) {
            float pts = GlobalWarmingData.get(slvl).getPoints();

            if (syncTick) {
                Float prev = lastSent.get(slvl.dimension());
                if (prev == null || prev != pts) {
                    lastSent.put(slvl.dimension(), pts);
                    ModNetworking.CHANNEL.send(PacketDistributor.ALL.noArg(),
                            new GlobalWarmingPacket(slvl.dimension(), pts));
                }
            }
        }
    }

    @SubscribeEvent
    public static void onServerStopped(ServerStoppedEvent e) {
        lastSent.clear();
    }

    //Global warming effects
    @SubscribeEvent
    public static void onLevelTick(TickEvent.LevelTickEvent e) {
        if (e.phase != TickEvent.Phase.END || !(e.level instanceof ServerLevel level)) return;

        float pts = GlobalWarmingData.get(level).getPoints();
        if (pts < ALL_HELL_BREAKS_LOOSE) return;

        if (pts >= 20000 && level.getGameTime() % 4 == 0) {
            for (ServerPlayer player : level.players()) GlobalWarmingConsequences.spawnBoilingSteam(level, player);
        }

        int speed = GLOBAL_WARMING_EFFECT_SPEED;
        int radius = Math.min(MIN_RADIUS,
                level.getServer().getPlayerList().getSimulationDistance());

        LongSet visited = new LongOpenHashSet();
        for (ServerPlayer player : level.players()) {
            ChunkPos c = player.chunkPosition();
            for (int dx = -radius; dx <= radius; dx++) {
                for (int dz = -radius; dz <= radius; dz++) {
                    int cx = c.x + dx, cz = c.z + dz;
                    long key = ChunkPos.asLong(cx, cz);
                    if (!visited.add(key) || !level.shouldTickBlocksAt(key)) continue;
                    LevelChunk chunk = level.getChunkSource().getChunkNow(cx, cz);
                    if (chunk != null) tickChunk(level, chunk, pts, speed);
                }
            }
        }
    }

    private static void tickChunk(ServerLevel level, LevelChunk chunk, float pts, int speed) {
        RandomSource rnd = level.random;
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        int minX = chunk.getPos().getMinBlockX(), minZ = chunk.getPos().getMinBlockZ();

        LevelChunkSection[] sections = chunk.getSections();
        for (int i = 0; i < sections.length; i++) {
            LevelChunkSection section = sections[i];
            if (section.hasOnlyAir() || !isSectionRelevant(section, pts)) continue;
            int baseY = SectionPos.sectionToBlockCoord(chunk.getSectionYFromSectionIndex(i));
            for (int s = 0; s < speed; s++) {
                int x = rnd.nextInt(16), y = rnd.nextInt(16), z = rnd.nextInt(16);
                BlockState state = section.getBlockState(x, y, z);
                pos.set(minX + x, baseY + y, minZ + z);
                applyEffects(level, pos, state, pts, false);
            }
        }
    }

    private static boolean isSectionRelevant(LevelChunkSection section, float pts) {
        //Melting ice:
        boolean relevant = false;

        if(pts >= 500) {
            relevant = relevant || GlobalWarmingConsequences.isSectionMeltIceRelevant(section);
        }

        //Scorching:
        if(pts >= 10000) {
            relevant = relevant || GlobalWarmingConsequences.isSectionScorchRelevant(section);
        }

        return relevant;
    }

    private static void applyEffects(ServerLevel level, BlockPos.MutableBlockPos pos, BlockState state, float pts, boolean surface) {
        if(pts >= 500) {
            GlobalWarmingConsequences.meltIce(level, pos, state, pts, surface);
        }
        if(pts >= 2500) {
            GlobalWarmingConsequences.dryFarmland(level, pos, state, pts, surface);
        }
        if(pts >= 10000) {
            GlobalWarmingConsequences.scorchBlocks(level, pos, state, pts, surface);
        }
    }

    //Boiling
    @SubscribeEvent
    public static void onLivingTick(LivingEvent.LivingTickEvent e) {
        LivingEntity entity = e.getEntity();
        if(entity.tickCount % 40 != 0) return;
        if(!(entity.level() instanceof ServerLevel slvl)) return;
        if(!entity.isInWater() || !entity.isUnderWater()) return;
        if(GlobalWarmingData.get(slvl).getPoints() < 20000) return;

        entity.hurt(slvl.damageSources().inFire(), 2.0f);
    }
}
