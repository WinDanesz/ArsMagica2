package am2.client.gui;

import am2.ArsMagica;
import am2.api.SpellRegistryHelper;
import am2.api.affinity.Affinity;
import am2.api.extensions.IAffinityData;
import am2.api.extensions.IEntityExtension;
import am2.api.extensions.ISpellCaster;
import am2.api.items.IBoundItem;
import am2.api.math.AMVector2;
import am2.api.spell.SpellPart;
import am2.client.commands.ConfigureAMUICommand;
import am2.common.affinity.abilities.AbilityRimeguard;
import am2.common.affinity.abilities.AbilityTailwind;
import am2.client.texture.SpellIconManager;
import am2.common.armor.ArmorHelper;
import am2.common.config.AMConfig;
import am2.common.blocks.BlockManaBattery;
import am2.common.compat.electroblob.EBWizardryCompatBootstrap;
import am2.common.compat.electroblob.EBWizardryCompatHandler;
import am2.common.extensions.AffinityData;
import am2.common.extensions.EntityExtension;
import am2.common.items.ItemSpellBase;
import am2.common.items.ItemSpellBook;
import am2.common.power.PowerTypes;
import am2.common.registry.AMItems;
import am2.common.registry.Affinities;
import am2.common.spell.ContingencyType;
import am2.common.spell.SpellCaster;
import am2.common.utils.AffinityShiftUtils;
import com.mojang.realmsclient.gui.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.renderer.BufferBuilder;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.client.resources.I18n;
import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.EnumHand;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.GuiIngameForge;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import org.lwjgl.opengl.GL11;

import java.util.Comparator;
import java.util.List;

@SideOnly(Side.CLIENT)
public class AMIngameGUI extends Gui {
    private final Minecraft mc;
    //	private final RenderItem itemRenderer;
    private float zLevel;

    private static final short MANA_BAR_FLASH_SLOT = 4;
    private static final short LOW_MANA_FLASH_SLOT = 5;
//	private final PotionEffectDurationComparator durationComparator = new PotionEffectDurationComparator();

    //	private static final ResourceLocation inv_top = new ResourceLocation(ArsMagica2.MODID, "textures/gui/inventory_top.png");
    private static final ResourceLocation mc_gui = new ResourceLocation("textures/gui/icons.png");
    private static final ResourceLocation spellbook_ui = new ResourceLocation(ArsMagica.MODID, "textures/gui/spellbook_ui.png");
    private static final ResourceLocation mana_bar_background = new ResourceLocation(ArsMagica.MODID, "textures/gui/mana_bar_background.png");
    private static final ResourceLocation mana_bar_full = new ResourceLocation(ArsMagica.MODID, "textures/gui/mana_bar_full.png");
    private static final ResourceLocation burnout_bar_background = new ResourceLocation(ArsMagica.MODID, "textures/gui/burnout_bar_background.png");
    private static final ResourceLocation burnout_bar_full = new ResourceLocation(ArsMagica.MODID, "textures/gui/burnout_bar_full.png");
    private static final ResourceLocation hud_orb_frame = new ResourceLocation(ArsMagica.MODID, "textures/gui/hud_orb_frame.png");
    private static final ResourceLocation hud_orb_glass = new ResourceLocation(ArsMagica.MODID, "textures/gui/hud_orb_glass.png");
    private static final ResourceLocation hud_orb_liquid_mana = new ResourceLocation(ArsMagica.MODID, "textures/gui/hud_orb_liquid_mana.png");
    private static final ResourceLocation hud_orb_liquid_burnout = new ResourceLocation(ArsMagica.MODID, "textures/gui/hud_orb_liquid_burnout.png");
    private static final ResourceLocation hud_orb_shine = new ResourceLocation(ArsMagica.MODID, "textures/gui/hud_orb_shine.png");
    private static final ResourceLocation rimeguard_hearts = new ResourceLocation(ArsMagica.MODID, "textures/gui/rimeguard_hearts.png");
    private static final int ORB_WAVE_SEGMENTS = 16;
    private static final float ORB_WINDOW_TOP = 0.15625f;
    private static final float ORB_WINDOW_BOTTOM = 0.84375f;
    private static final int BUBBLE_BASE_COUNT = 4;
    private static final float[] BUBBLE_X = {0.32f, 0.58f, 0.45f, 0.70f, 0.25f, 0.75f, 0.48f, 0.62f, 0.36f, 0.66f, 0.52f, 0.40f};
    private static final float[] BUBBLE_PHASE = {0.1f, 0.55f, 0.8f, 0.3f, 0.92f, 0.15f, 0.6f, 0.02f, 0.72f, 0.38f, 0.48f, 0.85f};
    private static final float[] BUBBLE_SPEED = {0.55f, 0.4f, 0.65f, 0.47f, 0.52f, 0.6f, 0.44f, 0.58f, 0.5f, 0.62f, 0.46f, 0.56f};
    private static final float[] MANA_BASE_TINT = {0.42f, 0.70f, 1.0f};
//	private static final ResourceLocation inventory = new ResourceLocation("textures/gui/container/inventory.png");

    public AMIngameGUI() {
        this.mc = Minecraft.getMinecraft();
//		itemRenderer = mc.getRenderItem();
    }

    @SideOnly(Side.CLIENT)
    @SubscribeEvent()
    public void renderGameOverlay(RenderGameOverlayEvent.Post e) {
        if (e.getType() != RenderGameOverlayEvent.ElementType.EXPERIENCE)
            return;
        if (this.mc.currentScreen instanceof GuiHudCustomization || this.mc.inGameHasFocus) {
            ItemStack ci = Minecraft.getMinecraft().player.getHeldItem(EnumHand.MAIN_HAND);
            ItemStack spellBookStack = ItemSpellBook.findSpellBook(Minecraft.getMinecraft().player);
            boolean hasSpellBook = !spellBookStack.isEmpty();
            boolean drawAMHud = !ArsMagica.config.showHudMinimally() || (ci != null && (ci.getItem() == AMItems.spellbook || ci.getItem() == AMItems.spell || ci.getItem() == AMItems.arcane_spellbook || ci.getItem() == AMItems.staff || ci.getItem() instanceof IBoundItem)) || hasSpellBook;
            ScaledResolution scaledresolution = new ScaledResolution(this.mc);
            int i = scaledresolution.getScaledWidth();
            int j = scaledresolution.getScaledHeight();
            // Fix mod compatibility: Save current GL state more carefully
            GlStateManager.pushAttrib();
            GlStateManager.pushMatrix();
            GlStateManager.color(1.0f, 1.0f, 1.0f, 1.0f);
            GlStateManager.disableLighting();
            GlStateManager.enableAlpha();
            GlStateManager.enableBlend();
//		if (drawAMHud)
//			RenderBuffs(i, j);
            Minecraft.getMinecraft().renderEngine.bindTexture(TextureMap.LOCATION_BLOCKS_TEXTURE);
            if (drawAMHud)
                this.RenderContingency(i, j);
            if (drawAMHud)
                this.RenderArsMagicaGUIItems(i, j, this.mc.fontRenderer);
            if (drawAMHud)
                this.RenderAffinity(i, j);
            this.RenderArmorStatus(i, j, this.mc, this.mc.fontRenderer);
            if (drawAMHud)
                this.RenderMagicXP(i, j);
            if (hasSpellBook) {
                this.RenderSpellBookUI(i, j, this.mc.fontRenderer, spellBookStack);
            }
            Minecraft.getMinecraft().renderEngine.bindTexture(TextureMap.LOCATION_BLOCKS_TEXTURE);

            // Fix mod compatibility: Restore GL state properly
            GlStateManager.color(1.0f, 1.0f, 1.0f, 1.0f);
            GlStateManager.popMatrix();
            GlStateManager.popAttrib();
            GlStateManager.tryBlendFuncSeparate(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA, GlStateManager.SourceFactor.DST_ALPHA, GlStateManager.DestFactor.ONE_MINUS_DST_ALPHA);
            GlStateManager.enableDepth();
            GlStateManager.disableAlpha();
            GlStateManager.resetColor();
            ConfigureAMUICommand.showIfQueued();
        }
    }

    // GuiIngameForge#left_height as it stood right before vanilla's own renderHealth() ran this
    // frame — i.e. the exact row position vanilla itself used for the health hearts. Captured in
    // the HEALTH Pre event (before renderHealth's own left_height += ... runs) and consumed in
    // the matching Post event below, so our icons land on the same 9x9 grid cells vanilla just
    // drew into and paint over them, instead of guessing a fixed pixel offset.
    private int rimeguardHealthRowTop;

    @SideOnly(Side.CLIENT)
    @SubscribeEvent
    public void onRimeguardHealthPre(RenderGameOverlayEvent.Pre e) {
        if (e.getType() != RenderGameOverlayEvent.ElementType.HEALTH)
            return;
        this.rimeguardHealthRowTop = new ScaledResolution(this.mc).getScaledHeight() - GuiIngameForge.left_height;
    }

    // Draws Rimeguard's (Ice affinity) shield hearts directly on top of vanilla's own health
    // hearts, covering the leftmost N of them (N = current shield hearts) instead of adding a
    // separate row — left_height is deliberately left untouched here since we're overlaying,
    // not stacking a new element.
    @SideOnly(Side.CLIENT)
    @SubscribeEvent
    public void renderRimeguardShield(RenderGameOverlayEvent.Post e) {
        if (e.getType() != RenderGameOverlayEvent.ElementType.HEALTH)
            return;
        var player = this.mc.player;
        if (player == null)
            return;
        AffinityData data = AffinityData.For(player);
        if (data == null)
            return;
        float shield = data.getAbilityFloat(AbilityRimeguard.SHIELD_KEY);
        if (shield <= 0f)
            return;

        ScaledResolution res = new ScaledResolution(this.mc);
        int left = res.getScaledWidth() / 2 - 91;
        int top = this.rimeguardHealthRowTop;

        GlStateManager.pushMatrix();
        GlStateManager.color(1.0f, 1.0f, 1.0f, 1.0f);
        GlStateManager.enableBlend();
        this.mc.renderEngine.bindTexture(rimeguard_hearts);

        int hearts = (int) Math.ceil(shield / AbilityRimeguard.HP_PER_HEART);
        for (int i = 0; i < hearts; i++) {
            float remaining = shield - i * AbilityRimeguard.HP_PER_HEART;
            float u = remaining >= AbilityRimeguard.HP_PER_HEART ? 0f : 9f;
            int x = left + (i % 10) * 8;
            int y = top - (i / 10) * 10;
            drawModalRectWithCustomSizedTexture(x, y, u, 0f, 9, 9, 18f, 9f);
        }

        // Restore icons.png rather than the blocks atlas: renderArmor() runs immediately after
        // this event and (unlike renderHealth) never rebinds its own texture, relying on icons.png
        // still being bound from health's draw. Leaving the wrong texture bound here made armor's
        // icons sample garbage from the blocks atlas instead.
        this.mc.renderEngine.bindTexture(mc_gui);
        GlStateManager.color(1.0f, 1.0f, 1.0f, 1.0f);
        GlStateManager.popMatrix();
    }

