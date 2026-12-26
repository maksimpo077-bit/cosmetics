package ru.mycosmetics;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.ingame.InventoryScreen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.client.texture.NativeImageBackedTexture;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.util.Util;
import net.minecraft.util.math.RotationAxis;
import java.util.*;

public class CosmeticsScreen extends Screen {
    private final Screen parent;
    private int tab = 0;
    private static final String[] TABS = {"Крылья", "Спина", "Плащи", "Голова", "Шея", "Пояс", "Питомцы", "Эффекты"};
    private static final Map<String, Identifier> MENU_ICONS = new HashMap<>();
    private TextFieldWidget searchBox;
    private int scrollRow = 0;
    private float userYawOffset = 0.0f;

    private record CardItem(String id, String title, String categoryLabel, Identifier previewTex, boolean isCustomFile) {}

    public CosmeticsScreen(Screen parent) {
        super(Text.literal("MyCosmetics — Гардероб"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        int winX = this.width / 2 - 220, winY = 26, tabW = 54;
        for (int i = 0; i < TABS.length; i++) {
            final int idx = i;
            this.addDrawableChild(ButtonWidget.builder(Text.literal(tab == i ? "§d§l" + TABS[i] : "§7" + TABS[i]), b -> {
                this.tab = idx;
                this.scrollRow = 0;
                this.clearAndInit();
            }).dimensions(winX + i * 55, 5, tabW, 18).build());
        }
        this.searchBox = new TextFieldWidget(this.textRenderer, winX + 36, winY + 6, 195, 16, Text.literal("Поиск..."));
        this.searchBox.setPlaceholder(Text.literal("§7Поиск..."));
        this.addDrawableChild(this.searchBox);
        this.addDrawableChild(ButtonWidget.builder(Text.literal("§cСнять"), b -> {
            clearCurrentSlot();
            CosmeticConfig.save();
        }).dimensions(winX + 235, winY + 6, 44, 16).build());
        this.addDrawableChild(ButtonWidget.builder(Text.literal("§a↻"), b -> TextureManager.reloadAll()).dimensions(winX + 282, winY + 6, 18, 16).build());
        this.addDrawableChild(ButtonWidget.builder(Text.literal("📁"), b -> Util.getOperatingSystem().open(TextureManager.BASE_DIR.toFile())).dimensions(winX + 5, winY + 32, 22, 22).build());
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

    private static int blend(int cA, int cB, double t) {
        t = Math.max(0.0, Math.min(1.0, t));
        int r = (int) (((cA >> 16) & 0xFF) * (1 - t) + ((cB >> 16) & 0xFF) * t);
        int g = (int) (((cA >> 8) & 0xFF) * (1 - t) + ((cB >> 8) & 0xFF) * t);
        int b = (int) ((cA & 0xFF) * (1 - t) + (cB & 0xFF) * t);
        return (r << 16) | (g << 8) | b;
    }

    private static int argb(int rgb, double a) {
        return ((int) (Math.max(0.0, Math.min(1.0, a)) * 255.0) << 24) | (rgb & 0xFFFFFF);
    }

    public static Identifier getMenuIcon(String id, int tabIdx) {
        if (MENU_ICONS.containsKey(id)) return MENU_ICONS.get(id);
        int S = 1024;
        NativeImage img = new NativeImage(S, S, true);
        int[] p = CosmeticFeatureRenderer.getPalette(id);
        int c0 = (p[0] << 16) | (p[1] << 8) | p[2];
        int c1 = (p[3] << 16) | (p[4] << 8) | p[5];
        int c2 = (p[6] << 16) | (p[7] << 8) | p[8];
        for (int x = 0; x < S; x++) {
            for (int y = 0; y < S; y++) {
                double u = (x + 0.5) / S, v = (y + 0.5) / S;
                int col = argb(blend(c0, c1, v), 1.0);
                if (u < 0.04 || u > 0.96 || v < 0.03 || v > 0.97) col = argb(c2, 1.0);
                img.setColorArgb(x, y, col);
            }
        }
        Identifier texId = Identifier.of("mycosmetics", "cape_hd1024_" + id.toLowerCase());
        MinecraftClient.getInstance().getTextureManager().registerTexture(texId, new NativeImageBackedTexture(texId::toString, img));
        MENU_ICONS.put(id, texId);
        return texId;
    }

    private void addAll(List<CardItem> list, String cat, String[][] items) {
        for (String[] it : items) list.add(new CardItem(it[0], it[1], cat, null, false));
    }

    private List<CardItem> buildCardsForTab() {
        List<CardItem> list = new ArrayList<>();
        switch (tab) {
            case 0 -> {
                addAll(list, "Крылья", new String[][]{
                    {"VALKYRIE", "Валькирия"}, {"ABYSS", "Крылья Бездны"}, {"ROSE", "Кровавая роза"}, {"PREDATOR", "Хищник"}, {"MECHA", "Меха-кибер"},
                    {"THORN", "Изумрудный шип"}, {"PHOENIX", "Феникс"}, {"FROST", "Ледяной шторм"}, {"SHADOW", "Тень ночи"}, {"SAKURA", "Сакура"},
                    {"SOLAR", "Солнечный свет"}, {"VOID", "Пустота"}, {"EMERALD", "Изумруд"}, {"RUBY", "Рубин"}, {"SAPPHIRE", "Сапфир"},
                    {"AMETHYST", "Аметист"}, {"CYBER_PINK", "Неон-роза"}, {"TOXIC", "Токсик"}, {"ANGEL_DARK", "Падший ангел"}, {"ASTRAL", "Астрал"}
                });
                for (String f : TextureManager.getFiles("wings")) {
                    list.add(new CardItem(f, f.replace(".png", ""), "Свой PNG", TextureManager.getTexture("wings", f), true));
                }
            }
            case 1 -> {
                addAll(list, "Спина", new String[][]{
                    {"KATANAS", "Алые катаны"}, {"KATANAS_ICE", "Ледяные катаны"}, {"KATANAS_GOLD", "Золотые катаны"}, {"KATANAS_VOID", "Катаны Бездны"},
                    {"SCYTHE", "Коса смерти"}, {"SCYTHE_SOUL", "Коса душ"}, {"SCYTHE_GOLD", "Золотая коса"}, {"BACKPACK", "Рюкзак лесника"},
                    {"BACKPACK_DESERT", "Рюкзак пустыни"}, {"BACKPACK_SNOW", "Зимний рюкзак"}, {"BACKPACK_BLACK", "Чёрный рюкзак"},
                    {"GREATSWORD", "Двуручный меч"}, {"GREATSWORD_FIRE", "Огненный клинок"}, {"GREATSWORD_VOID", "Клинок Пустоты"},
                    {"AXE_WAR", "Боевой топор"}, {"AXE_FROST", "Ледяной топор"}, {"TRIDENT_BACK", "Трезубец"}, {"JETPACK", "Джетпак"},
                    {"GUITAR", "Электрогитара"}, {"QUIVER", "Колчан стрел"}
                });
                for (String f : TextureManager.getFiles("shields")) {
                    list.add(new CardItem(f, f.replace(".png", ""), "Щит PNG", TextureManager.getTexture("shields", f), true));
                }
            }
            case 2 -> {
                addAll(list, "Плащи", new String[][]{
                    {"CAPE_ABYSS", "Плащ Бездны"}, {"CAPE_ROYAL", "Королевский"}, {"CAPE_FROST", "Морозный"}, {"CAPE_EMERALD", "Изумрудный"}, {"CAPE_SUN", "Солнечный"},
                    {"CAPE_SHADOW", "Теневой"}, {"CAPE_SAKURA", "Сакура"}, {"CAPE_CYBER", "Кибер-неон"}, {"CAPE_CRIMSON", "Алый"}, {"CAPE_GOLD", "Золотой"},
                    {"CAPE_VOID", "Пустота"}, {"CAPE_OCEAN", "Океан"}, {"CAPE_TOXIC", "Токсик"}, {"CAPE_WHITE", "Белый шёлк"}, {"CAPE_LAVA", "Лавовый"},
                    {"CAPE_MINT", "Мятный"}, {"CAPE_ROSE", "Розовый"}, {"CAPE_STORM", "Шторм"}, {"CAPE_AMBER", "Янтарь"}, {"CAPE_NEON", "Ультрафиолет"}
                });
                for (String f : TextureManager.getFiles("capes")) {
                    list.add(new CardItem(f, f.replace(".png", ""), "Плащ PNG", TextureManager.getTexture("capes", f), true));
                }
            }
            case 3 -> addAll(list, "Голова", new String[][]{
                {"CAP_RED", "Красная кепка"}, {"CAP_BLACK", "Чёрная кепка"}, {"CAP_NEON", "Кибер-кепка"}, {"HAT_WITCH", "Шляпа ведьмы"},
                {"HAT_COWBOY", "Ковбой-шляпа"}, {"SAMURAI_HELM", "Шлем самурая"}, {"TOPHAT", "Цилиндр"}, {"CROWN", "Корона короля"},
                {"CROWN_ICE", "Ледяная корона"}, {"CAT_EARS_BLACK", "Чёрные ушки"}, {"CAT_EARS_WHITE", "Белые ушки"}, {"CAT_EARS_FOX", "Лисьи ушки"},
                {"HORNS", "Рожки демона"}, {"HORNS_GOLD", "Золотые рога"}, {"HORNS_VOID", "Рога Бездны"}, {"HALO", "Золотой нимб"},
                {"HALO_VOID", "Нимб Бездны"}, {"HALO_CYBER", "Кибер-нимб"}, {"VISOR", "Кибер-визор"}, {"VISOR_RED", "Красный визор"},
                {"AVIATORS", "Очки-авиаторы"}, {"NINJA_BAND", "Повязка ниндзя"}, {"HEADPHONES", "Наушники"}, {"CROWN_DARK", "Тёмная корона"}
            });
            case 4 -> addAll(list, "Шея", new String[][]{
                {"GOLD_CHAIN", "Золотая цепь"}, {"DIAMOND_CHAIN", "Алмазная цепь"}, {"SILVER_CHAIN", "Серебро-цепь"}, {"RUBY_CHAIN", "Рубин-цепь"},
                {"EMERALD_CHAIN", "Изумруд-цепь"}, {"VOID_CHAIN", "Цепь Бездны"}, {"CHOKER", "Чокер с шипами"}, {"CHOKER_RED", "Красный чокер"},
                {"CHOKER_GOLD", "Золотой чокер"}, {"CHOKER_NEON", "Неон-чокер"}, {"SCARF", "Красный шарф"}, {"SCARF_BLUE", "Синий шарф"},
                {"SCARF_GREEN", "Зелёный шарф"}, {"SCARF_PURPLE", "Фиол. шарф"}, {"SCARF_WHITE", "Белый шарф"}, {"BANDANA", "Чёрная бандана"},
                {"BANDANA_RED", "Красная бандана"}, {"BANDANA_BLUE", "Синяя бандана"}, {"BANDANA_PURPLE", "Фиол. бандана"}, {"TIE_RED", "Алый галстук"}
            });
            case 5 -> addAll(list, "Пояс", new String[][]{
                {"FOX_TAIL", "Лисий хвост"}, {"FOX_TAIL_WHITE", "Белый хвост"}, {"FOX_TAIL_SHADOW", "Теневой хвост"}, {"FOX_TAIL_GOLD", "Золотой хвост"},
                {"DEMON_TAIL", "Хвост демона"}, {"DEMON_TAIL_VOID", "Хвост Бездны"}, {"DEMON_TAIL_ICE", "Ледяной хвост"}, {"DEMON_TAIL_GOLD", "Золотой хвост 2"},
                {"BELT_KATANA", "Катана на поясе"}, {"BELT_KATANA_RED", "Алая катана"}, {"BELT_KATANA_CYAN", "Кибер-катана"}, {"AURA_RING", "Неон-аура"},
                {"AURA_FIRE", "Огненная аура"}, {"AURA_FROST", "Ледяная аура"}, {"AURA_TOXIC", "Токсик-аура"}, {"AURA_GOLD", "Золотая аура"},
                {"BELT_POUCHES", "Сумки на пояс"}, {"BELT_CHAMPION", "Пояс чемпиона"}, {"WOLF_TAIL", "Волчий хвост"}, {"CAT_TAIL", "Кошачий хвост"}
            });
            case 6 -> addAll(list, "Питомец", new String[][]{
                {"MINION", "Миньон"}, {"AMONGUS", "Амонгасик"}, {"DRAGON", "Мини-Дракон"}, {"WISP", "Дух-Огонёк"}, {"SLIME", "Мини-Слайм"},
                {"GHOST", "Призрак"}, {"CUBE", "Золотой Куб"}, {"MINI_BEE", "Мини-Пчёлка"}, {"MINI_ROBOT", "Мини-Робот"}, {"CYBER_DRONE", "Кибер-Дрон"},
                {"KITTY_PET", "Котёнок"}, {"FOX_PET", "Лисёнок"}, {"OWL_PET", "Совёнок"}, {"TURTLE_PET", "Черепашка"}, {"AXOLOTL_PET", "Аксолотль"},
                {"PHOENIX_PET", "Мини-Феникс"}, {"MINI_GOLEM", "Мини-Голем"}, {"BAT_PET", "Летучая мышь"}, {"UFO", "НЛО-Тарелка"}, {"STAR_PET", "Звёздочка"}
            });
            case 7 -> addAll(list, "Эффект", new String[][]{
                {"HEART", "Сердечки"}, {"FLAME", "Огонь"}, {"SNOWFLAKE", "Снежинки"}, {"PORTAL", "Портал"}, {"SPARKLE", "Искры"},
                {"SMOKE", "Дым"}, {"NOTES", "Ноты"}, {"TOTEM", "Тотем"}, {"SOUL", "Души"}, {"WATER", "Капли воды"},
                {"LAVA", "Капли лавы"}, {"SLIME_PART", "Слизь"}, {"CHERRY", "Лепестки"}, {"END_ROD", "Свет Края"}, {"DRAGON_BREATH", "Дыхание"},
                {"ENCHANT", "Руны"}, {"CRIT", "Криты"}, {"HAPPY", "Изумруды"}, {"WITCH", "Магия"}, {"CLOUD", "Облачка"}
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
        ctx.fill(x, y, x + w, y + 1, color);
        ctx.fill(x, y + h - 1, x + w, y + h, color);
        ctx.fill(x, y, x + 1, y + h, color);
        ctx.fill(x + w - 1, y, x + w, y + h, color);
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        int winX = this.width / 2 - 220, winY = 26;
        context.fill(winX, winY, winX + 306, winY + 198, 0xF0111217);
        context.fill(winX, winY, winX + 32, winY + 198, 0xFF0A0B0F);
        drawRectBorder(context, winX, winY, 306, 198, 0xFF2D303E);
        context.fill(winX + 5, winY + 6, winX + 27, winY + 26, 0xFF7C3AED);
        context.drawTextWithShadow(this.textRenderer, Text.literal("§lM"), winX + 13, winY + 12, 0xFFFFFFFF);

        List<CardItem> cards = buildCardsForTab();
        int gridX = winX + 38, gridY = winY + 28, cardW = 84, cardH = 52, gap = 5, startIdx = scrollRow * 3;
        float age = (System.currentTimeMillis() % 100000L) / 50.0f;
        float rot = (System.currentTimeMillis() % 4500L) / 4500.0f * 360.0f + userYawOffset;
        VertexConsumerProvider.Immediate imm = MinecraftClient.getInstance().getBufferBuilders().getEntityVertexConsumers();

        for (int i = 0; i < 9; i++) {
            int idx = startIdx + i;
            if (idx >= cards.size()) break;
            CardItem item = cards.get(idx);
            int cx = gridX + (i % 3) * (cardW + gap), cy = gridY + (i / 3) * (cardH + gap);
            boolean hovered = mouseX >= cx && mouseX <= cx + cardW && mouseY >= cy && mouseY <= cy + cardH;
            boolean selected = isSelected(item);
            context.fill(cx, cy, cx + cardW, cy + cardH, selected ? 0xFF241B3A : (hovered ? 0xFF222530 : 0xFF171920));
            drawRectBorder(context, cx, cy, cardW, cardH, selected ? 0xFFA855F7 : (hovered ? 0xFF6D28D9 : 0xFF282B38));

            if (item.isCustomFile && item.previewTex != null) {
                context.drawTexture(RenderPipelines.GUI_TEXTURED, item.previewTex, cx + 27, cy + 3, 0, 0, 30, 26, 30, 26);
            } else {
                MatrixStack ms = new MatrixStack();
                ms.translate(cx + cardW / 2.0f, cy + 19.0f, 150.0f);
                float sc = switch (tab) {
                    case 0 -> 15.0f;
                    case 1 -> 18.5f;
                    case 2 -> 24.0f;
                    case 3 -> 27.0f;
                    case 4 -> 26.0f;
                    case 5 -> 25.0f;
                    case 6 -> 27.0f;
                    default -> 24.0f;
                };
                ms.scale(sc, sc, sc);
                ms.multiply(RotationAxis.POSITIVE_X.rotationDegrees(16.0f));
                ms.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(rot + i * 20.0f));
                if (tab == 3) ms.translate(0.0f, 0.50f, 0.0f);
                CosmeticFeatureRenderer.renderPreview3D(ms, imm, tab, item.id, age);
                imm.draw();
            }

            String shortTitle = item.title.length() > 13 ? item.title.substring(0, 12) + ".." : item.title;
            int tw = this.textRenderer.getWidth(shortTitle);
            context.drawTextWithShadow(this.textRenderer, Text.literal(shortTitle), cx + (cardW - tw) / 2, cy + 38, selected ? 0xFFE9D5FF : 0xFFFFFFFF);
        }

        int pX1 = winX + 312, pY1 = winY, pX2 = pX1 + 128, pY2 = winY + 172;
        context.fill(pX1, pY1, pX2, pY2, 0xCC111217);
        drawRectBorder(context, pX1, pY1, 128, 172, 0xFF2D303E);
        if (this.client != null && this.client.player != null) {
            float lookX = (tab == 0 || tab == 1 || tab == 2) ? (pX1 - 220) : mouseX;
            InventoryScreen.drawEntity(context, pX1 + 10, pY1 + 10, pX2 - 10, pY2 - 10, 52, 0.0625f, lookX, mouseY, this.client.player);
        }
        super.render(context, mouseX, mouseY, delta);
    }

    @Override
    public boolean mouseDragged(Click click, double offsetX, double offsetY) {
        if (click.button() == 0) {
            userYawOffset += (float) offsetX * 1.4f;
            return true;
        }
        return super.mouseDragged(click, offsetX, offsetY);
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
