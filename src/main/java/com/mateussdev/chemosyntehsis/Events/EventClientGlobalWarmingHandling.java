package com.mateussdev.chemosyntehsis.Events;

import com.mateussdev.chemosyntehsis.Chemosynthesis;
import com.mateussdev.chemosyntehsis.Systems.GlobalWarming.GlobalWarmingClientState;
import com.mateussdev.chemosyntehsis.Systems.GlobalWarming.GlobalWarmingSkyTint;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.DimensionSpecialEffects;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.client.event.ViewportEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = Chemosynthesis.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public class EventClientGlobalWarmingHandling {
    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent e) {
        if (e.phase != TickEvent.Phase.END) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.isPaused()) return;
        GlobalWarmingClientState.tick();

        //Client ambient particles
        ClientLevel level = mc.level;
        LocalPlayer player = mc.player;
        if (level == null || player == null || mc.isPaused()) return;

        if (level.effects().skyType() != DimensionSpecialEffects.SkyType.NORMAL) return;

        float intensity = GlobalWarmingClientState.intensity(2500f, 20000f);
        if (intensity <= 0f) return;

        RandomSource rnd = level.random;
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        int attempts = Mth.ceil(intensity * 30);

        for (int i = 0; i < attempts; i++) {
            double x = player.getX() + rnd.nextInt(33) - 16 + rnd.nextDouble();
            double y = player.getY() + rnd.nextInt(21) - 6 + rnd.nextDouble();
            double z = player.getZ() + rnd.nextInt(33) - 16 + rnd.nextDouble();
            pos.set(x, y, z);

            if (!level.canSeeSky(pos)) continue;

            level.addParticle(ParticleTypes.ASH, x, y, z, 0.0, 0.0, 0.0);
        }
    }

    @SubscribeEvent
    public static void onLogout(ClientPlayerNetworkEvent.LoggingOut e) {
        GlobalWarmingClientState.reset();
    }

    @SubscribeEvent
    public static void onFogColor(ViewportEvent.ComputeFogColor e) {
        ClientLevel level = Minecraft.getInstance().level;
        if (level == null) return;
        float i = GlobalWarmingSkyTint.intensity(level);
        if (i <= 0f) return;
        float b = Math.max(e.getRed(), Math.max(e.getGreen(), e.getBlue()));
        e.setRed(Mth.lerp(i, e.getRed(), (float) GlobalWarmingSkyTint.FOG_ORANGE.x * b));
        e.setGreen(Mth.lerp(i, e.getGreen(), (float) GlobalWarmingSkyTint.FOG_ORANGE.y * b));
        e.setBlue(Mth.lerp(i, e.getBlue(), (float) GlobalWarmingSkyTint.FOG_ORANGE.z * b));
    }

    @SubscribeEvent
    public static void onFogRender(ViewportEvent.RenderFog e) {
        ClientLevel level = Minecraft.getInstance().level;
        if (level == null) return;
        float i = GlobalWarmingSkyTint.intensity(level);
        if (i <= 0f) return;
        e.setNearPlaneDistance(Mth.lerp(i, e.getNearPlaneDistance(), 0.1f));
    }
}
