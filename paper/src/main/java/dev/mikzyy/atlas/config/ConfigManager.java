package dev.mikzyy.atlas.config;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;

public final class ConfigManager {

    private final Map<Class<? extends SimpleConfig>, SimpleConfig> configs = new LinkedHashMap<>();

    public <T extends SimpleConfig> @NotNull T register(@NotNull T config) {
        Objects.requireNonNull(config, "config");
        this.configs.put(config.getClass(), config);
        return config;
    }

    public <T extends SimpleConfig> @Nullable T get(@NotNull Class<T> clazz) {
        Objects.requireNonNull(clazz, "clazz");
        return clazz.cast(this.configs.get(clazz));
    }

    public void reloadAll() {
        this.configs.values().forEach(SimpleConfig::reload);
    }

    public void saveAll() {
        this.configs.values().forEach(SimpleConfig::save);
    }

    public @NotNull Collection<SimpleConfig> getAll() {
        return Collections.unmodifiableCollection(this.configs.values());
    }
}