    private static final int TAILWIND_RING_RADIUS = 7;
    private static final int TAILWIND_RING_SEGMENTS = 48;
    private static final float TAILWIND_RING_WIDTH = 3.0f;
    // Mostly white with a faint cool gray/light-blue cast, reading as "wind" rather than a generic UI ring.
    private static final float TAILWIND_RING_R = 0.90f;
    private static final float TAILWIND_RING_G = 0.94f;
    private static final float TAILWIND_RING_B = 0.98f;

    // A radial arc around the crosshair showing Tailwind's remaining flight/glide reserve, sweeping
    // clockwise from the top - full length at a near-empty reserve, shrinking to nothing as it drains.
    // Hidden entirely at a full reserve (nothing to warn about) and whenever Tailwind isn't currently
    // relevant (not toggled on, or depth too low to have unlocked it at all).
    @SideOnly(Side.CLIENT)
    @SubscribeEvent
    public void renderTailwindReserve(RenderGameOverlayEvent.Post e) {
        if (e.getType() != RenderGameOverlayEvent.ElementType.CROSSHAIRS)
            return;
        if (!ArsMagica.config.showTailwindReserveRing())
            return;
        if (this.mc.gameSettings.thirdPersonView != 0)
            return;
        var player = this.mc.player;
        if (player == null) return;

        AffinityData data = AffinityData.For(player);
        if (data == null) return;
        if (!data.getAbilityBoolean(AffinityData.TAILWIND)) return;
        if (data.getAffinityDepth(Affinities.air) < ArsMagica.config.getAffinityTailwindMinDepth()) return;

        float maxFuel = AbilityTailwind.computeMaxFuel(data);
        if (maxFuel <= 0f) return;
        float fraction = Math.max(0f, Math.min(1f, data.getAbilityFloat(AbilityTailwind.FUEL_KEY) / maxFuel));
        if (fraction >= 1f) return;

        ScaledResolution res = new ScaledResolution(this.mc);
        float cx = res.getScaledWidth() / 2f;
        float cy = res.getScaledHeight() / 2f;
        int segments = Math.max(1, Math.round(TAILWIND_RING_SEGMENTS * fraction));

        GlStateManager.pushMatrix();
        GlStateManager.disableTexture2D();
        GlStateManager.enableBlend();
        GlStateManager.tryBlendFuncSeparate(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA, GlStateManager.SourceFactor.ONE, GlStateManager.DestFactor.ZERO);
        // Fixed-function line antialiasing: rasterizes coverage at the edges as partial alpha instead
        // of a hard jaggy stairstep. Needs blending on (already enabled above) to actually show, and is
        // explicitly disabled again below so it doesn't leak into whatever the game draws next.
        GL11.glEnable(GL11.GL_LINE_SMOOTH);
        GL11.glHint(GL11.GL_LINE_SMOOTH_HINT, GL11.GL_NICEST);
        GlStateManager.glLineWidth(TAILWIND_RING_WIDTH);
        GlStateManager.color(TAILWIND_RING_R, TAILWIND_RING_G, TAILWIND_RING_B, 0.85f);

        GlStateManager.glBegin(GL11.GL_LINE_STRIP);
        for (int s = 0; s <= segments; s++) {
            double angle = -Math.PI / 2.0 + (Math.PI * 2.0) * ((double) s / TAILWIND_RING_SEGMENTS);
            float px = cx + (float) Math.cos(angle) * TAILWIND_RING_RADIUS;
            float py = cy + (float) Math.sin(angle) * TAILWIND_RING_RADIUS;
            GlStateManager.glVertex3f(px, py, this.zLevel);
        }
        GlStateManager.glEnd();

        GL11.glDisable(GL11.GL_LINE_SMOOTH);
        GlStateManager.color(1.0f, 1.0f, 1.0f, 1.0f);
        GlStateManager.enableTexture2D();
        GlStateManager.popMatrix();
    }

    private void RenderArsMagicaGUIItems(int i, int j, FontRenderer fontRenderer) {
        if (EntityExtension.For(this.mc.player).getCurrentLevel() > 0 || this.mc.player.capabilities.isCreativeMode) {
            this.RenderManaBar(i, j, fontRenderer);
        }
    }

    private void RenderSpellBookUI(int i, int j, FontRenderer fontrenderer, ItemStack bookStack) {
        this.mc.renderEngine.bindTexture(spellbook_ui);

        GlStateManager.color(1.0f, 1.0f, 1.0f, 1.0f);

        AMVector2 spellbookVec = this.getShiftedVector(ArsMagica.config.getSpellBookPosition(), i, j);

        int spellUI_x = spellbookVec.iX;
        int spellUI_y = spellbookVec.iY;
        int spellUI_width = 148;
        int spellUI_height = 22;
        float activeSpellSize = 15f;

        int bookActiveSlot = ((ItemSpellBook) bookStack.getItem()).getActiveSlot(bookStack);

        float x = spellUI_x + bookActiveSlot * 12.9f;
        float y = spellUI_y;

        this.zLevel = -5;
        this.drawTexturedModalRect_Classic(spellUI_x, spellUI_y, 0, 0, 106, 15, spellUI_width, spellUI_height);

        ItemStack[] activeScrolls = ((ItemSpellBook) bookStack.getItem()).getActiveScrollInventory(bookStack);

        Minecraft.getMinecraft().getTextureMapBlocks();
        this.mc.renderEngine.bindTexture(TextureMap.LOCATION_BLOCKS_TEXTURE);

        this.zLevel = 0;
        for (int n = 0; n < 8; ++n) {
            float IIconX = spellUI_x + 1.5f + n * 12.9f;
            ItemStack stackItem = activeScrolls[n];
            if (stackItem.isEmpty()) {
                continue;
            }
            GlStateManager.pushMatrix();
            GlStateManager.translate(IIconX, spellUI_y + 1.5, this.zLevel);
            GlStateManager.scale(12f / 16f, 12f / 16f, 12f / 16f);
            Minecraft.getMinecraft().getRenderItem().renderItemIntoGUI(stackItem, 0, 0);
            GlStateManager.popMatrix();
        }
        this.mc.renderEngine.bindTexture(spellbook_ui);
        this.zLevel = 1000;
        this.drawTexturedModalRect_Classic(x, y, 148, 0, activeSpellSize, activeSpellSize, 20, 20);
        this.zLevel = 0;

        this.mc.renderEngine.bindTexture(mc_gui);
    }

