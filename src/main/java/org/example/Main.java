package org.example;

import org.bukkit.plugin.java.JavaPlugin;

public class Main extends JavaPlugin {

    @Override
    public void onEnable() {
        HomeCommandExecutor executor = new HomeCommandExecutor(this);
        getCommand("home").setExecutor(executor);
        getCommand("sethome").setExecutor(executor);
        getCommand("delhome").setExecutor(executor);
        getCommand("homelist").setExecutor(executor);

        getLogger().info("HomeSystem wurde aktiviert!");
    }
}