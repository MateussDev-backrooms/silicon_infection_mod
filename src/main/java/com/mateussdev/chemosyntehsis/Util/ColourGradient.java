package com.mateussdev.chemosyntehsis.Util;

import net.minecraft.world.phys.Vec3;

import java.util.TreeMap;

public final class ColourGradient {
    private final float[] positions;
    private final Vec3[] colours;

    private ColourGradient(float[] positions, Vec3[] colours) {
        this.positions = positions;
        this.colours = colours;
    }

    public static Builder builder() {
        return new Builder();
    }

    public Vec3 sample(float t) {
        if (t <= positions[0]) return colours[0];
        int last = positions.length - 1;
        if (t >= positions[last]) return colours[last];

        int i = 1;
        while (positions[i] < t) i++; // stop count is tiny, linear scan is fine

        float local = (t - positions[i - 1]) / (positions[i] - positions[i - 1]);
        return colours[i - 1].lerp(colours[i], local);
    }

    public static final class Builder {
        private final TreeMap<Float, Vec3> stops = new TreeMap<>();

        public Builder stop(float position, int rgb) {
            stops.put(position, new Vec3(
                    ((rgb >> 16) & 255) / 255.0,
                    ((rgb >> 8) & 255) / 255.0,
                    (rgb & 255) / 255.0));
            return this;
        }

        public ColourGradient build() {
            float[] p = new float[stops.size()];
            Vec3[] c = stops.values().toArray(new Vec3[0]);
            int i = 0;
            for (float k : stops.keySet()) p[i++] = k;
            return new ColourGradient(p, c);
        }
    }
}
