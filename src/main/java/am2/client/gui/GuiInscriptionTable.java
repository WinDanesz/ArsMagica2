package am2.client.gui;

import am2.ArsMagica;
import am2.api.ArsMagicaAPI;
import am2.api.extensions.ISkillData;
import am2.api.SpellRegistryHelper;
import am2.api.skill.Skill;
import am2.api.spell.*;
import am2.client.gui.controls.GuiButtonVariableDims;
import am2.client.texture.SpellIconManager;
import am2.common.blocks.tileentity.TileEntityInscriptionTable;
import am2.common.compat.electroblob.EBWizardryCompatBootstrap;
import am2.common.container.ContainerInscriptionTable;
import am2.common.extensions.SkillData;
import am2.common.registry.AMItems;
import am2.common.spell.SpellRecipeStats;
import am2.common.spell.SpellValidator.ValidationResult;
import am2.common.spell.modifier.IEBWizExclusive;
import am2.common.spell.modifier.MissingModifier;
import am2.common.spell.shape.MissingShape;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiTextField;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.I18n;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;

import javax.annotation.Nullable;
import java.io.IOException;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Locale;

/**
 * The Inscription Table screen: a wooden desk with the known spell parts on the left and an open
 * book on the right holding the spell name, the shape groups, the main recipe and a status box.
 *
 * <p>Every position below is relative to the GUI's top-left corner and matches the 512x512 texture
 * {@code textures/gui/inscription_table_gui.png}. Slot positions in {@link ContainerInscriptionTable}
 * must match {@link #BOOK_SLOT_X}/{@link #BOOK_SLOT_Y}, {@link #EBWIZ_SLOT_X}/{@link #EBWIZ_SLOT_Y}
 * and the inventory panel.
 */
public class GuiInscriptionTable extends GuiContainer {

    private static final ResourceLocation TEXTURE = new ResourceLocation(ArsMagica.MODID, "textures/gui/inscription_table_gui.png");
    private static final float TEX_SIZE = 512f;

    // ---- Overall size: fits a 1080p screen at the Auto GUI scale (480x270) ----
    private static final int GUI_W = 444, GUI_H = 265;
    private static final int DESK_W = 444, DESK_H = 178;
    private static final int INV_X = 134, INV_Y = 178, INV_W = 176, INV_H = 87;
    private static final int BOOK_X = 116, BOOK_Y = 18, BOOK_W = 322, BOOK_H = 154;

    // ---- Parts palette (left panel) ----
    private static final int SEARCH_X = 11, SEARCH_Y = 23, SEARCH_W = 98, SEARCH_H = 10;
    private static final int TAB_X = 10, TAB_Y = 38, TAB_PITCH = 19, TAB_SIZE = 18;
    /** Grid/list view toggle: the last button in the tab column, below the four filter tabs. */
    private static final int VIEW_TAB_Y = TAB_Y + 4 * TAB_PITCH;
    private static final int GRID_X = 30, GRID_Y = 38, GRID_COLS = 4, GRID_ROWS = 7;
    private static final int LIST_TEXT_X = GRID_X + 19, LIST_TEXT_W = GRID_COLS * 18 - 19;
    private static final int STEP = 18;
    private static final int SCROLL_X = 104, SCROLL_Y = 38, SCROLL_W = 6, SCROLL_H = GRID_ROWS * STEP, THUMB_H = 15;

    // ---- Book: name, book slot and buttons ----
    private static final int NAME_X = 128, NAME_Y = 25, NAME_W = 140, NAME_H = 10;
    private static final int BOOK_SLOT_X = 125, BOOK_SLOT_Y = 41;
    private static final int BUTTON_Y = 39, BUTTON_H = 20;
    private static final int CLEAR_X = 145, CLEAR_W = 32;
    private static final int MAKE_X = 180, MAKE_W = 56;

    // ---- Book: status box ----
    private static final int STATUS_X = 282, STATUS_Y = 22, STATUS_W = 150, STATUS_H = 42;
    private static final int STATUS_LINES = 3;

    // ---- Book: shape groups ----
    private static final int LABEL_X = 124;
    private static final int GROUP_LABEL_Y = 66;
    private static final int GROUP_X = 124, GROUP_Y = 75, GROUP_PITCH = 62, GROUP_W = 58, GROUP_H = 40;
    private static final int VISIBLE_GROUPS = 5, GROUP_SLOTS = 4;
    private static final int GROUP_SLOT_DX = 19, GROUP_SLOT_DY = 2;
    private static final int GROUP_ARROW_Y = 65, GROUP_LEFT_X = 410, GROUP_RIGHT_X = 421;

    // ---- Book: main recipe ----
    private static final int RECIPE_LABEL_Y = 118;
    private static final int RECIPE_X = 203, RECIPE_Y = 127, RECIPE_W = 148, RECIPE_H = 40;
    private static final int RECIPE_SLOT_X = 205, RECIPE_SLOT_Y = 129, RECIPE_COLS = 8, RECIPE_ROWS = 2;
    private static final int RECIPE_ARROW_X = 354, RECIPE_UP_Y = 129, RECIPE_DOWN_Y = 156;

    // ---- Book in Electroblob's Wizardry mode: bound spell panel in place of the shape groups ----
    private static final int EBWIZ_PANEL_X = 124, EBWIZ_PANEL_Y = 66, EBWIZ_PANEL_W = 306, EBWIZ_PANEL_H = 50;
    private static final int EBWIZ_SLOT_X = 351, EBWIZ_SLOT_Y = 95;
    private static final int EBWIZ_MAKE_X = 372, EBWIZ_MAKE_Y = 93;

    // ---- Texture coordinates ----
    private static final int U_INV = 0, V_INV = 180;
    private static final int U_EBWIZ_BOOK = 0, V_EBWIZ_BOOK = 270;
    private static final int U_EBWIZ_PANEL = 0, V_EBWIZ_PANEL = 430;
    private static final int U_PARCH_SLOT = 448, U_VANILLA_SLOT = 466, V_SLOT = 0;
    private static final int U_GROUP = 448, V_GROUP = 20, V_GROUP_LOCKED = 62;
    private static final int U_LOCK = 448, V_LOCK = 104, LOCK_W = 10, LOCK_H = 12;
    private static final int U_TAB = 448, U_TAB_SELECTED = 466, V_TAB = 120;
    private static final int U_ALL_GLYPH = 484, V_ALL_GLYPH = 120, ALL_GLYPH_SIZE = 12;
    private static final int U_LIST_GLYPH = 496, V_LIST_GLYPH = 120;
    private static final int U_THUMB = 448, U_THUMB_OFF = 454, V_THUMB = 140;
    private static final int U_STONE_SLOT = 484, V_STONE_SLOT = 140;
    private static final int U_ARROW_LEFT = 448, U_ARROW_RIGHT = 457, U_ARROW_UP = 466, U_ARROW_DOWN = 475, V_ARROW = 160, ARROW_SIZE = 9;
    private static final int U_ICON_WARN = 448, U_ICON_OK = 457, U_ICON_INFO = 466, V_STATUS_ICON = 172, STATUS_ICON_SIZE = 9;
    private static final int U_RECIPE = 178, V_RECIPE = 180;

