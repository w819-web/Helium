package dev.helium.engine.particle;

import dev.helium.HeliumConfig;
import net.minecraft.client.renderer.state.level.LevelRenderState;
import net.minecraft.client.renderer.state.level.ParticleGroupRenderState;
import net.minecraft.client.renderer.state.level.QuadParticleRenderState;

import java.util.ListIterator;

/** Removes empty vanilla quad render groups only; never discards live particle effects. */
public final class ParticleEngine {
    private static final ParticleEngine INSTANCE = new ParticleEngine();
    private long groupsVisited, emptyGroupsRemoved;
    private ParticleEngine() {}
    public static ParticleEngine instance() { return INSTANCE; }

    public void pruneEmptyGroups(LevelRenderState state) {
        if (!HeliumConfig.particleEngineEnabled || !HeliumConfig.removeEmptyParticleGroups) return;
        ListIterator<ParticleGroupRenderState> iterator = state.particlesRenderState.particles.listIterator();
        while (iterator.hasNext()) {
            ParticleGroupRenderState group = iterator.next();
            groupsVisited++;
            if (group instanceof QuadParticleRenderState quad && quad.isEmpty()) {
                iterator.remove();
                emptyGroupsRemoved++;
            }
        }
    }
    public Metrics metrics() { return new Metrics(groupsVisited, emptyGroupsRemoved); }
    public record Metrics(long groupsVisited, long emptyGroupsRemoved) {}
}
