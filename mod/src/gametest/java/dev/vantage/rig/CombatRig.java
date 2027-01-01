package dev.vantage.rig;

import java.nio.charset.StandardCharsets;
import java.util.UUID;

import com.mojang.authlib.GameProfile;
import dev.vantage.core.Category;
import dev.vantage.core.Friends;
import dev.vantage.core.Module;
import dev.vantage.core.Modules;
import dev.vantage.gui.ClickGui;
import dev.vantage.module.combat.AttackCooldown;
import dev.vantage.module.combat.AutoTotem;
import dev.vantage.module.combat.HitReach;
import dev.vantage.module.combat.KillAura;
import dev.vantage.module.combat.TotemCounter;
import dev.vantage.setting.Setting;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestServerContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.client.player.RemotePlayer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;

/**
 * Plays the combat modules in a real singleplayer world and checks the result on the server side, where a hit or a moved item counts.
 * Every "it leaves this alone" check has a partner in the same scene that is hit, so that a module that does nothing cannot pass.
 */
public class CombatRig implements FabricClientGameTest {
    private static final String DUMMY = "RigDummy";
    private static final int DUMMY_ID = 1_000_000;

    private ClientGameTestContext game;
    private TestServerContext server;

    @Override
    public void runTest(ClientGameTestContext context) {
        game = context;
        try (TestSingleplayerContext world = context.worldBuilder().create()) {
            server = world.getServer();
            world.getClientWorld().waitForChunksRender();
            run("gamemode survival @a");
            run("tp @a 0.5 -60 0.5 0 0"); // on the grass of the flat world, looking along +z

            auraPicksItsTargets();
            auraTakesEveryMobByDefault();
            auraSkipsOnlyFriends();
            auraMindsTheSweep();
            auraStopsAtWalls();
            auraWantsAWeapon();
            displays();
            totemGoesToTheOffhand();
            totemWaitsForLowHealth();
            menuPage();
        }
    }

    private void auraPicksItsTargets() {
        arena();
        run("item replace entity @a weapon.mainhand with iron_axe"); // no sweep, which would also reach the cow next to the target
        mob("husk", "front", 0.5, 2.8);
        mob("husk", "far", 0.5, 6.5);
        mob("husk", "behind", 0.5, -1.8);
        mob("cow", "cow", 2, 2);
        on(KillAura.class);
        game.runOnClient(mc -> Modules.get(KillAura.class).passive.set(false));
        game.waitTicks(30);
        hurt("front", true, "a hostile mob in range and in view");
        hurt("far", false, "a mob out of range");
        hurt("behind", false, "a mob behind the player with a field of view of 180");
        hurt("cow", false, "an animal while Other mobs is off");
        game.runOnClient(mc -> Modules.get(KillAura.class).field.set(360.0));
        run("kill @e[tag=front]");
        game.waitTicks(30);
        hurt("behind", true, "a mob behind the player with a field of view of 360");
        off(KillAura.class);
        game.waitTicks(5);
        float left = health("behind");
        game.waitTicks(30);
        check(left > 0, "the mob is still alive, so that the next check means something");
        check(health("behind") == left, "nothing is hit while Kill Aura is off");
        pass("Kill Aura picks the right targets");
    }

    private void auraTakesEveryMobByDefault() {
        arena();
        mob("cow", "cow", 0.5, 2.5);
        on(KillAura.class);
        game.waitTicks(30);
        hurt("cow", true, "an animal with the default settings");
        off(KillAura.class);
        pass("Kill Aura attacks every kind of mob by default");
    }

    /** A second player that exists only on this client: who Kill Aura picks can be read there, the server never sees the hit land. */
    private void auraSkipsOnlyFriends() {
        arena();
        dummy(0.5, 2.5);
        on(KillAura.class);
        game.waitTicks(5);
        check(game.computeOnClient(mc -> Modules.get(KillAura.class).info()) != null, "Kill Aura targets a player with the default settings");
        game.runOnClient(mc -> Friends.toggle(DUMMY));
        game.waitTicks(5);
        check(game.computeOnClient(mc -> Modules.get(KillAura.class).info()) == null, "Kill Aura leaves the same player alone as a friend");
        game.runOnClient(mc -> {
            Friends.toggle(DUMMY);
            mc.level.removeEntity(DUMMY_ID, Entity.RemovalReason.DISCARDED);
        });
        off(KillAura.class);
        pass("Kill Aura attacks players but not friends");
    }

