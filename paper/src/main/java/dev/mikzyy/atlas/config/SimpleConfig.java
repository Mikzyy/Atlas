package dev.mikzyy.atlas.config;

import dev.mikzyy.atlas.AtlasPaper;
import lombok.Getter;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.plugin.Plugin;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Objects;
import java.util.logging.Level;

@Getter
public abstract class SimpleConfig {

    private static final MiniMessage MM = MiniMessage.miniMessage();

    protected final Plugin plugin;
    protected final String fileName;
    protected final File file;
    protected FileConfiguration config;

    public SimpleConfig(@NotNull String fileName) {
        this(AtlasPaper.getPlugin(), fileName);
    }

    public SimpleConfig(@NotNull Plugin plugin, @NotNull String fileName) {
        this.plugin = Objects.requireNonNull(plugin, "plugin");
        Objects.requireNonNull(fileName, "fileName");
        this.fileName = fileName.endsWith(".yml") ? fileName : fileName + ".yml";
        this.file = new File(plugin.getDataFolder(), this.fileName);

        reload();
    }

    public final void reload() {
        createIfNotExists();
        this.config = YamlConfiguration.loadConfiguration(this.file);

        try (InputStream defaultStream = this.plugin.getResource(this.fileName)) {
            if (defaultStream != null) {
                YamlConfiguration defaultConfig = YamlConfiguration.loadConfiguration(
                        new InputStreamReader(defaultStream, StandardCharsets.UTF_8)
                );
                this.config.setDefaults(defaultConfig);
                this.config.options().copyDefaults(true);
            }
        } catch (IOException e) {
            this.plugin.getLogger().log(Level.SEVERE, "Failed to load defaults for " + this.fileName, e);
        }

        onReload();
    }

    public void save() {
        if (this.config == null) return;
        try {
            this.config.save(this.file);
        } catch (IOException e) {
            this.plugin.getLogger().log(Level.SEVERE, "Could not save config to " + this.fileName, e);
        }
    }

    protected void onReload() {
    }

    // --- Direct Getters & Setters (No more .getConfig()!) ---

    public void set(@NotNull String path, @Nullable Object value) {
        this.config.set(path, value);
    }

    public boolean contains(@NotNull String path) {
        return this.config.contains(path);
    }

    public @Nullable Object get(@NotNull String path) {
        return this.config.get(path);
    }

    public @Nullable String getString(@NotNull String path) {
        return this.config.getString(path);
    }

    public @NotNull String getString(@NotNull String path, @NotNull String def) {
        return this.config.getString(path, def);
    }

    public int getInt(@NotNull String path) {
        return this.config.getInt(path);
    }

    public int getInt(@NotNull String path, int def) {
        return this.config.getInt(path, def);
    }

    public long getLong(@NotNull String path) {
        return this.config.getLong(path);
    }

    public long getLong(@NotNull String path, long def) {
        return this.config.getLong(path, def);
    }

    public double getDouble(@NotNull String path) {
        return this.config.getDouble(path);
    }

    public double getDouble(@NotNull String path, double def) {
        return this.config.getDouble(path, def);
    }

    public boolean getBoolean(@NotNull String path) {
        return this.config.getBoolean(path);
    }

    public boolean getBoolean(@NotNull String path, boolean def) {
        return this.config.getBoolean(path, def);
    }

    public @NotNull List<String> getStringList(@NotNull String path) {
        return this.config.getStringList(path);
    }

    public @Nullable ConfigurationSection getSection(@NotNull String path) {
        return this.config.getConfigurationSection(path);
    }

    public @NotNull Component getComponent(@NotNull String path, @NotNull TagResolver... placeholders) {
        return MM.deserialize(getString(path, ""), placeholders);
    }

    public @NotNull List<Component> getComponentList(@NotNull String path, @NotNull TagResolver... placeholders) {
        return getStringList(path).stream()
                .map(line -> MM.deserialize(line, placeholders))
                .toList();
    }

    private void createIfNotExists() {
        if (this.file.exists()) return;

        File parent = this.file.getParentFile();
        if (parent != null && !parent.exists() && !parent.mkdirs()) {
            this.plugin.getLogger().warning("Failed to create directory: " + parent.getPath());
        }

        if (this.plugin.getResource(this.fileName) != null) {
            this.plugin.saveResource(this.fileName, false);
        } else {
            try {
                if (!this.file.createNewFile()) {
                    this.plugin.getLogger().warning("Could not create new file: " + this.fileName);
                }
            } catch (IOException e) {
                this.plugin.getLogger().log(Level.SEVERE, "Failed to create " + this.fileName, e);
            }
        }
    }
}
