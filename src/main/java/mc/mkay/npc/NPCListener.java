package mc.mkay.npc;

import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.entity.Zombie;

public class NPCListener implements Listener {

    private final NPCPlugin plugin;

    public NPCListener(NPCPlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onNPCDeath(EntityDeathEvent event) {
        if (!(event.getEntity() instanceof Zombie zombie)) return;
        if (!plugin.getManager().isNPC(zombie.getUniqueId())) return;

        // Clear all drops
        event.getDrops().clear();
        event.setDroppedExp(0);

        // Handle respawn logic
        plugin.getManager().handleDeath(zombie.getUniqueId());
    }
}
