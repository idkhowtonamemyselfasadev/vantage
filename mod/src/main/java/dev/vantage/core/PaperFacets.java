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
 * A batch of flat coloured facets for the GUI, drawn in the order they are added. The game's own GUI drawing knows only upright
 * rectangles; the paper models and the unfolding sheet need any four corners. Coordinates are in the pose at the time of creation.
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

    /** A convex facet, corners as x, y pairs counter-clockwise on screen. soft = fade its edge out over one unit beyond it. */
    public void add(float[] xy, int color, boolean soft) {
        int n = xy.length / 2;
        if (soft) for (int i = 0; i < n; i++) {
            int j = (i + 1) % n;
            float ax = xy[2 * i], ay = xy[2 * i + 1], bx = xy[2 * j], by = xy[2 * j + 1], dx = bx - ax, dy = by - ay, l = (float) Math.sqrt(dx * dx + dy * dy);
            if (l < 1e-3f) continue;
            float nx = -dy / l, ny = dx / l; // to the right of the way from a to b: outside
            quad(ax, ay, color, ax + nx, ay + ny, color & 0xFFFFFF, bx + nx, by + ny, color & 0xFFFFFF, bx, by, color);
        }
        for (int i = 1; i + 1 < n; i += 2) {
            int j = Math.min(i + 2, n - 1);
            quad(xy[0], xy[1], color, xy[2 * i], xy[2 * i + 1], color, xy[2 * i + 2], xy[2 * i + 3], color, xy[2 * j], xy[2 * j + 1], color);
        }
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
