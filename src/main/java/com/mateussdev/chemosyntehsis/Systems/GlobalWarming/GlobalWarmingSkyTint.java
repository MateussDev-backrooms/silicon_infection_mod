package com.mateussdev.chemosyntehsis.Systems.GlobalWarming;

import com.mateussdev.chemosyntehsis.Chemosynthesis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.DimensionSpecialEffects;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ViewportEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = Chemosynthesis.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public class GlobalWarmingSkyTint {

    public static final Vec3 ORANGE = new Vec3(0.95, 0.45, 0.12);
    public static final Vec3 FOG_ORANGE = new Vec3(0.85, 0.25, 0.02);
    public static final Vec3 CLOUD_BROWN = new Vec3(0.25, 0.05, 0.02);

    public static float intensity(ClientLevel level) {
        if (level.effects().skyType() != DimensionSpecialEffects.SkyType.NORMAL) return 0f;
        return GlobalWarmingClientState.intensity(500f, 20000f);
    }


}
