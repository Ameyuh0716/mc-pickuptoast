package com.example.pickuptoast.client;

import com.example.pickuptoast.PickupToastMod;
import com.example.pickuptoast.config.ModConfig;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;

import java.io.IOException;

/**
 * In-game config screen for Pickup Toast.
 * The preview cards are drawn at their real HUD position and can be dragged.
 */
public class GuiPickupToastConfig extends GuiScreen {
    private static final int GAP = 4;
    private static final int PREVIEW_CARDS = 3;
    private static final int DEFAULT_X = 28;
    private static final int DEFAULT_Y = 6;
    private static final int DEFAULT_W = 100;
    private static final int DEFAULT_H = 34;

    private static final int DRAG_NONE = 0;
    private static final int DRAG_MOVE = 1;
    private static final int DRAG_WIDTH = 2;
    private static final int DRAG_HEIGHT = 3;
    private static final int DRAG_BOTH = 4;

    private static final int BTN_TOGGLE = 0;
    private static final int BTN_RESET = 1;
    private static final int BTN_DONE = 2;

    private final ItemStack sample = new ItemStack(Items.DIAMOND, 3);
    private ScaledResolution res;
    private int panelX;
    private int panelY;
    private boolean dirty = false;

    private int dragMode = DRAG_NONE;
    private int dragMouseX;
    private int dragMouseY;
    private int dragOffsetX;
    private int dragOffsetY;
    private int dragWidth;
    private int dragHeight;

    @Override
    public void initGui() {
        res = new ScaledResolution(mc);
        panelX = (res.getScaledWidth() - 280) / 2;
        panelY = 16;

        buttonList.clear();
        buttonList.add(new GuiButton(BTN_TOGGLE, panelX + 14, panelY + 34, 252, 20, toggleLabel()));
        buttonList.add(new GuiButton(BTN_RESET, panelX + 14, panelY + 62, 122, 20, "重置位置/大小"));
        buttonList.add(new GuiButton(BTN_DONE, panelX + 144, panelY + 62, 122, 20, "完成"));
    }

    @Override
    protected void actionPerformed(GuiButton button) throws IOException {
        ModConfig cfg = PickupToastMod.config;
        if (cfg == null) {
            return;
        }

        if (button.id == BTN_TOGGLE) {
            cfg.setEnabled(!cfg.enabled);
            if (!cfg.enabled) {
                ToastManager.clear();
            }
            button.displayString = toggleLabel();
            dirty = true;
        } else if (button.id == BTN_RESET) {
            cfg.setOffsetX(DEFAULT_X);
            cfg.setOffsetY(DEFAULT_Y);
            cfg.setCardWidth(DEFAULT_W);
            cfg.setCardHeight(DEFAULT_H);
            dirty = true;
        } else if (button.id == BTN_DONE) {
            mc.displayGuiScreen(null);
        }
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        drawDefaultBackground();

        drawRect(panelX, panelY, panelX + 280, panelY + 108, 0xE0101010);
        drawRect(panelX, panelY, panelX + 280, panelY + 1, 0xFF888888);
        drawRect(panelX, panelY + 107, panelX + 280, panelY + 108, 0xFF888888);
        drawRect(panelX, panelY, panelX + 1, panelY + 108, 0xFF888888);
        drawRect(panelX + 279, panelY, panelX + 280, panelY + 108, 0xFF888888);

        drawCenteredString(fontRenderer, "拾取提示 设置",
                res.getScaledWidth() / 2, panelY + 9, 0xFFFFFF);
        drawString(fontRenderer, "拖动卡片移动，拖边缘/右下角调整大小，关闭自动保存",
                panelX + 14, panelY + 91, 0xAAAAAA);

        drawHotbarPreview();
        drawPreviewCards();

        super.drawScreen(mouseX, mouseY, partialTicks);
    }

    @Override
    protected void mouseClicked(int mouseX, int mouseY, int mouseButton) throws IOException {
        super.mouseClicked(mouseX, mouseY, mouseButton);
        if (mouseButton != 0 || PickupToastMod.config == null) {
            return;
        }

        ModConfig cfg = PickupToastMod.config;
        int w = cfg.cardWidth;
        int h = cfg.cardHeight;
        int x = hotbarRight() + cfg.offsetX;
        int y = newestCardY(h);

        if (mouseX >= x + w - 5 && mouseX <= x + w + 2
                && mouseY >= y + h - 5 && mouseY <= y + h + 2) {
            dragMode = DRAG_BOTH;
        } else if (mouseX >= x + w - 4 && mouseX <= x + w + 2
                && mouseY >= y + 6 && mouseY <= y + h - 6) {
            dragMode = DRAG_WIDTH;
        } else if (mouseY >= y + h - 4 && mouseY <= y + h + 2
                && mouseX >= x + 6 && mouseX <= x + w - 6) {
            dragMode = DRAG_HEIGHT;
        } else if (mouseX >= x && mouseX <= x + w && mouseY >= y && mouseY <= y + h) {
            dragMode = DRAG_MOVE;
        } else {
            return;
        }

        dragMouseX = mouseX;
        dragMouseY = mouseY;
        dragOffsetX = cfg.offsetX;
        dragOffsetY = cfg.offsetY;
        dragWidth = w;
        dragHeight = h;
    }

