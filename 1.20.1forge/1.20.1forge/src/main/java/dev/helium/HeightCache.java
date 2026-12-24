package dev.helium;
import java.util.Arrays;

/** Bounded, allocation-free lookup after construction. Contexts are compared by identity. */
public final class HeightCache {
    private static final int MASK = 4095;
    private final long[] positions = new long[MASK + 1];
    private final Object[] types = new Object[MASK + 1];
    private final int[] heights = new int[MASK + 1];
    private int samples;
    private Object heightContext;
    private Object randomContext;
    private void selectContext(Object height, Object random) {
        if (heightContext != height || randomContext != random) {
            Arrays.fill(types, null);
            heightContext = height;
            randomContext = random;
        }
    }
    private static long position(int x, int z) {
        return ((long)x << 32) | (z & 0xffffffffL);
    }
    private static int slot(long pos, Object type) {
        long h = pos ^ (pos >>> 33);
        h *= 0xff51afd7ed558ccdL;
        h ^= h >>> 33;
        return ((int)h ^ System.identityHashCode(type)) & MASK;
    }
    public synchronized int get(int x, int z, Object type, Object height, Object random) {
        selectContext(height, random);
        long pos = position(x, z);
        int i = slot(pos, type);
        boolean hit = types[i] == type && positions[i] == pos;
        if ((++samples & 255) == 0) CacheStats.sample(hit);
        return hit ? heights[i] : Integer.MIN_VALUE;
    }
    public synchronized void put(int x, int z, Object type, Object height, Object random, int value) {
        selectContext(height, random);
        long pos = position(x, z);
        int i = slot(pos, type);
        positions[i] = pos;
        heights[i] = value;
        types[i] = type;
    }
}


