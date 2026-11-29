package dev.mikzyy.atlas.menu;

import lombok.Getter;

@Getter
public enum Rows {
    ONE(1),
    TWO(2),
    THREE(3),
    FOUR(4),
    FIVE(5),
    SIX(6);

    private final int amount;

    Rows(final int amount) {
        this.amount = amount;
    }

    public int getSize() {
        return this.amount * 9;
    }
}
