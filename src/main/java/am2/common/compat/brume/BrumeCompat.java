package am2.common.compat.brume;

import am2.common.world.BiomeWitchwoodForest;
import net.minecraftforge.fml.common.Loader;
import net.minecraftforge.fml.common.event.FMLInterModComms;

/**
 * Optional Brume integration. Brume is a standalone fog mod that draws the same volumetric mist
 * as AM2's own Witchwood fog, configurable by players. When it is installed, AM2 hands it the
 * Witchwood profile and switches its own fog off, so the mist isn't drawn twice.
 */
public final class BrumeCompat {

    public static final String MODID = "brume";

    private static Boolean loaded;

    private BrumeCompat() {}

    public static boolean isLoaded() {
        if (loaded == null) loaded = Loader.isModLoaded(MODID);
        return loaded;
    }

    /** Sends the Witchwood fog profile. Must run during init; does nothing without Brume. */
    public static void sendProfiles() {
        if (!isLoaded()) return;
        // Matches the look of WitchwoodFogRenderer: pale lavender mist up to the treetops.
        FMLInterModComms.sendMessage(MODID, "profile", "{"
                + "\"name\": \"witchwood_forest\","
                + "\"biomes\": [\"" + BiomeWitchwoodForest.instance.getRegistryName() + "\"],"
                + "\"color\": \"#B3A8BD\","
                + "\"density\": 0.13,"
                + "\"haze\": 0.35,"
                + "\"height_mode\": \"canopy\","
                + "\"height\": 10"
                + "}");
    }
}
