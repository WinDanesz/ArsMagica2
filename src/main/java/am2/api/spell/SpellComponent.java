package am2.api.spell;

import am2.ArsMagica;
import am2.api.affinity.Affinity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

import java.util.Random;
import java.util.Set;

public abstract class SpellComponent extends SpellPart {

    /**
     * Apply the effect to a single block
     *
     * @param spell     The effect data
     * @param world     The world the effect is in
     * @param blockPos  The coordinates of the block
     * @param blockFace The face of the block that was targeted
     * @param impactX   The x coordinate of the impact
     * @param impactY   The y coordinate of the impact
     * @param impactZ   The z coordinate of the impact
     * @param caster    The caster of the spell
     * @return True if the effect was successfully applied to the block
     */
    public boolean applyEffectBlock(SpellData spell, World world, BlockPos blockPos, EnumFacing blockFace, double impactX, double impactY, double impactZ, EntityLivingBase caster) {
        return false;
    }

    /**
     * Apply the effect to a single entity
     *
     * @param spell  The spell
     * @param world  The world the spell was cast in
     * @param caster The caster of the spell
     * @param target The current target of the spell
     * @return True if the effect was applied successfully to the entity
     */
    public abstract boolean applyEffectEntity(SpellData spell, World world, EntityLivingBase caster, Entity target);

    /**
     * Gets the mana cost of the spell
     */
    public abstract float manaCost();

    /**
     * Returns the effective mana cost for this component, respecting any config override.
     * <p><strong>Always prefer this over {@link #manaCost()} in consumer code.</strong>
     */
    public final float getEffectiveMana() {
        ISpellPartOverrides ov = SpellPart.getOverrides();
        if (ov != null) {
            Float override = ov.getManaCostOverride(getRegistryName());
            if (override != null) return override;
        }
        return manaCost();
    }

    /**
     * Gets any reagents that must be present in the caster's inventory in order
     * to cast the spell.  May return {@code null} or an empty array if none are needed.
     */
    public ItemStack[] reagents(EntityLivingBase caster) {
        return null;
    }

    /**
     * Returns the effective reagent list for this component, respecting any config override.
     * <p><strong>Always prefer this over {@link #reagents(EntityLivingBase)} in consumer code.</strong>
     */
    public final ItemStack[] getEffectiveReagents(EntityLivingBase caster) {
        ISpellPartOverrides ov = SpellPart.getOverrides();
        if (ov != null) {
            String[] override = ov.getReagentsOverride(getRegistryName());
            if (override != null) return SpellIngredientParser.parseReagents(override);
        }
        return reagents(caster);
    }

    /**
     * Spawn visual effects for the component
     *
     * @param colorModifier The color from the color modifier.  -1 if missing.
     */
    public abstract void spawnParticles(World world, double x, double y, double z, EntityLivingBase caster, Entity target, Random rand, int colorModifier);

    /**
     * Gets the affinity of the spell
     */
    public abstract Set<Affinity> getAffinity();

    /**
     * Gets the burnout of the spell
     */
    public float burnout(EntityLivingBase caster) {
        return getEffectiveMana() * ArsMagica.config.getManaBurnoutRatio();
    }

    /**
     * Whether this component can hurt or hinder whoever it is applied to. Area shapes such as Wall skip the caster
     * when any component of the spell is harmful, but affect the caster like anyone else when none is (heals, buffs, ...).
     * Defaults to {@code true} so unclassified components, including those from addons, stay safe for the caster.
     */
    public boolean isHarmful() {
        return true;
    }

    /**
     * Whether this component only works in a channeled spell (one whose first shape is channeled, such as Channel,
     * Beam or Cone). The Inscription Table refuses spells that use it otherwise.
     */
    public boolean requiresChanneling() {
        return false;
    }

    /**
     * Gets the amount (before diminishing returns) that this component, when successfully applied,
     * shifts the caster's affinity
     *
     * @param affinity The affinity being shifted
     */
    public abstract float getAffinityShift(Affinity affinity);

}
