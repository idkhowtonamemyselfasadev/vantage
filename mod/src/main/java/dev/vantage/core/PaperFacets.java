package dev.vantage.core;

import java.util.ArrayList;
import java.util.List;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.gui.render.TextureSetup;
import net.minecraft.client.gui.render.state.GuiElementRenderState;
import net.minecraft.client.renderer.RenderPipelines;
import org.joml.Matrix3x2f;

/**
 * A batch of four-cornered facets for the GUI, drawn in the order they are added. The game's own GUI drawing knows only upright
 * rectangles; the unfolding sheet needs any four corners and soft shadows need a colour at each. Coordinates are in the pose at the time of creation.
 */
public final class PaperFacets implements GuiElementRenderState {
    /** Four corners counter-clockwise on screen, each with its colour. */
    private record Quad(float[] xy, int[] color) {}

    private final List<Quad> quads = new ArrayList<>();
    private final Matrix3x2f pose;
    private final ScreenRectangle scissor, bounds;

    /** x, y, w, h: a box that holds everything that will be added. */
    public PaperFacets(GuiGraphics g, int x, int y, int w, int h) {
        pose = new Matrix3x2f(g.pose());
        scissor = g.scissorStack.peek();
        ScreenRectangle box = new ScreenRectangle(x, y, w, h).transformMaxBounds(pose);
        bounds = scissor == null ? box : scissor.intersection(box);
    }

    /** Four corners with a colour each, counter-clockwise on screen. */
    public void quad(float x0, float y0, int c0, float x1, float y1, int c1, float x2, float y2, int c2, float x3, float y3, int c3) {
        quads.add(new Quad(new float[] {x0, y0, x1, y1, x2, y2, x3, y3}, new int[] {c0, c1, c2, c3}));
    }

    public void submit(GuiGraphics g) {
        if (bounds != null && !quads.isEmpty()) g.guiRenderState.submitGuiElement(this);
    }

    @Override
    public void buildVertices(VertexConsumer out) {
        for (Quad q : quads) for (int i = 0; i < 4; i++) out.addVertexWith2DPose(pose, q.xy[2 * i], q.xy[2 * i + 1]).setColor(q.color[i]);
    }

    @Override public RenderPipeline pipeline() { return RenderPipelines.GUI; }

    @Override public TextureSetup textureSetup() { return TextureSetup.noTexture(); }

    @Override public ScreenRectangle scissorArea() { return scissor; }

    @Override public ScreenRectangle bounds() { return bounds; }
}