    // ---- Text colours ----
    private static final int TITLE_COLOR = 0xF3E2BC;
    private static final int LABEL_COLOR = 0x4A2F1A;
    private static final int LIST_TEXT_COLOR = 0xE8DCC4;
    private static final int LIST_TEXT_DIM_COLOR = 0x6E6070;
    private static final int LIST_TEXT_READONLY_COLOR = 0xE0A0A0;
    private static final int HINT_COLOR = 0x8A6E44;
    private static final int NAME_COLOR = 0x3B2A1A;
    private static final int EBWIZ_TEXT_COLOR = 0x1E3150;
    private static final int EBWIZ_HINT_COLOR = 0x50607A;

    private enum Filter {
        ALL("am2.gui.filter.all", null),
        SHAPES("am2.gui.filter.shapes", "arsmagica2:projectile"),
        COMPONENTS("am2.gui.filter.components", "arsmagica2:fire_damage"),
        MODIFIERS("am2.gui.filter.modifiers", "arsmagica2:damage");

        final String langKey;
        @Nullable
        final String iconSkill;

        Filter(String langKey, @Nullable String iconSkill) {
            this.langKey = langKey;
            this.iconSkill = iconSkill;
        }
    }

    private enum StatusKind {
        NEUTRAL(332, 180, U_ICON_INFO, 0x4A2F1A),
        ERROR(178, 222, U_ICON_WARN, 0x6B2A00),
        OK(332, 222, U_ICON_OK, 0x2F4F10);

        final int u, v, iconU, headerColor;

        StatusKind(int u, int v, int iconU, int headerColor) {
            this.u = u;
            this.v = v;
            this.iconU = iconU;
            this.headerColor = headerColor;
        }
    }

    private final EntityPlayer usingPlayer;
    private final ContainerInscriptionTable container;
    private final ArrayList<String> knownShapes;
    private final ArrayList<String> knownComponents;
    private final ArrayList<String> knownModifiers;

    private GuiTextField searchBar;
    private GuiTextField nameBar;
    /** Default name offered for the current parts, shown in the empty name field; empty when there is none. */
    private String suggestedName = "";
    private GuiButtonVariableDims createSpellButton;
    private GuiButtonVariableDims clearPartsButton;

    private Filter filter = Filter.ALL;
    /** Parts shown as a list of icon + name rows instead of a grid. Kept while the game runs. */
    private static boolean listView = false;
    private int paletteScroll;
    private int recipeScroll;
    private int groupScroll;
    private boolean draggingScrollbar;

    @Nullable
    private SpellPart draggedPart;

    private ValidationResult result;
    private ValidationResult cachedResult;
    private int lastRecipeHash;
    @Nullable
    private SpellRecipeStats stats;

    private StatusKind statusKind = StatusKind.NEUTRAL;
    private String statusHeader = "";
    private final List<String> statusLines = new ArrayList<>();
    private final List<String> statusTooltip = new ArrayList<>();

    private final List<String> tooltip = new ArrayList<>();
    private int relMouseX, relMouseY;

    private boolean wasEBWizMode;

    public GuiInscriptionTable(InventoryPlayer playerInventory, TileEntityInscriptionTable table) {
        super(new ContainerInscriptionTable(table, playerInventory));
        this.container = (ContainerInscriptionTable) this.inventorySlots;
        this.usingPlayer = playerInventory.player;
        this.xSize = GUI_W;
        this.ySize = GUI_H;

        ISkillData skills = SkillData.For(this.usingPlayer);
        this.knownShapes = skills.getKnownShapes();
        this.knownComponents = skills.getKnownComponents();
        this.knownModifiers = skills.getKnownModifiers();
    }

    @Override
    public boolean doesGuiPauseGame() {
        return false;
    }

    @Override
    public void initGui() {
        super.initGui();
        Keyboard.enableRepeatEvents(true);

        searchBar = new GuiTextField(0, fontRenderer, SEARCH_X, SEARCH_Y, SEARCH_W, SEARCH_H);
        nameBar = new GuiTextField(1, ShadowlessFontRenderer.create(mc), NAME_X, NAME_Y, NAME_W, NAME_H);
        nameBar.setEnableBackgroundDrawing(false);
        nameBar.setTextColor(NAME_COLOR);
        nameBar.setText(container.getSpellName());

        clearPartsButton = new GuiButtonVariableDims(3, guiLeft + CLEAR_X, guiTop + BUTTON_Y, I18n.format("am2.gui.clearSpell"));
        clearPartsButton.setDimensions(CLEAR_W, BUTTON_H);
        createSpellButton = new GuiButtonVariableDims(0, guiLeft + MAKE_X, guiTop + BUTTON_Y, I18n.format("am2.gui.makeSpell"));
        createSpellButton.setDimensions(MAKE_W, BUTTON_H);
        buttonList.add(clearPartsButton);
        buttonList.add(createSpellButton);

        wasEBWizMode = isEBWizMode();
        if (wasEBWizMode) {
            setNameBarFromEBWizBinding();
        }

        result = container.validateCurrentDefinition();
        cachedResult = null;
        updateControls();
    }

    @Override
    public void onGuiClosed() {
        super.onGuiClosed();
        Keyboard.enableRepeatEvents(false);
    }

    // =====================================================================
    // State
    // =====================================================================

    private boolean isEBWizMode() {
        return container.isEBWizMode();
    }

    private boolean isReadOnly() {
        return container.currentSpellDefIsReadOnly();
    }

    private void setNameBarFromEBWizBinding() {
        ItemStack book = container.getSlot(0).getStack();
        String spellName = EBWizardryCompatBootstrap.getEBWizSpellBookDisplayName(book);
        if (spellName == null || spellName.isEmpty()) {
            spellName = book.getDisplayName();
        }
        if (spellName != null && !spellName.isEmpty()) {
            nameBar.setText(spellName);
            container.setSpellName(spellName);
        }
    }

    @Override
    public void updateScreen() {
        super.updateScreen();
        searchBar.updateCursorCounter();
        nameBar.updateCursorCounter();

        boolean ebwizNow = isEBWizMode();
        if (ebwizNow != wasEBWizMode) {
            if (ebwizNow) {
                setNameBarFromEBWizBinding();
            }
            paletteScroll = 0;
            cachedResult = null;
        }
        wasEBWizMode = ebwizNow;
        updateControls();
    }

