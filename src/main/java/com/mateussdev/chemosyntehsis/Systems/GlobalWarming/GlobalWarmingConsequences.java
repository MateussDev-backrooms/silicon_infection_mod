package com.mateussdev.chemosyntehsis.Systems.GlobalWarming;

import com.mateussdev.chemosyntehsis.Util.StaticSiliconiteMethods;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoubleBlockCombiner;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.material.FluidState;

import java.util.HashMap;
import java.util.Map;

public class GlobalWarmingConsequences {
    //In dis class r all of the effects of global warming!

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

        scorchConversionTable.put(Blocks.ACACIA_LEAVES, Blocks.AIR);
        scorchConversionTable.put(Blocks.OAK_LEAVES, Blocks.AIR);
        scorchConversionTable.put(Blocks.SPRUCE_LEAVES, Blocks.AIR);
        scorchConversionTable.put(Blocks.BIRCH_LEAVES, Blocks.AIR);
        scorchConversionTable.put(Blocks.CHERRY_LEAVES, Blocks.AIR);
        scorchConversionTable.put(Blocks.DARK_OAK_LEAVES, Blocks.AIR);
        scorchConversionTable.put(Blocks.AZALEA_LEAVES, Blocks.AIR);
        scorchConversionTable.put(Blocks.FLOWERING_AZALEA_LEAVES, Blocks.AIR);
        scorchConversionTable.put(Blocks.JUNGLE_LEAVES, Blocks.AIR);
        scorchConversionTable.put(Blocks.MANGROVE_LEAVES, Blocks.AIR);

    }

    public static void meltIce(ServerLevel slvl, BlockPos.MutableBlockPos pos, BlockState state, float points, boolean surface) {
        //TODO: More points - more chance
        if (slvl.random.nextFloat() < 0.25f) return;

        for(Map.Entry<Block, Block> entry : meltingConversionTable.entrySet()) {
            if(state.getBlock() == entry.getKey()) {
                slvl.setBlockAndUpdate(pos, entry.getValue().defaultBlockState());
                return;
            }
        }
    }

    public static void scorchBlocks(ServerLevel slvl, BlockPos.MutableBlockPos pos, BlockState state, float points, boolean surface) {
        //TODO: More points - more chance
        if (slvl.random.nextFloat() < 0.25f) return;
        if(pos.getY() <= 40) return;

        for(Map.Entry<Block, Block> entry : scorchConversionTable.entrySet()) {
            if(state.getBlock() == entry.getKey()) {
                slvl.setBlock(pos, entry.getValue().defaultBlockState(), 3);
                return;
            }
        }
    }

    public static void dryFarmland(ServerLevel slvl, BlockPos pos, BlockState state, float points, boolean surface) {
        if(pos.getY() <= 40) return;

        if(state.getBlock() == Blocks.FARMLAND) {
            if(state.getValue(BlockStateProperties.MOISTURE) > 0) {
                slvl.setBlockAndUpdate(pos, state.setValue(BlockStateProperties.MOISTURE, 0));
            }
        }
    }

    public static boolean isSectionMeltIceRelevant(LevelChunkSection section) {
        return section.maybeHas(st -> meltingConversionTable.containsKey(st.getBlock()));
    }
    public static boolean isSectionScorchRelevant(LevelChunkSection section) {
        return section.maybeHas(st -> scorchConversionTable.containsKey(st.getBlock()));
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
                level.sendParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE,
                        x + rnd.nextDouble(), y, z + rnd.nextDouble(), 0, 0.0, 0.1, 0.0, 1.0);
            }
        }
    }
}
