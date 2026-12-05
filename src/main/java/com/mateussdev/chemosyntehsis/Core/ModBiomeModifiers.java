package com.mateussdev.chemosyntehsis.Core;

import com.mateussdev.chemosyntehsis.Chemosynthesis;
import com.mateussdev.chemosyntehsis.Systems.MobSpawning.SpawnEverywhere;
import com.mojang.serialization.Codec;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.common.world.BiomeModifier;
import net.minecraftforge.coremod.CoreMod;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModBiomeModifiers {
    public static final DeferredRegister<Codec<? extends BiomeModifier>> BIOME_MODIFIERS =
            DeferredRegister.create(ForgeRegistries.Keys.BIOME_MODIFIER_SERIALIZERS, Chemosynthesis.MODID);

    public static final RegistryObject<Codec<SpawnEverywhere>> SPAWN_EVERYWHERE_REGISTRY_OBJECT = BIOME_MODIFIERS
            .register("spawn_everywhere", () -> SpawnEverywhere.CODEC);

    public static void register(IEventBus bus) {
        BIOME_MODIFIERS.register(bus);
    }
}
