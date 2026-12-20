package dev.helium;
import java.util.List;
import java.util.Set;
import org.objectweb.asm.tree.ClassNode;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;

/** Installs optional hooks only when explicitly enabled at startup. */
public final class HeliumMixinPlugin implements IMixinConfigPlugin {
    public void onLoad(String packageName) {}
    public String getRefMapperConfig() { return null; }
    public boolean shouldApplyMixin(String target, String mixin) {
        if (mixin.endsWith(".IrisRayEconomyMixin")) return useIrisRayEconomy();
        if (mixin.endsWith(".EntityFrustumMixin") || mixin.endsWith(".FrustumAccess")) return useEntityFrustum();
        if (mixin.endsWith(".CompletedTutorialMixin")) return enabled("helium.skipCompletedTutorial");
        if (mixin.endsWith(".FrameMetricsMixin")) return enabled("helium.metrics");
        if (mixin.endsWith(".ParticleEngineMixin")) return enabled("helium.particleFilter");
        if (mixin.endsWith(".NoiseHeightMixin")) return enabled("helium.heightCache");
        if (mixin.endsWith(".ItemDirectionsMixin"))
            return Boolean.parseBoolean(System.getProperty("helium.itemDirections", "true"));
        return true;
    }
    private static boolean useIrisRayEconomy() {
        try {
            var mods = net.neoforged.fml.loading.FMLLoader.getLoadingModList();
            var iris = mods == null ? null : mods.getModFileById("iris");
            return iris != null && iris.getMods().stream().anyMatch(m ->
                m.getModId().equals("iris") && m.getVersion().toString().equals("1.8.14-beta.1+mc1.21.1"));
        } catch (LinkageError | RuntimeException ex) { return false; }
    }
    private static boolean useEntityFrustum() {
        if (!Boolean.parseBoolean(System.getProperty("helium.entityFrustum", "true"))) return false;
        try {
            var mods = net.neoforged.fml.loading.FMLLoader.getLoadingModList();
            // Sodium modifies the same visibility method. Keep its implementation intact.
            return mods != null && mods.getModFileById("sodium") == null;
        } catch (LinkageError | RuntimeException ex) {
            return false;
        }
    }
    private static boolean enabled(String key) {
        return Boolean.parseBoolean(System.getProperty(key, "false"));
    }
    public void acceptTargets(Set<String> mine, Set<String> others) {}
    public List<String> getMixins() { return null; }
    public void preApply(String target, ClassNode node, String mixin, IMixinInfo info) {}
    public void postApply(String target, ClassNode node, String mixin, IMixinInfo info) {}
}


