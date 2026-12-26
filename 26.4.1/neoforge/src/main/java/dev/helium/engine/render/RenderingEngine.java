package dev.helium.engine.render;

import dev.helium.HeliumConfig;
import dev.helium.engine.entity.EntityEngine;
import dev.helium.engine.particle.ParticleEngine;
import net.minecraft.client.renderer.state.level.LevelRenderState;

/** Coordinates low-risk render-state reductions after vanilla state extraction. */
public final class RenderingEngine {
    private static final RenderingEngine INSTANCE = new RenderingEngine();
    private long framesProcessed;
    private RenderingEngine() {}
    public static RenderingEngine instance() { return INSTANCE; }

    public void optimizeExtractedState(LevelRenderState state) {
        if (!HeliumConfig.renderingEngineEnabled) return;
        framesProcessed++;
        EntityEngine.instance().optimize(state);
        ParticleEngine.instance().pruneEmptyGroups(state);
    }
    public long framesProcessed() { return framesProcessed; }
}
