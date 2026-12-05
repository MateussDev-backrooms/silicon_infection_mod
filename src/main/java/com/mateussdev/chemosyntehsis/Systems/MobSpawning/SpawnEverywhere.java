package com.mateussdev.chemosyntehsis.Systems.MobSpawning;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.Holder;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.MobSpawnSettings;
import net.minecraftforge.common.world.BiomeModifier;
import net.minecraftforge.common.world.ModifiableBiomeInfo;

public record SpawnEverywhere(MobSpawnSettings.SpawnerData spawner) implements BiomeModifier {
    public static final Codec<SpawnEverywhere> CODEC = RecordCodecBuilder.create(i -> i.group(
            MobSpawnSettings.SpawnerData.CODEC.fieldOf("spawner").forGetter(SpawnEverywhere::spawner)
    ).apply(i, SpawnEverywhere::new));

    @Override
    public void modify(Holder<Biome> biome, Phase phase, ModifiableBiomeInfo.BiomeInfo.Builder builder) {
        if (phase == Phase.ADD) {
            builder.getMobSpawnSettings().addSpawn(MobCategory.MONSTER, spawner);
        }
    }

    @Override
    public Codec<? extends BiomeModifier> codec() { return CODEC; }
}