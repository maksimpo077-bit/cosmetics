package ru.mycosmetics;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.ingame.InventoryScreen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.client.texture.NativeImageBackedTexture;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.util.Util;
import java.util.*;

public class CosmeticsScreen extends Screen {
    private final Screen parent;
    private int tab = 0;
    private static final String[] TABS = {"Крылья", "Спина", "Плащи", "Голова", "Шея", "Пояс", "Питомцы", "Эффекты"};
    private static final Map<String, Identifier> MENU_ICONS = new HashMap<>();
    private TextFieldWidget searchBox;
    private int scrollRow = 0;

    private record CardItem(String id, String title, Identifier previewTex, boolean isCustomFile) {}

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

    private static boolean inRect(double u, double v, double x1, double y1, double x2, double y2) {
        return u >= x1 && u <= x2 && v >= y1 && v <= y2;
    }

    private static boolean inCircle(double u, double v, double cx, double cy, double r) {
        double dx = u - cx, dy = v - cy;
        return dx * dx + dy * dy <= r * r;
    }

    public static Identifier getMenuIcon(String id, int tabIdx) {
        String key = tabIdx + "_" + id;
        if (MENU_ICONS.containsKey(key)) return MENU_ICONS.get(key);
        int S = 512;
        NativeImage img = new NativeImage(S, S, true);
        int[] p = CosmeticFeatureRenderer.getPalette(id);
        int c0 = (p[0] << 16) | (p[1] << 8) | p[2];
        int c1 = (p[3] << 16) | (p[4] << 8) | p[5];
        int c2 = (p[6] << 16) | (p[7] << 8) | p[8];

        for (int x = 0; x < S; x++) {
            double u = (x + 0.5) / S;
            for (int y = 0; y < S; y++) {
                double v = (y + 0.5) / S;
                int col = 0;

                if (tabIdx == 0) {
                    double su = Math.abs(u - 0.5) * 2.0;
                    if (su > 0.08) {
                        double top = 0.16 + 0.14 * Math.pow(su - 0.35, 2) * 3.0;
                        double bot = 0.86 - 0.32 * su + 0.06 * Math.sin(su * 28.0);
                        if (v >= top && v <= bot) {
                            double t = (v - top) / Math.max(0.01, bot - top);
                            double feather = 0.88 + 0.12 * Math.sin(su * 36.0);
                            int base = t < 0.6 ? blend(c0, c1, t / 0.6) : blend(c1, c2, (t - 0.6) / 0.4);
                            col = argb(blend(0x000000, base, feather), 1.0);
                        }
                    }
                } else if (tabIdx == 1) {
                    if (id.startsWith("BACKPACK") || id.startsWith("JETPACK") || id.startsWith("QUIVER")) {
                        if (inRect(u, v, 0.26, 0.18, 0.74, 0.84)) col = argb(blend(c0, c1, v), 1.0);
                        if (inRect(u, v, 0.24, 0.18, 0.76, 0.38)) col = argb(c1, 1.0);
                        if (inRect(u, v, 0.34, 0.48, 0.66, 0.76)) col = argb(c2, 1.0);
                    } else if (id.startsWith("SCYTHE")) {
                        double d1 = Math.abs((u - 0.32) - (v - 0.25) * 0.45);
                        if (d1 < 0.032 && v > 0.16 && v < 0.88) col = argb(c0, 1.0);
                        if (v >= 0.14 && v <= 0.30 && u >= 0.28 && u <= 0.82 - (v - 0.14) * 1.4) col = argb(blend(c1, c2, u), 1.0);
                    } else {
                        double d1 = Math.abs((u - 0.5) - (v - 0.5));
                        double d2 = Math.abs((u - 0.5) + (v - 0.5));
                        if ((d1 < 0.036 || d2 < 0.036) && v > 0.14 && v < 0.86 && u > 0.14 && u < 0.86) {
                            col = argb(v > 0.68 ? c2 : blend(c0, c1, v), 1.0);
                        }
                        if ((Math.abs(d1 - 0.18) < 0.025 && Math.abs((u - 0.5) + (v - 0.5)) < 0.12)
                         || (Math.abs(d2 - 0.18) < 0.025 && Math.abs((u - 0.5) - (v - 0.5)) < 0.12)) {
                            if (v > 0.55) col = argb(c2, 1.0);
                        }
                    }
                } else if (tabIdx == 2) {
                    if (inRect(u, v, 0.24, 0.10, 0.76, 0.90)) {
                        int base = blend(c0, c1, v);
                        if (u < 0.29 || u > 0.71 || v < 0.14 || v > 0.86) base = c2;
                        else if (Math.abs(u - 0.5) < 0.05 && v > 0.25 && v < 0.75) base = c2;
                        col = argb(base, 1.0);
                    }
                } else if (tabIdx == 3) {
                    if (id.startsWith("HALO")) {
                        double d = Math.hypot((u - 0.5) * 1.0, (v - 0.5) * 1.8);
                        if (d > 0.24 && d < 0.36) col = argb(blend(c0, c2, u), 1.0);
                    } else if (id.startsWith("CROWN")) {
                        if (inRect(u, v, 0.20, 0.55, 0.80, 0.78)) col = argb(c0, 1.0);
                        if (v >= 0.28 && v <= 0.55) {
                            if (inRect(u, v, 0.20, 0.34, 0.34, 0.55) || inRect(u, v, 0.43, 0.28, 0.57, 0.55) || inRect(u, v, 0.66, 0.34, 0.80, 0.55)) {
                                col = argb(c1, 1.0);
                            }
                        }
                        if (inCircle(u, v, 0.50, 0.66, 0.05)) col = argb(c2, 1.0);
                    } else if (id.startsWith("CAT_EARS") || id.startsWith("HORNS")) {
                        if (inRect(u, v, 0.22, 0.62, 0.78, 0.72)) col = argb(c0, 1.0);
                        if ((u >= 0.22 && u <= 0.42 && v >= 0.24 && v <= 0.62 && Math.abs(u - 0.32) <= (v - 0.22) * 0.28)
                         || (u >= 0.58 && u <= 0.78 && v >= 0.24 && v <= 0.62 && Math.abs(u - 0.68) <= (v - 0.22) * 0.28)) {
                            col = argb(blend(c1, c2, 1.0 - v), 1.0);
                        }
                    } else if (id.startsWith("VISOR") || id.equals("AVIATORS") || id.equals("HEADPHONES")) {
                        if (inRect(u, v, 0.16, 0.36, 0.84, 0.62)) col = argb(c0, 1.0);
                        if (inRect(u, v, 0.20, 0.40, 0.46, 0.58) || inRect(u, v, 0.54, 0.40, 0.80, 0.58)) col = argb(blend(c1, c2, u), 1.0);
                    } else {
                        if (inRect(u, v, 0.26, 0.24, 0.74, 0.64)) col = argb(blend(c0, c1, v), 1.0);
                        if (inRect(u, v, 0.14, 0.60, 0.86, 0.72)) col = argb(c2, 1.0);
                    }
                } else if (tabIdx == 4) {
                    double d = Math.hypot(u - 0.5, v - 0.42);
                    if (d > 0.22 && d < 0.31) col = argb(blend(c0, c1, v), 1.0);
                    if (inRect(u, v, 0.41, 0.66, 0.59, 0.86)) col = argb(c1, 1.0);
                    if (inRect(u, v, 0.44, 0.70, 0.56, 0.82)) col = argb(c2, 1.0);
                } else if (tabIdx == 5) {
                    if (id.startsWith("AURA")) {
                        double d = Math.hypot((u - 0.5) * 1.0, (v - 0.5) * 1.5);
                        if (d > 0.26 && d < 0.38) col = argb(blend(c0, c2, u), 1.0);
                    } else if (id.startsWith("BELT_KATANA")) {
                        if (Math.abs((u - 0.5) * 0.45 + (v - 0.5)) < 0.04 && u > 0.14 && u < 0.86) {
                            col = argb(u < 0.35 ? c2 : blend(c0, c1, u), 1.0);
                        }
                    } else {
                        double curve = 0.50 + 0.16 * Math.sin((u - 0.2) * 5.0);
                        double thick = 0.14 * Math.sin(Math.max(0, Math.min(1, (u - 0.15) / 0.7)) * Math.PI);
                        if (u > 0.15 && u < 0.85 && Math.abs(v - curve) < thick) {
                            col = argb(u > 0.68 ? c2 : blend(c0, c1, u), 1.0);
                        }
                    }
                } else if (tabIdx == 6) {
                    if (inCircle(u, v, 0.50, 0.56, 0.27)) col = argb(blend(c0, c1, v), 1.0);
                    if (inCircle(u, v, 0.33, 0.33, 0.09) || inCircle(u, v, 0.67, 0.33, 0.09)) col = argb(c1, 1.0);
                    if (inCircle(u, v, 0.41, 0.52, 0.045) || inCircle(u, v, 0.59, 0.52, 0.045)) col = argb(0x14141E, 1.0);
                    if (inCircle(u, v, 0.40, 0.51, 0.018) || inCircle(u, v, 0.58, 0.51, 0.018)) col = argb(0xFFFFFF, 1.0);
                    if (inCircle(u, v, 0.50, 0.62, 0.035)) col = argb(c2, 1.0);
                } else {
                    if (inCircle(u, v, 0.50, 0.50, 0.22)) col = argb(blend(c0, c2, v), 1.0);
                    if (inCircle(u, v, 0.26, 0.30, 0.08) || inCircle(u, v, 0.74, 0.34, 0.07)
                     || inCircle(u, v, 0.30, 0.72, 0.07) || inCircle(u, v, 0.72, 0.70, 0.08)) {
                        col = argb(c1, 1.0);
                    }
                }
                img.setColorArgb(x, y, col);
            }
        }
        Identifier texId = Identifier.of("mycosmetics", "icon_hd512_" + key.toLowerCase(Locale.ROOT));
        MinecraftClient.getInstance().getTextureManager().registerTexture(texId, new NativeImageBackedTexture(texId::toString, img));
        MENU_ICONS.put(key, texId);
        return texId;
    }

