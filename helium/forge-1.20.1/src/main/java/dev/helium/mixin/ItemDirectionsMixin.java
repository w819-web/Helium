package dev.helium.mixin;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.core.Direction;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(ItemRenderer.class)
public abstract class ItemDirectionsMixin {
    // renderModelLists only iterates this array. It is never passed to models.
    @Unique private static final Direction[] helium$directions = Direction.values();

    @Redirect(method = "renderModelLists",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/core/Direction;values()[Lnet/minecraft/core/Direction;", remap = false),
            require = 0)
    private Direction[] helium$directions() {
        return helium$directions;
    }
}
