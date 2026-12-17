package dev.mikzyy.atlas.menu.button;

import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;

import java.util.Objects;
import java.util.function.Consumer;

public record Button(@NotNull ItemStack item, @NotNull Consumer<InventoryClickEvent> action) {

    public Button {
        Objects.requireNonNull(item, "item");
        Objects.requireNonNull(action, "action");
        item = item.clone();
    }

    @Override
    public @NotNull ItemStack item() {
        return this.item.clone();
    }

    public void onClick(@NotNull InventoryClickEvent event) {
        Objects.requireNonNull(event, "event");
        this.action.accept(event);
    }

    public static @NotNull Button of(@NotNull ItemStack item) {
        return new Button(item, event -> {});
    }

    public static @NotNull Button of(@NotNull ItemStack item, @NotNull Consumer<Player> action) {
        Objects.requireNonNull(action, "action");
        return new Button(item, event -> {
            if (event.getWhoClicked() instanceof Player player) {
                action.accept(player);
            }
        });
    }

    public static @NotNull Button onClick(@NotNull ItemStack item, @NotNull Consumer<InventoryClickEvent> action) {
        return new Button(item, action);
    }
}
