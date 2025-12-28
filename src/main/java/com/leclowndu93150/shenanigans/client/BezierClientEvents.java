package com.leclowndu93150.shenanigans.client;

import com.leclowndu93150.shenanigans.Shenanigans;
import com.leclowndu93150.shenanigans.client.screen.BezierScreen;
import com.mojang.blaze3d.pipeline.BlendFunction;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.platform.DepthTestFunction;
import com.mojang.blaze3d.shaders.UniformType;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.Minecraft;
import net.minecraft.commands.Commands;
import net.minecraft.resources.Identifier;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.RegisterClientCommandsEvent;
import net.neoforged.neoforge.client.event.RegisterRenderPipelinesEvent;
import net.neoforged.neoforge.common.NeoForge;

public class BezierClientEvents {

    public static final RenderPipeline BEZIER_PIPELINE = RenderPipeline.builder()
            .withLocation(Identifier.fromNamespaceAndPath(Shenanigans.MODID, "pipeline/bezier_curve"))
            .withVertexShader(Identifier.fromNamespaceAndPath(Shenanigans.MODID, "core/bezier_curve"))
            .withFragmentShader(Identifier.fromNamespaceAndPath(Shenanigans.MODID, "core/bezier_curve"))
            .withVertexFormat(DefaultVertexFormat.POSITION_COLOR, VertexFormat.Mode.QUADS)
            .withBlend(BlendFunction.TRANSLUCENT)
            .withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST)
            .withCull(false)
            .withUniform("DynamicTransforms", UniformType.UNIFORM_BUFFER)
            .withUniform("Projection", UniformType.UNIFORM_BUFFER)
            .build();

    public static void init(IEventBus modEventBus) {
        modEventBus.addListener(BezierClientEvents::registerPipelines);
        NeoForge.EVENT_BUS.addListener(BezierClientEvents::registerClientCommands);
    }

    private static void registerPipelines(RegisterRenderPipelinesEvent event) {
        event.registerPipeline(BEZIER_PIPELINE);
    }

    private static void registerClientCommands(RegisterClientCommandsEvent event) {
        event.getDispatcher().register(
                Commands.literal("bezier")
                        .executes(context -> {
                            Minecraft.getInstance().execute(() ->
                                    Minecraft.getInstance().setScreen(new BezierScreen()));
                            return 1;
                        })
        );
    }
}
