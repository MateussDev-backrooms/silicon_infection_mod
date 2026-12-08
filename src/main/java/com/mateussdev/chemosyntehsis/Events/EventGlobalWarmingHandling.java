package com.mateussdev.chemosyntehsis.Events;

import com.mateussdev.chemosyntehsis.Chemosynthesis;
import com.mateussdev.chemosyntehsis.Core.ModEffects;
import com.mateussdev.chemosyntehsis.Core.ModNetworking;
import com.mateussdev.chemosyntehsis.Core.ModTags;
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
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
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
import net.minecraftforge.event.entity.living.MobSpawnEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.level.ChunkEvent;
import net.minecraftforge.event.server.ServerStoppedEvent;
import net.minecraftforge.eventbus.api.Event;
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

    private static final int PHASE0 = GlobalWarmingData.PHASE_DEFINITIONS[0].threshold;
    private static final int PHASE1 = GlobalWarmingData.PHASE_DEFINITIONS[1].threshold;
    private static final int PHASE2 = GlobalWarmingData.PHASE_DEFINITIONS[2].threshold;
    private static final int PHASE3 = GlobalWarmingData.PHASE_DEFINITIONS[3].threshold;
    private static final int PHASE4 = GlobalWarmingData.PHASE_DEFINITIONS[4].threshold;
    private static final int PHASE5 = GlobalWarmingData.PHASE_DEFINITIONS[5].threshold;
    private static final int PHASE6 = GlobalWarmingData.PHASE_DEFINITIONS[6].threshold;

    private static final int GLOBAL_WARMING_EFFECT_SPEED = 1;
    private static final int MIN_RADIUS = 5;

    //Packet thingamajigs
    private static final Map<ResourceKey<Level>, Float> lastSent = new HashMap<>();
    private static final int EVAPORATION_POINT = PHASE6 + 2500;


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

        //Boiling particles
        if (pts >= PHASE6 && level.getGameTime() % 3 == 0) {
            for (ServerPlayer player : level.players()) GlobalWarmingConsequences.spawnBoilingSteam(level, player);
        }

        //Weather turnoff
        if (pts < PHASE3 && level.getGameTime() % 10 == 0) {
            //make rain impossible to increase
            level.setRainLevel(0f);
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

        if (pts >= EVAPORATION_POINT) {
            for (int i = 0; i < 2; i++) {
                int x = rnd.nextInt(16), z = rnd.nextInt(16);
                int y = chunk.getHeight(Heightmap.Types.MOTION_BLOCKING, x, z) - 1;
                if (y <= 30) continue;
                BlockPos p = new BlockPos(minX + x, y, minZ + z);
                GlobalWarmingConsequences.evaporateWater(level, p, chunk.getBlockState(p), pts, true);
            }
        }
    }

    private static boolean isSectionRelevant(LevelChunkSection section, float pts) {
        boolean relevant = false;

        //Melting ice
        if(pts >= PHASE2) {
            relevant = relevant || GlobalWarmingConsequences.isSectionMeltIceRelevant(section);
        }

        //Dry farmland
        if(pts >= PHASE3) {
            relevant = relevant || GlobalWarmingConsequences.isSectionDryFarmlandRelevant(section);
        }

        //Scorching
        if(pts >= PHASE4) {
            relevant = relevant || GlobalWarmingConsequences.isSectionScorchRelevant(section);
        }

        //Ignition
        if(pts >= PHASE5) {
            relevant = relevant || GlobalWarmingConsequences.isSectionIgnitionRelevant(section);
        }

        return relevant;
    }

    private static void applyEffects(ServerLevel level, BlockPos.MutableBlockPos pos, BlockState state, float pts, boolean surface) {
        if(pts >= PHASE2) {
            GlobalWarmingConsequences.meltIce(level, pos, state, pts, surface);
        }
        if(pts >= PHASE3) {
            GlobalWarmingConsequences.dryFarmland(level, pos, state, pts, surface);
        }
        if(pts >= PHASE4) {
            GlobalWarmingConsequences.scorchBlocks(level, pos, state, pts, surface);
        }
        if(pts >= PHASE5) {
            GlobalWarmingConsequences.igniteRandomSide(level, pos, state, pts);
        }
        if(pts >= EVAPORATION_POINT) {
            GlobalWarmingConsequences.evaporateWater(level, pos, state, pts, surface);
        }
    }

    //Boiling
    @SubscribeEvent
    public static void onLivingTick(LivingEvent.LivingTickEvent e) {
        LivingEntity entity = e.getEntity();
        if(!(entity.level() instanceof ServerLevel slvl)) return;
        if(StaticSiliconiteMethods.isMobFromChemosynthesisMod(entity)) return;
        float pts = GlobalWarmingData.get(slvl).getPoints();

        //Heat stroke
        if(pts >= PHASE4) {
            if ((entity.tickCount + entity.getId()) % 100 != 0) return;
            if(pts < PHASE6) {
                //If directly under the sky on the surface
                if(!slvl.canSeeSky(entity.blockPosition())) return;
            } else {
                //Even underground
                if(entity.getY() <= slvl.getSeaLevel()) return;
            }
            if (entity.isOnFire() || isHeatProtected(entity)) return;

            float chanceMultiplier = 1;
            if(pts >= PHASE5) chanceMultiplier = 2f;
            if(pts >= PHASE6) chanceMultiplier = 2.5f;

            if(entity.getRandom().nextFloat() < 0.3 * chanceMultiplier) {
                MobEffectInstance heatstrokeEffect = new MobEffectInstance(ModEffects.HEATSTROKE.get(), 600, 1, false, false);
                heatstrokeEffect.showIcon();
                entity.addEffect(heatstrokeEffect);
            }
        }

        //Set on fire
        if(pts >= PHASE6) {
            if ((entity.tickCount + entity.getId()) % 10 != 0) return;
            if(!slvl.canSeeSky(entity.blockPosition())) return;
            if (entity.isOnFire() || isHeatProtected(entity)) return;

            entity.setSecondsOnFire(3);
        }

        //Boiling in water
        if(pts >= PHASE6) {
            if(entity.tickCount % 40 != 0) return;
            if(!entity.isInWater()) return;
            if(StaticSiliconiteMethods.isMobFromChemosynthesisMod(entity)) return;

            entity.hurt(slvl.damageSources().inFire(), 2.0f);
        }
    }

    @SubscribeEvent
    public static void onSpawnCheck(MobSpawnEvent.PositionCheck e) {
        if (e.getSpawnType() != MobSpawnType.NATURAL) return;
        EntityType<?> type = e.getEntity().getType();
        if(StaticSiliconiteMethods.isMobFromChemosynthesisMod(e.getEntity())) return;
        ServerLevel level = e.getLevel().getLevel();
        GlobalWarmingData globalWarmingData = GlobalWarmingData.get(level);
        if (globalWarmingData.get(level).getPoints() < PHASE5) return;

        e.setResult(Event.Result.DENY);
    }

    private static boolean isHeatProtected(LivingEntity mob) {
        if (mob.fireImmune() || mob.hasEffect(MobEffects.FIRE_RESISTANCE)) return true;
        if (mob instanceof Player p && (p.isCreative() || p.isSpectator())) return true;

        //TODO: Heat-proof armor
        return false;
    }
}
