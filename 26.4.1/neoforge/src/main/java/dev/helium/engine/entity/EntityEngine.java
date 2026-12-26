package dev.helium.engine.entity;

import dev.helium.HeliumConfig;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.state.level.LevelRenderState;

import java.util.List;
import java.util.ListIterator;

/** Optional post-extraction distance culling using distance values already computed by vanilla. */
public final class EntityEngine {
    private static final EntityEngine INSTANCE = new EntityEngine();
    private long examined, culled, preservedSpecial, invalidDistances;
    private EntityEngine() {}
    public static EntityEngine instance() { return INSTANCE; }

    public void optimize(LevelRenderState levelState) {
        if (!HeliumConfig.entityEngineEnabled || !HeliumConfig.entityCullingEnabled
                || !HeliumConfig.safeEntityDistanceCull) return;
        List<EntityRenderState> states = levelState.entityRenderStates;
        double maxDistance = HeliumConfig.entityRenderDistance;
        double baseLimitSquared = maxDistance * maxDistance;
        ListIterator<EntityRenderState> iterator = states.listIterator();
        while (iterator.hasNext()) {
            EntityRenderState state = iterator.next();
            examined++;
            if (mustPreserve(state)) { preservedSpecial++; continue; }
            double distanceSquared = state.distanceToCameraSq;
            if (!Double.isFinite(distanceSquared) || distanceSquared < 0.0) { invalidDistances++; continue; }
            // The vanilla distance is already squared; this avoids sqrt and per-entity allocations.
            double extent = Math.max(0.0, state.boundingBoxWidth) + Math.max(0.0, state.boundingBoxHeight);
            double limit = maxDistance + extent;
            if (distanceSquared > Math.max(baseLimitSquared, limit * limit)) {
                iterator.remove();
                culled++;
            }
        }
    }

    private static boolean mustPreserve(EntityRenderState state) {
        return state.appearsGlowing() || state.outlineColor != EntityRenderState.NO_OUTLINE
                || state.nameTag != null || state.scoreText != null
                || (state.leashStates != null && !state.leashStates.isEmpty())
                || state.passengerOffset != null || state.isInvisible || state.displayFireAnimation;
    }
    public Metrics metrics() { return new Metrics(examined, culled, preservedSpecial, invalidDistances); }
    public record Metrics(long examined, long culled, long preservedSpecial, long invalidDistances) {
        public double cullRatio() { return examined == 0 ? 0.0 : (double) culled / examined; }
    }
}
