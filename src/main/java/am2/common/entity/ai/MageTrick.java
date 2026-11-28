package am2.common.entity.ai;

import am2.api.extensions.ISpellCaster;
import am2.api.spell.SpellData;
import am2.common.entity.EntityLightMage;
import am2.common.extensions.EntityExtension;
import am2.common.registry.AMPotions;
import am2.common.spell.SpellCastResult;
import am2.common.spell.SpellCaster;
import am2.common.utils.NPCSpells;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.EnumCreatureAttribute;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.MobEffects;
import net.minecraft.init.SoundEvents;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.WorldServer;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.living.EnderTeleportEvent;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;

/**
 * Situational extra spells a Light or Dark Mage can know on top of its attack spell. A mage learns some of its
 * faction's tricks when it first spawns and uses one whenever its situation calls for it, limited by cooldowns
 * rather than mana: a mage's mana pool is far too small to pay for spells like Life Drain or Silence.
 * Declaration order is priority order, so survival tricks come first in each faction.
 */
public enum MageTrick {

    // ---------------- Light Mages ----------------
    /** Heals itself when below half health. */
    MEND(Faction.LIGHT, 300) {
        @Override
        public boolean canUse(EntityLiving mage, @Nullable EntityLivingBase target) {
            return mage.getHealth() < mage.getMaxHealth() * 0.5F;
        }

        @Override
        public boolean perform(EntityLiving mage, @Nullable EntityLivingBase target) {
            return castSpell(mage, NPCSpells.getInstance().healSelf);
        }
    },
    /** Dispels harmful effects on itself. */
    CLEANSE(Faction.LIGHT, 200) {
        @Override
        public boolean canUse(EntityLiving mage, @Nullable EntityLivingBase target) {
            for (PotionEffect effect : mage.getActivePotionEffects()) {
                if (effect.getPotion().isBadEffect()) return true;
            }
            return false;
        }

        @Override
        public boolean perform(EntityLiving mage, @Nullable EntityLivingBase target) {
            return castSpell(mage, NPCSpells.getInstance().dispel);
        }
    },
    /** Blinks away from a target that gets too close. */
    BLINK(Faction.LIGHT, 200) {
        @Override
        public boolean canUse(EntityLiving mage, @Nullable EntityLivingBase target) {
            return target != null && mage.getDistanceSq(target) < 3.5D * 3.5D;
        }

        @Override
        public boolean perform(EntityLiving mage, @Nullable EntityLivingBase target) {
            if (target == null) return false;
            float yaw = (float) (MathHelper.atan2(mage.posZ - target.posZ, mage.posX - target.posX) * (180D / Math.PI)) - 90F;
            setFacing(mage, yaw, 0F);
            return castSpell(mage, NPCSpells.getInstance().blink);
        }
    },
    /** Shields itself once a fight starts. */
    WARD(Faction.LIGHT, 600) {
        @Override
        public boolean canUse(EntityLiving mage, @Nullable EntityLivingBase target) {
            return target != null && !mage.isPotionActive(AMPotions.magic_shield);
        }

        @Override
        public boolean perform(EntityLiving mage, @Nullable EntityLivingBase target) {
            return castSpell(mage, NPCSpells.getInstance().lightTrick_ward);
        }
    },
    /**
     * A burst of frost around the target that chills and slows everything caught in it. Held back while a player
     * or another Light Mage stands near the target, so it doesn't freeze the people the mage is fighting beside.
     */
    FROST_BURST(Faction.LIGHT, 240) {
        @Override
        public boolean canUse(EntityLiving mage, @Nullable EntityLivingBase target) {
            if (!inSight(mage, target, 10)) return false;
            AxisAlignedBB around = target.getEntityBoundingBox().grow(3.5D);
            return mage.world.getEntitiesWithinAABB(EntityLivingBase.class, around,
                    e -> e != mage && (e instanceof EntityPlayer || e instanceof EntityLightMage)).isEmpty();
        }

        @Override
        public boolean perform(EntityLiving mage, @Nullable EntityLivingBase target) {
            return castAt(mage, target, NPCSpells.getInstance().lightTrick_frostBurst);
        }
    },
    /** A burst of healing light: mends the living around the target and sears undead. */
    RADIANCE(Faction.LIGHT, 300) {
        @Override
        public boolean canUse(EntityLiving mage, @Nullable EntityLivingBase target) {
            return inSight(mage, target, 12) && target.getCreatureAttribute() == EnumCreatureAttribute.UNDEAD;
        }

        @Override
        public boolean perform(EntityLiving mage, @Nullable EntityLivingBase target) {
            return castAt(mage, target, NPCSpells.getInstance().lightTrick_radiance);
        }
    },
    /** Entangles a target that is keeping its distance. */
    SNARE(Faction.LIGHT, 300) {
        @Override
        public boolean canUse(EntityLiving mage, @Nullable EntityLivingBase target) {
            return inSight(mage, target, 16) && mage.getDistanceSq(target) > 6D * 6D
                    && !target.isPotionActive(AMPotions.entangle);
        }

        @Override
        public boolean perform(EntityLiving mage, @Nullable EntityLivingBase target) {
            return castAt(mage, target, NPCSpells.getInstance().lightTrick_snare);
        }
    },

