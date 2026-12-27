package ru.mycosmetics;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.client.texture.NativeImageBackedTexture;
import net.minecraft.util.Identifier;
import java.util.*;

public class Isometric3DPreview {
    private static final Map<String, Identifier> CACHE = new HashMap<>();
    private static final int SIZE = 256;

    private static class VoxelCanvas {
        final int[] pixels = new int[SIZE * SIZE];
        final float[] zBuf = new float[SIZE * SIZE];
        final int c0, c1, c2;

        VoxelCanvas(int[] p) {
            Arrays.fill(zBuf, -99999f);
            this.c0 = (p[0] << 16) | (p[1] << 8) | p[2];
            this.c1 = (p[3] << 16) | (p[4] << 8) | p[5];
            this.c2 = (p[6] << 16) | (p[7] << 8) | p[8];
        }

        int shade(int rgb, float mul) {
            int r = Math.min(255, Math.max(0, (int) (((rgb >> 16) & 0xFF) * mul)));
            int g = Math.min(255, Math.max(0, (int) (((rgb >> 8) & 0xFF) * mul)));
            int b = Math.min(255, Math.max(0, (int) ((rgb & 0xFF) * mul)));
            return 0xFF000000 | (r << 16) | (g << 8) | b;
        }

        // Рисует объёмный 3D-параллелепипед в изометрической проекции с Z-буфером и тенями граней
        void box(float x1, float y1, float z1, float x2, float y2, float z2, int rgb, boolean glow) {
            float topMul = glow ? 1.15f : 1.08f;
            float leftMul = glow ? 0.98f : 0.84f;
            float rightMul = glow ? 0.88f : 0.66f;

            // Верхняя грань (y2)
            fillQuad(
                isoX(x1, y2, z1), isoY(x1, y2, z1), x1 + y2 + z1,
                isoX(x2, y2, z1), isoY(x2, y2, z1), x2 + y2 + z1,
                isoX(x2, y2, z2), isoY(x2, y2, z2), x2 + y2 + z2,
                isoX(x1, y2, z2), isoY(x1, y2, z2), x1 + y2 + z2,
                shade(rgb, topMul)
            );
            // Левая передняя грань (z2)
            fillQuad(
                isoX(x1, y1, z2), isoY(x1, y1, z2), x1 + y1 + z2,
                isoX(x2, y1, z2), isoY(x2, y1, z2), x2 + y1 + z2,
                isoX(x2, y2, z2), isoY(x2, y2, z2), x2 + y2 + z2,
                isoX(x1, y2, z2), isoY(x1, y2, z2), x1 + y2 + z2,
                shade(rgb, leftMul)
            );
            // Правая боковая грань (x2)
            fillQuad(
                isoX(x2, y1, z2), isoY(x2, y1, z2), x2 + y1 + z2,
                isoX(x2, y1, z1), isoY(x2, y1, z1), x2 + y1 + z1,
                isoX(x2, y2, z1), isoY(x2, y2, z1), x2 + y2 + z1,
                isoX(x2, y2, z2), isoY(x2, y2, z2), x2 + y2 + z2,
                shade(rgb, rightMul)
            );
        }

        private float isoX(float x, float y, float z) {
            return SIZE * 0.5f + (x - z) * 4.4f;
        }

        private float isoY(float x, float y, float z) {
            return SIZE * 0.56f + (x + z) * 2.2f - y * 4.8f;
        }

        private void fillQuad(float x0, float y0, float d0, float x1, float y1, float d1,
                              float x2, float y2, float d2, float x3, float y3, float d3, int col) {
            fillTri(x0, y0, d0, x1, y1, d1, x2, y2, d2, col);
            fillTri(x0, y0, d0, x2, y2, d2, x3, y3, d3, col);
        }

