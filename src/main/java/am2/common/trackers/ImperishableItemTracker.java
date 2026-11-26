package am2.common.trackers;

import net.minecraft.entity.item.EntityItem;
import net.minecraft.world.World;
import net.minecraftforge.event.world.WorldEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/**
 * Keeps dropped Imperishable items out of the void. Once one falls below the bottom of the world it stops falling,
 * rises back to {@link #HOVER_Y} and hovers there until someone picks it up. Server side only; the no-gravity flag
 * and the rescued marker are both saved with the entity, so a hovering item stays put across chunk reloads.
 */
public class ImperishableItemTracker {

    public static final ImperishableItemTracker instance = new ImperishableItemTracker();

    /** Height the rescued item rises to and hovers at: just above the bottom of the world. */
    private static final double HOVER_Y = 1.0;
    /** Items spawned deeper than this (dropped by something that died in the void) are moved up before vanilla kills them at y -64. */
    private static final double DEEP_VOID_Y = -32.0;
    private static final String RESCUED_TAG = "AMVoidRescued";

    private final List<EntityItem> tracked = new ArrayList<>();

    private ImperishableItemTracker() {
    }

    public void track(EntityItem item) {
        if (item.world.isRemote)
            return;
        if (item.posY < DEEP_VOID_Y)
            item.setPosition(item.posX, -1.0, item.posZ);
        tracked.add(item);
    }

    /** Drops the unloading world's items right away, so the list never keeps a closed world in memory. */
    @SubscribeEvent
    public void onWorldUnload(WorldEvent.Unload event) {
        World world = event.getWorld();
        tracked.removeIf(item -> item.world == world);
    }

    public void tick() {
        Iterator<EntityItem> it = tracked.iterator();
        while (it.hasNext()) {
            EntityItem item = it.next();
            if (item.isDead || !item.isAddedToWorld()) {
                it.remove();
                continue;
            }

            boolean rescued = item.getEntityData().getBoolean(RESCUED_TAG);
            if (!rescued) {
                if (item.posY >= 0)
                    continue;
                item.getEntityData().setBoolean(RESCUED_TAG, true);
                item.setNoGravity(true);
                item.motionX = 0;
                item.motionZ = 0;
                item.velocityChanged = true;
            }

            if (item.posY < HOVER_Y) {
                // Rise quickly from deep down, slowing as it nears the hover height.
                item.motionY = Math.max(0.05, Math.min(0.6, (HOVER_Y - item.posY) * 0.15));
            } else if (item.motionY != 0) {
                item.motionY = 0;
                item.velocityChanged = true;
            }
            item.motionX = 0;
            item.motionZ = 0;
        }
    }
}
