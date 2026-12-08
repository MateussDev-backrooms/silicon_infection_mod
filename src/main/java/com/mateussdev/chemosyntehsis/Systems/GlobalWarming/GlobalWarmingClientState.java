package com.mateussdev.chemosyntehsis.Systems.GlobalWarming;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;

import java.util.HashMap;
import java.util.Map;

public class GlobalWarmingClientState {
    private static final Map<ResourceKey<Level>, Float> targets = new HashMap<>();
    private static float display;
    private static ResourceKey<Level> shownDimension;

    public static void setTarget(ResourceKey<Level> dim, float points) {
        boolean first = targets.put(dim, points) == null;
        ClientLevel level = Minecraft.getInstance().level;
        if (first && level != null && level.dimension().equals(dim)) display = points;
    }

    public static void tick() {
        ClientLevel level = Minecraft.getInstance().level;
        if (level == null) return;
        float target = targets.getOrDefault(level.dimension(), 0f);
        if (!level.dimension().equals(shownDimension)) {
            shownDimension = level.dimension();
            display = target;
            return;
        }
        display = Mth.lerp(0.02f, display, target);
    }

    //Gives a number between 0 and 1 depending on how close the current display is to the start and end
    public static float intensity(float start, float end) {
        return Mth.clamp((display - start) / (end - start), 0f, 1f);
    }

    public static void reset() {
        targets.clear();
        display = 0f;
        shownDimension = null;
    }
}
