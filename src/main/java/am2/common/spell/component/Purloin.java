package am2.common.spell.component;

import am2.ArsMagica;
import am2.api.affinity.Affinity;
import am2.api.spell.SpellComponent;
import am2.api.spell.SpellData;
import am2.api.spell.SpellModifiers;
import am2.client.particles.AMParticle;
import am2.client.particles.ParticleMoveOnHeading;
import am2.common.registry.Affinities;
import am2.common.utils.AffinityShiftUtils;
import com.google.common.collect.Sets;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.init.Items;
import net.minecraft.potion.PotionEffect;
import net.minecraft.world.World;

import java.util.Collections;
import java.util.EnumSet;
import java.util.Random;
import java.util.Set;

/**
 * Purloin: takes the target's strongest helpful potion effect (highest level, then longest remaining) and gives it to
 * the caster with its remaining time, capped at five minutes.
 */
public class Purloin extends SpellComponent {

    /** Longest duration a stolen effect keeps, so permanent effects on mobs don't become permanent on the caster. */
    private static final int MAX_STOLEN_TICKS = 5 * 60 * 20;

    @Override
    public boolean applyEffectEntity(SpellData spell, World world, EntityLivingBase caster, Entity target) {
        if (!(target instanceof EntityLivingBase) || target == caster || caster == null) return false;
        EntityLivingBase victim = (EntityLivingBase) target;
        PotionEffect stolen = null;
        for (PotionEffect effect : victim.getActivePotionEffects()) {
            if (effect.getPotion().isBadEffect() || effect.getPotion().isInstant()) continue;
            if (stolen == null || effect.getAmplifier() > stolen.getAmplifier()
                    || (effect.getAmplifier() == stolen.getAmplifier() && effect.getDuration() > stolen.getDuration()))
                stolen = effect;
        }
        if (stolen == null) return false;
        if (!world.isRemote) {
            Dispel.removePotionEffects(victim, Collections.singletonList(stolen.getPotion()));
            caster.addPotionEffect(new PotionEffect(stolen.getPotion(), Math.min(stolen.getDuration(), MAX_STOLEN_TICKS),
                    stolen.getAmplifier(), false, stolen.doesShowParticles()));
        }
        return true;
    }

    @Override
    public EnumSet<SpellModifiers> getModifiers() {
        return EnumSet.noneOf(SpellModifiers.class);
    }

    @Override
    public float manaCost() {
        return 250f;
    }

    @Override
    public void spawnParticles(World world, double x, double y, double z, EntityLivingBase caster, Entity target, Random rand, int colorModifier) {
        if (caster == null) return;
        // Purple motes drifting from the target toward the caster.
        double dx = caster.posX - x;
        double dz = caster.posZ - z;
        double heading = Math.toDegrees(Math.atan2(dz, dx));
        for (int i = 0; i < 20; ++i) {
            AMParticle particle = (AMParticle) ArsMagica.proxy.particleManager.spawn(world, "sparkle2", x, y, z);
            if (particle != null) {
                particle.addRandomOffset(0.6, 1, 0.6);
                particle.AddParticleController(new ParticleMoveOnHeading(particle, heading, 0, 0.12 + rand.nextDouble() * 0.08, 1, false));
                particle.setMaxAge(15 + rand.nextInt(10));
                particle.setParticleScale(0.1f);
                particle.setRGBColorF(0.6f, 0.1f, 0.75f);
                if (colorModifier > -1)
                    particle.setRGBColorF(((colorModifier >> 16) & 0xFF) / 255.0f, ((colorModifier >> 8) & 0xFF) / 255.0f, (colorModifier & 0xFF) / 255.0f);
            }
        }
    }

    @Override
    public Set<Affinity> getAffinity() {
        return Sets.newHashSet(Affinities.ender, Affinities.arcane);
    }

    @Override
    public Object[] getRecipe() {
        return new Object[]{
                AffinityShiftUtils.getEssenceForAffinity(Affinities.ender),
                Items.GLASS_BOTTLE,
                Items.ENDER_PEARL
        };
    }

    @Override
    public float getAffinityShift(Affinity affinity) {
        return 0.02f;
    }
}
