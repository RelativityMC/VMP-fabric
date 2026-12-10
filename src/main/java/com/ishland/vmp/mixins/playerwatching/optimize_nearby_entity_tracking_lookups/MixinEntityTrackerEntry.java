package com.ishland.vmp.mixins.playerwatching.optimize_nearby_entity_tracking_lookups;

import com.ishland.vmp.common.playerwatching.EntityTrackerEntryExtension;
import net.minecraft.entity.Entity;
import net.minecraft.entity.movement.TickInterval;
import net.minecraft.server.network.EntityTrackerEntry;
import net.minecraft.util.math.MathHelper;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(EntityTrackerEntry.class)
public abstract class MixinEntityTrackerEntry implements EntityTrackerEntryExtension {


    @Shadow private int trackingTick;

    @Shadow @Final private TickInterval tickInterval;

    @Shadow public abstract void update();

    @Shadow protected abstract void syncEntityData();

    @Shadow @Final private Entity entity;

    @Shadow private int updatesWithoutVehicle;

    @Override
    public void vmp$tickAlways() {
        this.trackingTick = this.tickInterval.getNextTrackingTick(this.trackingTick);
        this.updatesWithoutVehicle = 1 << 16;
        this.entity.velocityDirty = true;
        this.update();
    }

    @Override
    public void vmp$syncEntityData() {
        trackingTick ++;
        if (this.tickInterval.isTrackingTick(this.trackingTick)) { // [VanillaCopy]
            this.syncEntityData();
        }
    }
}
