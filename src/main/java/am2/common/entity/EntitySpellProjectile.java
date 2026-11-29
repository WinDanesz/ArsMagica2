package am2.common.entity;

import am2.ArsMagica;
import am2.api.affinity.Affinity;
import am2.api.spell.Operation;
import am2.api.spell.SpellData;
import am2.api.spell.SpellModifiers;
import am2.client.particles.AMParticle;
import am2.common.blocks.BlockSpellSealedDoor;
import am2.common.registry.AMItems;
import am2.common.registry.Affinities;
import am2.common.utils.EntityUtils;
import am2.common.utils.NBTUtils;
import com.google.common.base.Optional;
import com.google.common.collect.Lists;
import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.IEntityOwnable;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.datasync.DataParameter;
import net.minecraft.network.datasync.DataSerializers;
import net.minecraft.network.datasync.EntityDataManager;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

import java.util.List;
import java.util.UUID;

public class EntitySpellProjectile extends Entity {


    private static final DataParameter<Integer> DW_BOUNCE_COUNTER = EntityDataManager.createKey(EntitySpellProjectile.class, DataSerializers.VARINT);
    private static final DataParameter<Float> DW_GRAVITY = EntityDataManager.createKey(EntitySpellProjectile.class, DataSerializers.FLOAT);
    private static final DataParameter<Optional<SpellData>> DW_EFFECT = EntityDataManager.createKey(EntitySpellProjectile.class, SpellData.OPTIONAL_SPELL_DATA);
    private static final DataParameter<String> DW_ICON_NAME = EntityDataManager.createKey(EntitySpellProjectile.class, DataSerializers.STRING);
    private static final DataParameter<Integer> DW_PIERCE_COUNT = EntityDataManager.createKey(EntitySpellProjectile.class, DataSerializers.VARINT);
    private static final DataParameter<Integer> DW_COLOR = EntityDataManager.createKey(EntitySpellProjectile.class, DataSerializers.VARINT);
    private static final DataParameter<Integer> DW_SHOOTER = EntityDataManager.createKey(EntitySpellProjectile.class, DataSerializers.VARINT);
    private static final DataParameter<Boolean> DW_TARGETGRASS = EntityDataManager.createKey(EntitySpellProjectile.class, DataSerializers.BOOLEAN);
    private static final DataParameter<Integer> DW_HOMING = EntityDataManager.createKey(EntitySpellProjectile.class, DataSerializers.VARINT);
    private static final DataParameter<Integer> DW_HOMING_TARGET = EntityDataManager.createKey(EntitySpellProjectile.class, DataSerializers.VARINT);
    /** Barrage volley id shared by the projectiles of one cast; 0 for a lone projectile. Not saved. */
    private static final DataParameter<Integer> DW_VOLLEY = EntityDataManager.createKey(EntitySpellProjectile.class, DataSerializers.VARINT);

    /** How far, in blocks, a Homing projectile looks for and keeps a target. */
    private static final double HOMING_RANGE = 12.0;

    private int currentPierces;

    /** Server side: where the projectile started and which way it was aimed, so homing prefers what the caster aimed at. */
    private Vec3d aimOrigin, aimDir;

    public EntitySpellProjectile(World worldIn) {
        super(worldIn);
        setSize(0.5F, 0.5F);
        //noClip = true;
    }

    public void setTargetWater() {
        if (!this.world.isRemote)
            this.getDataManager().set(DW_TARGETGRASS, true);
    }

    public boolean targetWater() {
        return this.getDataManager().get(DW_TARGETGRASS);
    }

    @Override
    protected void entityInit() {
        this.getDataManager().register(DW_BOUNCE_COUNTER, 0);
        this.getDataManager().register(DW_GRAVITY, 0.f);
        this.getDataManager().register(DW_EFFECT, Optional.<SpellData>absent());
        this.getDataManager().register(DW_ICON_NAME, "arcane");
        this.getDataManager().register(DW_PIERCE_COUNT, 0);
        this.getDataManager().register(DW_COLOR, 0xFFFFFF);
        this.getDataManager().register(DW_SHOOTER, 0);
        this.getDataManager().register(DW_TARGETGRASS, false);
        this.getDataManager().register(DW_HOMING, 0);
        this.getDataManager().register(DW_HOMING_TARGET, -1);
        this.getDataManager().register(DW_VOLLEY, 0);
    }

