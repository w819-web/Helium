package dev.helium.engine.chunk;

import dev.helium.HeliumConfig;
import net.minecraft.core.BlockPos;

import java.util.Arrays;

/**
 * Bounded chunk-section rebuild telemetry. NeoForge's public event is observational;
 * this class deliberately does not cancel, reorder, or duplicate vanilla mesh jobs.
 */
public final class ChunkEngine {
    private static final ChunkEngine INSTANCE = new ChunkEngine(8192);
    private final long[] keys;
    private final int[] stamps;
    private final int mask;
    private int epoch = 1;
    private long queuedTotal, uniqueTotal, duplicateTotal, saturatedTotal;
    private long queuedTick, uniqueTick, duplicateTick;
    private long dispatcherSamples;
    private int lastCompileQueueSize;
    private int peakCompileQueueSize;
    private int lastFreeBufferCount;
    private int minimumFreeBufferCount = Integer.MAX_VALUE;

    private ChunkEngine(int capacity) {
        int size = 1;
        while (size < capacity) size <<= 1;
        keys = new long[size];
        stamps = new int[size];
        mask = size - 1;
    }

    public static ChunkEngine instance() { return INSTANCE; }

    /** Called on the main client thread when a section is queued for rebuilding. */
    public void onSectionQueued(BlockPos origin) {
        if (!HeliumConfig.chunkEngineEnabled || !HeliumConfig.chunkMetrics) return;
        queuedTotal++;
        queuedTick++;
        long key = pack(origin.getX() >> 4, origin.getY() >> 4, origin.getZ() >> 4);
        int slot = mix(key) & mask;
        int probes = Math.min(HeliumConfig.chunkDedupProbeLimit, keys.length);
        for (int i = 0; i < probes; i++) {
            if (stamps[slot] != epoch) {
                stamps[slot] = epoch;
                keys[slot] = key;
                uniqueTotal++;
                uniqueTick++;
                return;
            }
            if (keys[slot] == key) {
                duplicateTotal++;
                duplicateTick++;
                return;
            }
            slot = (slot + 1) & mask;
        }
        // Bounded probing avoids a pathological long event-handler stall.
        saturatedTotal++;
    }

    /** Samples the live vanilla section dispatcher without changing its scheduling policy. */
    public void sampleDispatcher(int compileQueueSize, int freeBufferCount) {
        if (!HeliumConfig.chunkEngineEnabled) return;
        lastCompileQueueSize = Math.max(0, compileQueueSize);
        lastFreeBufferCount = Math.max(0, freeBufferCount);
        peakCompileQueueSize = Math.max(peakCompileQueueSize, lastCompileQueueSize);
        minimumFreeBufferCount = Math.min(minimumFreeBufferCount, lastFreeBufferCount);
        dispatcherSamples++;
    }

    /** Lets diagnostic subsystems back off while the vanilla mesh queue is under pressure. */
    public boolean isUnderPressure() {
        return HeliumConfig.chunkEngineEnabled && (lastCompileQueueSize >= HeliumConfig.chunkQueuePressureThreshold
                || (dispatcherSamples > 0 && lastFreeBufferCount == 0));
    }

    public void beginTick() {
        queuedTick = uniqueTick = duplicateTick = 0;
        if (++epoch == 0) {
            Arrays.fill(stamps, 0);
            epoch = 1;
        }
    }

    public Metrics metrics() {
        return new Metrics(queuedTotal, uniqueTotal, duplicateTotal, saturatedTotal,
                queuedTick, uniqueTick, duplicateTick, dispatcherSamples, lastCompileQueueSize,
                peakCompileQueueSize, lastFreeBufferCount,
                minimumFreeBufferCount == Integer.MAX_VALUE ? -1 : minimumFreeBufferCount, isUnderPressure());
    }

    private static long pack(int x, int y, int z) {
        return ((long) (x & 0x3FFFFF) << 42) | ((long) (z & 0x3FFFFF) << 20) | (y & 0xFFFFF);
    }
    private static int mix(long x) {
        x ^= x >>> 33; x *= 0xff51afd7ed558ccdL; x ^= x >>> 33;
        x *= 0xc4ceb9fe1a85ec53L; x ^= x >>> 33; return (int) x;
    }

    public record Metrics(long queuedTotal, long uniqueTotal, long duplicateTotal, long saturatedTotal,
                          long queuedThisTick, long uniqueThisTick, long duplicateThisTick,
                          long dispatcherSamples, int lastCompileQueueSize, int peakCompileQueueSize,
                          int lastFreeBufferCount, int minimumFreeBufferCount, boolean underPressure) {}
}
