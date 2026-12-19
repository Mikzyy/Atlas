package dev.mikzyy.atlas.menu;

import dev.mikzyy.atlas.item.ItemCreator;
import dev.mikzyy.atlas.menu.button.Button;
import dev.mikzyy.atlas.text.TextUtil;
import lombok.Getter;
import lombok.Setter;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.function.Consumer;

public abstract class Menu implements InventoryHolder {

    private final Inventory inventory;
    private final Map<Integer, Button> buttons = new HashMap<>();
    private @Nullable ItemStack filler;

    @Getter
    @Setter
    private boolean cancelAll = true;

    @Getter
    @Setter
    private boolean debugSlots = false;

    public Menu(int size, @NotNull Component title) {
        Objects.requireNonNull(title, "title");
        if (size < 9 || size > 54 || size % 9 != 0) {
            throw new IllegalArgumentException("Menu size must be a multiple of 9 between 9 and 54, got: " + size);
        }
        this.inventory = Bukkit.createInventory(this, size, title);
    }

    public Menu(int size, @NotNull String title, @NotNull TagResolver... placeholders) {
        this(size, TextUtil.parse(Objects.requireNonNull(title, "title"), placeholders));
    }

    public Menu(@NotNull Rows rows, @NotNull Component title) {
        this(Objects.requireNonNull(rows, "rows").getSize(), title);
    }

    public Menu(@NotNull Rows rows, @NotNull String title, @NotNull TagResolver... placeholders) {
        this(Objects.requireNonNull(rows, "rows").getSize(), title, placeholders);
    }

    public abstract void onSetItems();

    public void onClose(@NotNull Player player) {
    }

    public void setItem(int slot, @NotNull Button button) {
        checkSlot(slot);
        Objects.requireNonNull(button, "button");
        this.buttons.put(slot, button);
        this.inventory.setItem(slot, applyDebugOverlay(slot, button.item()));
    }

    public void setItem(int slot, @NotNull ItemStack item) {
        setItem(slot, Button.of(item));
    }

    public void setItem(int slot, @NotNull ItemStack item, @NotNull Consumer<Player> action) {
        setItem(slot, Button.of(item, action));
    }

    public void setClickItem(int slot, @NotNull ItemStack item, @NotNull Consumer<InventoryClickEvent> action) {
        setItem(slot, Button.onClick(item, action));
    }

    public boolean addItem(@NotNull Button button) {
        Objects.requireNonNull(button, "button");
        for (int slot = 0; slot < this.inventory.getSize(); slot++) {
            if (!this.buttons.containsKey(slot)) {
                setItem(slot, button);
                return true;
            }
        }
        return false;
    }

    public boolean addItem(@NotNull ItemStack item) {
        return addItem(Button.of(item));
    }

    public void removeItem(int slot) {
        checkSlot(slot);
        this.buttons.remove(slot);
        this.inventory.setItem(slot, renderEmptySlot(slot));
    }

    public void setFiller(@NotNull Material material) {
        setFiller(createFillerItem(material));
    }

    public void setFiller(@NotNull ItemStack item) {
        Objects.requireNonNull(item, "item");
        this.filler = item.clone();
    }

    public void fillBorder(@NotNull Material material) {
        fillBorder(createFillerItem(material));
    }

    public void fillBorder(@NotNull ItemStack item) {
        Objects.requireNonNull(item, "item");
        int size = this.inventory.getSize();
        int rows = size / 9;
        for (int slot = 0; slot < size; slot++) {
            int row = slot / 9;
            int col = slot % 9;
            if (row == 0 || row == rows - 1 || col == 0 || col == 8) {
                setItem(slot, item);
            }
        }
    }

    public void update() {
        this.inventory.clear();

        for (int slot = 0; slot < this.inventory.getSize(); slot++) {
            Button button = this.buttons.get(slot);
            if (button != null) {
                this.inventory.setItem(slot, applyDebugOverlay(slot, button.item()));
            } else {
                this.inventory.setItem(slot, renderEmptySlot(slot));
            }
        }
    }

    public void refresh() {
        this.buttons.clear();
        onSetItems();
        update();
    }

    public void open(@NotNull Player player) {
        Objects.requireNonNull(player, "player");
        refresh();
        player.openInventory(this.inventory);
    }

    public @Nullable Button getButton(int slot) {
        return this.buttons.get(slot);
    }

    public @NotNull Map<Integer, Button> getRegisteredButtons() {
        return Collections.unmodifiableMap(this.buttons);
    }

    private @Nullable ItemStack renderEmptySlot(int slot) {
        if (this.debugSlots) {
            return ItemCreator.of(Material.LIGHT_GRAY_STAINED_GLASS_PANE, "<yellow>Slot #" + slot + "</yellow>");
        }
        return this.filler != null ? this.filler.clone() : null;
    }

    private ItemStack applyDebugOverlay(int slot, ItemStack item) {
        if (!this.debugSlots) {
            return item;
        }
        return ItemCreator.of(item)
                .hideTooltip(false)
                .loreLine(Component.empty())
                .loreLine("<yellow>[Debug] Slot #" + slot + "</yellow>")
                .build();
    }

    private ItemStack createFillerItem(@NotNull Material material) {
        Objects.requireNonNull(material, "material");
        return ItemCreator.of(material)
                .hideTooltip(true)
                .build();
    }

    private void checkSlot(int slot) {
        if (slot < 0 || slot >= this.inventory.getSize()) {
            throw new IndexOutOfBoundsException("Slot " + slot + " is outside this menu (0-" + (this.inventory.getSize() - 1) + ")");
        }
    }

    @Override
    public @NotNull Inventory getInventory() {
        return this.inventory;
    }
}