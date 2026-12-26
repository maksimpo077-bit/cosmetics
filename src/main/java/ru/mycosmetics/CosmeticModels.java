package ru.mycosmetics;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.*;
import net.minecraft.client.texture.*;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.*;
import org.joml.Matrix4f;
import java.util.HashMap;
import java.util.Map;

public class CosmeticModels {
    private static final Map<String, Identifier> HD_CACHE = new HashMap<>();

    public static Identifier getHdTex(String style) {
        if (HD_CACHE.containsKey(style)) return HD_CACHE.get(style);
        int S = 1024;
        NativeImage img = new NativeImage(S, S, true);
        int[] p = CosmeticPalettes.get(style);
        for (int x = 0; x < S; x++) {
            float u = x / (float) S;
            for (int y = 0; y < S; y++) {
                float v = y / (float) S;
                float shade = 1.0f - 0.18f * (Math.abs(u - 0.5f) + Math.abs(v - 0.5f));
                float grain = 0.95f + 0.05f * MathHelper.sin(u * 64.0f) * MathHelper.cos(v * 64.0f);
                int r = (int) MathHelper.clamp(MathHelper.lerp(v * 0.6f, p[0], p[3]) * shade * grain, 0, 255);
                int g = (int) MathHelper.clamp(MathHelper.lerp(v * 0.6f, p[1], p[4]) * shade * grain, 0, 255);
                int b = (int) MathHelper.clamp(MathHelper.lerp(v * 0.6f, p[2], p[5]) * shade * grain, 0, 255);
                img.setColorArgb(x, y, (0xFF << 24) | (r << 16) | (g << 8) | b);
            }
        }
        Identifier id = Identifier.of("mycosmetics", "hd1024_" + style.toLowerCase());
        MinecraftClient.getInstance().getTextureManager().registerTexture(id, new NativeImageBackedTexture(id::toString, img));
        HD_CACHE.put(style, id);
        return id;
    }

