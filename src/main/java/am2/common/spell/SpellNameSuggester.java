package am2.common.spell;

import am2.api.SpellRegistryHelper;
import am2.api.skill.Skill;
import am2.api.spell.SpellComponent;
import am2.api.spell.SpellPart;
import am2.api.spell.SpellShape;
import net.minecraft.util.text.translation.I18n;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/**
 * Builds the default name the scribing desk offers for a spell from its parts, e.g. Projectile + Fire Damage
 * becomes "Fire Projectile". Each part is named by its {@code skill.<id>.spellword} lang key when one exists
 * (so "Fire Damage" can read as just "Fire"), otherwise by its regular skill name.
 */
@SuppressWarnings("deprecation")
public final class SpellNameSuggester {

    /** The longest name the desk's name field accepts. */
    public static final int MAX_LENGTH = 32;

    private SpellNameSuggester() {
    }

    /** The suggested name, or an empty string when the recipe has no component to name it after. */
    public static String suggest(List<? extends List<SpellPart>> shapeGroups, List<SpellPart> recipe) {
        SpellPart shape = firstShape(recipe);
        if (shape == null) {
            for (List<SpellPart> group : shapeGroups) {
                shape = firstShape(group);
                if (shape != null) break;
            }
        }

        Set<String> components = new LinkedHashSet<>();
        for (SpellPart part : recipe) {
            if (part instanceof SpellComponent) {
                String word = wordFor(part);
                if (word != null) components.add(word);
            }
        }

        return compose(new ArrayList<>(components), shape == null ? null : wordFor(shape),
                I18n.translateToLocal("am2.gui.suggestedName.format"),
                I18n.translateToLocal("am2.gui.suggestedName.and"),
                MAX_LENGTH);
    }

    /**
     * Puts the name together: the components as a list ("Fire", "Fire & Frost", "Fire, Frost & Lightning",
     * with {@code and} as the last joining word) followed by the shape through {@code format}
     * ({@code %1$s} components, {@code %2$s} shape). Components are dropped from the end until the name
     * fits in {@code maxLength}.
     */
    static String compose(List<String> components, @Nullable String shape, String format, String and, int maxLength) {
        if (components.isEmpty()) return "";
        String name = "";
        for (int count = components.size(); count >= 1; count--) {
            String list = joinList(components.subList(0, count), and);
            name = shape == null || shape.isEmpty() ? list : String.format(Locale.ROOT, format, list, shape).trim();
            if (name.length() <= maxLength) return name;
        }
        return name.substring(0, maxLength).trim();
    }

    private static String joinList(List<String> words, String and) {
        StringBuilder sb = new StringBuilder(words.get(0));
        for (int i = 1; i < words.size(); i++) {
            sb.append(i == words.size() - 1 ? " " + and + " " : ", ").append(words.get(i));
        }
        return sb.toString();
    }

    @Nullable
    private static SpellPart firstShape(@Nullable List<SpellPart> parts) {
        if (parts == null) return null;
        for (SpellPart part : parts) {
            if (part instanceof SpellShape) return part;
        }
        return null;
    }

    @Nullable
    private static String wordFor(@Nullable SpellPart part) {
        if (part == null) return null;
        Skill skill = SpellRegistryHelper.getSkillFromPart(part);
        if (skill == null) return null;
        String key = "skill." + skill.getID() + ".spellword";
        return I18n.canTranslate(key) ? I18n.translateToLocal(key) : skill.getName();
    }
}