    private void RenderManaBar(int i, int j, FontRenderer fontRenderer) {

        int barWidth = i / 8;

        AMVector2 Burnout_hud = this.getShiftedVector(ArsMagica.config.getBurnoutHudPosition(), i, j);
        AMVector2 mana_hud = this.getShiftedVector(ArsMagica.config.getManaHudPosition(), i, j);

        // Prevent bars from going completely off-screen edges.
        // mana_hud.iX = Math.max(0, Math.min(mana_hud.iX, i - 2));
        // mana_hud.iY = Math.max(0, Math.min(mana_hud.iY, j - 2));
        // Burnout_hud.iX = Math.max(0, Math.min(Burnout_hud.iX, i - 2));
        // Burnout_hud.iY = Math.max(0, Math.min(Burnout_hud.iY, j - 2));

        float green = 0.5f;
        float blue = 1.0f;
        float red = 0.126f;

        IEntityExtension props = EntityExtension.For(this.mc.player);

        //mana bar
        float mana = props.getCurrentMana();
        float bonusMana = props.getBonusCurrentMana();
        float maxMana = props.getMaxMana();

        float BurnoutBarWidth = barWidth;
        float Burnout = props.getCurrentBurnout();
        float maxBurnout = props.getMaxBurnout();

        float renderMana = mana + bonusMana;

        if (renderMana > maxMana)
            renderMana = maxMana;

        // Safety check: ensure maxMana is valid to prevent broken rendering
        if (maxMana <= 0) {
            maxMana = 100; // Use default value if not synced yet
            renderMana = 0;
        }

        float progressScaled = Math.max(0.0f, Math.min(1.0f, renderMana / maxMana));

        boolean hasBonusMana = bonusMana > 0;
        boolean hasOverloadMana = mana > (maxMana + 1);
        Float heldSpellManaCost = this.getHeldItemSpellManaCost();

        if (ArsMagica.config.showHudBars()) {
            //handle flashing of mana bar
            float flashTimer = AMGuiHelper.instance.getFlashTimer(MANA_BAR_FLASH_SLOT);
            if (flashTimer > 0) {
                green = 0.0f;
                float redShift = 1.0f - red;

                float halfFlash = AMGuiHelper.instance.flashDuration / 2;

                if (flashTimer > halfFlash) {
                    float pct = (flashTimer - halfFlash) / halfFlash;
                    red += redShift - (redShift * pct);
                } else {
                    float pct = flashTimer / halfFlash;
                    red += (redShift * pct);
                }
                GlStateManager.color(red, green, blue);
            } else if (hasBonusMana)
                GlStateManager.color(0.2f, 0.9f, 0.6f);
            else if (hasOverloadMana)
                GlStateManager.color(1f, 0.0f, 0.0f);
            ItemStack curItem = Minecraft.getMinecraft().player.getHeldItem(EnumHand.MAIN_HAND);
            // Check main hand first, then baubles charm slot for spell book
            if (curItem.isEmpty() || (curItem.getItem() != AMItems.spell && !(curItem.getItem() instanceof ItemSpellBook))) {
                curItem = ItemSpellBook.findSpellBook(Minecraft.getMinecraft().player);
            }
            if (!curItem.isEmpty() && (curItem.getItem() == AMItems.spell || curItem.getItem() instanceof ItemSpellBook)) {
                ItemStack spellStack = curItem.getItem() == AMItems.spell ? curItem : ((ItemSpellBook) curItem.getItem()).getActiveItemStack(curItem);
                if (!spellStack.isEmpty() && spellStack.hasCapability(SpellCaster.INSTANCE, null)) {
                    ISpellCaster caster = spellStack.getCapability(SpellCaster.INSTANCE, null);
                    // Fix client crash on spell cast: Add bounds checking for shape groups
                    List<List<List<SpellPart>>> shapeGroups = caster.getShapeGroups();
                    int currentGroup = caster.getCurrentShapeGroup();
                    if (shapeGroups == null || currentGroup < 0 || currentGroup >= shapeGroups.size()) {
                        return; // Skip rendering if invalid shape group
                    }
                    List<List<SpellPart>> parts = shapeGroups.get(currentGroup);
                    if (parts == null) {
                        return; // Skip rendering if parts are null
                    }
                    // Render shape group icons above the mana bar in a horizontal row
                    int iconSize = 16;
                    int iconSpacing = 1;
                    int manaBarH = ArsMagica.config.getManaBarHeight();
                    int sx = mana_hud.iX;
                    int sy = mana_hud.iY - manaBarH - iconSize - 2;
                    for (List<SpellPart> p : parts) {
                        for (SpellPart part : p) {
                            TextureAtlasSprite icon = SpellIconManager.INSTANCE.getSprite(SpellRegistryHelper.getSkillFromPart(part).getID());
                            if (icon != null) {
                                this.DrawIconAtXY(icon, "items", sx, sy, false);
                                sx += iconSize + iconSpacing;
                            }
                        }
                    }
                }
            }

            // Render mana bar (scalable with 9-slice, configurable size)
            GlStateManager.color(1.0f, 1.0f, 1.0f, 1.0f);
            GlStateManager.enableBlend();
            GlStateManager.tryBlendFuncSeparate(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA, GlStateManager.SourceFactor.ONE, GlStateManager.DestFactor.ZERO);

            int manaBarWidth = ArsMagica.config.getManaBarWidth();
            int manaBarHeight = ArsMagica.config.getManaBarHeight();

            // Draw mana bar background
            this.mc.renderEngine.bindTexture(mana_bar_background);
            this.drawTexturedModalRect9Slice(mana_hud.iX, mana_hud.iY, manaBarWidth, manaBarHeight);

            // Draw mana bar fill (progressive from left to right)
            if (progressScaled > 0) {
                this.mc.renderEngine.bindTexture(mana_bar_full);
                this.drawTexturedModalRect9SlicePartial(mana_hud.iX, mana_hud.iY, manaBarWidth, manaBarHeight, progressScaled);
            }

            GlStateManager.color(1.0f, 1.0f, 1.0f, 1.0f);

            // Safety check: ensure maxBurnout is valid to prevent broken rendering
            if (maxBurnout <= 0) {
                maxBurnout = 100; // Use default value if not synced yet
                Burnout = 0;
            }

            progressScaled = Math.max(0.0f, Math.min(1.0f, Burnout / maxBurnout));

            // Render burnout bar (scalable with 9-slice, configurable size)
            GlStateManager.enableBlend();
            GlStateManager.tryBlendFuncSeparate(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA, GlStateManager.SourceFactor.ONE, GlStateManager.DestFactor.ZERO);

            int burnoutBarWidth = ArsMagica.config.getBurnoutBarWidth();
            int burnoutBarHeight = ArsMagica.config.getBurnoutBarHeight();

            // Draw burnout bar background
            this.mc.renderEngine.bindTexture(burnout_bar_background);
            this.drawTexturedModalRect9Slice(Burnout_hud.iX, Burnout_hud.iY, burnoutBarWidth, burnoutBarHeight);

            // Draw burnout bar fill (progressive from left to right)
            if (progressScaled > 0) {
                this.mc.renderEngine.bindTexture(burnout_bar_full);
                this.drawTexturedModalRect9SlicePartial(Burnout_hud.iX, Burnout_hud.iY, burnoutBarWidth, burnoutBarHeight, progressScaled);
            }

            if (flashTimer > 0) {
                GlStateManager.color(1.0f, 1.0f, 1.0f);
            }
        } else if (ArsMagica.config.showHudOrbs()) {
            this.RenderManaOrbs(i, j, mana, bonusMana, maxMana, hasBonusMana, hasOverloadMana, Burnout, maxBurnout, heldSpellManaCost);
        }

        if (ArsMagica.config.showHudBars() || ArsMagica.config.showHudOrbs()) {
            String magicLevel = getLevelText();
            AMVector2 magicLevelPos = getLevelPosition(i, j, fontRenderer.getStringWidth(magicLevel));
            fontRenderer.drawStringWithShadow(magicLevel, magicLevelPos.iX, magicLevelPos.iY, MAGIC_LEVEL_COLOR);
        }

        if (ArsMagica.config.showHudBars() && ArsMagica.config.getShowNumerics()) {
            GlStateManager.enableBlend();
            String spellcost = "";
            if (heldSpellManaCost != null) {
                spellcost = (EntityExtension.For(Minecraft.getMinecraft().player).hasEnoughMana(heldSpellManaCost) ? ChatFormatting.AQUA.toString() : ChatFormatting.DARK_RED.toString()) + " (" + heldSpellManaCost.intValue() + ")";
                spellcost += ChatFormatting.RESET.toString();
            }

            String manaStr = I18n.format("am2.gui.mana") + ": " + Math.round(mana + bonusMana) + "/" + Math.round(maxMana) + spellcost;
            String burnoutStr = I18n.format("am2.gui.burnout") + ": " + Math.round(props.getCurrentBurnout()) + "/" + Math.round(props.getMaxBurnout());
            AMVector2 manaNumericPos = this.getShiftedVector(ArsMagica.config.getManaNumericPosition(), i, j);
            AMVector2 burnoutNumericPos = this.getShiftedVector(ArsMagica.config.getBurnoutNumericPosition(), i, j);
            int manaTextColor = hasBonusMana ? 0xeae31c : hasOverloadMana ? 0xFF2020 : 0x2080FF;
            fontRenderer.drawString(manaStr, manaNumericPos.iX, manaNumericPos.iY, this.applyLowManaFlash(manaTextColor));
            fontRenderer.drawString(burnoutStr, burnoutNumericPos.iX + 25 - fontRenderer.getStringWidth(burnoutStr), burnoutNumericPos.iY, 0xFF2020);
        }
        //Minecraft.getMinecraft().renderEngine.bindTexture(TextureMap.LOCATION_BLOCKS_TEXTURE);
    }

    // Blinks the mana a few times after a cast attempt
    private int applyLowManaFlash(int normalColor) {
        short flashTimer = AMGuiHelper.instance.getFlashTimer(LOW_MANA_FLASH_SLOT);
        if (flashTimer > 0 && (flashTimer / 4) % 2 == 0) {
            return 0xFFFFFF;
        }
        return normalColor;
    }

    /**
     * Mana cost of whatever spell the player is currently holding/casting (spell item, spellbook, arcane
     * spellbook, an EBWiz-bound item, or an EBWiz wand's active spell), or null if the held item isn't
     * spell-like. Burnout surcharge and EBWiz discounts are already applied.
     */
    private Float getHeldItemSpellManaCost() {
            ItemStack curItem = Minecraft.getMinecraft().player.getHeldItem(EnumHand.MAIN_HAND);
            if (!curItem.isEmpty() && (curItem.getItem() == AMItems.spell
                    || curItem.getItem() == AMItems.spellbook || curItem.getItem() == AMItems.arcane_spellbook)) {
                ItemStack spellStack = curItem.getItem() == AMItems.spell ? curItem : ((ItemSpellBook) curItem.getItem()).getActiveItemStack(curItem);
                if (!spellStack.isEmpty()) {
                    ISpellCaster caster = spellStack.getCapability(SpellCaster.INSTANCE, null);
                    if (caster != null) {
                        float manaCost = caster.getManaCost(Minecraft.getMinecraft().world, Minecraft.getMinecraft().player);
                        if (manaCost == 0 && spellStack.hasTagCompound()
                                && spellStack.getTagCompound().hasKey(ItemSpellBase.KEY_MANA_COST_CACHED)) {
                            // Capability not yet synced to client; use the cached value baked into the tagCompound.
                            manaCost = spellStack.getTagCompound().getFloat(ItemSpellBase.KEY_MANA_COST_CACHED);
                            IEntityExtension ext = EntityExtension.For(Minecraft.getMinecraft().player);
                            if (ext != null && ext.getMaxBurnout() > 0) manaCost *= (1 + (ext.getCurrentBurnout() / ext.getMaxBurnout()));
                        }
                        if (EBWizardryCompatBootstrap.isActive) {
                            manaCost *= EBWizardryCompatHandler.getAM2SpellDiscount(Minecraft.getMinecraft().player, caster.createSpellData(spellStack));
                        }
                    return manaCost;
                    } else if (AMItems.ebwiz_spell_binding != null && spellStack.getItem() == AMItems.ebwiz_spell_binding) {
                        float manaCost = EBWizardryCompatBootstrap.getEBWizSpellBindingManaCost(spellStack, Minecraft.getMinecraft().player);
                        if (manaCost >= 0) {
                            IEntityExtension ext = EntityExtension.For(Minecraft.getMinecraft().player);
                            if (ext != null && ext.getMaxBurnout() > 0) manaCost *= (1 + (ext.getCurrentBurnout() / ext.getMaxBurnout()));
                        return manaCost;
                        }
                    }
                }
            } else if (EBWizardryCompatBootstrap.isEBWizWand(curItem)) {
                float manaCost = EBWizardryCompatBootstrap.getEBWizWandCurrentSpellManaCost(curItem, Minecraft.getMinecraft().player);
                if (manaCost >= 0) {
                    IEntityExtension ext = EntityExtension.For(Minecraft.getMinecraft().player);
                    if (ext != null && ext.getMaxBurnout() > 0) manaCost *= (1 + (ext.getCurrentBurnout() / ext.getMaxBurnout()));
                return manaCost;
                }
            } else if (AMItems.ebwiz_spell_binding != null && curItem.getItem() == AMItems.ebwiz_spell_binding) {
                float manaCost = EBWizardryCompatBootstrap.getEBWizSpellBindingManaCost(curItem, Minecraft.getMinecraft().player);
                if (manaCost >= 0) {
                    IEntityExtension ext = EntityExtension.For(Minecraft.getMinecraft().player);
                    if (ext != null && ext.getMaxBurnout() > 0) manaCost *= (1 + (ext.getCurrentBurnout() / ext.getMaxBurnout()));
                return manaCost;
                }
            }
        return null;
    }

