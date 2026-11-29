package am2.common.items;

import am2.api.math.AMVector3;
import am2.common.enchantments.AMEnchantmentHelper;
import am2.common.utils.MathUtilities;
import am2.common.compat.baubles.IBaubleItem;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.ActionResult;
import net.minecraft.util.EnumActionResult;
import net.minecraft.util.EnumHand;
import net.minecraft.util.NonNullList;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.text.translation.I18n;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import javax.annotation.Nullable;
import java.util.List;

public class ItemLightningCharm extends Item implements IBaubleItem {

    private static final String KEY_ACTIVE = "IsActive";

    public ItemLightningCharm() {
        super();
    }

    private boolean isActive(ItemStack stack) {
        if (!stack.hasTagCompound())
            return false;

        return stack.getTagCompound().getByte(KEY_ACTIVE) == (byte) 1;
    }

    private void toggleActive(ItemStack stack) {
        if (!stack.hasTagCompound())
            stack.setTagCompound(new NBTTagCompound());
        if (isActive(stack))
            stack.getTagCompound().setByte(KEY_ACTIVE, (byte) 0);
        else
            stack.getTagCompound().setByte(KEY_ACTIVE, (byte) 1);
    }

    @Override
    public ActionResult<ItemStack> onItemRightClick(World world, EntityPlayer player, EnumHand hand) {
        ItemStack stack = player.getHeldItem(hand);
        if (player.isSneaking()) {
            toggleActive(stack);
            return new ActionResult<>(EnumActionResult.SUCCESS, stack);
        }
        return new ActionResult<>(EnumActionResult.PASS, stack);
    }

    private void attractItems(World world, Entity ent) {
        double distance = 16;
        int hDist = 5;
        List<Entity> entities = world.getEntitiesWithinAABB(EntityItem.class, new AxisAlignedBB(ent.posX - distance, ent.posY - hDist, ent.posZ - distance, ent.posX + distance, ent.posY + hDist, ent.posZ + distance));
        for (Entity e : entities) {
            EntityItem item = (EntityItem) e;
            if (item.getAge() < 10) {
                continue;
            }
            AMVector3 movement = MathUtilities.GetMovementVectorBetweenPoints(new AMVector3(e), new AMVector3(ent.posX, ent.posY, ent.posZ));

            if (!world.isRemote) {
                float factor = 0.35f;
                if (movement.y > 0) movement.y = 0;
                double x = -(movement.x * factor);
                double y = -(movement.y * factor);
                double z = -(movement.z * factor);
                e.addVelocity(x, y, z);
                item.setPickupDelay(0);
                if (Math.abs(e.motionX) > Math.abs(x * 2)) {
                    e.motionX = x * (e.motionX / e.motionX);
                }
                if (Math.abs(e.motionY) > Math.abs(y * 2)) {
                    e.motionY = y * (e.motionY / e.motionY);
                }
                if (Math.abs(e.motionZ) > Math.abs(z * 2)) {
                    e.motionZ = z * (e.motionZ / e.motionZ);
                }
            }
        }
    }

    @Override
    public void onUpdate(ItemStack par1ItemStack, World par2World, Entity par3Entity, int par4, boolean par5) {
        if (isActive(par1ItemStack))
            attractItems(par2World, par3Entity);
    }

    @Override
    public boolean hasEffect(ItemStack stack) {
        return isActive(stack);
    }

    // ---------------------------------------------------------------
    // IBauble – Baubles charm-slot usage
    // ---------------------------------------------------------------

    @Override
    public BaubleSlot getBaubleSlot(ItemStack stack) {
        return BaubleSlot.AMULET;
    }

    @Override
    public void onWornTick(ItemStack stack, EntityLivingBase entity) {
        if (isActive(stack) && entity instanceof EntityPlayer) {
            attractItems(entity.world, entity);
        }
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void addInformation(ItemStack stack, @Nullable World world, List<String> tooltip, ITooltipFlag flag) {
        tooltip.add(I18n.translateToLocalFormatted("am2.tooltip.lightning_charm"));
        tooltip.add(I18n.translateToLocalFormatted(isActive(stack) ? "am2.tooltip.lightning_charm.active" : "am2.tooltip.lightning_charm.inactive"));
        tooltip.add(I18n.translateToLocalFormatted("am2.tooltip.lightning_charm.toggle_hint"));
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
