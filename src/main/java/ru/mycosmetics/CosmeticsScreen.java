package ru.mycosmetics;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;
import net.minecraft.util.Util;

import java.util.List;

public class CosmeticsScreen extends Screen {
    private final Screen parent;
    private static final String[] TRAILS = {"NONE", "HEART", "FLAME", "SNOWFLAKE", "PORTAL"};

    public CosmeticsScreen(Screen parent) {
        super(Text.literal("MyCosmetics — Настройка косметики"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        CosmeticConfig cfg = CosmeticConfig.INSTANCE;
        int centerX = this.width / 2;
        int y = 45;

        this.addDrawableChild(ButtonWidget.builder(
                Text.literal("Крылья: " + (cfg.wingsEnabled ? "§aВКЛ" : "§cВЫКЛ")),
                btn -> {
                    cfg.wingsEnabled = !cfg.wingsEnabled;
                    btn.setMessage(Text.literal("Крылья: " + (cfg.wingsEnabled ? "§aВКЛ" : "§cВЫКЛ")));
                }).dimensions(centerX - 155, y, 145, 20).build());

        this.addDrawableChild(ButtonWidget.builder(
                Text.literal("Файл: " + formatName(cfg.selectedWing)),
                btn -> {
                    cfg.selectedWing = nextFile("wings", cfg.selectedWing);
                    btn.setMessage(Text.literal("Файл: " + formatName(cfg.selectedWing)));
                }).dimensions(centerX - 5, y, 160, 20).build());

        y += 26;

        this.addDrawableChild(ButtonWidget.builder(
                Text.literal("Щит на спине: " + (cfg.shieldEnabled ? "§aВКЛ" : "§cВЫКЛ")),
                btn -> {
                    cfg.shieldEnabled = !cfg.shieldEnabled;
                    btn.setMessage(Text.literal("Щит на спине: " + (cfg.shieldEnabled ? "§aВКЛ" : "§cВЫКЛ")));
                }).dimensions(centerX - 155, y, 145, 20).build());

        this.addDrawableChild(ButtonWidget.builder(
                Text.literal("Файл: " + formatName(cfg.selectedShield)),
                btn -> {
                    cfg.selectedShield = nextFile("shields", cfg.selectedShield);
                    btn.setMessage(Text.literal("Файл: " + formatName(cfg.selectedShield)));
                }).dimensions(centerX - 5, y, 160, 20).build());

        y += 26;

        this.addDrawableChild(ButtonWidget.builder(
                Text.literal("Плащ: " + (cfg.capeEnabled ? "§aВКЛ" : "§cВЫКЛ")),
                btn -> {
                    cfg.capeEnabled = !cfg.capeEnabled;
                    btn.setMessage(Text.literal("Плащ: " + (cfg.capeEnabled ? "§aВКЛ" : "§cВЫКЛ")));
                }).dimensions(centerX - 155, y, 145, 20).build());

        this.addDrawableChild(ButtonWidget.builder(
                Text.literal("Файл: " + formatName(cfg.selectedCape)),
                btn -> {
                    cfg.selectedCape = nextFile("capes", cfg.selectedCape);
                    btn.setMessage(Text.literal("Файл: " + formatName(cfg.selectedCape)));
                }).dimensions(centerX - 5, y, 160, 20).build());

        y += 26;

        this.addDrawableChild(ButtonWidget.builder(
                Text.literal("Нимб: " + (cfg.haloEnabled ? "§aВКЛ" : "§cВЫКЛ")),
                btn -> {
                    cfg.haloEnabled = !cfg.haloEnabled;
                    btn.setMessage(Text.literal("Нимб: " + (cfg.haloEnabled ? "§aВКЛ" : "§cВЫКЛ")));
                }).dimensions(centerX - 155, y, 145, 20).build());

        this.addDrawableChild(ButtonWidget.builder(
                Text.literal("Частицы: §b" + cfg.trailType),
                btn -> {
                    cfg.trailType = nextTrail(cfg.trailType);
                    btn.setMessage(Text.literal("Частицы: §b" + cfg.trailType));
                }).dimensions(centerX - 5, y, 160, 20).build());

        y += 34;

        this.addDrawableChild(ButtonWidget.builder(
                Text.literal("Открыть папку текстур"),
                btn -> Util.getOperatingSystem().open(TextureManager.BASE_DIR.toFile())
        ).dimensions(centerX - 155, y, 150, 20).build());

        this.addDrawableChild(ButtonWidget.builder(
                Text.literal("Обновить текстуры"),
                btn -> TextureManager.reloadAll()
        ).dimensions(centerX + 5, y, 150, 20).build());

        this.addDrawableChild(ButtonWidget.builder(
                Text.literal("Готово"),
                btn -> {
                    CosmeticConfig.save();
                    if (this.client != null) this.client.setScreen(this.parent);
                }).dimensions(centerX - 75, this.height - 32, 150, 20).build());
    }

    private String nextFile(String category, String current) {
        List<String> files = TextureManager.getFiles(category);
        if (files.isEmpty()) return "";
        int idx = files.indexOf(current);
        if (idx == -1 || idx + 1 >= files.size()) return files.get(0);
        return files.get(idx + 1);
    }

    private String nextTrail(String current) {
        for (int i = 0; i < TRAILS.length; i++) {
            if (TRAILS[i].equals(current)) return TRAILS[(i + 1) % TRAILS.length];
        }
        return "NONE";
    }

    private String formatName(String name) {
        if (name == null || name.isEmpty()) return "Стандарт";
        return name.length() > 16 ? name.substring(0, 14) + ".." : name;
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        super.render(context, mouseX, mouseY, delta);
        context.drawCenteredTextWithShadow(this.textRenderer, this.title, this.width / 2, 18, 0xFFFFFF);
    }
}
