package dev.helium.mixin;
import dev.helium.ShaderDistance;
import net.minecraft.client.Minecraft;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleEngine;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ParticleEngine.class)
public abstract class ParticleEngineMixin {
    @Unique private static final boolean helium$filterEnabled =
        Boolean.parseBoolean(System.getProperty("helium.particleFilter", "false"));
    @Inject(method = "add(Lnet/minecraft/client/particle/Particle;)V", at = @At("HEAD"), cancellable = true, require = 0)
    private void helium$filter(Particle particle, CallbackInfo ci) {
        if (!helium$filterEnabled) return;
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.gameRenderer == null || !minecraft.gameRenderer.getMainCamera().isInitialized()) return;
        Vec3 camera = minecraft.gameRenderer.getMainCamera().getPosition();
        AABB box = particle.getBoundingBox();
        double dx = (box.minX + box.maxX) * 0.5 - camera.x;
        double dy = (box.minY + box.maxY) * 0.5 - camera.y;
        double dz = (box.minZ + box.maxZ) * 0.5 - camera.z;
        if (dx * dx + dy * dy + dz * dz > ShaderDistance.squared()) ci.cancel();
    }
}


