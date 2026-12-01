package com.leanwell.antidote.client.gui;

import com.leanwell.antidote.config.AntidoteConfig;
import com.leanwell.antidote.config.AntidoteConfigManager;
import com.leanwell.antidote.screen.MedicalVendingScreenHandler;
import com.leanwell.antidote.store.MedicalLibrary;
import com.leanwell.antidote.store.VendingCatalog;
import com.leanwell.antidote.store.VendingProduct;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.ArrayList;
import java.util.List;

public class MedicalVendingScreen extends AbstractContainerScreen<MedicalVendingScreenHandler> {
    private enum ActiveTab {
        ANTIDOTES,
        INGREDIENTS,
        GOD_TIER,
        LIBRARY,
        EXCHANGE
    }

    private ActiveTab activeTab = ActiveTab.ANTIDOTES;
    private int scrollOffset = 0;
    private int libraryScrollOffset = 0;
    private int selectedLibraryIndex = 0;
    private int selectedStoreIndex = 0;

    private static final int CATALOG_COLS = 7;
    private static final int CATALOG_ROWS = 4;
    private static final int CELL_SIZE = 22;

    private Button storeBuyButton;
    private Button libraryBuyButton;
    private EditBox searchBox;
    private final List<Button> exchangeButtons = new ArrayList<>();
    private final java.util.Map<ActiveTab, Button> tabButtons = new java.util.EnumMap<>(ActiveTab.class);

    public MedicalVendingScreen(MedicalVendingScreenHandler handler, Inventory inventory, Component title) {
        super(handler, inventory, title, 256, 230);
        this.titleLabelX = 8;
        this.titleLabelY = 6;
        this.inventoryLabelX = 48;
        this.inventoryLabelY = 134;
    }

    @Override
    protected void init() {
        super.init();

        int tabY = this.topPos + 18;
        this.tabButtons.clear();

        this.tabButtons.put(ActiveTab.ANTIDOTES, this.addRenderableWidget(Button.builder(Component.literal("Antidotes"), b -> {
            this.activeTab = ActiveTab.ANTIDOTES;
            this.scrollOffset = 0;
            this.selectedStoreIndex = 0;
            updateButtonVisibility();
        }).bounds(this.leftPos + 8, tabY, 54, 16).build()));

        this.tabButtons.put(ActiveTab.INGREDIENTS, this.addRenderableWidget(Button.builder(Component.literal("Ingredients"), b -> {
            this.activeTab = ActiveTab.INGREDIENTS;
            this.scrollOffset = 0;
            this.selectedStoreIndex = 0;
            updateButtonVisibility();
        }).bounds(this.leftPos + 64, tabY, 62, 16).build()));

        this.tabButtons.put(ActiveTab.GOD_TIER, this.addRenderableWidget(Button.builder(Component.literal("God Tier"), b -> {
            this.activeTab = ActiveTab.GOD_TIER;
            this.scrollOffset = 0;
            this.selectedStoreIndex = 0;
            updateButtonVisibility();
        }).bounds(this.leftPos + 128, tabY, 48, 16).build()));

        this.tabButtons.put(ActiveTab.LIBRARY, this.addRenderableWidget(Button.builder(Component.literal("Library"), b -> {
            this.activeTab = ActiveTab.LIBRARY;
            this.libraryScrollOffset = 0;
            this.selectedLibraryIndex = 0;
            updateButtonVisibility();
        }).bounds(this.leftPos + 178, tabY, 38, 16).build()));

        this.tabButtons.put(ActiveTab.EXCHANGE, this.addRenderableWidget(Button.builder(Component.literal("ATM"), b -> {
            this.activeTab = ActiveTab.EXCHANGE;
            updateButtonVisibility();
        }).bounds(this.leftPos + 218, tabY, 30, 16).build()));

        // Top-right Real-Time Search Box (shifted left to clear inventory-sorting mod buttons)
        String prevText = this.searchBox != null ? this.searchBox.getValue() : "";
        this.searchBox = new EditBox(this.font, this.leftPos + 122, this.topPos + 4, 72, 12, Component.literal("Search"));
        this.searchBox.setHint(Component.literal("Search...").withStyle(EditBox.SEARCH_HINT_STYLE));
        this.searchBox.setMaxLength(32);
        this.searchBox.setBordered(true);
        this.searchBox.setValue(prevText);
        this.searchBox.setResponder(s -> {
            this.scrollOffset = 0;
            this.libraryScrollOffset = 0;
            this.selectedStoreIndex = 0;
            this.selectedLibraryIndex = 0;
        });
        this.addRenderableWidget(this.searchBox);

        // Store Buy Button in the right-side detail pane (next to selected item slot)
        this.storeBuyButton = this.addRenderableWidget(Button.builder(Component.literal("Buy"), b -> {
            buySelectedStoreItem();
        }).bounds(this.leftPos + 198, this.topPos + 100, 44, 20).build());

        // Library Buy Button in the recipe pane (fixed compact size, Store-style cost shown separately)
        this.libraryBuyButton = this.addRenderableWidget(Button.builder(Component.literal("Buy"), b -> {
            buySelectedLibraryItem();
        }).bounds(this.leftPos + 200, this.topPos + 106, 42, 18).build());

        // ATM Tab Buttons (3 rows x 2 buttons: x1, x64)
        this.exchangeButtons.clear();
        int[] rowButtonIds = {
            MedicalVendingScreenHandler.EXCHANGE_COPPER_ONE, MedicalVendingScreenHandler.EXCHANGE_COPPER_ALL,
            MedicalVendingScreenHandler.EXCHANGE_IRON_ONE, MedicalVendingScreenHandler.EXCHANGE_IRON_ALL,
            MedicalVendingScreenHandler.EXCHANGE_GOLD_ONE, MedicalVendingScreenHandler.EXCHANGE_GOLD_ALL
        };
        for (int row = 0; row < 3; row++) {
            int rowY = this.topPos + 43 + row * 28;
            int oneId = rowButtonIds[row * 2];
            int allId = rowButtonIds[row * 2 + 1];

            Button oneBtn = this.addRenderableWidget(Button.builder(Component.literal("x1"), b -> {
                sendExchangeClick(oneId);
            }).bounds(this.leftPos + 162, rowY, 36, 18).build());

            Button allBtn = this.addRenderableWidget(Button.builder(Component.literal("x64"), b -> {
                sendExchangeClick(allId);
            }).bounds(this.leftPos + 202, rowY, 38, 18).build());

            this.exchangeButtons.add(oneBtn);
            this.exchangeButtons.add(allBtn);
        }

        updateButtonVisibility();
    }

