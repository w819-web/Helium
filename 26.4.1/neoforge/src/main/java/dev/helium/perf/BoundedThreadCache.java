package dev.helium.perf;

import dev.helium.HeliumConfig;
import java.util.Arrays;
import java.util.function.IntSupplier;

/** Thread-confined, fixed-memory direct-mapped cache for pure calculations. */
public final class BoundedThreadCache {
    private final ThreadLocal<Worker> workers = ThreadLocal.withInitial(Worker::new);
    private static final class Worker {
        long[] keys = new long[2048]; int[] values = new int[2048];
        boolean[] occupied = new boolean[2048]; Object context;
        long hits, misses, collisions;
        void resizeIfNeeded() {
            int n = HeliumConfig.cacheEntriesPerThread;
            if (keys.length == n) return;
            keys = new long[n]; values = new int[n]; occupied = new boolean[n]; context = null;
        }
        void changeContext(Object next) {
            if (context != next) { Arrays.fill(occupied, false); context = next; }
        }
    }
    public int compute(long key, Object context, IntSupplier calculation) {
        if (!HeliumConfig.cacheUtilities) return calculation.getAsInt();
        Worker w = workers.get(); w.resizeIfNeeded(); w.changeContext(context);
        int slot = mix(key) & (w.keys.length - 1);
        if (w.occupied[slot] && w.keys[slot] == key) { w.hits++; return w.values[slot]; }
        if (w.occupied[slot]) w.collisions++;
        w.misses++; int value = calculation.getAsInt();
        w.keys[slot] = key; w.values[slot] = value; w.occupied[slot] = true;
        return value;
    }
    /** Returns a detached [hits, misses, collisions] snapshot for the calling thread. */
    public long[] currentThreadStats() {
        Worker w = workers.get(); return new long[]{w.hits, w.misses, w.collisions};
    }
    public void clearCurrentThread() { Worker w = workers.get(); Arrays.fill(w.occupied, false); w.context = null; }
    private static int mix(long x) {
        x ^= x >>> 33; x *= 0xff51afd7ed558ccdL; x ^= x >>> 33;
        x *= 0xc4ceb9fe1a85ec53L; x ^= x >>> 33; return (int) x;
    }
}
