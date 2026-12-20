package dev.helium;
import java.lang.management.ManagementFactory;
import java.lang.management.ThreadMXBean;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.Instant;
import java.util.Arrays;
import java.util.concurrent.atomic.AtomicBoolean;

/** Client frame intervals and sampled render-thread CPU time. */
public final class FrameMetrics {
    private static final boolean ENABLED = Boolean.parseBoolean(System.getProperty("helium.metrics", "false"));
    private static final long PERIOD = 15_000_000_000L;
    private static final long[] intervals = new long[2048];
    private static final AtomicBoolean WRITING = new AtomicBoolean();
    private static ThreadMXBean bean;
    private static boolean cpuAvailable;
    private static long previous, started, cpuStart, nextReport, cpuSum, sampleWall;
    private static int cursor, count, frame;
    private static boolean sampling;

    static {
        if (ENABLED) {
            try {
                bean = ManagementFactory.getThreadMXBean();
                cpuAvailable = bean.isCurrentThreadCpuTimeSupported() && bean.isThreadCpuTimeEnabled();
            } catch (RuntimeException | LinkageError ignored) { cpuAvailable = false; }
        }
    }
    public static void begin(boolean inWorld) {
        if (!ENABLED) return;
        if (!inWorld) {
            previous = nextReport = cpuSum = sampleWall = 0;
            cursor = count = frame = 0;
            sampling = false;
            return;
        }
        started = System.nanoTime();
        if (previous != 0) {
            long dt = started - previous;
            if (dt > 0) {
                intervals[cursor] = dt;
                cursor = (cursor + 1) % intervals.length;
                if (count < intervals.length) count++;
            }
        }
        previous = started;
        if (nextReport == 0) nextReport = started + PERIOD;
        sampling = cpuAvailable && (++frame & 7) == 0;
        if (sampling) cpuStart = bean.getCurrentThreadCpuTime();
    }
    public static void end(boolean inWorld) {
        if (!ENABLED || !inWorld || previous == 0) return;
        long now = System.nanoTime();
        if (sampling) {
            long cpu = bean.getCurrentThreadCpuTime() - cpuStart;
            if (cpu >= 0) { cpuSum += cpu; sampleWall += now - started; }
            sampling = false;
        }
        if (now < nextReport || count == 0) return;
        nextReport = now + PERIOD;
        if (!WRITING.compareAndSet(false, true)) return;
        long[] snapshot = Arrays.copyOf(intervals, count);
        long cpu = cpuSum, wall = sampleWall;
        cpuSum = sampleWall = 0;
        Thread writer = new Thread(() -> {
            try { writeReport(snapshot, cpu, wall); }
            catch (Exception ex) {
                System.getLogger("Helium").log(System.Logger.Level.WARNING, "Could not write frame metrics", ex);
            } finally { WRITING.set(false); }
        }, "Helium metrics");
        writer.setDaemon(true);
        writer.start();
    }
    private static void writeReport(long[] samples, long cpu, long wall) throws Exception {
        Arrays.sort(samples);
        double sum = 0;
        for (long n : samples) sum += n;
        double fps = 1e9 * samples.length / sum;
        double p95 = samples[(int)Math.ceil(samples.length * 0.95) - 1] / 1e6;
        double p99 = samples[(int)Math.ceil(samples.length * 0.99) - 1] / 1e6;
        double ratio = wall > 0 ? Math.min(1, (double)cpu / wall) : -1;
        String hint = ratio < 0 ? "CPU timing unavailable"
            : ratio > 0.75 ? "Render thread busy: inspect entity and mod rendering"
            : "Render thread waiting or off-thread work: check FPS cap, VSync, GPU and workers";
        String line = String.format(java.util.Locale.ROOT,
            "%s\t%.1f\t%.2f\t%.2f\t%.3f\t%.3f\t%s%n", Instant.now(), fps, p95, p99, ratio, CacheStats.hitRatio(), hint);
        Path dir = Path.of("logs");
        Files.createDirectories(dir);
        Path file = dir.resolve("helium-performance.tsv");
        if (!Files.exists(file)) Files.writeString(file, "time\tfps\tp95_ms\tp99_ms\trender_thread_cpu_ratio\theight_cache_sample_hit_ratio\thint\n",
            StandardOpenOption.CREATE, StandardOpenOption.APPEND);
        Files.writeString(file, line, StandardOpenOption.CREATE, StandardOpenOption.APPEND);
    }
    private FrameMetrics() {}
}


