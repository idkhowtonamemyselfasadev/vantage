package dev.vantage.rig;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.function.Supplier;

import com.mojang.authlib.GameProfile;
import dev.vantage.core.Category;
import dev.vantage.core.Config;
import dev.vantage.core.Module;
import dev.vantage.core.Modules;
import dev.vantage.core.Panic;
import dev.vantage.core.Theme;
import dev.vantage.gui.AboutScreen;
import dev.vantage.gui.ChangelogScreen;
import dev.vantage.gui.ClickGui;
import dev.vantage.gui.WelcomeScreen;
import dev.vantage.module.client.ClickGuiModule;
import dev.vantage.module.client.FrameBudget;
import dev.vantage.module.client.PanicKey;
import dev.vantage.module.combat.KillAura;
import dev.vantage.module.cosmetic.DamageNumbers;
import dev.vantage.module.cosmetic.KillEffect;
import dev.vantage.module.cosmetic.Pet;
import dev.vantage.module.finder.BaseFinder;
import dev.vantage.module.finder.SoundDetector;
import dev.vantage.setting.BetaSwitch;
import io.netty.channel.embedded.EmbeddedChannel;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestServerContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.network.protocol.game.ServerboundPlayerLoadedPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.CommonListenerCookie;

/**
 * What has to hold before a release: a new install greets you, no module is left behind the beta lock, every module survives being
 * switched on in a world, settings written by 1.0.42 are taken over, and the screens draw. Runs before {@link CombatRig} on an empty
 * config folder.
 */
public class ReleaseRig implements FabricClientGameTest {
    /** These do one thing when switched on (send a command, leave the server) or switch off everything else; Panic Key has a scene of its own. */
    private static final Set<String> NOT_ALONE = Set.of("Relog", "RTP Loop", "Macro", "Panic Key");

    private ClientGameTestContext game;
    private TestServerContext server;

    @Override
    public void runTest(ClientGameTestContext context) {
        game = context;
        newInstallIsWelcomed();
        nothingIsLeftInBeta();
        try (TestSingleplayerContext world = context.worldBuilder().create()) {
            server = world.getServer();
            world.getClientWorld().waitForChunksRender();
            server.runCommand("gamemode survival @a");
            server.runCommand("tp @a 0.5 -60 0.5 0 0");
            everyModuleRuns();
            everythingAtOnce();
            panicAndBack();
            oldSettingsAreTakenOver();
            auraHitsARealPlayer();
            screens();
        }
    }

    private void newInstallIsWelcomed() {
        game.waitFor(mc -> mc.screen instanceof WelcomeScreen w && w.frames > 2);
        game.takeScreenshot("release-welcome");
        game.runOnClient(mc -> {
            Module sound = Modules.get(SoundDetector.class);
            check(!sound.isEnabled(), "Sound Detector is off on a new install");
            WelcomeScreen.flip(sound);
            check(sound.isEnabled(), "the welcome screen switches Sound Detector on");
            Config.save();
            Config.load();
            check(sound.isEnabled(), "Sound Detector is still on after a restart");
            WelcomeScreen.flip(sound);
            check(!sound.isEnabled(), "the welcome screen switches Sound Detector off again");
            mc.screen.onClose();
        });
        game.waitTicks(5);
        check(!game.computeOnClient(mc -> mc.screen instanceof WelcomeScreen), "the welcome screen comes only once");
        pass("A new install is welcomed");
    }

    private void nothingIsLeftInBeta() {
        game.runOnClient(mc -> {
            check(!Modules.betaUnlocked(), "this run has no beta unlock");
            check(!Modules.anyBeta(), "no module is marked as beta");
            check(!Theme.paper() && !Modules.get(ClickGuiModule.class).paperLook.visible(), "without the beta switch the client keeps its normal look");
            for (Module m : Modules.everything()) {
                check(!m.locked(), m.name + " is there for everybody");
                check(!m.description.toLowerCase().contains("beta"), m.name + " does not call itself a beta");
                for (var s : m.settings) if (s.visible() && !(s instanceof BetaSwitch)) check(!(s.name + " " + s.description).toLowerCase().contains("beta"), m.name + " > " + s.name + " does not call itself a beta");
            }
        });
        pass("Nothing is left in beta");
    }

