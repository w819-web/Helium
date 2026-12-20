package dev.helium;
import java.lang.reflect.Method;

/** Optional access to the public Iris API. No Iris dependency is required. */
public final class ShaderDistance {
    private static boolean resolved;
    private static Object api;
    private static Method query;
    private static volatile long nextCheck;
    private static volatile boolean shaderActive;
    private static final double SHADER_DISTANCE_SQUARED = readDistance();
    private static double readDistance() {
        try {
            double d = Double.parseDouble(System.getProperty("helium.shaderParticleDistance", "64"));
            d = Double.isFinite(d) ? Math.max(32, Math.min(512, d)) : 64;
            return d * d;
        } catch (NumberFormatException ex) { return 64 * 64; }
    }
    public static double squared() {
        long now = System.nanoTime();
        if (nextCheck == 0 || now - nextCheck >= 0) refresh(now);
        return shaderActive ? SHADER_DISTANCE_SQUARED : Helium.distanceSquared();
    }
    private static synchronized void refresh(long now) {
        if (nextCheck != 0 && now - nextCheck < 0) return;
        if (!resolved) {
            resolved = true;
            try {
                Class<?> type = Class.forName("net.irisshaders.iris.api.v0.IrisApi");
                api = type.getMethod("getInstance").invoke(null);
                query = type.getMethod("isShaderPackInUse");
            } catch (ReflectiveOperationException | LinkageError | SecurityException ignored) {
                query = null;
            }
        }
        if (query != null) {

            if (nextCheck == 0 || now - nextCheck >= 0) {
                try {
                    shaderActive = Boolean.TRUE.equals(query.invoke(api));
                } catch (ReflectiveOperationException | LinkageError | SecurityException ignored) {
                    shaderActive = false;
                    query = null;
                }
                nextCheck = now + 1_000_000_000L;
            }
        }
        if (query == null) nextCheck = Long.MAX_VALUE;
    }
    private ShaderDistance() {}
}

