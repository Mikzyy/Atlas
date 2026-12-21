package dev.mikzyy.atlas.menu;

import dev.mikzyy.atlas.menu.button.Button;
import dev.mikzyy.atlas.text.TextUtil;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryAction;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.inventory.Inventory;

public final class MenuListener implements Listener {

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onClick(final InventoryClickEvent event) {
        if (!(event.getWhoClicked() instanceof Player player)) return;

        final Inventory topInventory = event.getView().getTopInventory();
        if (!(topInventory.getHolder(false) instanceof Menu menu)) return;

        if (menu.isCancelAll()) {
            event.setCancelled(true);
        }

        if (event.getClickedInventory() == null) {
            return;
        }

        if (menu.isDebugSlots() && event.getClickedInventory() == topInventory) {
            event.setCancelled(true);
            int slot = event.getSlot();
            TextUtil.send(
                    player,
                    "<yellow>[Atlas Debug] Clicked Slot #<slot> (Row <row>, Col <col>)</yellow>",
                    TextUtil.placeholder("slot", slot),
                    TextUtil.placeholder("row", slot / 9),
                    TextUtil.placeholder("col", slot % 9)
            );
            return;
        }

        if (event.getClickedInventory() != topInventory) {
            if (event.getAction() == InventoryAction.MOVE_TO_OTHER_INVENTORY
                    || event.getAction() == InventoryAction.COLLECT_TO_CURSOR) {
                event.setCancelled(true);
            }
            return;
        }

        final Button button = menu.getButton(event.getSlot());
        if (button != null) {
            event.setCancelled(true);
            button.onClick(event);
        }
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onDrag(final InventoryDragEvent event) {
        if (!(event.getView().getTopInventory().getHolder(false) instanceof Menu menu)) return;

        if (menu.isCancelAll()) {
            event.setCancelled(true);
            return;
        }

        final int topSize = event.getView().getTopInventory().getSize();
        for (int rawSlot : event.getRawSlots()) {
            if (rawSlot < topSize) {
                event.setCancelled(true);
                return;
            }
        }
    }

    @EventHandler
    public void onClose(final InventoryCloseEvent event) {
        if (!(event.getPlayer() instanceof Player player)) return;
        if (!(event.getInventory().getHolder(false) instanceof Menu menu)) return;

        menu.onClose(player);
        menu.clearViewer();
    }
}