    private void sendExchangeClick(int buttonId) {
        if (this.minecraft != null && this.minecraft.gameMode != null) {
            this.minecraft.gameMode.handleInventoryButtonClick(this.menu.containerId, buttonId);
        }
    }

    private void updateButtonVisibility() {
        boolean isLib = this.activeTab == ActiveTab.LIBRARY;
        boolean isExchange = this.activeTab == ActiveTab.EXCHANGE;
        if (this.storeBuyButton != null) {
            this.storeBuyButton.visible = !isLib && !isExchange;
        }
        if (this.libraryBuyButton != null) {
            this.libraryBuyButton.visible = isLib;
        }
        if (this.searchBox != null) {
            this.searchBox.visible = !isExchange;
            this.searchBox.active = !isExchange;
            if (isExchange) {
                this.searchBox.setFocused(false);
            }
        }
        for (Button btn : this.exchangeButtons) {
            btn.visible = isExchange;
        }
        for (java.util.Map.Entry<ActiveTab, Button> entry : this.tabButtons.entrySet()) {
            entry.getValue().active = (entry.getKey() != this.activeTab);
        }
    }

    private List<VendingProduct> getFilteredStoreProducts(VendingProduct.Category cat) {
        List<VendingProduct> all = VendingCatalog.getByCategory(cat);
        if (this.searchBox == null) {
            return all;
        }
        String query = this.searchBox.getValue().trim().toLowerCase();
        if (query.isEmpty()) {
            return all;
        }

        List<VendingProduct> filtered = new ArrayList<>();
        for (VendingProduct p : all) {
            String itemName = p.getItemStack().getHoverName().getString().toLowerCase();
            String desc = p.getDescription().toLowerCase();
            if (itemName.contains(query) || desc.contains(query)) {
                filtered.add(p);
            }
        }
        return filtered;
    }

    private List<MedicalLibrary.RecipeEntry> getFilteredLibraryEntries() {
        List<MedicalLibrary.RecipeEntry> all = MedicalLibrary.getEntries();
        if (this.searchBox == null) {
            return all;
        }
        String query = this.searchBox.getValue().trim().toLowerCase();
        if (query.isEmpty()) {
            return all;
        }

        List<MedicalLibrary.RecipeEntry> filtered = new ArrayList<>();
        for (MedicalLibrary.RecipeEntry entry : all) {
            String condition = entry.conditionName().toLowerCase();
            String lore = entry.lore().toLowerCase();
            String antidoteName = new ItemStack(entry.antidote()).getHoverName().getString().toLowerCase();

            boolean match = condition.contains(query) || lore.contains(query) || antidoteName.contains(query);
            if (!match) {
                for (Item ingredient : entry.ingredients()) {
                    String ingName = new ItemStack(ingredient).getHoverName().getString().toLowerCase();
                    if (ingName.contains(query)) {
                        match = true;
                        break;
                    }
                }
            }

            if (match) {
                filtered.add(entry);
            }
        }
        return filtered;
    }

    private void buySelectedStoreItem() {
        VendingProduct.Category cat = switch (this.activeTab) {
            case INGREDIENTS -> VendingProduct.Category.INGREDIENTS;
            case GOD_TIER -> VendingProduct.Category.GOD_TIER;
            default -> VendingProduct.Category.ANTIDOTES;
        };

        List<VendingProduct> products = getFilteredStoreProducts(cat);
        if (this.selectedStoreIndex >= 0 && this.selectedStoreIndex < products.size()) {
            VendingProduct product = products.get(this.selectedStoreIndex);
            if (this.minecraft != null && this.minecraft.gameMode != null) {
                AbstractWidget.playButtonClickSound(this.minecraft.getSoundManager());
                this.minecraft.gameMode.handleInventoryButtonClick(this.menu.containerId, product.getId());
            }
        }
    }

    private void buySelectedLibraryItem() {
        List<MedicalLibrary.RecipeEntry> entries = getFilteredLibraryEntries();
        if (this.selectedLibraryIndex >= 0 && this.selectedLibraryIndex < entries.size()) {
            MedicalLibrary.RecipeEntry selected = entries.get(this.selectedLibraryIndex);
            for (VendingProduct p : VendingCatalog.getAll()) {
                if (p.getItem() == selected.antidote()) {
                    if (this.minecraft != null && this.minecraft.gameMode != null) {
                        AbstractWidget.playButtonClickSound(this.minecraft.getSoundManager());
                        this.minecraft.gameMode.handleInventoryButtonClick(this.menu.containerId, p.getId());
                    }
                    break;
                }
            }
        }
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        super.extractBackground(graphics, mouseX, mouseY, partialTick);

        int left = this.leftPos;
        int top = this.topPos;

        // Main Container Background (classic Minecraft stone-gray container palette)
        graphics.fill(RenderPipelines.GUI, left, top, left + this.imageWidth, top + this.imageHeight, 0xFFC6C6C6);
        // Bevel borders
        graphics.fill(RenderPipelines.GUI, left, top, left + this.imageWidth, top + 1, 0xFFFFFFFF);
        graphics.fill(RenderPipelines.GUI, left, top, left + 1, top + this.imageHeight, 0xFFFFFFFF);
        graphics.fill(RenderPipelines.GUI, left + this.imageWidth - 1, top, left + this.imageWidth, top + this.imageHeight, 0xFF555555);
        graphics.fill(RenderPipelines.GUI, left, top + this.imageHeight - 1, left + this.imageWidth, top + this.imageHeight, 0xFF555555);

        // Player Inventory Slots (3 rows x 9 cols) at x=48, y=146
        for (int row = 0; row < 3; ++row) {
            for (int col = 0; col < 9; ++col) {
                drawRecessedSlot(graphics, left + 47 + col * 18, top + 145 + row * 18);
            }
        }

        // Player Hotbar Slots (1 row x 9 cols) at x=48, y=204
        for (int col = 0; col < 9; ++col) {
            drawRecessedSlot(graphics, left + 47 + col * 18, top + 203);
        }

        if (this.activeTab == ActiveTab.LIBRARY) {
            renderLibraryView(graphics, left, top, mouseX, mouseY);
        } else if (this.activeTab == ActiveTab.EXCHANGE) {
            renderExchangeView(graphics, left, top, mouseX, mouseY);
        } else {
            renderStoreView(graphics, left, top, mouseX, mouseY);
        }
    }

