package aquaticdelight.basket.client;

import aquaticdelight.basket.BasketMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;

public final class BasketScreen extends AbstractContainerScreen<BasketMenu> {
    private static final ResourceLocation CHEST = ResourceLocation.parse("minecraft:textures/gui/container/generic_54.png");
    private static final int VISIBLE = 6;
    private int first;
    private Button toggle;
    private int tabButton = -1;

    public BasketScreen(BasketMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        imageHeight = 174;
        inventoryLabelY = 80;
    }

    @Override
    protected void init() {
        super.init();
        toggle = addRenderableWidget(Button.builder(Component.empty(), btn -> select(BasketMenu.TOGGLE))
                .bounds(leftPos + 146, topPos + 5, 22, 20).build());
        toggle.setTooltip(Tooltip.create(Component.translatable("gui.aquatic_delight.basket.hint")));
        if (menu.pages().size() > VISIBLE) {
            addRenderableWidget(Button.builder(Component.literal("▲"), b -> first = Math.max(0, first - 1))
                    .bounds(leftPos - 25, topPos, 23, 14).build());
            addRenderableWidget(Button.builder(Component.literal("▼"), b -> first = Math.min(menu.pages().size() - VISIBLE, first + 1))
                    .bounds(leftPos - 25, topPos + 160, 23, 14).build());
        }
    }

    private void select(int id) {
        if (menu.clickMenuButton(minecraft.player, id)) {
            minecraft.gameMode.handleInventoryButtonClick(menu.containerId, id);
        }
    }

    private int tabAt(double x, double y) {
        if (x < leftPos - 25 || x >= leftPos) return -1;
        int delta = (int) Math.floor(y - topPos - 15);
        int tab = first + delta / 24;
        return delta >= 0 && delta < 24 * VISIBLE && tab < menu.pages().size() ? tab : -1;
    }

    @Override
    public boolean mouseClicked(double x, double y, int button) {
        int tab = tabAt(x, y);
        if (tab >= 0) {
            tabButton = button;
            if (button == 0) select(tab + 1);
            return true;
        }
        return super.mouseClicked(x, y, button);
    }

    @Override
    public boolean mouseReleased(double x, double y, int button) {
        // The tabs are outside the vanilla slot rectangle. Do not drop the cursor stack.
        if (button == tabButton) {
            tabButton = -1;
            return true;
        }
        return super.mouseReleased(x, y, button);
    }

    @Override
    protected boolean hasClickedOutside(double x, double y, int left, int top, int button) {
        if (x >= left - 27 && x < left && y >= top && y < top + imageHeight) return false;
        return super.hasClickedOutside(x, y, left, top, button);
    }

    @Override
    protected void renderBg(GuiGraphics g, float partial, int mx, int my) {
        int x = leftPos, y = topPos;
        g.blit(CHEST, x, y, 0, 0, 176, 17);
        g.blit(CHEST, x, y + 17, 0, 5, 176, 8);
        g.blit(CHEST, x, y + 25, 0, 5, 176, 8);
        g.blit(CHEST, x, y + 33, 0, 17, 176, 36);
        g.blit(CHEST, x, y + 69, 0, 5, 176, 9);
        g.blit(CHEST, x, y + 78, 0, 126, 176, 96);
        int hover = tabAt(mx, my);
        for (int i = first; i < Math.min(first + VISIBLE, menu.pages().size()); i++) {
            int top = y + 15 + (i - first) * 24;
            int left = x - (i == menu.page() ? 27 : 24);
            g.fill(left, top, x, top + 24, 0xff151515);
            g.fill(left + 1, top + 1, x + (i == menu.page() ? 4 : -1), top + 23,
                    i == menu.page() ? 0xffc6c6c6 : i == hover ? 0xffbbbbcc : 0xff888888);
            g.renderItem(menu.pages().get(i).icon().getDefaultInstance(), left + 5, top + 4);
        }
        int count = menu.pages().get(menu.page()).cells().size();
        for (int i = count; i < 18; i++) {
            int sx = x + 7 + 18 * (i % 9), sy = y + 33 + 18 * (i / 9);
            g.fill(sx, sy, sx + 18, sy + 18, 0xffc6c6c6);
        }
        for (int i = 0; i < menu.size(); i++) {
            var slot = menu.getSlot(i);
            if (!slot.isActive() || slot.hasItem()) continue;
            int sx = x + slot.x, sy = y + slot.y;
            g.renderItem(menu.cell(i).item().getDefaultInstance(), sx, sy);
            g.fill(sx, sy, sx + 16, sy + 16, 200, 0x998b8b8b);
        }
    }

    @Override
    protected void renderLabels(GuiGraphics g, int mx, int my) {
        var category = Component.translatable(menu.pages().get(menu.page()).name());
        g.drawString(font, category, 8, 6, 0x404040, false);
        g.drawString(font, Component.translatable("gui.aquatic_delight.basket." + (menu.collecting() ? "on" : "off")),
                8, 19, menu.collecting() ? 0x155b35 : 0x704020, false);
        g.drawString(font, playerInventoryTitle, 8, inventoryLabelY, 0x404040, false);
    }

    @Override
    public void render(GuiGraphics g, int mx, int my, float partial) {
        renderBackground(g);
        toggle.setMessage(Component.literal(menu.collecting() ? "✔" : "×"));
        super.render(g, mx, my, partial);
        renderTooltip(g, mx, my);
        int tab = tabAt(mx, my);
        if (tab >= 0) g.renderTooltip(font, Component.translatable(menu.pages().get(tab).name()), mx, my);
        else if (hoveredSlot != null && hoveredSlot.index < menu.size() && !hoveredSlot.hasItem()) {
            g.renderTooltip(font, menu.cell(hoveredSlot.index).item().getDescription(), mx, my);
        }
    }
}
