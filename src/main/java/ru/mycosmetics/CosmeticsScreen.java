package ru.mycosmetics;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.ingame.InventoryScreen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.text.Text;
import net.minecraft.util.Util;
import java.util.List;

public class CosmeticsScreen extends Screen {
    private final Screen parent;
    private CosmeticPalettes.Slot activeSlot = CosmeticPalettes.Slot.WINGS;
    private String query = "";
    private int page = 0;
    private static final int PER_PAGE = 9;

    public CosmeticsScreen(Screen parent) {
        super(Text.literal("My Cosmetics"));
        this.parent = parent;
    }

    @Override
    protected void init() {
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
        String selectedId = CosmeticConfig.get().equipped.get(activeSlot);

        int gx = 16, gy = 66;
        for (int i = start; i < end; i++) {
            CosmeticPalettes.ItemDef item = filtered.get(i);
            boolean eq = item.id().equals(selectedId);
            String label = (eq ? "✓ " : "") + item.name();
            addDrawableChild(ButtonWidget.builder(Text.literal(label), b -> {
                CosmeticConfig.get().equipped.put(activeSlot, item.id());
                CosmeticConfig.save();
                clearAndInit();
            }).dimensions(gx, gy, 108, 34).build());

            gx += 113;
            if ((i - start + 1) % 3 == 0) {
                gx = 16;
                gy += 40;
            }
        }

        addDrawableChild(ButtonWidget.builder(Text.literal("Готово"), b -> close())
            .dimensions(width - 140, height - 32, 120, 20).build());
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        super.render(ctx, mouseX, mouseY, delta);
        String activeId = CosmeticConfig.get().equipped.get(activeSlot);
        CosmeticPalettes.ItemDef activeItem = CosmeticPalettes.find(activeSlot, activeId);
        String activeName = activeItem != null ? activeItem.name() : "Нет";

        ctx.drawTextWithShadow(textRenderer, "Категория: " + activeSlot.label + " (20 шт.) | Стр. " + (page + 1), 16, height - 26, 0xCCCCCC);
        ctx.drawTextWithShadow(textRenderer, "Выбрано: " + activeName, width - 155, 24, 0xFFE066);

        if (client != null && client.player != null) {
            int previewX = width - 85;
            int previewY = height / 2;
            float spin = (Util.getMeasuringTimeMs() % 12000L) / 12000f * 60f - 30f;
            InventoryScreen.drawEntity(ctx, width - 155, 38, width - 15, height - 44, 52, 0.0625f,
                previewX + spin, previewY, mouseY, client.player);
        }
    }

    @Override
    public void close() {
        if (client != null) client.setScreen(parent);
    }
}
