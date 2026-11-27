package am2.common.spell.shape;

import am2.ArsMagica;
import am2.api.affinity.Affinity;
import am2.api.spell.Operation;
import am2.api.spell.SpellData;
import am2.api.spell.SpellModifiers;
import am2.api.spell.SpellShape;
import am2.common.registry.AMItems;
import am2.common.registry.AMPotions;
import am2.common.registry.AMSounds;
import am2.common.registry.Affinities;
import am2.common.spell.SpellCastResult;
import am2.common.utils.AffinityShiftUtils;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.init.SoundEvents;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.SoundEvent;
import net.minecraft.world.World;
import net.minecraftforge.common.util.Constants;

import java.util.EnumSet;

/**
 * Thorns: for a while after casting, every time the caster is hurt by a creature the rest of the spell is cast back
 * at that creature, with its damage scaled down (config {@code thorns_damage_multiplier}). Retaliations share one
 * cooldown per caster (config {@code thorns_cooldown}), whoever the attackers are, and damage dealt by a retaliation
 * never sets off another Thorns.
 *
 * <p>The {@link AMPotions#thorns} effect shows that Thorns is active and decides how long it lasts; removing it ends
 * Thorns. The spell to cast back and the cooldown live in the entity's persistent data next to it.
 */
public class Thorns extends SpellShape {

    private static final String TAG = "am2_thorns";
    private static final String TAG_SPELL = "Spell";
    private static final String TAG_READY = "Ready";

    /** Set while a retaliation runs, so the damage it deals can't set off Thorns again (server thread only). */
    private static boolean retaliating = false;

    @Override
    public SpellCastResult beginStackStage(SpellData spell, EntityLivingBase caster, EntityLivingBase target, World world, double x, double y, double z, EnumFacing side, boolean giveXP, int useCount) {
        if (world.isRemote) return SpellCastResult.SUCCESS;
        EntityLivingBase owner = target != null ? target : caster;
        int duration = (int) spell.getModifiedValue(ArsMagica.config.getThornsDefaultDuration(), SpellModifiers.DURATION, Operation.MULTIPLY, world, caster, owner);
        NBTTagCompound tag = new NBTTagCompound();
        tag.setTag(TAG_SPELL, spell.copy().writeToNBT(new NBTTagCompound()));
        // Recasting replaces the active Thorns, duration and cooldown included
        owner.getEntityData().setTag(TAG, tag);
        owner.removePotionEffect(AMPotions.thorns);
        owner.addPotionEffect(new PotionEffect(AMPotions.thorns, duration, 0));
        return SpellCastResult.SUCCESS;
    }

    /** Called when {@code owner} is hurt: retaliates against the attacker if Thorns is active and off cooldown. */
    public static void onOwnerHurt(EntityLivingBase owner, DamageSource source) {
        if (retaliating || owner.world.isRemote) return;
        NBTTagCompound data = owner.getEntityData();
        if (!data.hasKey(TAG, Constants.NBT.TAG_COMPOUND)) return;
        // The Thorns effect is what keeps it going: once it runs out or is removed (milk, Dispel), Thorns is over
        if (!owner.isPotionActive(AMPotions.thorns)) {
            data.removeTag(TAG);
            return;
        }
        NBTTagCompound tag = data.getCompoundTag(TAG);
        long now = owner.world.getTotalWorldTime();
        if (now < tag.getLong(TAG_READY)) return;
        Entity source0 = source.getTrueSource();
        if (!(source0 instanceof EntityLivingBase) || source0 == owner || !source0.isEntityAlive()) return;
        EntityLivingBase attacker = (EntityLivingBase) source0;

        tag.setLong(TAG_READY, now + ArsMagica.config.getThornsCooldown());
        SpellData spell = SpellData.readFromNBT(tag.getCompoundTag(TAG_SPELL));
        spell.scaleDamage(ArsMagica.config.getThornsDamageMultiplier());
        owner.world.playSound(null, owner.posX, owner.posY, owner.posZ, SoundEvents.ENCHANT_THORNS_HIT, SoundCategory.PLAYERS, 0.8f, 0.9f + owner.world.rand.nextFloat() * 0.2f);
        retaliating = true;
        try {
            spell.execute(owner.world, owner, attacker, attacker.posX, attacker.posY, attacker.posZ, null);
        } finally {
            retaliating = false;
        }
    }

    @Override
    public EnumSet<SpellModifiers> getModifiers() {
        return EnumSet.of(SpellModifiers.DURATION);
    }

    @Override
    public Object[] getRecipe() {
        return new Object[]{
                new ItemStack(Blocks.CACTUS),
                Items.IRON_SWORD,
                AffinityShiftUtils.getEssenceForAffinity(Affinities.nature),
                new ItemStack(AMItems.moonstone)
        };
    }

    @Override
    public float manaCostMultiplier() {
        return 6;
    }

    @Override
    public boolean isTerminusShape() {
        return false;
    }

    @Override
    public boolean isPrincipumShape() {
        return true;
    }

    @Override
    public SoundEvent getSoundForAffinity(Affinity affinity, SpellData stack, World world) {
        return AMSounds.CONTINGENCY;
    }
}
