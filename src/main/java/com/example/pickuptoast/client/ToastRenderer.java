package com.example.pickuptoast.client;

import com.example.pickuptoast.PickupToastMod;
import com.example.pickuptoast.config.ModConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.renderer.BufferBuilder;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraftforge.client.event.GuiScreenEvent;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import org.lwjgl.opengl.GL11;

import java.util.List;

public class ToastRenderer {
    private static final int GAP = 4;

    private long lastFrame = 0L;

    @SubscribeEvent
    public void onRenderOverlay(RenderGameOverlayEvent.Post event) {
        if (event.getType() != RenderGameOverlayEvent.ElementType.HOTBAR) {
            return;
        }
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.currentScreen != null) {
            return; // 打开 GUI 时改由 DrawScreenEvent 绘制，保证卡片显示在界面之上
        }
        renderToasts(mc, event.getResolution(), false);
    }

    @SubscribeEvent
    public void onGuiDraw(GuiScreenEvent.DrawScreenEvent.Post event) {
        if (event.getGui() instanceof GuiPickupToastConfig) {
            return; // 配置界面自身绘制预览卡片，避免重叠
        }
        Minecraft mc = Minecraft.getMinecraft();
        renderToasts(mc, new ScaledResolution(mc), true);
    }

    private void renderToasts(Minecraft mc, ScaledResolution res, boolean guiMode) {
        ModConfig cfg = PickupToastMod.config;
        if (cfg == null || !cfg.enabled) {
            return;
        }

        List<PickupToast> toasts = ToastManager.getToasts();
        if (toasts.isEmpty()) {
            return;
        }

        long now = System.currentTimeMillis();
        ToastManager.removeExpired(now);
        if (toasts.isEmpty()) {
            return;
        }

        int x = res.getScaledWidth() / 2 + 91 + cfg.offsetX;
        int bottom = res.getScaledHeight() - 22 - cfg.offsetY;

        long delta = lastFrame == 0L ? 16L : Math.max(0L, Math.min(100L, now - lastFrame));
        lastFrame = now;

        GlStateManager.pushMatrix();
        GlStateManager.enableBlend();
        GlStateManager.tryBlendFuncSeparate(
                GlStateManager.SourceFactor.SRC_ALPHA,
                GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA,
                GlStateManager.SourceFactor.ONE,
                GlStateManager.DestFactor.ZERO
        );
        GlStateManager.disableDepth();
        GlStateManager.color(1f, 1f, 1f, 1f);

        int cardW = cfg.cardWidth;
        int cardH = cfg.cardHeight;
        FontRenderer font = mc.fontRenderer;
        int count = toasts.size();

        for (int i = 0; i < count; i++) {
            PickupToast toast = toasts.get(i);
            float alpha = toast.alpha(now, cfg.lifeMs, cfg.fadeMs, cfg.forceFadeMs);
            if (alpha <= 0f) {
                continue;
            }

            int targetY = bottom - (count - i) * (cardH + GAP);
            if (Float.isNaN(toast.renderY)) {
                toast.renderY = targetY;
            } else {
                toast.renderY += (targetY - toast.renderY) * Math.min(1f, delta / 80f);
            }

            float progress = Math.min(1f, (now - toast.born) / (float) Math.max(1, cfg.slideInMs));
            float eased = 1f - (1f - progress) * (1f - progress);
            int px = x + (int) (8f * (1f - eased));
            int py = Math.round(toast.renderY);

            drawCard(px, py, alpha, cfg.rarityBar ? toast.rarityColor : -1, cardW, cardH);

            GlStateManager.color(1f, 1f, 1f, alpha);
            RenderHelper.enableGUIStandardItemLighting();
            mc.getRenderItem().renderItemAndEffectIntoGUI(toast.stack, px + 6, py + (cardH - 16) / 2);
            RenderHelper.disableStandardItemLighting();
            GlStateManager.disableLighting();
            GlStateManager.color(1f, 1f, 1f, 1f);

            String countText = "×" + toast.count;
            int badgeW = Math.max(14, font.getStringWidth(countText) + 6);
            int badgeX = px + cardW - 4 - badgeW;
            int badgeY = py + (cardH - 12) / 2;

            GlStateManager.disableTexture2D();
            drawChamfered(badgeX, badgeY, badgeW, 12, 0x444444, alpha * 0.95f);
            GlStateManager.enableTexture2D();

            int textAlpha = (int) (alpha * 255f);
            int textColor = (textAlpha << 24) | 0xFFFFFF;
            font.drawString(countText,
                    badgeX + (badgeW - font.getStringWidth(countText)) / 2,
                    badgeY + 2, textColor, true);

            String name = toast.name;
            int nameMax = cardW - 26 - badgeW - 10;
            if (font.getStringWidth(name) > nameMax) {
                String dots = "...";
                name = font.trimStringToWidth(name, Math.max(0, nameMax - font.getStringWidth(dots))) + dots;
            }
            font.drawString(name, px + 26, py + (cardH - 9) / 2, textColor, true);
        }

        GlStateManager.color(1f, 1f, 1f, 1f);
        if (guiMode) {
            GlStateManager.disableDepth();
        } else {
            GlStateManager.enableDepth();
        }
        GlStateManager.disableBlend();
        GlStateManager.popMatrix();
    }

    private static void drawCard(int x, int y, float alpha, int rarityColor, int cardW, int cardH) {
        GlStateManager.disableTexture2D();
        drawChamfered(x, y, cardW, cardH, 0x888888, alpha * 0.9f);
        drawChamfered(x + 1, y + 1, cardW - 2, cardH - 2, 0x2C2C2A, alpha * 0.88f);
        if (rarityColor >= 0) {
            drawQuad(x + 2, y + 3, x + 4, y + cardH - 3, rarityColor, alpha);
        }
        GlStateManager.enableTexture2D();
    }

    private static void drawChamfered(int x, int y, int w, int h, int color, float alpha) {
        drawQuad(x + 2, y, x + w - 2, y + 1, color, alpha);
        drawQuad(x + 2, y + h - 1, x + w - 2, y + h, color, alpha);
        drawQuad(x, y + 2, x + 1, y + h - 2, color, alpha);
        drawQuad(x + w - 1, y + 2, x + w, y + h - 2, color, alpha);
        drawQuad(x + 1, y + 1, x + w - 1, y + h - 1, color, alpha);
    }

    private static void drawQuad(float x1, float y1, float x2, float y2, int color, float alpha) {
        float r = (color >> 16 & 255) / 255f;
        float g = (color >> 8 & 255) / 255f;
        float b = (color & 255) / 255f;

        BufferBuilder buffer = Tessellator.getInstance().getBuffer();
        buffer.begin(GL11.GL_QUADS, DefaultVertexFormats.POSITION_COLOR);
        buffer.pos(x1, y1, 0).color(r, g, b, alpha).endVertex();
        buffer.pos(x1, y2, 0).color(r, g, b, alpha).endVertex();
        buffer.pos(x2, y2, 0).color(r, g, b, alpha).endVertex();
        buffer.pos(x2, y1, 0).color(r, g, b, alpha).endVertex();
        Tessellator.getInstance().draw();
    }
}
