package dev.minixr9k.pureSkins;

import dev.minixr9k.pureSkins.commands.SkinCommand;
import dev.minixr9k.pureSkins.events.JoinSetSkin;
import dev.minixr9k.pureSkins.utils.Requests;
import dev.minixr9k.pureSkins.utils.SkinStorage;
import org.bukkit.plugin.java.JavaPlugin;

public final class PureSkins extends JavaPlugin {

    private SkinStorage skinStorage;

    @Override
    public void onEnable() {

        saveDefaultConfig();

        Requests requests = new Requests();
        skinStorage = new SkinStorage(this);
        getCommand("skin").setExecutor(new SkinCommand(this, requests, skinStorage));

        new JoinSetSkin(this, requests, skinStorage);
    }

    @Override
    public void onDisable() {
        if (skinStorage != null) {
            skinStorage.saveSkins();
        }
    }
}