    /** Refreshes validation, stats, button state and scroll limits. */
    private void updateControls() {
        boolean ebwiz = isEBWizMode();
        // In EBWiz mode the result depends on the slots, not the recipe, so it is never cached.
        result = ebwiz ? container.validateCurrentDefinition() : getCachedValidationResult();
        stats = !ebwiz && result.valid && !isRecipeEmpty() ? computeStats() : null;

        if (ebwiz) {
            createSpellButton.x = guiLeft + EBWIZ_MAKE_X;
            createSpellButton.y = guiTop + EBWIZ_MAKE_Y;
            createSpellButton.visible = true;
            if (result.valid || usingPlayer.capabilities.isCreativeMode) {
                createSpellButton.enabled = true;
            } else {
                boolean hasBook = container.slotHasStack(0);
                // In preserve mode the writable-book placeholder must also be present (container slot 1)
                boolean hasPlaceholder = !container.isEBWizPreserveMode() || container.slotIsBook(1);
                createSpellButton.enabled = hasBook && hasPlaceholder;
            }
        } else {
            createSpellButton.x = guiLeft + MAKE_X;
            createSpellButton.y = guiTop + BUTTON_Y;
            createSpellButton.visible = usingPlayer.capabilities.isCreativeMode;
            createSpellButton.enabled = result.valid;
        }
        clearPartsButton.enabled = !isReadOnly() && container.hasRecipeParts();
        suggestedName = ebwiz || isReadOnly() ? "" : container.getSuggestedSpellName();

        paletteScroll = clamp(paletteScroll, 0, maxPaletteScroll());
        recipeScroll = clamp(recipeScroll, 0, maxRecipeScroll());
        groupScroll = clamp(groupScroll, 0, maxGroupScroll());
        updateStatus();
    }

    private boolean isRecipeEmpty() {
        if (container.getCurrentRecipeSize() > 0) return false;
        for (int g = 0; g < container.getNumStageGroups(); g++) {
            if (container.getShapeGroupSize(g) > 0) return false;
        }
        return true;
    }

    @Nullable
    private SpellRecipeStats computeStats() {
        List<SpellPart> recipe = new ArrayList<>();
        for (int i = 0; i < container.getCurrentRecipeSize(); i++) {
            recipe.add(container.getRecipeItemAt(i));
        }
        List<List<SpellPart>> groups = new ArrayList<>();
        for (int g = 0; g < container.getNumStageGroups(); g++) {
            List<SpellPart> group = new ArrayList<>();
            for (int n = 0; n < container.getShapeGroupSize(g); n++) {
                group.add(container.getShapeGroupPartAt(g, n));
            }
            groups.add(group);
        }
        try {
            return SpellRecipeStats.compute(recipe, groups, usingPlayer);
        } catch (RuntimeException e) {
            // A part with broken cost data must not take the whole screen down.
            ArsMagica.LOGGER.warn("Could not work out spell stats on the Inscription Table", e);
            return null;
        }
    }

    private void updateStatus() {
        statusLines.clear();
        statusTooltip.clear();
        String body;
        if (isEBWizMode()) {
            statusKind = StatusKind.NEUTRAL;
            statusHeader = I18n.format("am2.gui.status.ebwiz");
            boolean needsBook = !usingPlayer.capabilities.isCreativeMode && container.isEBWizPreserveMode() && !container.slotIsBook(1);
            body = I18n.format(needsBook ? "am2.gui.status.ebwizNeedBook" : "am2.gui.status.ebwizHint");
        } else if (isRecipeEmpty()) {
            statusKind = StatusKind.NEUTRAL;
            statusHeader = I18n.format("am2.gui.status.empty");
            body = I18n.format("am2.gui.status.emptyHint");
        } else if (!result.valid) {
            statusKind = StatusKind.ERROR;
            statusHeader = I18n.format("am2.gui.status.invalid");
            body = result.message;
        } else {
            statusKind = StatusKind.OK;
            boolean bookIn = container.slotIsBook(0);
            statusHeader = I18n.format(bookIn ? "am2.gui.status.readyBook" : "am2.gui.status.ready");
            if (bookIn) {
                statusTooltip.addAll(fontRenderer.listFormattedStringToWidth(I18n.format("am2.gui.bookOut"), 200));
            }
            if (stats != null) {
                statusLines.add(formatMana(stats));
                statusLines.add(I18n.format("am2.gui.status.burnout", formatRange(stats.burnoutMin, stats.burnoutMax)));
                statusLines.add(I18n.format("am2.gui.status.affinity", stats.mainAffinity != null
                        ? stats.mainAffinity.getLocalizedName() : I18n.format("am2.gui.status.affinityNone")));
                if (!stats.affinityShares.isEmpty()) {
                    if (!statusTooltip.isEmpty()) statusTooltip.add("");
                    statusTooltip.add(I18n.format("am2.gui.status.affinities"));
                    for (java.util.Map.Entry<am2.api.affinity.Affinity, Float> share : stats.affinityShares.entrySet()) {
                        statusTooltip.add(String.format(Locale.ROOT, "\u00a77%s: %d%%", share.getKey().getLocalizedName(), Math.round(share.getValue() * 100)));
                    }
                }
            }
            return;
        }
        List<String> wrapped = fontRenderer.listFormattedStringToWidth(body == null ? "" : body, STATUS_W - 10);
        if (wrapped.size() > STATUS_LINES) {
            statusTooltip.addAll(fontRenderer.listFormattedStringToWidth(body, 200));
            wrapped = new ArrayList<>(wrapped.subList(0, STATUS_LINES));
            String last = wrapped.get(STATUS_LINES - 1);
            wrapped.set(STATUS_LINES - 1, fontRenderer.trimStringToWidth(last, STATUS_W - 10 - fontRenderer.getStringWidth("...")) + "...");
        }
        statusLines.addAll(wrapped);
    }

    private static String formatMana(SpellRecipeStats s) {
        String mana = formatRange(s.manaMin, s.manaMax);
        boolean sameAsBase = Math.abs(s.manaMin - s.baseManaMin) < 0.05f && Math.abs(s.manaMax - s.baseManaMax) < 0.05f;
        return sameAsBase
                ? I18n.format("am2.gui.status.mana", mana)
                : I18n.format("am2.gui.status.manaBase", mana, formatRange(s.baseManaMin, s.baseManaMax));
    }

    private static String formatRange(float min, float max) {
        return Math.abs(max - min) < 0.05f ? formatNumber(min) : formatNumber(min) + "-" + formatNumber(max);
    }

    private static String formatNumber(float value) {
        return value < 10 ? String.format(Locale.ROOT, "%.1f", value) : String.valueOf(Math.round(value));
    }

    private ValidationResult getCachedValidationResult() {
        int hash = container.getCurrentRecipeSize();
        for (int i = 0; i < container.getCurrentRecipeSize(); i++) {
            SpellPart part = container.getRecipeItemAt(i);
            hash = hash * 31 + (part != null ? part.hashCode() : 0);
        }
        hash = hash * 31 + container.getNumStageGroups();
        for (int g = 0; g < container.getNumStageGroups(); g++) {
            hash = hash * 31 + container.getShapeGroupSize(g);
            for (int n = 0; n < container.getShapeGroupSize(g); n++) {
                SpellPart part = container.getShapeGroupPartAt(g, n);
                hash = hash * 31 + (part != null ? part.hashCode() : 0);
            }
        }
        if (cachedResult == null || lastRecipeHash != hash) {
            cachedResult = container.validateCurrentDefinition();
            lastRecipeHash = hash;
        }
        return cachedResult;
    }

