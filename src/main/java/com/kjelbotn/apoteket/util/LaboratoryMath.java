package com.kjelbotn.apoteket.util;

/**
 * Small, deterministic calculations shared by laboratory machines.
 * Kept independent of Minecraft state so the edge cases can be unit-tested.
 */
public final class LaboratoryMath {
    public static final int TANK_VISUAL_LEVELS = 8;

    private LaboratoryMath() {}

    /**
     * Returns the number of complete 1/8 tank bands. A partially filled band
     * is not displayed as a complete band, avoiding a nearly empty tank
     * appearing 12.5% full.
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
}
