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

    public static Rows of(int rows) {
        return switch (rows) {
            case 1 -> ONE;
            case 2 -> TWO;
            case 3 -> THREE;
            case 4 -> FOUR;
            case 5 -> FIVE;
            case 6 -> SIX;
            default -> throw new IllegalArgumentException("Rows must be between 1 and 6, got: " + rows);
        };
    }
}
