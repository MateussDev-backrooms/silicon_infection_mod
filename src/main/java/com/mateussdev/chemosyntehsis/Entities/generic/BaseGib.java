package com.mateussdev.chemosyntehsis.Entities.generic;


import com.mateussdev.chemosyntehsis.Config;
import com.mateussdev.chemosyntehsis.Core.ModBlocks;
import com.mateussdev.chemosyntehsis.Entities.generic.GenericInterfaces.IMergingEntity;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.core.animation.AnimatableManager;
import software.bernie.geckolib.core.animation.AnimationController;
import software.bernie.geckolib.core.animation.RawAnimation;
import software.bernie.geckolib.util.GeckoLibUtil;

import java.util.ArrayList;
import java.util.List;

import static com.mateussdev.chemosyntehsis.Util.StaticSiliconiteMethods.spawnBloodBurst;

public abstract class BaseGib extends Entity implements GeoEntity, IMergingEntity {

    protected int age;
    protected int lifetime = 2400;

    protected boolean mustMerge = false;

    public static final EntityDataAccessor<Float> SCALE = SynchedEntityData.defineId(BaseGib.class, EntityDataSerializers.FLOAT);
    public static final EntityDataAccessor<Float> ROTATION = SynchedEntityData.defineId(BaseGib.class, EntityDataSerializers.FLOAT);

    private static final int MERGE_COUNT = Config.COMMON.gib_merge_requirement.get();
    private static final int MERGE_RADIUS = Config.COMMON.gib_merge_radius.get();


    public BaseGib(EntityType<?> pEntityType, Level pLevel) {
        super(pEntityType, pLevel);
    }

    //Animation thingamajigs
    private final AnimatableInstanceCache anim_cache = GeckoLibUtil.createInstanceCache(this);

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return anim_cache;
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController<>(this, "movement", 5, event ->
        {
            return event.setAndContinue(RawAnimation.begin().thenLoop("idle"));
        }));
    }

    //Merging setup (Copy this to mobs I wanna merge)
    private boolean isActivelyMerging = false;
    private boolean isInitiator = false;
    private List<IMergingEntity> pendingMergingList = new ArrayList<>();
    private int mergeT = 0;

    @Override
    public Entity getEntity() {
        return this;
    }

    @Override
    public int getMergeRadius() {
        return MERGE_RADIUS;
    }
    @Override
    public int getMergeRequirement() {
        return MERGE_COUNT;
    }

    @Override
    public boolean getIsActivelyMerging() {
        return isActivelyMerging;
    }
    @Override
    public void setIsActivelyMerging(boolean pIsActivelyMerging) {
        isActivelyMerging = pIsActivelyMerging;
    }
    @Override
    public boolean getIsInitiator() {
        return isInitiator;
    }
    @Override
    public void setIsInitiator(boolean pIsInitiator) {
        isInitiator = pIsInitiator;
    }

    @Override
    public List<? extends IMergingEntity> getPendingMerge() {
        return pendingMergingList;
    }
    @Override
    public void addPendingMerge(IMergingEntity newMergingEntity) {
        pendingMergingList.add(newMergingEntity);
    }

    @Override
    public int getMergeT() {
        return mergeT;
    }
    @Override
    public void setMergeT(int pMergeT) {
        mergeT = pMergeT;
    }
    @Override
    public void addMergeT(int delta) {
        mergeT += delta;
    }


    // ===== Core behavior ===== //

    @Override
    protected void defineSynchedData() {
        entityData.define(SCALE, random.nextFloat()/1.5f + 0.5f);
        entityData.define(ROTATION, random.nextFloat()*360f);
    }

    @Override
    public void tick() {
        super.tick();

        //Gravity
        if (!this.isNoGravity()) {
            this.setDeltaMovement(this.getDeltaMovement().add(0, -0.08, 0));
        }

        this.move(MoverType.SELF, this.getDeltaMovement());
        this.setDeltaMovement(this.getDeltaMovement().scale(0.8));



        if (this.level() instanceof ServerLevel slvl) {
            if(lifetime > 0 && ++age > lifetime) {
                this.discard();
            }

            //Blood particles
            if(getDeltaMovement().length() > 0.01) {
                DustParticleOptions blood = new DustParticleOptions(
                        new Vector3f(0.8f, 0.0f, 0.0f),
                        2.0f
                );

                slvl.sendParticles(
                        blood,
                        position().x + this.getBbWidth()/2,
                        position().y + this.getBbWidth()/2,
                        position().z + this.getBbWidth()/2,
                        1,
                        0.0,
                        0.0,
                        0.0,
                        0.1
                );
            }

            //Merging
            if(tickCount > 100 && !isPassenger() && !isActivelyMerging && !isInitiator) {
                //Try to merge
                if(tickCount % 40 == 0) {
                    initiateMerge(slvl);
                }
            }

            tickMerging(slvl);
        }
    }

    // ===== Overrides ===== //

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        age = tag.getInt("age");
        lifetime = tag.getInt("lifetime");
        mustMerge = tag.getBoolean("must_merge");
        entityData.set(SCALE, tag.getFloat("scale"));
        entityData.set(ROTATION, tag.getFloat("rotation"));
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        tag.putInt("age", age);
        tag.putInt("lifetime", lifetime);
        tag.putBoolean("must_merge", mustMerge);
        tag.putFloat("scale", entityData.get(SCALE));
        tag.putFloat("rotation", entityData.get(ROTATION));
    }

    @Override
    public boolean isPushable() {
        return true;
    }

    //Gib Merging logic

    @Override
    public void onMergedIntoInitiator(ServerLevel slvl) {
        spawnBloodBurst(slvl, blockPosition());
    }

    @Override
    public void onFinishedMerging(ServerLevel slvl) {
        slvl.setBlock(blockPosition(), ModBlocks.FLESH_PILE.get().defaultBlockState(), 3);
    }
}
