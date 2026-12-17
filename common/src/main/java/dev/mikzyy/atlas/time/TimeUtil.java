package dev.mikzyy.atlas.time;

import lombok.experimental.UtilityClass;

import java.time.Duration;
import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.Objects;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@UtilityClass
public class TimeUtil {

    private static final Pattern TOKEN_PATTERN = Pattern.compile("(\\d+)(ms|[wdhms])", Pattern.CASE_INSENSITIVE);
    private static final DateTimeFormatter DEFAULT_DATE_TIME_FORMAT = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm:ss");
    private static final long MILLIS_PER_TICK = 50L;

    public Optional<Duration> parseDuration(String input) {
        if (input == null) {
            return Optional.empty();
        }
        String trimmed = input.trim();
        if (trimmed.isEmpty()) {
            return Optional.empty();
        }

        Matcher matcher = TOKEN_PATTERN.matcher(trimmed);
        Duration total = Duration.ZERO;
        int lastEnd = 0;

        try {
            while (matcher.find()) {
                if (!trimmed.substring(lastEnd, matcher.start()).isBlank()) {
                    return Optional.empty();
                }
                lastEnd = matcher.end();

                long value = Long.parseLong(matcher.group(1));
                String unit = matcher.group(2).toLowerCase(Locale.ROOT);

                total = switch (unit) {
                    case "w" -> total.plusDays(Math.multiplyExact(value, 7L));
                    case "d" -> total.plusDays(value);
                    case "h" -> total.plusHours(value);
                    case "m" -> total.plusMinutes(value);
                    case "s" -> total.plusSeconds(value);
                    case "ms" -> total.plusMillis(value);
                    default -> total;
                };
            }
        } catch (NumberFormatException | ArithmeticException e) {
            return Optional.empty();
        }

        if (lastEnd == 0 || !trimmed.substring(lastEnd).isBlank()) {
            return Optional.empty();
        }
        return Optional.of(total);
    }

    public Optional<Long> parseSeconds(String input) {
        return parseDuration(input).map(Duration::toSeconds);
    }

    public Optional<Long> parseMinutes(String input) {
        return parseDuration(input).map(Duration::toMinutes);
    }

    public Optional<Long> parseHours(String input) {
        return parseDuration(input).map(Duration::toHours);
    }

    public String format(Duration duration) {
        return format(duration, false);
    }

    public String format(Duration duration, boolean includeMillis) {
        Objects.requireNonNull(duration, "duration");
        if (duration.isNegative() || duration.isZero()) {
            return includeMillis ? "0ms" : "0s";
        }

        long days = duration.toDays();
        int hours = duration.toHoursPart();
        int minutes = duration.toMinutesPart();
        int seconds = duration.toSecondsPart();
        int millis = duration.toMillisPart();

        StringBuilder sb = new StringBuilder();
        if (days > 0) sb.append(days).append("d ");
        if (hours > 0) sb.append(hours).append("h ");
        if (minutes > 0) sb.append(minutes).append("m ");
        if (seconds > 0) sb.append(seconds).append("s ");
        if (includeMillis && millis > 0) sb.append(millis).append("ms ");

        if (sb.isEmpty()) {
            return includeMillis ? "0ms" : "0s";
        }
        return sb.toString().trim();
    }

    public String formatClock(Duration duration) {
        Objects.requireNonNull(duration, "duration");
        if (duration.isNegative()) {
            duration = Duration.ZERO;
        }

        long totalHours = duration.toHours();
        int minutes = duration.toMinutesPart();
        int seconds = duration.toSecondsPart();

        if (totalHours > 0) {
            return String.format("%02d:%02d:%02d", totalHours, minutes, seconds);
        }
        return String.format("%02d:%02d", minutes, seconds);
    }

    public String formatTimestamp(Instant instant) {
        return formatTimestamp(instant, ZoneId.systemDefault(), DEFAULT_DATE_TIME_FORMAT);
    }

    public String formatTimestamp(Instant instant, ZoneId zone) {
        return formatTimestamp(instant, zone, DEFAULT_DATE_TIME_FORMAT);
    }

    public String formatTimestamp(Instant instant, ZoneId zone, DateTimeFormatter formatter) {
        Objects.requireNonNull(instant, "instant");
        Objects.requireNonNull(zone, "zone");
        Objects.requireNonNull(formatter, "formatter");
        return formatter.withZone(zone).format(instant);
    }

    public long toTicks(Duration duration) {
        Objects.requireNonNull(duration, "duration");
        return Math.max(0L, duration.toMillis() / MILLIS_PER_TICK);
    }

    public Duration fromTicks(long ticks) {
        return Duration.ofMillis(Math.max(0L, ticks) * MILLIS_PER_TICK);
    }
}
