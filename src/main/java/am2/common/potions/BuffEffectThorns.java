package am2.common.potions;

import am2.common.defs.AMPotion;
import net.minecraft.entity.EntityLivingBase;

/**
 * Shows that the Thorns spell shape is active and how long it has left. The effect is what keeps Thorns going:
 * removing it (milk, Dispel) ends Thorns. The retaliation itself lives in {@link am2.common.spell.shape.Thorns}.
 */
public class BuffEffectThorns extends AMPotion {

    public BuffEffectThorns(boolean isBad, int color) {
        super(isBad, color);
    }

    @Override
    public void performEffect(EntityLivingBase entity, int amplifier) {
    }

    @Override
    public boolean isReady(int duration, int amplifier) {
        return false;
    }
}