    private void renderExchangeView(GuiGraphicsExtractor graphics, int left, int top, int mouseX, int mouseY) {
        int panelX = left + 8;
        int panelY = top + 36;
        int panelWidth = 240;
        int panelHeight = 92;
        graphics.fill(RenderPipelines.GUI, panelX, panelY, panelX + panelWidth, panelY + panelHeight, 0xFF8B8B8B);
        drawRecessedPanel(graphics, panelX, panelY, panelWidth, panelHeight);

        AntidoteConfig config = AntidoteConfigManager.getConfig();
        AntidoteConfig.ExchangeConfig ex = config != null && config.exchange != null
            ? config.exchange
            : new AntidoteConfig.ExchangeConfig();

        Item[] ingots = {Items.COPPER_INGOT, Items.IRON_INGOT, Items.GOLD_INGOT};
        String[] ingotNames = {"Copper Ingot", "Iron Ingot", "Gold Ingot"};
        int[] costs = {
            Math.max(1, ex.copperPerEmerald),
            Math.max(1, ex.ironPerEmerald),
            Math.max(1, ex.goldPerEmerald)
        };

        boolean isCreative = this.minecraft != null && this.minecraft.player != null
            && this.minecraft.player.hasInfiniteMaterials();

        for (int row = 0; row < 3; row++) {
            int rowY = top + 43 + row * 28;
            int count = this.minecraft != null && this.minecraft.player != null
                ? MedicalVendingScreenHandler.countPlayerItem(this.minecraft.player, ingots[row]) : 0;

            int inSlotX = panelX + 6;
            int outSlotX = panelX + 54;

            drawRecessedSlot(graphics, inSlotX, rowY);
            ItemStack inStack = new ItemStack(ingots[row], Math.min(64, costs[row]));
            graphics.item(inStack, inSlotX + 1, rowY + 1);
            graphics.itemDecorations(this.font, inStack, inSlotX + 1, rowY + 1);

            drawRecessedSlot(graphics, outSlotX, rowY);
            graphics.item(new ItemStack(Items.EMERALD, 1), outSlotX + 1, rowY + 1);

            if (row * 2 + 1 < this.exchangeButtons.size()) {
                Button oneBtn = this.exchangeButtons.get(row * 2);
                Button allBtn = this.exchangeButtons.get(row * 2 + 1);
                boolean canOne = isCreative || count >= costs[row];
                oneBtn.active = canOne;
                allBtn.active = canOne;
            }

            if (mouseX >= inSlotX && mouseX <= inSlotX + 18 && mouseY >= rowY && mouseY <= rowY + 18) {
                List<Component> tooltip = new ArrayList<>();
                tooltip.add(Component.literal(costs[row] + "x " + ingotNames[row]).withStyle(ChatFormatting.WHITE));
                tooltip.add(Component.literal("Rate: " + costs[row] + " -> 1 Emerald").withStyle(ChatFormatting.GRAY));
                tooltip.add(Component.literal("Owned: " + count).withStyle(count >= costs[row] ? ChatFormatting.GREEN : ChatFormatting.RED));
                graphics.setComponentTooltipForNextFrame(this.font, tooltip, mouseX, mouseY);
            } else if (mouseX >= outSlotX && mouseX <= outSlotX + 18 && mouseY >= rowY && mouseY <= rowY + 18) {
                int maxEm = isCreative ? 64 : Math.min(64, count / costs[row]);
                List<Component> tooltip = new ArrayList<>();
                tooltip.add(Component.literal("Emerald").withStyle(ChatFormatting.GREEN));
                tooltip.add(Component.literal("x1 = 1 Emerald (" + costs[row] + " " + ingotNames[row] + "s)").withStyle(ChatFormatting.GRAY));
                tooltip.add(Component.literal("x64 = Up to 64 Emeralds (Can convert: " + maxEm + ")").withStyle(ChatFormatting.GRAY));
                graphics.setComponentTooltipForNextFrame(this.font, tooltip, mouseX, mouseY);
            }
        }
    }

