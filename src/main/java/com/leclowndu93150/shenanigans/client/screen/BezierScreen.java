package com.leclowndu93150.shenanigans.client.screen;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import org.joml.Vector2f;

import java.util.Locale;

public class BezierScreen extends Screen {

    private final Vector2f[] controlPoints = new Vector2f[4];

    private ControlPointWidget[] pointWidgets;
    private EditBox[] xInputs;
    private EditBox[] yInputs;

    private boolean updatingFromDrag = false;
    private boolean updatingFromInput = false;

    private static final int[] POINT_COLORS = {
            0xFFFF0000,  // P0 - Red (start)
            0xFFFFAA00,  // P1 - Orange
            0xFF00AAFF,  // P2 - Cyan
            0xFF00FF00   // P3 - Green (end)
    };

    private static final int PANEL_WIDTH = 200;
    private static final int WIDGET_SIZE = 16;

    public BezierScreen() {
        super(Component.literal("Bezier Curve Editor"));

        controlPoints[0] = new Vector2f(0.15f, 0.25f);  // P0 - Red - top left
        controlPoints[1] = new Vector2f(0.85f, 0.15f);  // P1 - Orange - top right (handle for P0)
        controlPoints[2] = new Vector2f(0.15f, 0.85f);  // P2 - Cyan - bottom left (opposite of green, under red)
        controlPoints[3] = new Vector2f(0.85f, 0.75f);  // P3 - Green - bottom right
    }

    @Override
    protected void init() {
        super.init();

        pointWidgets = new ControlPointWidget[4];
        xInputs = new EditBox[4];
        yInputs = new EditBox[4];

        int canvasWidth = getCanvasWidth();
        int canvasHeight = getCanvasHeight();

        for (int i = 0; i < 4; i++) {
            final int index = i;

            int screenX = (int) (controlPoints[i].x * canvasWidth);
            int screenY = (int) (controlPoints[i].y * canvasHeight);

            pointWidgets[i] = new ControlPointWidget(
                    screenX - WIDGET_SIZE / 2,
                    screenY - WIDGET_SIZE / 2,
                    WIDGET_SIZE,
                    POINT_COLORS[i],
                    i,
                    (x, y) -> onPointDragged(index, x, y)
            );
            this.addRenderableWidget(pointWidgets[i]);

            int inputX = canvasWidth + 20;
            int inputY = 40 + i * 60;

            // X coordinate input
            xInputs[i] = new EditBox(this.font, inputX + 25, inputY, 60, 18,
                    Component.literal("X"));
            xInputs[i].setValue(String.format(Locale.US, "%.3f", controlPoints[i].x));
            xInputs[i].setMaxLength(8);
            xInputs[i].setFilter(this::isValidFloatInput);
            final int xIndex = i;
            xInputs[i].setResponder(value -> onInputChanged(xIndex, true, value));
            this.addRenderableWidget(xInputs[i]);

            // Y coordinate input
            yInputs[i] = new EditBox(this.font, inputX + 110, inputY, 60, 18,
                    Component.literal("Y"));
            yInputs[i].setValue(String.format(Locale.US, "%.3f", controlPoints[i].y));
            yInputs[i].setMaxLength(8);
            yInputs[i].setFilter(this::isValidFloatInput);
            final int yIndex = i;
            yInputs[i].setResponder(value -> onInputChanged(yIndex, false, value));
            this.addRenderableWidget(yInputs[i]);
        }
    }

