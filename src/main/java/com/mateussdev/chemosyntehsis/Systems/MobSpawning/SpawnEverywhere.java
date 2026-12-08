package com.mateussdev.chemosyntehsis.Systems.MobSpawning;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.Holder;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.MobSpawnSettings;
import net.minecraftforge.common.world.BiomeModifier;
import net.minecraftforge.common.world.ModifiableBiomeInfo;

import java.util.List;

public record SpawnEverywhere(List<MobSpawnSettings.SpawnerData> spawners) implements BiomeModifier {
    public static final Codec<SpawnEverywhere> CODEC = RecordCodecBuilder.create(i -> i.group(
            MobSpawnSettings.SpawnerData.CODEC.listOf().fieldOf("spawners").forGetter(SpawnEverywhere::spawners)
    ).apply(i, SpawnEverywhere::new));

    @Override
    public void modify(Holder<Biome> biome, Phase phase, ModifiableBiomeInfo.BiomeInfo.Builder builder) {
        if (phase != Phase.ADD) return;
        for (MobSpawnSettings.SpawnerData s : spawners) {
            builder.getMobSpawnSettings().addSpawn(s.type.getCategory(), s);
        }
    }

    @Override
    public Codec<? extends BiomeModifier> codec() { return CODEC; }
}