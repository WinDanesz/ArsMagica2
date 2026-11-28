package am2.common.entity.ai;

import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.nbt.NBTTagString;
import org.junit.jupiter.api.Test;

import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;

/** Which tricks a mage learns, how they are saved, and how cooldowns gate them. */
public class MageTrickBookTest {

    @Test
    void tierDecidesHowManyTricksAreKnown() {
        assertEquals(1, MageTrickBook.trickCountForTier(-1)); // disarmed Dark Mage
        assertEquals(1, MageTrickBook.trickCountForTier(0));
        assertEquals(2, MageTrickBook.trickCountForTier(1));
        assertEquals(3, MageTrickBook.trickCountForTier(2));
        assertEquals(3, MageTrickBook.trickCountForTier(7));
    }

    @Test
    void rolledTricksAreDistinctFromTheRightFactionAndInPriorityOrder() {
        for (MageTrick.Faction faction : MageTrick.Faction.values()) {
            for (int seed = 0; seed < 200; seed++) {
                MageTrickBook book = new MageTrickBook(faction);
                assertFalse(book.isRolled());
                book.roll(2, new Random(seed));
                List<MageTrick> known = book.getKnown();
                assertTrue(book.isRolled());
                assertEquals(3, known.size());
                assertEquals(3, new HashSet<>(known).size(), "duplicate trick");
                for (int i = 0; i < known.size(); i++) {
                    assertEquals(faction, known.get(i).getFaction());
                    if (i > 0) assertTrue(known.get(i - 1).ordinal() < known.get(i).ordinal(), "not in priority order");
                }
            }
        }
    }

    @Test
    void everyTrickCanBeRolled() {
        HashSet<MageTrick> seen = new HashSet<>();
        for (MageTrick.Faction faction : MageTrick.Faction.values()) {
            for (int seed = 0; seed < 500; seed++) {
                MageTrickBook book = new MageTrickBook(faction);
                book.roll(0, new Random(seed));
                seen.addAll(book.getKnown());
            }
        }
        assertEquals(MageTrick.values().length, seen.size());
    }

    @Test
    void tricksSurviveSaving() {
        MageTrickBook book = new MageTrickBook(MageTrick.Faction.DARK);
        book.roll(1, new Random(42));
        NBTTagCompound tag = new NBTTagCompound();
        book.writeToNBT(tag);

        MageTrickBook loaded = new MageTrickBook(MageTrick.Faction.DARK);
        loaded.readFromNBT(tag);
        assertTrue(loaded.isRolled());
        assertEquals(book.getKnown(), loaded.getKnown());
    }

    @Test
    void unrolledBookWritesNothingAndOldSavesRollLater() {
        NBTTagCompound tag = new NBTTagCompound();
        new MageTrickBook(MageTrick.Faction.LIGHT).writeToNBT(tag);
        assertFalse(tag.hasKey(MageTrickBook.NBT_KEY));

        MageTrickBook loaded = new MageTrickBook(MageTrick.Faction.LIGHT);
        loaded.readFromNBT(tag);
        assertFalse(loaded.isRolled());
    }

    @Test
    void unknownAndOtherFactionTricksAreDroppedOnLoad() {
        NBTTagList list = new NBTTagList();
        list.appendTag(new NBTTagString("MEND"));
        list.appendTag(new NBTTagString("SHADOWSTEP")); // a Dark Mage trick
        list.appendTag(new NBTTagString("NOT_A_TRICK"));
        list.appendTag(new NBTTagString("MEND"));
        NBTTagCompound tag = new NBTTagCompound();
        tag.setTag(MageTrickBook.NBT_KEY, list);

        MageTrickBook loaded = new MageTrickBook(MageTrick.Faction.LIGHT);
        loaded.readFromNBT(tag);
        assertEquals(Collections.singletonList(MageTrick.MEND), loaded.getKnown());
    }

    @Test
    void cooldownsGateEachTrickAndAllTricks() {
        MageTrickBook book = new MageTrickBook(MageTrick.Faction.LIGHT);
        long now = 1000;
        assertTrue(book.isReady(MageTrick.MEND, now));
        assertTrue(book.isGlobalReady(now));

        book.markUsed(MageTrick.MEND, now);
        assertFalse(book.isGlobalReady(now + MageTrickBook.GLOBAL_COOLDOWN_TICKS - 1));
        assertTrue(book.isGlobalReady(now + MageTrickBook.GLOBAL_COOLDOWN_TICKS));
        assertTrue(book.isReady(MageTrick.WARD, now), "other tricks keep their own cooldown");
        assertFalse(book.isReady(MageTrick.MEND, now + MageTrick.MEND.getCooldownTicks() - 1));
        assertTrue(book.isReady(MageTrick.MEND, now + MageTrick.MEND.getCooldownTicks()));
    }
}
