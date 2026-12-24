package dev.helium.mixin;

import dev.helium.RayEconomy;
import java.util.Map;
import java.util.Properties;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Pseudo
@Mixin(targets = "net.irisshaders.iris.Iris", remap = false)
public abstract class IrisRayEconomyMixin {
    @Inject(method = "loadExternalShaderpack", at = @At("HEAD"), remap = false, require = 1)
    private static void helium$begin(String name, CallbackInfoReturnable<Boolean> ci) {
        RayEconomy.begin(name);
    }

    @ModifyArg(method = "loadExternalShaderpack", at = @At(value = "INVOKE",
        target = "Lnet/irisshaders/iris/shaderpack/ShaderPack;<init>(Ljava/nio/file/Path;Ljava/util/Map;Lcom/google/common/collect/ImmutableList;Z)V",
        remap = false), index = 1, remap = false, require = 1)
    private static Map<String, String> helium$adjust(Map<String, String> values) {
        return RayEconomy.adjust(values);
    }

    @ModifyArg(method = "loadExternalShaderpack", at = @At(value = "INVOKE",
        target = "Lnet/irisshaders/iris/Iris;tryUpdateConfigPropertiesFile(Ljava/nio/file/Path;Ljava/util/Properties;)V",
        remap = false), index = 1, remap = false, require = 1)
    private static Properties helium$restore(Properties properties) {
        return RayEconomy.restoreForSave(properties);
    }

    @Inject(method = "loadExternalShaderpack", at = @At("RETURN"), remap = false, require = 1)
    private static void helium$end(String name, CallbackInfoReturnable<Boolean> ci) {
        RayEconomy.end();
    }
}