    // =====================================================================
    // Palette contents
    // =====================================================================

    private List<SpellPart> paletteParts() {
        List<SpellPart> parts = new ArrayList<>();
        boolean ebwiz = isEBWizMode();
        String search = searchBar.getText().trim().toLowerCase(Locale.ROOT);
        if (!ebwiz && (filter == Filter.ALL || filter == Filter.SHAPES)) addParts(parts, knownShapes, search, false);
        if (!ebwiz && (filter == Filter.ALL || filter == Filter.COMPONENTS)) addParts(parts, knownComponents, search, false);
        if (ebwiz || filter == Filter.ALL || filter == Filter.MODIFIERS) addParts(parts, knownModifiers, search, ebwiz);
        return parts;
    }

    private static void addParts(List<SpellPart> out, List<String> ids, String search, boolean ebwiz) {
        for (String id : ids) {
            Skill skill = Skill.fromName(id);
            if (skill == null) continue;
            SpellPart part = ArsMagicaAPI.getSpellRegistry().getValue(skill.getRegistryName());
            // "None" is the placeholder for missing parts, never something a player can place.
            if (part == null || part instanceof MissingShape || part instanceof MissingModifier) continue;
            if (ebwiz ? !isEBWizUsable(part) : part instanceof IEBWizExclusive) continue;
            if (!search.isEmpty() && !skill.getName().toLowerCase(Locale.ROOT).contains(search)) continue;
            out.add(part);
        }
    }

    /** In EBWiz mode only range and duration modifiers (and EBWiz-only ones) can be used. */
    private static boolean isEBWizUsable(SpellPart part) {
        if (!(part instanceof SpellModifier)) return false;
        if (part instanceof IEBWizExclusive) return true;
        EnumSet<SpellModifiers> aspects = ((SpellModifier) part).getAspectsModified();
        return aspects.contains(SpellModifiers.RANGE) || aspects.contains(SpellModifiers.DURATION);
    }

    private boolean isValidAddition(SpellPart part) {
        if (isEBWizMode()) {
            return isEBWizUsable(part) && container.modifierCanBeAdded((SpellModifier) part);
        }
        if (part instanceof IEBWizExclusive) return false;
        boolean hasShape = false;
        for (int g = 0; g < container.getNumStageGroups() && !hasShape; ++g) {
            for (int n = 0; n < container.getShapeGroupSize(g); ++n) {
                if (container.getShapeGroupPartAt(g, n) instanceof SpellShape) {
                    hasShape = true;
                    break;
                }
            }
        }
        if (!hasShape && !(part instanceof SpellShape)) return false;
        if (part instanceof SpellShape && container.shapeIsAlreadyUsed(part)) return false;
        if (part instanceof SpellComponent) {
            int index = container.getCurrentRecipeSize() - 1;
            while (index >= 0 && !(container.getRecipeItemAt(index) instanceof SpellShape)) {
                SpellPart current = container.getRecipeItemAt(index--);
                if (current instanceof SpellComponent && SpellRegistryHelper.getSkillFromPart(current).getID().equals(SpellRegistryHelper.getSkillFromPart(part).getID())) {
                    return false;
                }
            }
        }
        if (part instanceof SpellModifier) {
            return container.modifierCanBeAdded((SpellModifier) part);
        }
        return true;
    }

    /** Parts per palette row: four in the grid, one in the list. */
    private static int paletteColumns() {
        return listView ? 1 : GRID_COLS;
    }

    private int paletteRows(int partCount) {
        return (partCount + paletteColumns() - 1) / paletteColumns();
    }

    private int maxPaletteScroll() {
        return Math.max(0, paletteRows(paletteParts().size()) - GRID_ROWS);
    }

    private int maxRecipeSize() {
        return Math.max(0, ArsMagica.config.getMaxRecipeSize());
    }

    private int maxRecipeScroll() {
        int rows = (maxRecipeSize() + RECIPE_COLS - 1) / RECIPE_COLS;
        return Math.max(0, rows - RECIPE_ROWS);
    }

    private int maxGroups() {
        return Math.max(0, TileEntityInscriptionTable.getMaxStageGroups());
    }

    private int maxGroupScroll() {
        return Math.max(0, maxGroups() - VISIBLE_GROUPS);
    }

    // =====================================================================
    // Hit tests (coordinates relative to the GUI)
    // =====================================================================

    private static boolean inRect(int x, int y, int rx, int ry, int rw, int rh) {
        return x >= rx && x < rx + rw && y >= ry && y < ry + rh;
    }

    /** Index into {@link #paletteParts()} under the mouse, or -1. */
    private int paletteIndexAt(int x, int y, int partCount) {
        if (!inRect(x, y, GRID_X, GRID_Y, GRID_COLS * STEP, GRID_ROWS * STEP)) return -1;
        int col = listView ? 0 : (x - GRID_X) / STEP;
        int row = (y - GRID_Y) / STEP + paletteScroll;
        int index = row * paletteColumns() + col;
        return index < partCount ? index : -1;
    }

    /** Main recipe slot index under the mouse (may be past the current recipe), or -1. */
    private int recipeSlotAt(int x, int y) {
        if (!inRect(x, y, RECIPE_SLOT_X, RECIPE_SLOT_Y, RECIPE_COLS * STEP, RECIPE_ROWS * STEP)) return -1;
        int col = (x - RECIPE_SLOT_X) / STEP;
        int row = (y - RECIPE_SLOT_Y) / STEP + recipeScroll;
        int index = row * RECIPE_COLS + col;
        return index < maxRecipeSize() ? index : -1;
    }

    /** Shape group whose box is under the mouse, or -1. */
    private int groupAt(int x, int y) {
        if (isEBWizMode()) return -1;
        for (int i = 0; i < VISIBLE_GROUPS; i++) {
            int g = groupScroll + i;
            if (g >= maxGroups()) break;
            if (inRect(x, y, GROUP_X + i * GROUP_PITCH, GROUP_Y, GROUP_W, GROUP_H)) return g;
        }
        return -1;
    }

    /** Slot (0..3) inside {@code group}'s box under the mouse, or -1. */
    private int groupSlotAt(int x, int y, int group) {
        int boxX = GROUP_X + (group - groupScroll) * GROUP_PITCH;
        for (int n = 0; n < GROUP_SLOTS; n++) {
            if (inRect(x, y, boxX + GROUP_SLOT_DX + (n % 2) * STEP, GROUP_Y + GROUP_SLOT_DY + (n / 2) * STEP, STEP, STEP)) return n;
        }
        return -1;
    }

    // =====================================================================
    // Drawing
    // =====================================================================

