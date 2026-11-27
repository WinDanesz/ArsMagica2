package am2.common.items;

import am2.client.utils.ModelLibrary;
import am2.common.armor.ArsMagicaArmorMaterial;
import am2.common.compat.baubles.IBaubleItem;
import am2.common.enchantments.AMEnchantmentHelper;
import net.minecraft.client.model.ModelBiped;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.MobEffects;
import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.NonNullList;
import net.minecraft.util.text.translation.I18n;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import javax.annotation.Nullable;
import java.util.List;

public class ItemFireGuardianEars extends AMArmor implements IBaubleItem {

    public ItemFireGuardianEars(ArmorMaterial inheritFrom, ArsMagicaArmorMaterial enumarmormaterial, int par3, EntityEquipmentSlot par4) {
        super(inheritFrom, enumarmormaterial, par3, par4);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public ModelBiped getArmorModel(EntityLivingBase entityLiving, ItemStack itemStack, EntityEquipmentSlot armorSlot, ModelBiped _default) {
        return ModelLibrary.instance.fireEars;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public int getArmorDisplay(EntityPlayer player, ItemStack armor, int slot) {
        return 0;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void addInformation(ItemStack stack, @Nullable World world, List<String> tooltip, ITooltipFlag flag) {
        tooltip.add(I18n.translateToLocalFormatted("am2.tooltip.fire_ears"));
    }

    @Override
    public String getArmorTexture(ItemStack stack, Entity entity, EntityEquipmentSlot slot, String type) {
        return "arsmagica2:textures/entities/bosses/fire_guardian.png";
    }

    @Override
    public void onArmorTick(World world, EntityPlayer player, ItemStack stack) {
        super.onArmorTick(world, player, stack);
        applyFireResistance(player);
    }

    // ---------------------------------------------------------------
    // IBauble – Baubles amulet-slot usage
    // ---------------------------------------------------------------

    @Override
    public BaubleSlot getBaubleSlot(ItemStack stack) {
        return BaubleSlot.HEAD;
    }

    @Override
    public void onWornTick(ItemStack stack, EntityLivingBase entity) {
        if (entity.ticksExisted % 20 == 0) {
            applyFireResistance(entity);
        }
    }

    private void applyFireResistance(EntityLivingBase entity) {
        entity.addPotionEffect(new PotionEffect(MobEffects.FIRE_RESISTANCE, 80, 0));
    }

    /** Boss drops are soulbound when looted, so the creative tab and JEI show them soulbound too. */
    @Override
    public void getSubItems(CreativeTabs tab, NonNullList<ItemStack> items) {
        if (isInCreativeTab(tab)) {
            items.add(AMEnchantmentHelper.soulbindStack(new ItemStack(this)));
        }
    }
}
