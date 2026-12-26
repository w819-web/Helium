package dev.helium.client;

import dev.helium.engine.chunk.ChunkEngine;
import dev.helium.engine.render.RenderingEngine;
import dev.helium.perf.FrameTelemetry;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.AddSectionGeometryEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.ExtractLevelRenderStateEvent;
import net.neoforged.neoforge.client.event.RenderFrameEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;

/** Public NeoForge event integration; no Mixin, no Ray/Iris linkage. */
@EventBusSubscriber(modid = "helium", value = Dist.CLIENT)
public final class HeliumClientEvents {
    private HeliumClientEvents() {}

    @SubscribeEvent
    public static void onFramePre(RenderFrameEvent.Pre event) {
        FrameTelemetry.onFrameStart();
    }

    @SubscribeEvent
    public static void onClientTickPre(ClientTickEvent.Pre event) {
        ChunkEngine.instance().beginTick();
    }

    @SubscribeEvent
    public static void onFramePost(RenderFrameEvent.Post event) {
        FrameTelemetry.onFrameEnd();
    }

    @SubscribeEvent
    public static void onExtractLevelState(ExtractLevelRenderStateEvent event) {
        RenderingEngine.instance().optimizeExtractedState(event.getRenderState());
    }

    @SubscribeEvent
    public static void onChunkSectionQueued(AddSectionGeometryEvent event) {
        ChunkEngine.instance().onSectionQueued(event.getSectionOrigin());
    }

    @SubscribeEvent
    public static void onAfterLevel(RenderLevelStageEvent.AfterLevel event) {
        var dispatcher = event.getLevelRenderer().sectionRenderDispatcher();
        if (dispatcher != null) {
            ChunkEngine.instance().sampleDispatcher(dispatcher.getCompileQueueSize(), dispatcher.getFreeBufferCount());
        }
    }
}
