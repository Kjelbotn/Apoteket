package com.kjelbotn.apoteket.util;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class LaboratoryMathTest {
    @Test
    void tankGaugeUsesCompleteTwoBucketBands() {
        assertEquals(0, LaboratoryMath.tankFillLevel(0, 16_000));
        assertEquals(0, LaboratoryMath.tankFillLevel(1_999, 16_000));
        assertEquals(1, LaboratoryMath.tankFillLevel(2_000, 16_000));
        assertEquals(4, LaboratoryMath.tankFillLevel(8_000, 16_000));
        assertEquals(7, LaboratoryMath.tankFillLevel(15_999, 16_000));
        assertEquals(8, LaboratoryMath.tankFillLevel(16_000, 16_000));
    }

    @Test
    void tankGaugeClampsInvalidAmountsAndCapacity() {
        assertEquals(0, LaboratoryMath.tankFillLevel(-50, 16_000));
        assertEquals(8, LaboratoryMath.tankFillLevel(20_000, 16_000));
        assertEquals(0, LaboratoryMath.tankFillLevel(10, 0));
        assertEquals(0, LaboratoryMath.tankFillLevel(10, -1));
    }

    @Test
    void percentageIsRoundedAndBounded() {
        assertEquals(0, LaboratoryMath.percent(0, 16_000));
        assertEquals(50, LaboratoryMath.percent(8_000, 16_000));
        assertEquals(100, LaboratoryMath.percent(15_999, 16_000));
        assertEquals(0, LaboratoryMath.percent(-1, 16_000));
        assertEquals(100, LaboratoryMath.percent(17_000, 16_000));
        assertEquals(0, LaboratoryMath.percent(1, 0));
    }

    @Test
    void dryingRateDoublesOnlyWhenVentilated() {
        assertEquals(1, LaboratoryMath.dryingRate(false));
        assertEquals(2, LaboratoryMath.dryingRate(true));
    }

    @Test
    void airflowMustReachTheRackFromTheFront() {
        // East-facing fan: positive X is downstream.
        assertTrue(LaboratoryMath.isInsideAirflow(1, 0, 0, 1, 0));
        assertTrue(LaboratoryMath.isInsideAirflow(4, 2, 2, 1, 0));
        assertTrue(LaboratoryMath.isInsideAirflow(2, -2, -1, 1, 0));
        assertFalse(LaboratoryMath.isInsideAirflow(-1, 0, 0, 1, 0));
        assertFalse(LaboratoryMath.isInsideAirflow(5, 0, 0, 1, 0));
        assertFalse(LaboratoryMath.isInsideAirflow(2, 0, 3, 1, 0));
        assertFalse(LaboratoryMath.isInsideAirflow(2, 3, 0, 1, 0));
    }

    @Test
    void airflowWorksForAllHorizontalDirections() {
        assertTrue(LaboratoryMath.isInsideAirflow(0, 0, -3, 0, -1));
        assertTrue(LaboratoryMath.isInsideAirflow(-3, 0, 0, -1, 0));
        assertTrue(LaboratoryMath.isInsideAirflow(0, 0, 3, 0, 1));
    }

    @Test
    void sprinklerRotorMakesOneSmoothTurnEveryTwentySeconds() {
        assertEquals(0.0D, LaboratoryMath.sprinklerRotationRadians(0, 0.0F), 1.0E-9);
        assertEquals(Math.PI, LaboratoryMath.sprinklerRotationRadians(200, 0.0F), 1.0E-9);
        assertEquals(0.0D, LaboratoryMath.sprinklerRotationRadians(400, 0.0F), 1.0E-9);
        assertEquals(Math.PI / 400.0D,
                LaboratoryMath.sprinklerRotationRadians(0, 0.5F), 1.0E-9);
    }

    @Test
    void sprinklerWateringRadiusIsCircularAndBounded() {
        assertTrue(LaboratoryMath.isWithinSprinklerRadius(0, 0, 4));
        assertTrue(LaboratoryMath.isWithinSprinklerRadius(4, 0, 4));
        assertTrue(LaboratoryMath.isWithinSprinklerRadius(2, 3, 4));
        assertFalse(LaboratoryMath.isWithinSprinklerRadius(4, 1, 4));
        assertFalse(LaboratoryMath.isWithinSprinklerRadius(5, 0, 4));
    }

    @Test
    void twoNozzlesCoverBothEndsOfTheCurrentSprayAxis() {
        double halfAngle = Math.toRadians(26.0D);
        assertTrue(LaboratoryMath.isInsideSprayArc(4, 0, 0.0D, halfAngle));
        assertTrue(LaboratoryMath.isInsideSprayArc(-4, 0, 0.0D, halfAngle));
        assertFalse(LaboratoryMath.isInsideSprayArc(0, 4, 0.0D, halfAngle));
        assertTrue(LaboratoryMath.isInsideSprayArc(0, 4, Math.PI / 2.0D, halfAngle));
        assertTrue(LaboratoryMath.isInsideSprayArc(0, -4, Math.PI / 2.0D, halfAngle));
    }

    @Test
    void sprayArcHandlesAngleWrapAndTheSprinklerCenter() {
        double halfAngle = Math.toRadians(26.0D);
        assertTrue(LaboratoryMath.isInsideSprayArc(4, -1, Math.toRadians(350), halfAngle));
        assertTrue(LaboratoryMath.isInsideSprayArc(0, 0, 0.0D, halfAngle));
        assertFalse(LaboratoryMath.isInsideSprayArc(0, -4, 0.0D, halfAngle));
    }
}
