package dev.vantage.module.combat;

import dev.vantage.core.Category;
import dev.vantage.core.Friends;
import dev.vantage.core.Module;
import dev.vantage.core.util.Fmt;
import dev.vantage.setting.BoolSetting;
import dev.vantage.setting.ModeSetting;
import dev.vantage.setting.NumberSetting;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * Attacks what is near you by itself: one target at a time, each time your attack is charged, through the game's own attack call.
 * It never hits further than the game allows, never through walls while "Line of sight" is on, and never friends or your pets.
 * It does not turn your view and does nothing to hide from a server's anti-cheat, so servers that forbid it can notice it.
 */
public class KillAura extends Module {
    public final NumberSetting range = add(new NumberSetting("Range", "How far it hits, in blocks; never more than the game's own reach", 3, 1, 6, 0.1));
    public final NumberSetting field = add(new NumberSetting("Field of view", "Only targets inside this angle around where you look (360 = all around)", 180, 10, 360, 10));
    public final NumberSetting charge = add(new NumberSetting("Charge", "How charged the attack must be, in percent (100 = full damage)", 100, 50, 100, 5));
    public final ModeSetting priority = add(new ModeSetting("Priority", "Who comes first when several are in range", "Nearest", "Nearest", "Lowest health"));
    public final BoolSetting hostile = add(new BoolSetting("Hostile mobs", "Attack monsters", true));
    public final BoolSetting passive = add(new BoolSetting("Other mobs", "Attack animals, villagers and every other mob, except your own pets", true));
    public final BoolSetting players = add(new BoolSetting("Players", "Attack players who are not your friends", true));
    public final BoolSetting weapon = add(new BoolSetting("Only with a weapon", "Wait until you hold a sword, axe, mace or trident", true));
    public final BoolSetting sight = add(new BoolSetting("Line of sight", "Leave targets behind blocks alone", true));

    public final BoolSetting sweep = add(new BoolSetting("Mind the sweep", "With a sword, wait while a friend or your pet stands so close to the target that the sweep would hit them too", true));

    private LivingEntity target;

    public KillAura() {
        super("Kill Aura", "Attacks targets near you by itself", Category.COMBAT);
    }

    @Override
    public String info() {
        return target == null ? null : Fmt.fixed(distance(target), 1) + " m";
    }

    @Override
    public void onTick() {
        target = null;
        var me = mc.player;
        // like a player's own clicks, nothing goes out while a screen is open, while eating or blocking, or while dead
        if (me == null || mc.level == null || mc.gameMode == null || mc.screen != null || !me.isAlive() || me.isSpectator() || me.isUsingItem()) return;
        if (weapon.on() && !isWeapon(me.getMainHandItem())) return;
        target = pick();
        if (target == null || me.getAttackStrengthScale(0) < charge.get() / 100) return;
        mc.gameMode.attack(me, target);
        me.swing(InteractionHand.MAIN_HAND);
    }

    private LivingEntity pick() {
        double reach = Math.min(range.get(), mc.player.entityInteractionRange());
        boolean sweeps = sweep.on() && mc.player.getMainHandItem().is(ItemTags.SWORDS);
        boolean byHealth = priority.is("Lowest health");
        LivingEntity best = null;
        double bestScore = Double.MAX_VALUE;
        for (Entity e : mc.level.entitiesForRendering()) {
            if (!(e instanceof LivingEntity l) || !wanted(l)) continue;
            double d = distance(l);
            if (d > reach || !inView(l) || sight.on() && !mc.player.hasLineOfSight(l)) continue;
            if (sweeps && sweepHitsSpared(l)) continue;
            double score = byHealth ? l.getHealth() + l.getAbsorptionAmount() : d;
            if (score < bestScore) {
                bestScore = score;
                best = l;
            }
        }
        return best;
    }

    private boolean wanted(LivingEntity e) {
        if (e == mc.player || !e.isAlive() || e instanceof ArmorStand || !e.isAttackable() || e.isPassengerOfSameVehicle(mc.player)) return false;
        if (e instanceof Player p) return players.on() && !p.isSpectator() && !p.isCreative() && !spared(p);
        if (spared(e)) return false;
        return e instanceof Enemy ? hostile.on() : passive.on();
    }

    /** Friends and your own pets. */
    private boolean spared(Entity e) {
        return e instanceof Player p ? Friends.is(p) : e instanceof TamableAnimal t && t.isOwnedBy(mc.player);
    }

    /** A sword's sweep also hits what stands within a block of the target (the box the game itself uses). */
    private boolean sweepHitsSpared(LivingEntity victim) {
        AABB area = victim.getBoundingBox().inflate(1, 0.25, 1);
        for (Entity e : mc.level.entitiesForRendering()) if (e != mc.player && e != victim && spared(e) && e.getBoundingBox().intersects(area)) return true;
        return false;
    }

    private double distance(Entity e) {
        Vec3 eye = mc.player.getEyePosition();
        AABB b = e.getBoundingBox();
        return CombatMath.distanceToBox(eye.x, eye.y, eye.z, b.minX, b.minY, b.minZ, b.maxX, b.maxY, b.maxZ);
    }

    private boolean inView(Entity e) {
        Vec3 look = mc.player.getLookAngle(), to = e.getBoundingBox().getCenter().subtract(mc.player.getEyePosition());
        return CombatMath.inField(look.x, look.y, look.z, to.x, to.y, to.z, field.get());
    }

    private static boolean isWeapon(ItemStack held) {
        return held.is(ItemTags.SWORDS) || held.is(ItemTags.AXES) || held.is(Items.MACE) || held.is(Items.TRIDENT);
    }

    @Override
    protected void onDisable() {
        target = null;
    }

    @Override
    public void onLeaveWorld() {
        target = null;
    }
}
