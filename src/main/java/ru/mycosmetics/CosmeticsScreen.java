package ru.mycosmetics;

import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.ingame.InventoryScreen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.client.render.RenderLayers;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.util.Util;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class CosmeticsScreen extends Screen {
    private final Screen parent;
    private int tab = 0; // 0:Крылья, 1:Щиты/Спина, 2:Плащи, 3:Голова, 4:Шея, 5:Пояс, 6:Питомцы, 7:Частицы
    private static final String[] TABS = {"Крылья", "Спина", "Плащи", "Голова", "Шея", "Пояс", "Питомцы", "Эффекты"};
    private TextFieldWidget searchBox;
    private int scrollRow = 0;
    private long lastScanTime = 0;

    private record CardItem(String id, String title, String subtitle, Identifier previewTex, int color, boolean isCustomFile) {}

    public CosmeticsScreen(Screen parent) {
        super(Text.literal("MyCosmetics Library"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        int winX = this.width / 2 - 225;
        int winY = 26;

        // Верхние вкладки категорий
        for (int i = 0; i < TABS.length; i++) {
            final int idx = i;
            String label = (tab == i ? "§b" + TABS[i] : "§7" + TABS[i]);
            this.addDrawableChild(ButtonWidget.builder(Text.literal(label), b -> {
                this.tab = idx;
                this.scrollRow = 0;
                this.clearAndInit();
            }).dimensions(winX + i * 42, winY - 20, 41, 18).build());
        }

        // Поле поиска (как Search/URL в MoreCosmetics)
        this.searchBox = new TextFieldWidget(this.textRenderer, winX + 36, winY + 6, 222, 16, Text.literal("Поиск..."));
        this.searchBox.setPlaceholder(Text.literal("§7Поиск косметики или файла..."));
        this.addDrawableChild(this.searchBox);

        // Кнопка снять текущий слот (крестик справа от поиска)
        this.addDrawableChild(ButtonWidget.builder(Text.literal("§c×"), b -> {
            clearCurrentSlot();
            CosmeticConfig.save();
        }).dimensions(winX + 262, winY + 6, 18, 16).build());

        // Кнопка обновить папку (круглая стрелка)
        this.addDrawableChild(ButtonWidget.builder(Text.literal("§a↻"), b -> {
            TextureManager.reloadAll();
        }).dimensions(winX + 283, winY + 6, 18, 16).build());

        // Кнопки слева на боковой панели (Папка / Снять всё)
        this.addDrawableChild(ButtonWidget.builder(Text.literal("📁"), b -> {
            Util.getOperatingSystem().open(TextureManager.BASE_DIR.toFile());
        }).dimensions(winX + 6, winY + 32, 22, 22).build());

        this.addDrawableChild(ButtonWidget.builder(Text.literal("§c🗑"), b -> {
            CosmeticConfig c = CosmeticConfig.INSTANCE;
            c.wingStyle = "NONE"; c.headStyle = "NONE"; c.neckStyle = "NONE";
            c.backStyle = "NONE"; c.waistStyle = "NONE"; c.petStyle = "NONE"; c.trailType = "NONE";
            CosmeticConfig.save();
        }).dimensions(winX + 6, winY + 58, 22, 22).build());

        // Кнопка Готово внизу справа
        this.addDrawableChild(ButtonWidget.builder(Text.literal("§aГотово"), b -> {
            CosmeticConfig.save();
            if (this.client != null) this.client.setScreen(this.parent);
        }).dimensions(winX + 318, winY + 178, 125, 20).build());
    }

    private List<CardItem> buildCardsForTab() {
        List<CardItem> list = new ArrayList<>();
        switch (tab) {
            case 0 -> { // КРЫЛЬЯ (вшитые + все PNG из папки wings)
                list.add(new CardItem("ANGEL", "Ангельские", "MyCosmetics", CosmeticFeatureRenderer.getBuiltinWing("ANGEL"), 0xFFFFFFFF, false));
                list.add(new CardItem("DEMON", "Демонические", "MyCosmetics", CosmeticFeatureRenderer.getBuiltinWing("DEMON"), 0xFFCC1122, false));
                list.add(new CardItem("CYBER", "Кибер-неон", "MyCosmetics", CosmeticFeatureRenderer.getBuiltinWing("CYBER"), 0xFF00E5FF, false));
                list.add(new CardItem("ICE", "Ледяные", "MyCosmetics", CosmeticFeatureRenderer.getBuiltinWing("ICE"), 0xFF4FC3F7, false));
                list.add(new CardItem("FIRE", "Огненные", "MyCosmetics", CosmeticFeatureRenderer.getBuiltinWing("FIRE"), 0xFFFF7043, false));
                list.add(new CardItem("BUTTERFLY", "Бабочка", "MyCosmetics", CosmeticFeatureRenderer.getBuiltinWing("BUTTERFLY"), 0xFFFF80AB, false));
                list.add(new CardItem("DRAGON_WING", "Драконьи", "MyCosmetics", CosmeticFeatureRenderer.getBuiltinWing("DRAGON_WING"), 0xFF8E24AA, false));
                list.add(new CardItem("CELESTIAL", "Небесные", "MyCosmetics", CosmeticFeatureRenderer.getBuiltinWing("CELESTIAL"), 0xFFFFB300, false));
                for (String file : TextureManager.getFiles("wings")) {
                    list.add(new CardItem(file, file.replace(".png", ""), "Папка wings", TextureManager.getTexture("wings", file), 0xFFFFFFFF, true));
                }
            }
            case 1 -> { // СПИНА / ЩИТЫ (вшитые + все PNG из папки shields)
                list.add(new CardItem("KATANAS", "Две катаны", "MyCosmetics", null, 0xFFD0DCEB, false));
                list.add(new CardItem("SCYTHE", "Коса смерти", "MyCosmetics", null, 0xFFC8283C, false));
                list.add(new CardItem("BACKPACK", "Рюкзак", "MyCosmetics", null, 0xFF465F41, false));
                for (String file : TextureManager.getFiles("shields")) {
                    list.add(new CardItem(file, file.replace(".png", ""), "Папка shields", TextureManager.getTexture("shields", file), 0xFFFFFFFF, true));
                }
            }
            case 2 -> { // ПЛАЩИ (все PNG из папки capes + базовый)
                list.add(new CardItem("BUILTIN_CAPE", "Кибер-плащ", "MyCosmetics", CosmeticFeatureRenderer.getBuiltinWing("CYBER"), 0xFF00E5FF, false));
                for (String file : TextureManager.getFiles("capes")) {
                    list.add(new CardItem(file, file.replace(".png", ""), "Папка capes", TextureManager.getTexture("capes", file), 0xFFFFFFFF, true));
                }
            }
            case 3 -> { // ГОЛОВА
                list.add(new CardItem("CAT_EARS_BLACK", "Чёрные ушки", "MyCosmetics", null, 0xFF282832, false));
                list.add(new CardItem("CAT_EARS_WHITE", "Белые ушки", "MyCosmetics", null, 0xFFF5F5FA, false));
                list.add(new CardItem("HORNS", "Рожки демона", "MyCosmetics", null, 0xFFA0141E, false));
                list.add(new CardItem("HALO", "Светящийся нимб", "MyCosmetics", null, 0xFFFFDC3C, false));
                list.add(new CardItem("CROWN", "Корона короля", "MyCosmetics", null, 0xFFFAC323, false));
                list.add(new CardItem("VISOR", "Кибер-визор", "MyCosmetics", null, 0xFF00E6FF, false));
            }
            case 4 -> { // ШЕЯ
                list.add(new CardItem("GOLD_CHAIN", "Золотая цепь", "MyCosmetics", null, 0xFFF5C32D, false));
                list.add(new CardItem("DIAMOND_CHAIN", "Алмазная цепь", "MyCosmetics", null, 0xFF50EBFF, false));
                list.add(new CardItem("CHOKER", "Чокер с шипами", "MyCosmetics", null, 0xFF202028, false));
                list.add(new CardItem("SCARF", "Красный шарф", "MyCosmetics", null, 0xFFC8232D, false));
                list.add(new CardItem("BANDANA", "Чёрная бандана", "MyCosmetics", null, 0xFF30303C, false));
            }
            case 5 -> { // ПОЯС / ХВОСТЫ
                list.add(new CardItem("FOX_TAIL", "Лисий хвост", "MyCosmetics", null, 0xFFEB731E, false));
                list.add(new CardItem("DEMON_TAIL", "Хвост демона", "MyCosmetics", null, 0xFFD2192D, false));
                list.add(new CardItem("BELT_KATANA", "Катана на поясе", "MyCosmetics", null, 0xFFF0BE28, false));
                list.add(new CardItem("AURA_RING", "Неоновая аура", "MyCosmetics", null, 0xFFAA3CFF, false));
            }
            case 6 -> { // ПИТОМЦЫ
                list.add(new CardItem("DRAGON", "Мини-Дракон", "MyCosmetics", null, 0xFF7B1FA2, false));
                list.add(new CardItem("WISP", "Дух-огонёк", "MyCosmetics", null, 0xFF50E6FF, false));
                list.add(new CardItem("SLIME", "Мини-Слайм", "MyCosmetics", null, 0xFF5ADC5A, false));
                list.add(new CardItem("GHOST", "Призрак", "MyCosmetics", null, 0xFFF0F5FF, false));
                list.add(new CardItem("CUBE", "Золотой куб", "MyCosmetics", null, 0xFFFFBE3C, false));
            }
            case 7 -> { // ЭФФЕКТЫ
                list.add(new CardItem("HEART", "Сердечки", "MyCosmetics", null, 0xFFFF4081, false));
                list.add(new CardItem("FLAME", "Огонь", "MyCosmetics", null, 0xFFFF6D00, false));
                list.add(new CardItem("SNOWFLAKE", "Снежинки", "MyCosmetics", null, 0xFF80D8FF, false));
                list.add(new CardItem("PORTAL", "Портал", "MyCosmetics", null, 0xFFD500F9, false));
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
                if (item.isCustomFile) { c.wingStyle = "CUSTOM"; c.selectedWingFile = item.id; }
                else { c.wingStyle = item.id; }
            }
            case 1 -> {
                if (item.isCustomFile) { c.backStyle = "SHIELD"; c.selectedBackFile = item.id; }
                else { c.backStyle = item.id; }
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

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        // Авто-сканирование папок раз в 2 секунды, чтобы закинутые файлы появлялись сразу
        if (System.currentTimeMillis() - lastScanTime > 2000) {
            lastScanTime = System.currentTimeMillis();
        }

        int winX = this.width / 2 - 225;
        int winY = 26;

        // Тёмное окно библиотеки (как в MoreCosmetics)
        context.fill(winX, winY, winX + 308, winY + 198, 0xEE141519);
        context.fill(winX, winY, winX + 32, winY + 198, 0xFF0E0F12); // левый сайдбар
        context.drawBorder(winX, winY, 308, 198, 0xFF2E3138);

        // Иконка бренда слева сверху
        context.fill(winX + 6, winY + 6, winX + 26, winY + 26, 0xFF5865F2);
        context.drawCenteredTextWithShadow(this.textRenderer, Text.literal("§lM"), winX + 16, winY + 12, 0xFFFFFF);

        // Сетка карточек 3x3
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

            // Фон карточки и подсветка при наведении/выборе
            context.fill(cx, cy, cx + cardW, cy + cardH, hovered ? 0xFF262932 : 0xFF1C1E24);
            if (selected) context.drawBorder(cx, cy, cardW, cardH, 0xFF00E676);
            else if (hovered) context.drawBorder(cx, cy, cardW, cardH, 0xFF7289DA);

            // Превью текстуры внутри карточки
            int prevX = cx + 18;
            int prevY = cy + 4;
            int prevW = 48;
            int prevH = 26;
            if (item.previewTex != null) {
                context.drawTexture(RenderLayers::getGuiTextured, item.previewTex, prevX, prevY, 0, 0, prevW, prevH, prevW, prevH);
            } else {
                // Цветной значок 3D-модели, если это объемный аксессуар (катаны, ушки, цепь, питомец)
                context.fill(prevX + 12, prevY + 3, prevX + 36, prevY + 23, item.color);
                context.drawBorder(prevX + 12, prevY + 3, 24, 20, 0x88FFFFFF);
            }

            // Название и подпись снизу карточки (как в MoreCosmetics)
            String shortTitle = item.title.length() > 13 ? item.title.substring(0, 12) + ".." : item.title;
            context.drawCenteredTextWithShadow(this.textRenderer, Text.literal(shortTitle), cx + cardW / 2, cy + 32, selected ? 0x00E676 : 0xFFFFFF);
            context.drawCenteredTextWithShadow(this.textRenderer, Text.literal("§7" + item.subtitle), cx + cardW / 2, cy + 42, 0x888888);
        }

        // Подпись снизу под окном (как "Textures provided by...")
        context.drawTextWithShadow(this.textRenderer, Text.literal("§7MyCosmetics Local Engine • Папка: config/mycosmetics"), winX + 2, winY + 202, 0x777777);

        // Правый блок с живым 3D-персонажем
        int pX1 = winX + 318;
        int pY1 = winY;
        int pX2 = pX1 + 125;
        int pY2 = winY + 172;
        context.fill(pX1, pY1, pX2, pY2, 0x88141519);
        context.drawBorder(pX1, pY1, 125, 172, 0xFF2E3138);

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
            int winX = this.width / 2 - 225;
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
