package am2.common.spell.modifier;

import am2.api.spell.SpellModifier;
import am2.api.spell.SpellModifiers;
import am2.common.registry.Affinities;
import am2.common.utils.AffinityShiftUtils;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;

import java.util.EnumSet;

/**
 * Barrage modifier: a Projectile fires a fan of smaller projectiles instead of one, two more per Barrage (3, 5, then 7
 * at most). Each creature can only be hit once per volley, and every Barrage lowers the spell's damage.
 * The volley itself is fired by {@link am2.common.spell.shape.Projectile}.
 */
public class Barrage extends SpellModifier {

    /** Barrage modifiers beyond this many add nothing. */
    public static final int MAX_LEVEL = 3;
    /** Damage multiplier applied once per Barrage modifier. */
    public static final float DAMAGE_MULTIPLIER = 0.65f;

    /** How many projectiles a spell with {@code level} Barrage modifiers fires. */
    public static int projectileCount(int level) {
        return 1 + 2 * Math.min(Math.max(level, 0), MAX_LEVEL);
    }

    @Override
    public EnumSet<SpellModifiers> getAspectsModified() {
        return EnumSet.of(SpellModifiers.BARRAGE);
    }

    @Override
    public float getModifier(SpellModifiers type, EntityLivingBase caster, Entity target, World world, NBTTagCompound nbt) {
        return 1;
    }

    @Override
    public float getDamageMultiplier() {
        return DAMAGE_MULTIPLIER;
    }

    @Override
    public float getManaCostMultiplier() {
        return 1.5f;
    }

    @Override
    public Object[] getRecipe() {
        return new Object[]{
                AffinityShiftUtils.getEssenceForAffinity(Affinities.air),
                Blocks.DISPENSER,
                Items.ARROW
        };
    }
}
