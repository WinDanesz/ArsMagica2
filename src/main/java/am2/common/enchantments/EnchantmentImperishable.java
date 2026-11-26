package am2.common.enchantments;

import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnumEnchantmentType;
import net.minecraft.inventory.EntityEquipmentSlot;

/**
 * While an item carrying this enchantment lies dropped in the world it cannot be destroyed: fire, lava, explosions,
 * cactus and every other damage source pass it by, and {@link am2.common.trackers.ImperishableItemTracker} lifts it
 * back out of the void. Applied to the item entity in {@link am2.common.handler.EntityHandler#entityJoinWorldEvent}.
 */
public class EnchantmentImperishable extends Enchantment {

    public EnchantmentImperishable(Rarity rarity) {
        super(rarity, EnumEnchantmentType.ALL, EntityEquipmentSlot.values());
        setName("imperishable");
    }

    @Override
    public int getMinEnchantability(int level) {
        return 15;
    }

    @Override
    public int getMaxEnchantability(int level) {
        return 65;
    }

    @Override
    public int getMaxLevel() {
        return 1;
    }
}
