package com.mateussdev.chemosyntehsis.Entities.silicon_roller;

import com.mateussdev.chemosyntehsis.Core.ModSounds;
import com.mateussdev.chemosyntehsis.Entities.Projectiles.basic_bulbs.BulbProjectileEntity;
import com.mateussdev.chemosyntehsis.Entities.generic.BaseSiliconite;
import com.mateussdev.chemosyntehsis.Util.StaticSiliconiteMethods;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib.cache.object.GeoBone;
import software.bernie.geckolib.model.GeoModel;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;

public class SiliconRoller extends BaseSiliconite {
    public SiliconRoller(EntityType<? extends Monster> p_33002_, Level p_33003_) {
        super(p_33002_, p_33003_);
        this.discardOnTether = true;
        this.bulbCount = 18;
    }

    //##### Entity setup and stats #####//
    public static AttributeSupplier.Builder createAttributes() {
        return Animal.createLivingAttributes()
                .add(Attributes.MAX_HEALTH, 12D)
                .add(Attributes.MOVEMENT_SPEED, 0.33D)
                .add(Attributes.FOLLOW_RANGE, 25D)
                .add(Attributes.ARMOR_TOUGHNESS, 3D)
                .add(Attributes.ATTACK_KNOCKBACK, 0.5D)
                .add(Attributes.ATTACK_SPEED, 2D)
                .add(Attributes.ATTACK_DAMAGE, 4D);
    }

    public int deathTime = 0;

    @Override
    protected @Nullable SoundEvent getAmbientSound() {
        return ModSounds.BULB_JERK.get();
    }

    @Override
    protected void playStepSound(BlockPos pPos, BlockState pState) {
        super.playStepSound(pPos, pState);
        playSound(ModSounds.ROLLER_FOOTSTEP.get(), 0.15f, 1 + (random.nextFloat() * 2 - 1) * 0.2f);
    }

    @Override
    protected void tickDeath() {
        if(this.level() instanceof ServerLevel slvl) {
            ++deathTime;
            if (deathTime == 20) {
                explodeIntoBulbs();
                StaticSiliconiteMethods.spawnBloodBurst(slvl, blockPosition());
                level().playSound(
                        null,
                        blockPosition(),
                        SoundEvents.ZOMBIE_BREAK_WOODEN_DOOR,
                        SoundSource.HOSTILE,
                        1f,
                        1f);
                releaseGasIntoAtmosphere(slvl, 1f);
                this.level().broadcastEntityEvent(this, (byte)60);
                this.remove(RemovalReason.KILLED);
            }
        }
    }

    public void explodeIntoBulbs() {
        for (int i = 0; i < scrambled_bulbs.length-getBrokenOffBulbs(); i++) {
            BulbProjectileEntity shard = new BulbProjectileEntity(level(),this);
            shard.shoot(
                    level().random.triangle(0, 1),
                    level().random.triangle(0.2, 1),
                    level().random.triangle(0, 1),
                    1.2f, // speed
                    10.0f // inaccuracy
            );
            level().addFreshEntity(shard);
        }
    }

    // ===== Bulb setup ===== //
    private boolean hasScrambled = false;
    private GeoBone[] scrambled_bulbs = {};

    @Override
    public GeoBone[] getBulbsArray(GeoModel<?> model) {

        GeoBone[] bulbs = {
                model.getBone("appendage1").get(),
                model.getBone("appendage2").get(),
                model.getBone("appendage3").get(),
                model.getBone("appendage4").get(),
                model.getBone("appendage5").get(),
                model.getBone("appendage6").get(),
                model.getBone("appendage7").get(),
                model.getBone("appendage8").get(),
                model.getBone("appendage9").get(),
                model.getBone("appendage10").get(),
                model.getBone("appendage11").get(),
                model.getBone("appendage12").get(),
                model.getBone("appendage13").get(),
                model.getBone("appendage14").get(),
                model.getBone("appendage15").get(),
                model.getBone("appendage16").get(),
                model.getBone("appendage17").get(),
                model.getBone("appendage18").get()
        };

        if(hasScrambled) {
            return scrambled_bulbs;
        } else {
            scrambled_bulbs = StaticSiliconiteMethods.scrambleBones(bulbs);
            hasScrambled = true;
            return scrambled_bulbs;
        }
    }

    @Override
    public void tick() {
        super.tick();

        //kill if lost too many bulbs
        if(entityData.get(BROKEN_OFF_BULBS_VALUE) >= bulbCount - 2) {
            explodeIntoBulbs();
            this.level().broadcastEntityEvent(this, (byte)60);
            this.remove(RemovalReason.KILLED);
        }
    }
}