    /**
     * Diablo2-style alternative HUD: a blue mana orb (bottom-right) and a red burnout orb (bottom-left),
     * each filled with an animated liquid that sloshes and bubbles, behind a pixel-art bezel frame.
     */
    private void RenderManaOrbs(int i, int j, float mana, float bonusMana, float maxMana, boolean hasBonusMana, boolean hasOverloadMana, float burnout, float maxBurnout, Float heldSpellManaCost) {
        if (maxMana <= 0) {
            maxMana = 100;
            mana = 0;
            bonusMana = 0;
        }
        if (maxBurnout <= 0) {
            maxBurnout = 100;
            burnout = 0;
        }

        float renderMana = Math.max(0.0f, Math.min(maxMana, mana + bonusMana));
        float manaPct = Math.max(0.0f, Math.min(1.0f, renderMana / maxMana));
        float burnoutPct = Math.max(0.0f, Math.min(1.0f, burnout / maxBurnout));

        int orbSize = ArsMagica.config.getOrbSize();
        AMVector2 manaOrbPos = this.getShiftedVector(ArsMagica.config.getManaOrbPosition(), i, j);
        AMVector2 burnoutOrbPos = this.getShiftedVector(ArsMagica.config.getBurnoutOrbPosition(), i, j);
        int manaX = manaOrbPos.iX;
        int manaY = manaOrbPos.iY;
        int burnoutX = burnoutOrbPos.iX;
        int burnoutY = burnoutOrbPos.iY;

        float time = this.mc.player.ticksExisted / 20.0f;

        GlStateManager.color(1.0f, 1.0f, 1.0f, 1.0f);
        GlStateManager.enableBlend();
        GlStateManager.tryBlendFuncSeparate(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA, GlStateManager.SourceFactor.ONE, GlStateManager.DestFactor.ZERO);
        GlStateManager.disableCull();

        float flashTimer = AMGuiHelper.instance.getFlashTimer(MANA_BAR_FLASH_SLOT);
        float flashPct = flashTimer / (float) AMGuiHelper.instance.flashDuration;
        float overloadPulse = hasOverloadMana ? 0.35f + 0.35f * Math.abs((float) Math.sin(time * 6.0)) : 0.0f;
        float burnoutPulse = burnoutPct > 0.75f ? ((burnoutPct - 0.75f) / 0.25f) * (0.35f + 0.35f * Math.abs((float) Math.sin(time * 4.0))) : 0.0f;
        float[] manaTint = this.getManaOrbTint();

        this.drawLiquidOrb(manaX, manaY, orbSize, hud_orb_liquid_mana, manaPct, time, hasOverloadMana ? 1.6f : 0.0f, 0.0f, 0.0f, manaTint);
        this.drawOrbFrameAndGloss(manaX, manaY, orbSize, flashPct, overloadPulse);

        this.drawLiquidOrb(burnoutX, burnoutY, orbSize, hud_orb_liquid_burnout, burnoutPct, time + 3.7f, burnoutPct > 0.9f ? 1.2f : 0.0f, 0.41f, burnoutPct, null);
        this.drawOrbFrameAndGloss(burnoutX, burnoutY, orbSize, 0.0f, burnoutPulse);

        if (ArsMagica.config.getShowNumerics()) {
            GlStateManager.color(1.0f, 1.0f, 1.0f, 1.0f);
            String manaStr = Math.round(renderMana) + "/" + Math.round(maxMana);
            String burnoutStr = Math.round(burnout) + "/" + Math.round(maxBurnout);
            boolean notEnoughMana = heldSpellManaCost != null && !EntityExtension.For(this.mc.player).hasEnoughMana(heldSpellManaCost);
            int manaColor = notEnoughMana ? 0xFF2020 : hasBonusMana ? 0xeae31c : hasOverloadMana ? 0xFF2020 : packRgb(manaTint);
            manaColor = this.applyLowManaFlash(manaColor);
            this.mc.fontRenderer.drawStringWithShadow(manaStr, manaX + orbSize / 2 - this.mc.fontRenderer.getStringWidth(manaStr) / 2, manaY + orbSize + 2, manaColor);
            this.mc.fontRenderer.drawStringWithShadow(burnoutStr, burnoutX + orbSize / 2 - this.mc.fontRenderer.getStringWidth(burnoutStr) / 2, burnoutY + orbSize + 2, 0xFF2020);

            // Held spell's cost goes above the orb: the mana line sits at the screen's bottom edge by default.
            if (heldSpellManaCost != null && heldSpellManaCost > 0) {
                String costStr = I18n.format("am2.gui.spellCost", Math.round(heldSpellManaCost));
                int costColor = notEnoughMana ? 0xFF5555 : 0x55FFFF;
                this.mc.fontRenderer.drawStringWithShadow(costStr, manaX + orbSize / 2 - this.mc.fontRenderer.getStringWidth(costStr) / 2, manaY - this.mc.fontRenderer.FONT_HEIGHT - 2, costColor);
            }
        }

        GlStateManager.color(1.0f, 1.0f, 1.0f, 1.0f);
    }

    /**
     * The mana orb's liquid is a neutral (grayscale) texture so it can be tinted to any color; normally
     * that tint is just a fixed blue. Once the player's highest affinity exceeds 50% depth, it gradually
     * blends toward that affinity's color instead, reaching the full affinity color at 100% depth.
     */
    private float[] getManaOrbTint() {
        if (!ArsMagica.config.showOrbAffinityColor()) {
            return MANA_BASE_TINT;
        }
        IAffinityData ad = AffinityData.For(this.mc.player);
        Affinity highest = ad.getHighestAffinities()[0];
        if (highest == null || highest == Affinities.none) {
            return MANA_BASE_TINT;
        }
        double depth = ad.getAffinityDepth(highest);
        if (depth <= 0.5) {
            return MANA_BASE_TINT;
        }
        float t = (float) Math.min(1.0, (depth - 0.5) / 0.5);
        int color = highest.getColor();
        float ar = ((color >> 16) & 0xFF) / 255.0f;
        float ag = ((color >> 8) & 0xFF) / 255.0f;
        float ab = (color & 0xFF) / 255.0f;
        return new float[]{
                MANA_BASE_TINT[0] + (ar - MANA_BASE_TINT[0]) * t,
                MANA_BASE_TINT[1] + (ag - MANA_BASE_TINT[1]) * t,
                MANA_BASE_TINT[2] + (ab - MANA_BASE_TINT[2]) * t
        };
    }

    private static int packRgb(float[] rgb) {
        int r = Math.round(Math.max(0.0f, Math.min(1.0f, rgb[0])) * 255.0f);
        int g = Math.round(Math.max(0.0f, Math.min(1.0f, rgb[1])) * 255.0f);
        int b = Math.round(Math.max(0.0f, Math.min(1.0f, rgb[2])) * 255.0f);
        return (r << 16) | (g << 8) | b;
    }

    /**
     * Draws the empty glass, then (if any) the liquid fill as a wavy triangle-strip mesh clipped bottom-up
     * from the source texture's V coordinate - the texture already depicts a full circle with transparent
     * corners, so cropping it vertically reads as a liquid level inside a round container.
     */
    private void drawLiquidOrb(int x, int y, int size, ResourceLocation liquidTex, float fillPct, float time, float waveBoost, float bubbleSeed, float boilIntensity, float[] tint) {
        GlStateManager.color(1.0f, 1.0f, 1.0f, 1.0f);
        if (ArsMagica.config.showOrbBlackBackground()) {
            this.mc.renderEngine.bindTexture(hud_orb_glass);
            this.drawTexturedModalRectSimple(x, y, size, size);
        }

        fillPct = Math.max(0.0f, Math.min(1.0f, fillPct));
        if (fillPct <= 0.0f) return;

        this.mc.renderEngine.bindTexture(liquidTex);

        float amplitude = (0.9f + waveBoost) * (size / 32.0f);
        boolean nearEdge = fillPct < 0.03f || fillPct > 0.97f;
        // The frame's bezel masks off the outer ring of the square canvas, so the actually-visible
        // liquid window is only the middle ORB_WINDOW_TOP..ORB_WINDOW_BOTTOM band, not the full 0..1.
        // Map fillPct onto that band so 100% fill lines up with the orb actually looking full.
        float windowTop = size * ORB_WINDOW_TOP;
        float windowBottom = size * ORB_WINDOW_BOTTOM;
        float fillHeight = (windowBottom - windowTop) * fillPct;
        float baseTopY = y + windowBottom - fillHeight;

        // Back layer: a darker copy of the wave, traveling in the opposite direction, amplified, and
        // offset higher, so it peeks out above/around the front surface like the far inner wall of a
        // liquid swirling opposite to the near surface.
        float backOffset = Math.max(1.0f, size * 0.03f);
        float darken = 0.45f;
        float backR = (tint != null ? tint[0] : 1.0f) * darken;
        float backG = (tint != null ? tint[1] : 1.0f) * darken;
        float backB = (tint != null ? tint[2] : 1.0f) * darken;
        GlStateManager.color(backR, backG, backB, 1.0f);
        this.drawLiquidWaveMesh(x, y, size, baseTopY - backOffset, amplitude * 1.8f, time, true, nearEdge);

        GlStateManager.color(1.0f, 1.0f, 1.0f, 1.0f);
        if (tint != null) {
            GlStateManager.color(tint[0], tint[1], tint[2], 1.0f);
        }
        this.drawLiquidWaveMesh(x, y, size, baseTopY, amplitude, time, false, nearEdge);

        this.drawOrbBubbles(x, y, size, fillPct, time, bubbleSeed, boilIntensity);
        GlStateManager.color(1.0f, 1.0f, 1.0f, 1.0f);
    }