    private void blit(int x, int y, int u, int v, int w, int h) {
        drawModalRectWithCustomSizedTexture(x, y, u, v, w, h, TEX_SIZE, TEX_SIZE);
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        drawDefaultBackground();
        relMouseX = mouseX - guiLeft;
        relMouseY = mouseY - guiTop;
        tooltip.clear();
        super.drawScreen(mouseX, mouseY, partialTicks);

        if (draggedPart != null) {
            GlStateManager.disableDepth();
            GlStateManager.color(1f, 1f, 1f, 1f);
            AMGuiHelper.DrawIconAtXY(iconFor(draggedPart), mouseX - 8, mouseY - 8, 300f, 16, 16, false);
            GlStateManager.enableDepth();
        } else if (!tooltip.isEmpty()) {
            drawHoveringText(tooltip, mouseX, mouseY);
        }
        renderHoveredToolTip(mouseX, mouseY);
    }

    @Override
    protected void drawGuiContainerBackgroundLayer(float partialTicks, int mouseX, int mouseY) {
        GlStateManager.color(1f, 1f, 1f, 1f);
        mc.getTextureManager().bindTexture(TEXTURE);
        int l = guiLeft, t = guiTop;
        boolean ebwiz = isEBWizMode();

        blit(l, t, 0, 0, DESK_W, DESK_H);
        blit(l + INV_X, t + INV_Y, U_INV, V_INV, INV_W, INV_H);
        if (ebwiz) {
            blit(l + BOOK_X, t + BOOK_Y, U_EBWIZ_BOOK, V_EBWIZ_BOOK, BOOK_W, BOOK_H);
        }

        // Palette tabs and scrollbar
        if (!ebwiz) {
            for (Filter f : Filter.values()) {
                blit(l + TAB_X, t + TAB_Y + f.ordinal() * TAB_PITCH, f == filter ? U_TAB_SELECTED : U_TAB, V_TAB, TAB_SIZE, TAB_SIZE);
            }
        }
        blit(l + TAB_X, t + VIEW_TAB_Y, listView ? U_TAB_SELECTED : U_TAB, V_TAB, TAB_SIZE, TAB_SIZE);
        int maxScroll = maxPaletteScroll();
        int thumbY = SCROLL_Y + (maxScroll == 0 ? 0 : (SCROLL_H - THUMB_H) * paletteScroll / maxScroll);
        blit(l + SCROLL_X, t + thumbY, maxScroll > 0 ? U_THUMB : U_THUMB_OFF, V_THUMB, SCROLL_W, THUMB_H);

        // Status box
        blit(l + STATUS_X, t + STATUS_Y, statusKind.u, statusKind.v, STATUS_W, STATUS_H);
        blit(l + STATUS_X + 3, t + STATUS_Y + 2, statusKind.iconU, V_STATUS_ICON, STATUS_ICON_SIZE, STATUS_ICON_SIZE);

        if (ebwiz) {
            blit(l + EBWIZ_PANEL_X, t + EBWIZ_PANEL_Y, U_EBWIZ_PANEL, V_EBWIZ_PANEL, EBWIZ_PANEL_W, EBWIZ_PANEL_H);
            if (container.isEBWizPreserveMode()) {
                blit(l + EBWIZ_SLOT_X - 1, t + EBWIZ_SLOT_Y - 1, U_VANILLA_SLOT, V_SLOT, STEP, STEP);
            }
        } else {
            // Shape groups
            for (int i = 0; i < VISIBLE_GROUPS; i++) {
                int g = groupScroll + i;
                if (g >= maxGroups()) break;
                int boxX = l + GROUP_X + i * GROUP_PITCH;
                boolean locked = g >= container.getNumStageGroups();
                blit(boxX, t + GROUP_Y, U_GROUP, locked ? V_GROUP_LOCKED : V_GROUP, GROUP_W, GROUP_H);
                if (locked) {
                    blit(boxX + GROUP_SLOT_DX + STEP - LOCK_W / 2, t + GROUP_Y + (GROUP_H - LOCK_H) / 2, U_LOCK, V_LOCK, LOCK_W, LOCK_H);
                } else {
                    for (int n = 0; n < GROUP_SLOTS; n++) {
                        blit(boxX + GROUP_SLOT_DX + (n % 2) * STEP, t + GROUP_Y + GROUP_SLOT_DY + (n / 2) * STEP, U_PARCH_SLOT, V_SLOT, STEP, STEP);
                    }
                }
            }
            if (maxGroupScroll() > 0) {
                blit(l + GROUP_LEFT_X, t + GROUP_ARROW_Y, U_ARROW_LEFT, V_ARROW, ARROW_SIZE, ARROW_SIZE);
                blit(l + GROUP_RIGHT_X, t + GROUP_ARROW_Y, U_ARROW_RIGHT, V_ARROW, ARROW_SIZE, ARROW_SIZE);
            }
        }

        // Main recipe
        blit(l + RECIPE_X, t + RECIPE_Y, U_RECIPE, V_RECIPE, RECIPE_W, RECIPE_H);
        for (int r = 0; r < RECIPE_ROWS; r++) {
            for (int c = 0; c < RECIPE_COLS; c++) {
                if ((recipeScroll + r) * RECIPE_COLS + c >= maxRecipeSize()) continue;
                blit(l + RECIPE_SLOT_X + c * STEP, t + RECIPE_SLOT_Y + r * STEP, U_STONE_SLOT, V_STONE_SLOT, STEP, STEP);
            }
        }
        if (maxRecipeScroll() > 0) {
            blit(l + RECIPE_ARROW_X, t + RECIPE_UP_Y, U_ARROW_UP, V_ARROW, ARROW_SIZE, ARROW_SIZE);
            blit(l + RECIPE_ARROW_X, t + RECIPE_DOWN_Y, U_ARROW_DOWN, V_ARROW, ARROW_SIZE, ARROW_SIZE);
        }
    }

    @Override
    protected void drawGuiContainerForegroundLayer(int mouseX, int mouseY) {
        boolean ebwiz = isEBWizMode();
        int x = relMouseX, y = relMouseY;

        String title = I18n.format("tile.arsmagica2:inscription_table.name");
        fontRenderer.drawStringWithShadow(title, (DESK_W - fontRenderer.getStringWidth(title)) / 2f, 5, TITLE_COLOR);

        drawPalette(x, y, ebwiz);

        // Text fields
        searchBar.drawTextBox();
        if (searchBar.getText().isEmpty() && !searchBar.isFocused()) {
            fontRenderer.drawString("\u00a7o" + I18n.format("am2.gui.search"), SEARCH_X + 4, SEARCH_Y + 1, 0x808080);
        }
        nameBar.drawTextBox();
        if (nameBar.getText().isEmpty()) {
            if (!suggestedName.isEmpty()) {
                // Left empty, the spell gets this name; Tab copies it into the field to edit.
                String hint = fontRenderer.trimStringToWidth(suggestedName, NAME_W);
                fontRenderer.drawString("\u00a7o" + hint, NAME_X, NAME_Y, HINT_COLOR);
                if (x >= NAME_X && x < NAME_X + NAME_W && y >= NAME_Y - 2 && y < NAME_Y + NAME_H) {
                    tooltip.add(I18n.format("am2.gui.suggestedName.tooltip"));
                }
            } else if (!nameBar.isFocused()) {
                fontRenderer.drawString("\u00a7o" + I18n.format("am2.gui.name"), NAME_X, NAME_Y, HINT_COLOR);
            }
        }

        drawStatus(x, y);

        if (ebwiz) {
            drawEBWizPanel();
        } else {
            drawShapeGroups(x, y);
        }
        drawRecipe(x, y, ebwiz);

        drawBookGhost(container.getSlot(0), true);
        if (container.isEBWizPreserveMode()) {
            drawBookGhost(container.getSlot(1), false);
        }
        GlStateManager.color(1f, 1f, 1f, 1f);
    }

