package mc.mkay.npc;

import org.bukkit.Bukkit;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.entity.Player;

public class NPCPlugin extends JavaPlugin {

    private static NPCPlugin instance;
    private NPCManager manager;

    @Override
    public void onEnable() {
        instance = this;
        manager = new NPCManager(this);
        getServer().getPluginManager().registerEvents(new NPCListener(this), this);
        getCommand("spawnnpc").setExecutor(new NPCCommand(this));
        getCommand("clearnpcs").setExecutor(new NPCCommand(this));

        // Update nametags every second
        new BukkitRunnable() {
            @Override
            public void run() {
                manager.tickAll();
            }
        }.runTaskTimer(this, 0L, 20L);

        getLogger().info("[NPCPlugin] Combat NPCs enabled.");
    }

    @Override
    public void onDisable() {
        if (manager != null) manager.despawnAll();
        getLogger().info("[NPCPlugin] Combat NPCs disabled.");
    }

    public static NPCPlugin getInstance() { return instance; }
    public NPCManager getManager() { return manager; }
}
