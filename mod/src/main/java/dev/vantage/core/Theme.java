package dev.vantage.core;

import java.util.HashMap;
import java.util.Map;

import dev.vantage.core.util.Colors;
import dev.vantage.module.client.ClickGuiModule;

/**
 * The client's colours. A preset picks the accent, and every navy tone of the menu and HUD is turned to the accent's hue
 * (Mono drops the colour out), so the whole client follows one look; text stays light so it reads on every preset.
 * Presets live on Client > ClickGUI > Theme; Custom takes the accent from the colour wheel there. The legacy names below
 * (BG, TEXT, ...) are kept for the chat and HUD code that used them; the text ones stay light, because the chat is always dark.
 *
 * The paper look (beta) is a second palette on top: white sheets, ink for text and the preset's accent, darkened until it reads
 * on white. {@link #sheet} holds what every dark tone of the kit becomes on paper, {@link #ink} does the same for text in any colour.
 * {@link PaperShift} plays the change from one look to the other.
 */
public final class Theme {
    public record Preset(String name, int accent) {}
    public static final Preset[] PRESETS = {
            new Preset("Vantage", 0xFF7B6BFF), new Preset("Crimson", 0xFFE4556A), new Preset("Emerald", 0xFF4CCF8E), new Preset("Ocean", 0xFF4FA9E8),
            new Preset("Midnight", 0xFF6F8CFF), new Preset("Sakura", 0xFFF28CC4), new Preset("Amber", 0xFFF0B24C), new Preset("Mono", 0xFFD2D6E0), new Preset("Custom", 0)};
    /** The Accent setting's old green default: it means "the theme's own accent", not green. */
    private static final int OLD_ACCENT = 0xFF6CBC7A;
    // the Vantage look, everything else is derived from it
    private static final int B_ACCENT = 0xFF7B6BFF, B_TITLE = 0xFF8D84F2, B_WIN = 0xF60B0A20, B_SIDE = 0xF2100F2C, B_CARD = 0xE8131230, B_CARD_LINE = 0xFF1F1E44,
            B_SELECT = 0xFF26245C, B_WIN_LINE = 0xFF1E1C44, B_BG = 0xE41B2132, B_GLASS = 0xD8151A28, B_FIELD = 0x70101522, B_BORDER = 0x60566080;

    public static int BG = B_BG, BG_HEADER = B_GLASS, BG_HOVER = 0x24FFFFFF, BG_SETTING = B_FIELD;
    public static final int TEXT = 0xFFE8ECF4, TEXT_DIM = 0xFFA3ACBE, TEXT_FAINT = 0xFF8A93A8, LINE = 0x24FFFFFF, RED = Ui.RED, YELLOW = Ui.YELLOW, GREEN = Ui.GREEN;

    private static String appliedTheme = "";
    private static int appliedAccent;
    private static boolean appliedOnce;
    private static float hue;
    private static boolean mono, plain = true;
    private static final Map<Integer, Integer> TONES = new HashMap<>();

    // the paper look: the white sheet, a card on it, a field, lines, and three strengths of ink
    private static final int P_WHITE = 0xFFFFFFFF, P_CARD = 0xFFF6F5FA, P_SIDE = 0xFFEDEBF3, P_LINE = 0xFFE9E7F0, P_EDGE = 0xFFD9D6E3,
            P_INK = 0xFF25223B, P_SUB = 0xFF5A5672, P_FAINT = 0xFF6D6984;
    /** The Vantage accent on paper: as deep as white needs it without going dull. */
    private static final int P_ACCENT = 0xFF5B4DE0;
    /** The white label on an accent button: one step off pure white, so {@link #ink} can tell it from white text that has to turn dark. */
    private static final int P_LABEL = 0xFFFEFEFE;
    /** Brightness (0 to 1, linear) text may have on the sheet: about 4.5 to 1 in contrast. */
    private static final float INK_MAX = 0.15f;
    private static boolean paper;
    /** The preset's own accent, for everything that is drawn in the world or on the dark chat. */
    private static int bright = B_ACCENT;
    private static final Map<Integer, Integer> SHEETS = new HashMap<>();

    /** The paper look is on screen now. */
    public static boolean paper() { return paper; }

    /** The user wants the paper look: beta features are on and Paper look is not switched off. */
    public static boolean paperWanted() {
        ClickGuiModule m = Modules.get(ClickGuiModule.class);
        return m != null && Modules.betaLook() && m.paperLook.on();
    }