    private void everyModuleRuns() {
        List<String> names = game.computeOnClient(mc -> Modules.all().stream().filter(m -> !(m instanceof ClickGuiModule) && !NOT_ALONE.contains(m.name)).map(m -> m.name).toList());
        server.runCommand("summon cow 2.5 -60 4.5 {NoAI:1b}");
        server.runCommand("setblock 0 -60 5 chest");
        List<String> bad = new ArrayList<>();
        for (String n : names) {
            boolean was = game.computeOnClient(mc -> { boolean on = Modules.byName(n).isEnabled(); Modules.byName(n).setEnabled(true); return on; });
            game.waitTicks(4);
            if (game.computeOnClient(mc -> Modules.byName(n).faulted() || !Modules.byName(n).isEnabled())) bad.add(n);
            if (!was) game.runOnClient(mc -> Modules.byName(n).setEnabled(false));
            game.waitTick();
            if (game.computeOnClient(mc -> Modules.byName(n).faulted()) && !bad.contains(n)) bad.add(n);
        }
        check(bad.isEmpty(), "every module runs without an error, but these do not: " + bad);
        check(names.size() > 80, "the list of modules is complete, got " + names.size());
        pass("All " + names.size() + " modules switch on, run and switch off");
    }

    private void everythingAtOnce() {
        List<String> was = enabled();
        game.runOnClient(mc -> { for (Module m : Modules.all()) if (m.owner == null && !NOT_ALONE.contains(m.name) && !m.name.equals("Freecam")) m.setEnabled(true); });
        game.waitTicks(60);
        List<String> bad = game.computeOnClient(mc -> Modules.all().stream().filter(Module::faulted).map(m -> m.name).toList());
        check(bad.isEmpty(), "everything at once runs without an error, but these do not: " + bad);
        game.takeScreenshot("release-everything");
        game.runOnClient(mc -> { for (Module m : Modules.all()) if (m.owner == null && !was.contains(m.name)) m.setEnabled(false); });
        pass("Everything runs at once");
    }

    private void panicAndBack() {
        game.runOnClient(mc -> { Modules.get(BaseFinder.class).setEnabled(true); Modules.get(Pet.class).setEnabled(true); });
        List<String> before = enabled();
        game.runOnClient(mc -> Modules.get(PanicKey.class).setEnabled(true));
        game.waitTicks(5);
        List<String> during = new ArrayList<>(enabled());
        during.removeAll(List.of("ClickGUI", "Panic Key", "Streamer Mode"));
        check(during.isEmpty(), "Panic Key switches everything off, still on: " + during);
        game.runOnClient(mc -> Modules.get(PanicKey.class).setEnabled(false));
        game.waitTicks(5);
        check(!Panic.active() && enabled().equals(before), "Panic Key brings back what was on: " + before + " became " + enabled());
        game.runOnClient(mc -> { Modules.get(BaseFinder.class).setEnabled(false); Modules.get(Pet.class).setEnabled(false); });
        pass("Panic Key switches everything off and back on");
    }

    /** A settings file as 1.0.42 wrote it without the beta unlock, plus what it kept for somebody who had tried the betas. */
    private void oldSettingsAreTakenOver() {
        game.runOnClient(mc -> {
            Config.save();
            Path file = Config.dir().resolve("config.json");
            String now = read(file);
            write(file, """
                    {"v":2,"modules":{
                    "Base Finder":{"enabled":false,"bind":297,"settings":{"Min score":44.0,"Scoring v2 (beta)":false}},
                    "Sound Detector":{"enabled":true,"bind":-1,"settings":{}},
                    "Pet":{"enabled":true,"bind":-1,"settings":{"Distance":3.0}},
                    "ClickGUI":{"enabled":true,"bind":344,"settings":{"Descriptions":false,"Calm (beta)":true}}}}""");
            BaseFinder finder = Modules.get(BaseFinder.class);
            for (int round = 1; round <= 2; round++) { // the second round reads what this version wrote
                finder.threshold.reset();
                finder.scoringV2.reset();
                Modules.get(Pet.class).setEnabled(false);
                Modules.get(Pet.class).distance.reset();
                Modules.get(ClickGuiModule.class).calm.reset();
                Config.load();
                String when = round == 1 ? " from the old file" : " after saving it again";
                check(!finder.isEnabled() && finder.threshold.get() == 44.0, "Base Finder's settings" + when);
                check(!finder.scoringV2.on(), "the scoring somebody had chosen" + when);
                check(Modules.get(SoundDetector.class).isEnabled(), "Sound Detector still runs by itself" + when);
                check(Modules.get(Pet.class).isEnabled() && Modules.get(Pet.class).distance.get() == 3.0, "the pet" + when);
                check(ClickGuiModule.calmOn(), "Calm" + when);
                Config.save();
            }
            write(file, now);
            finder.scoringV2.reset();
            finder.threshold.reset();
            Config.load();
            Modules.get(Pet.class).setEnabled(false);
            Modules.get(ClickGuiModule.class).calm.reset();
            check(!Modules.get(SoundDetector.class).isEnabled(), "Sound Detector is off again");
        });
        pass("Settings from 1.0.42 are taken over");
    }

