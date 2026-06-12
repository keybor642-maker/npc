package mc.mkay.npc;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class NPCCommand implements CommandExecutor {

    private final NPCPlugin plugin;

    public NPCCommand(NPCPlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!sender.isOp()) {
            sender.sendMessage(Component.text("No permission.", NamedTextColor.RED));
            return true;
        }

        String cmd = command.getName().toLowerCase();

        if (cmd.equals("clearnpcs")) {
            plugin.getManager().despawnAll();
            sender.sendMessage(Component.text("All NPCs cleared.", NamedTextColor.GREEN));
            return true;
        }

        // /spawnnpc <tier> <amount> [visible|invis|random]
        // tier: iron, diamond, prot2, prot3, prot4
        // amount: 1-50
        // visibility: visible (default), invis, random

        if (!(sender instanceof Player player)) {
            sender.sendMessage("Only players can spawn NPCs.");
            return true;
        }

        if (args.length < 2) {
            player.sendMessage(Component.text("Usage: /spawnnpc <iron|diamond|prot2|prot3|prot4> <amount> [visible|invis|random]", NamedTextColor.RED));
            return true;
        }

        NPCTier tier = NPCTier.fromString(args[0]);
        if (tier == null) {
            player.sendMessage(Component.text("Invalid tier! Use: iron, diamond, prot2, prot3, prot4", NamedTextColor.RED));
            return true;
        }

        int amount;
        try {
            amount = Integer.parseInt(args[1]);
            if (amount < 1 || amount > 50) throw new NumberFormatException();
        } catch (NumberFormatException e) {
            player.sendMessage(Component.text("Amount must be between 1 and 50.", NamedTextColor.RED));
            return true;
        }

        String visibility = args.length >= 3 ? args[2] : "visible";
        if (!visibility.equalsIgnoreCase("visible") && !visibility.equalsIgnoreCase("invis") && !visibility.equalsIgnoreCase("random")) {
            player.sendMessage(Component.text("Visibility must be: visible, invis, or random", NamedTextColor.RED));
            return true;
        }

        plugin.getManager().spawnNPCs(player.getLocation(), tier, amount, visibility);
        player.sendMessage(Component.text("Spawned " + amount + " " + tier.getId() + " NPCs (" + visibility + ")", NamedTextColor.GREEN));
        return true;
    }
}
