package am2.common.spell;

import am2.api.affinity.Affinity;
import am2.api.spell.SpellPart;
import am2.common.registry.Affinities;
import am2.common.utils.SpellUtils;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.ItemStack;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * What a spell laid out on the Inscription Table would cost to cast, worked out the same way
 * a finished spell works it out. When several shape groups are filled, each one is a separate
 * way to cast the spell, so costs are reported as a range over those groups.
 */
public final class SpellRecipeStats {

    public final float baseManaMin;
    public final float baseManaMax;
    public final float manaMin;
    public final float manaMax;
    public final float burnoutMin;
    public final float burnoutMax;
    /** The affinity the spell shifts its caster towards the most, or {@code null} if none. */
    @Nullable
    public final Affinity mainAffinity;
    /** Every affinity the spell shifts its caster towards, largest share first, as fractions summing to 1. */
    public final Map<Affinity, Float> affinityShares;

    private SpellRecipeStats(float baseManaMin, float baseManaMax, float manaMin, float manaMax,
                             float burnoutMin, float burnoutMax, @Nullable Affinity mainAffinity,
                             Map<Affinity, Float> affinityShares) {
        this.baseManaMin = baseManaMin;
        this.baseManaMax = baseManaMax;
        this.manaMin = manaMin;
        this.manaMax = manaMax;
        this.burnoutMin = burnoutMin;
        this.burnoutMax = burnoutMax;
        this.mainAffinity = mainAffinity;
        this.affinityShares = affinityShares;
    }

    public static SpellRecipeStats compute(List<SpellPart> recipe, List<? extends List<SpellPart>> shapeGroups, EntityLivingBase caster) {
        SpellCaster spell = new SpellCaster();
        spell.setSpellCommon(SpellUtils.transformParts(new ArrayList<>(recipe)));
        List<List<List<SpellPart>>> groups = new ArrayList<>();
        List<Integer> filledGroups = new ArrayList<>();
        for (int i = 0; i < shapeGroups.size(); i++) {
            List<SpellPart> group = shapeGroups.get(i);
            groups.add(SpellUtils.transformParts(new ArrayList<>(group)));
            if (!group.isEmpty()) filledGroups.add(i);
        }
        spell.setShapeGroups(groups);
        spell.gatherAffinityShift();
        if (filledGroups.isEmpty()) filledGroups.add(0);

        float baseMin = Float.MAX_VALUE, baseMax = 0, manaMin = Float.MAX_VALUE, manaMax = 0;
        float burnMin = Float.MAX_VALUE, burnMax = 0;
        for (int group : filledGroups) {
            spell.setCurentShapeGroup(group);
            float base = spell.getBaseManaCost(group);
            float mana = spell.getManaCost(caster.world, caster);
            float burnout = SpellCaster.computeBurnout(spell.createSpellData(ItemStack.EMPTY).getStages(), caster);
            baseMin = Math.min(baseMin, base);
            baseMax = Math.max(baseMax, base);
            manaMin = Math.min(manaMin, mana);
            manaMax = Math.max(manaMax, mana);
            burnMin = Math.min(burnMin, burnout);
            burnMax = Math.max(burnMax, burnout);
        }

        // Each component adds its shift; the totals per affinity decide the main one.
        List<Map.Entry<Affinity, Float>> shifts = new ArrayList<>();
        float total = 0;
        for (Map.Entry<Affinity, Float> entry : spell.getAffinityShift().entrySet()) {
            if (entry.getKey() != Affinities.none && entry.getValue() != null && entry.getValue() > 0) {
                shifts.add(entry);
                total += entry.getValue();
            }
        }
        shifts.sort((a, b) -> Float.compare(b.getValue(), a.getValue()));
        Map<Affinity, Float> shares = new LinkedHashMap<>();
        for (Map.Entry<Affinity, Float> entry : shifts) {
            shares.put(entry.getKey(), entry.getValue() / total);
        }
        Affinity main = shifts.isEmpty() ? null : shifts.get(0).getKey();
        return new SpellRecipeStats(baseMin, baseMax, manaMin, manaMax, burnMin, burnMax, main, shares);
    }
}
