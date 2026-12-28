package ru.mycosmetics;

import net.minecraft.client.render.*;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.*;
import org.joml.Matrix4f;

public class CosmeticModels {
    public static Identifier getHdTex(String style) {
        return HighResAtlasManager.getAtlasFor(style);
    }

    public static void renderWings(MatrixStack m, VertexConsumerProvider pr, String style, int light, float age, float limbDistance) {
        int[] p = CosmeticPalettes.get(style);
        Identifier tex = getHdTex(style);
        int full = 15728880;

        float phase = (MathHelper.sin(age * 0.11f) + 1.0f) * 0.5f;
        float baseAngle = 14.0f + phase * 38.0f;
        float midBend = 5.0f + phase * 14.0f;
        float tipBend = 4.0f + phase * 12.0f;

        m.push();
        m.translate(0.0f, 0.14f, 0.135f);

        // Центральный спинной замок-крепление
        hdBox(m, pr, tex, light, -0.075f, -0.055f, -0.012f, 0.075f, 0.095f, 0.036f, p[0], p[1], p[2]);
        hdBox(m, pr, tex, full, -0.038f, -0.025f, 0.024f, 0.038f, 0.065f, 0.048f, p[6], p[7], p[8]);

        for (int side : new int[]{-1, 1}) {
            m.push();
            m.translate(side * 0.055f, 0.0f, 0.015f);
            m.multiply(RotationAxis.POSITIVE_X.rotationDegrees(6.0f));
            m.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(-side * baseAngle));

            if (style.startsWith("MECHA") || style.startsWith("CYBER")) {
                // Секция 1: цельная бронеплита + неоновое энергетическое полотно
                float x1 = side < 0 ? -0.36f : 0.0f;
                float x2 = side < 0 ? 0.0f : 0.36f;
                hdBox(m, pr, tex, light, x1, -0.11f, -0.020f, x2, 0.02f, 0.020f, p[0], p[1], p[2]);
                hdBox(m, pr, tex, full, x1, -0.08f, -0.024f, x2, -0.04f, 0.024f, p[6], p[7], p[8]);
                hdBox(m, pr, tex, full, x1, 0.02f, -0.010f, x2, 0.44f, 0.010f, p[3], p[4], p[5]);
                hdBox(m, pr, tex, full, x1, 0.42f, -0.013f, x2, 0.47f, 0.013f, p[6], p[7], p[8]);

                // Секция 2: внешнее цельное энерго-крыло
                m.translate(side * 0.355f, -0.04f, 0.0f);
                m.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(-side * midBend));
                float ox1 = side < 0 ? -0.46f : 0.0f;
                float ox2 = side < 0 ? 0.0f : 0.46f;
                hdBox(m, pr, tex, light, ox1, -0.07f, -0.016f, ox2, 0.02f, 0.016f, p[0], p[1], p[2]);
                hdBox(m, pr, tex, full, ox1, 0.02f, -0.008f, ox2, 0.56f, 0.008f, p[3], p[4], p[5]);
                hdBox(m, pr, tex, full, ox1, 0.54f, -0.011f, ox2, 0.59f, 0.011f, p[6], p[7], p[8]);
            } else {
                // Секция 1: цельное плечевое полотно крыла без щелей
                float x1 = side < 0 ? -0.35f : 0.0f;
                float x2 = side < 0 ? 0.0f : 0.35f;
                hdBox(m, pr, tex, light, x1, -0.14f, -0.022f, x2, 0.04f, 0.022f, p[0], p[1], p[2]);
                hdBox(m, pr, tex, full, x1, -0.15f, -0.016f, x2, -0.11f, 0.016f, p[6], p[7], p[8]);
                hdBox(m, pr, tex, light, x1, 0.04f, -0.015f, x2, 0.36f, 0.015f, p[3], p[4], p[5]);
                // Зубчатая рельефная кромка по нижнему краю (монолитная)
                for (int k = 0; k < 5; k++) {
                    float kx = side * (0.035f + k * 0.068f);
                    hdBox(m, pr, tex, full, kx - 0.035f, 0.35f, -0.011f, kx + 0.035f, 0.41f + (k % 2) * 0.03f, 0.011f, p[6], p[7], p[8]);
                }

                // Секция 2: цельное среднее полотно маховой части
                m.translate(side * 0.345f, -0.08f, 0.0f);
                m.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(-side * midBend));
                float mx1 = side < 0 ? -0.38f : 0.0f;
                float mx2 = side < 0 ? 0.0f : 0.38f;
                hdBox(m, pr, tex, light, mx1, -0.06f, -0.018f, mx2, 0.14f, 0.018f, p[0], p[1], p[2]);
                hdBox(m, pr, tex, light, mx1, 0.14f, -0.013f, mx2, 0.50f, 0.013f, p[3], p[4], p[5]);
                for (int k = 0; k < 5; k++) {
                    float kx = side * (0.038f + k * 0.074f);
                    hdBox(m, pr, tex, full, kx - 0.038f, 0.49f, -0.009f, kx + 0.038f, 0.57f - k * 0.015f, 0.009f, p[6], p[7], p[8]);
                }

