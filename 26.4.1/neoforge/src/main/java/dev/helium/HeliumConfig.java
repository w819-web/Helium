package dev.helium;

import net.neoforged.fml.loading.FMLPaths;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

/** Validated, dependency-free configuration. Settings are loaded once at startup. */
public final class HeliumConfig {
    private static final Properties VALUES = new Properties();
    private static final Path FILE = FMLPaths.CONFIGDIR.get().resolve("helium.properties");

    public static volatile boolean performanceLog;
    public static volatile boolean memoryMonitor;
    public static volatile boolean cacheUtilities;
    public static volatile int metricsIntervalSeconds;
    public static volatile int cacheEntriesPerThread;
    public static volatile int memoryWarningPercent;
    public static volatile int memoryCheckIntervalSeconds;
    public static volatile boolean detailedGcMetrics;
    public static volatile boolean entityEngineEnabled;
    public static volatile int entityRenderDistance;
    public static volatile boolean entityCullingEnabled;
    public static volatile boolean chunkEngineEnabled;
    public static volatile boolean renderingEngineEnabled;
    public static volatile boolean particleEngineEnabled;
    public static volatile boolean removeEmptyParticleGroups;
    public static volatile boolean cpuMonitor;
    public static volatile int cpuSampleIntervalSeconds;
    public static volatile int chunkDedupProbeLimit;
    public static volatile boolean chunkMetrics;
    public static volatile int chunkQueuePressureThreshold;
    public static volatile boolean safeEntityDistanceCull;

    private HeliumConfig() {}

    public static synchronized void load() {
        VALUES.clear();
        setDefault("performanceLog", "false");
        setDefault("memoryMonitor", "true");
        setDefault("cacheUtilities", "true");
        setDefault("metricsIntervalSeconds", "15");
        setDefault("cacheEntriesPerThread", "2048");
        setDefault("memoryWarningPercent", "85");
        setDefault("memoryCheckIntervalSeconds", "5");
        setDefault("detailedGcMetrics", "true");
        setDefault("entityEngineEnabled", "true");
        setDefault("entityRenderDistance", "128");
        setDefault("entityCullingEnabled", "true");
        setDefault("chunkEngineEnabled", "true");
        setDefault("renderingEngineEnabled", "true");
        setDefault("particleEngineEnabled", "true");
        setDefault("removeEmptyParticleGroups", "true");
        setDefault("cpuMonitor", "true");
        setDefault("cpuSampleIntervalSeconds", "5");
        setDefault("chunkDedupProbeLimit", "16");
        setDefault("chunkMetrics", "true");
        setDefault("chunkQueuePressureThreshold", "8");
        setDefault("safeEntityDistanceCull", "false");

        try {
            Files.createDirectories(FILE.getParent());
            if (Files.isRegularFile(FILE)) {
                try (InputStream in = Files.newInputStream(FILE)) {
                    Properties existing = new Properties();
                    existing.load(in);
                    existing.forEach((key, value) -> VALUES.setProperty(key.toString(), value.toString()));
                }
            }
            performanceLog = bool("performanceLog", false);
            memoryMonitor = bool("memoryMonitor", true);
            cacheUtilities = bool("cacheUtilities", true);
            metricsIntervalSeconds = integer("metricsIntervalSeconds", 15, 5, 300);
            cacheEntriesPerThread = powerOfTwo("cacheEntriesPerThread", 2048, 256, 16384);
            memoryWarningPercent = integer("memoryWarningPercent", 85, 50, 98);
            memoryCheckIntervalSeconds = integer("memoryCheckIntervalSeconds", 5, 2, 60);
            detailedGcMetrics = bool("detailedGcMetrics", true);
            entityEngineEnabled = bool("entityEngineEnabled", true);
            entityRenderDistance = integer("entityRenderDistance", 128, 16, 512);
            entityCullingEnabled = bool("entityCullingEnabled", true);
            chunkEngineEnabled = bool("chunkEngineEnabled", true);
            renderingEngineEnabled = bool("renderingEngineEnabled", true);
            particleEngineEnabled = bool("particleEngineEnabled", true);
            removeEmptyParticleGroups = bool("removeEmptyParticleGroups", true);
            cpuMonitor = bool("cpuMonitor", true);
            cpuSampleIntervalSeconds = integer("cpuSampleIntervalSeconds", 5, 2, 60);
            chunkDedupProbeLimit = integer("chunkDedupProbeLimit", 16, 4, 64);
            chunkMetrics = bool("chunkMetrics", true);
            chunkQueuePressureThreshold = integer("chunkQueuePressureThreshold", 8, 1, 128);
            safeEntityDistanceCull = bool("safeEntityDistanceCull", false);
            save();
        } catch (IOException exception) {
            applyDefaults();
            System.getLogger(Helium.MOD_ID).log(System.Logger.Level.WARNING,
                    "Could not load helium.properties; safe defaults are active.", exception);
        }
    }

    private static void setDefault(String key, String value) { VALUES.setProperty(key, value); }
    private static boolean bool(String key, boolean fallback) {
        String value = VALUES.getProperty(key);
        if (value == null) return fallback;
        if (value.equalsIgnoreCase("true")) return true;
        if (value.equalsIgnoreCase("false")) return false;
        return fallback;
    }
    private static int integer(String key, int fallback, int min, int max) {
        try { return Math.clamp(Integer.parseInt(VALUES.getProperty(key, Integer.toString(fallback)).trim()), min, max); }
        catch (RuntimeException ignored) { return fallback; }
    }
    private static int powerOfTwo(String key, int fallback, int min, int max) {
        int value = integer(key, fallback, min, max);
        return Integer.highestOneBit(value);
    }
    private static void save() throws IOException {
        try (OutputStream out = Files.newOutputStream(FILE)) {
            VALUES.store(out, "Helium 2.4.0 options. Restart Minecraft after editing.");
        }
    }
    private static void applyDefaults() {
        performanceLog = false;
        memoryMonitor = true;
        cacheUtilities = true;
        metricsIntervalSeconds = 15;
        cacheEntriesPerThread = 2048;
        memoryWarningPercent = 85;
        memoryCheckIntervalSeconds = 5;
        detailedGcMetrics = true;
        entityEngineEnabled = true;
        entityRenderDistance = 128;
        entityCullingEnabled = true;
        chunkEngineEnabled = true;
        renderingEngineEnabled = true;
        particleEngineEnabled = true;
        removeEmptyParticleGroups = true;
        cpuMonitor = true;
        cpuSampleIntervalSeconds = 5;
        chunkDedupProbeLimit = 16;
        chunkMetrics = true;
        chunkQueuePressureThreshold = 8;
        safeEntityDistanceCull = false;
    }
}
