package com.mateussdev.chemosyntehsis.Events;

import com.mateussdev.chemosyntehsis.Chemosynthesis;
import com.mateussdev.chemosyntehsis.Config;
import com.mateussdev.chemosyntehsis.Systems.GlobalWarming.GlobalWarmingData;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.config.ModConfigEvent;

import java.util.List;

@Mod.EventBusSubscriber(modid = Chemosynthesis.MODID, bus = Mod.EventBusSubscriber.Bus.MOD)
public class EventConfigLoad {
    @SubscribeEvent
    public static void onLoad(ModConfigEvent.Loading event) {
        for (String line : Config.SYSTEMS.warming_dimension_start_config.get()) {
            GlobalWarmingData.DimensionConfig conf = GlobalWarmingData.parseDimensionConfig(line);
            if(conf != null) {
                ResourceLocation dimensionLoc = ResourceLocation.tryParse(line.split(";")[0].trim());
                GlobalWarmingData.DIM_CONFIGS.put(dimensionLoc, conf);
            }
        }
    }
}