    /**
     * One wavy triangle-strip liquid surface, cropped bottom-up from the texture's V coordinate.
     * reverseDirection flips the sign of the spatial term (not the wave value), so the wave travels
     * across the surface in the opposite horizontal direction over time instead of just being a
     * vertical mirror of the same traveling wave - used for the back depth layer, so it reads as the
     * far inner wall of a liquid rotating opposite to the near surface rather than a static reflection.
     */
    private void drawLiquidWaveMesh(int x, int y, int size, float baseTopY, float amplitude, float time, boolean reverseDirection, boolean nearEdge) {
        Tessellator tess = Tessellator.getInstance();
        BufferBuilder buffer = tess.getBuffer();
        buffer.begin(GL11.GL_TRIANGLE_STRIP, DefaultVertexFormats.POSITION_TEX);
        for (int s = 0; s <= ORB_WAVE_SEGMENTS; s++) {
            float u = s / (float) ORB_WAVE_SEGMENTS;
            float px = x + size * u;
            float spatialPhase = u * (float) Math.PI * 3.0f;
            if (reverseDirection) spatialPhase = -spatialPhase;
            float wave = nearEdge ? 0.0f : (float) Math.sin(time * 1.7 + spatialPhase) * amplitude;
            float topY = baseTopY + wave;
            if (topY < y) topY = y;
            if (topY > y + size) topY = y + size;
            float v = (topY - y) / size;
            buffer.pos(px, topY, this.zLevel).tex(u, v).endVertex();
            buffer.pos(px, y + size, this.zLevel).tex(u, 1.0).endVertex();
        }
        tess.draw();
    }

    /**
     * A handful of small untextured quads drifting upward through the liquid, fading in/out over their
     * rise - cheap stand-in for carbonation that reinforces the "liquid" read at pixel-art scale.
     * boilIntensity (0..1) gradually pulls in more bubbles from the pool and speeds their rise, so a
     * fuller burnout orb reads as "boiling" rather than just gently bubbling.
     */
    private void drawOrbBubbles(int x, int y, int size, float fillPct, float time, float seed, float boilIntensity) {
        if (fillPct < 0.05f || size < 8) return;
        float fillHeight = size * fillPct;
        if (fillHeight < 4) return;
        float bottom = y + size;

        boilIntensity = Math.max(0.0f, Math.min(1.0f, boilIntensity));
        int activeCount = Math.round(BUBBLE_BASE_COUNT + boilIntensity * (BUBBLE_X.length - BUBBLE_BASE_COUNT));
        float speedMul = 1.0f + boilIntensity * 0.8f;

        float[] alphas = new float[activeCount];
        float[] bys = new float[activeCount];
        boolean any = false;
        for (int b = 0; b < activeCount; b++) {
            float cycle = (time * BUBBLE_SPEED[b] * speedMul + BUBBLE_PHASE[b] + seed) % 1.0f;
            float alpha = (float) Math.sin(cycle * Math.PI) * 0.35f;
            alphas[b] = alpha;
            bys[b] = bottom - cycle * (fillHeight - 3) - 2;
            if (alpha > 0.01f) any = true;
        }
        if (!any) return;

        GlStateManager.disableTexture2D();
        Tessellator tess = Tessellator.getInstance();
        BufferBuilder buffer = tess.getBuffer();
        buffer.begin(7, DefaultVertexFormats.POSITION_COLOR);
        for (int b = 0; b < activeCount; b++) {
            if (alphas[b] <= 0.01f) continue;
            float bx = x + size * BUBBLE_X[b];
            float by = bys[b];
            float bs = 1.0f + (b % 3);
            buffer.pos(bx, by + bs, this.zLevel).color(1.0f, 1.0f, 1.0f, alphas[b]).endVertex();
            buffer.pos(bx + bs, by + bs, this.zLevel).color(1.0f, 1.0f, 1.0f, alphas[b]).endVertex();
            buffer.pos(bx + bs, by, this.zLevel).color(1.0f, 1.0f, 1.0f, alphas[b]).endVertex();
            buffer.pos(bx, by, this.zLevel).color(1.0f, 1.0f, 1.0f, alphas[b]).endVertex();
        }
        tess.draw();
        GlStateManager.enableTexture2D();
        GlStateManager.color(1.0f, 1.0f, 1.0f, 1.0f);
    }

    /**
     * Bezel frame + glass shine on top of the liquid. flashPct briefly brightens the orb white (mana spent
     * on a cast, mirroring the classic bar's flash); warnPct is a slow red pulse for dangerous states
     * (overloaded mana, burnout nearing max). Both reuse the shine texture's alpha shape, additively tinted.
     */
    private void drawOrbFrameAndGloss(int x, int y, int size, float flashPct, float warnPct) {
        GlStateManager.color(1.0f, 1.0f, 1.0f, 1.0f);
        GlStateManager.tryBlendFuncSeparate(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA, GlStateManager.SourceFactor.ONE, GlStateManager.DestFactor.ZERO);
        this.mc.renderEngine.bindTexture(hud_orb_frame);
        this.drawTexturedModalRectSimple(x, y, size, size);

        this.mc.renderEngine.bindTexture(hud_orb_shine);
        this.drawTexturedModalRectSimple(x, y, size, size);

        if (flashPct > 0.0f || warnPct > 0.0f) {
            GlStateManager.tryBlendFuncSeparate(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE, GlStateManager.SourceFactor.ONE, GlStateManager.DestFactor.ZERO);
            if (flashPct > 0.0f) {
                GlStateManager.color(1.0f, 1.0f, 1.0f, flashPct * 0.55f);
                this.drawTexturedModalRectSimple(x, y, size, size);
            }
            if (warnPct > 0.0f) {
                GlStateManager.color(1.0f, 0.15f, 0.05f, warnPct * 0.5f);
                this.drawTexturedModalRectSimple(x, y, size, size);
            }
            GlStateManager.color(1.0f, 1.0f, 1.0f, 1.0f);
            GlStateManager.tryBlendFuncSeparate(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA, GlStateManager.SourceFactor.ONE, GlStateManager.DestFactor.ZERO);
        }
    }

//	private ItemStack getSpellFromStack(ItemStack stack){
//		if (stack.getItem() == ItemDefs.spell)
//			return stack;
//		else if (stack.getItem() == ItemDefs.spellBook || stack.getItem() == ItemDefs.arcaneSpellbook)
//			return ((ItemSpellBook)stack.getItem()).GetActiveItemStack(stack);
//		else
//			return null;
//	}

    private void RenderArmorStatus(int i, int j, Minecraft mc, FontRenderer fontRenderer) {
        if (!ArsMagica.config.showArmorUI())
            return;
        ScaledResolution scaledResolution = new ScaledResolution(Minecraft.getMinecraft());

        for (int slot = 0; slot < 4; ++slot) {
            if (ArmorHelper.PlayerHasArmorInSlot(mc.player, EntityEquipmentSlot.values()[5 - slot])) {
                AMVector2 position = this.getArmorSlotPosition(slot, scaledResolution.getScaledWidth(), scaledResolution.getScaledHeight());
                int blackoutTimer = AMGuiHelper.instance.getBlackoutTimer(3 - slot);
                int blackoutMaxTimer = AMGuiHelper.instance.getBlackoutTimerMax(3 - slot);
                GlStateManager.color(1.0f, 1.0f, 1.0f);
                ItemStack armor = mc.player.inventory.armorInventory.get(3 - slot);
                float lineweight = 4f;
                int barYOffset = 13; // spacing below the armor icon
                //durability
                if (armor.isItemDamaged() && armor.getMaxDamage() > 0) {
                    float pct = 1 - (float) armor.getItemDamage() / (float) armor.getMaxDamage();
                    AMGuiHelper.line2d(position.iX, position.iY + barYOffset, position.iX + 10, position.iY + barYOffset, this.zLevel + 102, lineweight, 0);

                    // Color gradient: green (full) -> yellow (half) -> red (near breaking)
                    int red, green;
                    if (pct > 0.5f) {
                        // Green to yellow: pct 1.0->0.5, red 0->255, green stays 255
                        red = (int) (255.0f * 2.0f * (1.0f - pct));
                        green = 255;
                    } else {
                        // Yellow to red: pct 0.5->0, red stays 255, green 255->0
                        red = 255;
                        green = (int) (255.0f * 2.0f * pct);
                    }
                    int color = (red << 16) | (green << 8);

                    AMGuiHelper.line2d(position.iX, position.iY + barYOffset, position.iX + (10 * pct), position.iY + barYOffset, this.zLevel + 103, lineweight, color);
                }
                //cooldown
                if (blackoutMaxTimer > 0) {
                    float pct = (float) (blackoutMaxTimer - blackoutTimer) / (float) blackoutMaxTimer;
                    AMGuiHelper.line2d(position.iX, position.iY + barYOffset + 4, position.iX + 10, position.iY + barYOffset + 4, this.zLevel + 100, lineweight, 0);
                    AMGuiHelper.line2d(position.iX, position.iY + barYOffset + 4, position.iX + (10 * pct), position.iY + barYOffset + 4, this.zLevel + 101, lineweight, 0xFF0000);
                }

                //flash
                float green = 0.5f;
                float blue = 1.0f;
                float red = 0.126f;
                float flashTimer = AMGuiHelper.instance.getFlashTimer(3 - slot);
                if (flashTimer > 0) {
                    green = 0.0f;
                    float redShift = 1.0f - red;

                    float halfFlash = AMGuiHelper.instance.flashDuration / 2;

                    if (flashTimer > halfFlash) {
                        float pct = (flashTimer - halfFlash) / halfFlash;
                        red += redShift - (redShift * pct);
                    } else {
                        float pct = flashTimer / halfFlash;
                        red += (redShift * pct);
                    }
                    GlStateManager.color(red, green, blue);
                }

                GlStateManager.pushMatrix();
                AMGuiHelper.DrawItemAtXY(mc.player.inventory.armorInventory.get(3 - slot), position.iX, position.iY, this.zLevel, 0.63f);
                GlStateManager.popMatrix();

            }
        }
        GlStateManager.color(1.0f, 1.0f, 1.0f);

        mc.renderEngine.bindTexture(new ResourceLocation(ArsMagica.MODID, "textures/gui/overlay.png"));
        AMVector2 shieldPos = this.getShiftedVector(ArsMagica.config.getManaShieldingPosition(), scaledResolution.getScaledWidth(), scaledResolution.getScaledHeight());
        int shielding = (int) EntityExtension.For(mc.player).getManaShielding();
        if (shielding <= 20) {
            for (int iter = 0; iter < shielding; iter += 2) {
                this.drawTexturedModalRect(shieldPos.iX + (iter * 8 / 2), shieldPos.iY, 0, 0, 9, 9);
            }
            for (int iter = 0; iter < shielding; iter += 2) {
                boolean half = iter + 2 > shielding && (shielding & 0x1) == 0x1;
                this.drawTexturedModalRect(shieldPos.iX + (iter * 8 / 2), shieldPos.iY, half ? 18 : 9, 0, 9, 9);
            }
        } else {
            this.drawTexturedModalRect(shieldPos.iX, shieldPos.iY, 0, 0, 9, 9);
            this.drawTexturedModalRect(shieldPos.iX, shieldPos.iY, 18, 0, 9, 9);

            mc.fontRenderer.drawString("x" + shielding, shieldPos.iX + 10, shieldPos.iY, 0x007aff);
        }
        mc.renderEngine.bindTexture(TextureMap.LOCATION_BLOCKS_TEXTURE);
    }

