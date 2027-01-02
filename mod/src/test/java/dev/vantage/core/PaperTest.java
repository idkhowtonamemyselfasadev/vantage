package dev.vantage.core;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

/** The paper look: text reads on every preset, the models are whole, and the change between the looks keeps its order. */
class PaperTest {
    private static final String[] MODELS = {"mark", "finder", "render", "cosmetic", "donut", "combat", "client", "active", "settings", "keybinds", "friends", "configs", "waypoints", "hudlayout"};

    @AfterEach
    void normalAgain() {
        PaperShift.forget();
        Theme.apply("Vantage", 0, false);
    }

    private static double luminance(int c) {
        double l = 0;
        double[] w = {0.2126, 0.7152, 0.0722};
        for (int i = 0; i < 3; i++) {
            double v = (c >> 16 - 8 * i & 255) / 255.0;
            l += w[i] * (v <= 0.04045 ? v / 12.92 : Math.pow((v + 0.055) / 1.055, 2.4));
        }
        return l;
    }

    private static double contrast(int a, int b) {
        double x = luminance(a), y = luminance(b);
        return (Math.max(x, y) + 0.05) / (Math.min(x, y) + 0.05);
    }

    @Test
    void textReadsOnPaperWithEveryPreset() {
        for (Theme.Preset p : Theme.PRESETS) {
            Theme.apply(p.name(), 0xFFFFFF00, true);
            int[] text = {Ui.TEXT, Ui.SUB, Ui.FAINT, Ui.ACCENT, Theme.ink(Ui.GREEN), Theme.ink(Ui.YELLOW), Theme.ink(Ui.RED), Theme.ink(Ui.ORANGE), Theme.ink(Ui.TEAL), Theme.ink(Ui.BLUE), Theme.ink(0xFFFFFFFF)};
            for (int t : text) for (int on : new int[] {Ui.WIN, Ui.CARD})
                assertTrue(contrast(t, on) >= 4.3, p.name() + ": " + Integer.toHexString(t) + " on " + Integer.toHexString(on) + " has only " + contrast(t, on));
            assertTrue(contrast(Ui.ON_ACCENT, Ui.ACCENT) >= 4.3, p.name() + ": the label of an accent button");
            assertEquals(Ui.ON_ACCENT, Theme.ink(Ui.ON_ACCENT), "the white label stays white");
        }
    }

    @Test
    void theNormalLookKnowsNothingOfPaper() {
        Theme.apply("Vantage", 0, true);
        Theme.apply("Vantage", 0, false);
        assertFalse(Theme.paper());
        assertEquals(0xF60B0A20, Ui.WIN);
        assertEquals(0xFFE8ECF4, Ui.TEXT);
        assertEquals(0xFF7B6BFF, Ui.ACCENT);
        assertEquals(0x40101522, Ui.sheet(0x40101522));
        assertEquals(0xFFB1D069, Theme.ink(Ui.GREEN));
    }

    @Test
    void everyModelIsDrawnFromEverySide() {
        for (String n : MODELS) {
            assertTrue(PaperModel.of(n).size() > 8, n + " has a model of its own");
            for (int i = 0; i < 24; i++) {
                var v = PaperModel.of(n).view((float) (i * Math.PI / 12), 0.4f);
                assertTrue(v.size() >= 3, n + " turned by " + i * 15);
                for (var f : v) {
                    assertTrue(f.light() >= 0 && f.light() <= 1);
                    float area = 0; // y points down: counter-clockwise on screen is a negative area
                    for (int a = 0, k = f.xy().length; a < k; a += 2) area += f.xy()[a] * f.xy()[(a + 3) % k] - f.xy()[(a + 2) % k] * f.xy()[a + 1];
                    assertTrue(area < 0, n + ": a facet is the wrong way round and would not be drawn");
                }
            }
        }
    }

    @Test
    void theColoursChangeWhileTheSheetCoversTheScreen() {
        assertFalse(PaperShift.step(false, true, 1000));
        assertFalse(PaperShift.step(true, true, 1000), "nothing changes at once");
        assertTrue(PaperShift.running());
        assertFalse(PaperShift.step(true, true, 1000 + PaperShift.OPEN - 1));
        assertTrue(PaperShift.step(true, true, 1000 + PaperShift.OPEN + PaperShift.FLAT / 2));
        assertTrue(PaperShift.running(), "it still has to fold up");
        assertTrue(PaperShift.step(false, true, 1000 + PaperShift.OPEN + PaperShift.FLAT), "a second click waits");
        assertTrue(PaperShift.step(true, true, 1000 + PaperShift.OPEN + PaperShift.FLAT + PaperShift.CLOSE));
        assertFalse(PaperShift.running());
    }

    @Test
    void withoutTheMenuTheLookChangesAtOnce() {
        assertFalse(PaperShift.step(false, false, 1000));
        assertTrue(PaperShift.step(true, false, 1000));
        assertFalse(PaperShift.running());
        PaperShift.step(false, true, 2000);
        assertFalse(PaperShift.step(false, false, 2100), "the menu closed half way: no waiting");
        assertFalse(PaperShift.running());
    }
}