    /** Joins this projectile to a Barrage volley (see {@link ProjectileVolley#newId()}). */
    public void setVolley(int volleyId) {
        this.getDataManager().set(DW_VOLLEY, volleyId);
    }

    public boolean isInVolley() {
        return this.getDataManager().get(DW_VOLLEY) != 0;
    }

    private ProjectileVolley getVolley() {
        return ProjectileVolley.get(world, this.getDataManager().get(DW_VOLLEY));
    }

    public void setShooter(EntityLivingBase living) {
        this.getDataManager().set(DW_SHOOTER, living.getEntityId());
    }

    public void decreaseBounces() {
        setBounces(getBounces() - 1);
    }

    public int getBounces() {
        return this.getDataManager().get(DW_BOUNCE_COUNTER);
    }

    public int getPierces() {
        return this.getDataManager().get(DW_PIERCE_COUNT) - currentPierces;
    }

    public SpellData getSpell() {
        return this.getDataManager().get(DW_EFFECT).orNull();
    }

    public void bounce(EnumFacing facing) {
        if (facing == null) {
            motionX = -motionX;
            motionY = -motionY;
            motionZ = -motionZ;
        } else {
            if (facing == EnumFacing.UP || facing == EnumFacing.DOWN) {
                motionY = -motionY;
            } else if (facing == EnumFacing.NORTH || facing == EnumFacing.SOUTH) {
                motionZ = -motionZ;
            } else if (facing == EnumFacing.EAST || facing == EnumFacing.WEST) {
                motionX = -motionX;
            }
        }
        // After a bounce, homing aims along the new path and picks a target from there.
        aimOrigin = aimDir = null;
        if (!world.isRemote) this.getDataManager().set(DW_HOMING_TARGET, -1);
        decreaseBounces();
    }

    /**
     * Pulls nearby living entities toward {@code cx, cy, cz} with an impulse strong enough to
     * drag them 1-2 blocks.  Only runs server-side.
     */
    private void applyGravitateImpact(double cx, double cy, double cz) {
        SpellData spell = getSpell();
        if (world.isRemote || spell == null || !spell.isModifierPresent(SpellModifiers.GRAVITATE)) return;
        double gravitateStrength = spell.getModifiedValue(SpellModifiers.GRAVITATE, Operation.ADD, world, getShooter(), null);
        double pullRadius = 4.0 + gravitateStrength * 2.0;
        // moderate impulse – enough to nudge an entity but not yank players across the room
        double impactPullStrength = 0.2 + gravitateStrength * 0.15;
        List<Entity> nearby = world.getEntitiesWithinAABBExcludingEntity(this,
                new AxisAlignedBB(cx - pullRadius, cy - pullRadius, cz - pullRadius,
                                  cx + pullRadius, cy + pullRadius, cz + pullRadius));
        EntityLivingBase shooter = getShooter();
        for (Entity entity : nearby) {
            if (!(entity instanceof EntityLivingBase) || entity.equals(shooter)) continue;
            double dx = cx - entity.posX;
            double dy = cy - entity.posY;
            double dz = cz - entity.posZ;
            double dist = Math.sqrt(dx * dx + dy * dy + dz * dz);
            if (dist < 0.5 || dist > pullRadius) continue;
            double force = impactPullStrength / dist;
            entity.motionX += dx * force;
            entity.motionY += dy * force;
            entity.motionZ += dz * force;
            entity.velocityChanged = true;
        }
    }

