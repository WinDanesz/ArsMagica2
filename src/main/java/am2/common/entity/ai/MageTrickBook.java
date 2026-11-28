package am2.common.entity.ai;

import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.nbt.NBTTagString;
import net.minecraftforge.common.util.Constants;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

/**
 * The tricks one mage knows, and when each can next be used. Tricks are rolled once, the first time the mage
 * ticks without any saved, and are saved with the mage. Cooldowns are not saved.
 */
public class MageTrickBook {

    public static final String NBT_KEY = "am2_tricks";
    /** Minimum gap between any two tricks, so a mage doesn't chain them all in one moment. */
    public static final int GLOBAL_COOLDOWN_TICKS = 60;

    private final MageTrick.Faction faction;
    private final List<MageTrick> known = new ArrayList<>();
    private final Map<MageTrick, Long> readyAt = new EnumMap<>(MageTrick.class);
    private long globalReadyAt;
    private boolean rolled;

    public MageTrickBook(MageTrick.Faction faction) {
        this.faction = faction;
    }

    /** Tricks known at each tier: 1 for a basic mage, 2 for a normal one, 3 for an augmented one. */
    public static int trickCountForTier(int tier) {
        return 1 + Math.max(0, Math.min(2, tier));
    }

    public boolean isRolled() {
        return rolled;
    }

    /** Picks {@link #trickCountForTier} distinct tricks from the faction's pool, kept in priority order. */
    public void roll(int tier, Random rand) {
        List<MageTrick> pool = MageTrick.pool(faction);
        Collections.shuffle(pool, rand);
        known.clear();
        known.addAll(pool.subList(0, Math.min(trickCountForTier(tier), pool.size())));
        known.sort(Comparator.naturalOrder());
        rolled = true;
    }

    public List<MageTrick> getKnown() {
        return Collections.unmodifiableList(known);
    }

    public boolean isGlobalReady(long now) {
        return now >= globalReadyAt;
    }

    public boolean isReady(MageTrick trick, long now) {
        Long at = readyAt.get(trick);
        return at == null || now >= at;
    }

    public void markUsed(MageTrick trick, long now) {
        readyAt.put(trick, now + trick.getCooldownTicks());
        globalReadyAt = now + GLOBAL_COOLDOWN_TICKS;
    }

    public void writeToNBT(NBTTagCompound tag) {
        if (!rolled) return;
        NBTTagList list = new NBTTagList();
        for (MageTrick trick : known) list.appendTag(new NBTTagString(trick.name()));
        tag.setTag(NBT_KEY, list);
    }

    /** Reads saved tricks. Mages saved before tricks existed have none and roll on their next tick. */
    public void readFromNBT(NBTTagCompound tag) {
        if (!tag.hasKey(NBT_KEY, Constants.NBT.TAG_LIST)) return;
        NBTTagList list = tag.getTagList(NBT_KEY, Constants.NBT.TAG_STRING);
        known.clear();
        for (int i = 0; i < list.tagCount(); i++) {
            MageTrick trick = byName(list.getStringTagAt(i));
            if (trick != null && trick.getFaction() == faction && !known.contains(trick)) known.add(trick);
        }
        known.sort(Comparator.naturalOrder());
        rolled = true;
    }

    private static MageTrick byName(String name) {
        for (MageTrick trick : MageTrick.values()) {
            if (trick.name().equals(name)) return trick;
        }
        return null;
    }
}
