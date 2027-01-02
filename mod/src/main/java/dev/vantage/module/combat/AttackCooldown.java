package dev.vantage.module.combat;

import dev.vantage.core.Category;
import dev.vantage.core.Module;
import dev.vantage.core.Ui;
import dev.vantage.core.util.Fmt;
import dev.vantage.setting.BoolSetting;
import net.minecraft.client.gui.GuiGraphics;

/** A bar under the crosshair that fills while your attack recharges. Shows the charge the game already tracks; it never attacks. */
public class AttackCooldown extends Module {
    public final BoolSetting time = add(new BoolSetting("Time left", "Seconds until the attack is fully charged", true));
    public final BoolSetting hideReady = add(new BoolSetting("Hide when ready", "Only show the bar while it is charging", true));

    public AttackCooldown() {
        super("Attack Cooldown", "A bar that shows when your next hit is fully charged", Category.COMBAT);
        hudPanel("attackcooldown", "Attack Cooldown", "Top Left")
                .when(() -> mc.player != null && !mc.player.isSpectator() && (!hideReady.on() || charge() < 1))
                .size(wh -> {
                    wh[0] = 70;
                    wh[1] = time.on() ? 18 : 4;
                })
                .draw(this::drawBar).element().plain().defaultAt((w, h, sw, sh, out) -> {
                    out[0] = (sw - w) / 2;
                    out[1] = sh / 2 + 22;
                });
    }

    private float charge() {
        return mc.player.getAttackStrengthScale(mc.getDeltaTracker().getGameTimeDeltaPartialTick(false));
    }

    private void drawBar(GuiGraphics g, float x, float y, float w, float h) {
        float charge = charge();
        // vanilla allows crits and sweeps above 90 %, so that is where the colour changes
        int color = charge >= 1 ? Ui.GREEN : charge > 0.9f ? Ui.YELLOW : Ui.RED;
        Ui.rr(g, x, y, w, 4, 2, Ui.sheet(0xC0262A4C), 0);
        if (charge > 0) Ui.rr(g, x, y, Math.max(4, w * charge), 4, 2, color, 0);
        if (!time.on()) return;
        String text = charge >= 1 ? "Ready" : Fmt.fixed(CombatMath.secondsLeft(charge, mc.player.getCurrentItemAttackStrengthDelay()), 1) + " s";
        Ui.center(g, text, x + w / 2, y + 8, Ui.TEXT, 0.8f, false);
    }
}
