package am2.common.trackers;

import am2.ArsMagica;
import am2.common.armor.ArmorHelper;
import am2.common.compat.baubles.BaublesCompat;
import am2.common.enchantments.AMEnchantmentHelper;
import am2.common.extensions.AffinityData;
import am2.common.extensions.EntityExtension;
import am2.common.extensions.SkillData;
import am2.common.handler.ServerTickHandler;
import am2.common.lore.ArcaneCompendium;
import am2.common.registry.ImbuementRegistry;
import am2.common.utils.EntityUtils;
import am2.network.AMNetworkHandler;
import am2.network.packets.PacketPlayerLogin;
import am2.network.packets.PacketSyncWorldName;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.item.ItemStack;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.PlayerEvent.PlayerLoggedInEvent;
import net.minecraftforge.fml.common.gameevent.PlayerEvent.PlayerLoggedOutEvent;
import net.minecraftforge.fml.common.gameevent.PlayerEvent.PlayerRespawnEvent;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.UUID;

public class PlayerTracker {

    public static HashMap<UUID, HashMap<Integer, ItemStack>> soulbound_Storage;
    /** Soulbound items taken from Baubles slots on death, keyed by Baubles slot. */
    private static HashMap<UUID, Map<Integer, ItemStack>> soulboundBaubles;

    private TreeMap<String, Integer> aals;
    private TreeMap<String, String> clls;
    private TreeMap<String, Integer> cldm;

    public PlayerTracker() {
        soulbound_Storage = new HashMap<UUID, HashMap<Integer, ItemStack>>();
        soulboundBaubles = new HashMap<UUID, Map<Integer, ItemStack>>();

        aals = new TreeMap<String, Integer>();
        clls = new TreeMap<String, String>();
        cldm = new TreeMap<String, Integer>();
    }

    public void postInit() {

    }

    @SubscribeEvent
    public void onPlayerLogin(PlayerLoggedInEvent event) {
        syncPlayerDataOnJoin((EntityPlayerMP) event.player);
    }

    private void syncPlayerDataOnJoin(EntityPlayerMP player) {
        ArsMagica.disabledSkills.getDisabledSkills(true);
        int[] disabledSkills = ArsMagica.disabledSkills.getDisabledSkillIDs();

        AMNetworkHandler.getNetwork().sendTo(
                new PacketPlayerLogin(ArsMagica.config.getSkillTreeSecondaryTierCap(), disabledSkills, ArsMagica.config.getManaCap(), ArsMagica.config.getOldXpCalculations()),
                player);
        if (ServerTickHandler.lastWorldName != null)
            AMNetworkHandler.getNetwork().sendTo(new PacketSyncWorldName(ServerTickHandler.lastWorldName), player);

        EntityExtension.For(player).forceUpdate();
        AffinityData.For(player).forceUpdate();
        SkillData.For(player).forceUpdate();
        ArcaneCompendium.For(player).forceUpdate();
    }

    @SubscribeEvent
    public void onPlayerLogout(PlayerLoggedOutEvent event) {
        // Clear the per-player armor infusion cache so the WeakHashMap entry is
        // released promptly rather than waiting for GC.
        ArmorHelper.clearArmorCache(event.player);

        //kill any summoned creatures
        if (!event.player.world.isRemote) {
            List<Entity> list = event.player.world.loadedEntityList;
            for (Object o : list) {
                if (o instanceof EntityLivingBase && EntityUtils.isSummon((EntityLivingBase) o) && EntityUtils.getOwner((EntityLivingBase) o) == event.player.getEntityId()) {
                    ((EntityLivingBase) o).setDead();
                }
            }
        }
    }

    @SubscribeEvent
    public void onPlayerRespawn(PlayerRespawnEvent event) {
        // Leaving the End also fires this event; only a respawn after death gets soulbound items back.
        if (!event.isEndConquered())
            restoreSoulboundItems(event.player);
        //Syncing data.
        syncPlayerDataOnJoin((EntityPlayerMP) event.player);
    }

    public void onPlayerDeath(EntityPlayer player) {
        if (player.openContainer != null && player.openContainer != player.inventoryContainer) {
            player.closeScreen();
        }
        storeSoulboundItemsForRespawn(player);
    }

    /**
     * Takes soulbound items out of the inventory (main, armor and offhand) and the Baubles slots
     * before they can drop, keyed by slot so {@link #restoreSoulboundItems} puts them back in place.
     */
    public static void storeSoulboundItemsForRespawn(EntityPlayer player) {
        InventoryPlayer inventory = player.inventory;
        HashMap<Integer, ItemStack> soulboundItems = new HashMap<Integer, ItemStack>();

        int armorStart = inventory.mainInventory.size();
        int offhandStart = armorStart + inventory.armorInventory.size();
        for (int slot = 0; slot < inventory.getSizeInventory(); slot++) {
            ItemStack stack = inventory.getStackInSlot(slot);
            boolean soulbound = AMEnchantmentHelper.isSoulbound(stack)
                    || (slot >= armorStart && slot < offhandStart && ArmorHelper.isInfusionPreset(stack, ImbuementRegistry.SOULBOUND));
            if (soulbound) {
                soulboundItems.put(slot, stack.copy());
                inventory.setInventorySlotContents(slot, ItemStack.EMPTY);
            }
        }

        soulbound_Storage.put(player.getUniqueID(), soulboundItems);
        soulboundBaubles.put(player.getUniqueID(), BaublesCompat.takeSoulbound(player));
    }

    private static void restoreSoulboundItems(EntityPlayer player) {
        HashMap<Integer, ItemStack> soulboundItems = soulbound_Storage.remove(player.getUniqueID());
        if (soulboundItems != null) {
            for (Integer i : soulboundItems.keySet()) {
                if (i < player.inventory.getSizeInventory())
                    player.inventory.setInventorySlotContents(i, soulboundItems.get(i));
                else
                    player.entityDropItem(soulboundItems.get(i), 0);
            }
        }

        Map<Integer, ItemStack> baubles = soulboundBaubles.remove(player.getUniqueID());
        if (baubles != null) {
            for (ItemStack leftover : BaublesCompat.restore(player, baubles)) {
                if (!player.inventory.addItemStackToInventory(leftover))
                    player.entityDropItem(leftover, 0);
            }
        }
    }

    public static void storeSoulboundItemForRespawn(EntityPlayer player, ItemStack stack) {
        if (!soulbound_Storage.containsKey(player.getUniqueID()))
            return;

        HashMap<Integer, ItemStack> soulboundItems = soulbound_Storage.get(player.getUniqueID());

        int slotTest = 0;
        while (soulboundItems.containsKey(slotTest)) {
            slotTest++;
            if (slotTest == player.inventory.mainInventory.size())
                slotTest += player.inventory.armorInventory.size();
        }

        soulboundItems.put(slotTest, stack);
    }

    public String getCLF(String uuid) {
        return clls.get(uuid.toLowerCase());
    }

    public boolean hasCLS(String uuid) {
        return clls.containsKey(uuid.toLowerCase());
    }

    public boolean hasCLDM(String uuid) {
        return cldm.containsKey(uuid.toLowerCase());
    }

    public int getCLDM(String uuid) {
        return cldm.get(uuid.toLowerCase());
    }
}
