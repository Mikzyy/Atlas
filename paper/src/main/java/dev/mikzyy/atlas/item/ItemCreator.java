package dev.mikzyy.atlas.item;

import dev.mikzyy.atlas.util.MessageUtil;
import lombok.Getter;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.Material;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

@Getter
public final class ItemCreator {

    private Material material;
    private int amount = 1;
    private @Nullable Component name;
    private final List<Component> lore = new ArrayList<>();
    private boolean hideTooltips = false;
    private boolean hideAttributes = false;

    private ItemCreator() {
    }

    private ItemCreator(final @NotNull Material material) {
        this.material = material;
    }

    public static @NotNull ItemCreator builder() {
        return new ItemCreator();
    }

    public static @NotNull ItemCreator of(final @NotNull Material material) {
        return new ItemCreator(material);
    }

    public static @NotNull ItemStack of(final @NotNull Material material, final @NotNull Component name) {
        return of(material).name(name).build();
    }

    public static @NotNull ItemStack of(final @NotNull Material material, final @NotNull String name) {
        return of(material).name(name).build();
    }

    public @NotNull ItemCreator material(final @NotNull Material material) {
        this.material = material;
        return this;
    }

    public @NotNull ItemCreator amount(final int amount) {
        if (amount < 1 || amount > 99) {
            throw new IllegalArgumentException("Amount must be between 1 and 99");
        }
        this.amount = amount;
        return this;
    }

    public @NotNull ItemCreator name(final @NotNull Component name) {
        this.name = name.decorationIfAbsent(TextDecoration.ITALIC, TextDecoration.State.FALSE);
        return this;
    }

    public @NotNull ItemCreator name(final @NotNull String miniMessage) {
        return name(MessageUtil.toMM(miniMessage));
    }

    public @NotNull ItemCreator lore(final @NotNull List<Component> lore) {
        this.lore.clear();
        for (Component line : lore) {
            this.lore.add(line.decorationIfAbsent(TextDecoration.ITALIC, TextDecoration.State.FALSE));
        }
        return this;
    }

    public @NotNull ItemCreator lore(final @NotNull String... miniMessageLines) {
        return lore(MessageUtil.listToMM(Arrays.asList(miniMessageLines)));
    }

    public @NotNull ItemCreator loreLine(final @NotNull String miniMessageLine) {
        this.lore.add(MessageUtil.toMM(miniMessageLine)
                .decorationIfAbsent(TextDecoration.ITALIC, TextDecoration.State.FALSE));
        return this;
    }

    public @NotNull ItemCreator loreLine(final @NotNull Component line) {
        this.lore.add(line.decorationIfAbsent(TextDecoration.ITALIC, TextDecoration.State.FALSE));
        return this;
    }

    public @NotNull ItemCreator hideTooltips(final boolean hideTooltips) {
        this.hideTooltips = hideTooltips;
        return this;
    }

    public @NotNull ItemCreator hideAttributes(final boolean hideAttributes) {
        this.hideAttributes = hideAttributes;
        return this;
    }

    public @NotNull ItemStack build() {
        if (this.material == null) {
            throw new IllegalStateException("Material must be set before calling build()");
        }
        ItemStack item = new ItemStack(this.material, this.amount);
        ItemMeta meta = item.getItemMeta();

        if (meta != null) {
            if (this.name != null) {
                meta.customName(this.name);
            }
            if (!this.lore.isEmpty()) {
                meta.lore(this.lore);
            }
            meta.setHideTooltip(this.hideTooltips);
            if (this.hideAttributes) {
                meta.addItemFlags(ItemFlag.HIDE_ATTRIBUTES);
            } else {
                meta.removeItemFlags(ItemFlag.HIDE_ATTRIBUTES);
            }

            item.setItemMeta(meta);
        }

        return item;
    }
}
