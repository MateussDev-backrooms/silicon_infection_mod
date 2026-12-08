package com.mateussdev.chemosyntehsis.Mixin;

import com.mateussdev.chemosyntehsis.Systems.GlobalWarming.GlobalWarmingClientState;
import com.mateussdev.chemosyntehsis.Systems.GlobalWarming.GlobalWarmingSkyTint;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ClientLevel.class)
public class MixinClientLevel {
    @Inject(method = "getSkyColor", at = @At("RETURN"), cancellable = true)
    private void tintSky(Vec3 pos, float partialTick, CallbackInfoReturnable<Vec3> cir) {
        ClientLevel self = (ClientLevel) (Object) this;
        float i = GlobalWarmingSkyTint.customSkyColFactor(self);
        if (i <= 0f) return;

        float skyProgress = GlobalWarmingSkyTint.skyGradientFactor(self);
        Vec3 base = cir.getReturnValue();
        double brightness = Math.max(base.x, Math.max(base.y, base.z));
        cir.setReturnValue(base.lerp(GlobalWarmingSkyTint.SKY_COLOR_PROGRESSION.sample(skyProgress).scale(brightness), i));
    }

    @Inject(method = "getCloudColor", at = @At("RETURN"), cancellable = true)
    private void tintClouds(float partialTick, CallbackInfoReturnable<Vec3> cir) {
        ClientLevel self = (ClientLevel) (Object) this;
        float i = GlobalWarmingSkyTint.customSkyColFactor(self);
        if (i <= 0f) return;
        Vec3 base = cir.getReturnValue();
        double brightness = Math.max(base.x, Math.max(base.y, base.z));
        cir.setReturnValue(base.lerp(GlobalWarmingSkyTint.CLOUD_BROWN.scale(brightness), i));
    }
}
