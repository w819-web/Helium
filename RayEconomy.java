package dev.helium;

import java.util.HashMap;
import java.util.Map;
import java.util.Properties;

/** Temporary overrides for the tested Ray release. Never writes user settings. */
public final class RayEconomy {
    private static final Map<String, String> CAPS = Map.ofEntries(
        Map.entry("GI_SAMPLES", "1"),
        Map.entry("SHADOW_SAMPLES", "8"),
        Map.entry("SSR_STEPS", "8"),
        Map.entry("GODRAYS_SAMPLES", "6"),
        Map.entry("VL_SAMPLES", "4"),
        Map.entry("shadowMapResolution", "2048"),
        Map.entry("shadowDistance", "128")
    );
    private static final Map<String, String> FLOORS = Map.of(
        "LIGHT_TRACE_RES", "4", "CLOUD_RES", "4");
    private static final ThreadLocal<State> STATE = new ThreadLocal<>();
    private record State(boolean active, Map<String, String> original) {}

    public static void begin(String name) {
        STATE.remove();
        if (Boolean.parseBoolean(System.getProperty("helium.rayEconomy", "false"))
                && "Ray-0.1.0a0-5527c06-nightly.zip".equalsIgnoreCase(name)) {
            STATE.set(new State(true, null));
        }
    }

    public static Map<String, String> adjust(Map<String, String> input) {
        State state = STATE.get();
        if (state == null || !state.active()) return input;
        Map<String, String> original = new HashMap<>(input);
        STATE.set(new State(true, original));
        Map<String, String> result = new HashMap<>(input);
        CAPS.forEach((key, limit) -> clamp(result, key, limit, true));
        FLOORS.forEach((key, limit) -> clamp(result, key, limit, false));
        System.getLogger("Helium").log(System.Logger.Level.INFO,
            "Ray economy enabled for this load; shader detail may be reduced.");
        return result;
    }

    private static void clamp(Map<String, String> values, String key, String limit, boolean cap) {
        String current = values.get(key);
        if (current == null) {
            values.put(key, limit);
            return;
        }
        try {
            double value = Double.parseDouble(current), bound = Double.parseDouble(limit);
            if (Double.isFinite(value) && (cap ? value > bound : value < bound)) values.put(key, limit);
        } catch (NumberFormatException ignored) {
            // Unknown values are left alone.
        }
    }

    public static Properties restoreForSave(Properties properties) {
        State state = STATE.get();
        if (state == null || state.original() == null) return properties;
        Properties restored = new Properties();
        restored.putAll(properties);
        restoreKeys(restored, state.original(), CAPS);
        restoreKeys(restored, state.original(), FLOORS);
        return restored;
    }

    private static void restoreKeys(Properties output, Map<String, String> original, Map<String, String> keys) {
        for (String key : keys.keySet()) {
            if (original.containsKey(key)) output.setProperty(key, original.get(key));
            else output.remove(key);
        }
    }

    public static void end() { STATE.remove(); }
    private RayEconomy() {}
}