    private AMVector2 getArmorSlotPosition(int slot, int screenWidth, int screenHeight) {
        switch (slot) {
            case 0:
                return this.getShiftedVector(ArsMagica.config.getArmorPositionHead(), screenWidth, screenHeight);
            case 1:
                return this.getShiftedVector(ArsMagica.config.getArmorPositionChest(), screenWidth, screenHeight);
            case 2:
                return this.getShiftedVector(ArsMagica.config.getArmorPositionLegs(), screenWidth, screenHeight);
            case 3:
                return this.getShiftedVector(ArsMagica.config.getArmorPositionBoots(), screenWidth, screenHeight);
        }
        return new AMVector2(0, 0);
    }

    public void RenderAffinity(int i, int j) {
        AMVector2 affinityPos = this.getShiftedVector(ArsMagica.config.getAffinityPosition(), i, j);

        int x = affinityPos.iX;
        int y = affinityPos.iY;

        IAffinityData ad = AffinityData.For(Minecraft.getMinecraft().player);
        for (Affinity affinity : ad.getHighestAffinities()) {
            if (affinity == null || affinity == Affinities.none) continue;
            GlStateManager.color(1.0f, 1.0f, 1.0f);
            ItemStack essenceStack = AffinityShiftUtils.getEssenceForAffinity(affinity);
            AMGuiHelper.DrawIconAtXY(this.mc.getRenderItem().getItemModelMesher().getParticleIcon(essenceStack.getItem()), x, y, j, 12, 12, true);

            if (ArsMagica.config.getShowNumerics()) {
                GlStateManager.enableBlend();
                String display = String.format("%.2f%%", AffinityData.For(this.mc.player).getAffinityDepth(affinity) * 100f);
                if (x < i / 2)
                    Minecraft.getMinecraft().fontRenderer.drawString(display, x + 14, y + 2, affinity.getColor());
                else
                    Minecraft.getMinecraft().fontRenderer.drawString(display, x - 2 - Minecraft.getMinecraft().fontRenderer.getStringWidth(display), y + 2, affinity.getColor());
            }
            y += 15;
        }
    }

    public void RenderContingency(int i, int j) {

        AMVector2 contingencyPos = this.getShiftedVector(ArsMagica.config.getContingencyPosition(), i, j);
        Minecraft.getMinecraft().renderEngine.bindTexture(TextureMap.LOCATION_BLOCKS_TEXTURE);
        TextureAtlasSprite icon = null;
        ContingencyType type = EntityExtension.For(Minecraft.getMinecraft().player).getContingencyType();
        switch (type) {
            case DAMAGE:
                icon = SpellIconManager.INSTANCE.getSprite("arsmagica2:contingency_damage");
                break;
            case FALL:
                icon = SpellIconManager.INSTANCE.getSprite("arsmagica2:contingency_fall");
                break;
            case HEALTH:
                icon = SpellIconManager.INSTANCE.getSprite("arsmagica2:contingency_health");
                break;
            case FIRE:
                icon = SpellIconManager.INSTANCE.getSprite("arsmagica2:contingency_fire");
                break;
            case DEATH:
                icon = SpellIconManager.INSTANCE.getSprite("arsmagica2:contingency_death");
                break;
            case NULL:
            default:
                return;
        }
        this.DrawIconAtXY(icon, "items", contingencyPos.iX, contingencyPos.iY, 16, 16, true);
    }

//	public void RenderBuffs(int i, int j){
//
//		if (!ArsMagica2.config.getShowBuffs()){
//			return;
//		}
//
//		int barWidth = i / 8;
//
//		AMVector2 posBuffStart = getShiftedVector(ArsMagica2.config.getPositiveBuffsPosition(), i, j);
//		AMVector2 negBuffStart = getShiftedVector(ArsMagica2.config.getNegativeBuffsPosition(), i, j);
//
//		int positive_buff_x = posBuffStart.iX;
//		int positive_buff_y = posBuffStart.iY;
//
//		int negative_buff_x = negBuffStart.iX;
//		int negative_buff_y = negBuffStart.iY;
//		for (PotionEffect pe : getPotionEffectsByTimeRemaining()){
//			this.mc.renderEngine.bindTexture(inventory);
//
//			int potionID = pe.getPotionID();
//			if (potionID < 0 || potionID >= Potion.potionTypes.length)
//				continue;
//
//			Potion potion = Potion.potionTypes[potionID];
//
//			if (potion == null)
//				continue;
//
//			if (potion.isBadEffect()){
//				if (potion.hasStatusIcon()){
//					int l = potion.getStatusIconIndex();
//					if (pe.getDuration() < 100){
//						GL11.glColor4f(1.0f, 1.0f, 1.0f, AMGuiHelper.instance.fastFlashAlpha);
//					}else if (pe.getDuration() < 200){
//						GL11.glColor4f(1.0f, 1.0f, 1.0f, AMGuiHelper.instance.slowFlashAlpha);
//					}
//					this.drawTexturedModalRect_Classic(negative_buff_x, negative_buff_y, 0 + l % 8 * 18, 198 + l / 8 * 18, 10, 10, 18, 18);
//					GL11.glColor4f(1.0f, 1.0f, 1.0f, 1.0f);
//					negative_buff_x -= 12;
//					if (negative_buff_x <= negBuffStart.iX - 48){
//						negative_buff_x = negBuffStart.iX;
//						negative_buff_y += 12;
//					}
//				}
//			}else{
//				this.mc.renderEngine.bindTexture(inventory);
//				if (potion.hasStatusIcon()){
//					int l = potion.getStatusIconIndex();
//					if (pe.getDuration() < 100){
//						GL11.glColor4f(1.0f, 1.0f, 1.0f, AMGuiHelper.instance.fastFlashAlpha);
//					}else if (pe.getDuration() < 200){
//						GL11.glColor4f(1.0f, 1.0f, 1.0f, AMGuiHelper.instance.slowFlashAlpha);
//					}
//					this.drawTexturedModalRect_Classic(positive_buff_x, positive_buff_y, 0 + l % 8 * 18, 198 + l / 8 * 18, 10, 10, 18, 18);
//					GL11.glColor4f(1.0f, 1.0f, 1.0f, 1.0f);
//					positive_buff_x += 12;
//					if (positive_buff_x >= posBuffStart.iX + 48){
//						positive_buff_x = posBuffStart.iX;
//						positive_buff_y += 12;
//					}
//				}
//			}
//		}
//	}

    public static final int XP_BAR_WIDTH = 182;
    public static final int XP_BAR_HEIGHT = 5;
    // Bar top sits 55px above the screen bottom: clear of the hotbar, vanilla XP bar, health and armour rows.
    private static final int XP_BAR_BOTTOM_OFFSET = 55;
    private static final int XP_NUMERIC_GAP = 10;

    /** Top-left of the magic XP bar: centred above the hotbar unless the player has moved it. */
    public static AMVector2 getXPBarPosition(int screenWidth, int screenHeight) {
        AMVector2 configured = ArsMagica.config.getXPBarPosition();
        if (AMConfig.isAutoPosition(configured))
            return new AMVector2(screenWidth / 2 - XP_BAR_WIDTH / 2, screenHeight - XP_BAR_BOTTOM_OFFSET);
        return new AMVector2(Math.round(configured.x * screenWidth), Math.round(configured.y * screenHeight));
    }

    public static String getXPText() {
        IEntityExtension props = EntityExtension.For(Minecraft.getMinecraft().player);
        return I18n.format("am2.gui.xp") + ": " + (int) (props.getCurrentXP() * 100) + "/" + (int) (props.getMaxXP() * 100);
    }

    public static String getLevelText() {
        return String.valueOf(EntityExtension.For(Minecraft.getMinecraft().player).getCurrentLevel());
    }

    private static final int MAGIC_LEVEL_COLOR = 0x2080FF;
    private static final int LEVEL_GAP = 2;