    private void addAll(List<CardItem> list, int tabIdx, String[][] items) {
        for (String[] it : items) list.add(new CardItem(it[0], it[1], getMenuIcon(it[0], tabIdx), false));
    }

    private List<CardItem> buildCardsForTab() {
        List<CardItem> list = new ArrayList<>();
        switch (tab) {
            case 0 -> {
                addAll(list, 0, new String[][]{
                    {"VALKYRIE", "Валькирия"}, {"ABYSS", "Крылья Бездны"}, {"ROSE", "Кровавая роза"}, {"PREDATOR", "Хищник"}, {"MECHA", "Меха-кибер"},
                    {"THORN", "Изумрудный шип"}, {"PHOENIX", "Феникс"}, {"FROST", "Ледяной шторм"}, {"SHADOW", "Тень ночи"}, {"SAKURA", "Сакура"},
                    {"SOLAR", "Солнечный свет"}, {"VOID", "Пустота"}, {"EMERALD", "Изумруд"}, {"RUBY", "Рубин"}, {"SAPPHIRE", "Сапфир"},
                    {"AMETHYST", "Аметист"}, {"CYBER_PINK", "Неон-роза"}, {"TOXIC", "Токсик"}, {"ANGEL_DARK", "Падший ангел"}, {"ASTRAL", "Астрал"}
                });
                for (String f : TextureManager.getFiles("wings")) {
                    list.add(new CardItem(f, f.replace(".png", ""), TextureManager.getTexture("wings", f), true));
                }
            }
            case 1 -> {
                addAll(list, 1, new String[][]{
                    {"KATANAS", "Алые катаны"}, {"KATANAS_ICE", "Ледяные катаны"}, {"KATANAS_GOLD", "Золотые катаны"}, {"KATANAS_VOID", "Катаны Бездны"},
                    {"SCYTHE", "Коса смерти"}, {"SCYTHE_SOUL", "Коса душ"}, {"SCYTHE_GOLD", "Золотая коса"}, {"BACKPACK", "Рюкзак лесника"},
                    {"BACKPACK_DESERT", "Рюкзак пустыни"}, {"BACKPACK_SNOW", "Зимний рюкзак"}, {"BACKPACK_BLACK", "Чёрный рюкзак"},
                    {"GREATSWORD", "Двуручный меч"}, {"GREATSWORD_FIRE", "Огненный клинок"}, {"GREATSWORD_VOID", "Клинок Пустоты"},
                    {"AXE_WAR", "Боевой топор"}, {"AXE_FROST", "Ледяной топор"}, {"TRIDENT_BACK", "Трезубец"}, {"JETPACK", "Джетпак"},
                    {"GUITAR", "Электрогитара"}, {"QUIVER", "Колчан стрел"}
                });
                for (String f : TextureManager.getFiles("shields")) {
                    list.add(new CardItem(f, f.replace(".png", ""), TextureManager.getTexture("shields", f), true));
                }
            }
            case 2 -> {
                addAll(list, 2, new String[][]{
                    {"CAPE_ABYSS", "Плащ Бездны"}, {"CAPE_ROYAL", "Королевский"}, {"CAPE_FROST", "Морозный"}, {"CAPE_EMERALD", "Изумрудный"}, {"CAPE_SUN", "Солнечный"},
                    {"CAPE_SHADOW", "Теневой"}, {"CAPE_SAKURA", "Сакура"}, {"CAPE_CYBER", "Кибер-неон"}, {"CAPE_CRIMSON", "Алый"}, {"CAPE_GOLD", "Золотой"},
                    {"CAPE_VOID", "Пустота"}, {"CAPE_OCEAN", "Океан"}, {"CAPE_TOXIC", "Токсик"}, {"CAPE_WHITE", "Белый шёлк"}, {"CAPE_LAVA", "Лавовый"},
                    {"CAPE_MINT", "Мятный"}, {"CAPE_ROSE", "Розовый"}, {"CAPE_STORM", "Шторм"}, {"CAPE_AMBER", "Янтарь"}, {"CAPE_NEON", "Ультрафиолет"}
                });
                for (String f : TextureManager.getFiles("capes")) {
                    list.add(new CardItem(f, f.replace(".png", ""), TextureManager.getTexture("capes", f), true));
                }
            }
            case 3 -> addAll(list, 3, new String[][]{
                {"CAP_RED", "Красная кепка"}, {"CAP_BLACK", "Чёрная кепка"}, {"CAP_NEON", "Кибер-кепка"}, {"HAT_WITCH", "Шляпа ведьмы"},
                {"HAT_COWBOY", "Ковбой-шляпа"}, {"SAMURAI_HELM", "Шлем самурая"}, {"TOPHAT", "Цилиндр"}, {"CROWN", "Корона короля"},
                {"CROWN_ICE", "Ледяная корона"}, {"CAT_EARS_BLACK", "Чёрные ушки"}, {"CAT_EARS_WHITE", "Белые ушки"}, {"CAT_EARS_FOX", "Лисьи ушки"},
                {"HORNS", "Рожки демона"}, {"HORNS_GOLD", "Золотые рога"}, {"HORNS_VOID", "Рога Бездны"}, {"HALO", "Золотой нимб"},
                {"HALO_VOID", "Нимб Бездны"}, {"HALO_CYBER", "Кибер-нимб"}, {"VISOR", "Кибер-визор"}, {"VISOR_RED", "Красный визор"},
                {"AVIATORS", "Очки-авиаторы"}, {"NINJA_BAND", "Повязка ниндзя"}, {"HEADPHONES", "Наушники"}, {"CROWN_DARK", "Тёмная корона"}
            });
            case 4 -> addAll(list, 4, new String[][]{
                {"GOLD_CHAIN", "Золотая цепь"}, {"DIAMOND_CHAIN", "Алмазная цепь"}, {"SILVER_CHAIN", "Серебро-цепь"}, {"RUBY_CHAIN", "Рубин-цепь"},
                {"EMERALD_CHAIN", "Изумруд-цепь"}, {"VOID_CHAIN", "Цепь Бездны"}, {"CHOKER", "Чокер с шипами"}, {"CHOKER_RED", "Красный чокер"},
                {"CHOKER_GOLD", "Золотой чокер"}, {"CHOKER_NEON", "Неон-чокер"}, {"SCARF", "Красный шарф"}, {"SCARF_BLUE", "Синий шарф"},
                {"SCARF_GREEN", "Зелёный шарф"}, {"SCARF_PURPLE", "Фиол. шарф"}, {"SCARF_WHITE", "Белый шарф"}, {"BANDANA", "Чёрная бандана"},
                {"BANDANA_RED", "Красная бандана"}, {"BANDANA_BLUE", "Синяя бандана"}, {"BANDANA_PURPLE", "Фиол. бандана"}, {"TIE_RED", "Алый галстук"}
            });
            case 5 -> addAll(list, 5, new String[][]{
                {"FOX_TAIL", "Лисий хвост"}, {"FOX_TAIL_WHITE", "Белый хвост"}, {"FOX_TAIL_SHADOW", "Теневой хвост"}, {"FOX_TAIL_GOLD", "Золотой хвост"},
                {"DEMON_TAIL", "Хвост демона"}, {"DEMON_TAIL_VOID", "Хвост Бездны"}, {"DEMON_TAIL_ICE", "Ледяной хвост"}, {"DEMON_TAIL_GOLD", "Золотой хвост 2"},
                {"BELT_KATANA", "Катана на поясе"}, {"BELT_KATANA_RED", "Алая катана"}, {"BELT_KATANA_CYAN", "Кибер-катана"}, {"AURA_RING", "Неон-аура"},
                {"AURA_FIRE", "Огненная аура"}, {"AURA_FROST", "Ледяная аура"}, {"AURA_TOXIC", "Токсик-аура"}, {"AURA_GOLD", "Золотая аура"},
                {"BELT_POUCHES", "Сумки на пояс"}, {"BELT_CHAMPION", "Пояс чемпиона"}, {"WOLF_TAIL", "Волчий хвост"}, {"CAT_TAIL", "Кошачий хвост"}
            });
            case 6 -> addAll(list, 6, new String[][]{
                {"MINION", "Миньон"}, {"AMONGUS", "Амонгасик"}, {"DRAGON", "Мини-Дракон"}, {"WISP", "Дух-Огонёк"}, {"SLIME", "Мини-Слайм"},
                {"GHOST", "Призрак"}, {"CUBE", "Золотой Куб"}, {"MINI_BEE", "Мини-Пчёлка"}, {"MINI_ROBOT", "Мини-Робот"}, {"CYBER_DRONE", "Кибер-Дрон"},
                {"KITTY_PET", "Котёнок"}, {"FOX_PET", "Лисёнок"}, {"OWL_PET", "Совёнок"}, {"TURTLE_PET", "Черепашка"}, {"AXOLOTL_PET", "Аксолотль"},
                {"PHOENIX_PET", "Мини-Феникс"}, {"MINI_GOLEM", "Мини-Голем"}, {"BAT_PET", "Летучая мышь"}, {"UFO", "НЛО-Тарелка"}, {"STAR_PET", "Звёздочка"}
            });
            case 7 -> addAll(list, 7, new String[][]{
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
                if (item.isCustomFile) {
                    c.backStyle = "CAPE_CUSTOM";
                    c.selectedBackFile = item.id;
                } else {
                    c.backStyle = item.id;
                }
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
        int winX = this.width / 2 - 220, winY = 26;
        context.fill(winX, winY, winX + 306, winY + 198, 0xF0111217);
        context.fill(winX, winY, winX + 32, winY + 198, 0xFF0A0B0F);
        drawRectBorder(context, winX, winY, 306, 198, 0xFF2D303E);
        context.fill(winX + 5, winY + 6, winX + 27, winY + 26, 0xFF7C3AED);
        context.drawTextWithShadow(this.textRenderer, Text.literal("§lM"), winX + 13, winY + 12, 0xFFFFFFFF);

        List<CardItem> cards = buildCardsForTab();
        int gridX = winX + 38, gridY = winY + 28, cardW = 84, cardH = 52, gap = 5, startIdx = scrollRow * 3;

        for (int i = 0; i < 9; i++) {
            int idx = startIdx + i;
            if (idx >= cards.size()) break;
            CardItem item = cards.get(idx);
            int cx = gridX + (i % 3) * (cardW + gap), cy = gridY + (i / 3) * (cardH + gap);
            boolean hovered = mouseX >= cx && mouseX <= cx + cardW && mouseY >= cy && mouseY <= cy + cardH;
            boolean selected = isSelected(item);
            context.fill(cx, cy, cx + cardW, cy + cardH, selected ? 0xFF241B3A : (hovered ? 0xFF222530 : 0xFF171920));
            drawRectBorder(context, cx, cy, cardW, cardH, selected ? 0xFFA855F7 : (hovered ? 0xFF6D28D9 : 0xFF282B38));

            if (item.previewTex != null) {
                context.drawTexture(RenderPipelines.GUI_TEXTURED, item.previewTex, cx + 26, cy + 3, 0, 0, 32, 32, 32, 32);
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
