package dev.mikzyy.atlas.item;

import com.destroystokyo.paper.profile.PlayerProfile;
import com.destroystokyo.paper.profile.ProfileProperty;
import io.papermc.paper.datacomponent.DataComponentTypes;
import io.papermc.paper.datacomponent.item.ResolvableProfile;
import lombok.experimental.UtilityClass;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.OfflinePlayer;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;

import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.regex.Pattern;

@UtilityClass
public class SkullUtil {

    private static final String TEXTURE_URL_PREFIX = "http://textures.minecraft.net/texture/";
    private static final Pattern TEXTURE_HASH_PATTERN = Pattern.compile("^[a-fA-F0-9]{58,64}$");
    private static final Map<String, ResolvableProfile> PROFILE_CACHE = new ConcurrentHashMap<>();

    public @NotNull ItemStack of(@NotNull String texture) {
        Objects.requireNonNull(texture, "texture");
        String base64 = resolveBase64(texture.trim());

        ResolvableProfile profile = PROFILE_CACHE.computeIfAbsent(base64, encoded -> {
            UUID id = UUID.nameUUIDFromBytes(encoded.getBytes(StandardCharsets.UTF_8));
            PlayerProfile raw = Bukkit.createProfile(id, "");
            raw.setProperty(new ProfileProperty("textures", encoded));
            return ResolvableProfile.resolvableProfile(raw);
        });

        return of(profile);
    }

    public @NotNull ItemStack of(@NotNull UUID uuid) {
        Objects.requireNonNull(uuid, "uuid");
        return of(Bukkit.createProfile(uuid));
    }

    public @NotNull ItemStack of(@NotNull OfflinePlayer player) {
        Objects.requireNonNull(player, "player");
        return of(player.getPlayerProfile());
    }

    public @NotNull ItemStack ofName(@NotNull String playerName) {
        Objects.requireNonNull(playerName, "playerName");
        return of(Bukkit.createProfile(playerName));
    }

    public @NotNull ItemStack of(@NotNull PlayerProfile profile) {
        Objects.requireNonNull(profile, "profile");
        return of(ResolvableProfile.resolvableProfile(profile));
    }

    public @NotNull ItemStack of(@NotNull ResolvableProfile profile) {
        Objects.requireNonNull(profile, "profile");
        ItemStack head = ItemStack.of(Material.PLAYER_HEAD);
        head.setData(DataComponentTypes.PROFILE, profile);
        return head;
    }

    private String resolveBase64(String input) {
        if (input.isEmpty()) {
            throw new IllegalArgumentException("Texture input cannot be empty");
        }

        if (input.startsWith("http://") || input.startsWith("https://")) {
            return encodeUrl(input);
        }

        if (TEXTURE_HASH_PATTERN.matcher(input).matches()) {
            return encodeUrl(TEXTURE_URL_PREFIX + input.toLowerCase(Locale.ROOT));
        }

        try {
            Base64.getDecoder().decode(input);
            return input;
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Invalid texture format (expected URL, texture hash, or Base64): " + input, e);
        }
    }

    private String encodeUrl(String url) {
        String escapedUrl = url.replace("\\", "\\\\").replace("\"", "\\\"");
        String jsonPayload = "{\"textures\":{\"SKIN\":{\"url\":\"" + escapedUrl + "\"}}}";
        return Base64.getEncoder().encodeToString(jsonPayload.getBytes(StandardCharsets.UTF_8));
    }
}