    /** Top-left of the magic level number: centred just under the XP bar unless the player has moved it. */
    public static AMVector2 getLevelPosition(int screenWidth, int screenHeight, int textWidth) {
        AMVector2 configured = ArsMagica.config.getLevelPosition();
        if (AMConfig.isAutoPosition(configured)) {
            AMVector2 bar = getXPBarPosition(screenWidth, screenHeight);
            return new AMVector2(bar.iX + XP_BAR_WIDTH / 2 - textWidth / 2, bar.iY + XP_BAR_HEIGHT + LEVEL_GAP);
        }
        // a moved level number is stored by its centre, as it always has been
        return new AMVector2(Math.round(configured.x * screenWidth) - textWidth / 2, Math.round(configured.y * screenHeight));
    }

    /** Top-left of the XP text: centred over the XP bar (wherever it is) unless the player has moved it. */
    public static AMVector2 getXPNumericPosition(int screenWidth, int screenHeight, int textWidth) {
        AMVector2 configured = ArsMagica.config.getXPNumericPosition();
        if (AMConfig.isAutoPosition(configured)) {
            AMVector2 bar = getXPBarPosition(screenWidth, screenHeight);
            return new AMVector2(bar.iX + XP_BAR_WIDTH / 2 - textWidth / 2, bar.iY - XP_NUMERIC_GAP);
        }
        return new AMVector2(Math.round(configured.x * screenWidth), Math.round(configured.y * screenHeight));
    }

    public void RenderMagicXP(int i, int j) {
        IEntityExtension props = EntityExtension.For(Minecraft.getMinecraft().player);
        if (props.getCurrentLevel() > 0) {
            GlStateManager.enableBlend();
            AMVector2 position = getXPBarPosition(i, j);
            AMVector2 dimensions = new AMVector2(XP_BAR_WIDTH, XP_BAR_HEIGHT);
            Minecraft.getMinecraft().renderEngine.bindTexture(mc_gui);
            GlStateManager.color(0.5f, 0.5f, 1.0f, ArsMagica.config.showXPAlways() ? 1.0f : AMGuiHelper.instance.getMagicXPBarAlpha());

            //base XP bar
            this.drawTexturedModalRect_Classic(position.iX, position.iY, 0, 64, dimensions.iX, dimensions.iY, dimensions.iX, dimensions.iY);

            if (props.getCurrentXP() > 0) {
                float pctXP = props.getCurrentXP() / props.getMaxXP();
                if (pctXP > 1)
                    pctXP = 1;
                int width = (int) ((dimensions.iX + 1) * pctXP);
                this.drawTexturedModalRect_Classic(position.iX, position.iY, 0, 69, width, dimensions.iY, width, dimensions.iY);
            }

            if (ArsMagica.config.getShowNumerics() && (ArsMagica.config.showXPAlways() || AMGuiHelper.instance.getMagicXPBarAlpha() > 0)) {
                String xpStr = getXPText();
                AMVector2 numericPos = getXPNumericPosition(i, j, Minecraft.getMinecraft().fontRenderer.getStringWidth(xpStr));
                Minecraft.getMinecraft().fontRenderer.drawString(xpStr, numericPos.iX, numericPos.iY, 0x999999);
            }
        }
    }

//	private ArrayList<PotionEffect> getPotionEffectsByTimeRemaining(){
//		Iterator i = mc.player.getActivePotionEffects().iterator();
//		ArrayList<PotionEffect> potions = new ArrayList<PotionEffect>();
//
//		while (i.hasNext())
//			potions.add((PotionEffect)i.next());
//
//		Collections.sort(potions, durationComparator);
//		return potions;
//	}

    public void drawTexturedModalRect_Classic(int par1, int par2, int par3, int par4, int par5, int par6) {
        float var7 = 0.00390625F;
        float var8 = 0.00390625F;

        Tessellator var9 = Tessellator.getInstance();
        var9.getBuffer().begin(7, DefaultVertexFormats.POSITION_TEX);
        var9.getBuffer().pos(par1 + 0, par2 + par6, this.zLevel).tex((par3 + 0) * var7, (par4 + par6) * var8).endVertex();
        var9.getBuffer().pos(par1 + par5, par2 + par6, this.zLevel).tex((par3 + par5) * var7, (par4 + par6) * var8).endVertex();
        var9.getBuffer().pos(par1 + par5, par2 + 0, this.zLevel).tex((par3 + par5) * var7, (par4 + 0) * var8).endVertex();
        var9.getBuffer().pos(par1 + 0, par2 + 0, this.zLevel).tex((par3 + 0) * var7, (par4 + 0) * var8).endVertex();
        var9.draw();
    }

    /**
     * Draw a section of the currently bound texture to the screen.
     *
     * @param dst_x      The x coordinate on the screen to draw to
     * @param dst_y      The y coordinate on the screen to draw to
     * @param src_x      The x coordinate on the texture to pull from
     * @param src_y      The y coordinate on the texture to pull from
     * @param dst_width  The width on screen to draw
     * @param dst_height The height on screen to draw
     * @param src_width  The width of the texture section
     * @param src_height The height of the texture section
     */
    public void drawTexturedModalRect_Classic(float dst_x, float dst_y, float src_x, float src_y, float dst_width, float dst_height, float src_width, float src_height) {
        float var7 = 0.00390625F;
        float var8 = 0.00390625F;

        Tessellator var9 = Tessellator.getInstance();
        var9.getBuffer().begin(7, DefaultVertexFormats.POSITION_TEX);
        var9.getBuffer().pos(dst_x + 0, dst_y + dst_height, this.zLevel).tex((src_x + 0) * var7, (src_y + src_height) * var8).endVertex();
        var9.getBuffer().pos(dst_x + dst_width, dst_y + dst_height, this.zLevel).tex((src_x + src_width) * var7, (src_y + src_height) * var8).endVertex();
        var9.getBuffer().pos(dst_x + dst_width, dst_y + 0, this.zLevel).tex((src_x + src_width) * var7, (src_y + 0) * var8).endVertex();
        var9.getBuffer().pos(dst_x + 0, dst_y + 0, this.zLevel).tex((src_x + 0) * var7, (src_y + 0) * var8).endVertex();
        var9.draw();
    }

    @Override
    public void drawTexturedModalRect(int par1, int par2, int par3, int par4, int par5, int par6) {
        float f = 1f / 256f;
        float var9 = par3 * f;
        float var10 = (par3 + par5) * f;
        float var11 = par4 * f;
        float var12 = (par4 + par5) * f;

        Tessellator var8 = Tessellator.getInstance();
        //GL11.glColor4f(1.0f, 1.0f, 1.0f, 1.0F);
        var8.getBuffer().begin(7, DefaultVertexFormats.POSITION_TEX_NORMAL);
        var8.getBuffer().pos(par1 + 0, par2 + par6, this.zLevel).tex(var9, var12).normal(0.0F, 1.0F, 0.0F).endVertex();
        var8.getBuffer().pos(par1 + par5, par2 + par6, this.zLevel).tex(var10, var12).normal(0.0F, 1.0F, 0.0F).endVertex();
        var8.getBuffer().pos(par1 + par5, par2 + 0, this.zLevel).tex(var10, var11).normal(0.0F, 1.0F, 0.0F).endVertex();
        var8.getBuffer().pos(par1 + 0, par2 + 0, this.zLevel).tex(var9, var11).normal(0.0F, 1.0F, 0.0F).endVertex();
        var8.draw();
    }

    private void DrawIconAtXY(TextureAtlasSprite icon, String base, float x, float y, boolean semitransparent) {
        Minecraft.getMinecraft().renderEngine.bindTexture(TextureMap.LOCATION_BLOCKS_TEXTURE);
        this.DrawIconAtXY(icon, base, x, y, 16, 16, semitransparent);
    }

    private void DrawIconAtXY(TextureAtlasSprite IIcon, String base, float x, float y, int w, int h, boolean semitransparent) {
        if (IIcon == null) return;
        Minecraft.getMinecraft().renderEngine.bindTexture(TextureMap.LOCATION_BLOCKS_TEXTURE);
        Tessellator tessellator = Tessellator.getInstance();
        tessellator.getBuffer().begin(7, DefaultVertexFormats.POSITION_TEX);
        tessellator.getBuffer().pos(x, y + h, this.zLevel).tex(IIcon.getMinU(), IIcon.getMaxV()).endVertex();
        tessellator.getBuffer().pos(x + w, y + h, this.zLevel).tex(IIcon.getMaxU(), IIcon.getMaxV()).endVertex();
        tessellator.getBuffer().pos(x + w, y, this.zLevel).tex(IIcon.getMaxU(), IIcon.getMinV()).endVertex();
        tessellator.getBuffer().pos(x, y, this.zLevel).tex(IIcon.getMinU(), IIcon.getMinV()).endVertex();
        tessellator.draw();
    }

    private void DrawPartialIconAtXY(TextureAtlasSprite IIcon, float pct_x, float pct_y, float x, float y, float w, float h, boolean semitransparent) {
        Minecraft.getMinecraft().renderEngine.bindTexture(TextureMap.LOCATION_BLOCKS_TEXTURE);
        if (IIcon == null) return;

        Tessellator tessellator = Tessellator.getInstance();
        tessellator.getBuffer().begin(7, DefaultVertexFormats.POSITION_TEX);

        tessellator.getBuffer().pos(x, y + (h * pct_y), this.zLevel).tex(IIcon.getMinU(), IIcon.getMaxV()).endVertex();
        tessellator.getBuffer().pos(x + (w * pct_x), y + (h * pct_y), this.zLevel).tex(IIcon.getMaxU(), IIcon.getMaxV()).endVertex();
        tessellator.getBuffer().pos(x + (w * pct_x), y, this.zLevel).tex(IIcon.getMaxU(), IIcon.getMinV()).endVertex();
        tessellator.getBuffer().pos(x, y, this.zLevel).tex(IIcon.getMinU(), IIcon.getMinV()).endVertex();

        tessellator.draw();
    }

    private void drawTexturedModalRectSimple(int x, int y, int width, int height) {
        // Draw a full texture using normalized UV coordinates (0-1 range)
        Tessellator tessellator = Tessellator.getInstance();
        BufferBuilder buffer = tessellator.getBuffer();
        buffer.begin(7, DefaultVertexFormats.POSITION_TEX);
        buffer.pos(x, y + height, this.zLevel).tex(0, 1).endVertex();
        buffer.pos(x + width, y + height, this.zLevel).tex(1, 1).endVertex();
        buffer.pos(x + width, y, this.zLevel).tex(1, 0).endVertex();
        buffer.pos(x, y, this.zLevel).tex(0, 0).endVertex();
        tessellator.draw();
    }

