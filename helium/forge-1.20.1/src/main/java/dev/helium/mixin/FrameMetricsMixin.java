package dev.helium.mixin;
import dev.helium.FrameMetrics;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Minecraft.class)
public abstract class FrameMetricsMixin {
    @Inject(method = "runTick", at = @At("HEAD"), require = 0)
    private void helium$begin(boolean render, CallbackInfo ci) {
        FrameMetrics.begin(((Minecraft)(Object)this).level != null);
    }
    @Inject(method = "runTick", at = @At("RETURN"), require = 0)
    private void helium$end(boolean render, CallbackInfo ci) {
        FrameMetrics.end(((Minecraft)(Object)this).level != null);
    }
}