    private void drawPalette(int x, int y, boolean ebwiz) {
        List<SpellPart> parts = paletteParts();

        if (!ebwiz) {
            for (Filter f : Filter.values()) {
                int tx = TAB_X, ty = TAB_Y + f.ordinal() * TAB_PITCH;
                GlStateManager.color(1f, 1f, 1f, 1f);
                if (f.iconSkill == null) {
                    mc.getTextureManager().bindTexture(TEXTURE);
                    blit(tx + 3, ty + 3, U_ALL_GLYPH, V_ALL_GLYPH, ALL_GLYPH_SIZE, ALL_GLYPH_SIZE);
                } else {
                    AMGuiHelper.DrawIconAtXY(SpellIconManager.INSTANCE.getSprite(f.iconSkill), tx + 2, ty + 2, zLevel, 14, 14, false);
                }
                if (inRect(x, y, tx, ty, TAB_SIZE, TAB_SIZE)) {
                    tooltip.add(I18n.format(f.langKey));
                }
            }
        }
        GlStateManager.color(1f, 1f, 1f, 1f);
        mc.getTextureManager().bindTexture(TEXTURE);
        blit(TAB_X + 3, VIEW_TAB_Y + 3, U_LIST_GLYPH, V_LIST_GLYPH, ALL_GLYPH_SIZE, ALL_GLYPH_SIZE);
        if (inRect(x, y, TAB_X, VIEW_TAB_Y, TAB_SIZE, TAB_SIZE)) {
            tooltip.add(I18n.format(listView ? "am2.gui.view.grid" : "am2.gui.view.list"));
        }

        boolean readOnly = isReadOnly();
        int columns = paletteColumns();
        int first = paletteScroll * columns;
        int last = Math.min(parts.size(), first + columns * GRID_ROWS);
        for (int i = first; i < last; i++) {
            SpellPart part = parts.get(i);
            int slot = i - first;
            int ix = GRID_X + (slot % columns) * STEP + 1;
            int iy = GRID_Y + (slot / columns) * STEP + 1;
            boolean valid = readOnly || isValidAddition(part);
            if (readOnly) {
                GlStateManager.color(1f, 0.7f, 0.7f, 1f);
            } else if (!valid) {
                GlStateManager.color(0.3f, 0.3f, 0.3f, 1f);
            } else {
                GlStateManager.color(1f, 1f, 1f, 1f);
            }
            AMGuiHelper.DrawIconAtXY(iconFor(part), ix, iy, zLevel, 16, 16, false);
            if (listView) {
                String name = nameOf(part);
                if (fontRenderer.getStringWidth(name) > LIST_TEXT_W) {
                    name = fontRenderer.trimStringToWidth(name, LIST_TEXT_W - fontRenderer.getStringWidth("...")) + "...";
                }
                int color = readOnly ? LIST_TEXT_READONLY_COLOR : valid ? LIST_TEXT_COLOR : LIST_TEXT_DIM_COLOR;
                fontRenderer.drawString(name, LIST_TEXT_X, iy + 4, color);
            }
        }
        GlStateManager.color(1f, 1f, 1f, 1f);

        int hovered = paletteIndexAt(x, y, parts.size());
        if (hovered >= 0) {
            tooltip.add(nameOf(parts.get(hovered)));
        }
    }

    private void drawStatus(int x, int y) {
        fontRenderer.drawString(statusHeader, STATUS_X + 15, STATUS_Y + 3, statusKind.headerColor);
        int textColor = isEBWizMode() ? EBWIZ_TEXT_COLOR : LABEL_COLOR;
        for (int i = 0; i < statusLines.size() && i < STATUS_LINES; i++) {
            fontRenderer.drawString(statusLines.get(i), STATUS_X + 5, STATUS_Y + 14 + i * 9, textColor);
        }
        if (!statusTooltip.isEmpty() && inRect(x, y, STATUS_X, STATUS_Y, STATUS_W, STATUS_H)) {
            tooltip.addAll(statusTooltip);
        }
    }

    private void drawShapeGroups(int x, int y) {
        fontRenderer.drawString(I18n.format("am2.gui.shapeGroups"), LABEL_X, GROUP_LABEL_Y, LABEL_COLOR);
        int hintX = LABEL_X + fontRenderer.getStringWidth(I18n.format("am2.gui.shapeGroups")) + 6;
        fontRenderer.drawString("\u00a7o" + I18n.format("am2.gui.shapeGroupsHint"), hintX, GROUP_LABEL_Y, HINT_COLOR);

        int unlocked = container.getNumStageGroups();
        int hoveredGroup = groupAt(x, y);
        for (int i = 0; i < VISIBLE_GROUPS; i++) {
            int g = groupScroll + i;
            if (g >= maxGroups()) break;
            int boxX = GROUP_X + i * GROUP_PITCH;
            boolean locked = g >= unlocked;
            String numeral = toRoman(g + 1);
            fontRenderer.drawString(numeral, boxX + 2 + (15 - fontRenderer.getStringWidth(numeral)) / 2, GROUP_Y + 16, locked ? HINT_COLOR : LABEL_COLOR);
            if (locked) {
                if (g == hoveredGroup) {
                    tooltip.add(I18n.format("am2.gui.lockedGroup"));
                    String hint = upgradeHint(g);
                    tooltip.addAll(fontRenderer.listFormattedStringToWidth("\u00a77" + hint, 200));
                }
                continue;
            }
            int size = container.getShapeGroupSize(g);
            for (int n = 0; n < size && n < GROUP_SLOTS; n++) {
                SpellPart part = container.getShapeGroupPartAt(g, n);
                drawPlacedIcon(part, boxX + GROUP_SLOT_DX + (n % 2) * STEP + 1, GROUP_Y + GROUP_SLOT_DY + (n / 2) * STEP + 1);
            }
            if (g == hoveredGroup) {
                int n = groupSlotAt(x, y, g);
                if (n >= 0 && n < size) {
                    addPlacedTooltip(container.getShapeGroupPartAt(g, n));
                }
            }
        }
    }

