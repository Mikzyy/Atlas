package dev.mikzyy.atlas;

import dev.mikzyy.atlas.config.ConfigManager;
import dev.mikzyy.atlas.menu.MenuListener;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import org.bukkit.plugin.Plugin;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;

import java.util.Objects;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class AtlasPaper {

    private static volatile Plugin plugin;
    private static volatile ConfigManager configManager;

    public static synchronized void init(@NotNull Plugin plugin) {
        init(plugin, AtlasOptions.defaults());
    }

    public static synchronized void init(@NotNull Plugin plugin, @NotNull AtlasOptions options) {
        Objects.requireNonNull(plugin, "plugin");
        Objects.requireNonNull(options, "options");

        if (AtlasPaper.plugin != null) {
            if (AtlasPaper.plugin != plugin) {
                plugin.getLogger().warning(
                        "AtlasPaper is already initialized by " + AtlasPaper.plugin.getName()
                                + "! Make sure to relocate 'dev.mikzyy.atlas' when shading."
                );
            }
            return;
        }

        AtlasPaper.plugin = plugin;
        AtlasCore.setOptions(options);
        AtlasPaper.configManager = new ConfigManager();
        plugin.getServer().getPluginManager().registerEvents(new MenuListener(), plugin);
    }

    public static synchronized void shutdown() {
        AtlasCore.reset();
        plugin = null;
        configManager = null;
    }

    public static boolean isInitialized() {
        return plugin != null;
    }

    @ApiStatus.Internal
    public static @NotNull Plugin getPlugin() {
        Plugin current = plugin;
        if (current == null) {
            throw new IllegalStateException("AtlasPaper has not been initialized! Call AtlasPaper.init(this) in onEnable().");
        }
        return current;
    }

    public static @NotNull ConfigManager getConfigManager() {
        getPlugin();
        return configManager;
    }
}
