package dev.minixr9k.pureSkins.events;

import com.destroystokyo.paper.profile.PlayerProfile;
import com.destroystokyo.paper.profile.ProfileProperty;
import dev.minixr9k.pureSkins.PureSkins;
import dev.minixr9k.pureSkins.utils.Requests;
import dev.minixr9k.pureSkins.utils.SkinStorage;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;

import java.util.Collection;

public class JoinSetSkin implements Listener {

    private final PureSkins plugin;
    private final Requests requests;
    private final SkinStorage storage;

    public JoinSetSkin(PureSkins plugin, Requests requests, SkinStorage storage) {
        this.plugin = plugin;
        this.requests = requests;
        this.storage = storage;

        Bukkit.getPluginManager().registerEvents(this, plugin);
    }

    @EventHandler
    private void onPlayerJoin(PlayerJoinEvent e) {
        Player player = e.getPlayer();

        Bukkit.getScheduler().runTaskAsynchronously(plugin, () -> {

            Collection<ProfileProperty> skin = storage.getSkin(player.getUniqueId());

            if (skin == null || skin.isEmpty()) {
                skin = requests.getSkin(player.getName());
                if (skin != null && !skin.isEmpty()) {
                    storage.saveSkin(player.getUniqueId(), skin);
                }
                else {
                    String defaultSkin = plugin.getConfig().getString("default-skin", "-");
                    if (!defaultSkin.equals("-")) {
                        skin = requests.getSkin(defaultSkin);
                        if (skin != null && !skin.isEmpty()) {
                            storage.saveSkin(player.getUniqueId(), skin);
                        }
                    }
                }
            }

            if (skin != null && !skin.isEmpty()) {
                final Collection<ProfileProperty> finalSkin = skin;

                Bukkit.getScheduler().runTask(plugin, () -> {
                    if (!player.isOnline()) return;

                    PlayerProfile playerProfile = player.getPlayerProfile();
                    playerProfile.setProperties(finalSkin);
                    player.setPlayerProfile(playerProfile);
                });
            }
        });
    }
}