    @Override
    public void onUpdate() {
        try {
            if (ticksExisted > 200)
                this.setDead();

            // ── In-flight gravitational pull (every 5 ticks, server-side only) ─────────────
            if (!world.isRemote && ticksExisted % 5 == 0) {
                SpellData inflight = getSpell();
                if (inflight != null && inflight.isModifierPresent(SpellModifiers.GRAVITATE)) {
                    double gravitateStrength = inflight.getModifiedValue(SpellModifiers.GRAVITATE, Operation.ADD, world, getShooter(), null);
                    double pullRadius = 4.0 + gravitateStrength * 2.0;
                    List<Entity> pullTargets = world.getEntitiesWithinAABBExcludingEntity(this,
                            getEntityBoundingBox().grow(pullRadius, pullRadius, pullRadius));
                    EntityLivingBase shooter = getShooter();
                    for (Entity entity : pullTargets) {
                        if (!(entity instanceof EntityLivingBase) || entity.equals(shooter)) continue;
                        double dx = posX - entity.posX;
                        double dy = posY - entity.posY;
                        double dz = posZ - entity.posZ;
                        double dist = Math.sqrt(dx * dx + dy * dy + dz * dz);
                        if (dist < 0.5 || dist > pullRadius) continue;
                        // gentle per-5-tick nudge scaled down with distance
                        double force = gravitateStrength * 0.02 / dist;
                        entity.motionX += dx * force;
                        entity.motionY += dy * force;
                        entity.motionZ += dz * force;
                        entity.velocityChanged = true;
                    }
                }
            }
            // ─────────────────────────────────────────────────────────────────────────────

            updateHoming();

            Vec3d startVec = new Vec3d(posX, posY, posZ);
            Vec3d endVec = new Vec3d(posX + motionX, posY + motionY, posZ + motionZ);

            // ── Block rayTrace ────────────────────────────────────────────────────────────
            RayTraceResult mop = world.rayTraceBlocks(startVec, endVec);

            // ── Entity ray-intercept (independent of block check, like 1.7.10) ───────────
            // Expand search AABB symmetrically so negative motion directions are covered.
            Entity hitEntity = null;
            double closestEntityDist = Double.MAX_VALUE;
            ProjectileVolley volley = getVolley();
            List<Entity> candidates = world.getEntitiesWithinAABBExcludingEntity(this,
                    getEntityBoundingBox().grow(Math.abs(motionX) + 1.0, Math.abs(motionY) + 1.0, Math.abs(motionZ) + 1.0));
            for (Entity candidate : candidates) {
                if (!candidate.canBeCollidedWith()) continue;
                if (candidate.equals(getShooter())) continue;
                // A Barrage volley hits each creature once; the rest of the volley flies through it.
                if (volley != null && candidate instanceof EntityLivingBase && volley.wasHit(candidate)) continue;
                // Allied gusts pass through one another without applying either
                // damage or the spell's separate knockback component.
                if (isFriendlyAirElemental(candidate)) continue;
                RayTraceResult intercept = candidate.getEntityBoundingBox().grow(0.3D, 0.3D, 0.3D).calculateIntercept(startVec, endVec);
                if (intercept != null) {
                    double dist = startVec.distanceTo(intercept.hitVec);
                    if (dist < closestEntityDist) {
                        closestEntityDist = dist;
                        hitEntity = candidate;
                    }
                }
            }

            // ── Determine which hit to process (entity vs. block – pick the closer one) ──
            boolean solidBlockHit = false;
            if (mop != null && mop.typeOfHit == RayTraceResult.Type.BLOCK) {
                Block hitBlock = world.getBlockState(mop.getBlockPos()).getBlock();
                boolean isSpellSealedDoor = hitBlock instanceof BlockSpellSealedDoor;
                solidBlockHit = isSpellSealedDoor
                        || hitBlock.isSideSolid(world.getBlockState(mop.getBlockPos()), world, mop.getBlockPos(), mop.sideHit)
                        || targetWater();
            }
            if (hitEntity != null && solidBlockHit) {
                // Both hit – keep whichever is closer; entity wins on a tie
                if (closestEntityDist > startVec.distanceTo(mop.hitVec)) {
                    hitEntity = null;   // block is closer
                } else {
                    solidBlockHit = false; // entity is closer
                }
            }

            // ── Process solid block hit ───────────────────────────────────────────────────
            if (solidBlockHit) {
                world.getBlockState(mop.getBlockPos()).getBlock().onEntityCollision(world, mop.getBlockPos(), world.getBlockState(mop.getBlockPos()), this);
                if (getBounces() > 0) {
                    bounce(mop.sideHit);
                } else {
                    applyGravitateImpact(mop.getBlockPos().getX() + 0.5, mop.getBlockPos().getY() + 0.5, mop.getBlockPos().getZ() + 0.5);
                    if (getSpell() != null) {
                        SpellData spellCopy = getSpell().copy();
                        spellCopy.applyComponentsToGround(world, getShooter(), mop.getBlockPos(), mop.sideHit, mop.getBlockPos().getX(), mop.getBlockPos().getY(), mop.getBlockPos().getZ());
                        if (!isInVolley())
                            spellCopy.execute(world, getShooter(), null, mop.getBlockPos().getX(), mop.getBlockPos().getY(), mop.getBlockPos().getZ(), mop.sideHit);
                    }
                    if (this.getPierces() == 1 || !getSpell().isModifierPresent(SpellModifiers.PIERCING))
                        this.setDead();
                    else
                        this.currentPierces++;
                }
            }

            // ── Process entity hit ────────────────────────────────────────────────────────
            if (hitEntity instanceof EntityLivingBase) {
                if (volley != null) volley.claimHit(hitEntity);
                applyGravitateImpact(hitEntity.posX, hitEntity.posY, hitEntity.posZ);
                getSpell().applyComponentsToEntity(world, getShooter(), hitEntity);
                // Barrage copies never run later stages (the Inscription Table refuses them too).
                if (getSpell() != null && getSpell().hasMoreStages() && !isInVolley()) {
                    getSpell().execute(world, getShooter(), (EntityLivingBase) hitEntity, hitEntity.posX, hitEntity.posY, hitEntity.posZ, null);
                }
                if (this.getPierces() == 1 || !getSpell().isModifierPresent(SpellModifiers.PIERCING))
                    this.setDead();
                else
                    this.currentPierces++;
            }
            motionY += this.getDataManager().get(DW_GRAVITY);
            setPosition(posX + motionX, posY + motionY, posZ + motionZ);

            // ── Trail particles (client-side only) ───────────────────────────────────────
            if (world.isRemote && ticksExisted % 2 == 0) {
                String trailParticle = getTrailParticle();
                if (trailParticle != null) {
                    AMParticle particle = (AMParticle) ArsMagica.proxy.particleManager.spawn(world, trailParticle, posX, posY, posZ);
                    if (particle != null) {
                        particle.setMaxAge(12 + world.rand.nextInt(8));
                        particle.setParticleScale(0.07f + world.rand.nextFloat() * 0.05f);
                        particle.setRGBColorI(getColor());
                        particle.addVelocity(
                                (world.rand.nextDouble() - 0.5) * 0.04,
                                (world.rand.nextDouble() - 0.5) * 0.02,
                                (world.rand.nextDouble() - 0.5) * 0.04);
                        particle.setAffectedByGravity();
                        particle.setDontRequireControllers();
                    }
                }
            }
            // ─────────────────────────────────────────────────────────────────────────────
        } catch (NullPointerException e) {
            e.printStackTrace();
            this.setDead();
        }
    }

