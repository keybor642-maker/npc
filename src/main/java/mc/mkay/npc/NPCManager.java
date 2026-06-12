package mc.mkay.npc;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.entity.*;
import org.bukkit.inventory.EntityEquipment;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

import java.util.*;

public class NPCManager {

    private static final String[] NAMES = {
        // Edgy/SMP
        "Voidex", "Krylix", "Phantom", "Ashren", "Nullix",
        "Duskare", "Wraith", "Cipher", "Revenix", "Malcor",
        "Spectre", "Gravix", "Nexion", "Vendrix", "Oblyx",
        // Normal player
        "xXDarkXx", "NotABot", "Skyveil", "Crownz", "Frostveil",
        "Inkara", "Zephon", "Lunaris", "Stormvex", "Crypton",
        // Fun ones
        "FartyMarty24", "PotatoKing99", "BreadEnjoyer", "NoodleArms",
        "CoolDude2007", "GamerSock", "CheeseWizard", "SnaccAttacc",
        "TurboNerd420", "BigBrainMoment", "NotAHacker", "WhoAsked",
        "SleepyBoi", "YeetMaster", "SweatyTryhard", "NoobSlayer69",
        "PvPLegend", "LaggingRn", "BadWifi", "ActuallyGood"
    };

    private final NPCPlugin plugin;
    private final Map<UUID, NPCData> npcs = new HashMap<>();
    private final Random random = new Random();

    public NPCManager(NPCPlugin plugin) {
        this.plugin = plugin;
    }

    public void spawnNPCs(Location loc, NPCTier tier, int amount, String visibilityMode) {
        List<String> usedNames = new ArrayList<>();

        for (int i = 0; i < amount; i++) {
            // Pick unique name
            String name;
            do {
                name = NAMES[random.nextInt(NAMES.length)];
            } while (usedNames.contains(name) && usedNames.size() < NAMES.length);
            usedNames.add(name);

            // Determine visibility
            boolean invisible;
            if (visibilityMode.equalsIgnoreCase("invis")) {
                invisible = true;
            } else if (visibilityMode.equalsIgnoreCase("visible")) {
                invisible = false;
            } else {
                // random mix
                invisible = random.nextBoolean();
            }

            int lives = tier.randomLives();

            // Spawn zombie as NPC base
            Zombie zombie = (Zombie) loc.getWorld().spawnEntity(
                loc.clone().add(random.nextDouble() * 2 - 1, 0, random.nextDouble() * 2 - 1),
                EntityType.ZOMBIE
            );

            zombie.setCustomName(name);
            zombie.setCustomNameVisible(false); // We handle display via component
            zombie.setBaby(false);
            zombie.setAdult();
            zombie.setShouldBurnInDay(false);
            zombie.setRemoveWhenFarAway(false);
            zombie.setAware(true);

            // Equipment
            EntityEquipment eq = zombie.getEquipment();
            ItemStack[] armor = tier.getArmor();
            eq.setBoots(armor[0]);
            eq.setLeggings(armor[1]);
            eq.setChestplate(armor[2]);
            eq.setHelmet(armor[3]);
            eq.setItemInMainHand(tier.getWeapon());

            // No drops
            eq.setBootsDropChance(0);
            eq.setLeggingsDropChance(0);
            eq.setChestplateDropChance(0);
            eq.setHelmetDropChance(0);
            eq.setItemInMainHandDropChance(0);

            // Invisible
            if (invisible) {
                zombie.addPotionEffect(new PotionEffect(PotionEffectType.INVISIBILITY, Integer.MAX_VALUE, 0, false, false));
            }

            // Custom display name with lives
            updateDisplayName(zombie, name, lives);

            NPCData data = new NPCData(zombie.getUniqueId(), name, lives, tier, invisible);
            npcs.put(zombie.getUniqueId(), data);
        }
    }

    public void handleDeath(UUID entityId) {
        NPCData data = npcs.get(entityId);
        if (data == null) return;

        data.removeLife();

        if (data.isDead()) {
            npcs.remove(entityId);
            return;
        }

        // Respawn with remaining lives after 3 seconds
        int remainingLives = data.getLives();
        NPCTier tier = data.getTier();
        String name = data.getName();
        boolean invisible = data.isInvisible();

        // Find a location near original death point — spawn at world spawn for simplicity
        // In production you'd store the spawn location
        org.bukkit.World world = Bukkit.getWorlds().get(0);
        Location spawnLoc = world.getSpawnLocation();

        npcs.remove(entityId);

        plugin.getServer().getScheduler().runTaskLater(plugin, () -> {
            Zombie zombie = (Zombie) spawnLoc.getWorld().spawnEntity(spawnLoc, EntityType.ZOMBIE);
            zombie.setBaby(false);
            zombie.setAdult();
            zombie.setShouldBurnInDay(false);
            zombie.setRemoveWhenFarAway(false);
            zombie.setAware(true);

            EntityEquipment eq = zombie.getEquipment();
            org.bukkit.inventory.ItemStack[] armor = tier.getArmor();
            eq.setBoots(armor[0]);
            eq.setLeggings(armor[1]);
            eq.setChestplate(armor[2]);
            eq.setHelmet(armor[3]);
            eq.setItemInMainHand(tier.getWeapon());
            eq.setBootsDropChance(0);
            eq.setLeggingsDropChance(0);
            eq.setChestplateDropChance(0);
            eq.setHelmetDropChance(0);
            eq.setItemInMainHandDropChance(0);

            if (invisible) {
                zombie.addPotionEffect(new PotionEffect(PotionEffectType.INVISIBILITY, Integer.MAX_VALUE, 0, false, false));
            }

            updateDisplayName(zombie, name, remainingLives);

            NPCData newData = new NPCData(zombie.getUniqueId(), name, remainingLives, tier, invisible);
            npcs.put(zombie.getUniqueId(), newData);
        }, 60L); // 3 second respawn
    }

    public void tickAll() {
        for (Map.Entry<UUID, NPCData> entry : new HashMap<>(npcs).entrySet()) {
            Entity entity = Bukkit.getEntity(entry.getKey());
            if (entity instanceof Zombie zombie && zombie.isValid()) {
                updateDisplayName(zombie, entry.getValue().getName(), entry.getValue().getLives());
            }
        }
    }

    private void updateDisplayName(Zombie zombie, String name, int lives) {
        NamedTextColor color;
        if (lives >= 4) color = NamedTextColor.GREEN;
        else if (lives == 3) color = NamedTextColor.GREEN;
        else if (lives == 2) color = NamedTextColor.YELLOW;
        else if (lives == 1) color = NamedTextColor.RED;
        else color = NamedTextColor.DARK_RED;

        Component displayName = Component.text(name, NamedTextColor.WHITE)
            .decoration(TextDecoration.ITALIC, false)
            .append(Component.text(" [", NamedTextColor.DARK_GRAY).decoration(TextDecoration.ITALIC, false))
            .append(Component.text(String.valueOf(lives), color)
                .decoration(TextDecoration.BOLD, true)
                .decoration(TextDecoration.ITALIC, false))
            .append(Component.text("]", NamedTextColor.DARK_GRAY).decoration(TextDecoration.ITALIC, false));

        zombie.customName(displayName);
        zombie.setCustomNameVisible(true);
    }

    public boolean isNPC(UUID id) { return npcs.containsKey(id); }
    public NPCData getData(UUID id) { return npcs.get(id); }

    public void despawnAll() {
        for (UUID id : npcs.keySet()) {
            Entity e = Bukkit.getEntity(id);
            if (e != null) e.remove();
        }
        npcs.clear();
    }

    public int getCount() { return npcs.size(); }
}
