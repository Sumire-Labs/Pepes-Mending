package com.sumirelabs.pepesmending.mixin.minecraft;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;

import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.Vec3d;

/** Gives dedicated servers {@code getCenter}, see {@link EntityServerMixin}. Ravagers of Raids Backport use it. */
@Mixin(AxisAlignedBB.class)
public abstract class AxisAlignedBBServerMixin {

    @Shadow @Final public double minX;
    @Shadow @Final public double minY;
    @Shadow @Final public double minZ;
    @Shadow @Final public double maxX;
    @Shadow @Final public double maxY;
    @Shadow @Final public double maxZ;

    @Unique(silent = true)
    public Vec3d func_189972_c() {
        return new Vec3d((minX + maxX) * 0.5, (minY + maxY) * 0.5, (minZ + maxZ) * 0.5);
    }

}
