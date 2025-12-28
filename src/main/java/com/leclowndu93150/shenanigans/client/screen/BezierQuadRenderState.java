package com.leclowndu93150.shenanigans.client.screen;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.gui.render.TextureSetup;
import net.minecraft.client.gui.render.state.GuiElementRenderState;
import org.joml.Matrix3x2fc;
import org.jspecify.annotations.Nullable;

/**
 * A GuiElementRenderState that renders an arbitrary quad with per-vertex colors.
 * Used for rendering bezier curve segments through the GUI rendering pipeline.
 */
public record BezierQuadRenderState(
        RenderPipeline pipeline,
        TextureSetup textureSetup,
        Matrix3x2fc pose,
        float x0, float y0, int col0,
        float x1, float y1, int col1,
        float x2, float y2, int col2,
        float x3, float y3, int col3,
        @Nullable ScreenRectangle scissorArea,
        @Nullable ScreenRectangle bounds
) implements GuiElementRenderState {

    public BezierQuadRenderState(
            RenderPipeline pipeline,
            TextureSetup textureSetup,
            Matrix3x2fc pose,
            float x0, float y0, int col0,
            float x1, float y1, int col1,
            float x2, float y2, int col2,
            float x3, float y3, int col3,
            @Nullable ScreenRectangle scissorArea
    ) {
        this(pipeline, textureSetup, pose, x0, y0, col0, x1, y1, col1, x2, y2, col2, x3, y3, col3, scissorArea,
                getBounds(x0, y0, x1, y1, x2, y2, x3, y3, pose, scissorArea));
    }

    @Override
    public void buildVertices(VertexConsumer vertexConsumer) {
        vertexConsumer.addVertexWith2DPose(this.pose(), this.x0(), this.y0()).setColor(this.col0());
        vertexConsumer.addVertexWith2DPose(this.pose(), this.x1(), this.y1()).setColor(this.col1());
        vertexConsumer.addVertexWith2DPose(this.pose(), this.x2(), this.y2()).setColor(this.col2());
        vertexConsumer.addVertexWith2DPose(this.pose(), this.x3(), this.y3()).setColor(this.col3());
    }

    private static @Nullable ScreenRectangle getBounds(
            float x0, float y0, float x1, float y1,
            float x2, float y2, float x3, float y3,
            Matrix3x2fc pose, @Nullable ScreenRectangle scissorArea
    ) {
        int minX = (int) Math.floor(Math.min(Math.min(x0, x1), Math.min(x2, x3)));
        int minY = (int) Math.floor(Math.min(Math.min(y0, y1), Math.min(y2, y3)));
        int maxX = (int) Math.ceil(Math.max(Math.max(x0, x1), Math.max(x2, x3)));
        int maxY = (int) Math.ceil(Math.max(Math.max(y0, y1), Math.max(y2, y3)));

        ScreenRectangle bounds = new ScreenRectangle(minX, minY, maxX - minX, maxY - minY).transformMaxBounds(pose);
        return scissorArea != null ? scissorArea.intersection(bounds) : bounds;
    }
}
