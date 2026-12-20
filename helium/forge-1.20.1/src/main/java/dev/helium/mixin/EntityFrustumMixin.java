package dev.helium.mixin;

import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.phys.AABB;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;

/** Keeps vanilla visibility rules while avoiding an expanded AABB for ordinary bounds. */
@Mixin(EntityRenderer.class)
public abstract class EntityFrustumMixin {
    /**
     * @author Helium
     * @reason Skip the temporary inflated AABB for ordinary bounding boxes.
     */
    @Overwrite
    public boolean shouldRender(Entity entity, Frustum frustum, double x, double y, double z) {
        if (!entity.shouldRender(x, y, z)) return false;
        if (entity.noCulling) return true;
        AABB box = entity.getBoundingBoxForCulling();
        boolean visible;
        if (frustum.getClass() == Frustum.class
                && Double.isFinite(box.minX) && Double.isFinite(box.minY) && Double.isFinite(box.minZ)
                && Double.isFinite(box.maxX) && Double.isFinite(box.maxY) && Double.isFinite(box.maxZ)) {
            visible = ((FrustumAccess)(Object)frustum).helium$testCube(
                    box.minX - 0.5, box.minY - 0.5, box.minZ - 0.5,
                    box.maxX + 0.5, box.maxY + 0.5, box.maxZ + 0.5);
        } else {
            AABB expanded = box.inflate(0.5);
            if (expanded.hasNaN() || expanded.getSize() == 0) {
                expanded = new AABB(entity.getX() - 2, entity.getY() - 2, entity.getZ() - 2,
                        entity.getX() + 2, entity.getY() + 2, entity.getZ() + 2);
            }
            visible = frustum.isVisible(expanded);
        }
        if (!visible && entity instanceof Mob mob) {
            Entity holder = mob.getLeashHolder();
            if (holder != null) visible = frustum.isVisible(holder.getBoundingBoxForCulling());
        }
        return visible;
    }
}
