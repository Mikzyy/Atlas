package dev.mikzyy.atlas.item;

import com.destroystokyo.paper.profile.PlayerProfile;
import com.destroystokyo.paper.profile.ProfileProperty;
import lombok.experimental.UtilityClass;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.SkullMeta;

import java.util.Base64;
import java.util.UUID;

@UtilityClass
public final class SkullUtil {

    public static ItemStack createCustomHead(String textureString) {
        ItemStack head = new ItemStack(Material.PLAYER_HEAD);
        SkullMeta meta = (SkullMeta) head.getItemMeta();

        if (meta == null) return head;

        String finalBase64 = textureString;
        if (textureString.startsWith("http://") || textureString.startsWith("https://")) {
            String jsonPayload = "{\"textures\":{\"SKIN\":{\"url\":\"" + textureString + "\"}}}";
            finalBase64 = Base64.getEncoder().encodeToString(jsonPayload.getBytes());
        }

        UUID id = UUID.randomUUID();
        PlayerProfile profile = Bukkit.createProfile(id, "CustomHead");

        profile.setProperty(new ProfileProperty("textures", finalBase64));

        meta.setPlayerProfile(profile);
        head.setItemMeta(meta);

        return head;
    }
}
