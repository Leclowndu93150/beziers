package com.leclowndu93150.shenanigans.client.screen;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

import java.util.function.BiConsumer;

public class ControlPointWidget extends AbstractWidget {

    private final int color;
    private final int index;
    private final BiConsumer<Double, Double> onDragCallback;
    private boolean isDragging = false;
    private double dragOffsetX = 0;
    private double dragOffsetY = 0;

    public ControlPointWidget(int x, int y, int size, int color, int index,
                              BiConsumer<Double, Double> onDragCallback) {
        super(x, y, size, size, Component.literal("Control Point P" + index));
        this.color = color;
        this.index = index;
        this.onDragCallback = onDragCallback;
    }

    @Override
    protected void renderWidget(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        int centerX = this.getX() + this.width / 2;
        int centerY = this.getY() + this.height / 2;
        int radius = this.width / 2;

        int borderColor = (this.isHovered() || isDragging) ? 0xFFFFFFFF : 0xFFAAAAAA;
        drawFilledCircle(graphics, centerX, centerY, radius, borderColor);

        drawFilledCircle(graphics, centerX, centerY, radius - 2, color);

        drawFilledCircle(graphics, centerX, centerY, 2, 0xFFFFFFFF);
    }

    private void drawFilledCircle(GuiGraphics graphics, int cx, int cy, int radius, int color) {
        for (int y = -radius; y <= radius; y++) {
            int halfWidth = (int) Math.sqrt(radius * radius - y * y);
            graphics.fill(cx - halfWidth, cy + y, cx + halfWidth + 1, cy + y + 1, color);
        }
    }

    @Override
    public void onClick(MouseButtonEvent event, boolean doubleClick) {
        isDragging = true;
        dragOffsetX = event.x() - this.getX();
        dragOffsetY = event.y() - this.getY();
    }

    @Override
    public void onRelease(MouseButtonEvent event) {
        isDragging = false;
    }

    @Override
    protected void onDrag(MouseButtonEvent event, double dx, double dy) {
        if (isDragging) {
            int newX = (int) (event.x() - dragOffsetX);
            int newY = (int) (event.y() - dragOffsetY);

            this.setX(newX);
            this.setY(newY);

            double centerX = this.getX() + this.width / 2.0;
            double centerY = this.getY() + this.height / 2.0;
            onDragCallback.accept(centerX, centerY);
        }
    }

    @Override
    protected void updateWidgetNarration(NarrationElementOutput output) {
        this.defaultButtonNarrationText(output);
    }
}
