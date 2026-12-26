package dev.helium.perf;

/** Allocation-free helpers for hot paths; callers must supply already validated values. */
public final class PerformanceMath {
    private PerformanceMath() {}
    public static long squaredDistance(int ax, int ay, int az, int bx, int by, int bz) {
        long dx = (long) ax - bx, dy = (long) ay - by, dz = (long) az - bz;
        return dx * dx + dy * dy + dz * dz;
    }
    public static boolean withinSquaredDistance(int ax, int ay, int az, int bx, int by, int bz, long maxDistanceSquared) {
        return squaredDistance(ax, ay, az, bx, by, bz) <= maxDistanceSquared;
    }
    public static int clampPowerOfTwo(int requested, int minimum, int maximum) {
        int bounded = Math.max(minimum, Math.min(maximum, requested));
        return Integer.highestOneBit(bounded);
    }
}
