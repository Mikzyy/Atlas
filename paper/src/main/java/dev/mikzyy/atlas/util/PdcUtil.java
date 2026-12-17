package dev.mikzyy.atlas.util;

import dev.mikzyy.atlas.AtlasPaper;
import lombok.experimental.UtilityClass;
import org.bukkit.NamespacedKey;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataHolder;
import org.bukkit.persistence.PersistentDataType;

import java.util.Locale;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

@UtilityClass
public class PdcUtil {

    public NamespacedKey key(String name) {
        Objects.requireNonNull(name, "name");
        return new NamespacedKey(AtlasPaper.getPlugin(), name.toLowerCase(Locale.ROOT));
    }

    public <P, C> void set(ItemStack item, String key, PersistentDataType<P, C> type, C value) {
        Objects.requireNonNull(item, "item");
        Objects.requireNonNull(type, "type");
        Objects.requireNonNull(value, "value");
        if (item.isEmpty()) return;
        item.editPersistentDataContainer(pdc -> pdc.set(key(key), type, value));
    }

    public <P, C> Optional<C> get(ItemStack item, String key, PersistentDataType<P, C> type) {
        Objects.requireNonNull(type, "type");
        if (item == null || item.isEmpty()) return Optional.empty();
        return Optional.ofNullable(item.getPersistentDataContainer().get(key(key), type));
    }

    public boolean has(ItemStack item, String key) {
        return item != null && !item.isEmpty() && item.getPersistentDataContainer().has(key(key));
    }

    public <P, C> boolean has(ItemStack item, String key, PersistentDataType<P, C> type) {
        Objects.requireNonNull(type, "type");
        return item != null && !item.isEmpty() && item.getPersistentDataContainer().has(key(key), type);
    }

    public void remove(ItemStack item, String key) {
        if (item != null && !item.isEmpty()) {
            item.editPersistentDataContainer(pdc -> pdc.remove(key(key)));
        }
    }

    public void setString(ItemStack item, String key, String value) {
        set(item, key, PersistentDataType.STRING, value);
    }

    public Optional<String> getString(ItemStack item, String key) {
        return get(item, key, PersistentDataType.STRING);
    }

    public void setInt(ItemStack item, String key, int value) {
        set(item, key, PersistentDataType.INTEGER, value);
    }

    public Optional<Integer> getInt(ItemStack item, String key) {
        return get(item, key, PersistentDataType.INTEGER);
    }

    public void setBoolean(ItemStack item, String key, boolean value) {
        set(item, key, PersistentDataType.BOOLEAN, value);
    }

    public Optional<Boolean> getBoolean(ItemStack item, String key) {
        return get(item, key, PersistentDataType.BOOLEAN);
    }

    public void setUuid(ItemStack item, String key, UUID value) {
        Objects.requireNonNull(value, "value");
        setString(item, key, value.toString());
    }

    public Optional<UUID> getUuid(ItemStack item, String key) {
        return getString(item, key).flatMap(PdcUtil::parseUuid);
    }

    public <P, C> void set(PersistentDataHolder holder, String key, PersistentDataType<P, C> type, C value) {
        Objects.requireNonNull(holder, "holder");
        Objects.requireNonNull(type, "type");
        Objects.requireNonNull(value, "value");
        holder.getPersistentDataContainer().set(key(key), type, value);
    }

    public <P, C> Optional<C> get(PersistentDataHolder holder, String key, PersistentDataType<P, C> type) {
        Objects.requireNonNull(holder, "holder");
        Objects.requireNonNull(type, "type");
        return Optional.ofNullable(holder.getPersistentDataContainer().get(key(key), type));
    }

    public boolean has(PersistentDataHolder holder, String key) {
        Objects.requireNonNull(holder, "holder");
        return holder.getPersistentDataContainer().has(key(key));
    }

    public <P, C> boolean has(PersistentDataHolder holder, String key, PersistentDataType<P, C> type) {
        Objects.requireNonNull(holder, "holder");
        Objects.requireNonNull(type, "type");
        return holder.getPersistentDataContainer().has(key(key), type);
    }

    public void remove(PersistentDataHolder holder, String key) {
        Objects.requireNonNull(holder, "holder");
        holder.getPersistentDataContainer().remove(key(key));
    }

    public void setString(PersistentDataHolder holder, String key, String value) {
        set(holder, key, PersistentDataType.STRING, value);
    }

    public Optional<String> getString(PersistentDataHolder holder, String key) {
        return get(holder, key, PersistentDataType.STRING);
    }

    public void setInt(PersistentDataHolder holder, String key, int value) {
        set(holder, key, PersistentDataType.INTEGER, value);
    }

    public Optional<Integer> getInt(PersistentDataHolder holder, String key) {
        return get(holder, key, PersistentDataType.INTEGER);
    }

    public void setBoolean(PersistentDataHolder holder, String key, boolean value) {
        set(holder, key, PersistentDataType.BOOLEAN, value);
    }

    public Optional<Boolean> getBoolean(PersistentDataHolder holder, String key) {
        return get(holder, key, PersistentDataType.BOOLEAN);
    }

    public void setUuid(PersistentDataHolder holder, String key, UUID value) {
        Objects.requireNonNull(value, "value");
        setString(holder, key, value.toString());
    }

    public Optional<UUID> getUuid(PersistentDataHolder holder, String key) {
        return getString(holder, key).flatMap(PdcUtil::parseUuid);
    }

    private Optional<UUID> parseUuid(String raw) {
        try {
            return Optional.of(UUID.fromString(raw));
        } catch (IllegalArgumentException e) {
            return Optional.empty();
        }
    }
}