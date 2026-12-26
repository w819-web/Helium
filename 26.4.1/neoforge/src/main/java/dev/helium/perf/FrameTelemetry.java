package dev.helium.perf;

import dev.helium.Helium;
import dev.helium.HeliumConfig;
import dev.helium.engine.cpu.CpuEngine;
import dev.helium.engine.chunk.ChunkEngine;
import dev.helium.engine.memory.MemoryEngine;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.Instant;
import java.util.Arrays;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicBoolean;

/** Fixed-capacity frame sampler; file I/O and percentile sorting run off the render thread. */
public final class FrameTelemetry {
    private static final int CAPACITY = 2400;
    private static final long[] FRAME_NANOS = new long[CAPACITY];
    private static final long[] REPORT_SAMPLES = new long[CAPACITY];
    private static final AtomicBoolean REPORT_PENDING = new AtomicBoolean();
    private static final ExecutorService WRITER = Executors.newSingleThreadExecutor(r -> {
        Thread thread = new Thread(r, "Helium-telemetry");
        thread.setDaemon(true);
        return thread;
    });
    private static long previousFrame, nextReport;
    private static int cursor, size;
    private FrameTelemetry() {}

    public static void onFrameStart() {
        long now = System.nanoTime();
        if (HeliumConfig.performanceLog && previousFrame != 0) {
            long elapsed = now - previousFrame;
            if (elapsed > 0 && elapsed < 10_000_000_000L) {
                FRAME_NANOS[cursor] = elapsed;
                cursor = (cursor + 1) % CAPACITY;
                if (size < CAPACITY) size++;
            }
        }
        previousFrame = now;
        MemoryEngine.instance().sampleIfDue(now);
        CpuEngine.instance().sampleIfDue(now);
    }

    public static void onFrameEnd() {
        if (!HeliumConfig.performanceLog || size < 60 || ChunkEngine.instance().isUnderPressure()) return;
        long now = System.nanoTime();
        if (now < nextReport || !REPORT_PENDING.compareAndSet(false, true)) return;
        nextReport = now + HeliumConfig.metricsIntervalSeconds * 1_000_000_000L;
        int sampleCount = size;
        int start = (cursor - sampleCount + CAPACITY) % CAPACITY;
        for (int i = 0; i < sampleCount; i++) REPORT_SAMPLES[i] = FRAME_NANOS[(start + i) % CAPACITY];
        MemoryEngine.Snapshot memory = MemoryEngine.instance().snapshot();
        CpuEngine.Snapshot cpu = CpuEngine.instance().snapshot();
        WRITER.execute(() -> {
            try { writeSnapshot(REPORT_SAMPLES, sampleCount, memory, cpu); }
            catch (IOException exception) {
                System.getLogger(Helium.MOD_ID).log(System.Logger.Level.WARNING,
                        "Could not write performance report", exception);
            } finally { REPORT_PENDING.set(false); }
        });
    }

    private static void writeSnapshot(long[] samples, int sampleCount, MemoryEngine.Snapshot memory,
                                      CpuEngine.Snapshot cpu) throws IOException {
        Arrays.sort(samples, 0, sampleCount);
        long total = 0;
        for (int i = 0; i < sampleCount; i++) total += samples[i];
        double averageFps = total == 0 ? 0 : 1_000_000_000.0 * sampleCount / total;
        Path file = Path.of("logs", "helium-performance.tsv");
        Files.createDirectories(file.getParent());
        if (!Files.exists(file)) Files.writeString(file,
                "time\tavg_fps\tp50_ms\tp95_ms\tp99_ms\theap_used_mb\theap_committed_mb\theap_max_mb\tgc_count_delta\tgc_time_ms_delta\tcpu_load_average\tlive_threads\tpeak_threads\tprocessors\n",
                StandardOpenOption.CREATE, StandardOpenOption.APPEND);
        String line = String.format(java.util.Locale.ROOT,
                "%s\t%.2f\t%.3f\t%.3f\t%.3f\t%.1f\t%.1f\t%.1f\t%d\t%d\t%.2f\t%d\t%d\t%d%n",
                Instant.now(), averageFps, percentile(samples, sampleCount, .50) / 1_000_000.0,
                percentile(samples, sampleCount, .95) / 1_000_000.0, percentile(samples, sampleCount, .99) / 1_000_000.0,
                memory.usedBytes() / 1048576.0, memory.committedBytes() / 1048576.0,
                memory.maxBytes() / 1048576.0, memory.gcCountDelta(), memory.gcMillisDelta(),
                cpu.systemLoadAverage(), cpu.liveThreads(), cpu.peakThreads(), cpu.processors());
        Files.writeString(file, line, StandardOpenOption.CREATE, StandardOpenOption.APPEND);
    }
    private static long percentile(long[] sorted, int length, double p) {
        return sorted[Math.max(0, Math.min(length - 1, (int) Math.ceil(length * p) - 1))];
    }
}