    public static String[] names() {
        String[] out = new String[PRESETS.length];
        for (int i = 0; i < out.length; i++) out[i] = PRESETS[i].name();
        return out;
    }

    /** Applies the ClickGUI theme setting when it changed; called every frame from Ui.begin, cheap when nothing moved. */
    public static void sync() {
        ClickGuiModule m = Modules.get(ClickGuiModule.class);
        if (m == null) return;
        String theme = m.theme.get();
        int accent = m.accent.argb();
        boolean wantPaper = PaperShift.look(paperWanted());
        if (appliedOnce && accent == appliedAccent && wantPaper == paper && theme.equals(appliedTheme)) return; // no string is built per frame (B-174)
        appliedOnce = true;
        appliedTheme = theme;
        appliedAccent = accent;
        apply(theme, accent, wantPaper);
    }

    static void apply(String preset, int custom, boolean onPaper) {
        paper = false; // the tones below are the normal look's; layPaper replaces them

        int accent = B_ACCENT;
        for (Preset p : PRESETS) if (p.name().equals(preset) && p.accent() != 0) accent = p.accent();
        if (preset.equals("Custom")) {
            int c = 0xFF000000 | custom;
            accent = c == OLD_ACCENT ? B_ACCENT : c;
        }
        mono = preset.equals("Mono");
        plain = accent == B_ACCENT && !mono;
        float[] h = Colors.toHsv(accent);
        hue = h[0];
        TONES.clear();
        Ui.ACCENT = accent;
        Ui.TITLE = plain ? B_TITLE : Colors.fromHsv(h[0], h[1] * 0.75f, Math.min(1f, h[2] * 1.05f), 255);
        Ui.WIN = tone(B_WIN); Ui.SIDE = tone(B_SIDE); Ui.CARD = tone(B_CARD); Ui.CARD_LINE = tone(B_CARD_LINE);
        Ui.SELECT = tone(B_SELECT); Ui.WIN_LINE = tone(B_WIN_LINE); Ui.BG = tone(B_BG); Ui.GLASS = tone(B_GLASS);
        Ui.FIELD = tone(B_FIELD); Ui.BORDER = tone(B_BORDER);
        bright = accent;
        Ui.TEXT = TEXT; Ui.SUB = TEXT_DIM; Ui.FAINT = TEXT_FAINT; Ui.LINE = LINE; Ui.ON_ACCENT = TEXT;
        SHEETS.clear();
        paper = onPaper;
        if (paper) layPaper(accent);
        BG = Ui.BG; BG_HEADER = Ui.GLASS; BG_SETTING = Ui.FIELD;
    }