        private void fillTri(float x0, float y0, float d0, float x1, float y1, float d1, float x2, float y2, float d2, int col) {
            int minX = Math.max(0, (int) Math.floor(Math.min(x0, Math.min(x1, x2))));
            int maxX = Math.min(SIZE - 1, (int) Math.ceil(Math.max(x0, Math.max(x1, x2))));
            int minY = Math.max(0, (int) Math.floor(Math.min(y0, Math.min(y1, y2))));
            int maxY = Math.min(SIZE - 1, (int) Math.ceil(Math.max(y0, Math.max(y1, y2))));
            float area = (x1 - x0) * (y2 - y0) - (y1 - y0) * (x2 - x0);
            if (Math.abs(area) < 0.001f) return;

            for (int y = minY; y <= maxY; y++) {
                for (int x = minX; x <= maxX; x++) {
                    float px = x + 0.5f, py = y + 0.5f;
                    float w0 = ((x1 - px) * (y2 - py) - (y1 - py) * (x2 - px)) / area;
                    float w1 = ((x2 - px) * (y0 - py) - (y2 - py) * (x0 - px)) / area;
                    float w2 = 1.0f - w0 - w1;
                    if (w0 >= -0.01f && w1 >= -0.01f && w2 >= -0.01f) {
                        float depth = w0 * d0 + w1 * d1 + w2 * d2;
                        int idx = y * SIZE + x;
                        if (depth >= zBuf[idx]) {
                            zBuf[idx] = depth;
                            pixels[idx] = col;
                        }
                    }
                }
            }
        }

        Identifier upload(String key) {
            NativeImage img = new NativeImage(SIZE, SIZE, true);
            for (int y = 0; y < SIZE; y++) {
                for (int x = 0; x < SIZE; x++) {
                    int idx = y * SIZE + x;
                    int col = pixels[idx];
                    // Добавляем тёмный чёткий контур вокруг 3D-силуэта для контраста в карточке
                    if (col == 0 && hasNeighbor(x, y)) {
                        col = 0xD0090A0F;
                    }
                    img.setColorArgb(x, y, col);
                }
            }
            Identifier id = Identifier.of("mycosmetics", "iso3d_" + key.toLowerCase(Locale.ROOT));
            MinecraftClient.getInstance().getTextureManager().registerTexture(id, new NativeImageBackedTexture(id::toString, img));
            return id;
        }

        private boolean hasNeighbor(int x, int y) {
            for (int dy = -2; dy <= 2; dy++) {
                for (int dx = -2; dx <= 2; dx++) {
                    int nx = x + dx, ny = y + dy;
                    if (nx >= 0 && nx < SIZE && ny >= 0 && ny < SIZE && pixels[ny * SIZE + nx] != 0) return true;
                }
            }
            return false;
        }
    }

    public static Identifier get(String id, int tabIdx) {
        String key = tabIdx + "_" + id;
        if (CACHE.containsKey(key)) return CACHE.get(key);
        VoxelCanvas v = new VoxelCanvas(CosmeticPalettes.get(id));

        switch (tabIdx) {
            case 0 -> buildWing3D(v, id);
            case 1 -> buildBack3D(v, id);
            case 2 -> buildCape3D(v);
            case 3 -> buildHead3D(v, id);
            case 4 -> buildNeck3D(v, id);
            case 5 -> buildWaist3D(v, id);
            case 6 -> buildPet3D(v, id);
            default -> buildAura3D(v, id);
        }

        Identifier tex = v.upload(key);
        CACHE.put(key, tex);
        return tex;
    }

