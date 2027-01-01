package dev.vantage.module.combat;

import dev.vantage.core.Category;
import dev.vantage.core.Module;
import dev.vantage.core.Modules;
import dev.vantage.core.Ui;
import dev.vantage.core.util.Fmt;
import dev.vantage.setting.BoolSetting;
import dev.vantage.setting.NumberSetting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;

/** How far away your last attack was, from your eyes to where you hit. Fed by the attack click (AttackMixin); your reach itself never changes. */
public class HitReach extends Module {
    public final NumberSetting hold = add(new NumberSetting("Hold time", "Seconds the distance stays after a hit", 3, 0.5, 10, 0.5));
    public final BoolSetting players = add(new BoolSetting("Players only", "Ignore mobs", false));

    private double last;
    private long at;

    public HitReach() {
        super("Hit Reach", "The distance of your last hit", Category.COMBAT);
        hudPanel("hitreach", "Hit Reach", "Top Left")
                .when(() -> at != 0 && System.currentTimeMillis() - at < hold.get() * 1000)
                .size(wh -> {
                    wh[0] = 120;
                    wh[1] = 26;
                })
                .draw(this::drawPanel);
    }

    @Override
    public String info() {
        return at == 0 ? null : Fmt.fixed(last, 2);
    }

    /** Your attack click on this entity, called as it goes out. */
    public static void hit(Entity target) {
        HitReach m = Modules.get(HitReach.class);
        if (m != null && m.on()) m.measure(target);
    }

    private void measure(Entity target) {
        if (mc.player == null || !(target instanceof LivingEntity) || players.on() && !(target instanceof Player)) return;
        Vec3 eye = mc.player.getEyePosition();
        if (mc.hitResult instanceof EntityHitResult hit && hit.getEntity() == target) {
            last = hit.getLocation().distanceTo(eye);
        } else {
            AABB b = target.getBoundingBox();
            last = CombatMath.distanceToBox(eye.x, eye.y, eye.z, b.minX, b.minY, b.minZ, b.maxX, b.maxY, b.maxZ);
        }
        at = System.currentTimeMillis();
    }

    private void drawPanel(GuiGraphics g, float x, float y, float w, float h) {
        Ui.panel(g, x, y, w, h);
        Ui.text(g, "Reach", x + 10, y + 9, Ui.SUB, 0.9f, false);
        Ui.right(g, Fmt.fixed(last, 2) + " m", x + w - 10, y + 9, Ui.TEXT, 0.9f, true);
    }

    @Override
    protected void onDisable() {
        at = 0;
    }

    @Override
    public void onLeaveWorld() {
        at = 0;
    }
}
