package com.mateussdev.chemosyntehsis.Entities.generic.GenericInterfaces;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

import java.util.List;

public interface IMergingEntity {
    //Used in mobs/entities that can merge

    int MERGE_DURATION = 20; //One second by default

    int getMergeRequirement();
    int getMergeRadius();

    int getMergeT();
    void setMergeT(int mergeT);
    void addMergeT(int mergeT);

    List<? extends IMergingEntity> getPendingMerge();
    void addPendingMerge(IMergingEntity pendingMerge);

    Entity getEntity();


    //Entities with this are the ones that will be merged
    boolean getIsActivelyMerging();
    void setIsActivelyMerging(boolean value);

    //Designated one single mob to be the "boss"
    boolean getIsInitiator();
    void setIsInitiator(boolean value);

    //Collects mobs that need to merge
    default void initiateMerge(ServerLevel slvl) {

        List<? extends Entity> collectedMobs = slvl.getEntitiesOfClass(
                //Only Entities of the same class can merge
                this.getEntity().getClass(),
                this.getEntity().getBoundingBox().inflate(getMergeRadius()),
                c ->
                        (c instanceof IMergingEntity mergingEntity)
                                && !mergingEntity.getIsActivelyMerging()
                                && !mergingEntity.getIsInitiator()
        );
        if(collectedMobs.size() < getMergeRequirement()) return;

        setIsInitiator(true);

        for (Entity entity : collectedMobs) {
            if(entity instanceof IMergingEntity mergingEntity) {
                mergingEntity.setIsActivelyMerging(true);
                addPendingMerge(mergingEntity);
            }
        }

        setMergeT(0);
    }

    //Move mobs to average position
    default void tickMerging(ServerLevel slvl) {
        if(!getIsActivelyMerging()) return;
        if(!getIsInitiator()) return;

        double sx = 0, sy = 0, sz = 0;
        for (IMergingEntity m : getPendingMerge()) {
            Vec3 p = m.getEntity().position();
            sx += p.x;
            sy += p.y;
            sz += p.z;
        }
        int elems = getPendingMerge().size();
        Vec3 avgPos = new Vec3(sx / elems, sy / elems, sz / elems);

        //Move each entity towards it
        for(IMergingEntity mergingEntity : getPendingMerge()) {
            mergingEntity.getEntity().setNoGravity(true);
            Vec3 pos = mergingEntity.getEntity().position();
            Vec3 delta = avgPos.subtract(pos).scale(1.0/(MERGE_DURATION - getMergeT()));
            mergingEntity.getEntity().setDeltaMovement(delta);
        }

        addMergeT(1);

        if(getMergeT() >= MERGE_DURATION) {
            finalizeMerging(slvl);
        }
    }

    //Make mergering
    default void finalizeMerging(ServerLevel slvl) {
        if(!getIsInitiator()) return;

        onFinishedMerging(slvl);

        //Consume all that merged
        for(IMergingEntity mergingEntity : getPendingMerge()) {
            if(mergingEntity.getIsInitiator()) continue;
            mergingEntity.onMergedIntoInitiator(slvl);
            mergingEntity.getEntity().discard();
        }

        getPendingMerge().clear();
        setIsInitiator(false);
        setIsActivelyMerging(false);
    }

    //What happens when the initiator receives all merges
    void onFinishedMerging(ServerLevel slvl);

    //What happens if the mob merges into the initiator
    void onMergedIntoInitiator(ServerLevel slvl);

}
