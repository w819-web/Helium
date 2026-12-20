package dev.helium;
import java.util.concurrent.atomic.LongAdder;

/** Samples cache effectiveness without a global counter on every lookup. */
public final class CacheStats {
    private static final LongAdder HITS = new LongAdder();
    private static final LongAdder MISSES = new LongAdder();
    public static void sample(boolean hit) { if (hit) HITS.increment(); else MISSES.increment(); }
    public static double hitRatio() {
        long h = HITS.sum(), m = MISSES.sum();
        return h + m == 0 ? -1 : (double)h / (h + m);
    }
    private CacheStats() {}
}