                // Секция 3: цельное сужающееся окончание крыла
                m.translate(side * 0.375f, -0.02f, 0.0f);
                m.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(-side * tipBend));
                float tx1 = side < 0 ? -0.26f : 0.0f;
                float tx2 = side < 0 ? 0.0f : 0.26f;
                hdBox(m, pr, tex, light, tx1, -0.02f, -0.012f, tx2, 0.32f, 0.012f, p[3], p[4], p[5]);
                hdBox(m, pr, tex, full, tx1, 0.31f, -0.009f, tx2, 0.44f, 0.009f, p[6], p[7], p[8]);
            }
            m.pop();
        }
        m.pop();
    }

    public static void renderBackItem(MatrixStack m, VertexConsumerProvider pr, String style, int light, float age) {
        int[] p = CosmeticPalettes.get(style);
        Identifier tex = getHdTex(style);
        int full = 15728880;
        m.push();
        m.translate(0.0f, 0.34f, 0.16f);

        if (style.startsWith("KATANAS")) {
            for (int side : new int[]{-1, 1}) {
                m.push();
                m.translate(side * 0.04f, -0.02f, side > 0 ? 0.025f : 0.0f);
                m.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(side * 34.0f));
                hdBox(m, pr, tex, light, -0.024f, -0.26f, -0.018f, 0.024f, 0.54f, 0.018f, p[0], p[1], p[2]);
                hdBox(m, pr, tex, full, -0.027f, 0.48f, -0.021f, 0.027f, 0.55f, 0.021f, p[6], p[7], p[8]);
                hdBox(m, pr, tex, full, -0.027f, -0.10f, -0.021f, 0.027f, -0.05f, 0.021f, p[6], p[7], p[8]);
                hdBox(m, pr, tex, full, -0.068f, -0.285f, -0.048f, 0.068f, -0.255f, 0.048f, p[6], p[7], p[8]);
                hdBox(m, pr, tex, light, -0.019f, -0.52f, -0.015f, 0.019f, -0.285f, 0.015f, p[3], p[4], p[5]);
                for (float wy = -0.49f; wy <= -0.31f; wy += 0.045f) {
                    hdBox(m, pr, tex, full, -0.022f, wy, -0.018f, 0.022f, wy + 0.018f, 0.018f, p[6], p[7], p[8]);
                }
                hdBox(m, pr, tex, full, -0.024f, -0.545f, -0.02f, 0.024f, -0.52f, 0.02f, p[6], p[7], p[8]);
                m.pop();
            }
        } else if (style.startsWith("SCYTHE")) {
            m.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(-24.0f));
            hdBox(m, pr, tex, light, -0.02f, -0.48f, -0.02f, 0.02f, 0.68f, 0.02f, p[0], p[1], p[2]);
            hdBox(m, pr, tex, full, -0.026f, -0.42f, -0.025f, 0.026f, -0.36f, 0.025f, p[6], p[7], p[8]);
            hdBox(m, pr, tex, full, -0.026f, 0.62f, -0.025f, 0.026f, 0.69f, 0.025f, p[6], p[7], p[8]);
            hdBox(m, pr, tex, light, -0.02f, -0.48f, -0.014f, 0.44f, -0.38f, 0.014f, p[3], p[4], p[5]);
            hdBox(m, pr, tex, full, 0.04f, -0.39f, -0.008f, 0.56f, -0.33f, 0.008f, p[6], p[7], p[8]);
            hdBox(m, pr, tex, full, 0.42f, -0.38f, -0.006f, 0.64f, -0.25f, 0.006f, p[6], p[7], p[8]);
        } else if (style.startsWith("BACKPACK")) {
            hdBox(m, pr, tex, light, -0.21f, -0.24f, 0.0f, 0.21f, 0.24f, 0.19f, p[0], p[1], p[2]);
            hdBox(m, pr, tex, light, -0.22f, -0.26f, -0.01f, 0.22f, -0.10f, 0.205f, p[3], p[4], p[5]);
            hdBox(m, pr, tex, light, -0.15f, -0.03f, 0.19f, 0.15f, 0.19f, 0.25f, p[3], p[4], p[5]);
            hdBox(m, pr, tex, light, -0.25f, -0.06f, 0.04f, -0.21f, 0.16f, 0.15f, p[3], p[4], p[5]);
            hdBox(m, pr, tex, light, 0.21f, -0.06f, 0.04f, 0.25f, 0.16f, 0.15f, p[3], p[4], p[5]);
            hdBox(m, pr, tex, full, -0.13f, -0.12f, 0.195f, -0.08f, -0.06f, 0.215f, p[6], p[7], p[8]);
            hdBox(m, pr, tex, full, 0.08f, -0.12f, 0.195f, 0.13f, -0.06f, 0.215f, p[6], p[7], p[8]);
        } else if ("JETPACK".equals(style)) {
            for (int side : new int[]{-1, 1}) {
                float cx = side * 0.12f;
                hdBox(m, pr, tex, light, cx - 0.075f, -0.24f, 0.0f, cx + 0.075f, 0.22f, 0.16f, p[0], p[1], p[2]);
                hdBox(m, pr, tex, full, cx - 0.082f, -0.15f, -0.005f, cx + 0.082f, -0.11f, 0.165f, p[6], p[7], p[8]);
                hdBox(m, pr, tex, full, cx - 0.082f, 0.08f, -0.005f, cx + 0.082f, 0.12f, 0.165f, p[6], p[7], p[8]);
                hdBox(m, pr, tex, light, cx - 0.055f, 0.22f, 0.02f, cx + 0.055f, 0.29f, 0.14f, 35, 38, 48);
                float flame = 0.08f + Math.abs(MathHelper.sin(age * 0.11f + side)) * 0.08f;
                hdBox(m, pr, tex, full, cx - 0.04f, 0.29f, 0.04f, cx + 0.04f, 0.29f + flame, 0.12f, p[6], p[7], p[8]);
            }
            hdBox(m, pr, tex, light, -0.11f, -0.16f, 0.03f, 0.11f, 0.10f, 0.12f, p[3], p[4], p[5]);
        } else {
            m.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(26.0f));
            hdBox(m, pr, tex, light, -0.048f, -0.24f, -0.015f, 0.048f, 0.54f, 0.015f, p[0], p[1], p[2]);
            hdBox(m, pr, tex, full, -0.016f, -0.22f, -0.02f, 0.016f, 0.56f, 0.02f, p[6], p[7], p[8]);
            hdBox(m, pr, tex, full, -0.14f, -0.28f, -0.032f, 0.14f, -0.23f, 0.032f, p[6], p[7], p[8]);
            hdBox(m, pr, tex, light, -0.024f, -0.50f, -0.022f, 0.024f, -0.28f, 0.022f, p[3], p[4], p[5]);
            hdBox(m, pr, tex, full, -0.04f, -0.55f, -0.035f, 0.04f, -0.50f, 0.035f, p[6], p[7], p[8]);
        }
        m.pop();
    }

    public static void renderNeckItem(MatrixStack m, VertexConsumerProvider pr, String style, int light, float age) {
        int[] p = CosmeticPalettes.get(style);
        Identifier tex = getHdTex(style);
        int full = 15728880;
        m.push();
        m.translate(0.0f, 0.02f, 0.0f);

        if (style.startsWith("SCARF")) {
            hdBox(m, pr, tex, light, -0.275f, -0.03f, -0.155f, 0.275f, 0.075f, 0.155f, p[0], p[1], p[2]);
            hdBox(m, pr, tex, light, -0.282f, 0.01f, -0.162f, 0.282f, 0.05f, 0.162f, p[3], p[4], p[5]);
            float sway = MathHelper.sin(age * 0.11f) * 3.5f;
            m.push();
            m.translate(0.11f, 0.06f, -0.155f);
            m.multiply(RotationAxis.POSITIVE_X.rotationDegrees(-6.0f + sway));
            hdBox(m, pr, tex, light, -0.055f, 0.0f, -0.016f, 0.055f, 0.34f, 0.016f, p[0], p[1], p[2]);
            hdBox(m, pr, tex, full, -0.058f, 0.27f, -0.018f, 0.058f, 0.31f, 0.018f, p[6], p[7], p[8]);
            m.pop();
        } else if (style.startsWith("CHOKER")) {
            hdBox(m, pr, tex, light, -0.258f, -0.02f, -0.142f, 0.258f, 0.032f, 0.142f, p[0], p[1], p[2]);
            for (float sx = -0.18f; sx <= 0.18f; sx += 0.09f) {
                hdBox(m, pr, tex, full, sx - 0.014f, -0.008f, -0.175f, sx + 0.014f, 0.02f, -0.142f, p[6], p[7], p[8]);
            }
        } else if (style.startsWith("TIE")) {
            hdBox(m, pr, tex, light, -0.255f, -0.015f, -0.138f, 0.255f, 0.015f, 0.138f, 240, 240, 245);
            hdBox(m, pr, tex, light, -0.032f, 0.01f, -0.155f, 0.032f, 0.065f, -0.132f, p[0], p[1], p[2]);
            hdBox(m, pr, tex, light, -0.042f, 0.065f, -0.152f, 0.042f, 0.32f, -0.132f, p[3], p[4], p[5]);
            hdBox(m, pr, tex, full, -0.022f, 0.16f, -0.158f, 0.022f, 0.19f, -0.148f, p[6], p[7], p[8]);
        } else {
            hdBox(m, pr, tex, full, -0.262f, -0.015f, -0.145f, 0.262f, 0.022f, 0.145f, p[0], p[1], p[2]);
            hdBox(m, pr, tex, full, -0.17f, 0.022f, -0.152f, -0.13f, 0.08f, -0.132f, p[3], p[4], p[5]);
            hdBox(m, pr, tex, full, 0.13f, 0.022f, -0.152f, 0.17f, 0.08f, -0.132f, p[3], p[4], p[5]);
            hdBox(m, pr, tex, full, -0.15f, 0.08f, -0.155f, 0.15f, 0.115f, -0.132f, p[0], p[1], p[2]);
            hdBox(m, pr, tex, full, -0.055f, 0.11f, -0.165f, 0.055f, 0.21f, -0.132f, p[6], p[7], p[8]);
            hdBox(m, pr, tex, full, -0.03f, 0.135f, -0.172f, 0.03f, 0.185f, -0.16f, 255, 255, 255);
        }
        m.pop();
    }

    public static void renderWaistItem(MatrixStack m, VertexConsumerProvider pr, String style, int light, float age) {
        int[] p = CosmeticPalettes.get(style);
        Identifier tex = getHdTex(style);
        int full = 15728880;
        m.push();
        m.translate(0.0f, 0.70f, 0.0f);

        if (style.startsWith("BELT_KATANA")) {
            hdBox(m, pr, tex, light, -0.265f, -0.03f, -0.145f, 0.265f, 0.045f, 0.145f, 30, 30, 36);
            hdBox(m, pr, tex, full, -0.045f, -0.035f, -0.155f, 0.045f, 0.05f, -0.14f, p[6], p[7], p[8]);
            m.translate(-0.29f, 0.01f, 0.0f);
            m.multiply(RotationAxis.POSITIVE_X.rotationDegrees(-24.0f));
            hdBox(m, pr, tex, light, -0.024f, -0.024f, -0.25f, 0.024f, 0.024f, 0.56f, p[0], p[1], p[2]);
            hdBox(m, pr, tex, full, -0.065f, -0.065f, -0.28f, 0.065f, 0.065f, -0.25f, p[6], p[7], p[8]);
            hdBox(m, pr, tex, light, -0.018f, -0.018f, -0.52f, 0.018f, 0.018f, -0.28f, p[3], p[4], p[5]);
        } else if (style.startsWith("BELT_")) {
            hdBox(m, pr, tex, light, -0.268f, -0.035f, -0.148f, 0.268f, 0.05f, 0.148f, p[0], p[1], p[2]);
            hdBox(m, pr, tex, full, -0.07f, -0.05f, -0.162f, 0.07f, 0.065f, -0.142f, p[6], p[7], p[8]);
            hdBox(m, pr, tex, light, -0.22f, -0.02f, -0.185f, -0.11f, 0.11f, -0.142f, p[3], p[4], p[5]);
            hdBox(m, pr, tex, light, 0.11f, -0.02f, -0.185f, 0.22f, 0.11f, -0.142f, p[3], p[4], p[5]);
        } else {
            hdBox(m, pr, tex, light, -0.262f, -0.025f, -0.142f, 0.262f, 0.035f, 0.142f, p[0], p[1], p[2]);
            m.translate(0.0f, 0.01f, 0.135f);
            float wag = MathHelper.sin(age * 0.11f) * 14.0f;
            m.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(wag));
            m.multiply(RotationAxis.POSITIVE_X.rotationDegrees(32.0f));

            int segs = 7;
            for (int i = 0; i < segs; i++) {
                float t = i / (float) segs;
                float w = style.startsWith("DEMON") ? 0.036f - t * 0.016f : (float) Math.sin(t * Math.PI) * 0.11f + 0.042f;
                int r = i >= segs - 2 ? p[6] : (int) MathHelper.lerp(t, p[0], p[3]);
                int g = i >= segs - 2 ? p[7] : (int) MathHelper.lerp(t, p[1], p[4]);
                int b = i >= segs - 2 ? p[8] : (int) MathHelper.lerp(t, p[2], p[5]);
                hdBox(m, pr, tex, i >= segs - 2 ? full : light, -w, 0.0f, -w, w, 0.115f, w, r, g, b);
                m.translate(0.0f, 0.105f, 0.0f);
                m.multiply(RotationAxis.POSITIVE_X.rotationDegrees(4.5f));
            }
        }
        m.pop();
    }

    public static void hdBox(MatrixStack matrices, VertexConsumerProvider pr, Identifier tex, int light, float x1, float y1, float z1, float x2, float y2, float z2, int r, int g, int b) {
        VertexConsumer vc = pr.getBuffer(RenderLayers.entityTranslucent(tex));
        Matrix4f m = matrices.peek().getPositionMatrix();
        q(vc, m, x1, y1, z2, x2, y1, z2, x2, y2, z2, x1, y2, z2, (int) (r * 0.96f), (int) (g * 0.96f), (int) (b * 0.96f), light);
        q(vc, m, x2, y1, z1, x1, y1, z1, x1, y2, z1, x2, y2, z1, (int) (r * 0.96f), (int) (g * 0.96f), (int) (b * 0.96f), light);
        q(vc, m, x1, y1, z1, x1, y1, z2, x1, y2, z2, x1, y2, z1, (int) (r * 0.85f), (int) (g * 0.85f), (int) (b * 0.85f), light);
        q(vc, m, x2, y1, z2, x2, y1, z1, x2, y2, z1, x2, y2, z2, (int) (r * 0.85f), (int) (g * 0.85f), (int) (b * 0.85f), light);
        q(vc, m, x1, y1, z1, x2, y1, z1, x2, y1, z2, x1, y1, z2, r, g, b, light);
        q(vc, m, x1, y2, z2, x2, y2, z2, x2, y2, z1, x1, y2, z1, (int) (r * 0.72f), (int) (g * 0.72f), (int) (b * 0.72f), light);
    }

    private static void q(VertexConsumer vc, Matrix4f m, float x1, float y1, float z1, float x2, float y2, float z2, float x3, float y3, float z3, float x4, float y4, float z4, int r, int g, int b, int light) {
        vc.vertex(m, x1, y1, z1).color(r, g, b, 255).texture(0, 0).overlay(OverlayTexture.DEFAULT_UV).light(light).normal(0, 1, 0);
        vc.vertex(m, x2, y2, z2).color(r, g, b, 255).texture(1, 0).overlay(OverlayTexture.DEFAULT_UV).light(light).normal(0, 1, 0);
        vc.vertex(m, x3, y3, z3).color(r, g, b, 255).texture(1, 1).overlay(OverlayTexture.DEFAULT_UV).light(light).normal(0, 1, 0);
        vc.vertex(m, x4, y4, z4).color(r, g, b, 255).texture(0, 1).overlay(OverlayTexture.DEFAULT_UV).light(light).normal(0, 1, 0);
    }
}
