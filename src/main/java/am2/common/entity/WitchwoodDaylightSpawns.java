package am2.common.entity;

import am2.ArsMagica;
import am2.common.world.BiomeWitchwoodForest;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.monster.EntityMob;
import net.minecraft.entity.monster.EntityWitch;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.EnumDifficulty;
import net.minecraft.world.World;
import net.minecraftforge.event.entity.living.LivingSpawnEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.Event;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

/**
 * Lets Witches and Dark Mages spawn in a daylit Witchwood Forest. Both already sit in the biome's
 * monster list but EntityMob refuses any spot brighter than light 7. Daylight spawns are capped
 * per player so the forest gets a few casters, not a crowd; dark spots keep the normal rules.
 */
@Mod.EventBusSubscriber(modid = ArsMagica.MODID)
public final class WitchwoodDaylightSpawns {

    private static final int MONSTER_LIGHT_LIMIT = 7;
    /** Most daylight attempts are dropped before the area scan, which keeps the spawn tick cheap. */
    private static final int ATTEMPT_CHANCE = 10;
    private static final double CAP_RADIUS = 128;
    private static final double CAP_HEIGHT = 64;

    private WitchwoodDaylightSpawns() {
    }

    public static boolean isDaylitWitchwoodSpot(EntityLiving entity) {
        if (!ArsMagica.config.witchwoodDaylightSpawns()) return false;
        BlockPos pos = new BlockPos(entity.posX, entity.getEntityBoundingBox().minY, entity.posZ);
        return entity.world.getBiome(pos) == BiomeWitchwoodForest.instance
                && entity.world.getLightFromNeighbors(pos) > MONSTER_LIGHT_LIMIT;
    }

    /** What EntityMob checks without its darkness requirement, plus the per-player cap. */
    public static boolean canSpawnInDaylight(EntityLiving entity) {
        World world = entity.world;
        if (world.getDifficulty() == EnumDifficulty.PEACEFUL) return false;
        if (entity.getRNG().nextInt(ATTEMPT_CHANCE) != 0) return false;
        if (!world.getBlockState(new BlockPos(entity).down()).canEntitySpawn(entity)) return false;
        if (!entity.isNotColliding()) return false;

        EntityPlayer player = world.getClosestPlayerToEntity(entity, CAP_RADIUS);
        if (player == null) return false;
        int casters = world.getEntitiesWithinAABB(EntityMob.class,
                player.getEntityBoundingBox().grow(CAP_RADIUS, CAP_HEIGHT, CAP_RADIUS),
                mob -> mob instanceof EntityWitch || mob instanceof EntityDarkMage).size();
        return casters < ArsMagica.config.getWitchwoodDaylightSpawnCap();
    }

    /** Dark Mages call the helpers from their own getCanSpawnHere, so only vanilla Witches go through here. */
    @SubscribeEvent
    public static void onCheckSpawn(LivingSpawnEvent.CheckSpawn event) {
        if (event.isSpawner() || event.getResult() != Event.Result.DEFAULT) return;
        if (!(event.getEntityLiving() instanceof EntityWitch)) return;
        EntityWitch witch = (EntityWitch) event.getEntityLiving();
        if (isDaylitWitchwoodSpot(witch) && canSpawnInDaylight(witch))
            event.setResult(Event.Result.ALLOW);
    }
}
