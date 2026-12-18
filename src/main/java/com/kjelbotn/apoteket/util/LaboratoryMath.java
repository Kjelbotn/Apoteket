package com.kjelbotn.apoteket.util;

import net.minecraft.core.Direction;

/**
 * Deterministic calculations shared by laboratory machines.
 * Kept independent of Minecraft state so edge cases can be unit-tested.
 */
public final class LaboratoryMath {
    public static final int TANK_VISUAL_LEVELS = 8;
    public static final int SPRINKLER_ROTATION_PERIOD_TICKS = 800;
    /** 4.5 revolutions per second at 20 Minecraft ticks per second. */
    public static final double SPRINKLER_ROTATION_DEGREES_PER_TICK = 81.0D;
    /** 4.5 revolutions per second at Minecraft's 20 ticks per second. */
    public static final double VENTILATION_ROTATION_DEGREES_PER_TICK = 81.0D;
    /** 800 ticks is 40 seconds, or exactly 180 full revolutions at 4.5 rps. */
    public static final int VENTILATION_ROTATION_PERIOD_TICKS = 800;

    private LaboratoryMath() {}

    /**
     * Returns the number of complete 1/8 tank bands. A partially filled band
     * is not displayed as a complete band.
     */
    public static int tankFillLevel(int amount, int capacity) {
        if (capacity <= 0) return 0;
        int clamped = Math.max(0, Math.min(amount, capacity));
        return (int) ((long) clamped * TANK_VISUAL_LEVELS / capacity);
    }

    /** Returns a rounded, human-readable percentage without overflow. */
    public static int percent(int amount, int capacity) {
        if (capacity <= 0) return 0;
        int clamped = Math.max(0, Math.min(amount, capacity));
        return (int) (((long) clamped * 100L + capacity / 2L) / capacity);
    }

    /**
     * Smoothly shrinks hanging items as moisture leaves them. Invalid progress
     * values fall back to the fresh-item size instead of propagating NaN to the renderer.
     */
    public static float dryingItemScale(float progress) {
        float safeProgress = Float.isFinite(progress)
                ? Math.max(0.0F, Math.min(1.0F, progress))
                : 0.0F;
        return 0.40F - safeProgress * 0.06F;
    }

    /** One progress unit per tick normally, two with effective airflow. */
    public static int dryingRate(boolean ventilated) {
        return ventilated ? 2 : 1;
    }

    /**
     * Checks whether a target is inside a fan's forward airflow corridor.
     * forwardX/forwardZ are the horizontal unit components of the fan facing.
     */
    public static boolean isInsideAirflow(int relativeX, int relativeY, int relativeZ,
                                          int forwardX, int forwardZ) {
        int forwardDistance = relativeX * forwardX + relativeZ * forwardZ;
        int lateralDistance = Math.abs(relativeX * forwardZ - relativeZ * forwardX);
        return forwardDistance >= 1
                && forwardDistance <= 4
                && lateralDistance <= 2
                && Math.abs(relativeY) <= 2;
    }

    /** The sprinkler's rotor turns at 4.5 revolutions per second, returning an interpolated angle in radians. */
    public static double sprinklerRotationRadians(long gameTime, float partialTick) {
        double ticks = Math.floorMod(gameTime, SPRINKLER_ROTATION_PERIOD_TICKS) + partialTick;
        double radians = Math.toRadians(ticks * SPRINKLER_ROTATION_DEGREES_PER_TICK);
        return radians % (Math.PI * 2.0D);
    }

    /**
     * Irrigation advances one 72-degree sector per watering pulse. The visible
     * rotor makes 18 full turns between 80-tick pulses, so its instantaneous
     * angle alone would otherwise irrigate the same sector every time.
     */
    public static double sprinklerIrrigationAngleRadians(long gameTime, int cycleTicks) {
        if (cycleTicks <= 0) return 0.0D;
        long pulse = Math.floorDiv(gameTime, cycleTicks);
        return Math.floorMod(pulse, 5L) * (Math.PI * 2.0D / 5.0D);
    }

    /** The ventilation fan turns at 4.5 revolutions per second, smoothly interpolated. */
    public static float ventilationRotationDegrees(long gameTime, float partialTick) {
        double ticks = Math.floorMod(gameTime, VENTILATION_ROTATION_PERIOD_TICKS) + partialTick;
        double degrees = ticks * VENTILATION_ROTATION_DEGREES_PER_TICK;
        return (float) (degrees % 360.0D);
    }

    public static boolean isWithinSprinklerRadius(int dx, int dz, int radius) {
        return (long) dx * dx + (long) dz * dz <= (long) radius * radius;
    }

    /**
     * Checks a two-nozzle spray axis. The second nozzle points exactly opposite
     * the first; the half-angle is applied to both sides of that axis.
     */
    public static boolean isInsideSprayArc(int dx, int dz, double sprayAngle, double halfAngle) {
        if (dx == 0 && dz == 0) return true;
        double targetAngle = Math.atan2(dz, dx);
        double difference = Math.abs(Math.atan2(
                Math.sin(targetAngle - sprayAngle),
                Math.cos(targetAngle - sprayAngle)
        ));
        return difference <= halfAngle || Math.PI - difference <= halfAngle;
    }

    /**
     * Five irrigation pulses cover the full circle in 72-degree steps. The
     * two opposing nozzles cover both ends of each spray axis.
     */
    public static boolean isCoveredDuringSprinklerCycle(int dx, int dz, double halfAngle) {
        for (int pulse = 0; pulse < 5; pulse++) {
            double angle = pulse * (Math.PI * 2.0D / 5.0D);
            if (isInsideSprayArc(dx, dz, angle, halfAngle)) {
                return true;
            }
        }
        return false;
    }

    /** True only for the rear-facing water intake of a horizontally oriented pump. */
    public static boolean isPumpInputSide(Direction facing, Direction side) {
        return facing != null && side != null
                && facing.getAxis().isHorizontal()
                && side == facing.getOpposite();
    }

    /** True only for the front-facing water discharge of a horizontally oriented pump. */
    public static boolean isPumpOutputSide(Direction facing, Direction side) {
        return facing != null && side != null
                && facing.getAxis().isHorizontal()
                && side == facing;
    }

    /** Integer fluid throughput per tick, returning zero for invalid intervals. */
    public static int fluidRatePerTick(int millibuckets, int ticks) {
        if (millibuckets <= 0 || ticks <= 0) return 0;
        return millibuckets / ticks;
    }
}