    /** Which upgrade unlocks shape group {@code group}; tables start with two groups. */
    private String upgradeHint(int group) {
        int tier = group - 2;
        if (tier >= 0 && tier < 3) {
            String item = new ItemStack(AMItems.inscription_upgrade, 1, tier).getDisplayName();
            return I18n.format("am2.gui.lockedGroupHint", item);
        }
        return I18n.format("am2.gui.lockedGroupGeneric");
    }

    private void drawRecipe(int x, int y, boolean ebwiz) {
        fontRenderer.drawString(I18n.format(ebwiz ? "am2.gui.ebwizModifiers" : "am2.gui.mainRecipe"), RECIPE_X, RECIPE_LABEL_Y,
                ebwiz ? EBWIZ_TEXT_COLOR : LABEL_COLOR);
        int size = container.getCurrentRecipeSize();
        int first = recipeScroll * RECIPE_COLS;
        int last = Math.min(size, first + RECIPE_COLS * RECIPE_ROWS);
        for (int i = first; i < last; i++) {
            int slot = i - first;
            drawPlacedIcon(container.getRecipeItemAt(i), RECIPE_SLOT_X + (slot % RECIPE_COLS) * STEP + 1, RECIPE_SLOT_Y + (slot / RECIPE_COLS) * STEP + 1);
        }
        int hovered = recipeSlotAt(x, y);
        if (hovered >= 0 && hovered < size) {
            addPlacedTooltip(container.getRecipeItemAt(hovered));
        }
    }

    private void drawPlacedIcon(@Nullable SpellPart part, int x, int y) {
        if (part == null) return;
        if (isReadOnly()) {
            GlStateManager.color(1f, 0.7f, 0.7f, 1f);
        } else {
            GlStateManager.color(1f, 1f, 1f, 1f);
        }
        AMGuiHelper.DrawIconAtXY(iconFor(part), x, y, zLevel, 16, 16, false);
        GlStateManager.color(1f, 1f, 1f, 1f);
    }

    private void addPlacedTooltip(@Nullable SpellPart part) {
        if (part == null) return;
        tooltip.add(nameOf(part));
        if (!isReadOnly()) {
            tooltip.add("\u00a77" + I18n.format("am2.gui.clickToRemove"));
        }
    }

    private void drawEBWizPanel() {
        ItemStack book = container.getSlot(0).getStack();
        int px = EBWIZ_PANEL_X, py = EBWIZ_PANEL_Y;
        ResourceLocation icon = EBWizardryCompatBootstrap.getEBWizSpellBookIcon(book);
        if (icon != null) {
            GlStateManager.color(1f, 1f, 1f, 1f);
            mc.getTextureManager().bindTexture(icon);
            drawModalRectWithCustomSizedTexture(px + 6, py + 6, 0, 0, 16, 16, 16, 16);
        }
        String name = EBWizardryCompatBootstrap.getEBWizSpellBookDisplayName(book);
        if (name == null || name.isEmpty()) name = book.getDisplayName();
        int textX = px + 30;
        int textW = EBWIZ_SLOT_X - 6 - textX;
        fontRenderer.drawString(fontRenderer.trimStringToWidth(name, textW), textX, py + 6, EBWIZ_TEXT_COLOR);
        String description = EBWizardryCompatBootstrap.getEBWizSpellBookDescription(book);
        if (description != null && !description.isEmpty()) {
            List<String> lines = fontRenderer.listFormattedStringToWidth(description, textW);
            for (int i = 0; i < lines.size() && i < 3; i++) {
                String line = lines.get(i);
                if (i == 2 && lines.size() > 3) {
                    line = fontRenderer.trimStringToWidth(line, textW - fontRenderer.getStringWidth("...")) + "...";
                }
                fontRenderer.drawString(line, textX, py + 17 + i * 9, EBWIZ_HINT_COLOR);
            }
        }
    }

    /** Pulsing writable-book outline in an empty book slot. */
    private void drawBookGhost(net.minecraft.inventory.Slot slot, boolean always) {
        if (slot.getHasStack() || (!always && !slot.isEnabled())) return;
        TextureAtlasSprite icon = mc.getRenderItem().getItemModelMesher().getParticleIcon(Items.WRITABLE_BOOK);
        float alpha = AMGuiHelper.instance.getFastTicker() < 20 ? 0.4f : 0.7f;
        GlStateManager.color(1f, 1f, 1f, alpha);
        AMGuiHelper.DrawIconAtXY(icon, slot.xPos, slot.yPos, zLevel, 16, 16, true);
        GlStateManager.color(1f, 1f, 1f, 1f);
    }

    @Nullable
    private static TextureAtlasSprite iconFor(SpellPart part) {
        return SpellIconManager.INSTANCE.getSprite(SpellRegistryHelper.getSkillFromPart(part).getID());
    }

    private static String nameOf(SpellPart part) {
        return SpellRegistryHelper.getSkillFromPart(part).getName();
    }