    private void renderStoreView(GuiGraphicsExtractor graphics, int left, int top, int mouseX, int mouseY) {
        // Catalog Panel on Left
        int catalogX = left + 8;
        int catalogY = top + 36;
        int catalogWidth = CATALOG_COLS * CELL_SIZE + 4;
        int catalogHeight = CATALOG_ROWS * CELL_SIZE + 4;
        graphics.fill(RenderPipelines.GUI, catalogX, catalogY, catalogX + catalogWidth, catalogY + catalogHeight, 0xFF8B8B8B);
        drawRecessedPanel(graphics, catalogX, catalogY, catalogWidth, catalogHeight);

        // Render catalog items
        VendingProduct.Category cat = switch (this.activeTab) {
            case INGREDIENTS -> VendingProduct.Category.INGREDIENTS;
            case GOD_TIER -> VendingProduct.Category.GOD_TIER;
            default -> VendingProduct.Category.ANTIDOTES;
        };

        List<VendingProduct> products = getFilteredStoreProducts(cat);
        if (this.selectedStoreIndex >= products.size()) {
            this.selectedStoreIndex = products.isEmpty() ? -1 : 0;
        }

        if (products.isEmpty()) {
            graphics.text(this.font, "No matching items", catalogX + 28, catalogY + 40, 0xFF444444, false);
            if (this.storeBuyButton != null) {
                this.storeBuyButton.active = false;
            }
        }

        int startIndex = this.scrollOffset * CATALOG_COLS;

        int invEm = this.minecraft != null && this.minecraft.player != null
            ? MedicalVendingScreenHandler.countPlayerItem(this.minecraft.player, Items.EMERALD) : 0;
        int invDia = this.minecraft != null && this.minecraft.player != null
            ? MedicalVendingScreenHandler.countPlayerItem(this.minecraft.player, Items.DIAMOND) : 0;
        boolean isCreative = this.minecraft != null && this.minecraft.player != null
            && this.minecraft.player.hasInfiniteMaterials();

        AntidoteConfig config = AntidoteConfigManager.getConfig();
        double discount = this.minecraft != null && this.minecraft.player != null
            ? config.getHeroDiscount(this.minecraft.player) : 0.0;

        for (int i = 0; i < CATALOG_COLS * CATALOG_ROWS; ++i) {
            int productIndex = startIndex + i;
            if (productIndex >= products.size()) break;

            VendingProduct product = products.get(productIndex);
            int col = i % CATALOG_COLS;
            int row = i / CATALOG_COLS;
            int cellX = catalogX + 2 + col * CELL_SIZE;
            int cellY = catalogY + 2 + row * CELL_SIZE;

            int reqEm = config.getDiscountedEmeralds(product.getEmeraldCost(), discount);
            int reqDia = config.getDiscountedDiamonds(product.getDiamondCost(), discount);
            boolean canAfford = isCreative || (invEm >= reqEm && invDia >= reqDia);
            boolean isSelected = (productIndex == this.selectedStoreIndex);

            // Draw base slot box
            drawRecessedSlot(graphics, cellX + 2, cellY + 2);

            if (isSelected) {
                // Gold highlight for the selected item
                graphics.fill(RenderPipelines.GUI, cellX + 1, cellY + 1, cellX + 21, cellY + 2, 0xFFFFDF00);
                graphics.fill(RenderPipelines.GUI, cellX + 1, cellY + 20, cellX + 21, cellY + 21, 0xFFFFDF00);
                graphics.fill(RenderPipelines.GUI, cellX + 1, cellY + 1, cellX + 2, cellY + 21, 0xFFFFDF00);
                graphics.fill(RenderPipelines.GUI, cellX + 20, cellY + 1, cellX + 21, cellY + 21, 0xFFFFDF00);
            } else if (canAfford) {
                // Subtle green highlight border for affordable items
                graphics.fill(RenderPipelines.GUI, cellX + 1, cellY + 1, cellX + 21, cellY + 2, 0xFF00AA00);
                graphics.fill(RenderPipelines.GUI, cellX + 1, cellY + 20, cellX + 21, cellY + 21, 0xFF00AA00);
                graphics.fill(RenderPipelines.GUI, cellX + 1, cellY + 1, cellX + 2, cellY + 21, 0xFF00AA00);
                graphics.fill(RenderPipelines.GUI, cellX + 20, cellY + 1, cellX + 21, cellY + 21, 0xFF00AA00);
            } else {
                // RED highlight for lack of currency
                graphics.fill(RenderPipelines.GUI, cellX + 1, cellY + 1, cellX + 21, cellY + 2, 0xFFAA0000);
                graphics.fill(RenderPipelines.GUI, cellX + 1, cellY + 20, cellX + 21, cellY + 21, 0xFFAA0000);
                graphics.fill(RenderPipelines.GUI, cellX + 1, cellY + 1, cellX + 2, cellY + 21, 0xFFAA0000);
                graphics.fill(RenderPipelines.GUI, cellX + 20, cellY + 1, cellX + 21, cellY + 21, 0xFFAA0000);
                graphics.fill(RenderPipelines.GUI, cellX + 2, cellY + 2, cellX + 20, cellY + 20, 0x28FF0000);
            }

            graphics.item(product.getItemStack(), cellX + 3, cellY + 3);
            graphics.itemDecorations(this.font, product.getItemStack(), cellX + 3, cellY + 3);
        }

        // Right-Side Transaction Pane
        int cardX = left + 170;
        int cardY = top + 36;
        int cardW = 78;
        int cardH = 92;
        drawRecessedPanel(graphics, cardX, cardY, cardW, cardH);

        VendingProduct selectedProduct = null;
        if (this.selectedStoreIndex >= 0 && this.selectedStoreIndex < products.size()) {
            selectedProduct = products.get(this.selectedStoreIndex);
        }

        if (selectedProduct != null) {
            // Row 1: Diamond cost slot
            drawRecessedSlot(graphics, cardX + 6, cardY + 16);
            graphics.item(new ItemStack(Items.DIAMOND), cardX + 7, cardY + 17);

            // Row 2: Emerald cost slot
            drawRecessedSlot(graphics, cardX + 6, cardY + 38);
            graphics.item(new ItemStack(Items.EMERALD), cardX + 7, cardY + 39);

            // Row 3: Selected item slot
            drawRecessedSlot(graphics, cardX + 6, cardY + 64);
            // Gold border around selected preview
            graphics.fill(RenderPipelines.GUI, cardX + 5, cardY + 63, cardX + 25, cardY + 64, 0xFFFFDF00);
            graphics.fill(RenderPipelines.GUI, cardX + 5, cardY + 82, cardX + 25, cardY + 83, 0xFFFFDF00);
            graphics.fill(RenderPipelines.GUI, cardX + 5, cardY + 63, cardX + 6, cardY + 83, 0xFFFFDF00);
            graphics.fill(RenderPipelines.GUI, cardX + 24, cardY + 63, cardX + 25, cardY + 83, 0xFFFFDF00);
            graphics.item(selectedProduct.getItemStack(), cardX + 7, cardY + 65);

            // Update Store Buy Button active status
            int emCost = config.getDiscountedEmeralds(selectedProduct.getEmeraldCost(), discount);
            int diaCost = config.getDiscountedDiamonds(selectedProduct.getDiamondCost(), discount);
            boolean canAfford = isCreative || (invEm >= emCost && invDia >= diaCost);
            if (this.storeBuyButton != null) {
                this.storeBuyButton.active = canAfford;
            }
        } else if (this.storeBuyButton != null) {
            this.storeBuyButton.active = false;
        }
    }