    public EntityLivingBase getShooter() {
        try {
            return (EntityLivingBase) world.getEntityByID(this.getDataManager().get(DW_SHOOTER));
        } catch (RuntimeException e) {
            this.setDead();
            return null;
        }
    }

    private boolean isFriendlyAirElemental(Entity candidate) {
        return candidate instanceof EntityAirElemental && getShooter() instanceof EntityAirElemental;
    }

    @Override
    protected void readEntityFromNBT(NBTTagCompound tagCompund) {
        NBTTagCompound am2Tag = NBTUtils.getAM2Tag(tagCompund);
        dataManager.set(DW_BOUNCE_COUNTER, am2Tag.getInteger("BounceCount"));
        dataManager.set(DW_GRAVITY, am2Tag.getFloat("Gravity"));
        dataManager.set(DW_EFFECT, Optional.of(SpellData.readFromNBT(am2Tag.getCompoundTag("Effect"))));
        dataManager.set(DW_ICON_NAME, am2Tag.getString("IconName"));
        dataManager.set(DW_PIERCE_COUNT, am2Tag.getInteger("PierceCount"));
        dataManager.set(DW_COLOR, am2Tag.getInteger("Color"));
        dataManager.set(DW_SHOOTER, am2Tag.getInteger("Shooter"));
        dataManager.set(DW_TARGETGRASS, am2Tag.getBoolean("TargetGrass"));
        dataManager.set(DW_HOMING, am2Tag.getInteger("Homing"));
        dataManager.set(DW_HOMING_TARGET, am2Tag.getInteger("HomingTarget"));
    }

    @Override
    protected void writeEntityToNBT(NBTTagCompound tagCompound) {
        NBTTagCompound am2Tag = NBTUtils.getAM2Tag(tagCompound);
        am2Tag.setInteger("BounceCount", dataManager.get(DW_BOUNCE_COUNTER));
        am2Tag.setFloat("Gravity", dataManager.get(DW_GRAVITY));
        NBTTagCompound tmp = new NBTTagCompound();
        dataManager.get(DW_EFFECT).or(new SpellData(new ItemStack(AMItems.spell), Lists.newArrayList(), UUID.randomUUID(), new NBTTagCompound())).writeToNBT(tmp);
        am2Tag.setTag("Effect", tmp);
        am2Tag.setString("IconName", dataManager.get(DW_ICON_NAME));
        am2Tag.setInteger("PierceCount", dataManager.get(DW_PIERCE_COUNT));

        am2Tag.setInteger("Color", dataManager.get(DW_COLOR));
        am2Tag.setInteger("Shooter", dataManager.get(DW_SHOOTER));
        am2Tag.setBoolean("TargetGrass", dataManager.get(DW_TARGETGRASS));
        am2Tag.setInteger("Homing", dataManager.get(DW_HOMING));
        am2Tag.setInteger("HomingTarget", dataManager.get(DW_HOMING_TARGET));
    }