    private void auraMindsTheSweep() {
        arena();
        mob("husk", "beside", 0.5, 2.8);
        dummy(1.3, 2.8);
        game.runOnClient(mc -> Friends.toggle(DUMMY));
        on(KillAura.class);
        game.waitTicks(30);
        hurt("beside", false, "a mob while a friend stands in the sword's sweep");
        game.runOnClient(mc -> {
            Friends.toggle(DUMMY);
            mc.level.removeEntity(DUMMY_ID, Entity.RemovalReason.DISCARDED);
        });
        game.waitTicks(30);
        hurt("beside", true, "the same mob once the friend is gone");
        off(KillAura.class);
        pass("Kill Aura waits when its sweep would hit a friend");
    }

    private void auraStopsAtWalls() {
        arena();
        run("fill -1 -60 1 1 -58 1 stone");
        mob("husk", "walled", 0.5, 2.8);
        on(KillAura.class);
        game.waitTicks(30);
        hurt("walled", false, "a mob behind a wall");
        run("fill -1 -60 1 1 -58 1 air");
        game.waitTicks(30);
        hurt("walled", true, "the same mob once the wall is gone");
        off(KillAura.class);
        pass("Kill Aura stops at walls");
    }

    private void auraWantsAWeapon() {
        arena();
        run("item replace entity @a weapon.mainhand with air");
        mob("husk", "unarmed", 0.5, 2.8);
        on(KillAura.class);
        game.waitTicks(30);
        hurt("unarmed", false, "a mob while the player holds no weapon");
        run("item replace entity @a weapon.mainhand with iron_sword");
        game.waitTicks(30);
        hurt("unarmed", true, "the same mob once the player holds a sword");
        off(KillAura.class);
        pass("Kill Aura waits for a weapon");
    }

    private void displays() {
        arena();
        mob("husk", "reach", 0.5, 2.8);
        run("item replace entity @a inventory.0 with totem_of_undying");
        on(HitReach.class);
        on(AttackCooldown.class);
        on(TotemCounter.class);
        on(KillAura.class);
        game.waitTicks(20);
        String reach = game.computeOnClient(mc -> Modules.get(HitReach.class).info());
        check("2.00".equals(reach), "Hit Reach shows 2.00 for a mob whose front is 2 blocks from the eyes, got " + reach);
        String totems = game.computeOnClient(mc -> Modules.get(TotemCounter.class).info());
        check("1".equals(totems), "Totem Counter shows the one totem carried, got " + totems);
        game.waitFor(mc -> mc.player.getAttackStrengthScale(0) < 0.5f);
        game.takeScreenshot("combat-displays");
        off(KillAura.class);
        off(HitReach.class);
        off(AttackCooldown.class);
        pass("The displays show the right numbers");
    }

    private void totemGoesToTheOffhand() {
        arena();
        run("item replace entity @a weapon.offhand with shield");
        run("item replace entity @a inventory.0 with totem_of_undying");
        run("item replace entity @a hotbar.5 with totem_of_undying");
        on(TotemCounter.class);
        on(AutoTotem.class);
        game.waitTicks(15);
        check(offhandIs(Items.TOTEM_OF_UNDYING), "Auto Totem replaces a shield in the offhand");
        check(count(Items.SHIELD) == 1, "the shield is kept");
        run("damage @p 1000");
        game.waitTicks(15);
        check(server.computeOnServer(s -> player(s).isAlive()), "the totem saved the player");
        check(offhandIs(Items.TOTEM_OF_UNDYING), "the next totem, from the hotbar, follows after a pop");
        check(count(Items.TOTEM_OF_UNDYING) == 1, "one of the two totems was used up");
        int pops = game.computeOnClient(mc -> Modules.get(TotemCounter.class).popsOf(mc.player));
        check(pops == 1, "Totem Counter counted one pop, got " + pops);
        game.takeScreenshot("combat-totem-pop");
        off(AutoTotem.class);
        off(TotemCounter.class);
        pass("Auto Totem fills the offhand");
    }

