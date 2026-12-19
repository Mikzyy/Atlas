package dev.mikzyy.atlas;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.jetbrains.annotations.NotNull;

import java.util.Objects;
import java.util.function.Supplier;

@Getter
public final class AtlasOptions {

    private final @NotNull Supplier<String> prefixSupplier;
    private final @NotNull MiniMessage miniMessage;

    private AtlasOptions(@NotNull Builder builder) {
        this.prefixSupplier = builder.prefixSupplier;
        this.miniMessage = builder.miniMessage;
    }

    public static @NotNull AtlasOptions defaults() {
        return builder().build();
    }

    public static @NotNull Builder builder() {
        return new Builder();
    }

    public @NotNull String getPrefix() {
        String prefix = this.prefixSupplier.get();
        return prefix != null ? prefix : "";
    }

    @NoArgsConstructor(access = AccessLevel.PRIVATE)
    public static final class Builder {

        private @NotNull Supplier<String> prefixSupplier = () -> "";
        private @NotNull MiniMessage miniMessage = MiniMessage.miniMessage();

        public @NotNull Builder prefix(@NotNull String staticPrefix) {
            Objects.requireNonNull(staticPrefix, "staticPrefix");
            this.prefixSupplier = () -> staticPrefix;
            return this;
        }

        public @NotNull Builder prefix(@NotNull Supplier<String> prefixSupplier) {
            this.prefixSupplier = Objects.requireNonNull(prefixSupplier, "prefixSupplier");
            return this;
        }

        public @NotNull Builder miniMessage(@NotNull MiniMessage miniMessage) {
            this.miniMessage = Objects.requireNonNull(miniMessage, "miniMessage");
            return this;
        }

        public @NotNull AtlasOptions build() {
            return new AtlasOptions(this);
        }
    }
}
