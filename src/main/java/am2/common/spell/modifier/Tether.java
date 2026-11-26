package am2.common.spell.modifier;

import am2.api.spell.SpellModifier;
import am2.api.spell.SpellModifiers;
import am2.common.registry.Affinities;
import am2.common.utils.AffinityShiftUtils;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.init.Items;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;

import java.util.EnumSet;

/**
 * Tether modifier: a Zone with this modifier follows its caster instead of staying where it was cast, and spares the
 * caster from its harmful effects. The following itself lives in {@link am2.common.entity.EntitySpellEffect}.
 */
public class Tether extends SpellModifier {

    @Override
    public EnumSet<SpellModifiers> getAspectsModified() {
        return EnumSet.of(SpellModifiers.TETHER);
    }

    @Override
    public float getModifier(SpellModifiers type, EntityLivingBase caster, Entity target, World world, NBTTagCompound nbt) {
        return 1;
    }

    @Override
    public float getManaCostMultiplier() {
        return 1.75f;
    }

    @Override
    public Object[] getRecipe() {
        return new Object[]{
                AffinityShiftUtils.getEssenceForAffinity(Affinities.ender),
                Items.LEAD,
                Items.ENDER_PEARL
        };
    }
}
