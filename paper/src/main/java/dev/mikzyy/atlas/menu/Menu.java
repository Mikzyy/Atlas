package dev.mikzyy.atlas.menu;

import dev.mikzyy.atlas.menu.button.Button;
import lombok.Getter;
import lombok.Setter;
import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Consumer;

public abstract class Menu implements InventoryHolder {

    private final Inventory inventory;
    private final Map<Integer, Button> registeredButtons = new HashMap<>();
    private @Nullable ItemStack filler;
    @Setter
    @Getter
    private boolean cancelAll = true;

    public Menu(final int size, final @NotNull Component title) {
        this.inventory = Bukkit.createInventory(this, size, title);
    }

    public Menu(final @NotNull Rows rows, final @NotNull Component title) {
        this(rows.getSize(), title);
    }

    public void setItem(final int slot, final @NotNull Button button) {
        this.checkSlot(slot);
        button.setSlot(slot);
        this.registeredButtons.put(slot, button);
        this.inventory.setItem(slot, button.getItem());
    }

    public void setItem(final int slot, final @NotNull ItemStack item) {
        this.setItem(slot, Button.of(slot, item));
    }

    public void setItem(
            final int slot,
            final @NotNull ItemStack item,
            final @NotNull Consumer<Player> action
    ) {
        this.setItem(slot, Button.of(slot, item, action));
    }

    public void removeItem(final int slot) {
        this.checkSlot(slot);
        this.registeredButtons.remove(slot);
        this.update();
    }

    public void setFiller(final @NotNull Material material) {
        final ItemStack item = new ItemStack(material);
        final ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.setHideTooltip(true);
            item.setItemMeta(meta);
        }
        this.setFiller(item);
    }

    public void setFiller(final @NotNull ItemStack item) {
        this.filler = item.clone();
        this.update();
    }

    public void clearFiller() {
        this.filler = null;
        this.update();
    }

    public void update() {
        this.inventory.clear();

        if (this.filler != null) {
            for (int slot = 0; slot < this.inventory.getSize(); slot++) {
                this.inventory.setItem(slot, this.filler.clone());
            }
        }

        for (Map.Entry<Integer, Button> entry : this.registeredButtons.entrySet()) {
            this.inventory.setItem(entry.getKey(), entry.getValue().getItem());
        }
    }

    public void open(final @NotNull Player player) {
        this.registeredButtons.clear();
        this.onSetItems();
        this.update();
        player.openInventory(this.inventory);
    }

    public abstract void onSetItems();

    public void handleClose(final @NotNull Player player) {
        this.onClose(player);
    }

    public void onClose(final @NotNull Player player) {
    }

    public @Nullable Button getButton(final int slot) {
        return this.registeredButtons.get(slot);
    }

    public @NotNull Map<Integer, Button> getRegisteredButtons() {
        return Collections.unmodifiableMap(this.registeredButtons);
    }

    private void checkSlot(final int slot) {
        if (slot < 0 || slot >= this.inventory.getSize()) {
            throw new IndexOutOfBoundsException("Slot " + slot + " is outside this menu");
        }
    }

    @Override
    public @NotNull Inventory getInventory() {
        return this.inventory;
    }
}
