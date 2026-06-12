package mc.mkay.npc;

import org.bukkit.entity.Zombie;
import java.util.UUID;

public class NPCData {

    private final UUID entityId;
    private final String name;
    private int lives;
    private final NPCTier tier;
    private boolean invisible;

    public NPCData(UUID entityId, String name, int lives, NPCTier tier, boolean invisible) {
        this.entityId = entityId;
        this.name = name;
        this.lives = lives;
        this.tier = tier;
        this.invisible = invisible;
    }

    public UUID getEntityId() { return entityId; }
    public String getName() { return name; }
    public int getLives() { return lives; }
    public NPCTier getTier() { return tier; }
    public boolean isInvisible() { return invisible; }

    public void removeLife() { lives = Math.max(0, lives - 1); }
    public boolean isDead() { return lives <= 0; }
}