    private void renderLibraryView(GuiGraphicsExtractor graphics, int left, int top, int mouseX, int mouseY) {
        // Library Left List (antidotes selector)
        int listX = left + 8;
        int listY = top + 36;
        drawRecessedPanel(graphics, listX, listY, 52, 94);

        List<MedicalLibrary.RecipeEntry> entries = getFilteredLibraryEntries();
        if (this.selectedLibraryIndex >= entries.size()) {
            this.selectedLibraryIndex = entries.isEmpty() ? -1 : 0;
        }
        int startIndex = this.libraryScrollOffset * 2;

        for (int i = 0; i < 8; ++i) {
            int entryIndex = startIndex + i;
            if (entryIndex >= entries.size()) break;

            MedicalLibrary.RecipeEntry entry = entries.get(entryIndex);
            int col = i % 2;
            int row = i / 2;
            int slotX = listX + 4 + col * 22;
            int slotY = listY + 4 + row * 22;

            drawRecessedSlot(graphics, slotX, slotY);
            if (entryIndex == this.selectedLibraryIndex) {
                // Gold highlight on selected item
                graphics.fill(RenderPipelines.GUI, slotX, slotY, slotX + 18, slotY + 1, 0xFFFFDF00);
                graphics.fill(RenderPipelines.GUI, slotX, slotY + 17, slotX + 18, slotY + 18, 0xFFFFDF00);
                graphics.fill(RenderPipelines.GUI, slotX, slotY + 1, slotX + 1, slotY + 17, 0xFFFFDF00);
                graphics.fill(RenderPipelines.GUI, slotX + 17, slotY + 1, slotX + 18, slotY + 17, 0xFFFFDF00);
            }

            ItemStack stack = new ItemStack(entry.antidote());
            graphics.item(stack, slotX + 1, slotY + 1);
        }

        // Library Right Display Panel (Recipe & Info)
        int infoX = left + 64;
        int infoY = top + 36;
        int infoW = 184;
        int infoH = 94;
        drawRecessedPanel(graphics, infoX, infoY, infoW, infoH);

        if (entries.isEmpty()) {
            graphics.text(this.font, "No matching recipes", infoX + 36, infoY + 40, 0xFF444444, false);
            if (this.libraryBuyButton != null) {
                this.libraryBuyButton.active = false;
                this.libraryBuyButton.setMessage(Component.literal("Buy"));
            }
            return;
        }

        if (this.selectedLibraryIndex >= 0 && this.selectedLibraryIndex < entries.size()) {
            MedicalLibrary.RecipeEntry selected = entries.get(this.selectedLibraryIndex);

            // Visual 2x2 Crafting Display
            int gridX = infoX + 8;
            int gridY = infoY + 46;

            for (int r = 0; r < 2; ++r) {
                for (int c = 0; c < 2; ++c) {
                    drawRecessedSlot(graphics, gridX + c * 18, gridY + r * 18);
                }
            }

            // Slot 0: Water bottle
            if (!selected.ingredients().isEmpty()) {
                graphics.item(new ItemStack(selected.ingredients().get(0)), gridX + 1, gridY + 1);
            }
            // Slot 1: Ingredient 1
            if (selected.ingredients().size() > 1) {
                graphics.item(new ItemStack(selected.ingredients().get(1)), gridX + 19, gridY + 1);
            }
            // Slot 2: Ingredient 2
            if (selected.ingredients().size() > 2) {
                graphics.item(new ItemStack(selected.ingredients().get(2)), gridX + 1, gridY + 19);
            }

            int resultX = gridX + 52;
            int resultY = gridY + 10;
            drawRecessedSlot(graphics, resultX, resultY);
            graphics.item(new ItemStack(selected.antidote()), resultX + 1, resultY + 1);

            int invEm = this.minecraft != null && this.minecraft.player != null
                ? MedicalVendingScreenHandler.countPlayerItem(this.minecraft.player, Items.EMERALD) : 0;
            int invDia = this.minecraft != null && this.minecraft.player != null
                ? MedicalVendingScreenHandler.countPlayerItem(this.minecraft.player, Items.DIAMOND) : 0;
            boolean isCreative = this.minecraft != null && this.minecraft.player != null
                && this.minecraft.player.hasInfiniteMaterials();

            VendingProduct matchingProduct = null;
            for (VendingProduct p : VendingCatalog.getAll()) {
                if (p.getItem() == selected.antidote()) {
                    matchingProduct = p;
                    break;
                }
            }

            AntidoteConfig config = AntidoteConfigManager.getConfig();
            double discount = this.minecraft != null && this.minecraft.player != null
                ? config.getHeroDiscount(this.minecraft.player) : 0.0;

            int rawEm = matchingProduct != null ? matchingProduct.getEmeraldCost() : 48;
            int rawDia = matchingProduct != null ? matchingProduct.getDiamondCost() : 0;
            int reqEm = config.getDiscountedEmeralds(rawEm, discount);
            int reqDia = config.getDiscountedDiamonds(rawDia, discount);

            // Store-style Diamond & Emerald cost icons
            int costIconX = infoX + 86;
            graphics.item(new ItemStack(Items.DIAMOND), costIconX, infoY + 44);
            graphics.item(new ItemStack(Items.EMERALD), costIconX, infoY + 62);

            if (this.libraryBuyButton != null) {
                this.libraryBuyButton.setMessage(Component.literal("Buy"));
                this.libraryBuyButton.setWidth(42);
                this.libraryBuyButton.setX(this.leftPos + 200);
                this.libraryBuyButton.active = isCreative || (invEm >= reqEm && invDia >= reqDia);
            }
        }
    }

