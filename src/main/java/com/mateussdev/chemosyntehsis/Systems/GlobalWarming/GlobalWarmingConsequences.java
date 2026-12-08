package com.mateussdev.chemosyntehsis.Systems.GlobalWarming;

import com.mateussdev.chemosyntehsis.Chemosynthesis;
import com.mateussdev.chemosyntehsis.Core.ModTags;
import com.mateussdev.chemosyntehsis.Util.StaticSiliconiteMethods;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.material.FluidState;

import java.util.HashMap;
import java.util.Map;

public class GlobalWarmingConsequences {
    //In dis class r all of the effects of global warming!

    private static final int PHASE0 = GlobalWarmingData.PHASE_DEFINITIONS[0].threshold;
    private static final int PHASE1 = GlobalWarmingData.PHASE_DEFINITIONS[1].threshold;
    private static final int PHASE2 = GlobalWarmingData.PHASE_DEFINITIONS[2].threshold;
    private static final int PHASE3 = GlobalWarmingData.PHASE_DEFINITIONS[3].threshold;
    private static final int PHASE4 = GlobalWarmingData.PHASE_DEFINITIONS[4].threshold;
    private static final int PHASE5 = GlobalWarmingData.PHASE_DEFINITIONS[5].threshold;
    private static final int PHASE6 = GlobalWarmingData.PHASE_DEFINITIONS[6].threshold;

    //Melting conversion table
    //Activates during 500 points
    public static Map<Block, Block> meltingConversionTable = new HashMap<Block, Block>();

    //Scorching conversion table
    //Activates after 10000 points
    //Replaces blocks with scorched variants
    //TODO: Scorched variants of blocks
    public static Map<Block, Block> scorchConversionTable = new HashMap<Block, Block>();

    static {
        meltingConversionTable.put(Blocks.SNOW, Blocks.AIR);
        meltingConversionTable.put(Blocks.SNOW_BLOCK, Blocks.SNOW);
        meltingConversionTable.put(Blocks.ICE, Blocks.AIR);
        meltingConversionTable.put(Blocks.PACKED_ICE, Blocks.ICE);

        //Blue ice will stay blue ice cuz lore and too early to melt that

        scorchConversionTable.put(Blocks.GRASS_BLOCK, Blocks.DIRT_PATH);
        scorchConversionTable.put(Blocks.DIRT_PATH, Blocks.DIRT);
        scorchConversionTable.put(Blocks.PODZOL, Blocks.DIRT);
        scorchConversionTable.put(Blocks.MYCELIUM, Blocks.DIRT);
        scorchConversionTable.put(Blocks.MUD, Blocks.PACKED_MUD);

        scorchConversionTable.put(Blocks.BLUE_ICE, Blocks.ICE);

        scorchConversionTable.put(Blocks.DIRT, Blocks.COARSE_DIRT);
        scorchConversionTable.put(Blocks.ROOTED_DIRT, Blocks.COARSE_DIRT);

        scorchConversionTable.put(Blocks.POPPY, Blocks.AIR);
        scorchConversionTable.put(Blocks.DANDELION, Blocks.AIR);
        scorchConversionTable.put(Blocks.LILY_OF_THE_VALLEY, Blocks.AIR);
        scorchConversionTable.put(Blocks.GRASS, Blocks.AIR);

        scorchConversionTable.put(Blocks.ROSE_BUSH, Blocks.DEAD_BUSH);
        scorchConversionTable.put(Blocks.PEONY, Blocks.DEAD_BUSH);
        scorchConversionTable.put(Blocks.LILAC, Blocks.DEAD_BUSH);
        scorchConversionTable.put(Blocks.SUNFLOWER, Blocks.DEAD_BUSH);
        scorchConversionTable.put(Blocks.TALL_GRASS, Blocks.DEAD_BUSH);

    }

    public static final TagKey<Block> IGNITABLE =
            BlockTags.create(new ResourceLocation(Chemosynthesis.MODID, "ignitable"));
    public static final float IGNITE_CHANCE = 0.05f;

    public static void meltIce(ServerLevel slvl, BlockPos.MutableBlockPos pos, BlockState state, float points, boolean surface) {
        //TODO: More points - more chance
        if (slvl.random.nextFloat() < 0.25f) return;
        Block target = meltingConversionTable.get(state.getBlock());
        if (target == null) return;
        slvl.setBlockAndUpdate(pos, target.defaultBlockState());
    }

