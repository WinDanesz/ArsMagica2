package am2.common.spell.component;

import am2.ArsMagica;
import am2.api.affinity.Affinity;
import am2.api.spell.Operation;
import am2.api.spell.SpellComponent;
import am2.api.spell.SpellData;
import am2.api.spell.SpellModifiers;
import am2.client.particles.AMParticle;
import am2.client.particles.ParticleFloatUpward;
import am2.client.particles.ParticleOrbitEntity;
import am2.common.registry.Affinities;
import am2.common.utils.AffinityShiftUtils;
import com.google.common.collect.Sets;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Random;
import java.util.Set;

/**
 * Mend: a channel-only component. Each time the channeled spell applies, it repairs one random damaged item: with
 * Channel, one the caster is holding; with Beam or Cone, any held or worn piece of whoever is hit.
 * Healing modifiers increase the amount repaired.
 */
public class Mend extends SpellComponent {

    /** Share of the item's max durability restored each time the channeled spell applies (every 10 ticks by default). */
    private static final double REPAIR_FRACTION = 0.025;

    @Override
    public boolean applyEffectEntity(SpellData spell, World world, EntityLivingBase caster, Entity target) {
        if (!spell.isChanneled() || !(target instanceof EntityLivingBase)) return false;
        // Channel casts on the caster and mends only what they hold; Beam and Cone mend anything the target has equipped.
        EntityLivingBase living = (EntityLivingBase) target;
        Iterable<ItemStack> candidates = living == caster ? living.getHeldEquipment() : living.getEquipmentAndArmor();
        List<ItemStack> damaged = new ArrayList<>();
        for (ItemStack stack : candidates) {
            if (!stack.isEmpty() && stack.isItemDamaged() && stack.getItem().isRepairable())
                damaged.add(stack);
        }
        if (damaged.isEmpty()) return false;
        if (!world.isRemote) {
            ItemStack stack = damaged.get(world.rand.nextInt(damaged.size()));
            double fraction = spell.getModifiedValue(REPAIR_FRACTION, SpellModifiers.HEALING, Operation.MULTIPLY, world, caster, target);
            int amount = Math.max(1, (int) Math.round(stack.getMaxDamage() * fraction));
            stack.setItemDamage(Math.max(0, stack.getItemDamage() - amount));
        }
        return true;
    }

    @Override
    public boolean requiresChanneling() {
        return true;
    }

    @Override
    public EnumSet<SpellModifiers> getModifiers() {
        return EnumSet.of(SpellModifiers.HEALING);
    }

    @Override
    public boolean isHarmful() {
        return false;
    }

    @Override
    public float manaCost() {
        return 350f;
    }

    @Override
    public void spawnParticles(World world, double x, double y, double z, EntityLivingBase caster, Entity target, Random rand, int colorModifier) {
        for (int i = 0; i < 6; ++i) {
            AMParticle particle = (AMParticle) ArsMagica.proxy.particleManager.spawn(world, "sparkle", x, y - 1, z);
            if (particle != null) {
                particle.addRandomOffset(1, 1, 1);
                particle.AddParticleController(new ParticleFloatUpward(particle, 0, 0.05f, 1, false));
                particle.AddParticleController(new ParticleOrbitEntity(particle, target, 0.4f, 2, false).setIgnoreYCoordinate(true).SetTargetDistance(0.3f + rand.nextDouble() * 0.3));
                particle.setMaxAge(20);
                particle.setParticleScale(0.15f);
                particle.setRGBColorF(0.85f, 0.65f, 0.3f);
                if (colorModifier > -1)
                    particle.setRGBColorF(((colorModifier >> 16) & 0xFF) / 255.0f, ((colorModifier >> 8) & 0xFF) / 255.0f, (colorModifier & 0xFF) / 255.0f);
            }
        }
    }

    @Override
    public Set<Affinity> getAffinity() {
        return Sets.newHashSet(Affinities.earth, Affinities.life);
    }

    @Override
    public Object[] getRecipe() {
        return new Object[]{
                AffinityShiftUtils.getEssenceForAffinity(Affinities.earth),
                AffinityShiftUtils.getEssenceForAffinity(Affinities.life),
                Blocks.ANVIL
        };
    }

    @Override
    public float getAffinityShift(Affinity affinity) {
        return 0.01f;
    }
}
