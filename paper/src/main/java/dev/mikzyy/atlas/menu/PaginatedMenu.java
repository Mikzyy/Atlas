package dev.mikzyy.atlas.menu;

import dev.mikzyy.atlas.item.ItemCreator;
import dev.mikzyy.atlas.menu.button.Button;
import dev.mikzyy.atlas.text.TextUtil;
import lombok.Getter;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Getter
public abstract class PaginatedMenu extends Menu {

    private int page = 0;
    private int maxPages = 1;

    public PaginatedMenu(int size, @NotNull Component title) {
        super(size, title);
        if (size < Rows.THREE.getSize()) {
            throw new IllegalArgumentException("PaginatedMenu requires at least 3 rows (27 slots), got: " + size);
        }
    }

    public PaginatedMenu(int size, @NotNull String title, @NotNull TagResolver... placeholders) {
        this(size, TextUtil.parse(Objects.requireNonNull(title, "title"), placeholders));
    }

    public PaginatedMenu(@NotNull Rows rows, @NotNull Component title) {
        this(Objects.requireNonNull(rows, "rows").getSize(), title);
    }

    public PaginatedMenu(@NotNull Rows rows, @NotNull String title, @NotNull TagResolver... placeholders) {
        this(Objects.requireNonNull(rows, "rows").getSize(), title, placeholders);
    }

    public abstract @NotNull List<Button> getPageItems();

    public void onSetBorder() {
        fillBorder(Material.GRAY_STAINED_GLASS_PANE);
    }

    protected @NotNull ItemStack getPreviousPageItem() {
        return ItemCreator.of(Material.ARROW, "<yellow>Previous Page</yellow>");
    }

    protected @NotNull ItemStack getNextPageItem() {
        return ItemCreator.of(Material.ARROW, "<yellow>Next Page</yellow>");
    }

    protected @NotNull Button getPreviousPageButton() {
        return Button.of(getPreviousPageItem(), player -> previousPage());
    }

    protected @NotNull Button getNextPageButton() {
        return Button.of(getNextPageItem(), player -> nextPage());
    }

    protected int getPreviousPageSlot() {
        return getInventory().getSize() - 6;
    }

    protected int getNextPageSlot() {
        return getInventory().getSize() - 4;
    }

    @Override
    public void onSetItems() {
        onSetBorder();

        List<Integer> slots = getContentSlots();
        List<Button> items = Objects.requireNonNull(getPageItems(), "getPageItems()");

        this.maxPages = Math.max(1, (int) Math.ceil((double) items.size() / slots.size()));
        if (this.page >= this.maxPages) {
            this.page = this.maxPages - 1;
        }

        int startIndex = this.page * slots.size();
        for (int i = 0; i < slots.size(); i++) {
            int itemIndex = startIndex + i;
            if (itemIndex >= items.size()) {
                break;
            }
            setItem(slots.get(i), items.get(itemIndex));
        }

        if (this.page > 0) {
            setItem(getPreviousPageSlot(), getPreviousPageButton());
        }

        if (this.page < this.maxPages - 1) {
            setItem(getNextPageSlot(), getNextPageButton());
        }
    }

    public void nextPage() {
        if (this.page < this.maxPages - 1) {
            this.page++;
            refresh();
        }
    }

    public void previousPage() {
        if (this.page > 0) {
            this.page--;
            refresh();
        }
    }

    public void setPage(int page) {
        this.page = Math.clamp(page, 0, Math.max(0, this.maxPages - 1));
        refresh();
    }

    protected @NotNull List<Integer> getContentSlots() {
        int rows = getInventory().getSize() / 9;
        List<Integer> slots = new ArrayList<>((rows - 2) * 7);
        for (int row = 1; row < rows - 1; row++) {
            for (int col = 1; col < 8; col++) {
                slots.add(row * 9 + col);
            }
        }
        return slots;
    }
}