package am2.common.entity.ai;

import am2.common.compat.electroblob.EBWizardryCompatBootstrap;
import am2.common.registry.AMPotions;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.util.EnumHand;

/**
 * Lets a mage use one of the tricks in its {@link MageTrickBook} whenever the situation calls for it. Each use is
 * instant, so this task claims no mutex bits and never interrupts movement or the attack AI.
 */
public class EntityAIMageTricks extends EntityAIBase {

    private final EntityLiving host;
    private final MageTrickBook book;
    private MageTrick pending;

    public EntityAIMageTricks(EntityLiving host, MageTrickBook book) {
        this.host = host;
        this.book = book;
        this.setMutexBits(0);
    }

    @Override
    public boolean shouldExecute() {
        pending = null;
        if (host.world.isRemote || !book.isRolled()) return false;
        long now = host.world.getTotalWorldTime();
        if (!book.isGlobalReady(now)) return false;
        if (host.isPotionActive(AMPotions.silence) || EBWizardryCompatBootstrap.isArcaneJammed(host)) return false;

        EntityLivingBase target = host.getAttackTarget();
        if (target != null && !target.isEntityAlive()) target = null;
        for (MageTrick trick : book.getKnown()) {
            if (book.isReady(trick, now) && trick.canUse(host, target)) {
                pending = trick;
                return true;
            }
        }
        return false;
    }

    @Override
    public void startExecuting() {
        if (pending == null) return;
        EntityLivingBase target = host.getAttackTarget();
        if (target != null && !target.isEntityAlive()) target = null;
        // Start the cooldown even when the trick fizzles, so a failing trick isn't retried every few ticks.
        book.markUsed(pending, host.world.getTotalWorldTime());
        if (pending.perform(host, target)) host.swingArm(EnumHand.MAIN_HAND);
        pending = null;
    }

    @Override
    public boolean shouldContinueExecuting() {
        return false;
    }
}
