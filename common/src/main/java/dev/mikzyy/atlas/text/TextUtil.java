package dev.mikzyy.atlas.text;

import dev.mikzyy.atlas.AtlasCore;
import lombok.experimental.UtilityClass;
import net.kyori.adventure.audience.Audience;
import net.kyori.adventure.sound.Sound;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.event.ClickEvent;
import net.kyori.adventure.text.event.HoverEvent;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.kyori.adventure.text.minimessage.tag.TagPattern;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import net.kyori.adventure.title.Title;
import org.jetbrains.annotations.NotNull;

import java.time.Duration;
import java.util.Collection;
import java.util.List;

@UtilityClass
public class TextUtil {

    private static final PlainTextComponentSerializer PLAIN = PlainTextComponentSerializer.plainText();

    public @NotNull MiniMessage miniMessage() {
        return AtlasCore.getOptions().getMiniMessage();
    }

    public @NotNull String getPrefix() {
        return AtlasCore.getOptions().getPrefix();
    }

    public @NotNull Component parse(@NotNull String miniMessage, @NotNull TagResolver... placeholders) {
        return miniMessage().deserialize(miniMessage, placeholders);
    }

    public @NotNull Component parsePrefixed(@NotNull String miniMessage, @NotNull TagResolver... placeholders) {
        return miniMessage().deserialize(getPrefix() + miniMessage, placeholders);
    }

    public @NotNull List<Component> parseList(@NotNull List<String> lines, @NotNull TagResolver... placeholders) {
        return lines.stream()
                .map(line -> parse(line, placeholders))
                .toList();
    }

    public @NotNull String stripTags(@NotNull String miniMessage) {
        return miniMessage().stripTags(miniMessage);
    }

    public @NotNull String toPlain(@NotNull Component component) {
        return PLAIN.serialize(component);
    }

    public void send(@NotNull Audience audience, @NotNull String miniMessage, @NotNull TagResolver... placeholders) {
        audience.sendMessage(parse(miniMessage, placeholders));
    }

    public void sendPrefixed(@NotNull Audience audience, @NotNull String miniMessage, @NotNull TagResolver... placeholders) {
        audience.sendMessage(parsePrefixed(miniMessage, placeholders));
    }

    public void sendLines(@NotNull Audience audience, @NotNull List<String> lines, @NotNull TagResolver... placeholders) {
        for (String line : lines) {
            send(audience, line, placeholders);
        }
    }

    public void sendCentered(@NotNull Audience audience, @NotNull String miniMessage, @NotNull TagResolver... placeholders) {
        audience.sendMessage(parse(CenterUtil.center(miniMessage, placeholders), placeholders));
    }

    public void broadcast(@NotNull Collection<? extends Audience> audiences, @NotNull String miniMessage, @NotNull TagResolver... placeholders) {
        Component component = parse(miniMessage, placeholders);
        for (Audience audience : audiences) {
            audience.sendMessage(component);
        }
    }

    public void broadcastPrefixed(@NotNull Collection<? extends Audience> audiences, @NotNull String miniMessage, @NotNull TagResolver... placeholders) {
        Component component = parsePrefixed(miniMessage, placeholders);
        for (Audience audience : audiences) {
            audience.sendMessage(component);
        }
    }

    public void actionBar(@NotNull Audience audience, @NotNull String miniMessage, @NotNull TagResolver... placeholders) {
        audience.sendActionBar(parse(miniMessage, placeholders));
    }

    public void title(@NotNull Audience audience, @NotNull String title, @NotNull String subtitle, @NotNull TagResolver... placeholders) {
        title(audience, title, subtitle, Duration.ofMillis(250), Duration.ofSeconds(2), Duration.ofMillis(500), placeholders);
    }

    public void title(
            @NotNull Audience audience,
            @NotNull String title,
            @NotNull String subtitle,
            @NotNull Duration fadeIn,
            @NotNull Duration stay,
            @NotNull Duration fadeOut,
            @NotNull TagResolver... placeholders
    ) {
        Title.Times times = Title.Times.times(fadeIn, stay, fadeOut);
        audience.showTitle(Title.title(parse(title, placeholders), parse(subtitle, placeholders), times));
    }

    public void sound(@NotNull Audience audience, @NotNull Sound sound) {
        audience.playSound(sound);
    }

    public @NotNull Component clickableCommand(@NotNull String miniMessage, @NotNull String command, @NotNull String hoverMiniMessage) {
        return parse(miniMessage)
                .clickEvent(ClickEvent.runCommand(command))
                .hoverEvent(HoverEvent.showText(parse(hoverMiniMessage)));
    }

    public @NotNull Component clickableUrl(@NotNull String miniMessage, @NotNull String url, @NotNull String hoverMiniMessage) {
        return parse(miniMessage)
                .clickEvent(ClickEvent.openUrl(url))
                .hoverEvent(HoverEvent.showText(parse(hoverMiniMessage)));
    }

    public @NotNull TagResolver placeholder(@TagPattern @NotNull String key, @NotNull Object value) {
        return Placeholder.unparsed(key, String.valueOf(value));
    }

    public @NotNull TagResolver parsedPlaceholder(@TagPattern @NotNull String key, @NotNull String miniMessageValue) {
        return Placeholder.parsed(key, miniMessageValue);
    }
}
