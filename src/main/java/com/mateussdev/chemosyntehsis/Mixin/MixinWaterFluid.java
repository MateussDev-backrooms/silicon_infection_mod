package com.mateussdev.chemosyntehsis.Mixin;

import com.mateussdev.chemosyntehsis.Config;
import com.mateussdev.chemosyntehsis.Systems.GlobalWarming.GlobalWarmingData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.material.WaterFluid;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(WaterFluid.class)
public class MixinWaterFluid {

    private static final boolean ENABLE_MIXIN = Config.SYSTEMS.warming_evaporate_water.get();

    @Inject(method = "canConvertToSource", at = @At("HEAD"), cancellable = true, require = 1)
    private void noInfiniteWater(Level level, CallbackInfoReturnable<Boolean> cir){
        if(ENABLE_MIXIN) {
            if(level instanceof ServerLevel slvl) {
                GlobalWarmingData globalWarmingData = GlobalWarmingData.get(slvl);
                if(globalWarmingData.getPhase() >= 6) {
                    cir.setReturnValue(false);
                }
            }
        }
    }
}
