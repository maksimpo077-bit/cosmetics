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
                {"BANDANA_RED", "Красная бандана"}, {"BANDANA_BLUE", "Синяя бандана"}, {"BANDANA_PURPLE", "Фиол. бандана"}, {"TIE_
