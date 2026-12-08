package com.mateussdev.chemosyntehsis;

import com.mateussdev.chemosyntehsis.Core.*;
import com.mojang.logging.LogUtils;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.server.ServerStartingEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.loading.FMLPaths;
import org.slf4j.Logger;

import java.util.concurrent.ConcurrentHashMap;

// The value here should match an entry in the META-INF/mods.toml file
@Mod(Chemosynthesis.MODID)
public class Chemosynthesis
{
    // Define mod id in a common place for everything to reference
    public static final String MODID = "silicon_mod";
    // Directly reference a slf4j logger
    public static final Logger LOGGER = LogUtils.getLogger();

    // A thread-safe map to store which Entity IDs are infected on the Client
    public static final ConcurrentHashMap<Integer, Boolean> INFECTED_CACHE = new ConcurrentHashMap<>();

    public Chemosynthesis(FMLJavaModLoadingContext context)
    {
        IEventBus modEventBus = context.getModEventBus();
        modEventBus.addListener(this::commonSetup);

        //registries
        ModCreativeTabs.register(modEventBus);
        ModItems.register(modEventBus);
        ModBlocks.register(modEventBus);
        ModEntities.register(modEventBus);
        ModBlockEntities.register(modEventBus);
        ModParticles.register(modEventBus);
        ModSounds.register(modEventBus);
        ModBiomeModifiers.register(modEventBus);
        ModEffects.register(modEventBus);
        ModNetworking.register();

        ModMutations.register(modEventBus);

        modEventBus.register(ModRegistries.class);

        MinecraftForge.EVENT_BUS.register(this);

        //Configzzzz
        ModLoadingContext.get().registerConfig(net.minecraftforge.fml.config.ModConfig.Type.COMMON, Config.SPEC_COMMON, "silicon_mod_common.toml");
        Config.loadConfig(Config.SPEC_COMMON, FMLPaths.CONFIGDIR.get().resolve("silicon_mod_common.toml").toString());

        ModLoadingContext.get().registerConfig(net.minecraftforge.fml.config.ModConfig.Type.COMMON, Config.SPEC_CLIENT, "silicon_mod_client.toml");
        Config.loadConfig(Config.SPEC_CLIENT, FMLPaths.CONFIGDIR.get().resolve("silicon_mod_client.toml").toString());

        ModLoadingContext.get().registerConfig(net.minecraftforge.fml.config.ModConfig.Type.COMMON, Config.SPEC_SYSTEMS, "silicon_mod_systems.toml");
        Config.loadConfig(Config.SPEC_SYSTEMS, FMLPaths.CONFIGDIR.get().resolve("silicon_mod_systems.toml").toString());

    }

    private void commonSetup(final FMLCommonSetupEvent event)
    {
        loadConfigs();
    }

    // You can use SubscribeEvent and let the Event Bus discover methods to call
    @SubscribeEvent
    public void onServerStarting(ServerStartingEvent event)
    {

    }

    @SuppressWarnings("unchecked")
    private static void loadConfigs() {
        System.out.println("The critters are going to eat this log now!");

        //Keeping this function here just in case. Thanks to Dr. Pilot for the reference for the config system

    }
}
