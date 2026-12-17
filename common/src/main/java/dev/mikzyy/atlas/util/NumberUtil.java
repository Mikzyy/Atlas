package dev.mikzyy.atlas.util;

import lombok.experimental.UtilityClass;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.Locale;
import java.util.OptionalDouble;
import java.util.OptionalInt;
import java.util.OptionalLong;

@UtilityClass
public class NumberUtil {

    private static final DecimalFormatSymbols SYMBOLS = DecimalFormatSymbols.getInstance(Locale.ROOT);

    private static final ThreadLocal<DecimalFormat> COMMA_FORMAT =
            ThreadLocal.withInitial(() -> new DecimalFormat("#,###", SYMBOLS));
    private static final ThreadLocal<DecimalFormat> DECIMAL_FORMAT =
            ThreadLocal.withInitial(() -> new DecimalFormat("#,##0.##", SYMBOLS));
    private static final ThreadLocal<DecimalFormat> COMPACT_FORMAT =
            ThreadLocal.withInitial(() -> new DecimalFormat("0.##", SYMBOLS));

    private static final String[] COMPACT_SUFFIXES = {"", "k", "M", "B", "T", "Q"};
    private static final int[] ROMAN_VALUES = {1000, 900, 500, 400, 100, 90, 50, 40, 10, 9, 5, 4, 1};
    private static final String[] ROMAN_SYMBOLS = {"M", "CM", "D", "CD", "C", "XC", "L", "XL", "X", "IX", "V", "IV", "I"};

    public String formatCommas(long value) {
        return COMMA_FORMAT.get().format(value);
    }

    public String formatDecimal(double value) {
        if (!Double.isFinite(value)) return String.valueOf(value);
        return DECIMAL_FORMAT.get().format(value);
    }

    public String formatCompact(double value) {
        if (!Double.isFinite(value)) return String.valueOf(value);

        double abs = Math.abs(value);
        int index = 0;
        while (abs >= 999.995 && index < COMPACT_SUFFIXES.length - 1) {
            abs /= 1_000.0;
            index++;
        }
        double signed = Math.copySign(abs, value);
        return COMPACT_FORMAT.get().format(signed) + COMPACT_SUFFIXES[index];
    }

    public String toRoman(int number) {
        if (number < 1 || number > 3999) {
            return String.valueOf(number);
        }
        StringBuilder sb = new StringBuilder();
        int remaining = number;
        for (int i = 0; i < ROMAN_VALUES.length; i++) {
            while (remaining >= ROMAN_VALUES[i]) {
                sb.append(ROMAN_SYMBOLS[i]);
                remaining -= ROMAN_VALUES[i];
            }
        }
        return sb.toString();
    }

    public OptionalInt parseInt(String input) {
        if (input == null) return OptionalInt.empty();
        try {
            return OptionalInt.of(Integer.parseInt(input.trim()));
        } catch (NumberFormatException e) {
            return OptionalInt.empty();
        }
    }

    public OptionalLong parseLong(String input) {
        if (input == null) return OptionalLong.empty();
        try {
            return OptionalLong.of(Long.parseLong(input.trim()));
        } catch (NumberFormatException e) {
            return OptionalLong.empty();
        }
    }

    public OptionalDouble parseDouble(String input) {
        if (input == null) return OptionalDouble.empty();
        try {
            double parsed = Double.parseDouble(input.trim());
            return Double.isFinite(parsed) ? OptionalDouble.of(parsed) : OptionalDouble.empty();
        } catch (NumberFormatException e) {
            return OptionalDouble.empty();
        }
    }

    public int clamp(int value, int min, int max) {
        return Math.clamp(value, min, max);
    }

    public long clamp(long value, long min, long max) {
        return Math.clamp(value, min, max);
    }

    public double clamp(double value, double min, double max) {
        return Math.clamp(value, min, max);
    }
}