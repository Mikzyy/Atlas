package dev.mikzyy.atlas;

import dev.mikzyy.atlas.text.CenterUtil;
import dev.mikzyy.atlas.text.TextUtil;
import dev.mikzyy.atlas.time.Cooldown;
import dev.mikzyy.atlas.time.TimeUtil;
import dev.mikzyy.atlas.util.NumberUtil;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicBoolean;

import static org.junit.jupiter.api.Assertions.*;

class CommonUtilsTest {

    @Nested
    class CooldownTests {

        @Test
        void expiresAndResetsCleanly() throws InterruptedException {
            UUID player = UUID.randomUUID();
            Cooldown<UUID> cooldown = new Cooldown<>(Duration.ofMillis(60));

            assertFalse(cooldown.isOnCooldown(player));
            assertTrue(cooldown.tryUse(player));
            assertTrue(cooldown.isOnCooldown(player));
            assertFalse(cooldown.tryUse(player));
            assertTrue(cooldown.getRemaining(player).toMillis() > 0);

            Thread.sleep(80);
            assertFalse(cooldown.isOnCooldown(player));
            assertEquals(Duration.ZERO, cooldown.getRemaining(player));

            cooldown.set(player, Duration.ofSeconds(5));
            assertTrue(cooldown.isOnCooldown(player));

            cooldown.reset(player);
            assertFalse(cooldown.isOnCooldown(player));
        }

        @Test
        void executesIfReadyOnlyWhenOffCooldown() {
            UUID player = UUID.randomUUID();
            Cooldown<UUID> cooldown = new Cooldown<>(Duration.ofSeconds(5));
            AtomicBoolean ran = new AtomicBoolean(false);

            assertTrue(cooldown.ifReady(player, () -> ran.set(true)));
            assertTrue(ran.get());

            assertFalse(cooldown.ifReady(player, () -> fail("Action should not run while on cooldown")));
        }
    }

    @Nested
    class TimeUtilTests {

        @Test
        void parsesAndFormatsDurations() {
            Duration parsed = TimeUtil.parseDuration("1d2h30m15s").orElseThrow();
            assertEquals(Duration.ofDays(1).plusHours(2).plusMinutes(30).plusSeconds(15), parsed);

            assertTrue(TimeUtil.parseDuration("invalid_10d").isEmpty());
            assertEquals("1d 2h 30m 15s", TimeUtil.format(parsed));
            assertEquals("00:00", TimeUtil.formatClock(Duration.ZERO));
            assertEquals("05:09", TimeUtil.formatClock(Duration.ofMinutes(5).plusSeconds(9)));
            assertEquals("01:05:09", TimeUtil.formatClock(Duration.ofHours(1).plusMinutes(5).plusSeconds(9)));
        }
    }

    @Nested
    class NumberUtilTests {

        @Test
        void formatsAndParsesNumbers() {
            assertEquals("1,250,000", NumberUtil.formatCommas(1_250_000L));
            assertEquals("12.5k", NumberUtil.formatCompact(12_500));
            assertEquals("1.5M", NumberUtil.formatCompact(1_500_000));
            assertEquals("2B", NumberUtil.formatCompact(2_000_000_000));

            assertEquals("12.5K", NumberUtil.formatCompact(12_500, "", "K", "M", "B", "T"));
            assertEquals("1.5Qi", NumberUtil.formatCompact(1.5e18, "", "K", "M", "B", "T", "Qa", "Qi"));

            assertEquals("XIV", NumberUtil.toRoman(14));
            assertEquals(42, NumberUtil.parseInt("42").orElseThrow());
            assertTrue(NumberUtil.parseInt("abc").isEmpty());
        }
    }

    @Nested
    class CenterUtilTests {

        @Test
        void centersStringsAndComponentsConsistently() {
            String centeredPlain = CenterUtil.center("MikzyyCore");
            assertTrue(centeredPlain.startsWith(" "));
            assertTrue(centeredPlain.endsWith("MikzyyCore"));

            String centeredMiniMessage = CenterUtil.center("<b><red>MikzyyCore</red></b>");
            assertTrue(centeredMiniMessage.startsWith(" "));
            assertTrue(centeredMiniMessage.endsWith("<b><red>MikzyyCore</red></b>"));

            Component input = Component.text("MikzyyCore", NamedTextColor.RED, TextDecoration.BOLD);
            String serializedComponent = PlainTextComponentSerializer.plainText().serialize(CenterUtil.center(input));
            assertTrue(serializedComponent.startsWith(" "));
            assertTrue(serializedComponent.endsWith("MikzyyCore"));

            assertEquals(serializedComponent.indexOf('M'), centeredMiniMessage.indexOf('<'));
        }
    }

    @Nested
    class TextUtilTests {

        @Test
        void parsesPrefixedAndPlainComponents() {
            AtlasCore.setOptions(AtlasOptions.builder()
                    .prefix("<green>[Test]</green> ")
                    .build());

            String plain = PlainTextComponentSerializer.plainText()
                    .serialize(TextUtil.parsePrefixed("<white>Hello</white>"));
            assertEquals("[Test] Hello", plain);

            AtlasCore.reset();
            String unprefixed = PlainTextComponentSerializer.plainText()
                    .serialize(TextUtil.parsePrefixed("<white>Hello</white>"));
            assertEquals("Hello", unprefixed);
        }
    }
}