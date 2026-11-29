package am2.common.entity;

import net.minecraft.entity.Entity;
import net.minecraft.world.World;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Map;
import java.util.Set;

/**
 * The projectiles of one Barrage volley, which share a volley id. Remembers which creatures the volley has already hit,
 * so each is hit only once, and (server side) which creature each Homing projectile is chasing, so they spread out.
 * <p>
 * Server and client keep separate tables, each only touched from its own thread. Entries are dropped once they are
 * older than any projectile can live.
 */
public final class ProjectileVolley {

    private static final Map<Integer, ProjectileVolley> SERVER = new HashMap<>();
    private static final Map<Integer, ProjectileVolley> CLIENT = new HashMap<>();
    /** Projectiles die after 200 ticks; keep a margin for chunks that pause them. */
    private static final long MAX_AGE = 600;
    private static int nextId = 1;

    private final long created;
    private final Set<Integer> hit = new HashSet<>();
    private final Map<Integer, Integer> chasing = new HashMap<>();

    private ProjectileVolley(long created) {
        this.created = created;
    }

    /** Server side: a fresh volley id, never 0. */
    public static int newId() {
        int id = nextId++;
        if (nextId <= 0) nextId = 1;
        return id;
    }

    /** The volley with this id on the world's side, created on first use. Null for id 0 (no volley). */
    static ProjectileVolley get(World world, int id) {
        if (id == 0) return null;
        Map<Integer, ProjectileVolley> table = world.isRemote ? CLIENT : SERVER;
        long now = world.getTotalWorldTime();
        if (table.size() > 32) {
            for (Iterator<ProjectileVolley> it = table.values().iterator(); it.hasNext(); ) {
                long age = now - it.next().created;
                if (age > MAX_AGE || age < 0) it.remove();
            }
        }
        return table.computeIfAbsent(id, k -> new ProjectileVolley(now));
    }

    /** Marks the creature as hit by this volley. False if the volley already hit it. */
    boolean claimHit(Entity entity) {
        return hit.add(entity.getEntityId());
    }

    boolean wasHit(Entity entity) {
        return hit.contains(entity.getEntityId());
    }

    /** Records which creature a projectile is chasing (-1 for none). */
    void setChasing(Entity projectile, int targetId) {
        if (targetId < 0) chasing.remove(projectile.getEntityId());
        else chasing.put(projectile.getEntityId(), targetId);
    }

    /** Whether a live projectile of this volley other than {@code projectile} is chasing {@code target}. */
    boolean chasedByOther(EntitySpellProjectile projectile, Entity target) {
        for (Map.Entry<Integer, Integer> e : chasing.entrySet()) {
            if (e.getValue() != target.getEntityId() || e.getKey() == projectile.getEntityId()) continue;
            Entity other = projectile.world.getEntityByID(e.getKey());
            if (other != null && other.isEntityAlive()) return true;
        }
        return false;
    }
}
