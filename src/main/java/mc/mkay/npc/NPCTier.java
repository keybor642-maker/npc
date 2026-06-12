package mc.mkay.npc;

import org.bukkit.Material;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.Random;

public enum NPCTier {

    IRON("iron", 1, 2),
    DIAMOND("diamond", 2, 3),
    PROT2("prot2", 3, 4),
    PROT3("prot3", 4, 5),
    PROT4("prot4", 5, 7);

    private final String id;
    private final int minLives;
    private final int maxLives;

    NPCTier(String id, int minLives, int maxLives) {
        this.id = id;
        this.minLives = minLives;
        this.maxLives = maxLives;
    }

    public String getId() { return id; }

    public int randomLives() {
        return new Random().nextInt(maxLives - minLives + 1) + minLives;
    }

    public ItemStack[] getArmor() {
        switch (this) {
            case IRON -> {
                return new ItemStack[]{
                    new ItemStack(Material.IRON_BOOTS),
                    new ItemStack(Material.IRON_LEGGINGS),
                    new ItemStack(Material.IRON_CHESTPLATE),
                    new ItemStack(Material.IRON_HELMET)
                };
            }
            case DIAMOND -> {
                return new ItemStack[]{
                    new ItemStack(Material.DIAMOND_BOOTS),
                    new ItemStack(Material.DIAMOND_LEGGINGS),
                    new ItemStack(Material.DIAMOND_CHESTPLATE),
                    new ItemStack(Material.DIAMOND_HELMET)
                };
            }
            case PROT2 -> {
                return enchantArmor(new ItemStack[]{
                    new ItemStack(Material.DIAMOND_BOOTS),
                    new ItemStack(Material.DIAMOND_LEGGINGS),
                    new ItemStack(Material.DIAMOND_CHESTPLATE),
                    new ItemStack(Material.DIAMOND_HELMET)
                }, 2);
            }
            case PROT3 -> {
                return enchantArmor(new ItemStack[]{
                    new ItemStack(Material.DIAMOND_BOOTS),
                    new ItemStack(Material.DIAMOND_LEGGINGS),
                    new ItemStack(Material.DIAMOND_CHESTPLATE),
                    new ItemStack(Material.DIAMOND_HELMET)
                }, 3);
            }
            case PROT4 -> {
                return enchantArmor(new ItemStack[]{
                    new ItemStack(Material.DIAMOND_BOOTS),
                    new ItemStack(Material.DIAMOND_LEGGINGS),
                    new ItemStack(Material.DIAMOND_CHESTPLATE),
                    new ItemStack(Material.DIAMOND_HELMET)
                }, 4);
            }
            default -> { return new ItemStack[4]; }
        }
    }

    public ItemStack getWeapon() {
        switch (this) {
            case IRON -> { return new ItemStack(Material.IRON_SWORD); }
            case DIAMOND, PROT2 -> { return new ItemStack(Material.DIAMOND_SWORD); }
            case PROT3 -> {
                ItemStack sword = new ItemStack(Material.DIAMOND_SWORD);
                sword.addUnsafeEnchantment(Enchantment.SHARPNESS, 2);
                return sword;
            }
            case PROT4 -> {
                ItemStack sword = new ItemStack(Material.DIAMOND_SWORD);
                sword.addUnsafeEnchantment(Enchantment.SHARPNESS, 4);
                sword.addUnsafeEnchantment(Enchantment.FIRE_ASPECT, 1);
                return sword;
            }
            default -> { return new ItemStack(Material.IRON_SWORD); }
        }
    }

    private ItemStack[] enchantArmor(ItemStack[] armor, int level) {
        for (ItemStack piece : armor) {
            if (piece != null) {
                piece.addUnsafeEnchantment(Enchantment.PROTECTION, level);
            }
        }
        return armor;
    }

    public static NPCTier fromString(String s) {
        for (NPCTier t : values()) {
            if (t.id.equalsIgnoreCase(s)) return t;
        }
        return null;
    }
}
