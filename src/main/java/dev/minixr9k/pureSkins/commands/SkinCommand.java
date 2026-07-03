package dev.minixr9k.pureSkins.commands;

import com.destroystokyo.paper.profile.PlayerProfile;
import com.destroystokyo.paper.profile.ProfileProperty;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import dev.minixr9k.pureSkins.PureSkins;
import dev.minixr9k.pureSkins.utils.Requests;
import dev.minixr9k.pureSkins.utils.SkinStorage;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.util.Collection;
import java.util.List;
import java.util.regex.Pattern;

public class SkinCommand implements CommandExecutor {

    private PureSkins plugin;
    private Requests requests;
    private SkinStorage storage;

    private String color = "§x§3§4§9§8§d§b";
    private static final Pattern USERNAME_FORMAT = Pattern.compile("^[a-zA-Z0-9_]{3,16}$");

    public SkinCommand(PureSkins plugin, Requests requests, SkinStorage storage) {
        this.plugin = plugin;
        this.requests = requests;
        this.storage = storage;
    }

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String[] args) {

        if (!(sender instanceof Player player)) {
            sender.sendMessage("Эта команда только для игроков!");
            return true;
        }

        if (!player.hasPermission("pureskins.skin")) {
            player.sendMessage("{color}◆ §fНедостаточно разрешений!".replace("{color}", color));
            return true;
        }

        if (args.length != 1) {
            player.sendMessage("{color}◆ §fИспользование: §7/skin <ник>".replace("{color}", color));
            return true;
        }

        String username = args[0];

        if (username.length() < 3 || username.length() > 16) {
            player.sendMessage("{color}◆ §fВаш ник слишком короткий либо слишком длинный!".replace("{color}", color));
            return true;
        }

        if (!isMinecraftUsername(username)) {
            player.sendMessage("{color}◆ §fВведеный ник не соответствует стандартам майнкрафта!".replace("{color}", color));
            return true;
        }

        Bukkit.getScheduler().runTaskAsynchronously(plugin, () -> {
            Collection<ProfileProperty> skin = requests.getSkin(username);

            // Возвращаемся в основной поток для работы с Bukkit API
            Bukkit.getScheduler().runTask(plugin, () -> {
                if (!player.isOnline()) return;

                if (skin == null) {
                    player.sendMessage("{color}◆ §fСкин игрока {color}{username} §fне найден! (или у mojang перегружен API)"
                            .replace("{color}", color).replace("{username}", username));
                    return;
                }

                PlayerProfile playerProfile = player.getPlayerProfile();
                playerProfile.setProperties(skin);
                player.setPlayerProfile(playerProfile);

                storage.saveSkin(player.getUniqueId(), skin);

                player.sendMessage("{color}◆ §fСкин успешно изменен на {color}{username}!"
                        .replace("{color}", color).replace("{username}", username));
            });
        });


        return true;
    }

    private boolean isMinecraftUsername(String username) {
        if (username == null)
            return false;

        return USERNAME_FORMAT.matcher(username).matches();
    }
}
