package dev.helium.mixin;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.tutorial.CompletedTutorialStepInstance;
import net.minecraft.client.tutorial.Tutorial;
import net.minecraft.client.tutorial.TutorialStepInstance;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Tutorial.class)
public abstract class CompletedTutorialMixin {
    @Shadow @Final private Minecraft minecraft;
    @Shadow private TutorialStepInstance instance;
    @Shadow @Final private List<?> timedToasts;
    @Inject(method = "tick", at = @At("HEAD"), cancellable = true, require = 0)
    private void helium$skipCompleted(CallbackInfo ci) {
        if (minecraft.level != null && instance != null
                && instance.getClass() == CompletedTutorialStepInstance.class && timedToasts.isEmpty()) {
            ci.cancel();
        }
    }
}