    @Override
    protected void mouseClickMove(int mouseX, int mouseY, int clickedMouseButton, long timeSinceLastClick) {
        ModConfig cfg = PickupToastMod.config;
        if (dragMode == DRAG_NONE || cfg == null) {
            return;
        }
        int dx = mouseX - dragMouseX;
        int dy = mouseY - dragMouseY;
        switch (dragMode) {
            case DRAG_MOVE:
                cfg.setOffsetX(dragOffsetX + dx);
                cfg.setOffsetY(dragOffsetY - dy);
                break;
            case DRAG_WIDTH:
                cfg.setCardWidth(dragWidth + dx);
                break;
            case DRAG_HEIGHT:
                cfg.setCardHeight(dragHeight + dy);
                break;
            case DRAG_BOTH:
                cfg.setCardWidth(dragWidth + dx);
                cfg.setCardHeight(dragHeight + dy);
                break;
            default:
                break;
        }
        dirty = true;
    }

    @Override
    protected void mouseReleased(int mouseX, int mouseY, int state) {
        if (dragMode != DRAG_NONE) {
            dragMode = DRAG_NONE;
            save();
        }
        super.mouseReleased(mouseX, mouseY, state);
    }

    @Override
    public void onGuiClosed() {
        save();
        super.onGuiClosed();
    }

    @Override
    public boolean doesGuiPauseGame() {
        return false;
    }

    private void save() {
        if (dirty && PickupToastMod.config != null) {
            PickupToastMod.config.save();
            dirty = false;
        }
    }

    private String toggleLabel() {
        ModConfig cfg = PickupToastMod.config;
        boolean on = cfg == null || cfg.enabled;
        return "掉落提示: " + (on ? "开" : "关");
    }

    private int hotbarRight() {
        return res.getScaledWidth() / 2 + 91;
    }

    private int hotbarTop() {
        return res.getScaledHeight() - 22;
    }

    private int newestCardY(int cardHeight) {
        return hotbarTop() - PickupToastMod.config.offsetY - (cardHeight + GAP);
    }

    private void drawHotbarPreview() {
        int left = res.getScaledWidth() / 2 - 91;
        int top = hotbarTop();
        for (int i = 0; i < 9; i++) {
            int x = left + i * 20;
            drawRect(x, top, x + 20, top + 20, 0x99FFFFFF);
            drawRect(x + 1, top + 1, x + 19, top + 19, 0x66000000);
        }
        drawRect(left, top, left + 20, top + 2, 0xFFFFD54F);
        drawRect(left, top + 18, left + 20, top + 20, 0xFFFFD54F);
        drawRect(left, top, left + 2, top + 20, 0xFFFFD54F);
        drawRect(left + 18, top, left + 20, top + 20, 0xFFFFD54F);
    }

    private void drawPreviewCards() {
        ModConfig cfg = PickupToastMod.config;
        if (cfg == null) {
            return;
        }

        int x = hotbarRight() + cfg.offsetX;
        int bottom = hotbarTop() - cfg.offsetY;

        for (int i = 0; i < PREVIEW_CARDS; i++) {
            int y = bottom - (PREVIEW_CARDS - i) * (cfg.cardHeight + GAP);
            boolean newest = i == PREVIEW_CARDS - 1;
            drawCardPreview(x, y, newest, cfg.cardWidth, cfg.cardHeight);
        }
    }

    private void drawCardPreview(int x, int y, boolean newest, int w, int h) {
        drawRect(x, y, x + w, y + h, 0xFF888888);
        drawRect(x + 1, y + 1, x + w - 1, y + h - 1, 0xEE2C2C2A);
        drawRect(x + 2, y + 3, x + 4, y + h - 3, 0xFF55FF55);

        if (newest) {
            drawRect(x - 1, y - 1, x + w + 1, y, 0xFFFFD54F);
            drawRect(x - 1, y + h, x + w + 1, y + h + 1, 0xFFFFD54F);
            drawRect(x - 1, y - 1, x, y + h + 1, 0xFFFFD54F);
            drawRect(x + w, y - 1, x + w + 1, y + h + 1, 0xFFFFD54F);

            drawRect(x + w - 2, y + h / 2 - 4, x + w + 1, y + h / 2 + 4, 0xFFFFD54F);
            drawRect(x + w / 2 - 4, y + h - 2, x + w / 2 + 4, y + h + 1, 0xFFFFD54F);
            drawRect(x + w - 5, y + h - 5, x + w + 2, y + h + 2, 0xFFFFFF00);
        }

        GlStateManager.color(1f, 1f, 1f, 1f);
        RenderHelper.enableGUIStandardItemLighting();
        mc.getRenderItem().renderItemAndEffectIntoGUI(sample, x + 6, y + (h - 16) / 2);
        RenderHelper.disableStandardItemLighting();
        GlStateManager.disableLighting();

        String count = "x3";
        int badgeW = Math.max(14, fontRenderer.getStringWidth(count) + 6);
        int badgeX = x + w - 4 - badgeW;
        int badgeY = y + (h - 12) / 2;
        drawRect(badgeX, badgeY, badgeX + badgeW, badgeY + 12, 0xEE444444);
        drawString(fontRenderer, count,
                badgeX + (badgeW - fontRenderer.getStringWidth(count)) / 2,
                badgeY + 2, 0xFFFFFF);

        String name = "钻石";
        int nameMax = w - 26 - badgeW - 10;
        if (fontRenderer.getStringWidth(name) > nameMax) {
            name = fontRenderer.trimStringToWidth(name, Math.max(0, nameMax - 3)) + "...";
        }
        drawString(fontRenderer, name, x + 26, y + (h - 9) / 2, 0xFFFFFF);
    }
}
