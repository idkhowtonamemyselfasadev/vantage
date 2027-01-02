package dev.vantage.rig;

import java.util.function.Supplier;

import dev.vantage.core.Category;
import dev.vantage.core.ModelArt;
import dev.vantage.core.Modules;
import dev.vantage.core.PaperShift;
import dev.vantage.core.Theme;
import dev.vantage.core.Toasts;
import dev.vantage.core.Ui;
import dev.vantage.gui.AboutScreen;
import dev.vantage.gui.BlockPickerScreen;
import dev.vantage.gui.ChangelogScreen;
import dev.vantage.gui.ClickGui;
import dev.vantage.gui.FeedbackScreen;
import dev.vantage.gui.FriendsScreen;
import dev.vantage.gui.HudEditScreen;
import dev.vantage.gui.VantageOptionsScreen;
import dev.vantage.gui.VantagePauseScreen;
import dev.vantage.gui.VantageServersScreen;
import dev.vantage.gui.VantageTitleScreen;
import dev.vantage.gui.VantageWorldsScreen;
import dev.vantage.gui.WaypointScreen;
import dev.vantage.gui.WelcomeScreen;
import dev.vantage.gui.WheelEditScreen;
import dev.vantage.gui.WheelScreen;
import dev.vantage.module.client.ClickGuiModule;
import dev.vantage.module.client.HudModule;
import dev.vantage.module.combat.TotemCounter;
import dev.vantage.module.cosmetic.BlockOutline;
import dev.vantage.module.donut.DonutWheel;
import dev.vantage.module.render.BlockEsp;
import dev.vantage.module.render.Fullbright;
import dev.vantage.module.render.ModuleList;
import dev.vantage.module.render.Radar;
import dev.vantage.module.render.TargetHud;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.client.gui.screens.Screen;

/**
 * The paper look (beta): it comes with the Beta features switch without a restart, the sheet unfolds while the colours change, every
 * screen draws in it, and switching beta off brings the normal look back exactly as it was.
 */
public class PaperRig implements FabricClientGameTest {
    private ClientGameTestContext game;

    @Override
    public void runTest(ClientGameTestContext context) {
        game = context;
        game.getInput().resizeWindow(1280, 720);
        int[] before = game.computeOnClient(mc -> palette());
        game.runOnClient(mc -> check(!Theme.paper(), "the normal look comes first"));
        show(VantageTitleScreen::new, "paper-off-title", 60);
        try (TestSingleplayerContext world = context.worldBuilder().create()) {
            world.getClientWorld().waitForChunksRender();
            world.getServer().runCommand("time set noon");
            world.getServer().runCommand("tp @a 0.5 -60 0.5 0 10");
            world.getServer().runCommand("summon cow 0.5 -60 3.5 {NoAI:1b,Rotation:[150f,0f]}");
            unfold();
            thereAndBackAgain();
            menu();
            hud();
            game.runOnClient(mc -> mc.setScreen(new VantagePauseScreen()));
            shot("paper-pause", 15);
            show(() -> new VantageOptionsScreen(null, net.minecraft.client.Minecraft.getInstance().options), "paper-options", 15);
            show(() -> new FriendsScreen(null), "paper-friends", 10);
            show(() -> new WaypointScreen(null), "paper-waypoints", 10);
            show(() -> new AboutScreen(null), "paper-about", 10);
            show(() -> new ChangelogScreen(null), "paper-changelog", 10);
            show(() -> new WelcomeScreen(null), "paper-welcome", 10);
            show(() -> new FeedbackScreen(null), "paper-feedback", 10);
            show(() -> new BlockPickerScreen(null, Modules.get(BlockEsp.class).blocks), "paper-blocks", 10);
            show(() -> new WheelScreen(Modules.get(DonutWheel.class), true), "paper-wheel", 10);
            show(() -> new WheelEditScreen(null, Modules.get(DonutWheel.class)), "paper-wheel-edit", 10);
            System.out.println("PAPER RIG PASS: The screens draw on paper");
        }
        show(VantageTitleScreen::new, "paper-title", 60);
        show(() -> new VantageWorldsScreen(null), "paper-worlds", 30);
        show(() -> new VantageServersScreen(null), "paper-servers", 20);
        back(before);
        game.getInput().resizeWindow(854, 480);
    }

    private void unfold() {
        game.runOnClient(mc -> { ClickGui.showSettings(); mc.setScreen(new ClickGui()); });
        game.waitTicks(20);
        game.takeScreenshot("paper-off-settings");
        game.runOnClient(mc -> {
            Modules.get(ClickGuiModule.class).betaFeatures.toggle();
            check(Modules.betaLook() && !Modules.betaNeedsRestart(), "the switch needs no restart");
        });
        game.waitFor(mc -> PaperShift.running());
        boolean[] seen = new boolean[3];
        for (int i = 0; i < 200 && game.computeOnClient(mc -> PaperShift.running()); i++) {
            float p = game.computeOnClient(mc -> PaperShift.progress());
            boolean paper = game.computeOnClient(mc -> Theme.paper());
            check(p > 0.40f || !paper, "the colours stay until the sheet covers the screen, at " + p);
            int part = p > 0.15f && p < 0.35f ? 0 : p > 0.62f && p < 0.85f ? 2 : -1;
            if (part >= 0 && !seen[part]) { seen[part] = true; game.takeScreenshot("paper-shift-" + part); }
            game.waitTick();
        }
        game.runOnClient(mc -> check(Theme.paper() && !PaperShift.running(), "the paper look is there when the sheet is gone"));
        System.out.println("PAPER RIG PASS: The sheet unfolds and leaves the paper look");
        shot("paper-menu-settings", 20);
    }

