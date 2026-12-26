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

    public CosmeticsScreen(Screen parent) { super(Text.literal("MyCosmetics — Гардероб")); this.parent = parent; }

    @Override
    protected void init() {
        int winX = this.width / 2 - 220, winY = 26, tabW = 54;
        for (int i = 0; i < TABS.length; i++) {
            final int idx = i;
            this.addDrawableChild(ButtonWidget.builder(Text.literal(tab == i ? "§d§l" + TABS[i] : "§7" + TABS[i]), b -> {
                this.tab = idx; this.scrollRow = 0; this.clearAndInit();
            }).dimensions(winX + i * 55, 5, tabW, 18).build());
        }
        this.searchBox = new TextFieldWidget(this.textRenderer, winX + 36, winY + 6, 195, 16, Text.literal("Поиск..."));
        this.searchBox.setPlaceholder(Text.literal("§7Поиск среди 160 предметов..."));
        this.addDrawableChild(this.searchBox);
        this.addDrawableChild(ButtonWidget.builder(Text.literal("§cСнять"), b -> { clearCurrentSlot(); CosmeticConfig.save(); }).dimensions(winX + 235, winY + 6, 44, 16).build());
        this.addDrawableChild(ButtonWidget.builder(Text.literal("§a↻"), b -> TextureManager.reloadAll()).dimensions(winX + 282, winY + 6, 18, 16).build());
        this.addDrawableChild(ButtonWidget.builder(Text.literal("📁"), b -> Util.getOperatingSystem().open(TextureManager.BASE_DIR.toFile())).dimensions(winX + 5, winY + 32, 22, 22).build());
        this.addDrawableChild(ButtonWidget.builder(Text.literal("§c🗑"), b -> {
            CosmeticConfig c = CosmeticConfig.INSTANCE;
            c.wingStyle = "NONE"; c.headStyle = "NONE"; c.neckStyle = "NONE"; c.backStyle = "NONE"; c.waistStyle = "NONE"; c.petStyle = "NONE"; c.trailType = "NONE";
            CosmeticConfig.save();
        }).dimensions(winX + 5, winY + 58, 22, 22).build());
        this.addDrawableChild(ButtonWidget.builder(Text.literal("§a§lГотово"), b -> {
            CosmeticConfig.save(); if (this.client != null) this.client.setScreen(this.parent);
        }).dimensions(winX + 312, winY + 178, 128, 20).build());
    }

    private void addAll(List<CardItem> list, String cat, String[][] items) {
        for (String[] it : items) list.add(new CardItem(it[0], it[1], cat, CosmeticFeatureRenderer.getItemIcon(it[0]), false));
    }

    private List<CardItem> buildCardsForTab() {
        List<CardItem> list = new ArrayList<>();
        switch (tab) {
            case 0 -> {
                addAll(list, "Крылья", new String[][]{
                    {"VALKYRIE","Валькирия"},{"ABYSS","Крылья Бездны"},{"ROSE","Кровавая роза"},{"PREDATOR","Хищник"},{"MECHA","Меха-кибер"},
                    {"THORN","Изумрудный шип"},{"PHOENIX","Феникс"},{"FROST","Ледяной шторм"},{"SHADOW","Тень ночи"},{"SAKURA","Сакура"},
                    {"SOLAR","Солнечный свет"},{"VOID","Пустота"},{"EMERALD","Изумруд"},{"RUBY","Рубин"},{"SAPPHIRE","Сапфир"},
                    {"AMETHYST","Аметист"},{"CYBER_PINK","Неон-роза"},{"TOXIC","Токсик"},{"ANGEL_DARK","Падший ангел"},{"ASTRAL","Астрал"}
                });
                for (String file : TextureManager.getFiles("wings")) list.add(new CardItem(file, file.replace(".png", ""), "Свой PNG", TextureManager.getTexture("wings", file), true));
            }
            case 1 -> {
                addAll(list, "Спина", new String[][]{
                    {"KATANAS","Алые катаны"},{"KATANAS_ICE","Ледяные катаны"},{"KATANAS_GOLD","Золотые катаны"},{"KATANAS_VOID","Катаны Бездны"},
                    {"SCYTHE","Коса смерти"},{"SCYTHE_SOUL","Коса душ"},{"SCYTHE_GOLD","Золотая коса"},{"BACKPACK","Рюкзак лесника"},
                    {"BACKPACK_DESERT","Рюкзак пустыни"},{"BACKPACK_SNOW","Зимний рюкзак"},{"BACKPACK_BLACK","Чёрный рюкзак"},
                    {"GREATSWORD","Двуручный меч"},{"GREATSWORD_FIRE","Огненный клинок"},{"GREATSWORD_VOID","Клинок Пустоты"},
                    {"AXE_WAR","Боевой топор"},{"AXE_FROST","Ледяной топор"},{"TRIDENT_BACK","Трезубец"},{"JETPACK","Джетпак"},
                    {"GUITAR","Электрогитара"},{"QUIVER","Колчан стрел"}
                });
                for (String file : TextureManager.getFiles("shields")) list.add(new CardItem(file, file.replace(".png", ""), "Щит PNG", TextureManager.getTexture("shields", file), true));
            }
            case 2 -> {
                addAll(list, "Плащи", new String[][]{
                    {"CAPE_ABYSS","Плащ Бездны"},{"CAPE_ROYAL","Королевский"},{"CAPE_FROST","Морозный"},{"CAPE_EMERALD","Изумрудный"},{"CAPE_SUN","Солнечный"},
                    {"CAPE_SHADOW","Теневой"},{"CAPE_SAKURA","Сакура"},{"CAPE_CYBER","Кибер-неон"},{"CAPE_CRIMSON","Алый"},{"CAPE_GOLD","Золотой"},
                    {"CAPE_VOID","Пустота"},{"CAPE_OCEAN","Океан"},{"CAPE_TOXIC","Токсик"},{"CAPE_WHITE","Белый шёлк"},{"CAPE_LAVA","Лавовый"},
                    {"CAPE_MINT","Мятный"},{"CAPE_ROSE","Розовый"},{"CAPE_STORM","Шторм"},{"CAPE_AMBER","Янтарь"},{"CAPE_NEON","Ультрафиолет"}
                });
                for (String file : TextureManager.getFiles("capes")) list.add(new CardItem(file, file.replace(".png", ""), "Плащ PNG", TextureManager.getTexture("capes", file), true));
            }
            case 3 -> addAll(list, "Голова", new String[][]{
                {"CAT_EARS_BLACK","Чёрные ушки"},{"CAT_EARS_WHITE","Белые ушки"},{"CAT_EARS_FOX","Лисьи ушки"},{"CAT_EARS_PURPLE","Неон-ушки"},
                {"HORNS","Рожки демона"},{"HORNS_GOLD","Золотые рога"},{"HORNS_ICE","Ледяные рога"},{"HORNS_VOID","Рога Бездны"},
                {"HALO","Золотой нимб"},{"HALO_VOID","Нимб Бездны"},{"HALO_CRIMSON","Алый нимб"},{"HALO_CYBER","Кибер-нимб"},
                {"CROWN","Корона короля"},{"CROWN_ICE","Ледяная корона"},{"CROWN_DARK","Тёмная корона"},{"VISOR","Кибер-визор"},
                {"VISOR_RED","Красный визор"},{"VISOR_GOLD","Золотой визор"},{"HEADPHONES","Наушники"},{"TOPHAT","Цилиндр"}
            });
            case 4 -> addAll(list, "Шея", new String[][]{
                {"GOLD_CHAIN","Золотая цепь"},{"DIAMOND_CHAIN","Алмазная цепь"},{"SILVER_CHAIN","Серебро-цепь"},{"RUBY_CHAIN","Рубин-цепь"},
                {"EMERALD_CHAIN","Изумруд-цепь"},{"VOID_CHAIN","Цепь Бездны"},{"CHOKER","Чокер с шипами"},{"CHOKER_RED","Красный чокер"},
                {"CHOKER_GOLD","Золотой чокер"},{"CHOKER_NEON","Неон-чокер"},{"SCARF","Красный шарф"},{"SCARF_BLUE","Синий шарф"},
                {"SCARF_GREEN","Зелёный шарф"},{"SCARF_PURPLE","Фиол. шарф"},{"SCARF_WHITE","Белый шарф"},{"BANDANA","Чёрная бандана"},
                {"BANDANA_RED","Красная бандана"},{"BANDANA_BLUE","Синяя бандана"},{"BANDANA_PURPLE","Фиол. бандана"},{"TIE_RED","Алый галстук"}
            });
            case 5 -> addAll(list, "Пояс", new String[][]{
                {"FOX_TAIL","Лисий хвост"},{"FOX_TAIL_WHITE","Белый хвост"},{"FOX_TAIL_SHADOW","Теневой хвост"},{"FOX_TAIL_GOLD","Золотой хвост"},
                {"DEMON_TAIL","Хвост демона"},{"DEMON_TAIL_VOID","Хвост Бездны"},{"DEMON_TAIL_ICE","Ледяной хвост"},{"DEMON_TAIL_GOLD","Золотой хвост 2"},
                {"BELT_KATANA","Катана на поясе"},{"BELT_KATANA_RED","Алая катана"},{"BELT_KATANA_CYAN","Кибер-катана"},{"AURA_RING","Неон-аура"},
                {"AURA_FIRE","Огненная аура"},{"AURA_FROST","Ледяная аура"},{"AURA_TOXIC","Токсик-аура"},{"AURA_GOLD","Золотая аура"},
                {"BELT_POUCHES","Сумки на пояс"},{"BELT_CHAMPION","Пояс чемпиона"},{"WOLF_TAIL","Волчий хвост"},{"CAT_TAIL","Кошачий хвост"}
            });
            case 6 -> addAll(list, "Питомцы", new String[][]{
                {"DRAGON","Мини-Дракон"},{"DRAGON_FIRE","Огненный дракон"},{"DRAGON_ICE","Ледяной дракон"},{"DRAGON_GOLD","Золотой дракон"},
                {"WISP","Дух-огонёк"},{"WISP_SOUL","Дух душ"},{"WISP_FIRE","Огненный дух"},{"WISP_VOID","Дух Бездны"},
                {"SLIME","Мини-Слайм"},{"SLIME_MAGMA","Лава-слайм"},{"SLIME_BLUE","Синий слайм"},{"SLIME_PINK","Розовый слайм"},
                {"GHOST","Призрак"},{"GHOST_VOID","Тёмный призрак"},{"GHOST_MINT","Мятный призрак"},{"CUBE","Золотой куб"},
                {"CUBE_RUBY","Рубин-куб"},{"CUBE_EMERALD","Изумруд-куб"},{"MINI_BEE","Мини-Пчёлка"},{"MINI_ROBOT","Мини-Робот"}
            });
            case 7 -> addAll(list, "Эффекты", new String[][]{
                {"HEART","Сердечки"},{"FLAME","Огонь"},{"SNOWFLAKE","Снежинки"},{"PORTAL","Портал"},{"SPARKLE","Искры"},
                {"SMOKE","Дым"},{"NOTES","Ноты"},{"TOTEM","Тотем"},{"SOUL","Души"},{"WATER","Капли воды"},
                {"LAVA","Капли лавы"},{"SLIME_PART","Слизь"},{"CHERRY","Лепестки"},{"END_ROD","Свет Края"},{"DRAGON_BREATH","Дыхание"},
                {"ENCHANT","Руны"},{"CRIT","Криты"},{"HAPPY","Изумруды"},{"WITCH","Магия"},{"CLOUD","Облачка"}
            });
        }
        String query = searchBox != null ? searchBox.getText().trim().toLowerCase(Locale.ROOT) : "";
        if (!query.isEmpty()) list.removeIf(item -> !item.title.toLowerCase(Locale.ROOT).contains(query));
        return list;
    }

    private boolean isSelected(CardItem item) {
        CosmeticConfig c = CosmeticConfig.INSTANCE;
        return switch (tab) {
            case 0 -> item.isCustomFile ? ("CUSTOM".equals(c.wingStyle) && item.id.equals(c.selectedWingFile)) : item.id.equals(c.wingStyle);
            case 1 -> item.isCustomFile ? ("SHIELD".equals(c.backStyle) && item.id.equals(c.selectedBackFile)) : item.id.equals(c.backStyle);
            case 2 -> item.isCustomFile ? ("CAPE_CUSTOM".equals(c.backStyle) && item.id.equals(c.selectedBackFile)) : item.id.equals(c.backStyle);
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
            case 0 -> { if (item.isCustomFile) { c.wingStyle = "CUSTOM"; c.selectedWingFile = item.id; } else c.wingStyle = item.id; }
            case 1 -> { if (item.isCustomFile) { c.backStyle = "SHIELD"; c.selectedBackFile = item.id; } else c.backStyle = item.id; }
            case 2 -> { if (item.isCustomFile) { c.backStyle = "CAPE_CUSTOM"; c.selectedBackFile = item.id; } else c.backStyle = item.id; }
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
        ctx.fill(x, y, x + w, y + 1, color); ctx.fill(x, y + h - 1, x + w, y + h, color);
        ctx.fill(x, y, x + 1, y + h, color); ctx.fill(x + w - 1, y, x + w, y + h, color);
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        int winX = this.width / 2 - 220, winY = 26;
        context.fill(winX, winY, winX + 306, winY + 198, 0xEE131419);
        context.fill(winX, winY, winX + 32, winY + 198, 0xFF0D0E12);
        drawRectBorder(context, winX, winY, 306, 198, 0xFF2B2D36);
        context.fill(winX + 5, winY + 6, winX + 27, winY + 26, 0xFF7C3AED);
        context.drawCenteredTextWithShadow(this.textRenderer, Text.literal("§lM"), winX + 16, winY + 12, 0xFFFFFF);
        List<CardItem> cards = buildCardsForTab();
        int gridX = winX + 38, gridY = winY + 28, cardW = 84, cardH = 52, gap = 5, startIdx = scrollRow * 3;
        for (int i = 0; i < 9; i++) {
            int idx = startIdx + i;
            if (idx >= cards.size()) break;
            CardItem item = cards.get(idx);
            int cx = gridX + (i % 3) * (cardW + gap), cy = gridY + (i / 3) * (cardH + gap);
            boolean hovered = mouseX >= cx && mouseX <= cx + cardW && mouseY >= cy && mouseY <= cy + cardH, selected = isSelected(item);
            context.fill(cx, cy, cx + cardW, cy + cardH, hovered ? 0xFF242731 : 0xFF1A1C23);
            if (selected) drawRectBorder(context, cx, cy, cardW, cardH, 0xFF8B5CF6);
            else if (hovered) drawRectBorder(context, cx, cy, cardW, cardH, 0xFF5B21B6);
            if (item.previewTex != null) context.drawTexture(RenderPipelines.GUI_TEXTURED, item.previewTex, cx + 26, cy + 3, 0, 0, 32, 26, 32, 26);
            String shortTitle = item.title.length() > 13 ? item.title.substring(0, 12) + ".." : item.title;
            context.drawCenteredTextWithShadow(this.textRenderer, Text.literal(shortTitle), cx + cardW / 2, cy + 31, selected ? 0xC4B5FD : 0xFFFFFF);
            context.drawCenteredTextWithShadow(this.textRenderer, Text.literal("§7" + item.categoryLabel), cx + cardW / 2, cy + 41, 0x888899);
        }
        int pX1 = winX + 312, pY1 = winY, pX2 = pX1 + 128, pY2 = winY + 172;
        context.fill(pX1, pY1, pX2, pY2, 0x99131419);
        drawRectBorder(context, pX1, pY1, 128, 172, 0xFF2B2D36);
        if (this.client != null && this.client.player != null) InventoryScreen.drawEntity(context, pX1 + 10, pY1 + 10, pX2 - 10, pY2 - 10, 52, 0.0625f, mouseX, mouseY, this.client.player);
        super.render(context, mouseX, mouseY, delta);
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubled) {
        if (click.button() == 0) {
            int winX = this.width / 2 - 220, winY = 26, gridX = winX + 38, gridY = winY + 28, cardW = 84, cardH = 52, gap = 5, startIdx = scrollRow * 3;
            List<CardItem> cards = buildCardsForTab();
            for (int i = 0; i < 9; i++) {
                int idx = startIdx + i;
                if (idx >= cards.size()) break;
                int cx = gridX + (i % 3) * (cardW + gap), cy = gridY + (i / 3) * (cardH + gap);
                if (click.x() >= cx && click.x() <= cx + cardW && click.y() >= cy && click.y() <= cy + cardH) { selectCard(cards.get(idx)); return true; }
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
