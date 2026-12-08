package com.mateussdev.chemosyntehsis.Core;

import com.mateussdev.chemosyntehsis.Chemosynthesis;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModSounds {
    public static final DeferredRegister<SoundEvent> SOUND_EVENTS = DeferredRegister.create(ForgeRegistries.SOUND_EVENTS, Chemosynthesis.MODID);


    public static final RegistryObject<SoundEvent> AMAL_RADAR_SCREAM = registerSound("amal_radar_scream");
    public static final RegistryObject<SoundEvent> BULB_SHATTER = registerSound("bulb_shatter");
    public static final RegistryObject<SoundEvent> BULB_JERK = registerSound("bulb_jerk");
    public static final RegistryObject<SoundEvent> ROLLER_FOOTSTEP = registerSound("roller_footstep");

    public static final RegistryObject<SoundEvent> ANALYZER_USE = registerSound("analyzer_use");
    public static final RegistryObject<SoundEvent> ANALYZER_WARNING = registerSound("analyzer_warning");
    public static final RegistryObject<SoundEvent> ANALYZER_DANGER = registerSound("analyzer_danger");

    public static final RegistryObject<SoundEvent> PHASE_CHANGE = registerSound("phase_change");


    private static RegistryObject<SoundEvent> registerSound(String name) {
        return SOUND_EVENTS.register(name, () -> SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath(Chemosynthesis.MODID, name)));
    }

    public static void register(IEventBus eventBus) {
        SOUND_EVENTS.register(eventBus);
    }
}
