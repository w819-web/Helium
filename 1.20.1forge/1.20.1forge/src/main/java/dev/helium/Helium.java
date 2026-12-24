package dev.helium;
import net.minecraftforge.fml.common.Mod;
@Mod("helium")
public final class Helium {
    private static final double DISTANCE = readDistance();
    private static double readDistance() {
        try {
            double value = Double.parseDouble(System.getProperty("helium.particleDistance", "96"));
            return Double.isFinite(value) ? Math.max(32, Math.min(512, value)) : 96;
        } catch (NumberFormatException ex) { return 96; }
    }
    public static double distanceSquared() { return DISTANCE * DISTANCE; }
}
