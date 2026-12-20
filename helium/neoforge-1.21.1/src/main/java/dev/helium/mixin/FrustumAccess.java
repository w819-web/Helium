package dev.helium.mixin;

import net.minecraft.client.renderer.culling.Frustum;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(Frustum.class)
public interface FrustumAccess {
    @Invoker("cubeInFrustum")
    boolean helium$testCube(double minX, double minY, double minZ,
                                double maxX, double maxY, double maxZ);
}
