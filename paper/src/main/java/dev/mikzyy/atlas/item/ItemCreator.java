package dev.mikzyy.atlas.item;

import com.destroystokyo.paper.profile.PlayerProfile;
import dev.mikzyy.atlas.util.PdcUtil;
import io.papermc.paper.datacomponent.DataComponentType;
import io.papermc.paper.datacomponent.DataComponentTypes;
import io.papermc.paper.datacomponent.item.ItemLore;
import io.papermc.paper.datacomponent.item.TooltipDisplay;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.TextDecoration;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.Material;
import org.bukkit.OfflinePlayer;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataType;
import org.jetbrains.annotations.NotNull;

import java.util.*;
import java.util.function.Consumer;

public final class ItemCreator {

    private static final MiniMessage MM = MiniMessage.miniMessage();

    private final ItemStack item;

    private ItemCreator(@NotNull ItemStack item) {
        this.item = item.clone();
    }

    public static @NotNull ItemCreator of(@NotNull Material material) {
        return new ItemCreator(ItemStack.of(material));
    }

    public static @NotNull ItemCreator of(@NotNull ItemStack item) {
        return new ItemCreator(item);
    }

    public static @NotNull ItemStack of(@NotNull Material material, @NotNull Component name) {
        return of(material).name(name).build();
    }

    public static @NotNull ItemStack of(@NotNull Material material, @NotNull String miniMessage) {
        return of(material).name(miniMessage).build();
    }

    public static @NotNull ItemCreator skull(@NotNull String texture) {
        return new ItemCreator(SkullUtil.of(texture));
    }

    public static @NotNull ItemCreator skull(@NotNull OfflinePlayer player) {
        return new ItemCreator(SkullUtil.of(player));
    }

    public static @NotNull ItemCreator skull(@NotNull UUID uuid) {
        return new ItemCreator(SkullUtil.of(uuid));
    }

    public static @NotNull ItemCreator skull(@NotNull PlayerProfile profile) {
        return new ItemCreator(SkullUtil.of(profile));
    }

    public @NotNull ItemCreator amount(int amount) {
        if (amount < 1 || amount > 99) {
            throw new IllegalArgumentException("Amount must be between 1 and 99");
        }
        this.item.setAmount(amount);
        return this;
    }

    public @NotNull ItemCreator name(@NotNull Component name) {
        this.item.setData(DataComponentTypes.CUSTOM_NAME, noItalic(name));
        return this;
    }

    public @NotNull ItemCreator name(@NotNull String miniMessage) {
        return name(MM.deserialize(miniMessage));
    }

    public @NotNull ItemCreator lore(@NotNull List<Component> lines) {
        List<Component> formatted = lines.stream().map(ItemCreator::noItalic).toList();
        this.item.setData(DataComponentTypes.LORE, ItemLore.lore(formatted));
        return this;
    }

    public @NotNull ItemCreator lore(@NotNull String... miniMessageLines) {
        List<Component> formatted = new ArrayList<>(miniMessageLines.length);
        for (String line : miniMessageLines) {
            formatted.add(noItalic(MM.deserialize(line)));
        }
        this.item.setData(DataComponentTypes.LORE, ItemLore.lore(formatted));
        return this;
    }

    public @NotNull ItemCreator loreLine(@NotNull Component line) {
        ItemLore existing = this.item.getData(DataComponentTypes.LORE);
        List<Component> lines = existing != null ? new ArrayList<>(existing.lines()) : new ArrayList<>();
        lines.add(noItalic(line));
        this.item.setData(DataComponentTypes.LORE, ItemLore.lore(lines));
        return this;
    }

    public @NotNull ItemCreator loreLine(@NotNull String miniMessageLine) {
        return loreLine(MM.deserialize(miniMessageLine));
    }

    public @NotNull ItemCreator glow(boolean glow) {
        this.item.setData(DataComponentTypes.ENCHANTMENT_GLINT_OVERRIDE, glow);
        return this;
    }

    public @NotNull ItemCreator hideTooltip(boolean hide) {
        TooltipDisplay current = this.item.getData(DataComponentTypes.TOOLTIP_DISPLAY);
        TooltipDisplay updated = TooltipDisplay.tooltipDisplay()
                .hideTooltip(hide)
                .hiddenComponents(current != null ? current.hiddenComponents() : java.util.Set.of())
                .build();
        this.item.setData(DataComponentTypes.TOOLTIP_DISPLAY, updated);
        return this;
    }

    public @NotNull ItemCreator hideAttributes() {
        TooltipDisplay current = this.item.getData(DataComponentTypes.TOOLTIP_DISPLAY);
        Set<DataComponentType> hidden = new HashSet<>(
                current != null ? current.hiddenComponents() : Set.of()
        );
        hidden.add(DataComponentTypes.ATTRIBUTE_MODIFIERS);
        this.item.setData(DataComponentTypes.TOOLTIP_DISPLAY, TooltipDisplay.tooltipDisplay()
                .hideTooltip(current != null && current.hideTooltip())
                .hiddenComponents(hidden)
                .build());
        return this;
    }

    public <P, C> @NotNull ItemCreator pdc(@NotNull String key, @NotNull PersistentDataType<P, C> type, @NotNull C value) {
        PdcUtil.set(this.item, key, type, value);
        return this;
    }

    public @NotNull ItemCreator edit(@NotNull Consumer<ItemStack> consumer) {
        consumer.accept(this.item);
        return this;
    }

    public @NotNull ItemStack build() {
        return this.item.clone();
    }

    private static @NotNull Component noItalic(@NotNull Component component) {
        return component.decorationIfAbsent(TextDecoration.ITALIC, TextDecoration.State.FALSE);
    }
}
