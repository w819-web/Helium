package dev.helium.perf;

/** Shared cache instances. Cache keys must include every input affecting the calculation. */
public final class HeliumCaches {
    public static final BoundedThreadCache INTEGER_RESULTS = new BoundedThreadCache();
    private HeliumCaches() {}
}
