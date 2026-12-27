package org.example;

import org.bukkit.Location;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.HashSet;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;

public class HomeCommandExecutor implements CommandExecutor {

    private final Main plugin;

    // Spieler, bei denen gerade ein Teleport läuft
    private final Set<UUID> teleporting = new HashSet<>();

    public HomeCommandExecutor(Main plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player)) {
            sender.sendMessage("Only players can use this command!");
            return true;
        }

        Player player = (Player) sender;
        UUID uuid = player.getUniqueId();
        FileConfiguration config = plugin.getConfig();
        String homeName = (args.length > 0) ? args[0].toLowerCase(Locale.ROOT) : "default";
        String cmd = command.getName();

        // Punkte o. Ä. würden die Struktur der config.yml zerstören
        if (!homeName.matches("[a-z0-9_-]{1,16}")) {
            player.sendMessage("§cInvalid name! Use up to 16 letters, numbers, _ or -.");
            return true;
        }

        String path = "homes." + uuid + "." + homeName;

        // --- /sethome <name> ---
        if (cmd.equalsIgnoreCase("sethome")) {
            config.set(path, player.getLocation());
            plugin.saveConfig();
            player.sendMessage("§aHome §e" + homeName + " §ahas been saved here!");
            return true;
        }

        // --- /home <name> ---
        if (cmd.equalsIgnoreCase("home")) {
            if (!config.contains(path)) {
                player.sendMessage("§cYou haven't set a home named §e" + homeName + " §cyet!");
                return true;
            }

            Location loc = config.getLocation(path);
            if (loc == null || loc.getWorld() == null) {
                player.sendMessage("§cThe world of this home is not available.");
                return true;
            }
            if (!teleporting.add(uuid)) {
                player.sendMessage("§cYou are already teleporting.");
                return true;
            }
            Location startLoc = player.getLocation();

            player.sendMessage("§aTeleporting to §e" + homeName + " §ain 5 seconds... §cDon't move!");

            new BukkitRunnable() {
                int seconds = 5;

                @Override
                public void run() {
                    if (!player.isOnline()) {
                        teleporting.remove(uuid);
                        this.cancel();
                        return;
                    }

                    if (!player.getWorld().equals(startLoc.getWorld()) ||
                            player.getLocation().getBlockX() != startLoc.getBlockX() ||
                            player.getLocation().getBlockY() != startLoc.getBlockY() ||
                            player.getLocation().getBlockZ() != startLoc.getBlockZ()) {

                        player.sendMessage("§cTeleport cancelled! You moved.");
                        teleporting.remove(uuid);
                        this.cancel();
                        return;
                    }

                    if (seconds > 0) {
                        player.sendMessage("§eRemaining: " + seconds + " seconds...");
                        seconds--;
                    } else {
                        player.teleport(loc);
                        player.sendMessage("§aWelcome home!");
                        teleporting.remove(uuid);
                        this.cancel();
                    }
                }
            }.runTaskTimer(plugin, 0L, 20L);
            return true;
        }

        // --- /delhome <name> ---
        if (cmd.equalsIgnoreCase("delhome")) {
            if (!config.contains(path)) {
                player.sendMessage("§cHome §e" + homeName + " §cdoes not exist.");
                return true;
            }
            config.set(path, null);
            plugin.saveConfig();
            player.sendMessage("§cHome §e" + homeName + " §chas been deleted.");
            return true;
        }

        // --- /homelist ---
        if (cmd.equalsIgnoreCase("homelist")) {
            ConfigurationSection section = config.getConfigurationSection("homes." + uuid);

            if (section == null || section.getKeys(false).isEmpty()) {
                player.sendMessage("§cYou don't have any saved homes yet.");
                return true;
            }

            String homeList = String.join("§7, §e", section.getKeys(false));
            player.sendMessage("§6Your Homes: §e" + homeList);
            return true;
        }

        return false;
    }
}