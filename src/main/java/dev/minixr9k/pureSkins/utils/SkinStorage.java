package dev.minixr9k.pureSkins.utils;

import com.destroystokyo.paper.profile.ProfileProperty;
import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import dev.minixr9k.pureSkins.PureSkins;
import org.bukkit.Bukkit;

import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class SkinStorage {

    private final PureSkins plugin;
    private final File file;
    private final Gson gson = new Gson();
    private final Map<UUID, Collection<ProfileProperty>> playerSkins = new ConcurrentHashMap<>();

    private boolean successfullyLoaded = false;

    public SkinStorage(PureSkins plugin) {
        this.plugin = plugin;
        this.file = new File(plugin.getDataFolder(), "player_skins.json");

        if (!plugin.getDataFolder().exists()) {
            plugin.getDataFolder().mkdirs();
        }

        loadSkins();
    }

    public synchronized void saveSkins() {
        if (!successfullyLoaded && file.exists()) {
            plugin.getLogger().warning("Сохранение отменено! База данных скинов не была успешно загружена при старте.");
            return;
        }

        JsonObject json = new JsonObject();
        for (Map.Entry<UUID, Collection<ProfileProperty>> entry : playerSkins.entrySet()) {
            if (entry.getValue() == null || entry.getValue().isEmpty()) continue;

            ProfileProperty prop = entry.getValue().iterator().next();
            JsonObject propJson = new JsonObject();
            propJson.addProperty("value", prop.getValue());
            propJson.addProperty("signature", prop.getSignature());

            json.add(entry.getKey().toString(), propJson);
        }

        File tempFile = new File(file.getParentFile(), "player_skins.json.tmp");
        try (FileWriter writer = new FileWriter(tempFile)) {
            gson.toJson(json, writer);

            if (file.exists() && !file.delete()) {
                throw new IOException("Не удалось удалить старый файл скинов для замены");
            }
            if (!tempFile.renameTo(file)) {
                throw new IOException("Не удалось переименовать временный файл скинов");
            }
        } catch (IOException e) {
            plugin.getLogger().severe("Критическая ошибка при сохранении скинов: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void loadSkins() {
        if (!file.exists()) {
            successfullyLoaded = true;
            return;
        }

        try (FileReader reader = new FileReader(file)) {
            JsonObject json = JsonParser.parseReader(reader).getAsJsonObject();
            if (json == null) {
                successfullyLoaded = true;
                return;
            }

            for (String jsonUUID : json.keySet()) {
                UUID uuid = UUID.fromString(jsonUUID);
                JsonObject property = json.getAsJsonObject(jsonUUID);

                if (property.has("value") && property.has("signature")) {
                    String skin = property.get("value").getAsString();
                    String cape = property.get("signature").getAsString();
                    playerSkins.put(uuid, List.of(new ProfileProperty("textures", skin, cape)));
                }
            }
            successfullyLoaded = true;
            plugin.getLogger().info("Успешно загружено скинов: " + playerSkins.size());
        } catch (Exception e) {
            plugin.getLogger().severe("НЕ УДАЛОСЬ ПРОЧЕСТЬ ФАЙЛ СКИНОВ! Файл поврежден или заблокирован.");
            e.printStackTrace();
            successfullyLoaded = false;
        }
    }

    public Collection<ProfileProperty> getSkin(UUID uuid) {
        return playerSkins.get(uuid);
    }

    public void saveSkin(UUID uuid, Collection<ProfileProperty> properties) {
        playerSkins.put(uuid, properties);
        Bukkit.getScheduler().runTaskAsynchronously(plugin, this::saveSkins);
    }
}