    /** A second player the server knows, standing in the world like anybody else: the hit has to land on the server. */
    private void auraHitsARealPlayer() {
        server.runCommand("kill @e[type=!player]");
        server.runCommand("item replace entity @a weapon.mainhand with iron_sword");
        server.runOnServer(s -> {
            ServerPlayer me = s.getPlayerList().getPlayers().getFirst();
            CommonListenerCookie cookie = CommonListenerCookie.createInitial(new GameProfile(java.util.UUID.nameUUIDFromBytes("RigSecond".getBytes(StandardCharsets.UTF_8)), "RigSecond"), false);
            ServerPlayer second = new ServerPlayer(s, me.level(), cookie.gameProfile(), cookie.clientInformation());
            Connection wire = new Connection(PacketFlow.SERVERBOUND);
            new EmbeddedChannel(wire);
            s.getPlayerList().placeNewPlayer(wire, second, cookie);
            second.connection.handleAcceptPlayerLoad(new ServerboundPlayerLoadedPacket());
        });
        server.runCommand("gamemode survival RigSecond");
        server.runCommand("tp RigSecond 0.5 -60 2.8");
        game.waitTicks(30);
        game.runOnClient(mc -> {
            for (Class<? extends Module> c : List.of(KillAura.class, DamageNumbers.class, KillEffect.class)) Modules.get(c).setEnabled(true);
            dev.vantage.core.Friends.toggle("RigSecond");
        });
        game.waitTicks(30);
        check(secondHealth() == 20, "a friend on the server is left alone, health " + secondHealth());
        game.runOnClient(mc -> dev.vantage.core.Friends.toggle("RigSecond"));
        game.waitTicks(40);
        check(secondHealth() < 20, "a player on the server is hit, health " + secondHealth());
        game.takeScreenshot("release-second-player");
        game.runOnClient(mc -> { for (Class<? extends Module> c : List.of(KillAura.class, DamageNumbers.class, KillEffect.class)) Modules.get(c).setEnabled(false); });
        server.runOnServer(s -> s.getPlayerList().remove(s.getPlayerList().getPlayerByName("RigSecond")));
        pass("Kill Aura hits a second player on the server and spares a friend");
    }

    private void screens() {
        for (Category c : Category.values()) {
            game.runOnClient(mc -> { ClickGui.show(c); mc.setScreen(new ClickGui()); });
            shot("release-menu-" + c.name().toLowerCase());
        }
        game.runOnClient(mc -> { ClickGui.show(Category.FINDER); ClickGui.expand(Modules.get(BaseFinder.class)); mc.setScreen(new ClickGui()); });
        shot("release-menu-scanner");
        game.runOnClient(mc -> { ClickGui.showSettings(); mc.setScreen(new ClickGui()); });
        shot("release-menu-settings");
        longDescription();
        show(() -> new AboutScreen(null), "release-about");
        show(() -> new ChangelogScreen(null), "release-changelog");
        pass("The screens draw");
    }

    /** A description that is cut off comes up whole once the mouse rests on its card. */
    private void longDescription() {
        game.runOnClient(mc -> { ClickGui.show(Category.CLIENT); mc.setScreen(new ClickGui()); });
        game.waitTicks(25);
        float[] at = game.computeOnClient(mc -> ((ClickGui) mc.screen).spot(Modules.get(FrameBudget.class)));
        double scale = game.computeOnClient(mc -> (double) dev.vantage.core.Ui.scale() * mc.getWindow().getScreenWidth() / mc.getWindow().getGuiScaledWidth());
        game.getInput().setCursorPos(at[0] * scale, at[1] * scale);
        game.waitTicks(25);
        check(game.computeOnClient(mc -> Modules.get(FrameBudget.class).description.equals(((ClickGui) mc.screen).shownTip())), "the whole description of Frame Budget comes up");
        shot("release-menu-tip");
    }

    // ---- helpers ----------------------------------------------------------------------------------------------------------------

    private void show(Supplier<Screen> screen, String name) {
        game.setScreen(screen);
        shot(name);
    }

    private void shot(String name) {
        game.waitTicks(25);
        game.takeScreenshot(name);
        game.setScreen(() -> null);
    }

    private List<String> enabled() {
        return game.computeOnClient(mc -> Modules.all().stream().filter(Module::isEnabled).map(m -> m.name).toList());
    }

    private float secondHealth() {
        return server.computeOnServer(s -> {
            ServerPlayer p = s.getPlayerList().getPlayerByName("RigSecond");
            return p == null ? -1 : p.getHealth();
        });
    }

    private static String read(Path file) {
        try {
            return Files.readString(file);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    private static void write(Path file, String text) {
        try {
            Files.writeString(file, text);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    private static void check(boolean ok, String what) {
        if (!ok) throw new AssertionError("FAIL: " + what);
    }

    private static void pass(String what) {
        System.out.println("RELEASE RIG PASS: " + what);
    }
}
