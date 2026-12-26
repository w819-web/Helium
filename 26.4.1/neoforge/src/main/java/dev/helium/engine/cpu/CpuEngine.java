package dev.helium.engine.cpu;

import dev.helium.HeliumConfig;
import dev.helium.engine.chunk.ChunkEngine;

import java.lang.management.ManagementFactory;
import java.lang.management.OperatingSystemMXBean;
import java.lang.management.ThreadMXBean;

/** Low-frequency CPU pressure telemetry; it does not interfere with Minecraft worker pools. */
public final class CpuEngine {
    private static final CpuEngine INSTANCE = new CpuEngine();
    private final OperatingSystemMXBean os = ManagementFactory.getOperatingSystemMXBean();
    private final ThreadMXBean threads = ManagementFactory.getThreadMXBean();
    private volatile Snapshot latest = new Snapshot(-1.0, 0, 0, Runtime.getRuntime().availableProcessors());
    private long nextSampleNanos;
    private CpuEngine() {}
    public static CpuEngine instance() { return INSTANCE; }

    public void sampleIfDue(long nowNanos) {
        if (!HeliumConfig.cpuMonitor || nowNanos < nextSampleNanos) return;
        long interval = HeliumConfig.cpuSampleIntervalSeconds;
        if (ChunkEngine.instance().isUnderPressure()) interval = Math.min(60, interval * 2);
        nextSampleNanos = nowNanos + interval * 1_000_000_000L;
        latest = new Snapshot(os.getSystemLoadAverage(), threads.getThreadCount(),
                threads.getPeakThreadCount(), Runtime.getRuntime().availableProcessors());
    }
    public Snapshot snapshot() { return latest; }
    public record Snapshot(double systemLoadAverage, int liveThreads, int peakThreads, int processors) {}
}
