package dev.vantage.module.combat;

import dev.vantage.core.Category;
import dev.vantage.core.Module;
import dev.vantage.setting.ModeSetting;
import dev.vantage.setting.NumberSetting;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.item.Items;

/** Puts a totem of undying into your offhand when there is none, with the same swap the game's offhand key does over an inventory slot. What was in the offhand goes to the totem's old slot. */
public class AutoTotem extends Module {
    public final ModeSetting when = add(new ModeSetting("When", "Keep a totem there all the time, or only once your health is low", "Always", "Always", "Low health"));
    public final NumberSetting health = add(new NumberSetting("Health", "Swap at this health or below, absorption included (20 = ten hearts)", 10, 1, 20, 1)).visibleIf(() -> when.is("Low health"));
    public final NumberSetting delay = add(new NumberSetting("Delay", "Ticks to wait before the swap (20 = one second)", 2, 0, 20, 1));

    private int waited;

    public AutoTotem() {
        super("Auto Totem", "Moves a totem into your offhand by itself", Category.COMBAT);
    }

    @Override
    public String info() {
        return mc.player == null ? null : String.valueOf(mc.player.getInventory().countItem(Items.TOTEM_OF_UNDYING));
    }

    @Override
    public void onTick() {
        int slot = needsTotem() ? totemSlot() : -1;
        if (slot < 0) {
            waited = 0;
            return;
        }
        if (waited++ < delay.get()) return;
        waited = 0;
        var menu = mc.player.inventoryMenu;
        mc.gameMode.handleInventoryMouseClick(menu.containerId, CombatMath.menuSlot(slot), Inventory.SLOT_OFFHAND, ClickType.SWAP, mc.player);
    }

    private boolean needsTotem() {
        var me = mc.player;
        if (me == null || mc.gameMode == null || !me.isAlive() || me.isSpectator() || me.getOffhandItem().is(Items.TOTEM_OF_UNDYING)) return false;
        // with a chest open the slot numbers are the chest's, and with an item on the cursor the user is moving things
        if (me.containerMenu != me.inventoryMenu || !me.inventoryMenu.getCarried().isEmpty()) return false;
        return when.is("Always") || me.getHealth() + me.getAbsorptionAmount() <= health.get();
    }

    /** The inventory slot (0 to 35) of a totem, the main inventory before the hotbar; -1 when there is none. */
    private int totemSlot() {
        Inventory inv = mc.player.getInventory();
        for (int i = 0; i < 36; i++) {
            int slot = (i + 9) % 36;
            if (inv.getItem(slot).is(Items.TOTEM_OF_UNDYING)) return slot;
        }
        return -1;
    }

    @Override
    protected void onDisable() {
        waited = 0;
    }
}
