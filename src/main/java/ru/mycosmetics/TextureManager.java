package ru.mycosmetics;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.client.texture.NativeImageBackedTexture;
import net.minecraft.util.Identifier;
import java.util.HashMap;
import java.util.Map;

public final class TextureManager {
    private static final Map<String, Identifier> BASE_CACHE = new HashMap<>();
    private static final Map<String, Identifier> GLOW_CACHE = new HashMap<>();

    public static void init() {
        BASE_CACHE.clear();
        GLOW_CACHE.clear();
    }

    public static Identifier getBaseTexture(CosmeticPalettes.ItemDef item) {
        if (item == null) return null;
        String key = item.slot().folder + "/" + item.id();
        return BASE_CACHE.computeIfAbsent(key, k -> registerProcedural(item, false));
    }

    public static Identifier getGlowTexture(CosmeticPalettes.ItemDef item) {
        if (item == null || !item.emissive()) return null;
        String key = item.slot().folder + "/" + item.id() + "_glow";
        return GLOW_CACHE.computeIfAbsent(key, k -> registerProcedural(item, true));
    }

    private static Identifier registerProcedural(CosmeticPalettes.ItemDef item, boolean glowPass) {
        int size = (item.slot() == CosmeticPalettes.Slot.WINGS) ? 1024 : 256;
        NativeImage img = new NativeImage(NativeImage.Format.RGBA, size, size, false);

        int c1 = item.primaryColor();
        int c2 = item.secondaryColor();
        int cg = item.glowColor();
        int seed = item.id().hashCode();

        for (int y = 0; y < size; y++) {
            float v = (float) y / (size - 1);
            for (int x = 0; x < size; x++) {
                float u = (float) x / (size - 1);
                int abgr = (item.slot() == CosmeticPalettes.Slot.WINGS)
                    ? sampleWingPixel(u, v, c1, c2, cg, item.shapeVariant(), seed, glowPass)
                    : sampleDetailPixel(u, v, c1, c2, cg, seed, glowPass);
                img.setColor(x, y, abgr);
            }
        }

        Identifier id = Identifier.of("mycosmetics", "dynamic/" + item.slot().folder + "/" + item.id() + (glowPass ? "_glow" : ""));
        NativeImageBackedTexture tex = new NativeImageBackedTexture(() -> id.toString(), img);
        MinecraftClient.getInstance().getTextureManager().registerTexture(id, tex);
        return id;
    }

    private static int sampleWingPixel(float u, float v, int c1, int c2, int cg, int shape, int seed, boolean glow) {
        float featherWave = (float) Math.sin((u * 18.0 + v * 6.0) + (seed & 7));
        float rib = (float) Math.abs(Math.sin(v * 28.0 + u * 4.0));
        float edgeMask;

        if (shape == 0) {
            edgeMask = (u < 0.92f - 0.18f * (float) Math.sin(v * Math.PI)) ? 1.0f : 0.0f;
        } else if (shape == 1) {
            float scallop = (float) Math.abs(Math.sin(u * 12.0));
            edgeMask = (v < 0.85f + 0.12f * scallop) ? 1.0f : 0.0f;
        } else if (shape == 2) {
            edgeMask = (((int) (u * 16) + (int) (v * 16)) % 5 != 0) ? 1.0f : 0.25f;
        } else {
            float dist = (float) Math.hypot((u - 0.45f) * 1.1f, (v - 0.5f) * 1.2f);
            edgeMask = dist < 0.52f ? 1.0f : 0.0f;
        }

        if (edgeMask <= 0.05f) return 0x00000000;

        if (glow) {
            boolean vein = rib > 0.93f || (u > 0.78f && featherWave > 0.65f);
            return vein ? toAbgr(cg, 220) : 0x00000000;
        }

        float mix = Math.min(1.0f, Math.max(0.0f, u * 0.65f + featherWave * 0.2f + (1.0f - rib) * 0.15f));
        int rgb = lerpRgb(c1, c2, mix);
        if (rib > 0.94f) rgb = lerpRgb(rgb, 0xFFFFFF, 0.35f);
        return toAbgr(rgb, (int) (255 * edgeMask));
    }

    private static int sampleDetailPixel(float u, float v, int c1, int c2, int cg, int seed, boolean glow) {
        float grid = (float) Math.sin(u * 24.0 + (seed & 15)) * (float) Math.cos(v * 24.0);
        float border = (u < 0.08f || u > 0.92f || v < 0.08f || v > 0.92f) ? 1.0f : 0.0f;
        float rune = (float) Math.abs(Math.sin((u - 0.5f) * 20.0) * Math.cos((v - 0.5f) * 20.0));

        if (glow) {
            return (border > 0.5f || rune > 0.86f) ? toAbgr(cg, 215) : 0x00000000;
        }

        float t = Math.min(1.0f, Math.max(0.0f, v * 0.7f + grid * 0.15f + 0.15f));
        int rgb = lerpRgb(c1, c2, t);
        if (border > 0.5f) rgb = lerpRgb(rgb, cg, 0.65f);
        return toAbgr(rgb, 255);
    }

    private static int lerpRgb(int a, int b, float t) {
        int r1 = (a >> 16) & 0xFF, g1 = (a >> 8) & 0xFF, b1 = a & 0xFF;
        int r2 = (b >> 16) & 0xFF, g2 = (b >> 8) & 0xFF, b2 = b & 0xFF;
        int r = (int) (r1 + (r2 - r1) * t);
        int g = (int) (g1 + (g2 - g1) * t);
        int bl = (int) (b1 + (b2 - b1) * t);
        return (r << 16) | (g << 8) | bl;
    }

    private static int toAbgr(int rgb, int alpha) {
        int r = (rgb >> 16) & 0xFF;
        int g = (rgb >> 8) & 0xFF;
        int b = rgb & 0xFF;
        return ((alpha & 0xFF) << 24) | (b << 16) | (g << 8) | r;
    }
}
