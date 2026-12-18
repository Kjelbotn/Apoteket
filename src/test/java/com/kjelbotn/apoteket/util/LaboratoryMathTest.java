package com.kjelbotn.apoteket.util;

import com.kjelbotn.apoteket.block.SprinklerBlockEntity;
import com.kjelbotn.apoteket.block.WaterPumpBlockEntity;
import net.minecraft.core.Direction;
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
    void dryingItemScaleChangesSmoothlyAndClampsInvalidProgress() {
        assertEquals(0.40F, LaboratoryMath.dryingItemScale(0.0F), 1.0E-6F);
        assertEquals(0.37F, LaboratoryMath.dryingItemScale(0.5F), 1.0E-6F);
        assertEquals(0.34F, LaboratoryMath.dryingItemScale(1.0F), 1.0E-6F);
        assertEquals(0.40F, LaboratoryMath.dryingItemScale(-1.0F), 1.0E-6F);
        assertEquals(0.34F, LaboratoryMath.dryingItemScale(2.0F), 1.0E-6F);
        assertEquals(0.40F, LaboratoryMath.dryingItemScale(Float.NaN), 1.0E-6F);
        assertEquals(0.40F, LaboratoryMath.dryingItemScale(Float.POSITIVE_INFINITY), 1.0E-6F);
    }

    @Test
    void airflowMustReachTheRackFromTheFront() {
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
    void sprinklerRotorTurnsAtFourAndAHalfRevolutionsPerSecond() {
        assertEquals(0.0D, LaboratoryMath.sprinklerRotationRadians(0, 0.0F), 1.0E-9);
        // 4.5 rotations/second at 20 ticks/second = 81 degrees per tick.
        assertEquals(Math.PI / 2.0D, LaboratoryMath.sprinklerRotationRadians(10, 0.0F), 1.0E-9);
        assertEquals(Math.PI, LaboratoryMath.sprinklerRotationRadians(20, 0.0F), 1.0E-9);
        assertEquals(Math.toRadians(40.5D),
                LaboratoryMath.sprinklerRotationRadians(0, 0.5F), 1.0E-9);
        assertEquals(0.0D, LaboratoryMath.sprinklerRotationRadians(800, 0.0F), 1.0E-9);
        assertEquals(81.0D, LaboratoryMath.SPRINKLER_ROTATION_DEGREES_PER_TICK, 1.0E-9);
    }

    @Test
    void ventilationRotorTurnsAtFourAndAHalfRevolutionsPerSecond() {
        assertEquals(0.0F, LaboratoryMath.ventilationRotationDegrees(0, 0.0F), 1.0E-5F);
        // At 20 ticks per second, 4.5 rotations per second is 81 degrees per tick.
        assertEquals(90.0F, LaboratoryMath.ventilationRotationDegrees(10, 0.0F), 1.0E-5F);
        assertEquals(180.0F, LaboratoryMath.ventilationRotationDegrees(20, 0.0F), 1.0E-5F);
        assertEquals(40.5F, LaboratoryMath.ventilationRotationDegrees(0, 0.5F), 1.0E-5F);
        assertEquals(0.0F, LaboratoryMath.ventilationRotationDegrees(800, 0.0F), 1.0E-5F);
        assertEquals(81.0D, LaboratoryMath.VENTILATION_ROTATION_DEGREES_PER_TICK, 1.0E-9D);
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
    void sprinklerIrrigationAdvancesAcrossFiveDistinctSectors() {
        double halfAngle = Math.toRadians(26.0D);
        for (int pulse = 0; pulse < 5; pulse++) {
            double angle = LaboratoryMath.sprinklerIrrigationAngleRadians(pulse * 80L, 80);
            assertEquals(pulse * (Math.PI * 2.0D / 5.0D), angle, 1.0E-9);
        }
        assertEquals(0.0D, LaboratoryMath.sprinklerIrrigationAngleRadians(400, 80), 1.0E-9);
        for (int degrees = 0; degrees < 360; degrees++) {
            double target = Math.toRadians(degrees);
            int dx = (int) Math.round(Math.cos(target) * 4.0D);
            int dz = (int) Math.round(Math.sin(target) * 4.0D);
            boolean covered = false;
            for (int pulse = 0; pulse < 5; pulse++) {
                double angle = LaboratoryMath.sprinklerIrrigationAngleRadians(pulse * 80L, 80);
                covered |= LaboratoryMath.isInsideSprayArc(dx, dz, angle, halfAngle);
            }
            assertTrue(covered, "irrigation sequence should cover " + degrees + " degrees");
        }
    }

    @Test
    void fiveSprinklerPulseDirectionsCoverTheFullCircle() {
        double halfAngle = Math.toRadians(26.0D);
        for (int degrees = 0; degrees < 360; degrees++) {
            double angle = Math.toRadians(degrees);
            int dx = (int) Math.round(Math.cos(angle) * 4.0D);
            int dz = (int) Math.round(Math.sin(angle) * 4.0D);
            assertTrue(LaboratoryMath.isCoveredDuringSprinklerCycle(dx, dz, halfAngle),
                    "spray sequence should cover direction " + degrees + " degrees");
        }
    }

    @Test
    void sprinklerPulseConsumptionMatchesFortyPulsesPerFullTank() {
        assertEquals(40, SprinklerBlockEntity.CAPACITY / SprinklerBlockEntity.WATER_PER_CYCLE);
        assertEquals(3_200, (SprinklerBlockEntity.CAPACITY / SprinklerBlockEntity.WATER_PER_CYCLE)
                * SprinklerBlockEntity.CYCLE_TICKS);
    }

    @Test
    void pumpCapabilitiesAreRestrictedToRearIntakeAndFrontDischarge() {
        Direction[] facings = {Direction.NORTH, Direction.EAST, Direction.SOUTH, Direction.WEST};
        for (Direction facing : facings) {
            Direction rear = facing.getOpposite();
            assertTrue(LaboratoryMath.isPumpInputSide(facing, rear));
            assertFalse(LaboratoryMath.isPumpOutputSide(facing, rear));
            assertTrue(LaboratoryMath.isPumpOutputSide(facing, facing));
            assertFalse(LaboratoryMath.isPumpInputSide(facing, facing));
            assertFalse(LaboratoryMath.isPumpInputSide(facing, Direction.UP));
            assertFalse(LaboratoryMath.isPumpOutputSide(facing, Direction.DOWN));
        }
        assertFalse(LaboratoryMath.isPumpInputSide(null, Direction.NORTH));
        assertFalse(LaboratoryMath.isPumpOutputSide(Direction.NORTH, null));
    }

    @Test
    void naturalWaterIntakeAndPumpOutputHaveBalancedThroughput() {
        int sourceRate = LaboratoryMath.fluidRatePerTick(
                WaterPumpBlockEntity.SOURCE_BLOCK_VOLUME,
                WaterPumpBlockEntity.SOURCE_EXTRACTION_TICKS
        );
        int outputRate = LaboratoryMath.fluidRatePerTick(
                WaterPumpBlockEntity.TRANSFER_PER_CYCLE,
                WaterPumpBlockEntity.CYCLE_TICKS
        );
        assertEquals(25, sourceRate);
        assertEquals(sourceRate, outputRate);
        assertEquals(0, LaboratoryMath.fluidRatePerTick(100, 0));
    }
}
