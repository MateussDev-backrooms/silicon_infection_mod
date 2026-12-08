package com.mateussdev.chemosyntehsis.Systems.GlobalWarming;

import com.mateussdev.chemosyntehsis.Util.ColourGradient;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.DimensionSpecialEffects;
import net.minecraft.world.phys.Vec3;

public class GlobalWarmingSkyTint {

    public static final Vec3 ORANGE = new Vec3(0.95, 0.45, 0.12);
    public static final Vec3 FOG_ORANGE = new Vec3(0.85, 0.25, 0.02);
    public static final Vec3 CLOUD_BROWN = new Vec3(0.25, 0.05, 0.02);

    public static final ColourGradient SKY_COLOR_PROGRESSION = ColourGradient.builder()
            .stop(0, 0xccc374)
            .stop(0.3f, 0xccc374)
            .stop(0.5f, 0xff7000)
            .stop(0.7f, 0xff1c00)
            .stop(0.9f, 0x5f0000)
            .build();

    //At this point the sky is completely coloured in the custom colour
    public static final float SKY_THRESHOLD = GlobalWarmingData.PHASE_DEFINITIONS[4].threshold;
    public static final float MAX_GRADIENT_THRESHOLD = GlobalWarmingData.PHASE_DEFINITIONS[6].threshold;

    public static float customSkyColFactor(ClientLevel level) {
        if (level.effects().skyType() != DimensionSpecialEffects.SkyType.NORMAL) return 0f;
        return GlobalWarmingClientState.intensity(300f, SKY_THRESHOLD);
    }

    public static float skyGradientFactor(ClientLevel level) {
        if (level.effects().skyType() != DimensionSpecialEffects.SkyType.NORMAL) return 0f;
        return GlobalWarmingClientState.intensity(300f, MAX_GRADIENT_THRESHOLD);
    }


}
