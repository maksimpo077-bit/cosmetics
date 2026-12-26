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
import java.util.Locale;

public class CosmeticsScreen extends Screen {
    private final Screen parent;
    private int tab = 0;
    private static final String[] TABS = {"Крылья", "Спина", "Плащи", "Голова", "Шея", "Пояс", "Питомцы", "Эффекты"};
    private TextFieldWidget searchBox;
    private int scrollRow = 0;

    private record CardItem(String id, String title, String categoryLabel, Identifier previewTex, boolean isCustomFile) {}

    public CosmeticsScreen(Screen parent) {
        super(Text.literal("MyCosmetics — Гардероб"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        int winX = this.width / 2 - 220;
        int winY = 26;

        int tabW = 54;
        for (int i = 0; i < TABS.length; i++) {
            final int idx = i;
            String label = (tab == i ? "§d§l" + TABS[i] : "§7" + TABS[i]);
            this.addDrawableChild(ButtonWidget.builder(Text.literal(label), b -> {
                this.tab = idx;
                this.scrollRow = 0;
                this.clearAndInit();
            }).dimensions(winX + i * 55, 5, tabW, 18).build());
        }

        this.searchBox = new TextFieldWidget(this.textRenderer, winX + 36, winY + 6, 195, 16, Text.literal("Поиск..."));
        this.searchBox.setPlaceholder(Text.literal("§7Поиск косметики или файла..."));
        this.addDrawableChild(this.searchBox);

        this.addDrawableChild(ButtonWidget.builder(Text.literal("§cСнять"), b -> {
            clearCurrentSlot();
            CosmeticConfig.save();
        }).dimensions(winX + 235, winY + 6, 44, 16).build());

        this.addDrawableChild(ButtonWidget.builder(Text.literal("§a↻"), b -> TextureManager.reloadAll())
                .dimensions(winX + 282, winY + 6, 18, 16).build());

        this.addDrawableChild(ButtonWidget.builder(Text.literal("📁"), b -> Util.getOperatingSystem().open(TextureManager.BASE_DIR.toFile()))
                .dimensions(winX + 5, winY + 32, 22, 22).build());

        this.addDrawableChild(ButtonWidget.builder(Text.literal("§c🗑"), b -> {
            CosmeticConfig c = CosmeticConfig.INSTANCE;
            c.wingStyle = "NONE";
            c.headStyle = "NONE";
            c.neckStyle = "NONE";
            c.backStyle = "NONE";
            c.waistStyle = "NONE";
            c.petStyle = "NONE";
            c.trailType = "NONE";
            CosmeticConfig.save();
        }).dimensions(winX + 5, winY + 58, 22, 22).build());

        this.addDrawableChild(ButtonWidget.builder(Text.literal("§a§lГотово"), b -> {
            CosmeticConfig.save();
            if (this.client != null) this.client.setScreen(this.parent);
        }).dimensions(winX + 312, winY + 178, 128, 20).build());
    }

    private List<CardItem> buildCardsForTab() {
        List<CardItem> list = new ArrayList<>();
        switch (tab) {
            case 0 -> {
                list.add(new CardItem("VALKYRIE", "Валькирия", "Крылья", CosmeticFeatureRenderer.getItemIcon("VALKYRIE"), false));
                list.add(new CardItem("ABYSS", "Крылья Бездны", "Крылья", CosmeticFeatureRenderer.getItemIcon("ABYSS"), false));
                list.add(new CardItem("TENTACLES", "Алые щупальца", "Крылья", CosmeticFeatureRenderer.getItemIcon("TENTACLES"), false));
                list.add(new CardItem("WYVERN", "Ледяной Виверн", "Крылья", CosmeticFeatureRenderer.getItemIcon("WYVERN"), false));
                list.add(new CardItem("ROSE", "Кровавая роза", "Крылья", CosmeticFeatureRenderer.getItemIcon("ROSE"), false));
                list.add(new CardItem("PREDATOR", "Хищник", "Крылья", CosmeticFeatureRenderer.getItemIcon("PREDATOR"), false));
                list.add(new CardItem("MECHA", "Меха-кибер", "Крылья", CosmeticFeatureRenderer.getItemIcon("MECHA"), false));
                list.add(new CardItem("THORN", "Изумрудный шип", "Крылья", CosmeticFeatureRenderer.getItemIcon("THORN"), false));
                for (String file : TextureManager.getFiles("wings")) {
                    list.add(new CardItem(file, file.replace(".png", ""), "Свой PNG", TextureManager.getTexture("wings", file), true));
                }
            }
            case 1 -> {
                list.add(new CardItem("KATANAS", "Две катаны", "Спина", CosmeticFeatureRenderer.getItemIcon("KATANAS"), false));
                list.add(new CardItem("SCYTHE", "Коса смерти", "Спина", CosmeticFeatureRenderer.getItemIcon("SCYTHE"), false));
                list.add(new CardItem("BACKPACK", "Рюкзак", "Спина", CosmeticFeatureRenderer.getItemIcon("BACKPACK"), false));
                for (String file : TextureManager.getFiles("shields")) {
                    list.add(new CardItem(file, file.replace(".png", ""), "Щит PNG", TextureManager.getTexture("shields", file), true));
                }
            }
            case 2 -> {
                list.add(new CardItem("BUILTIN_CAPE", "Плащ Бездны", "Плащи", CosmeticFeatureRenderer.getItemIcon("BUILTIN_CAPE"), false));
                for (String file : TextureManager.getFiles("capes")) {
                    list.add(new CardItem(file, file.replace(".png", ""), "Плащ PNG", TextureManager.getTexture("capes", file), true));
                }
            }
            case 3 -> {
                list.add(new CardItem("CAT_EARS_BLACK", "Чёрные ушки", "Голова", CosmeticFeatureRenderer.getItemIcon("CAT_EARS_BLACK"), false));
                list.add(new CardItem("CAT_EARS_WHITE", "Белые ушки", "Голова", CosmeticFeatureRenderer.getItemIcon("CAT_EARS_WHITE"), false));
                list.add(new CardItem("HORNS", "Рожки демона", "Голова", CosmeticFeatureRenderer.getItemIcon("HORNS"), false));
                list.add(new CardItem("HALO", "Нимб", "Голова", CosmeticFeatureRenderer.getItemIcon("HALO"), false));
                list.add(new CardItem("CROWN", "Корона короля", "Голова", CosmeticFeatureRenderer.getItemIcon("CROWN"), false));
                list.add(new CardItem("VISOR", "Кибер-визор", "Голова", CosmeticFeatureRenderer.getItemIcon("VISOR"), false));
            }
            case 4 -> {
                list.add(new CardItem("GOLD_CHAIN", "Золотая цепь", "Шея", CosmeticFeatureRenderer.getItemIcon("GOLD_CHAIN"), false));
                list.add(new CardItem("DIAMOND_CHAIN", "Алмазная цепь", "Шея", CosmeticFeatureRenderer.getItemIcon("DIAMOND_CHAIN"), false));
                list.add(new CardItem("CHOKER", "Чокер с шипами", "Шея", CosmeticFeatureRenderer.getItemIcon("CHOKER"), false));
                list.add(new CardItem("SCARF", "Красный шарф", "Шея", CosmeticFeatureRenderer.getItemIcon("SCARF"), false));
                list.add(new CardItem("BANDANA", "Чёрная бандана", "Шея", CosmeticFeatureRenderer.getItemIcon("BANDANA"), false));
            }
            case 5 -> {
                list.add(new CardItem("FOX_TAIL", "Лисий хвост", "Пояс", CosmeticFeatureRenderer.getItemIcon("FOX_TAIL"), false));
                list.add(new CardItem("DEMON_TAIL", "Хвост демона", "Пояс", CosmeticFeatureRenderer.getItemIcon("DEMON_TAIL"), false));
                list.add(new CardItem("BELT_KATANA", "Катана на поясе", "Пояс", CosmeticFeatureRenderer.getItemIcon("BELT_KATANA"), false));
                list.add(new CardItem("AURA_RING", "Неоновая аура", "Пояс", CosmeticFeatureRenderer.getItemIcon("AURA_RING"), false));
            }
            case 6 -> {
                list.add(new CardItem("DRAGON", "Мини-Дракон", "Питомцы", CosmeticFeatureRenderer.getItemIcon("DRAGON"), false));
                list.add(new CardItem("WISP", "Дух-огонёк", "Питомцы", CosmeticFeatureRenderer.getItemIcon("WISP"), false));
                list.add(new CardItem("SLIME", "Мини-Слайм", "Питомцы", CosmeticFeatureRenderer.getItemIcon("SLIME"), false));
                list.add(new CardItem("GHOST", "Призрак", "Питомцы", CosmeticFeatureRenderer.getItemIcon("GHOST"), false));
                list.add(new CardItem("CUBE", "Золотой куб", "Питомцы", CosmeticFeatureRenderer.getItemIcon("CUBE"), false));
            }
            case 7 -> {
                list.add(new CardItem("HEART", "Сердечки", "Эффекты", CosmeticFeatureRenderer.getItemIcon("HEART"), false));
                list.add(new CardItem("FLAME", "Огонь", "Эффекты", CosmeticFeatureRenderer.getItemIcon("FLAME"), false));
                list.add(new CardItem("SNOWFLAKE", "Снежинки", "Эффекты", CosmeticFeatureRenderer.getItemIcon("SNOWFLAKE"), false));
                list.add(new CardItem("PORTAL", "Портал", "Эффекты", CosmeticFeatureRenderer.getItemIcon("PORTAL"), false));
            }
        }

        String query = searchBox != null ? searchBox.getText().trim().toLowerCase(Locale.ROOT) : "";
        if (!query.isEmpty()) {
            list.removeIf(item -> !item.title.toLowerCase(Locale.ROOT).contains(query));
        }
        return list;
    }

    private boolean isSelected(CardItem item) {
        CosmeticConfig c = CosmeticConfig.INSTANCE;
        return switch (tab) {
            case 0 -> item.isCustomFile ? ("CUSTOM".equals(c.wingStyle) && item.id.equals(c.selectedWingFile)) : item.id.equals(c.wingStyle);
            case 1 -> item.isCustomFile ? ("SHIELD".equals(c.backStyle) && item.id.equals(c.selectedBackFile)) : item.id.equals(c.backStyle);
            case 2 -> item.isCustomFile ? ("CAPE".equals(c.backStyle) && item.id.equals(c.selectedBackFile)) : ("CAPE".equals(c.backStyle) && c.selectedBackFile.isEmpty());
            case 3 -> item.id.equals(c.headStyle);
            case 4 -> item.id.equals(c.neckStyle);
            case 5 -> item.id.equals(c.waistStyle);
            case 6 -> item.id.equals(c.petStyle);
            case 7 -> item.id.equals(c.trailType);
            default -> false;
        };
    }

    private void selectCard(CardItem item) {
        CosmeticConfig c = CosmeticConfig.INSTANCE;
        switch (tab) {
            case 0 -> {
                if (item.isCustomFile) {
                    c.wingStyle = "CUSTOM";
                    c.selectedWingFile = item.id;
                } else {
                    c.wingStyle = item.id;
                }
            }
            case 1 -> {
                if (item.isCustomFile) {
                    c.backStyle = "SHIELD";
                    c.selectedBackFile = item.id;
                } else {
                    c.backStyle = item.id;
                }
            }
            case 2 -> {
                c.backStyle = "CAPE";
                c.selectedBackFile = item.isCustomFile ? item.id : "";
            }
            case 3 -> c.headStyle = item.id;
            case 4 -> c.neckStyle = item.id;
            case 5 -> c.waistStyle = item.id;
            case 6 -> c.petStyle = item.id;
            case 7 -> c.trailType = item.id;
        }
        CosmeticConfig.save();
    }

    private void clearCurrentSlot() {
        CosmeticConfig c = CosmeticConfig.INSTANCE;
        switch (tab) {
            case 0 -> c.wingStyle = "NONE";
            case 1, 2 -> c.backStyle = "NONE";
            case 3 -> c.headStyle = "NONE";
            case 4 -> c.neckStyle = "NONE";
            case 5 -> c.waistStyle = "NONE";
            case 6 -> c.petStyle = "NONE";
            case 7 -> c.trailType = "NONE";
        }
    }

    private void drawRectBorder(DrawContext ctx, int x, int y, int w, int h, int color) {
        ctx.fill(x, y, x + w, y + 1, color);
        ctx.fill(x, y + h - 1, x + w, y + h, color);
        ctx.fill(x, y, x + 1, y + h, color);
        ctx.fill(x + w - 1, y, x + w, y + h, color);
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        int winX = this.width / 2 - 220;
        int winY = 26;

        context.fill(winX, winY, winX + 306, winY + 198, 0xEE131419);
        context.fill(winX, winY, winX + 32, winY + 198, 0xFF0D0E12);
        drawRectBorder(context, winX, winY, 306, 198, 0xFF2B2D36);

        context.fill(winX + 5, winY + 6, winX + 27, winY + 26, 0xFF7C3AED);
        context.drawCenteredTextWithShadow(this.textRenderer, Text.literal("§lM"), winX + 16, winY + 12, 0xFFFFFF);

        List<CardItem> cards = buildCardsForTab();
        int gridX = winX + 38;
        int gridY = winY + 28;
        int cardW = 84;
        int cardH = 52;
        int gap = 5;

        int startIdx = scrollRow * 3;
        for (int i = 0; i < 9; i++) {
            int idx = startIdx + i;
            if (idx >= cards.size()) break;
            CardItem item = cards.get(idx);
            int col = i % 3;
            int row = i / 3;
            int cx = gridX + col * (cardW + gap);
            int cy = gridY + row * (cardH + gap);

            boolean hovered = mouseX >= cx && mouseX <= cx + cardW && mouseY >= cy && mouseY <= cy + cardH;
            boolean selected = isSelected(item);

            context.fill(cx, cy, cx + cardW, cy + cardH, hovered ? 0xFF242731 : 0xFF1A1C23);
            if (selected) drawRectBorder(context, cx, cy, cardW, cardH, 0xFF8B5CF6);
            else if (hovered) drawRectBorder(context, cx, cy, cardW, cardH, 0xFF5B21B6);

            int prevX = cx + 26;
            int prevY = cy + 3;
            int prevW = 32;
            int prevH = 26;
            if (item.previewTex != null) {
                context.drawTexture(RenderPipelines.GUI_TEXTURED, item.previewTex, prevX, prevY, 0, 0, prevW, prevH, prevW, prevH);
            }

            String shortTitle = item.title.length() > 13 ? item.title.substring(0, 12) + ".." : item.title;
            context.drawCenteredTextWithShadow(this.textRenderer, Text.literal(shortTitle), cx + cardW / 2, cy + 31, selected ? 0xC4B5FD : 0xFFFFFF);
            context.drawCenteredTextWithShadow(this.textRenderer, Text.literal("§7" + item.categoryLabel), cx + cardW / 2, cy + 41, 0x888899);
        }

        int pX1 = winX + 312;
        int pY1 = winY;
        int pX2 = pX1 + 128;
        int pY2 = winY + 172;
        context.fill(pX1, pY1, pX2, pY2, 0x99131419);
        drawRectBorder(context, pX1, pY1, 128, 172, 0xFF2B2D36);

        if (this.client != null && this.client.player != null) {
            InventoryScreen.drawEntity(context, pX1 + 10, pY1 + 10, pX2 - 10, pY2 - 10, 52, 0.0625f, mouseX, mouseY, this.client.player);
        } else {
            context.drawCenteredTextWithShadow(this.textRenderer, Text.literal("Зайди в мир,"), (pX1 + pX2) / 2, pY1 + 72, 0xAAAAAA);
            context.drawCenteredTextWithShadow(this.textRenderer, Text.literal("чтобы видеть 3D"), (pX1 + pX2) / 2, pY1 + 85, 0xAAAAAA);
        }

        super.render(context, mouseX, mouseY, delta);
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubled) {
        if (click.button() == 0) {
            int winX = this.width / 2 - 220;
            int winY = 26;
            int gridX = winX + 38;
            int gridY = winY + 28;
            int cardW = 84;
            int cardH = 52;
            int gap = 5;

            List<CardItem> cards = buildCardsForTab();
            int startIdx = scrollRow * 3;
            for (int i = 0; i < 9; i++) {
                int idx = startIdx + i;
                if (idx >= cards.size()) break;
                int col = i % 3;
                int row = i / 3;
                int cx = gridX + col * (cardW + gap);
                int cy = gridY + row * (cardH + gap);
                if (click.x() >= cx && click.x() <= cx + cardW && click.y() >= cy && click.y() <= cy + cardH) {
                    selectCard(cards.get(idx));
                    return true;
                }
            }
        }
        return super.mouseClicked(click, doubled);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
        List<CardItem> cards = buildCardsForTab();
        int maxRows = Math.max(0, (int) Math.ceil(cards.size() / 3.0) - 3);
        if (verticalAmount < 0 && scrollRow < maxRows) scrollRow++;
        else if (verticalAmount > 0 && scrollRow > 0) scrollRow--;
        return true;
    }
}
