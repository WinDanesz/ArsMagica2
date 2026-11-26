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
 * Homing modifier: a Projectile with this modifier picks the nearest living target ahead of it and curves toward it.
 * Each extra copy makes it turn more sharply. The steering itself lives in {@link am2.common.entity.EntitySpellProjectile}.
 */
public class Homing extends SpellModifier {

    @Override
    public EnumSet<SpellModifiers> getAspectsModified() {
        return EnumSet.of(SpellModifiers.HOMING);
    }

    @Override
    public float getModifier(SpellModifiers type, EntityLivingBase caster, Entity target, World world, NBTTagCompound nbt) {
        return 1;
    }

    @Override
    public float getManaCostMultiplier() {
        return 1.3f;
    }

    @Override
    public Object[] getRecipe() {
        return new Object[]{
                AffinityShiftUtils.getEssenceForAffinity(Affinities.air),
                Items.ENDER_EYE,
                Items.ARROW
        };
    }
}
