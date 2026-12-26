package com.sumirelabs.pepesmending.mekanism;

import java.nio.FloatBuffer;

import com.sumirelabs.pepesmending.mixin.minecraft.ActiveRenderInfoAccessor;

/** What fits on the screen. */
public final class ScreenView {

    /** From the center of a block to its corners. */
    private static final double BLOCK_RADIUS = Math.sqrt(3) / 2;
    /** Walking tilts the view a little. */
    private static final double MARGIN = Math.toRadians(5);

    private ScreenView() {}

    /**
     * @return the cosine of the largest angle between the direction the player faces and the center of a block, at
     *         which a part of the block can still be on the screen
     */
    public static double minFacingDot(double distance) {
        if (distance <= BLOCK_RADIUS) return -1;
        FloatBuffer projection = ActiveRenderInfoAccessor.pepesmending$getProjection();
        return minFacingDot(projection.get(0), projection.get(5), distance);
    }

    /** The scales are those of the projection matrix: one divided by the tangent of half the angle of view. */
    static double minFacingDot(double scaleX, double scaleY, double distance) {
        double corner = Math.atan(Math.hypot(1 / scaleX, 1 / scaleY));
        return Math.cos(Math.min(Math.PI, corner + Math.asin(BLOCK_RADIUS / distance) + MARGIN));
    }

}
