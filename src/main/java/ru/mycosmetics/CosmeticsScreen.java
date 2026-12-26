package ru.mycosmetics;

import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.ingame.InventoryScreen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.util.Util;
import java.util.ArrayList;
import java.util.List;

public class CosmeticsScreen extends Screen {
    private final Screen parent;
    private CosmeticPalettes.Slot activeSlot = CosmeticPalettes.Slot.WINGS;
    private String query = "";
    private int page = 0;
    private static final int PER_PAGE = 9;
    private static final int COLS = 3;
    private static final int CARD_W = 104;
    private static final int CARD_H = 52;

    private record CardEntry(int x, int y, int w, int h, CosmeticPalettes.ItemDef item) {}
    private final List<CardEntry> cards = new ArrayList<>();

    public CosmeticsScreen(Screen parent) {
        super(Text.literal("My Cosmetics"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        cards.clear();

        int tabX = 16;
        for (CosmeticPalettes.Slot slot : CosmeticPalettes.Slot.values()) {
            String title = (slot == activeSlot) ? "[" + slot.label + "]" : slot.label;
            addDrawableChild(ButtonWidget.builder(Text.literal(title), b -> {
                activeSlot = slot;
                page = 0;
                clearAndInit();
            }).dimensions(tabX, 12, 64, 20).build());
            tabX += 67;
        }

        TextFieldWidget search = new TextFieldWidget(textRenderer, 16, 38, 170, 20, Text.literal("Поиск..."));
        search.setText(query);
        search.setChangedListener(s -> {
            query = s.toLowerCase();
            page = 0;
            clearAndInit();
        });
        addDrawableChild(search);

        addDrawableChild(ButtonWidget.builder(Text.literal("Снять"), b -> {
            CosmeticConfig.get().equipped.remove(activeSlot);
            CosmeticConfig.save();
            clearAndInit();
        }).dimensions(192, 38, 56, 20).build());

        List<CosmeticPalettes.ItemDef> filtered = CosmeticPalettes.list(activeSlot).stream()
            .filter(it -> it.name().toLowerCase().contains(query) || it.id().toLowerCase().contains(query))
            .toList();

        int maxPage = Math.max(0, (filtered.size() - 1) / PER_PAGE);
        if (page > maxPage) page = maxPage;

        addDrawableChild(ButtonWidget.builder(Text.literal("<"), b -> {
            if (page > 0) { page--; clearAndInit(); }
        }).dimensions(254, 38, 22, 20).build());

        addDrawableChild(ButtonWidget.builder(Text.literal(">"), b -> {
            if (page < maxPage) { page++; clearAndInit(); }
        }).dimensions(280, 38, 22, 20).build());

        int start = page * PER_PAGE;
        int end = Math.min(filtered.size(), start + PER_PAGE);

        int gx = 16;
        int gy = 66;
        for (int i = start; i < end; i++) {
            CosmeticPalettes.ItemDef item = filtered.get(i);
            cards.add(new CardEntry(gx, gy, CARD_W, CARD_H, item));
            gx += CARD_W + 8;
            if ((i - start + 1) % COLS == 0) {
                gx = 16;
                gy += CARD_H + 8;
            }
        }

        addDrawableChild(ButtonWidget.builder(Text.literal("Готово"), b -> close())
            .dimensions(width - 140, height - 32, 120, 20).build());
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubled) {
        if (super.mouseClicked(click, doubled)) return true;
        if (click.button() == 0) {
            double mx = click.x();
            double my = click.y();
            for (CardEntry c : cards) {
                if (mx >= c.x && mx <= c.x + c.w && my >= c.y && my <= c.y + c.h) {
                    CosmeticConfig.get().equipped.put(activeSlot, c.item.id());
                    CosmeticConfig.save();
                    clearAndInit();
                    return true;
                }
            }
        }
        return false;
    }

    private void drawRectBorder(DrawContext ctx, int x, int y, int w, int h, int color) {
        ctx.fill(x, y, x + w, y + 1, color);
        ctx.fill(x, y + h - 1, x + w, y + h, color);
        ctx.fill(x, y + 1, x + 1, y + h - 1, color);
        ctx.fill(x + w - 1, y + 1, x + w, y + h - 1, color);
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        super.render(ctx, mouseX, mouseY, delta);

        String selectedId = CosmeticConfig.get().equipped.get(activeSlot);
        CosmeticPalettes.ItemDef activeItem = CosmeticPalettes.find(activeSlot, selectedId);

        for (CardEntry c : cards) {
            boolean equipped = c.item.id().equals(selectedId);
            boolean hovered = mouseX >= c.x && mouseX <= c.x + c.w && mouseY >= c.y && mouseY <= c.y + c.h;

            int bg = equipped ? 0xCC2A1B4A : (hovered ? 0xCC262A36 : 0xB814161D);
            int border = equipped ? 0xFF9D4EDD : (hovered ? 0xFF6C7A96 : 0xFF343A46);
            ctx.fill(c.x, c.y, c.x + c.w, c.y + c.h, bg);
            drawRectBorder(ctx, c.x, c.y, c.w, c.h, border);

            int iconW = c.w - 12;
            int iconH = c.h - 8;

            Identifier baseTex = TextureManager.getBaseTexture(c.item);
            if (baseTex != null) {
                ctx.drawTexture(RenderPipelines.GUI_TEXTURED, baseTex, c.x + 6, c.y + 4, 0f, 0f, iconW, iconH, iconW, iconH);
            }

            Identifier glowTex = TextureManager.getGlowTexture(c.item);
            if (glowTex != null) {
                ctx.drawTexture(RenderPipelines.GUI_TEXTURED, glowTex, c.x + 6, c.y + 4, 0f, 0f, iconW, iconH, iconW, iconH);
            }

            if (equipped) {
                ctx.fill(c.x + c.w - 14, c.y + 3, c.x + c.w - 3, c.y + 14, 0xFF38B000);
            }
        }

        ctx.drawTextWithShadow(textRenderer, activeSlot.label + " | " + (page + 1), 16, height - 26, 0xCCCCCC);

        if (client != null && client.player != null) {
            int previewX = width - 85;
            int previewY = height / 2;
            float spin = (Util.getMeasuringTimeMs() % 12000L) / 12000f * 60f - 30f;
            InventoryScreen.drawEntity(ctx, width - 155, 38, width - 15, height - 44, 52, 0.0625f,
                previewX + spin, previewY, client.player);

            if (activeItem != null) {
                Identifier tex = TextureManager.getBaseTexture(activeItem);
                if (tex != null) {
                    ctx.drawTexture(RenderPipelines.GUI_TEXTURED, tex, width - 145, height - 76, 0f, 0f, 28, 28, 28, 28);
                }
            }
        }
    }

    @Override
    public void close() {
        if (client != null) client.setScreen(parent);
    }
}
