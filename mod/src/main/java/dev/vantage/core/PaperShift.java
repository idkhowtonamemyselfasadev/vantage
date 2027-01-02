package dev.vantage.core;

import dev.vantage.core.util.Colors;
import dev.vantage.module.client.ClickGuiModule;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;

/**
 * The change between the normal and the paper look: a sheet of paper unfolds across the screen like a leporello, the colours change
 * while it covers everything, and it folds back into the edge where the menu's own sheet lies. Plays only in the menu, where the switch is; anywhere else, with
 * Animations off or Calm on, the look changes at once.
 */
public final class PaperShift {
    /** Unfolding, lying flat, folding up (milliseconds). The colours change in the middle of the flat part. */
    public static final long OPEN = 560, FLAT = 100, CLOSE = 620;
    private static final int PANELS = 8;

    private static Boolean shown;
    private static boolean target;
    private static long start;

    /** The look to draw with right now, given the one the user wants. Theme.sync asks every frame. */
    static boolean look(boolean wanted) {
        Minecraft mc = Minecraft.getInstance();
        boolean play = mc != null && mc.screen instanceof dev.vantage.gui.ClickGui && !still();
        return step(wanted, play, System.currentTimeMillis());
    }

    /** The clockwork without the game around it: a change that arrives while the sheet moves waits until it is gone. */
    static boolean step(boolean wanted, boolean play, long now) {
        if (shown == null) { shown = wanted; return wanted; }
        if (start != 0 && !play) { shown = target; start = 0; } // the menu was closed half way
        if (start == 0 && wanted != shown) {
            if (!play) return shown = wanted;
            target = wanted;
            start = now;
        }
        if (start != 0) {
            if (now - start >= OPEN + FLAT / 2) shown = target;
            if (now - start >= OPEN + FLAT + CLOSE) start = 0;
        }
        return shown;
    }

    private static boolean still() {
        ClickGuiModule m = Modules.get(ClickGuiModule.class);
        return m == null || !m.animations.on() || m.calm.on();
    }

    /** The sheet is on screen. */
    public static boolean running() { return start != 0; }

    /** For the rig: how far the change is, 0 to 1; 1 when none runs. */
    public static float progress() {
        return start == 0 ? 1f : Math.min(1f, (System.currentTimeMillis() - start) / (float) (OPEN + FLAT + CLOSE));
    }

    /** For the tests: as if the game had just started. */
    static void forget() { shown = null; start = 0; }

    private static float inOut(float t) {
        t = Math.max(0f, Math.min(1f, t));
        return t < 0.5f ? 4 * t * t * t : 1 - (float) Math.pow(-2 * t + 2, 3) / 2;
    }

    /** Draws the sheet over everything drawn so far. Call last, outside Ui.begin. */
    public static void render(GuiGraphics g) {
        if (start == 0) return;
        long t = System.currentTimeMillis() - start;
        boolean closing = t > OPEN + FLAT;
        float open = closing ? 1f - inOut((t - OPEN - FLAT) / (float) CLOSE) : inOut(t / (float) OPEN);
        if (open <= 0.001f) return;
        var win = Minecraft.getInstance().getWindow();
        float d = win.getGuiScale(), W = win.getWidth(), H = win.getHeight();
        double angle = (1 - open) * Math.PI / 2;
        float panel = W / PANELS, wide = panel * (float) Math.cos(angle), deep = (float) Math.sin(angle);
        // it unfolds out of the left edge, where the menu's sheet lies, and folds back into it; going back to the normal look it leaves to the right
        boolean fromLeft = target || !closing;
        g.nextStratum();
        g.pose().pushMatrix();
        g.pose().scale(1f / d, 1f / d);
        PaperFacets out = new PaperFacets(g, 0, 0, (int) Math.ceil(W), (int) Math.ceil(H));
        float edge = fromLeft ? wide * PANELS : W - wide * PANELS, soft = Math.min(W * 0.05f, W * 0.3f * deep + 1);
        int dark = Colors.fade(0xFF12101F, 0.30f * deep);
        // the shadow the sheet throws ahead of its edge
        if (fromLeft) out.quad(edge, 0, dark, edge, H, dark, edge + soft, H, dark & 0xFFFFFF, edge + soft, 0, dark & 0xFFFFFF);
        else out.quad(edge - soft, 0, dark & 0xFFFFFF, edge - soft, H, dark & 0xFFFFFF, edge, H, dark, edge, 0, dark);
        float back = H * 0.045f * deep; // the folds that point away are a little smaller
        for (int i = 0; i < PANELS; i++) {
            float x0 = fromLeft ? i * wide : W - (PANELS - i) * wide, x1 = x0 + wide;
            float in0 = i % 2 == 0 ? back : 0, in1 = i % 2 == 0 ? 0 : back;
            int lit = Colors.mix(0xFFFFFFFF, i % 2 == 0 ? 0xFFFFFFFF : 0xFFB6B2C8, Math.min(1f, deep * 1.15f));
            int fold = Colors.mix(lit, 0xFF8A86A0, 0.22f * deep);
            int c0 = i % 2 == 0 ? fold : lit, c1 = i % 2 == 0 ? lit : fold;
            out.quad(x0, in0, c0, x0, H - in0, c0, x1, H - in1, c1, x1, in1, c1);
        }
        out.submit(g);
        g.pose().popMatrix();
    }

    private PaperShift() {}
}
