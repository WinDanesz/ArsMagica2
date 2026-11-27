package am2.common.items;

import am2.ArsMagica;
import am2.common.compat.baubles.IBaubleItem;
import am2.common.enchantments.AMEnchantmentHelper;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.NonNullList;
import net.minecraft.util.text.translation.I18n;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import javax.annotation.Nullable;
import java.util.List;

public class ItemLifeWard extends Item implements IBaubleItem {

    public ItemLifeWard() {
        super();
    }

    @Override
    public void onUpdate(ItemStack par1ItemStack, World par2World, Entity par3Entity, int par4, boolean par5) {
        if (!ArsMagica.config.getLifeWardEnabled()) return;
        int tickInterval = ArsMagica.config.getLifeWardTickInterval();
        if (par4 < 9 && par3Entity.ticksExisted % tickInterval == 0 && par3Entity instanceof EntityLivingBase) {
            // Prevent stacking: only the Life Ward in the lowest hotbar slot should apply the effect
            if (par3Entity instanceof EntityPlayer) {
                EntityPlayer player = (EntityPlayer) par3Entity;
                for (int i = 0; i < par4; i++) {
                    if (player.inventory.getStackInSlot(i).getItem() instanceof ItemLifeWard) {
                        return; // A Life Ward in a lower slot will handle the effect
                    }
                }
            }
            applyAbsorption((EntityLivingBase) par3Entity);
        }
    }

    // ---------------------------------------------------------------
    // IBauble – Baubles body-slot usage
    // ---------------------------------------------------------------

    @Override
    public BaubleSlot getBaubleSlot(ItemStack stack) {
        return BaubleSlot.BODY;
    }

    @Override
    public void onWornTick(ItemStack stack, EntityLivingBase entity) {
        if (!ArsMagica.config.getLifeWardEnabled()) return;
        int tickInterval = ArsMagica.config.getLifeWardTickInterval();
        if (entity.ticksExisted % tickInterval == 0) {
            applyAbsorption(entity);
        }
    }

    private void applyAbsorption(EntityLivingBase entity) {
        float abs = entity.getAbsorptionAmount();
        int maxAbsorption = ArsMagica.config.getLifeWardMaxAbsorption();
        if (abs < maxAbsorption) {
            float perTick = ArsMagica.config.getLifeWardAbsorptionPerTick();
            entity.setAbsorptionAmount(Math.min(abs + perTick, maxAbsorption));
        }
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void addInformation(ItemStack stack, @Nullable World world, List<String> tooltip, ITooltipFlag flag) {
        tooltip.add(I18n.translateToLocalFormatted("am2.tooltip.life_ward"));
        tooltip.add(I18n.translateToLocalFormatted("am2.tooltip.life_ward2"));
        super.addInformation(stack, world, tooltip, flag);
    }

    /** Boss drops are soulbound when looted, so the creative tab and JEI show them soulbound too. */
    @Override
    public void getSubItems(CreativeTabs tab, NonNullList<ItemStack> items) {
        if (isInCreativeTab(tab)) {
            items.add(AMEnchantmentHelper.soulbindStack(new ItemStack(this)));
        }
    }
}
