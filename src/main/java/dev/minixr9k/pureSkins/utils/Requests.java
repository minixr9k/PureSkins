package dev.minixr9k.pureSkins.utils;

import com.destroystokyo.paper.profile.ProfileProperty;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.Collection;
import java.util.List;

public class Requests {

    private final String PROFILE_URL = "https://api.mojang.com/users/profiles/minecraft/";
    private final String SKIN_URL = "https://sessionserver.mojang.com/session/minecraft/profile/%s?unsigned=false";

    public Collection<ProfileProperty> getSkin(String username) {
        String profile = makeRequest(PROFILE_URL + username);
        if (profile == null || profile.isEmpty()) {
            return null;
        }
        JsonObject jsonProfile = JsonParser.parseString(profile).getAsJsonObject();
        if (!jsonProfile.has("id")) {
            return null;
        }
        String uuid = jsonProfile.get("id").getAsString();

        String fetchedSkin = makeRequest(SKIN_URL.formatted(uuid));
        JsonObject jsonSkin = JsonParser.parseString(fetchedSkin).getAsJsonObject().get("properties").getAsJsonArray().get(0).getAsJsonObject();
        String skin = jsonSkin.get("value").getAsString();
        String cape = jsonSkin.get("signature").getAsString();

        return List.of(new ProfileProperty("textures", skin, cape));
    }

    public String makeRequest(String url) {
        try {
            HttpClient httpClient = HttpClient.newBuilder().build();
            HttpRequest request = HttpRequest.newBuilder().uri(URI.create(url)).build();
            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            return response.body();
        } catch (IOException | InterruptedException e) {
            return null;
        }
    }

}
