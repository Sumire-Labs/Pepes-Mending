package com.sumirelabs.pepesmending.mekanism;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ScreenViewTest {

    private static final double FAR = 1000;

    @Test
    void cornersOfAWideScreenAreInView() {
        assertTrue(inView(70, 16 / 9.0, 55, FAR));
        assertTrue(inView(90, 16 / 9.0, 63, FAR));
        assertFalse(inView(70, 16 / 9.0, 65, FAR));
        assertFalse(inView(70, 1, 55, FAR));
    }

    @Test
    void closeBlocksReachIntoTheView() {
        assertTrue(inView(70, 16 / 9.0, 80, 2));
        assertFalse(inView(70, 16 / 9.0, 80, FAR));
    }

    private static boolean inView(double fov, double aspect, double degrees, double distance) {
        double scaleY = 1 / Math.tan(Math.toRadians(fov / 2));
        return Math.cos(Math.toRadians(degrees)) >= ScreenView.minFacingDot(scaleY / aspect, scaleY, distance);
    }

}