    private static void buildWing3D(VoxelCanvas v, String id) {
        if ("MECHA".equals(id) || "CYBER_PINK".equals(id) || "TOXIC".equals(id)) {
            v.box(-4, -3, -4, 4, 5, 4, 0x323642, false);
            for (int i = 0; i < 5; i++) {
                float len = 18 - i * 2.2f;
                v.box(3 + i * 1.2f, 4 - i * 2.4f, -1.5f, 3 + len, 6.2f - i * 2.4f, 1.5f, i % 2 == 0 ? v.c0 : v.c1, false);
                v.box(3 + len, 4.4f - i * 2.4f, -1.2f, 5 + len, 5.8f - i * 2.4f, 1.2f, v.c2, true);
                v.box(-3 - len, 4 - i * 2.4f, -1.5f, -3 - i * 1.2f, 6.2f - i * 2.4f, 1.5f, i % 2 == 0 ? v.c0 : v.c1, false);
                v.box(-5 - len, 4.4f - i * 2.4f, -1.2f, -3 - len, 5.8f - i * 2.4f, 1.2f, v.c2, true);
            }
        } else if ("ASTRAL".equals(id) || "FROST".equals(id) || "EMERALD".equals(id) || "SAPPHIRE".equals(id) || "AMETHYST".equals(id) || "RUBY".equals(id)) {
            for (int i = 0; i < 6; i++) {
                float d = 5 + i * 2.8f;
                float h = 5 + (i % 3) * 2.5f;
                v.box(d, -h + i, -2, d + 2.4f, h + i, 2, i % 2 == 0 ? v.c0 : v.c2, true);
                v.box(-d - 2.4f, -h + i, -2, -d, h + i, 2, i % 2 == 0 ? v.c0 : v.c2, true);
            }
        } else {
            for (int i = 0; i < 7; i++) {
                float span = 19 - i * 1.8f;
                float y = 7 - i * 2.5f;
                int col = i < 3 ? v.c0 : (i < 5 ? v.c1 : v.c2);
                v.box(2, y, -1.5f, 2 + span, y + 2.4f, 1.5f, col, i >= 5);
                v.box(-2 - span, y, -1.5f, -2, y + 2.4f, 1.5f, col, i >= 5);
            }
        }
    }

    private static void buildBack3D(VoxelCanvas v, String id) {
        if (id.startsWith("BACKPACK") || "JETPACK".equals(id) || "QUIVER".equals(id)) {
            v.box(-8, -9, -5, 8, 9, 5, v.c0, false);
            v.box(-8.5f, 4, -5.5f, 8.5f, 10, 5.5f, v.c1, false);
            v.box(-5, -6, 5, 5, 2, 8, v.c2, true);
        } else if (id.startsWith("SCYTHE")) {
            v.box(-1.5f, -15, -1.5f, 1.5f, 14, 1.5f, 0x453A3E, false);
            v.box(-1, 10, -1.2f, 14, 14, 1.2f, v.c1, false);
            v.box(8, 7, -1, 18, 11, 1, v.c2, true);
        } else {
            for (int i = -7; i <= 7; i++) {
                v.box(i - 1.2f, i - 1.2f, -1.2f, i + 1.2f, i + 1.2f, 1.2f, i < -4 ? v.c2 : v.c0, i > 4);
                v.box(-i - 1.2f, i - 1.2f, -1.2f, -i + 1.2f, i + 1.2f, 1.2f, i < -4 ? v.c2 : v.c1, i > 4);
            }
        }
    }

    private static void buildCape3D(VoxelCanvas v) {
        for (int s = 0; s < 6; s++) {
            float y1 = 10 - s * 3.8f;
            float zOff = s * 0.6f;
            v.box(-8 - s * 0.3f, y1 - 3.8f, -1 + zOff, 8 + s * 0.3f, y1, 1 + zOff, s < 3 ? v.c0 : v.c1, false);
            v.box(-9 - s * 0.3f, y1 - 3.8f, -1.3f + zOff, -8 - s * 0.3f, y1, 1.3f + zOff, v.c2, true);
            v.box(8 + s * 0.3f, y1 - 3.8f, -1.3f + zOff, 9 + s * 0.3f, y1, 1.3f + zOff, v.c2, true);
        }
    }

