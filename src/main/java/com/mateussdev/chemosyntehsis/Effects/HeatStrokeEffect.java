package com.mateussdev.chemosyntehsis.Effects;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;

import java.util.UUID;

public class HeatStrokeEffect extends MobEffect {

    //Literally took the UUID of the slowness and removed 1 from it lmao
    public HeatStrokeEffect() {
        super(MobEffectCategory.HARMFUL, 0xFF6600);
        this.addAttributeModifier(
                Attributes.MOVEMENT_SPEED,
                "7107DE5E-7CE8-4030-940E-514C1F160889",
                -0.20D,
                AttributeModifier.Operation.MULTIPLY_TOTAL
        );
    }

    //Randomly apply blindness from time to time
    @Override
    public void applyEffectTick(LivingEntity entity, int amplifier) {
        if(entity.getRandom().nextFloat() < 0.05 * (amplifier*10)){
            entity.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 60, 0, false, false));
        }
    }

    //TODO: Do more stuff with heat-stroke
}
