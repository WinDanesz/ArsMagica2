package am2.common.spell;

import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.Collections;

import static org.junit.jupiter.api.Assertions.assertEquals;

/** How the scribing desk puts a suggested spell name together from its part names. */
public class SpellNameSuggesterTest {

    private static String compose(String shape, String... components) {
        return SpellNameSuggester.compose(Arrays.asList(components), shape, "%1$s %2$s", "&", SpellNameSuggester.MAX_LENGTH);
    }

    @Test
    void componentComesBeforeShape() {
        assertEquals("Fire Projectile", compose("Projectile", "Fire"));
    }

    @Test
    void severalComponentsAreListed() {
        assertEquals("Fire & Frost Beam", compose("Beam", "Fire", "Frost"));
        assertEquals("Fire, Frost & Lightning AoE", compose("AoE", "Fire", "Frost", "Lightning"));
    }

    @Test
    void noShapeGivesJustTheComponents() {
        assertEquals("Heal", compose(null, "Heal"));
    }

    @Test
    void noComponentGivesNoName() {
        assertEquals("", SpellNameSuggester.compose(Collections.emptyList(), "Projectile", "%1$s %2$s", "&", 32));
    }

    @Test
    void componentsAreDroppedUntilTheNameFits() {
        // "Fire, Frost & Lightning Projectile" is 34 characters
        assertEquals("Fire & Frost Projectile", compose("Projectile", "Fire", "Frost", "Lightning"));
    }

    @Test
    void formatCanPutTheShapeFirst() {
        assertEquals("Projectile of Fire",
                SpellNameSuggester.compose(Collections.singletonList("Fire"), "Projectile", "%2$s of %1$s", "&", 32));
    }

    @Test
    void anOverlongSingleComponentIsCut() {
        String name = SpellNameSuggester.compose(Collections.singletonList("Target Non-Solid Blocks"), "Projectile", "%1$s %2$s", "&", 20);
        assertEquals("Target Non-Solid Blo", name);
    }
}