    private static void buildHead3D(VoxelCanvas v, String id) {
        if (id.startsWith("HALO")) {
            v.box(-9, 2, -9, 9, 4, -6, v.c0, true);
            v.box(-9, 2, 6, 9, 4, 9, v.c0, true);
            v.box(-9, 2, -6, -6, 4, 6, v.c2, true);
            v.box(6, 2, -6, 9, 4, 6, v.c2, true);
        } else if (id.startsWith("CROWN")) {
            v.box(-9, -4, -9, 9, 1, 9, v.c0, false);
            for (int cx : new int[]{-7, 0, 7}) {
                v.box(cx - 2, 1, -9, cx + 2, cx == 0 ? 7 : 5, -6, v.c1, false);
                v.box(cx - 2, 1, 6, cx + 2, cx == 0 ? 7 : 5, 9, v.c1, false);
            }
            v.box(-2, -2.5f, -9.8f, 2, -0.5f, -8.5f, v.c2, true);
        } else if (id.startsWith("CAT_EARS") || id.startsWith("HORNS")) {
            v.box(-9, -4, -2, 9, -2, 2, 0x282832, false);
            v.box(-8, -2, -2.5f, -3, 6, 2.5f, v.c0, false);
            v.box(-6, 6, -1.5f, -4, 9, 1.5f, v.c2, true);
            v.box(3, -2, -2.5f, 8, 6, 2.5f, v.c0, false);
            v.box(4, 6, -1.5f, 6, 9, 1.5f, v.c2, true);
        } else if ("HEADPHONES".equals(id) || id.startsWith("VISOR") || "AVIATORS".equals(id)) {
            v.box(-10, -4, -5, -7, 4, 5, v.c0, false);
            v.box(7, -4, -5, 10, 4, 5, v.c0, false);
            v.box(-9, 4, -2, 9, 7, 2, v.c1, false);
            v.box(-10.8f, -2, -3, -9.8f, 2, 3, v.c2, true);
            v.box(9.8f, -2, -3, 10.8f, 2, 3, v.c2, true);
        } else {
            v.box(-11, -4, -11, 11, -2, 11, v.c0, false);
            v.box(-7, -2, -7, 7, 6, 7, v.c1, false);
            v.box(-7.5f, -2, -7.5f, 7.5f, 0.5f, 7.5f, v.c2, true);
        }
    }

    private static void buildNeck3D(VoxelCanvas v, String id) {
        v.box(-8, 3, -8, 8, 6, 8, v.c0, false);
        v.box(-5, -3, -8.5f, -3, 3, -7, v.c1, false);
        v.box(3, -3, -8.5f, 5, 3, -7, v.c1, false);
        v.box(-4, -9, -9, 4, -2, -6.5f, v.c2, true);
    }

    private static void buildWaist3D(VoxelCanvas v, String id) {
        if (id.startsWith("AURA")) {
            v.box(-12, -1, -12, 12, 1, -10, v.c0, true);
            v.box(-12, -1, 10, 12, 1, 12, v.c0, true);
            v.box(-12, -1, -10, -10, 1, 10, v.c2, true);
            v.box(10, -1, -10, 12, 1, 10, v.c2, true);
        } else {
            for (int s = 0; s < 5; s++) {
                float r = 2.5f + (s == 2 ? 1.5f : 0);
                v.box(-10 + s * 4, -r + s * 1.2f, -r, -5 + s * 4, r + s * 1.2f, r, s == 4 ? v.c2 : v.c0, s == 4);
            }
        }
    }

    private static void buildPet3D(VoxelCanvas v, String id) {
        if ("UFO".equals(id) || "CYBER_DRONE".equals(id)) {
            v.box(-11, -2, -11, 11, 2, 11, v.c0, false);
            v.box(-6, 2, -6, 6, 6, 6, v.c2, true);
        } else {
            // Тело, голова, ушки, глазки, лапки и хвостик в объёмном 3D
            v.box(-6, -7, -7, 6, 1, 7, v.c0, false);
            v.box(-6.5f, 1, -7.5f, 6.5f, 9, 4, v.c1, false);
            v.box(-6, 9, -5, -2.5f, 13, -1, v.c0, false);
            v.box(2.5f, 9, -5, 6, 13, -1, v.c0, false);
            v.box(-4.5f, 4, -8.2f, -2, 6.5f, -7, v.c2, true);
            v.box(2, 4, -8.2f, 4.5f, 6.5f, -7, v.c2, true);
            v.box(-2, -3, 7, 2, 2, 13, v.c2, false);
            v.box(-5.5f, -11, -5.5f, -2.5f, -7, -2.5f, v.c1, false);
            v.box(2.5f, -11, -5.5f, 5.5f, -7, -2.5f, v.c1, false);
        }
    }

    private static void buildAura3D(VoxelCanvas v, String id) {
        v.box(-5, -5, -5, 5, 5, 5, v.c0, true);
        v.box(-10, -2, -2, -7, 2, 2, v.c1, true);
        v.box(7, -2, -2, 10, 2, 2, v.c1, true);
        v.box(-2, 7, -2, 2, 10, 2, v.c2, true);
        v.box(-2, -10, -2, 2, -7, 2, v.c2, true);
    }
}