    // ---------------- Dark Mages ----------------
    /** Drains the target's life to heal itself when hurt. */
    SIPHON(Faction.DARK, 240) {
        @Override
        public boolean canUse(EntityLiving mage, @Nullable EntityLivingBase target) {
            return mage.getHealth() < mage.getMaxHealth() * 0.6F && inSight(mage, target, 12);
        }

        @Override
        public boolean perform(EntityLiving mage, @Nullable EntityLivingBase target) {
            return castAt(mage, target, NPCSpells.getInstance().darkTrick_siphon);
        }
    },
    /** Turns invisible when badly hurt. */
    VANISH(Faction.DARK, 900) {
        @Override
        public boolean canUse(EntityLiving mage, @Nullable EntityLivingBase target) {
            return mage.getHealth() < mage.getMaxHealth() * 0.4F && !mage.isPotionActive(MobEffects.INVISIBILITY);
        }

        @Override
        public boolean perform(EntityLiving mage, @Nullable EntityLivingBase target) {
            return castSpell(mage, NPCSpells.getInstance().darkTrick_vanish);
        }
    },
    /** Steps through the shadows to appear behind a distant target, or out of a beating. */
    SHADOWSTEP(Faction.DARK, 300) {
        @Override
        public boolean canUse(EntityLiving mage, @Nullable EntityLivingBase target) {
            if (target == null || target.world != mage.world) return false;
            double distSq = mage.getDistanceSq(target);
            return distSq < 24D * 24D && (distSq > 8D * 8D || mage.hurtTime > 0);
        }

        @Override
        public boolean perform(EntityLiving mage, @Nullable EntityLivingBase target) {
            return target != null && shadowstep(mage, target);
        }
    },
    /** Curses the target with Wither and Nausea. */
    HEX(Faction.DARK, 400) {
        @Override
        public boolean canUse(EntityLiving mage, @Nullable EntityLivingBase target) {
            return inSight(mage, target, 12) && !target.isPotionActive(MobEffects.WITHER);
        }

        @Override
        public boolean perform(EntityLiving mage, @Nullable EntityLivingBase target) {
            return castAt(mage, target, NPCSpells.getInstance().darkTrick_hex);
        }
    },
    /** Silences spellcasters: players and Light Mages. */
    SILENCE(Faction.DARK, 500) {
        @Override
        public boolean canUse(EntityLiving mage, @Nullable EntityLivingBase target) {
            return inSight(mage, target, 14) && isSpellcaster(target) && !target.isPotionActive(AMPotions.silence);
        }

        @Override
        public boolean perform(EntityLiving mage, @Nullable EntityLivingBase target) {
            return castAt(mage, target, NPCSpells.getInstance().darkTrick_silence);
        }
    },
    /** Drains a spellcaster's mana. */
    MANA_LEECH(Faction.DARK, 300) {
        @Override
        public boolean canUse(EntityLiving mage, @Nullable EntityLivingBase target) {
            return inSight(mage, target, 14) && isSpellcaster(target)
                    && EntityExtension.For(target).getCurrentMana() > 10F;
        }

        @Override
        public boolean perform(EntityLiving mage, @Nullable EntityLivingBase target) {
            return castAt(mage, target, NPCSpells.getInstance().darkTrick_manaLeech);
        }
    };

    public enum Faction {LIGHT, DARK}

    private final Faction faction;
    private final int cooldownTicks;

    MageTrick(Faction faction, int cooldownTicks) {
        this.faction = faction;
        this.cooldownTicks = cooldownTicks;
    }

    public Faction getFaction() {
        return faction;
    }

    public int getCooldownTicks() {
        return cooldownTicks;
    }

    /** Whether the mage's situation calls for this trick right now. {@code target} is a living attack target or null. */
    public abstract boolean canUse(EntityLiving mage, @Nullable EntityLivingBase target);

    /** Uses the trick. Returns whether it took effect. */
    public abstract boolean perform(EntityLiving mage, @Nullable EntityLivingBase target);

