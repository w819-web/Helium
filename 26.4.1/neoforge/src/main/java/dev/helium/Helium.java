package dev.helium;

import net.neoforged.fml.common.Mod;

/** Main entry point. No client-only classes are referenced from this class. */
@Mod(Helium.MOD_ID)
public final class Helium {
    public static final String MOD_ID = "helium";
    public static final String VERSION = "2.4.0";

    public Helium() {
        HeliumConfig.load();
        System.getLogger(MOD_ID).log(System.Logger.Level.INFO,
                "Helium " + VERSION + " initialized (standalone; no Ray/Iris integration).");
    }
}