    @Override
    protected void extractLabels(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
        // Title in black font without shadow
        graphics.text(this.font, "Medical Vending Machine", this.titleLabelX, this.titleLabelY, 0xFF000000, false);

        // Player Inventory title in black font without shadow
        graphics.text(this.font, "Inventory", this.inventoryLabelX, this.inventoryLabelY, 0xFF000000, false);

        int invEm = this.minecraft != null && this.minecraft.player != null
            ? MedicalVendingScreenHandler.countPlayerItem(this.minecraft.player, Items.EMERALD) : 0;
        int invDia = this.minecraft != null && this.minecraft.player != null
            ? MedicalVendingScreenHandler.countPlayerItem(this.minecraft.player, Items.DIAMOND) : 0;

        if (this.activeTab == ActiveTab.EXCHANGE) {
            graphics.text(this.font, "Emeralds: " + invEm, 124, this.titleLabelY, 0xFF006600, false);

            AntidoteConfig config = AntidoteConfigManager.getConfig();
            AntidoteConfig.ExchangeConfig ex = config != null && config.exchange != null
                ? config.exchange
                : new AntidoteConfig.ExchangeConfig();
            Item[] ingots = {Items.COPPER_INGOT, Items.IRON_INGOT, Items.GOLD_INGOT};
            int[] costs = {
                Math.max(1, ex.copperPerEmerald),
                Math.max(1, ex.ironPerEmerald),
                Math.max(1, ex.goldPerEmerald)
            };

            for (int row = 0; row < 3; row++) {
                int rowY = 48 + row * 28;
                int count = this.minecraft != null && this.minecraft.player != null
                    ? MedicalVendingScreenHandler.countPlayerItem(this.minecraft.player, ingots[row]) : 0;
                graphics.text(this.font, "->", 42, rowY, 0xFF000000, false);
                graphics.text(this.font, "(" + count + ")", 85, rowY, count >= costs[row] ? 0xFF006600 : 0xFF555555, false);
            }
        } else if (this.activeTab != ActiveTab.LIBRARY) {
            int cardX = 170;
            int cardY = 36;

            VendingProduct.Category cat = switch (this.activeTab) {
                case INGREDIENTS -> VendingProduct.Category.INGREDIENTS;
                case GOD_TIER -> VendingProduct.Category.GOD_TIER;
                default -> VendingProduct.Category.ANTIDOTES;
            };

            List<VendingProduct> products = getFilteredStoreProducts(cat);
            VendingProduct selectedProduct = null;
            if (this.selectedStoreIndex >= 0 && this.selectedStoreIndex < products.size()) {
                selectedProduct = products.get(this.selectedStoreIndex);
            }

            if (selectedProduct != null) {
                AntidoteConfig config = AntidoteConfigManager.getConfig();
                double discount = this.minecraft != null && this.minecraft.player != null
                    ? config.getHeroDiscount(this.minecraft.player) : 0.0;
                int emCost = config.getDiscountedEmeralds(selectedProduct.getEmeraldCost(), discount);
                int diaCost = config.getDiscountedDiamonds(selectedProduct.getDiamondCost(), discount);

                // Header: item price info with discount badge if active
                if (discount > 0.0) {
                    graphics.text(this.font, "Hero -" + Math.round(discount * 100) + "%", cardX + 6, cardY + 5, 0xFF008800, false);
                } else {
                    graphics.text(this.font, "Cost:", cardX + 6, cardY + 5, 0xFF000000, false);
                }

                // Diamond cost text
                if (diaCost > 0) {
                    int color = (discount > 0.0 && diaCost < selectedProduct.getDiamondCost()) ? 0xFF008800 : 0xFF000000;
                    graphics.text(this.font, "x " + diaCost, cardX + 28, cardY + 21, color, false);
                } else {
                    graphics.text(this.font, "0 D", cardX + 28, cardY + 21, 0xFF000000, false);
                }

                // Emerald cost text
                if (emCost > 0) {
                    int color = (discount > 0.0 && emCost < selectedProduct.getEmeraldCost()) ? 0xFF008800 : 0xFF000000;
                    graphics.text(this.font, "x " + emCost, cardX + 28, cardY + 43, color, false);
                } else {
                    graphics.text(this.font, "0 E", cardX + 28, cardY + 43, 0xFF000000, false);
                }
            }

            // Catalog item tooltips
            renderCatalogTooltips(graphics, mouseX, mouseY);
        } else {
            // Library view text in black font without shadow
            int infoX = 64;
            int infoY = 36;
            int infoW = 184;
            List<MedicalLibrary.RecipeEntry> entries = getFilteredLibraryEntries();

            if (this.selectedLibraryIndex >= 0 && this.selectedLibraryIndex < entries.size()) {
                MedicalLibrary.RecipeEntry selected = entries.get(this.selectedLibraryIndex);

                String name = selected.conditionName();
                String displayName = name.toLowerCase().endsWith("antidote") ? name : name + " Antidote";
                graphics.text(this.font, displayName, infoX + 6, infoY + 6, 0xFF000000, false);

                // Word wrap lore so it never clips out of the UI panel
                graphics.textWithWordWrap(this.font, Component.literal(selected.lore()), infoX + 6, infoY + 17, infoW - 12, 0xFF000000, false);

                graphics.text(this.font, "Recipe:", infoX + 6, infoY + 36, 0xFF000000, false);

                AntidoteConfig config = AntidoteConfigManager.getConfig();
                double discount = this.minecraft != null && this.minecraft.player != null
                    ? config.getHeroDiscount(this.minecraft.player) : 0.0;

                VendingProduct matchingProduct = null;
                for (VendingProduct p : VendingCatalog.getAll()) {
                    if (p.getItem() == selected.antidote()) {
                        matchingProduct = p;
                        break;
                    }
                }
                int rawEm = matchingProduct != null ? matchingProduct.getEmeraldCost() : 48;
                int rawDia = matchingProduct != null ? matchingProduct.getDiamondCost() : 0;
                int reqEm = config.getDiscountedEmeralds(rawEm, discount);
                int reqDia = config.getDiscountedDiamonds(rawDia, discount);

                int costTextX = infoX + 86;
                if (discount > 0.0) {
                    graphics.text(this.font, "Hero -" + Math.round(discount * 100) + "%", costTextX, infoY + 34, 0xFF008800, false);
                } else {
                    graphics.text(this.font, "Cost:", costTextX, infoY + 34, 0xFF000000, false);
                }

                if (reqDia > 0) {
                    int color = (discount > 0.0 && reqDia < rawDia) ? 0xFF008800 : 0xFF000000;
                    graphics.text(this.font, "x " + reqDia, costTextX + 18, infoY + 48, color, false);
                } else {
                    graphics.text(this.font, "0 D", costTextX + 18, infoY + 48, 0xFF000000, false);
                }

                if (reqEm > 0) {
                    int color = (discount > 0.0 && reqEm < rawEm) ? 0xFF008800 : 0xFF000000;
                    graphics.text(this.font, "x " + reqEm, costTextX + 18, infoY + 66, color, false);
                } else {
                    graphics.text(this.font, "0 E", costTextX + 18, infoY + 66, 0xFF000000, false);
                }

                int gridX = infoX + 8;
                int gridY = infoY + 46;
                graphics.text(this.font, "->", gridX + 39, gridY + 14, 0xFF000000, false);
            }

            renderLibraryTooltips(graphics, mouseX, mouseY);
        }
    }