    private static String toRoman(int number) {
        int[] values = {10, 9, 5, 4, 1};
        String[] symbols = {"X", "IX", "V", "IV", "I"};
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < values.length; i++) {
            while (number >= values[i]) {
                sb.append(symbols[i]);
                number -= values[i];
            }
        }
        return sb.toString();
    }

    private static int clamp(int value, int min, int max) {
        return Math.max(min, Math.min(max, value));
    }

    /**
     * GuiTextField always draws its text with a drop shadow, which smears dark ink on the light
     * page. This font renderer turns the shadowed calls into plain ones.
     */
    private static final class ShadowlessFontRenderer extends net.minecraft.client.gui.FontRenderer {

        private ShadowlessFontRenderer(Minecraft mc) {
            super(mc.gameSettings, new ResourceLocation("textures/font/ascii.png"), mc.renderEngine, mc.fontRenderer.getUnicodeFlag());
            setBidiFlag(mc.fontRenderer.getBidiFlag());
        }

        static ShadowlessFontRenderer create(Minecraft mc) {
            ShadowlessFontRenderer font = new ShadowlessFontRenderer(mc);
            font.onResourceManagerReload(mc.getResourceManager());
            return font;
        }

        @Override
        public int drawStringWithShadow(String text, float x, float y, int color) {
            return drawString(text, x, y, color, false);
        }
    }

    // =====================================================================
    // Input
    // =====================================================================

    @Override
    protected void actionPerformed(GuiButton button) {
        if (button == createSpellButton && (usingPlayer.capabilities.isCreativeMode || isEBWizMode())) {
            container.giveSpellToPlayer(usingPlayer);
        } else if (button == clearPartsButton) {
            container.clearRecipeParts();
            updateControls();
        }
    }

    @Override
    protected void mouseClicked(int mouseX, int mouseY, int button) throws IOException {
        super.mouseClicked(mouseX, mouseY, button);
        int x = mouseX - guiLeft, y = mouseY - guiTop;

        searchBar.mouseClicked(x, y, button);
        nameBar.mouseClicked(x, y, button);
        if (button == 1 && inRect(x, y, SEARCH_X, SEARCH_Y, SEARCH_W, SEARCH_H)) {
            searchBar.setText("");
            paletteScroll = 0;
        }
        if (button != 0 && button != 1) return;
        boolean ebwiz = isEBWizMode();

        if (inRect(x, y, TAB_X, VIEW_TAB_Y, TAB_SIZE, TAB_SIZE)) {
            listView = !listView;
            paletteScroll = 0;
            return;
        }
        if (!ebwiz) {
            for (Filter f : Filter.values()) {
                if (inRect(x, y, TAB_X, TAB_Y + f.ordinal() * TAB_PITCH, TAB_SIZE, TAB_SIZE)) {
                    filter = f;
                    paletteScroll = 0;
                    return;
                }
            }
        }
        if (inRect(x, y, SCROLL_X, SCROLL_Y, SCROLL_W, SCROLL_H) && maxPaletteScroll() > 0) {
            draggingScrollbar = true;
            scrollPaletteTo(y);
            return;
        }
        if (!ebwiz && maxGroupScroll() > 0) {
            if (inRect(x, y, GROUP_LEFT_X, GROUP_ARROW_Y, ARROW_SIZE, ARROW_SIZE)) {
                groupScroll = clamp(groupScroll - 1, 0, maxGroupScroll());
                return;
            }
            if (inRect(x, y, GROUP_RIGHT_X, GROUP_ARROW_Y, ARROW_SIZE, ARROW_SIZE)) {
                groupScroll = clamp(groupScroll + 1, 0, maxGroupScroll());
                return;
            }
        }
        if (maxRecipeScroll() > 0) {
            if (inRect(x, y, RECIPE_ARROW_X, RECIPE_UP_Y, ARROW_SIZE, ARROW_SIZE)) {
                recipeScroll = clamp(recipeScroll - 1, 0, maxRecipeScroll());
                return;
            }
            if (inRect(x, y, RECIPE_ARROW_X, RECIPE_DOWN_Y, ARROW_SIZE, ARROW_SIZE)) {
                recipeScroll = clamp(recipeScroll + 1, 0, maxRecipeScroll());
                return;
            }
        }

        List<SpellPart> parts = paletteParts();
        int paletteIndex = paletteIndexAt(x, y, parts.size());
        if (paletteIndex >= 0) {
            SpellPart part = parts.get(paletteIndex);
            if (!isReadOnly() && isValidAddition(part)) {
                draggedPart = part;
            }
            return;
        }
        if (isReadOnly()) return;

        int recipeIndex = recipeSlotAt(x, y);
        if (recipeIndex >= 0 && recipeIndex < container.getCurrentRecipeSize()) {
            if (container.getRecipeItemAt(recipeIndex) instanceof SpellShape) {
                // Removing a shape also removes the parts of its stage
                int count = 0;
                int index = recipeIndex + 1;
                while (index < container.getCurrentRecipeSize() && !(container.getRecipeItemAt(index) instanceof SpellShape)) {
                    count++;
                    index++;
                }
                container.removeMultipleRecipeParts(recipeIndex, count);
            } else {
                container.removeSingleRecipePart(recipeIndex);
            }
            updateControls();
            return;
        }

        int group = groupAt(x, y);
        if (group >= 0 && group < container.getNumStageGroups()) {
            int n = groupSlotAt(x, y, group);
            if (n >= 0 && n < container.getShapeGroupSize(group)) {
                if (container.getShapeGroupPartAt(group, n) instanceof SpellShape) {
                    int count = 0;
                    int index = n + 1;
                    while (index < container.getShapeGroupSize(group) && !(container.getShapeGroupPartAt(group, index) instanceof SpellShape)) {
                        count++;
                        index++;
                    }
                    container.removeMultipleRecipePartsFromGroup(group, n, count);
                } else {
                    container.removeSingleRecipePartFromGroup(group, n);
                }
                updateControls();
            }
        }
    }

    @Override
    protected void mouseReleased(int mouseX, int mouseY, int state) {
        super.mouseReleased(mouseX, mouseY, state);
        draggingScrollbar = false;
        if (draggedPart == null) return;

        int x = mouseX - guiLeft, y = mouseY - guiTop;
        SpellPart part = draggedPart;
        draggedPart = null;
        if (inRect(x, y, RECIPE_X, RECIPE_Y, RECIPE_W, RECIPE_H)) {
            container.addRecipePart(part);
            updateControls();
            return;
        }
        int group = groupAt(x, y);
        if (group >= 0 && group < container.getNumStageGroups()) {
            container.addRecipePartToGroup(group, part);
            updateControls();
        }
    }

    @Override
    protected void mouseClickMove(int mouseX, int mouseY, int button, long timeSinceLastClick) {
        super.mouseClickMove(mouseX, mouseY, button, timeSinceLastClick);
        if (draggingScrollbar) {
            scrollPaletteTo(mouseY - guiTop);
        }
    }

    private void scrollPaletteTo(int y) {
        int max = maxPaletteScroll();
        float fraction = (y - SCROLL_Y - THUMB_H / 2f) / (SCROLL_H - THUMB_H);
        paletteScroll = clamp(Math.round(fraction * max), 0, max);
    }

    @Override
    public void handleMouseInput() throws IOException {
        super.handleMouseInput();
        int wheel = Mouse.getEventDWheel();
        if (wheel == 0) return;
        int direction = wheel > 0 ? -1 : 1;
        int x = Mouse.getEventX() * width / mc.displayWidth - guiLeft;
        int y = height - Mouse.getEventY() * height / mc.displayHeight - 1 - guiTop;

        if (maxRecipeScroll() > 0 && inRect(x, y, RECIPE_X, RECIPE_Y, RECIPE_W, RECIPE_H)) {
            recipeScroll = clamp(recipeScroll + direction, 0, maxRecipeScroll());
        } else if (!isEBWizMode() && maxGroupScroll() > 0 && inRect(x, y, GROUP_X, GROUP_Y, VISIBLE_GROUPS * GROUP_PITCH, GROUP_H)) {
            groupScroll = clamp(groupScroll + direction, 0, maxGroupScroll());
        } else {
            paletteScroll = clamp(paletteScroll + direction, 0, maxPaletteScroll());
        }
    }

    @Override
    protected void keyTyped(char typedChar, int keyCode) throws IOException {
        if (searchBar.textboxKeyTyped(typedChar, keyCode)) {
            paletteScroll = clamp(paletteScroll, 0, maxPaletteScroll());
        } else if (keyCode == Keyboard.KEY_TAB && nameBar.isFocused() && nameBar.getText().isEmpty() && !suggestedName.isEmpty()) {
            nameBar.setText(suggestedName);
            container.setSpellName(nameBar.getText());
        } else if (nameBar.textboxKeyTyped(typedChar, keyCode)) {
            container.setSpellName(nameBar.getText());
        } else {
            super.keyTyped(typedChar, keyCode);
        }
    }
}