    /**
     * Server side: among living entities ahead of the projectile (within a 60 degree cone and in line of sight), picks
     * the one closest to the line the caster aimed along, so a creature under the crosshair beats a nearer one off to
     * the side. Skips the shooter and anything the shooter owns. Keeps the current target unless another is clearly
     * better aimed at, so the projectile doesn't flip between two creatures.
     */
    private void selectHomingTarget() {
        double speed = Math.sqrt(motionX * motionX + motionY * motionY + motionZ * motionZ);
        if (speed < 1.0E-4 || aimDir == null) return;
        Vec3d heading = new Vec3d(motionX / speed, motionY / speed, motionZ / speed);
        Vec3d pos = new Vec3d(posX, posY, posZ);
        EntityLivingBase shooter = getShooter();
        EntityLivingBase current = getHomingTarget();
        EntityLivingBase best = null;
        double bestScore = Double.MAX_VALUE;
        if (current != null) {
            bestScore = homingScore(current, pos, heading, shooter) - 1.0;
            if (bestScore < Double.MAX_VALUE - 1.0) best = current;
        }
        for (Entity entity : world.getEntitiesWithinAABBExcludingEntity(this, getEntityBoundingBox().grow(HOMING_RANGE))) {
            if (!(entity instanceof EntityLivingBase) || entity == current) continue;
            double score = homingScore((EntityLivingBase) entity, pos, heading, shooter);
            if (score < bestScore) {
                bestScore = score;
                best = (EntityLivingBase) entity;
            }
        }
        this.getDataManager().set(DW_HOMING_TARGET, best == null ? -1 : best.getEntityId());
        ProjectileVolley volley = getVolley();
        if (volley != null) volley.setChasing(this, best == null ? -1 : best.getEntityId());
    }

    /**
     * How far, in blocks, the projectile would pass from {@code living} if it had flown straight along the caster's aim,
     * plus a little for distance as a tie-breaker. {@link Double#MAX_VALUE} if it can't be a target.
     */
    private double homingScore(EntityLivingBase living, Vec3d pos, Vec3d heading, EntityLivingBase shooter) {
        if (!living.isEntityAlive() || living.equals(shooter)) return Double.MAX_VALUE;
        if (isFriendlyAirElemental(living) || isOwnedBy(living, shooter)) return Double.MAX_VALUE;
        Vec3d centre = new Vec3d(living.posX, living.posY + living.height * 0.5, living.posZ);
        Vec3d offset = centre.subtract(pos);
        double dist = offset.length();
        if (dist > HOMING_RANGE || dist < 1.0E-4) return Double.MAX_VALUE;
        if (heading.dotProduct(offset.scale(1 / dist)) < 0.5) return Double.MAX_VALUE;
        if (world.rayTraceBlocks(pos, centre, false, true, false) != null) return Double.MAX_VALUE;
        Vec3d fromOrigin = centre.subtract(aimOrigin);
        double along = Math.max(0, fromOrigin.dotProduct(aimDir));
        double miss = fromOrigin.subtract(aimDir.scale(along)).length();
        // Barrage: skip creatures the volley already hit, and prefer ones no other projectile of it is chasing.
        ProjectileVolley volley = getVolley();
        if (volley != null) {
            if (volley.wasHit(living)) return Double.MAX_VALUE;
            if (volley.chasedByOther(this, living)) miss += 3.0;
        }
        return miss + dist * 0.05;
    }

    private static boolean isOwnedBy(EntityLivingBase entity, EntityLivingBase shooter) {
        if (shooter == null) return false;
        if (entity instanceof IEntityOwnable && shooter.equals(((IEntityOwnable) entity).getOwner())) return true;
        return EntityUtils.isSummon(entity) && EntityUtils.getOwner(entity) == shooter.getEntityId();
    }