    /** Every trick of {@code faction}, in priority order. */
    public static List<MageTrick> pool(Faction faction) {
        List<MageTrick> out = new ArrayList<>();
        for (MageTrick trick : values()) {
            if (trick.faction == faction) out.add(trick);
        }
        return out;
    }

    // ---------------- helpers ----------------

    private static boolean inSight(EntityLiving mage, @Nullable EntityLivingBase target, double range) {
        return target != null && mage.getDistanceSq(target) <= range * range && mage.getEntitySenses().canSee(target);
    }

    private static boolean isSpellcaster(EntityLivingBase target) {
        return target instanceof EntityPlayer || target instanceof EntityLightMage;
    }

    private static void setFacing(EntityLiving mage, float yaw, float pitch) {
        mage.rotationYaw = yaw;
        mage.rotationYawHead = yaw;
        mage.renderYawOffset = yaw;
        mage.rotationPitch = pitch;
    }

    /** Faces the target, then casts. Projectiles leave along the caster's head rotation. */
    private static boolean castAt(EntityLiving mage, @Nullable EntityLivingBase target, ItemStack spell) {
        if (target == null) return false;
        mage.faceEntity(target, 180F, 180F);
        mage.rotationYawHead = mage.rotationYaw;
        return castSpell(mage, spell);
    }

    /**
     * Runs the spell without charging mana, burnout or XP: tricks are innate and limited by their cooldown.
     * Silence and EBWizardry's Arcane Jammer are checked by the AI before any trick is chosen.
     */
    private static boolean castSpell(EntityLiving mage, ItemStack spell) {
        ISpellCaster caster = SpellCaster.of(spell);
        if (caster == null) return false;
        SpellData data = caster.createSpellData(spell);
        if (data == null) return false;
        SpellCastResult result = data.execute(mage.world, mage);
        return result == SpellCastResult.SUCCESS || result == SpellCastResult.FREE_CAST;
    }

    /** Teleports the mage to a free spot just behind the target, the way it is facing. */
    private static boolean shadowstep(EntityLiving mage, EntityLivingBase target) {
        if (mage.isPotionActive(AMPotions.astral_distortion)) return false;

        double lookX = -MathHelper.sin(target.rotationYawHead * 0.017453292F);
        double lookZ = MathHelper.cos(target.rotationYawHead * 0.017453292F);
        for (double back : new double[]{2.5D, 2.0D, 3.5D}) {
            double x = target.posX - lookX * back;
            double z = target.posZ - lookZ * back;
            for (int dy : new int[]{0, 1, -1, 2, -2}) {
                BlockPos feet = new BlockPos(x, Math.floor(target.posY) + dy, z);
                BlockPos below = feet.down();
                if (!mage.world.getBlockState(below).isSideSolid(mage.world, below, EnumFacing.UP)) continue;
                double y = feet.getY();
                AxisAlignedBB box = mage.getEntityBoundingBox().offset(x - mage.posX, y - mage.posY, z - mage.posZ);
                if (!mage.world.getCollisionBoxes(mage, box).isEmpty() || mage.world.containsAnyLiquid(box)) continue;

                EnderTeleportEvent event = new EnderTeleportEvent(mage, x, y, z, 0);
                if (MinecraftForge.EVENT_BUS.post(event)) return false;

                double fromX = mage.posX, fromY = mage.posY, fromZ = mage.posZ;
                mage.setPositionAndUpdate(event.getTargetX(), event.getTargetY(), event.getTargetZ());
                mage.getNavigator().clearPath();
                mage.faceEntity(target, 180F, 180F);
                mage.rotationYawHead = mage.rotationYaw;
                shadowFx(mage, fromX, fromY, fromZ);
                shadowFx(mage, mage.posX, mage.posY, mage.posZ);
                return true;
            }
        }
        return false;
    }

    private static void shadowFx(EntityLiving mage, double x, double y, double z) {
        if (mage.world instanceof WorldServer) {
            WorldServer ws = (WorldServer) mage.world;
            ws.spawnParticle(EnumParticleTypes.PORTAL, x, y + 1.0D, z, 40, 0.3D, 0.7D, 0.3D, 0.2D);
            ws.spawnParticle(EnumParticleTypes.SMOKE_LARGE, x, y + 0.8D, z, 8, 0.25D, 0.5D, 0.25D, 0.01D);
        }
        mage.world.playSound(null, x, y, z, SoundEvents.ENTITY_ENDERMEN_TELEPORT, SoundCategory.HOSTILE, 1.0F, 0.7F);
    }
}