    public static void scorchBlocks(ServerLevel slvl, BlockPos.MutableBlockPos pos, BlockState state, float points, boolean surface) {
        //TODO: More points - more chance
        if (slvl.random.nextFloat() < 0.25f) return;
        if(pos.getY() <= slvl.getSeaLevel()-5) return;
        Block target = scorchConversionTable.get(state.getBlock());
        if (target == null) {
            if(state.is(BlockTags.LEAVES)) target = Blocks.AIR;
            else return;
        }
        slvl.setBlock(pos, target.defaultBlockState(), 2);
    }

    public static void dryFarmland(ServerLevel slvl, BlockPos pos, BlockState state, float points, boolean surface) {
        if(pos.getY() <= 40) return;

        if(state.getBlock() == Blocks.FARMLAND) {
            if(state.getValue(BlockStateProperties.MOISTURE) > 0) {
                slvl.setBlockAndUpdate(pos, state.setValue(BlockStateProperties.MOISTURE, 0));
            }
        }
    }

    public static void evaporateWater(ServerLevel slvl, BlockPos pos, BlockState state, float points, boolean surface) {
        FluidState fluid = state.getFluidState();
        if (!fluid.is(FluidTags.WATER) || !fluid.isSource()) return;

        if (state.getBlock() instanceof LiquidBlock) {
            slvl.setBlock(pos, Blocks.AIR.defaultBlockState(), 3);
        } else if (state.hasProperty(BlockStateProperties.WATERLOGGED)) {
            slvl.setBlock(pos, state.setValue(BlockStateProperties.WATERLOGGED, false), 3);
        } else {
            return;
        }
        slvl.playSound(null, pos, SoundEvents.FIRE_EXTINGUISH, SoundSource.BLOCKS, 0.2f, 1.5f);
        slvl.sendParticles(ParticleTypes.CLOUD, pos.getX() + 0.5, pos.getY() + 1.0, pos.getZ() + 0.5,
                3, 0.3, 0.1, 0.3, 0.02);
    }

    public static void igniteRandomSide(ServerLevel level, BlockPos pos, BlockState state, float pts) {
        if (!state.is(ModTags.IGNITABLE)) return;
        if (level.random.nextFloat() >= ((pts >= PHASE6) ? IGNITE_CHANCE*4 : IGNITE_CHANCE)) return;

        Direction face = Direction.getRandom(level.random);
        if (!state.isFlammable(level, pos, face)) return;

        BlockPos firePos = pos.relative(face);
        if (!level.getBlockState(firePos).isAir()) return;

        BlockState fire = Blocks.FIRE.defaultBlockState();
        BooleanProperty side = PipeBlock.PROPERTY_BY_DIRECTION.get(face.getOpposite());
        if (side != null && fire.hasProperty(side)) {
            fire = fire.setValue(side, true);
        }
        if (fire.canSurvive(level, firePos)) level.setBlockAndUpdate(firePos, fire);
    }

    public static boolean isSectionMeltIceRelevant(LevelChunkSection section) {
        return section.maybeHas(st -> meltingConversionTable.containsKey(st.getBlock()));
    }
    public static boolean isSectionScorchRelevant(LevelChunkSection section) {
        return section.maybeHas(st -> scorchConversionTable.containsKey(st.getBlock()));
    }
    public static boolean isSectionDryFarmlandRelevant(LevelChunkSection section) {
        return section.maybeHas(st -> st.is(Blocks.FARMLAND));
    }
    public static boolean isSectionIgnitionRelevant(LevelChunkSection section) {
        return section.maybeHas(st -> st.is(IGNITABLE));
    }

    public static void spawnBoilingSteam(ServerLevel level, ServerPlayer player) {
        RandomSource rnd = level.random;
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        for (int i = 0; i < 60; i++) {
            int x = player.getBlockX() + rnd.nextInt(33) - 16;
            int z = player.getBlockZ() + rnd.nextInt(33) - 16;
            int top = level.getHeight(Heightmap.Types.MOTION_BLOCKING, x, z);
            pos.set(x, top - 1, z);
            FluidState fluid = level.getFluidState(pos);
            if (!fluid.is(FluidTags.WATER)) continue;

            double y = top - 1 + fluid.getHeight(level, pos);
            level.sendParticles(ParticleTypes.BUBBLE_POP,
                    x + rnd.nextDouble(), y, z + rnd.nextDouble(), 2, 0.2, 0.0, 0.2, 0.02);
            if (rnd.nextInt(3) == 0) {
                level.sendParticles(ParticleTypes.CLOUD,
                        x + rnd.nextDouble(), y, z + rnd.nextDouble(), 0, 0.0, 0.1, 0.0, 1.0);
            }
        }
    }
}