    /**
     * Turns the projectile toward its homing target without changing its speed. Runs on both sides (the target id is
     * synced) so the client's prediction follows the same curve; only the server picks targets.
     */
    private void updateHoming() {
        int level = this.getDataManager().get(DW_HOMING);
        if (level <= 0 || ticksExisted < 2) return;
        EntityLivingBase target = getHomingTarget();
        if (!world.isRemote) {
            boolean fresh = aimDir == null;
            if (fresh) {
                double speed = Math.sqrt(motionX * motionX + motionY * motionY + motionZ * motionZ);
                if (speed < 1.0E-4) return;
                aimOrigin = new Vec3d(posX, posY, posZ);
                aimDir = new Vec3d(motionX / speed, motionY / speed, motionZ / speed);
            }
            // Look again every 5 ticks, so a creature in the line of fire that comes into range takes over from one off
            // to the side; drop a lost target at once.
            boolean lost = target != null && (!target.isEntityAlive() || getDistanceSq(target) > HOMING_RANGE * HOMING_RANGE);
            if (fresh || lost || ticksExisted % 5 == 0) {
                if (lost) this.getDataManager().set(DW_HOMING_TARGET, -1);
                selectHomingTarget();
                target = getHomingTarget();
            }
        }
        if (target == null || !target.isEntityAlive()) return;
        double speed = Math.sqrt(motionX * motionX + motionY * motionY + motionZ * motionZ);
        if (speed < 1.0E-4) return;
        Vec3d heading = new Vec3d(motionX / speed, motionY / speed, motionZ / speed);
        Vec3d wanted = new Vec3d(target.posX - posX, target.posY + target.height * 0.5 - posY, target.posZ - posZ).normalize();
        double turn = Math.min(0.6, 0.12 + 0.08 * (level - 1));
        Vec3d steered = heading.add(wanted.subtract(heading).scale(turn)).normalize();
        motionX = steered.x * speed;
        motionY = steered.y * speed;
        motionZ = steered.z * speed;
    }

    public EntityLivingBase getHomingTarget() {
        Entity entity = world.getEntityByID(this.getDataManager().get(DW_HOMING_TARGET));
        return entity instanceof EntityLivingBase ? (EntityLivingBase) entity : null;
    }

    public void setGravity(float projectileGravity) {
        this.getDataManager().set(DW_GRAVITY, projectileGravity);
    }

    public void setSpell(SpellData spell) {
        this.getDataManager().set(DW_EFFECT, Optional.fromNullable(spell));
        Affinity mainAff = spell.getMainShift();
        if (mainAff.equals(Affinities.ender)) this.getDataManager().set(DW_COLOR, 0x550055);
        else if (mainAff.equals(Affinities.ice)) this.getDataManager().set(DW_COLOR, 0xEEF6FF);
        else if (mainAff.equals(Affinities.life)) this.getDataManager().set(DW_COLOR, 0x22FF44);
        if (spell.isModifierPresent(SpellModifiers.COLOR))
            this.getDataManager().set(DW_COLOR, spell.getColor(world, null, null) & 0xFFFFFF);
    }

    public void setBounces(int projectileBounce) {
        this.getDataManager().set(DW_BOUNCE_COUNTER, projectileBounce);
    }

    public void setNumPierces(int pierces) {
        this.getDataManager().set(DW_PIERCE_COUNT, pierces);
        this.currentPierces = 0;
    }

    /** @param level number of Homing modifiers; 0 turns homing off */
    public void setHoming(int level) {
        this.getDataManager().set(DW_HOMING, level);
    }

    public void setIcon(String icon) {
        this.getDataManager().set(DW_ICON_NAME, icon);
    }

    public String getIcon() {
        return this.getDataManager().get(DW_ICON_NAME);
    }

    public int getColor() {
        return this.getDataManager().get(DW_COLOR);
    }

    /** Returns the trail particle name for the secondary ambient trail, keyed to the projectile icon (affinity). */
    private String getTrailParticle() {
        switch (getIcon()) {
            case "ice_hand":      return "snowflakes";
            case "explosion_2":   return "smoke";
            case "sparkle":       return "sparkle2";
            case "water_ball":    return "water_hand";
            case "pulse":         return "ghost";
            case "wind":          return "air_hand";
            case "rock":          return "earth_hand";
            case "plant":         return "leaf";
            case "arcane":        return "arcane";
            default:              return null;
        }
    }

}
