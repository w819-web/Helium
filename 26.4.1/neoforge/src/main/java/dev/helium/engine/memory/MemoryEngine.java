package dev.helium.engine.memory;

import dev.helium.Helium;
import dev.helium.HeliumConfig;

import java.lang.management.GarbageCollectorMXBean;
import java.lang.management.ManagementFactory;
import java.lang.management.MemoryMXBean;
import java.util.List;

/** Heap/GC telemetry with bounded sampling frequency. Never forces garbage collection. */
public final class MemoryEngine {
    private static final MemoryEngine INSTANCE = new MemoryEngine();
    private final MemoryMXBean memory = ManagementFactory.getMemoryMXBean();
    private final List<GarbageCollectorMXBean> collectors = ManagementFactory.getGarbageCollectorMXBeans();
    private volatile Snapshot latest = new Snapshot(0, 0, -1, 0, 0, 0);
    private long nextSampleNanos;
    private long previousGcCount, previousGcMillis;
    private boolean warningActive;
    private MemoryEngine() {}
    public static MemoryEngine instance() { return INSTANCE; }

    public void sampleIfDue(long nowNanos) {
        if (!HeliumConfig.memoryMonitor || nowNanos < nextSampleNanos) return;
        nextSampleNanos = nowNanos + HeliumConfig.memoryCheckIntervalSeconds * 1_000_000_000L;
        var heap = memory.getHeapMemoryUsage();
        long used = heap.getUsed(), committed = heap.getCommitted(), max = heap.getMax();
        long count = 0, millis = 0;
        for (GarbageCollectorMXBean collector : collectors) {
            long c = collector.getCollectionCount(), t = collector.getCollectionTime();
            if (c > 0) count += c;
            if (t > 0) millis += t;
        }
        long dc = Math.max(0, count - previousGcCount);
        long dm = Math.max(0, millis - previousGcMillis);
        previousGcCount = count;
        previousGcMillis = millis;
        latest = new Snapshot(used, committed, max, dc, dm, max > 0 ? (int) (used * 100L / max) : 0);
        boolean overLimit = max > 0 && latest.percentOfMax() >= HeliumConfig.memoryWarningPercent;
        if (overLimit && !warningActive) {
            System.getLogger(Helium.MOD_ID).log(System.Logger.Level.WARNING,
                    "Heap usage crossed {0}% of maximum. Helium will not force garbage collection.",
                    HeliumConfig.memoryWarningPercent);
        }
        warningActive = overLimit;
    }
    public Snapshot snapshot() { return latest; }
    public record Snapshot(long usedBytes, long committedBytes, long maxBytes,
                           long gcCountDelta, long gcMillisDelta, int percentOfMax) {}
}