    private boolean isValidFloatInput(String s) {
        if (s.isEmpty() || s.equals("-") || s.equals(".") || s.equals("-.") || s.equals(",") || s.equals("-,")) {
            return true;
        }
        try {
            Float.parseFloat(s.replace(',', '.'));
            return true;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    private void onPointDragged(int index, double screenX, double screenY) {
        if (updatingFromInput) return;

        int canvasWidth = getCanvasWidth();
        int canvasHeight = getCanvasHeight();

        float normX = (float) Math.max(0, Math.min(1, screenX / canvasWidth));
        float normY = (float) Math.max(0, Math.min(1, screenY / canvasHeight));

        controlPoints[index].set(normX, normY);

        if (xInputs != null && yInputs != null && xInputs[index] != null && yInputs[index] != null) {
            updatingFromDrag = true;
            xInputs[index].setValue(String.format(Locale.US, "%.3f", normX));
            yInputs[index].setValue(String.format(Locale.US, "%.3f", normY));
            updatingFromDrag = false;
        }
    }

    private void onInputChanged(int index, boolean isX, String value) {
        if (updatingFromDrag) return;

        try {
            float parsed = Float.parseFloat(value.replace(',', '.'));
            parsed = Math.max(0, Math.min(1, parsed));

            updatingFromInput = true;

            if (isX) {
                controlPoints[index].x = parsed;
            } else {
                controlPoints[index].y = parsed;
            }

            int canvasWidth = getCanvasWidth();
            int canvasHeight = getCanvasHeight();
            int screenX = (int) (controlPoints[index].x * canvasWidth);
            int screenY = (int) (controlPoints[index].y * canvasHeight);
            pointWidgets[index].setX(screenX - WIDGET_SIZE / 2);
            pointWidgets[index].setY(screenY - WIDGET_SIZE / 2);

            updatingFromInput = false;
        } catch (NumberFormatException ignored) {
        }
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        int canvasWidth = getCanvasWidth();
        int canvasHeight = getCanvasHeight();

        // Dark background for canvas area
        graphics.fill(0, 0, canvasWidth, canvasHeight, 0xFF1A1A2E);

        // Panel background
        graphics.fill(canvasWidth, 0, this.width, this.height, 0xFF2D2D44);

        // Panel border
        graphics.fill(canvasWidth, 0, canvasWidth + 1, this.height, 0xFF444466);

        BezierCurveRenderer.renderControlLines(graphics, controlPoints, canvasWidth, canvasHeight);

        BezierCurveRenderer.render(graphics, controlPoints, canvasWidth, canvasHeight);

        graphics.drawString(this.font, "Control Points", canvasWidth + 20, 15, 0xFFFFFFFF);

        for (int i = 0; i < 4; i++) {
            int labelY = 40 + i * 60;

            graphics.drawString(this.font, "P" + i, canvasWidth + 20, labelY + 5, POINT_COLORS[i]);

            graphics.drawString(this.font, "X:", canvasWidth + 20 + 10, labelY + 5, 0xFFAAAAAA);
            graphics.drawString(this.font, "Y:", canvasWidth + 20 + 95, labelY + 5, 0xFFAAAAAA);
        }

        int instructionY = this.height - 60;
        graphics.drawString(this.font, "Drag points or", canvasWidth + 20, instructionY, 0xFF888888);
        graphics.drawString(this.font, "edit coordinates", canvasWidth + 20, instructionY + 12, 0xFF888888);
        graphics.drawString(this.font, "ESC to close", canvasWidth + 20, instructionY + 30, 0xFF888888);

        super.render(graphics, mouseX, mouseY, partialTick);
    }

    private int getCanvasWidth() {
        return this.width - PANEL_WIDTH;
    }

    private int getCanvasHeight() {
        return this.height;
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        boolean result = super.mouseClicked(event, doubleClick);

        int canvasWidth = getCanvasWidth();
        if (event.x() >= canvasWidth) {
            for (int i = 0; i < 4; i++) {
                if (xInputs[i] != null && xInputs[i].isMouseOver(event.x(), event.y())) {
                    this.setFocused(xInputs[i]);
                    return true;
                }
                if (yInputs[i] != null && yInputs[i].isMouseOver(event.x(), event.y())) {
                    this.setFocused(yInputs[i]);
                    return true;
                }
            }
        }

        return result;
    }

    @Override
    public boolean charTyped(CharacterEvent event) {
        if (this.getFocused() instanceof EditBox box && box.charTyped(event)) {
            return true;
        }
        return super.charTyped(event);
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        if (this.getFocused() instanceof EditBox box && box.keyPressed(event)) {
            return true;
        }
        return super.keyPressed(event);
    }

    @Override
    public void onClose() {
        super.onClose();
    }

    public Vector2f[] getControlPoints() {
        return controlPoints;
    }
}
