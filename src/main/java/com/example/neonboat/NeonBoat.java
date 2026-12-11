package com.example.neonboat;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.vehicle.boat.Boat;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** Vanilla boat physics, 4 seats (2 front bench, 2 rear), custom item drop. */
public class NeonBoat extends Boat {
    // Seat positions in boat-local space (x = right, y = up, z = forward), in blocks.
    private static final Vec3[] SEATS = {
        new Vec3(-0.56, 0.30, -0.25), new Vec3( 0.56, 0.30, -0.25),
        new Vec3(-0.56, 0.30, -1.30), new Vec3( 0.56, 0.30, -1.30)
    };

    public NeonBoat(EntityType<? extends Boat> type, Level level) {
        super(type, level, () -> NeonBoatMod.NEON_BOAT_ITEM);
    }

    @Override
    protected int getMaxPassengers() {
        return 4;
    }

    @Override
    protected Vec3 getPassengerAttachmentPoint(Entity passenger, EntityDimensions dims, float scale) {
        int i = Math.max(0, Math.min(this.getPassengers().indexOf(passenger), SEATS.length - 1));
        Vec3 s = SEATS[i];
        // Rotate seat offset by the boat's yaw.
        float yaw = -this.getYRot() * ((float) Math.PI / 180F);
        double cos = Math.cos(yaw), sin = Math.sin(yaw);
        return new Vec3(s.x * cos + s.z * sin, s.y, s.z * cos - s.x * sin);
    }
}