    private void renderCatalogTooltips(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
        int left = this.leftPos;
        int top = this.topPos;
        int catalogX = left + 8;
        int catalogY = top + 36;

        VendingProduct.Category cat = switch (this.activeTab) {
            case INGREDIENTS -> VendingProduct.Category.INGREDIENTS;
            case GOD_TIER -> VendingProduct.Category.GOD_TIER;
            default -> VendingProduct.Category.ANTIDOTES;
        };

        List<VendingProduct> products = getFilteredStoreProducts(cat);
        int startIndex = this.scrollOffset * CATALOG_COLS;

        int invEm = this.minecraft != null && this.minecraft.player != null
            ? MedicalVendingScreenHandler.countPlayerItem(this.minecraft.player, Items.EMERALD) : 0;
        int invDia = this.minecraft != null && this.minecraft.player != null
            ? MedicalVendingScreenHandler.countPlayerItem(this.minecraft.player, Items.DIAMOND) : 0;
        boolean isCreative = this.minecraft != null && this.minecraft.player != null
            && this.minecraft.player.hasInfiniteMaterials();

        for (int i = 0; i < CATALOG_COLS * CATALOG_ROWS; ++i) {
            int productIndex = startIndex + i;
            if (productIndex >= products.size()) break;

            VendingProduct product = products.get(productIndex);
            int col = i % CATALOG_COLS;
            int row = i / CATALOG_COLS;
            int cellX = catalogX + 2 + col * CELL_SIZE;
            int cellY = catalogY + 2 + row * CELL_SIZE;

            if (mouseX >= cellX && mouseX < cellX + CELL_SIZE && mouseY >= cellY && mouseY < cellY + CELL_SIZE) {
                List<Component> tooltip = new ArrayList<>();
                ItemStack itemStack = product.getItemStack();
                tooltip.add(itemStack.getHoverName());
                tooltip.add(Component.literal(product.getDescription()).withStyle(ChatFormatting.GRAY));

                StringBuilder costStr = new StringBuilder("Price: ");
                if (product.getEmeraldCost() > 0) costStr.append(product.getEmeraldCost()).append(" Emeralds");
                if (product.getDiamondCost() > 0) {
                    if (product.getEmeraldCost() > 0) costStr.append(" + ");
                    costStr.append(product.getDiamondCost()).append(" Diamonds");
                }
                tooltip.add(Component.literal(costStr.toString()).withStyle(ChatFormatting.GOLD));

                if (isCreative) {
                    tooltip.add(Component.literal("[Creative Mode - Free]").withStyle(ChatFormatting.LIGHT_PURPLE));
                } else if (invEm >= product.getEmeraldCost() && invDia >= product.getDiamondCost()) {
                    tooltip.add(Component.literal("[Click to Select]").withStyle(ChatFormatting.GREEN));
                } else {
                    int emShort = Math.max(0, product.getEmeraldCost() - invEm);
                    int diaShort = Math.max(0, product.getDiamondCost() - invDia);
                    StringBuilder shortStr = new StringBuilder("Need ");
                    if (emShort > 0) shortStr.append(emShort).append(" more Emeralds");
                    if (diaShort > 0) {
                        if (emShort > 0) shortStr.append(" & ");
                        shortStr.append(diaShort).append(" more Diamonds");
                    }
                    tooltip.add(Component.literal(shortStr.toString()).withStyle(ChatFormatting.RED));
                }

                graphics.setComponentTooltipForNextFrame(this.font, tooltip, mouseX, mouseY);
                break;
            }
        }
    }

    private void renderLibraryTooltips(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
        int left = this.leftPos;
        int top = this.topPos;
        int listX = left + 8;
        int listY = top + 36;

        List<MedicalLibrary.RecipeEntry> entries = getFilteredLibraryEntries();
        int startIndex = this.libraryScrollOffset * 2;

        for (int i = 0; i < 8; ++i) {
            int entryIndex = startIndex + i;
            if (entryIndex >= entries.size()) break;

            int col = i % 2;
            int row = i / 2;
            int slotX = listX + 4 + col * 22;
            int slotY = listY + 4 + row * 22;

            if (mouseX >= slotX && mouseX <= slotX + 18 && mouseY >= slotY && mouseY <= slotY + 18) {
                MedicalLibrary.RecipeEntry entry = entries.get(entryIndex);
                graphics.setTooltipForNextFrame(this.font, new ItemStack(entry.antidote()), mouseX, mouseY);
                return;
            }
        }

        if (this.selectedLibraryIndex >= 0 && this.selectedLibraryIndex < entries.size()) {
            MedicalLibrary.RecipeEntry selected = entries.get(this.selectedLibraryIndex);
            int gridX = left + 64 + 8;
            int gridY = top + 36 + 46;

            if (selected.ingredients().size() > 0 && mouseX >= gridX && mouseX <= gridX + 18 && mouseY >= gridY && mouseY <= gridY + 18) {
                graphics.setTooltipForNextFrame(this.font, new ItemStack(selected.ingredients().get(0)), mouseX, mouseY);
            } else if (selected.ingredients().size() > 1 && mouseX >= gridX + 18 && mouseX <= gridX + 36 && mouseY >= gridY && mouseY <= gridY + 18) {
                graphics.setTooltipForNextFrame(this.font, new ItemStack(selected.ingredients().get(1)), mouseX, mouseY);
            } else if (selected.ingredients().size() > 2 && mouseX >= gridX && mouseX <= gridX + 18 && mouseY >= gridY + 18 && mouseY <= gridY + 36) {
                graphics.setTooltipForNextFrame(this.font, new ItemStack(selected.ingredients().get(2)), mouseX, mouseY);
            } else {
                int resX = gridX + 52;
                int resY = gridY + 10;
                if (mouseX >= resX && mouseX <= resX + 18 && mouseY >= resY && mouseY <= resY + 18) {
                    graphics.setTooltipForNextFrame(this.font, new ItemStack(selected.antidote()), mouseX, mouseY);
                }
            }
        }
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (this.searchBox != null && this.searchBox.isMouseOver(event.x(), event.y())) {
            if (event.button() == 3) { // Right-click (SDL button 3) clears search query
                this.searchBox.setValue("");
                return true;
            }
            // Left-click focuses the search box
            this.setFocused(this.searchBox);
            return this.searchBox.mouseClicked(event, doubleClick);
        }

        int left = this.leftPos;
        int top = this.topPos;
        double mouseX = event.x();
        double mouseY = event.y();

        if (this.activeTab == ActiveTab.EXCHANGE) {
            return super.mouseClicked(event, doubleClick);
        } else if (this.activeTab == ActiveTab.LIBRARY) {
            int listX = left + 8;
            int listY = top + 36;
            List<MedicalLibrary.RecipeEntry> entries = getFilteredLibraryEntries();
            int startIndex = this.libraryScrollOffset * 2;

            for (int i = 0; i < 8; ++i) {
                int entryIndex = startIndex + i;
                if (entryIndex >= entries.size()) break;

                int col = i % 2;
                int row = i / 2;
                int slotX = listX + 4 + col * 22;
                int slotY = listY + 4 + row * 22;

                if (mouseX >= slotX && mouseX <= slotX + 18 && mouseY >= slotY && mouseY <= slotY + 18) {
                    this.selectedLibraryIndex = entryIndex;
                    this.setFocused(null);
                    if (this.minecraft != null) {
                        AbstractWidget.playButtonClickSound(this.minecraft.getSoundManager());
                    }
                    return true;
                }
            }
        } else {
            int catalogX = left + 8;
            int catalogY = top + 36;
            VendingProduct.Category cat = switch (this.activeTab) {
                case INGREDIENTS -> VendingProduct.Category.INGREDIENTS;
                case GOD_TIER -> VendingProduct.Category.GOD_TIER;
                default -> VendingProduct.Category.ANTIDOTES;
            };

            List<VendingProduct> products = getFilteredStoreProducts(cat);
            int startIndex = this.scrollOffset * CATALOG_COLS;

            for (int i = 0; i < CATALOG_COLS * CATALOG_ROWS; ++i) {
                int productIndex = startIndex + i;
                if (productIndex >= products.size()) break;

                int col = i % CATALOG_COLS;
                int row = i / CATALOG_COLS;
                int cellX = catalogX + 2 + col * CELL_SIZE;
                int cellY = catalogY + 2 + row * CELL_SIZE;

                if (mouseX >= cellX && mouseX < cellX + CELL_SIZE && mouseY >= cellY && mouseY < cellY + CELL_SIZE) {
                    this.selectedStoreIndex = productIndex;
                    this.setFocused(null);
                    if (this.minecraft != null) {
                        AbstractWidget.playButtonClickSound(this.minecraft.getSoundManager());
                    }
                    return true;
                }
            }
        }

        boolean handled = super.mouseClicked(event, doubleClick);
        if (!handled) {
            this.setFocused(null);
        }
        return handled;
    }

