package dev.vantage.module.combat;

import java.util.List;

import dev.vantage.core.Category;
import dev.vantage.core.Module;
import dev.vantage.core.Streamer;
import dev.vantage.core.Ui;
import dev.vantage.core.event.PacketInEvent;
import dev.vantage.setting.BoolSetting;
import dev.vantage.setting.NumberSetting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.protocol.game.ClientboundEntityEventPacket;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Items;

/** How many totems you carry, and how many the players around you have popped since they last died. Reads your inventory and the events the server broadcasts; it never moves an item. */
public class TotemCounter extends Module {
    /** Entity event numbers of the vanilla protocol. */
    private static final byte DEATH = 3, TOTEM_POP = 35;
    private static final float W = 150, ROW = 13;

    public final BoolSetting pops = add(new BoolSetting("Pops", "List players who popped a totem, until they die", true));
    public final BoolSetting self = add(new BoolSetting("Own pops", "List your own pops too", true)).visibleIf(pops::on);
    public final NumberSetting rows = add(new NumberSetting("Players", "How many players the list shows, latest first", 5, 1, 10, 1)).visibleIf(pops::on);
    public final NumberSetting keep = add(new NumberSetting("Forget after", "Minutes without another pop until a player leaves the list", 5, 1, 30, 1)).visibleIf(pops::on);

    private final PopCounter counter = new PopCounter();
    private List<PopCounter.Entry> shown = List.of();
    private int carried;

    public TotemCounter() {
        super("Totem Counter", "Totems you carry and totems others popped", Category.COMBAT);
        listen(PacketInEvent.class, e -> {
            if (e.packet instanceof ClientboundEntityEventPacket p && mc.level != null) event(p);
        });
        hudPanel("totemcounter", "Totem Counter", "Top Left")
                .when(() -> mc.player != null)
                .size(wh -> {
                    wh[0] = W;
                    wh[1] = 26 + (shown.isEmpty() ? 0 : shown.size() * ROW + 4);
                })
                .draw(this::drawPanel);
    }

    private void event(ClientboundEntityEventPacket p) {
        byte id = p.getEventId();
        if (id != TOTEM_POP && id != DEATH) return;
        if (!(p.getEntity(mc.level) instanceof Player who)) return;
        if (id == DEATH) counter.died(who.getUUID());
        else counter.pop(who.getUUID(), who.getGameProfile().name(), System.currentTimeMillis());
    }

    @Override
    public void onTick() {
        if (mc.player == null) return;
        // the inventory holds the offhand as well; a totem on the cursor of an open inventory is not counted
        carried = mc.player.getInventory().countItem(Items.TOTEM_OF_UNDYING);
        counter.forget(System.currentTimeMillis(), (long) (keep.get() * 60_000));
        if (!pops.on()) { shown = List.of(); return; }
        List<PopCounter.Entry> all = counter.latest(Integer.MAX_VALUE);
        if (!self.on()) all.removeIf(e -> e.id().equals(mc.player.getUUID()));
        int max = (int) Math.round(rows.get());
        shown = all.size() > max ? all.subList(0, max) : all;
    }

    @Override
    public String info() {
        return String.valueOf(carried);
    }

    /** How many totems this player popped since they last died, as far as this client saw. */
    public int popsOf(Player player) {
        return counter.pops(player.getUUID());
    }

    private void drawPanel(GuiGraphics g, float x, float y, float w, float h) {
        Ui.panel(g, x, y, w, h);
        Ui.text(g, "Totems", x + 10, y + 9, Ui.SUB, 0.9f, false);
        Ui.right(g, String.valueOf(carried), x + w - 10, y + 9, carried == 0 ? Ui.RED : carried == 1 ? Ui.YELLOW : Ui.GREEN, 0.9f, true);
        float ry = y + 26;
        for (PopCounter.Entry e : shown) {
            Ui.text(g, Ui.fit(Streamer.scrub(e.name()), w - 70, 0.85f), x + 10, ry, Ui.TEXT, 0.85f, false);
            Ui.right(g, e.pops() == 1 ? "1 pop" : e.pops() + " pops", x + w - 10, ry, Ui.SUB, 0.85f, false);
            ry += ROW;
        }
    }

    private void reset() {
        counter.clear();
        shown = List.of();
        carried = 0;
    }

    @Override
    protected void onDisable() {
        reset();
    }

    @Override
    public void onLeaveWorld() {
        reset();
    }
}