    private void totemWaitsForLowHealth() {
        arena();
        on(AutoTotem.class);
        game.runOnClient(mc -> Modules.get(AutoTotem.class).when.set("Low health"));
        run("item replace entity @a inventory.0 with totem_of_undying");
        game.waitTicks(15);
        check(!offhandIs(Items.TOTEM_OF_UNDYING), "with full health the totem stays in the inventory");
        run("damage @p 12");
        game.waitTicks(15);
        check(offhandIs(Items.TOTEM_OF_UNDYING), "at low health the totem goes to the offhand");
        off(AutoTotem.class);
        pass("Auto Totem waits for low health");
    }

    private void menuPage() {
        game.runOnClient(mc -> {
            ClickGui.show(Category.COMBAT);
            mc.setScreen(new ClickGui());
        });
        game.waitTicks(40);
        game.takeScreenshot("combat-menu");
        game.setScreen(() -> null);
        pass("The Combat page opens");
    }

    // ---- helpers ----------------------------------------------------------------------------------------------------------------

    /** A clean start: no mobs, a healthy player with an iron sword and nothing else. */
    private void arena() {
        run("kill @e[type=!player]");
        run("clear @a");
        run("effect clear @a");
        run("effect give @a instant_health 1 9 true");
        run("item replace entity @a weapon.mainhand with iron_sword");
        game.waitTicks(25); // also lets the invulnerable time after the last damage run out
    }

    private void mob(String type, String tag, double x, double z) {
        run("summon " + type + " " + x + " -60 " + z + " {NoAI:1b,Silent:1b,PersistenceRequired:1b,Tags:[\"" + tag + "\"]}");
    }

    private void dummy(double x, double z) {
        game.runOnClient(mc -> {
            RemotePlayer dummy = new RemotePlayer(mc.level, new GameProfile(UUID.nameUUIDFromBytes(DUMMY.getBytes(StandardCharsets.UTF_8)), DUMMY));
            dummy.setId(DUMMY_ID);
            dummy.setPos(x, -60, z);
            mc.level.addEntity(dummy);
        });
    }

    private void run(String command) {
        server.runCommand(command);
    }

    private <M extends Module> void on(Class<M> type) {
        game.runOnClient(mc -> {
            M m = Modules.get(type);
            for (Setting<?> s : m.settings) s.reset();
            m.setEnabled(true);
            check(m.on(), m.name + " switches on");
        });
    }

    private void off(Class<? extends Module> type) {
        game.runOnClient(mc -> Modules.get(type).setEnabled(false));
    }

    private static ServerPlayer player(net.minecraft.server.MinecraftServer s) {
        return s.getPlayerList().getPlayers().getFirst();
    }

    private boolean offhandIs(Item item) {
        return server.computeOnServer(s -> player(s).getOffhandItem().is(item));
    }

    private int count(Item item) {
        return server.computeOnServer(s -> player(s).getInventory().countItem(item));
    }

    /** Health of the tagged mob on the server, 0 when it is dead and gone. */
    private float health(String tag) {
        return server.computeOnServer(s -> {
            for (Entity e : s.overworld().getAllEntities()) if (e instanceof LivingEntity l && e.getTags().contains(tag)) return l.getHealth();
            return 0f;
        });
    }

    private void hurt(String tag, boolean expected, String what) {
        float max = tag.equals("cow") ? 10 : 20, now = health(tag);
        check(now < max == expected, (expected ? "hits " : "leaves alone ") + what + " (health " + now + " of " + max + ")");
    }

    private static void check(boolean ok, String what) {
        if (!ok) throw new AssertionError("FAIL: " + what);
    }

    private static void pass(String what) {
        System.out.println("COMBAT RIG PASS: " + what);
    }
}
