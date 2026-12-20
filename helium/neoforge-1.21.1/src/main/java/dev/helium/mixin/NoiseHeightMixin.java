package dev.helium.mixin;
import dev.helium.HeightCache;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.NoiseBasedChunkGenerator;
import net.minecraft.world.level.levelgen.RandomState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(NoiseBasedChunkGenerator.class)
public abstract class NoiseHeightMixin {
    @Unique private final HeightCache helium$heights = new HeightCache();
    @Unique private static final boolean helium$enabled =
        Boolean.parseBoolean(System.getProperty("helium.heightCache", "true"));
    @Inject(method = "getBaseHeight", at = @At("HEAD"), cancellable = true, require = 0)
    private void helium$lookup(int x, int z, Heightmap.Types type, LevelHeightAccessor height,
                                  RandomState random, CallbackInfoReturnable<Integer> cir) {
        if (!helium$enabled) return;
        if (((Object)this).getClass() != NoiseBasedChunkGenerator.class) return;
        int result = helium$heights.get(x, z, type, height, random);
        if (result != Integer.MIN_VALUE) cir.setReturnValue(result);
    }
    @Inject(method = "getBaseHeight", at = @At("RETURN"), require = 0)
    private void helium$store(int x, int z, Heightmap.Types type, LevelHeightAccessor height,
                                 RandomState random, CallbackInfoReturnable<Integer> cir) {
        if (helium$enabled && ((Object)this).getClass() == NoiseBasedChunkGenerator.class)
            helium$heights.put(x, z, type, height, random, cir.getReturnValue());
    }
}