    private void drawTexturedModalRectPartial(int x, int y, int width, int height, float progressPct) {
        // Draw a partial texture (left to right) using normalized UV coordinates
        Tessellator tessellator = Tessellator.getInstance();
        BufferBuilder buffer = tessellator.getBuffer();
        buffer.begin(7, DefaultVertexFormats.POSITION_TEX);
        buffer.pos(x, y + height, this.zLevel).tex(0, 1).endVertex();
        buffer.pos(x + width, y + height, this.zLevel).tex(progressPct, 1).endVertex();
        buffer.pos(x + width, y, this.zLevel).tex(progressPct, 0).endVertex();
        buffer.pos(x, y, this.zLevel).tex(0, 0).endVertex();
        tessellator.draw();
    }

    /**
     * Draw a 9-slice texture with pixel-perfect tiling (no stretching/compression).
     * Original texture is 100x10 with 1px border on all sides.
     * When the target size differs from 100x10, the center is tiled/cropped at 1:1 pixel ratio.
     *
     * @param x            Screen X position
     * @param y            Screen Y position
     * @param targetWidth  Desired width (minimum 2 for borders)
     * @param targetHeight Desired height (minimum 2 for borders)
     */
    private void drawTexturedModalRect9Slice(int x, int y, int targetWidth, int targetHeight) {
        drawTexturedModalRect9SliceTiled(x, y, targetWidth, targetHeight, targetWidth);
    }

    /**
     * Draw a 9-slice texture with pixel-perfect tiling, clipped to show only a percentage.
     * Used for the fill bars that need to clip horizontally based on progress.
     *
     * @param x            Screen X position
     * @param y            Screen Y position
     * @param targetWidth  Full desired width
     * @param targetHeight Desired height
     * @param progressPct  Percentage to show (0.0 to 1.0)
     */
    private void drawTexturedModalRect9SlicePartial(int x, int y, int targetWidth, int targetHeight, float progressPct) {
        if (progressPct <= 0) return;
        int clipWidth = Math.min((int) Math.ceil(targetWidth * progressPct), targetWidth);
        if (clipWidth < 1) return;
        drawTexturedModalRect9SliceTiled(x, y, targetWidth, targetHeight, clipWidth);
    }

    /**
     * Core 9-slice renderer with pixel-perfect tiling and optional horizontal clipping.
     * Each texel maps to exactly one screen pixel. Centers are tiled when larger
     * than the source texture, or cropped when smaller. No stretching occurs.
     *
     * @param x            Screen X position
     * @param y            Screen Y position
     * @param targetWidth  Full bar width
     * @param targetHeight Full bar height
     * @param clipWidth    How many pixels wide to actually draw (for partial fill)
     */
    private void drawTexturedModalRect9SliceTiled(int x, int y, int targetWidth, int targetHeight, int clipWidth) {
        if (targetWidth < 2 || targetHeight < 2 || clipWidth < 1) return;

        final float TEX_W = 100.0f;
        final float TEX_H = 10.0f;
        final int BORDER = 1;
        final int CENTER_SRC_W = (int) (TEX_W - 2 * BORDER); // 98
        final int CENTER_SRC_H = (int) (TEX_H - 2 * BORDER); // 8

        // UV coordinates for the 9-slice regions
        float uBorderL = BORDER / TEX_W;          // 0.01
        float uBorderR = (TEX_W - BORDER) / TEX_W; // 0.99
        float vBorderT = BORDER / TEX_H;           // 0.1
        float vBorderB = (TEX_H - BORDER) / TEX_H; // 0.9

        boolean fullBar = (clipWidth >= targetWidth);
        int rightBorder = fullBar ? BORDER : 0;
        int centerDstW = clipWidth - BORDER - rightBorder;
        int centerDstH = targetHeight - 2 * BORDER;
        if (centerDstW < 0) centerDstW = 0;
        if (centerDstH < 0) centerDstH = 0;

        // Screen coordinates for the border edges
        int sx1 = x + BORDER;           // left border ends
        int sy1 = y + BORDER;           // top border ends
        int sy2 = y + targetHeight - BORDER; // bottom border starts
        int rx = x + targetWidth - BORDER;   // right border starts (only used when full)

        Tessellator tessellator = Tessellator.getInstance();
        BufferBuilder buffer = tessellator.getBuffer();
        buffer.begin(7, DefaultVertexFormats.POSITION_TEX);

        // --- Left border column (1px wide) ---
        if (clipWidth >= BORDER) {
            // Top-left corner
            nineSliceQuad(buffer, x, y, BORDER, BORDER, 0, 0, uBorderL, vBorderT);
            // Left edge (tiled vertically)
            addTiledQuads(buffer, x, sy1, BORDER, centerDstH, 0, vBorderT, BORDER, CENTER_SRC_H, TEX_W, TEX_H);
            // Bottom-left corner
            nineSliceQuad(buffer, x, sy2, BORDER, BORDER, 0, vBorderB, uBorderL, 1.0f);
        }

        // --- Center columns (tiled horizontally and vertically) ---
        if (centerDstW > 0) {
            // Top edge
            addTiledQuads(buffer, sx1, y, centerDstW, BORDER, uBorderL, 0, CENTER_SRC_W, BORDER, TEX_W, TEX_H);
            // Center fill
            addTiledQuads(buffer, sx1, sy1, centerDstW, centerDstH, uBorderL, vBorderT, CENTER_SRC_W, CENTER_SRC_H, TEX_W, TEX_H);
            // Bottom edge
            addTiledQuads(buffer, sx1, sy2, centerDstW, BORDER, uBorderL, vBorderB, CENTER_SRC_W, BORDER, TEX_W, TEX_H);
        }

        // --- Right border column (1px wide, only when fully filled) ---
        if (fullBar) {
            // Top-right corner
            nineSliceQuad(buffer, rx, y, BORDER, BORDER, uBorderR, 0, 1.0f, vBorderT);
            // Right edge (tiled vertically)
            addTiledQuads(buffer, rx, sy1, BORDER, centerDstH, uBorderR, vBorderT, BORDER, CENTER_SRC_H, TEX_W, TEX_H);
            // Bottom-right corner
            nineSliceQuad(buffer, rx, sy2, BORDER, BORDER, uBorderR, vBorderB, 1.0f, 1.0f);
        }

        tessellator.draw();
    }

    /**
     * Add a single quad to the buffer builder for 9-slice rendering.
     */
    private void nineSliceQuad(BufferBuilder buffer, int x, int y, int w, int h, float u1, float v1, float u2, float v2) {
        buffer.pos(x, y + h, this.zLevel).tex(u1, v2).endVertex();
        buffer.pos(x + w, y + h, this.zLevel).tex(u2, v2).endVertex();
        buffer.pos(x + w, y, this.zLevel).tex(u2, v1).endVertex();
        buffer.pos(x, y, this.zLevel).tex(u1, v1).endVertex();
    }

    /**
     * Tile a texture sub-region across a screen rectangle at 1:1 pixel ratio.
     * When the screen area is smaller than the source, only a portion of the texture is shown (cropped).
     * When larger, the source pattern repeats (tiled).
     *
     * @param buffer    BufferBuilder to append quads to
     * @param screenX   Screen X start
     * @param screenY   Screen Y start
     * @param screenW   Screen width to fill
     * @param screenH   Screen height to fill
     * @param srcU      UV X start of the source region
     * @param srcV      UV Y start of the source region
     * @param srcTexW   Source region width in texels
     * @param srcTexH   Source region height in texels
     * @param texTotalW Total texture width in pixels
     * @param texTotalH Total texture height in pixels
     */
    private void addTiledQuads(BufferBuilder buffer, int screenX, int screenY, int screenW, int screenH,
                               float srcU, float srcV, int srcTexW, int srcTexH, float texTotalW, float texTotalH) {
        if (screenW <= 0 || screenH <= 0) return;
        int curX = 0;
        while (curX < screenW) {
            int tileW = Math.min(srcTexW, screenW - curX);
            float uEnd = srcU + tileW / texTotalW;
            int curY = 0;
            while (curY < screenH) {
                int tileH = Math.min(srcTexH, screenH - curY);
                float vEnd = srcV + tileH / texTotalH;
                nineSliceQuad(buffer, screenX + curX, screenY + curY, tileW, tileH, srcU, srcV, uEnd, vEnd);
                curY += tileH;
            }
            curX += tileW;
        }
    }

    private AMVector2 getShiftedVector(AMVector2 configVec, int screenWidth, int screenHeight) {
        int x = (int) Math.round(configVec.x * screenWidth);
        int y = (int) Math.round(configVec.y * screenHeight);

        return new AMVector2(x, y);
    }

    class PotionEffectDurationComparator implements Comparator<PotionEffect> {


        public PotionEffectDurationComparator() {
        }

        @Override
        public int compare(PotionEffect o1, PotionEffect o2) {
            if (o1.getDuration() < o2.getDuration()) return -1;
            else if (o1.getDuration() > o2.getDuration()) return 1;
            else return 0;
        }

    }

    @SideOnly(Side.CLIENT)
    @SubscribeEvent
    public void onItemTooltip(ItemTooltipEvent e) {
        if (e.getItemStack().getItem() instanceof ItemBlock) {
            if (((ItemBlock) e.getItemStack().getItem()).getBlock() instanceof BlockManaBattery)
                if (e.getItemStack().getTagCompound() != null) {
                    float charge = e.getItemStack().getTagCompound().getFloat("mana_battery_charge");
                    PowerTypes powerType = PowerTypes.getByID(e.getItemStack().getTagCompound().getInteger("mana_battery_powertype"));
                    e.getToolTip().add(String.format("\u00A7r\u00A79Contains \u00A75%.2f %s%s \u00A79etherium", charge, powerType.getChatColor(), powerType.name()));
                }
        }
    }
}
