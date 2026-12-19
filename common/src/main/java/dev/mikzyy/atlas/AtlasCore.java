package dev.mikzyy.atlas;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import org.jetbrains.annotations.NotNull;

import java.util.Objects;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class AtlasCore {

    private static @NotNull AtlasOptions options = AtlasOptions.defaults();

    public static @NotNull AtlasOptions getOptions() {
        return options;
    }

    public static void setOptions(@NotNull AtlasOptions atlasOptions) {
        AtlasCore.options = Objects.requireNonNull(atlasOptions, "atlasOptions");
    }

    public static void reset() {
        AtlasCore.options = AtlasOptions.defaults();
    }
}