    private static void layPaper(int preset) {
        int accent = preset == B_ACCENT ? P_ACCENT : ink(preset);
        Ui.ACCENT = Ui.TITLE = accent;
        Ui.TEXT = P_INK; Ui.SUB = P_SUB; Ui.FAINT = P_FAINT; Ui.LINE = 0x1E25223B; Ui.ON_ACCENT = P_LABEL;
        Ui.WIN = P_WHITE; Ui.SIDE = P_SIDE; Ui.CARD = P_CARD; Ui.CARD_LINE = P_CARD; Ui.WIN_LINE = P_LINE;
        Ui.SELECT = Colors.mix(P_WHITE, accent, 0.12f);
        Ui.BG = 0xF2FFFFFF; Ui.GLASS = 0xF7FFFFFF; Ui.FIELD = P_SIDE; Ui.BORDER = 0x1E25223B;
        int veil = 0x99FFFFFF, scrim = 0x5A25223B, hover = 0xFFEDEBF3, edge = 0xFFC9C5D6;
        int[][] map = {
                // behind a screen: a white veil over the panorama and the paused game, a light shadow behind a window
                {0x66050817, veil}, {0x4A07061A, 0xDCFFFFFF}, {0xD60B0A20, 0xFAFFFFFF}, {0x90050817, scrim}, {0xB0050817, scrim}, {0x58050817, 0x4025223B}, {0x30050817, 0x2025223B},
                // cards, rows and buttons
                {0xF0191838, hover}, {0xF01B1A42, Colors.mix(P_CARD, accent, 0.07f)}, {0xF0201E4C, Colors.mix(P_CARD, accent, 0.12f)},
                {0xF0231F5C, accent}, {0xF02E2A78, Colors.mix(accent, 0xFF000000, 0.12f)}, {0xFF6C63D8, accent}, {0xFF3B3786, Colors.mix(P_EDGE, accent, 0.5f)},
                {0x3A2A2860, Colors.mix(P_CARD, accent, 0.05f)}, {0x4A3A3880, Colors.mix(P_CARD, accent, 0.10f)}, {0xFF3A2E3A, 0xFFEBD9A4},
                {0x30000000, 0x00FFFFFF}, {0x50000000, P_CARD}, {0x50584EC8, Colors.mix(P_CARD, accent, 0.25f)},
                // fields, tracks, edges
                {0x40101522, P_CARD}, {0x30101522, P_CARD}, {0x28101420, P_CARD}, {0xFF262A52, P_EDGE}, {0xFF262A4C, P_LINE}, {0xC0262A4C, P_LINE}, {0xFF3A3F66, edge},
                {0xFFB0A8FF, accent}, {0xFF343A66, 0xFFD3D0DE}, {0xFF4A4F86, 0xFFB3AFC4}, {0xFF1D1C42, P_CARD}, {0xFF2A2A3A, P_CARD}, {0xFF0A0D1E, 0xFFD3D0DE}, {0xFF23284A, edge}, {0x0023284A, 0},
                // light laid over the dark look becomes a touch of ink
                {0x28FFFFFF, hover}, {0x40FFFFFF, 0x2425223B}, {0x30FFFFFF, 0x2E25223B}, {0x24FFFFFF, 0x1625223B}, {0x20FFFFFF, 0x0E25223B}, {0x1CFFFFFF, 0x0E25223B}, {0x18FFFFFF, 0x0C25223B},
                {0x12FFFFFF, 0x0D25223B}, {0x10FFFFFF, 0x0A25223B}, {0x50808CFF, Ui.SELECT}, {0x40808CFF, Ui.SELECT}, {0x30808CFF, Ui.SELECT},
                // the wheel, labels, shadows
                {0xD0141826, 0xF2FFFFFF}, {0xE0121624, 0xFAFFFFFF}, {0xE0262D45, Colors.mix(P_CARD, accent, 0.18f)}, {0x70808AB0, 0x3825223B}, {0xE8141826, P_WHITE}, {0xE0131230, P_CARD},
                {0x38000000, 0x1625223B}, {0x90000000, 0x3025223B}, {0xFF07061A, P_WHITE}, {0xFF0B0A20, P_CARD}, {0xFFD6DAEC, P_INK}, {0xFFFFE9A0, P_INK}};
        for (int[] m : map) SHEETS.put(m[0], m[1]);
    }

    /** What a dark tone of the kit is on paper; the tone itself in the normal look. */
    public static int sheet(int base) {
        return paper ? SHEETS.getOrDefault(base, base) : base;
    }

    /** A text colour on paper: greys turn to ink, colours get darker until they read on white. Unchanged in the normal look. */
    public static int ink(int c) {
        if (!paper || (c & 0xFFFFFF) == (P_LABEL & 0xFFFFFF)) return c;
        float r = (c >> 16 & 255) / 255f, g = (c >> 8 & 255) / 255f, b = (c & 255) / 255f;
        float light = 0.2126f * r * r + 0.7152f * g * g + 0.0722f * b * b;
        if (light <= INK_MAX) return c;
        float hi = Math.max(r, Math.max(g, b)), lo = Math.min(r, Math.min(g, b));
        if (hi - lo < 0.10f * hi) return c & 0xFF000000 | P_INK & 0xFFFFFF;
        float k = (float) Math.sqrt(INK_MAX / light);
        return c & 0xFF000000 | Math.round(r * k * 255) << 16 | Math.round(g * k * 255) << 8 | Math.round(b * k * 255);
    }

    /** A navy tone of the Vantage look in the current theme's hue (unchanged on the Vantage preset, grey on Mono). */
    public static int tone(int base) {
        if (paper) return sheet(base);
        if (plain) return base;
        Integer t = TONES.get(base);
        if (t != null) return t;
        float[] h = Colors.toHsv(base);
        int out = Colors.fromHsv(hue, mono ? 0f : h[1], h[2], base >>> 24);
        TONES.put(base, out);
        return out;
    }

    public static int accent() {
        sync();
        return bright;
    }

    private Theme() {}
}