    public static void renderBack(MatrixStack m, VertexConsumerProvider pr, String style, int light) {
        int[] p = CosmeticPalettes.get(style);
        Identifier tex = getHdTex(style);
        if (style.startsWith("KATANAS")) {
            for (float a : new float[]{36.0f, -36.0f}) {
                m.push(); m.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(a));
                hdBox(m, pr, tex, light, -0.028f, -0.46f, -0.015f, 0.014f, 0.38f, 0.015f, 255, 255, 255);
                hdBox(m, pr, tex, 15728880, 0.014f, -0.46f, -0.012f, 0.030f, 0.40f, 0.012f, p[3], p[4], p[5]);
                hdBox(m, pr, tex, 15728880, -0.018f, 0.38f, -0.010f, 0.018f, 0.47f, 0.010f, p[6], p[7], p[8]);
                hdBox(m, pr, tex, light, -0.078f, -0.495f, -0.055f, 0.078f, -0.455f, 0.055f, p[6], p[7], p[8]);
                hdBox(m, pr, tex, light, -0.025f, -0.71f, -0.021f, 0.025f, -0.495f, 0.021f, 35, 32, 42);
                hdBox(m, pr, tex, 15728880, -0.027f, -0.64f, -0.023f, 0.027f, -0.61f, 0.023f, p[6], p[7], p[8]);
                hdBox(m, pr, tex, 15728880, -0.027f, -0.56f, -0.023f, 0.027f, -0.53f, 0.023f, p[6], p[7], p[8]);
                hdBox(m, pr, tex, light, -0.032f, -0.74f, -0.027f, 0.032f, -0.71f, 0.027f, p[6], p[7], p[8]);
                m.pop();
            }
        } else if (style.startsWith("SCYTHE")) {
            m.push(); m.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(-32.0f));
            hdBox(m, pr, tex, light, -0.024f, -0.64f, -0.024f, 0.024f, 0.62f, 0.024f, 255, 255, 255);
            hdBox(m, pr, tex, 15728880, -0.038f, -0.67f, -0.038f, 0.038f, -0.59f, 0.038f, p[6], p[7], p[8]);
            hdBox(m, pr, tex, light, -0.02f, -0.62f, -0.020f, 0.30f, -0.51f, 0.020f, p[3], p[4], p[5]);
            hdBox(m, pr, tex, 15728880, 0.06f, -0.51f, -0.015f, 0.46f, -0.44f, 0.015f, p[6], p[7], p[8]);
            hdBox(m, pr, tex, 15728880, 0.25f, -0.44f, -0.011f, 0.56f, -0.35f, 0.011f, p[6], p[7], p[8]);
            m.pop();
        } else if (style.startsWith("AXE")) {
            m.push(); m.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(-28.0f));
            hdBox(m, pr, tex, light, -0.026f, -0.56f, -0.026f, 0.026f, 0.56f, 0.026f, 255, 255, 255);
            hdBox(m, pr, tex, light, -0.24f, -0.54f, -0.020f, 0.24f, -0.32f, 0.020f, p[3], p[4], p[5]);
            hdBox(m, pr, tex, 15728880, -0.29f, -0.58f, -0.014f, -0.22f, -0.28f, 0.014f, p[6], p[7], p[8]);
            hdBox(m, pr, tex, 15728880, 0.22f, -0.58f, -0.014f, 0.29f, -0.28f, 0.014f, p[6], p[7], p[8]);
            m.pop();
        } else if (style.startsWith("BACKPACK") || style.startsWith("JETPACK") || style.startsWith("QUIVER")) {
            hdBox(m, pr, tex, light, -0.20f, -0.23f, -0.06f, 0.20f, 0.23f, 0.12f, 255, 255, 255);
            hdBox(m, pr, tex, light, -0.21f, -0.25f, -0.07f, 0.21f, -0.11f, 0.13f, p[3], p[4], p[5]);
            hdBox(m, pr, tex, light, -0.15f, 0.02f, 0.12f, 0.15f, 0.19f, 0.18f, p[3], p[4], p[5]);
            hdBox(m, pr, tex, 15728880, -0.13f, -0.25f, 0.125f, -0.08f, 0.23f, 0.145f, p[6], p[7], p[8]);
            hdBox(m, pr, tex, 15728880, 0.08f, -0.25f, 0.125f, 0.13f, 0.23f, 0.145f, p[6], p[7], p[8]);
        } else if ("GUITAR".equals(style)) {
            m.push(); m.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(32.0f));
            hdBox(m, pr, tex, light, -0.16f, 0.02f, -0.035f, 0.16f, 0.36f, 0.035f, 255, 255, 255);
            hdBox(m, pr, tex, light, -0.12f, -0.13f, -0.035f, 0.12f, 0.04f, 0.035f, p[3], p[4], p[5]);
            hdBox(m, pr, tex, light, -0.032f, -0.60f, -0.022f, 0.032f, -0.13f, 0.022f, 65, 48, 38);
            hdBox(m, pr, tex, 15728880, -0.048f, -0.70f, -0.028f, 0.048f, -0.60f, 0.028f, p[6], p[7], p[8]);
            m.pop();
        } else {
            m.push(); m.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(25.0f));
            hdBox(m, pr, tex, light, -0.052f, -0.49f, -0.018f, 0.052f, 0.44f, 0.018f, 255, 255, 255);
            hdBox(m, pr, tex, 15728880, -0.024f, -0.47f, -0.022f, 0.024f, 0.42f, 0.022f, p[3], p[4], p[5]);
            hdBox(m, pr, tex, 15728880, -0.035f, 0.44f, -0.015f, 0.035f, 0.52f, 0.015f, p[6], p[7], p[8]);
            hdBox(m, pr, tex, light, -0.14f, -0.53f, -0.038f, 0.14f, -0.49f, 0.038f, p[6], p[7], p[8]);
            hdBox(m, pr, tex, light, -0.028f, -0.74f, -0.024f, 0.028f, -0.53f, 0.024f, 35, 30, 28);
            m.pop();
        }
    }

    public static void renderHead(MatrixStack m, VertexConsumerProvider pr, String style, int light, float age) {
        int[] p = CosmeticPalettes.get(style);
        Identifier tex = getHdTex(style);
        if (style.startsWith("CAP_")) {
            hdBox(m, pr, tex, light, -0.27f, -0.55f, -0.27f, 0.27f, -0.47f, 0.27f, 255, 255, 255);
            hdBox(m, pr, tex, light, -0.23f, -0.61f, -0.23f, 0.23f, -0.55f, 0.23f, 255, 255, 255);
            hdBox(m, pr, tex, light, -0.18f, -0.64f, -0.18f, 0.18f, -0.61f, 0.18f, p[3], p[4], p[5]);
            hdBox(m, pr, tex, 15728880, -0.035f, -0.665f, -0.035f, 0.035f, -0.64f, 0.035f, p[6], p[7], p[8]);
            hdBox(m, pr, tex, light, -0.235f, -0.50f, -0.45f, 0.235f, -0.472f, -0.26f, p[3], p[4], p[5]);
            hdBox(m, pr, tex, light, -0.19f, -0.492f, -0.50f, 0.19f, -0.474f, -0.45f, p[3], p[4], p[5]);
            hdBox(m, pr, tex, 15728880, -0.075f, -0.58f, -0.282f, 0.075f, -0.51f, -0.265f, p[6], p[7], p[8]);
            hdBox(m, pr, tex, light, -0.11f, -0.54f, 0.265f, 0.11f, -0.48f, 0.285f, 35, 35, 42);
        } else if ("HAT_WITCH".equals(style)) {
            hdBox(m, pr, tex, light, -0.44f, -0.505f, -0.44f, 0.44f, -0.47f, 0.44f, 255, 255, 255);
            hdBox(m, pr, tex, light, -0.47f, -0.495f, -0.34f, 0.47f, -0.475f, 0.34f, 255, 255, 255);
            hdBox(m, pr, tex, light, -0.25f, -0.62f, -0.25f, 0.25f, -0.505f, 0.25f, p[3], p[4], p[5]);
            hdBox(m, pr, tex, 15728880, -0.262f, -0.55f, -0.262f, 0.262f, -0.505f, 0.262f, p[6], p[7], p[8]);
            hdBox(m, pr, tex, 15728880, -0.06f, -0.56f, -0.275f, 0.06f, -0.50f, -0.255f, 255, 215, 60);
            hdBox(m, pr, tex, light, -0.18f, -0.74f, -0.15f, 0.18f, -0.62f, 0.19f, 255, 255, 255);
            hdBox(m, pr, tex, light, -0.11f, -0.85f, -0.05f, 0.11f, -0.74f, 0.15f, p[3], p[4], p[5]);
            hdBox(m, pr, tex, 15728880, -0.055f, -0.93f, 0.06f, 0.055f, -0.84f, 0.22f, p[6], p[7], p[8]);
        } else if ("HAT_COWBOY".equals(style)) {
            hdBox(m, pr, tex, light, -0.40f, -0.505f, -0.42f, 0.40f, -0.47f, 0.42f, 255, 255, 255);
            hdBox(m, pr, tex, light, -0.45f, -0.545f, -0.34f, -0.38f, -0.485f, 0.34f, 255, 255, 255);
            hdBox(m, pr, tex, light, 0.38f, -0.545f, -0.34f, 0.45f, -0.485f, 0.34f, 255, 255, 255);
            hdBox(m, pr, tex, light, -0.23f, -0.64f, -0.23f, 0.23f, -0.505f, 0.23f, p[3], p[4], p[5]);
            hdBox(m, pr, tex, light, -0.04f, -0.65f, -0.235f, 0.04f, -0.61f, 0.235f, 65, 42, 28);
            hdBox(m, pr, tex, 15728880, -0.242f, -0.545f, -0.242f, 0.242f, -0.505f, 0.242f, p[6], p[7], p[8]);
            hdBox(m, pr, tex, 15728880, -0.045f, -0.55f, -0.252f, 0.045f, -0.50f, -0.238f, 245, 200, 60);
        } else if ("TOPHAT".equals(style)) {
            hdBox(m, pr, tex, light, -0.37f, -0.505f, -0.37f, 0.37f, -0.47f, 0.37f, 255, 255, 255);
            hdBox(m, pr, tex, light, -0.23f, -0.77f, -0.23f, 0.23f, -0.505f, 0.23f, 255, 255, 255);
            hdBox(m, pr, tex, light, -0.245f, -0.79f, -0.245f, 0.245f, -0.765f, 0.245f, p[3], p[4], p[5]);
            hdBox(m, pr, tex, 15728880, -0.24f, -0.56f, -0.24f, 0.24f, -0.505f, 0.24f, p[3], p[4], p[5]);
            hdBox(m, pr, tex, 15728880, -0.04f, -0.565f, -0.25f, 0.04f, -0.505f, -0.235f, p[6], p[7], p[8]);
        } else if ("SAMURAI_HELM".equals(style)) {
            hdBox(m, pr, tex, light, -0.295f, -0.58f, -0.295f, 0.295f, -0.46f, 0.295f, 255, 255, 255);
            hdBox(m, pr, tex, light, -0.24f, -0.62f, -0.24f, 0.24f, -0.58f, 0.24f, p[3], p[4], p[5]);
            hdBox(m, pr, tex, light, -0.33f, -0.47f, -0.10f, 0.33f, -0.31f, 0.33f, p[3], p[4], p[5]);
            hdBox(m, pr, tex, 15728880, -0.24f, -0.72f, -0.31f, -0.06f, -0.56f, -0.28f, p[6], p[7], p[8]);
            hdBox(m, pr, tex, 15728880, 0.06f, -0.72f, -0.31f, 0.24f, -0.56f, -0.28f, p[6], p[7], p[8]);
            hdBox(m, pr, tex, 15728880, -0.045f, -0.66f, -0.32f, 0.045f, -0.53f, -0.28f, p[6], p[7], p[8]);
        } else if ("AVIATORS".equals(style)) {
            hdBox(m, pr, tex, light, -0.27f, -0.335f, -0.278f, 0.27f, -0.305f, -0.258f, 255, 255, 255);
            hdBox(m, pr, tex, 15728880, -0.24f, -0.315f, -0.288f, -0.04f, -0.205f, -0.268f, p[3], p[4], p[5]);
            hdBox(m, pr, tex, 15728880, 0.04f, -0.315f, -0.288f, 0.24f, -0.205f, -0.268f, p[3], p[4], p[5]);
            hdBox(m, pr, tex, light, -0.275f, -0.32f, -0.27f, -0.255f, -0.29f, 0.14f, 40, 40, 48);
            hdBox(m, pr, tex, light, 0.255f, -0.32f, -0.27f, 0.275f, -0.29f, 0.14f, 40, 40, 48);
        } else if ("NINJA_BAND".equals(style)) {
            hdBox(m, pr, tex, light, -0.275f, -0.43f, -0.275f, 0.275f, -0.34f, 0.275f, 255, 255, 255);
            hdBox(m, pr, tex, 15728880, -0.15f, -0.42f, -0.288f, 0.15f, -0.35f, -0.27f, p[3], p[4], p[5]);
            hdBox(m, pr, tex, light, -0.07f, -0.40f, 0.275f, -0.01f, -0.14f, 0.33f, p[6], p[7], p[8]);
            hdBox(m, pr, tex, light, 0.01f, -0.40f, 0.275f, 0.07f, -0.16f, 0.33f, p[6], p[7], p[8]);
        } else if (style.startsWith("HALO")) {
            m.push(); m.translate(0.0f, -0.63f, 0.0f); m.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(age * 3.0f));
            hdBox(m, pr, tex, 15728880, -0.21f, -0.018f, -0.21f, 0.21f, 0.018f, -0.15f, p[3], p[4], p[5]);
            hdBox(m, pr, tex, 15728880, -0.21f, -0.018f, 0.15f, 0.21f, 0.018f, 0.21f, p[3], p[4], p[5]);
            hdBox(m, pr, tex, 15728880, -0.21f, -0.018f, -0.15f, -0.15f, 0.018f, 0.15f, 255, 255, 255);
            hdBox(m, pr, tex, 15728880, 0.15f, -0.018f, -0.15f, 0.21f, 0.018f, 0.15f, 255, 255, 255);
            m.pop();
        } else if (style.startsWith("CROWN")) {
            hdBox(m, pr, tex, light, -0.27f, -0.56f, -0.27f, 0.27f, -0.485f, 0.27f, 255, 255, 255);
            hdBox(m, pr, tex, light, -0.27f, -0.66f, -0.27f, -0.17f, -0.56f, -0.19f, p[3], p[4], p[5]);
            hdBox(m, pr, tex, light, -0.055f, -0.69f, -0.27f, 0.055f, -0.56f, -0.19f, p[3], p[4], p[5]);
            hdBox(m, pr, tex, light, 0.17f, -0.66f, -0.27f, 0.27f, -0.56f, -0.19f, p[3], p[4], p[5]);
            hdBox(m, pr, tex, light, -0.27f, -0.66f, 0.19f, -0.17f, -0.56f, 0.27f, p[3], p[4], p[5]);
            hdBox(m, pr, tex, light, 0.17f, -0.66f, 0.19f, 0.27f, -0.56f, 0.27f, p[3], p[4], p[5]);
            hdBox(m, pr, tex, 15728880, -0.035f, -0.545f, -0.282f, 0.035f, -0.50f, -0.262f, p[6], p[7], p[8]);
            hdBox(m, pr, tex, 15728880, -0.21f, -0.54f, -0.28f, -0.16f, -0.505f, -0.262f, p[6], p[7], p[8]);
            hdBox(m, pr, tex, 15728880, 0.16f, -0.54f, -0.28f, 0.21f, -0.505f, -0.262f, p[6], p[7], p[8]);
        } else if ("HEADPHONES".equals(style)) {
            hdBox(m, pr, tex, light, -0.28f, -0.55f, -0.04f, 0.28f, -0.50f, 0.04f, 35, 35, 42);
            hdBox(m, pr, tex, light, -0.295f, -0.53f, -0.035f, -0.265f, -0.24f, 0.035f, 35, 35, 42);
            hdBox(m, pr, tex, light, 0.265f, -0.53f, -0.035f, 0.295f, -0.24f, 0.035f, 35, 35, 42);
            hdBox(m, pr, tex, light, -0.33f, -0.34f, -0.09f, -0.26f, -0.18f, 0.09f, 255, 255, 255);
            hdBox(m, pr, tex, light, 0.26f, -0.34f, -0.09f, 0.33f, -0.18f, 0.09f, 255, 255, 255);
            hdBox(m, pr, tex, 15728880, -0.342f, -0.31f, -0.06f, -0.325f, -0.21f, 0.06f, p[3], p[4], p[5]);
            hdBox(m, pr, tex, 15728880, 0.325f, -0.31f, -0.06f, 0.342f, -0.21f, 0.06f, p[3], p[4], p[5]);
        } else if (style.startsWith("VISOR")) {
            hdBox(m, pr, tex, light, -0.28f, -0.35f, -0.285f, 0.28f, -0.19f, 0.12f, 255, 255, 255);
            hdBox(m, pr, tex, 15728880, -0.25f, -0.32f, -0.298f, 0.25f, -0.21f, -0.275f, p[3], p[4], p[5]);
        } else if (style.startsWith("CAT_EARS")) {
            hdBox(m, pr, tex, light, -0.27f, -0.515f, -0.035f, 0.27f, -0.48f, 0.035f, 35, 35, 42);
            hdBox(m, pr, tex, light, -0.25f, -0.64f, -0.045f, -0.08f, -0.50f, 0.045f, 255, 255, 255);
            hdBox(m, pr, tex, light, -0.21f, -0.61f, -0.052f, -0.12f, -0.51f, -0.038f, p[3], p[4], p[5]);
            hdBox(m, pr, tex, light, 0.08f, -0.64f, -0.045f, 0.25f, -0.50f, 0.045f, 255, 255, 255);
            hdBox(m, pr, tex, light, 0.12f, -0.61f, -0.052f, 0.21f, -0.51f, -0.038f, p[3], p[4], p[5]);
        } else {
            hdBox(m, pr, tex, light, -0.26f, -0.57f, -0.08f, -0.15f, -0.49f, 0.04f, 255, 255, 255);
            hdBox(m, pr, tex, light, -0.29f, -0.66f, -0.10f, -0.19f, -0.57f, -0.01f, p[3], p[4], p[5]);
            hdBox(m, pr, tex, 15728880, -0.27f, -0.74f, -0.12f, -0.20f, -0.66f, -0.05f, p[6], p[7], p[8]);
            hdBox(m, pr, tex, light, 0.15f, -0.57f, -0.08f, 0.26f, -0.49f, 0.04f, 255, 255, 255);
            hdBox(m, pr, tex, light, 0.19f, -0.66f, -0.10f, 0.29f, -0.57f, -0.01f, p[3], p[4], p[5]);
            hdBox(m, pr, tex, 15728880, 0.20f, -0.74f, -0.12f, 0.27f, -0.66f, -0.05f, p[6], p[7], p[8]);
        }
    }

    public static void renderNeck(MatrixStack m, VertexConsumerProvider pr, String style, int light) {
        int[] p = CosmeticPalettes.get(style);
        Identifier tex = getHdTex(style);
        if (style.endsWith("CHAIN")) {
            hdBox(m, pr, tex, light, -0.16f, 0.00f, -0.14f, 0.16f, 0.035f, 0.14f, 255, 255, 255);
            hdBox(m, pr, tex, light, -0.11f, 0.035f, -0.145f, -0.07f, 0.18f, -0.13f, p[3], p[4], p[5]);
            hdBox(m, pr, tex, light, 0.07f, 0.035f, -0.145f, 0.11f, 0.18f, -0.13f, p[3], p[4], p[5]);
            hdBox(m, pr, tex, light, -0.055f, 0.18f, -0.155f, 0.055f, 0.29f, -0.13f, 255, 255, 255);
            hdBox(m, pr, tex, 15728880, -0.03f, 0.205f, -0.165f, 0.03f, 0.265f, -0.15f, p[6], p[7], p[8]);
        } else if (style.startsWith("CHOKER")) {
            hdBox(m, pr, tex, light, -0.18f, -0.02f, -0.15f, 0.18f, 0.045f, 0.15f, 255, 255, 255);
            hdBox(m, pr, tex, 15728880, -0.025f, -0.005f, -0.185f, 0.025f, 0.03f, -0.15f, p[3], p[4], p[5]);
            hdBox(m, pr, tex, 15728880, -0.12f, -0.005f, -0.18f, -0.07f, 0.03f, -0.15f, p[6], p[7], p[8]);
            hdBox(m, pr, tex, 15728880, 0.07f, -0.005f, -0.18f, 0.12f, 0.03f, -0.15f, p[6], p[7], p[8]);
        } else {
            hdBox(m, pr, tex, light, -0.27f, -0.03f, -0.17f, 0.27f, 0.08f, 0.17f, 255, 255, 255);
            hdBox(m, pr, tex, light, 0.04f, 0.08f, -0.18f, 0.17f, 0.36f, -0.14f, p[3], p[4], p[5]);
            hdBox(m, pr, tex, light, 0.04f, 0.36f, -0.18f, 0.17f, 0.41f, -0.14f, p[6], p[7], p[8]);
        }
    }

    public static void renderWaist(MatrixStack m, VertexConsumerProvider pr, String style, int light, float age) {
        int[] p = CosmeticPalettes.get(style);
        Identifier tex = getHdTex(style);
        float wag = MathHelper.sin(age * 0.18f) * 14.0f;
        if (style.contains("FOX") || style.contains("WOLF")) {
            m.push(); m.translate(0.0f, 0.0f, 0.14f); m.multiply(RotationAxis.POSITIVE_X.rotationDegrees(32.0f));
            float[] sizes = {0.08f, 0.11f, 0.12f, 0.09f};
            for (int s = 0; s < 4; s++) {
                m.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(wag * 0.45f));
                int r = s == 3 ? p[6] : 255, g = s == 3 ? p[7] : 255, b = s == 3 ? p[8] : 255;
                hdBox(m, pr, tex, light, -sizes[s], -sizes[s], 0.0f, sizes[s], sizes[s], 0.16f, r, g, b);
                m.translate(0.0f, -0.02f, 0.15f);
            }
            m.pop();
        } else if (style.contains("TAIL")) {
            m.push(); m.translate(0.0f, 0.0f, 0.14f); m.multiply(RotationAxis.POSITIVE_X.rotationDegrees(22.0f));
            for (int s = 0; s < 4; s++) {
                m.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(wag * 0.55f));
                hdBox(m, pr, tex, light, -0.025f, -0.025f, 0.0f, 0.025f, 0.025f, 0.14f, 255, 255, 255);
                m.translate(0.0f, -0.015f, 0.135f);
            }
            hdBox(m, pr, tex, 15728880, -0.07f, -0.035f, 0.0f, 0.07f, 0.035f, 0.10f, p[3], p[4], p[5]);
            hdBox(m, pr, tex, 15728880, -0.04f, -0.025f, 0.10f, 0.04f, 0.025f, 0.16f, p[6], p[7], p[8]);
            m.pop();
        } else if (style.startsWith("AURA_")) {
            m.push(); m.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(age * 4.0f));
            hdBox(m, pr, tex, 15728880, -0.45f, -0.02f, -0.45f, 0.45f, 0.02f, -0.41f, 255, 255, 255);
            hdBox(m, pr, tex, 15728880, -0.45f, -0.02f, 0.41f, 0.45f, 0.02f, 0.45f, 255, 255, 255);
            hdBox(m, pr, tex, 15728880, -0.45f, -0.02f, -0.45f, -0.41f, 0.02f, 0.45f, p[3], p[4], p[5]);
            hdBox(m, pr, tex, 15728880, 0.41f, -0.02f, -0.45f, 0.45f, 0.02f, 0.45f, p[3], p[4], p[5]);
            m.pop();
        } else {
            m.push(); m.translate(-0.28f, 0.02f, 0.0f); m.multiply(RotationAxis.POSITIVE_X.rotationDegrees(18.0f));
            hdBox(m, pr, tex, light, -0.03f, -0.03f, -0.45f, 0.03f, 0.03f, 0.55f, 255, 255, 255);
            hdBox(m, pr, tex, light, -0.055f, -0.055f, -0.47f, 0.055f, 0.055f, -0.44f, p[3], p[4], p[5]);
            hdBox(m, pr, tex, 15728880, -0.024f, -0.024f, -0.68f, 0.024f, 0.024f, -0.47f, p[6], p[7], p[8]);
            m.pop();
        }
    }

    public static void renderWing(MatrixStack m, VertexConsumerProvider pr, String style, int light, float age, float flap, boolean left) {
        int[] p = CosmeticPalettes.get(style);
        Identifier tex = getHdTex(style);
        int[] c0 = {p[0], p[1], p[2]}, c1 = {p[3], p[4], p[5]}, c2 = {p[6], p[7], p[8]};
        boolean spikes = "THORN".equals(style) || "PREDATOR".equals(style) || "MECHA".equals(style) || "VOID".equals(style);
        float dir = left ? -1.0f : 1.0f;
        m.push(); m.translate(dir * 0.06f, 0.14f, 0.14f);
        m.multiply(RotationAxis.POSITIVE_Y.rotation(left ? flap : -flap));
        m.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(left ? 10.0f : -10.0f));
        for (int b = 0; b < 7; b++) {
            float t = b / 6.0f, xA = b * 0.075f, xB = xA + 0.095f, yOff = -b * 0.008f;
            hdBox(m, pr, tex, light, left ? -xB : xA, -0.085f + yOff, -0.032f, left ? -xA : xB, 0.055f + yOff, 0.032f,
                (int) MathHelper.lerp(t, c0[0], c1[0]), (int) MathHelper.lerp(t, c0[1], c1[1]), (int) MathHelper.lerp(t, c0[2], c1[2]));
        }
        float[] lens = {1.05f, 1.01f, 0.96f, 0.90f, 0.84f, 0.77f, 0.70f, 0.62f, 0.54f, 0.46f, 0.39f, 0.32f, 0.26f};
        float[] angs = {-22, -14, -6, 2, 10, 18, 26, 34, 42, 50, 58, 66, 74};
        for (int i = 0; i < 13; i++) {
            m.push(); m.translate(dir * (0.48f - i * 0.036f), -0.02f, i % 2 == 0 ? 0.010f : -0.010f);
            m.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(left ? -angs[i] : angs[i]));
            m.multiply(RotationAxis.POSITIVE_Y.rotationDegrees((left ? 1 : -1) * MathHelper.sin(age * 0.20f - i * 0.25f) * 8.0f));
            float len = lens[i];
            for (int s = 0; s < 8; s++) {
                float t = (s + 0.5f) / 8.0f, k = t < 0.55f ? t / 0.55f : (t - 0.55f) / 0.45f;
                int[] a = t < 0.55f ? c0 : c1, b = t < 0.55f ? c1 : c2;
                float pA = len * (s / 8.0f), pB = len * ((s + 1) / 8.0f), hH = 0.056f * (1.0f - (s / 8.0f) * 0.42f), hZ = 0.016f * (1.0f - (s / 8.0f) * 0.38f);
                hdBox(m, pr, tex, s >= 6 ? 15728880 : light, left ? -pB : pA, -hH, -hZ, left ? -pA : pB, hH, hZ,
                    (int) MathHelper.lerp(k, a[0], b[0]), (int) MathHelper.lerp(k, a[1], b[1]), (int) MathHelper.lerp(k, a[2], b[2]));
            }
            if (spikes && i % 2 == 0) {
                float sp = len * 0.48f;
                hdBox(m, pr, tex, 15728880, left ? -sp - 0.025f : sp, 0.052f, -0.006f, left ? -sp : sp + 0.025f, 0.095f, 0.006f, c2[0], c2[1], c2[2]);
            }
            m.pop();
        }
        m.pop();
    }

    public static void drawQuad(MatrixStack matrices, VertexConsumerProvider pr, Identifier tex, int light, float x1, float y1, float x2, float y2, int r, int g, int b, int a) {
        VertexConsumer vc = pr.getBuffer(RenderLayers.entityTranslucent(tex));
        Matrix4f m = matrices.peek().getPositionMatrix();
        vc.vertex(m, x1, y1, 0).color(r, g, b, a).texture(0, 0).overlay(OverlayTexture.DEFAULT_UV).light(light).normal(0, 0, 1);
        vc.vertex(m, x1, y2, 0).color(r, g, b, a).texture(0, 1).overlay(OverlayTexture.DEFAULT_UV).light(light).normal(0, 0, 1);
        vc.vertex(m, x2, y2, 0).color(r, g, b, a).texture(1, 1).overlay(OverlayTexture.DEFAULT_UV).light(light).normal(0, 0, 1);
        vc.vertex(m, x2, y1, 0).color(r, g, b, a).texture(1, 0).overlay(OverlayTexture.DEFAULT_UV).light(light).normal(0, 0, 1);
        vc.vertex(m, x2, y1, 0).color(r, g, b, a).texture(1, 0).overlay(OverlayTexture.DEFAULT_UV).light(light).normal(0, 0, -1);
        vc.vertex(m, x2, y2, 0).color(r, g, b, a).texture(1, 1).overlay(OverlayTexture.DEFAULT_UV).light(light).normal(0, 0, -1);
        vc.vertex(m, x1, y2, 0).color(r, g, b, a).texture(0, 1).overlay(OverlayTexture.DEFAULT_UV).light(light).normal(0, 0, -1);
        vc.vertex(m, x1, y1, 0).color(r, g, b, a).texture(0, 0).overlay(OverlayTexture.DEFAULT_UV).light(light).normal(0, 0, -1);
    }

    public static void box(MatrixStack matrices, VertexConsumerProvider pr, int light, float x1, float y1, float z1, float x2, float y2, float z2, int r, int g, int b) {
        hdBox(matrices, pr, getHdTex("VALKYRIE"), light, x1, y1, z1, x2, y2, z2, r, g, b);
    }

    public static void hdBox(MatrixStack matrices, VertexConsumerProvider pr, Identifier tex, int light, float x1, float y1, float z1, float x2, float y2, float z2, int r, int g, int b) {
        VertexConsumer vc = pr.getBuffer(RenderLayers.entityTranslucent(tex));
        Matrix4f m = matrices.peek().getPositionMatrix();
        quad(vc, m, x1, y1, z2, x2, y1, z2, x2, y2, z2, x1, y2, z2, (int) (r * 0.96f), (int) (g * 0.96f), (int) (b * 0.96f), 255, light);
        quad(vc, m, x2, y1, z1, x1, y1, z1, x1, y2, z1, x2, y2, z1, (int) (r * 0.96f), (int) (g * 0.96f), (int) (b * 0.96f), 255, light);
        quad(vc, m, x1, y1, z1, x1, y1, z2, x1, y2, z2, x1, y2, z1, (int) (r * 0.85f), (int) (g * 0.85f), (int) (b * 0.85f), 255, light);
        quad(vc, m, x2, y1, z2, x2, y1, z1, x2, y2, z1, x2, y2, z2, (int) (r * 0.85f), (int) (g * 0.85f), (int) (b * 0.85f), 255, light);
        quad(vc, m, x1, y1, z1, x2, y1, z1, x2, y1, z2, x1, y1, z2, r, g, b, 255, light);
        quad(vc, m, x1, y2, z2, x2, y2, z2, x2, y2, z1, x1, y2, z1, (int) (r * 0.72f), (int) (g * 0.72f), (int) (b * 0.72f), 255, light);
    }

    private static void quad(VertexConsumer vc, Matrix4f m, float x1, float y1, float z1, float x2, float y2, float z2, float x3, float y3, float z3, float x4, float y4, float z4, int r, int g, int b, int a, int light) {
        vc.vertex(m, x1, y1, z1).color(r, g, b, a).texture(0, 0).overlay(OverlayTexture.DEFAULT_UV).light(light).normal(0, 1, 0);
        vc.vertex(m, x2, y2, z2).color(r, g, b, a).texture(1, 0).overlay(OverlayTexture.DEFAULT_UV).light(light).normal(0, 1, 0);
        vc.vertex(m, x3, y3, z3).color(r, g, b, a).texture(1, 1).overlay(OverlayTexture.DEFAULT_UV).light(light).normal(0, 1, 0);
        vc.vertex(m, x4, y4, z4).color(r, g, b, a).texture(0, 1).overlay(OverlayTexture.DEFAULT_UV).light(light).normal(0, 1, 0);
    }
}