    /** The same change in both directions, at full speed: this is what the switch looks like to a player. */
    private void thereAndBackAgain() {
        game.runOnClient(mc -> { ClickGui.show(Category.COSMETIC); mc.setScreen(new ClickGui()); });
        for (boolean paper : new boolean[] {false, true}) {
            game.waitTicks(15);
            System.out.println("PAPER RIG SHIFT " + System.currentTimeMillis());
            game.runOnClient(mc -> Modules.get(ClickGuiModule.class).paperLook.toggle());
            game.waitFor(mc -> PaperShift.running());
            game.waitFor(mc -> !PaperShift.running());
            check(game.computeOnClient(mc -> Theme.paper()) == paper, "the Paper look switch works by itself");
        }
        shot("paper-menu-again", 15);
    }

    /** The slim sheet is used like the old menu: a click switches, the arrow opens the settings, the words beside it change the list. */
    private void sheet() {
        game.runOnClient(mc -> {
            var bare = Modules.all().stream().filter(m -> m.owner == null && !(m instanceof ClickGuiModule) && !ModelArt.exists(ModelArt.slug(m.name))).map(m -> m.name).toList();
            check(bare.isEmpty(), "every module has a 3D model of its own, but these do not: " + bare);
            ClickGui.show(Category.RENDER);
            mc.setScreen(new ClickGui());
        });
        game.waitTicks(15);
        game.runOnClient(mc -> {
            ClickGui gui = (ClickGui) mc.screen;
            var fb = Modules.get(Fullbright.class);
            boolean was = fb.on();
            press(gui, fb, 0);
            check(fb.on() != was, "a click on a name switches the module");
            press(gui, fb, 0);
            check(fb.on() == was, "and back");
            check(gui.lastWindow[2] < gui.lastWindow[4] * 0.4f, "the sheet leaves most of the game in view");
            press(gui, Category.COSMETIC, 0);
        });
        game.waitTicks(10);
        game.runOnClient(mc -> {
            ClickGui gui = (ClickGui) mc.screen;
            check(gui.spot(Modules.get(BlockOutline.class)) != null, "the words beside the sheet change the category");
            press(gui, Modules.get(BlockOutline.class), 1);
        });
        game.waitTicks(15);
        game.runOnClient(mc -> check(((ClickGui) mc.screen).spot("master") != null, "a right click opens the settings"));
        shot("paper-sheet-page", 5);
        game.runOnClient(mc -> { ClickGui.showConfigs(); mc.setScreen(new ClickGui()); });
        shot("paper-sheet-configs", 20);
        System.out.println("PAPER RIG PASS: The sheet works like the menu");
    }

    private static void press(ClickGui gui, Object what, int button) {
        float[] at = gui.spot(what);
        check(at != null && gui.click(at[0], at[1], button), "there is something to click for " + what);
    }

    private void menu() {
        sheet();
        for (Category c : Category.values()) {
            game.runOnClient(mc -> { ClickGui.show(c); mc.setScreen(new ClickGui()); });
            shot("paper-menu-" + c.name().toLowerCase(), 20);
        }
        game.runOnClient(mc -> { ClickGui.show(Category.FINDER); ClickGui.expand(Modules.get(dev.vantage.module.finder.BaseFinder.class)); mc.setScreen(new ClickGui()); });
        shot("paper-menu-scanner", 20);
    }

    private void hud() {
        var on = java.util.List.of(HudModule.class, ModuleList.class, Radar.class, TargetHud.class, TotemCounter.class, dev.vantage.module.finder.BaseFinder.class);
        game.runOnClient(mc -> {
            for (var c : on) Modules.get(c).setEnabled(true);
            Toasts.ok("Paper look", "A toast on paper");
            Toasts.warn("Careful", "A warning on paper");
        });
        shot("paper-hud", 30);
        show(() -> new HudEditScreen(null), "paper-hud-edit", 10);
        game.runOnClient(mc -> { for (var c : on) Modules.get(c).setEnabled(false); });
    }

    private void back(int[] before) {
        game.runOnClient(mc -> Modules.get(ClickGuiModule.class).betaFeatures.toggle());
        game.waitTicks(5);
        game.runOnClient(mc -> {
            Theme.sync();
            check(!Theme.paper(), "switching beta off brings the normal look back");
            check(java.util.Arrays.equals(before, palette()), "every colour is what it was");
        });
        show(VantageTitleScreen::new, "paper-back-title", 60);
        System.out.println("PAPER RIG PASS: The normal look comes back unchanged");
    }

    private static int[] palette() {
        return new int[] {Ui.BG, Ui.BORDER, Ui.LINE, Ui.GLASS, Ui.FIELD, Ui.TEXT, Ui.SUB, Ui.FAINT, Ui.ACCENT, Ui.TITLE, Ui.WIN, Ui.SIDE, Ui.CARD, Ui.CARD_LINE, Ui.SELECT, Ui.WIN_LINE, Ui.ON_ACCENT,
                Ui.tone(0xF0191838), Ui.sheet(0x40101522), Theme.accent()};
    }

    private void show(Supplier<Screen> screen, String name, int ticks) {
        game.setScreen(screen);
        shot(name, ticks);
    }

    private void shot(String name, int ticks) {
        game.waitTicks(ticks);
        game.takeScreenshot(name);
        game.setScreen(() -> null);
    }

    private static void check(boolean ok, String what) {
        if (!ok) throw new AssertionError("FAIL: " + what);
    }
}