    @Override
    public boolean charTyped(CharacterEvent event) {
        if (this.searchBox != null && this.searchBox.isFocused()) {
            if (this.searchBox.charTyped(event)) {
                return true;
            }
        }
        return super.charTyped(event);
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        if (this.searchBox != null && this.searchBox.isFocused()) {
            if (event.key() == InputConstants.KEY_ESCAPE) {
                if (!this.searchBox.getValue().isEmpty()) {
                    this.searchBox.setValue("");
                    return true;
                }
                return super.keyPressed(event);
            }
            if (event.key() == InputConstants.KEY_TAB) {
                return super.keyPressed(event);
            }
            if (this.searchBox.keyPressed(event)) {
                return true;
            }
            // Consume input to prevent container hotkeys / inventory keys from triggering while typing
            return true;
        }
        return super.keyPressed(event);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        if (this.activeTab == ActiveTab.EXCHANGE) {
            return super.mouseScrolled(mouseX, mouseY, scrollX, scrollY);
        } else if (this.activeTab == ActiveTab.LIBRARY) {
            List<MedicalLibrary.RecipeEntry> entries = getFilteredLibraryEntries();
            int maxRows = (int) Math.ceil((double) entries.size() / 2);
            int maxScroll = Math.max(0, maxRows - 4);

            if (scrollY < 0) {
                this.libraryScrollOffset = Math.min(maxScroll, this.libraryScrollOffset + 1);
                return true;
            } else if (scrollY > 0) {
                this.libraryScrollOffset = Math.max(0, this.libraryScrollOffset - 1);
                return true;
            }
        } else {
            VendingProduct.Category cat = switch (this.activeTab) {
                case INGREDIENTS -> VendingProduct.Category.INGREDIENTS;
                case GOD_TIER -> VendingProduct.Category.GOD_TIER;
                default -> VendingProduct.Category.ANTIDOTES;
            };

            List<VendingProduct> products = getFilteredStoreProducts(cat);
            int maxRows = (int) Math.ceil((double) products.size() / CATALOG_COLS);
            int maxScroll = Math.max(0, maxRows - CATALOG_ROWS);

            if (scrollY < 0) {
                this.scrollOffset = Math.min(maxScroll, this.scrollOffset + 1);
                return true;
            } else if (scrollY > 0) {
                this.scrollOffset = Math.max(0, this.scrollOffset - 1);
                return true;
            }
        }

        return super.mouseScrolled(mouseX, mouseY, scrollX, scrollY);
    }

    private void drawRecessedSlot(GuiGraphicsExtractor graphics, int x, int y) {
        graphics.fill(RenderPipelines.GUI, x, y, x + 18, y + 1, 0xFF373737);
        graphics.fill(RenderPipelines.GUI, x, y, x + 1, y + 18, 0xFF373737);
        graphics.fill(RenderPipelines.GUI, x + 17, y, x + 18, y + 18, 0xFFFFFFFF);
        graphics.fill(RenderPipelines.GUI, x, y + 17, x + 18, y + 18, 0xFFFFFFFF);
        graphics.fill(RenderPipelines.GUI, x + 1, y + 1, x + 17, y + 17, 0xFF8B8B8B);
    }

    private void drawRecessedPanel(GuiGraphicsExtractor graphics, int x, int y, int width, int height) {
        graphics.fill(RenderPipelines.GUI, x, y, x + width, y + 1, 0xFF373737);
        graphics.fill(RenderPipelines.GUI, x, y, x + 1, y + height, 0xFF373737);
        graphics.fill(RenderPipelines.GUI, x + width - 1, y, x + width, y + height, 0xFFFFFFFF);
        graphics.fill(RenderPipelines.GUI, x, y + height - 1, x + width, y + height, 0xFFFFFFFF);
        graphics.fill(RenderPipelines.GUI, x + 1, y + 1, x + width - 1, y + height - 1, 0xFF8B8B8B);
    }
}
