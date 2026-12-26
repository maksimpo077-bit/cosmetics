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

public class PetModels {
    private static final Map<String, Identifier> HD_TEXTURES = new HashMap<>();

    private static Identifier getPetHdTexture(String style) {
        if (HD_TEXTURES.containsKey(style)) return HD_TEXTURES.get(style);
        int S = 512;
        NativeImage img = new NativeImage(S, S, true);
        int[] p = CosmeticPalettes.get(style);
        for (int x = 0; x < S; x++) {
            float u = x / (float) S;
            for (int y = 0; y < S; y++) {
                float v = y / (float) S;
                float edge = 1.0f - 0.22f * (Math.abs(u - 0.5f) * 2.0f + Math.abs(v - 0.5f) * 2.0f) * 0.5f;
                float fur = 0.93f + 0.07f * MathHelper.sin(u * 56.0f) * MathHelper.cos(v * 56.0f);
                int r = (int) MathHelper.clamp(MathHelper.lerp(v * 0.5f, p[0], p[3]) * edge * fur, 0, 255);
                int g = (int) MathHelper.clamp(MathHelper.lerp(v * 0.5f, p[1], p[4]) * edge * fur, 0, 255);
                int b = (int) MathHelper.clamp(MathHelper.lerp(v * 0.5f, p[2], p[5]) * edge * fur, 0, 255);
                img.setColorArgb(x, y, (0xFF << 24) | (r << 16) | (g << 8) | b);
            }
        }
        Identifier id = Identifier.of("mycosmetics", "pet_hd_" + style.toLowerCase());
        MinecraftClient.getInstance().getTextureManager().registerTexture(id, new NativeImageBackedTexture(id::toString, img));
        HD_TEXTURES.put(style, id);
        return id;
    }

    public static void render(MatrixStack m, VertexConsumerProvider pr, String style, int light, float age, float walkSpeed) {
        int[] p = CosmeticPalettes.get(style);
        Identifier tex = getPetHdTexture(style);
        m.push();
        m.scale(1.65f, 1.65f, 1.65f);

        float hover = MathHelper.sin(age * 0.14f) * 0.035f;
        float bob = walkSpeed > 0.05f ? Math.abs(MathHelper.sin(age * 0.45f)) * 0.035f : hover;
        float headNod = MathHelper.sin(age * 0.12f) * 5.0f;
        float headTurn = MathHelper.cos(age * 0.08f) * 9.0f;
        float leg = walkSpeed > 0.05f ? MathHelper.sin(age * 0.45f) * 0.055f : 0.0f;
        float wag = MathHelper.sin(age * 0.22f) * 24.0f;

        m.translate(0.0f, -bob, 0.0f);

        if ("MINION".equals(style)) {
            hdBox(m, pr, tex, light, -0.12f, -0.19f, -0.10f, 0.12f, 0.09f, 0.10f, 255, 255, 255);
            hdBox(m, pr, tex, light, -0.125f, 0.05f, -0.105f, 0.125f, 0.22f, 0.105f, p[3], p[4], p[5]);
            hdBox(m, pr, tex, light, -0.075f, -0.02f, -0.112f, 0.075f, 0.06f, -0.10f, p[3], p[4], p[5]);
            hdBox(m, pr, tex, light, -0.13f, -0.10f, -0.108f, 0.13f, -0.05f, 0.108f, 25, 25, 30);
            hdBox(m, pr, tex, 15728880, -0.06f, -0.13f, -0.126f, 0.06f, -0.02f, -0.10f, p[6], p[7], p[8]);
            hdBox(m, pr, tex, 15728880, -0.042f, -0.112f, -0.132f, 0.042f, -0.038f, -0.12f, 255, 255, 255);
            hdBox(m, pr, tex, light, -0.016f, -0.09f, -0.136f, 0.016f, -0.06f, -0.128f, 25, 20, 20);
            hdBox(m, pr, tex, light, -0.03f, -0.25f, -0.01f, -0.015f, -0.19f, 0.01f, 25, 25, 30);
            hdBox(m, pr, tex, light, 0.015f, -0.25f, -0.01f, 0.03f, -0.19f, 0.01f, 25, 25, 30);
            hdBox(m, pr, tex, light, -0.16f, 0.02f, -0.03f - leg, -0.12f, 0.15f, 0.03f - leg, 255, 255, 255);
            hdBox(m, pr, tex, light, 0.12f, 0.02f, -0.03f + leg, 0.16f, 0.15f, 0.03f + leg, 255, 255, 255);
            hdBox(m, pr, tex, light, -0.08f, 0.22f, -0.04f + leg, -0.02f, 0.30f, 0.04f + leg, 25, 25, 30);
            hdBox(m, pr, tex, light, 0.02f, 0.22f, -0.04f - leg, 0.08f, 0.30f, 0.04f - leg, 25, 25, 30);
        } else if ("AMONGUS".equals(style)) {
            hdBox(m, pr, tex, light, -0.13f, -0.18f, -0.10f, 0.13f, 0.16f, 0.10f, 255, 255, 255);
            hdBox(m, pr, tex, light, -0.10f, -0.21f, -0.08f, 0.10f, -0.18f, 0.08f, 255, 255, 255);
            hdBox(m, pr, tex, light, -0.10f, -0.12f, 0.10f, 0.10f, 0.12f, 0.18f, 210, 210, 220);
            hdBox(m, pr, tex, 15728880, -0.09f, -0.12f, -0.128f, 0.09f, -0.01f, -0.095f, p[3], p[4], p[5]);
            hdBox(m, pr, tex, 15728880, -0.07f, -0.10f, -0.132f, 0.02f, -0.07f, -0.122f, 255, 255, 255);
            hdBox(m, pr, tex, light, -0.11f, 0.16f, -0.06f + leg, -0.02f, 0.30f, 0.06f + leg, 255, 255, 255);
            hdBox(m, pr, tex, light, 0.02f, 0.16f, -0.06f - leg, 0.11f, 0.30f, 0.06f - leg, 255, 255, 255);
        } else if ("MINI_ROBOT".equals(style) || "MINI_GOLEM".equals(style)) {
            // Квадратный робот/голем с антенной, массивными плечами и светящимся визором
            hdBox(m, pr, tex, light, -0.13f, -0.02f, -0.10f, 0.13f, 0.18f, 0.10f, 255, 255, 255);
            hdBox(m, pr, tex, 15728880, -0.05f, 0.03f, -0.11f, 0.05f, 0.11f, -0.095f, p[6], p[7], p[8]);
            hdBox(m, pr, tex, light, -0.10f, -0.18f, -0.09f, 0.10f, -0.03f, 0.09f, p[3], p[4], p[5]);
            hdBox(m, pr, tex, 15728880, -0.07f, -0.13f, -0.10f, 0.07f, -0.08f, -0.085f, p[6], p[7], p[8]);
            hdBox(m, pr, tex, light, -0.01f, -0.26f, -0.01f, 0.01f, -0.18f, 0.01f, 90, 95, 110);
            hdBox(m, pr, tex, 15728880, -0.025f, -0.29f, -0.025f, 0.025f, -0.26f, 0.025f, p[6], p[7], p[8]);
            hdBox(m, pr, tex, light, -0.19f, -0.02f, -0.05f - leg, -0.13f, 0.16f, 0.05f - leg, p[3], p[4], p[5]);
            hdBox(m, pr, tex, light, 0.13f, -0.02f, -0.05f + leg, 0.19f, 0.16f, 0.05f + leg, p[3], p[4], p[5]);
            hdBox(m, pr, tex, light, -0.09f, 0.18f, -0.05f + leg, -0.02f, 0.30f, 0.05f + leg, 60, 65, 75);
            hdBox(m, pr, tex, light, 0.02f, 0.18f, -0.05f - leg, 0.09f, 0.30f, 0.05f - leg, 60, 65, 75);
        } else if ("SLIME".equals(style) || "GHOST".equals(style) || "WISP".equals(style)) {
            // Желейный куб/дух со светящимся ядром внутри и парящими хвостами
            float squish = 1.0f + MathHelper.sin(age * 0.25f) * 0.08f;
            m.push();
            m.scale(squish, 2.0f - squish, squish);
            hdBox(m, pr, tex, 15728880, -0.14f, -0.08f, -0.14f, 0.14f, 0.18f, 0.14f, p[0], p[1], p[2]);
            hdBox(m, pr, tex, 15728880, -0.07f, 0.00f, -0.07f, 0.07f, 0.11f, 0.07f, p[6], p[7], p[8]);
            hdBox(m, pr, tex, 15728880, -0.08f, -0.01f, -0.148f, -0.03f, 0.04f, -0.135f, 20, 20, 30);
            hdBox(m, pr, tex, 15728880, 0.03f, -0.01f, -0.148f, 0.08f, 0.04f, -0.135f, 20, 20, 30);
            m.pop();
        } else if ("CUBE".equals(style) || "STAR_PET".equals(style)) {
            // Магический куб/звезда с двумя вращающимися орбитальными кольцами
            m.push();
            m.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(age * 3.0f));
            m.multiply(RotationAxis.POSITIVE_X.rotationDegrees(25.0f));
            hdBox(m, pr, tex, 15728880, -0.10f, -0.10f, -0.10f, 0.10f, 0.10f, 0.10f, p[0], p[1], p[2]);
            hdBox(m, pr, tex, 15728880, -0.18f, -0.015f, -0.18f, 0.18f, 0.015f, -0.15f, p[6], p[7], p[8]);
            hdBox(m, pr, tex, 15728880, -0.18f, -0.015f, 0.15f, 0.18f, 0.015f, 0.18f, p[6], p[7], p[8]);
            hdBox(m, pr, tex, 15728880, -0.18f, -0.015f, -0.15f, -0.15f, 0.015f, 0.15f, p[3], p[4], p[5]);
            hdBox(m, pr, tex, 15728880, 0.15f, -0.015f, -0.15f, 0.18f, 0.015f, 0.15f, p[3], p[4], p[5]);
            m.pop();
        } else if ("AXOLOTL_PET".equals(style)) {
            hdBox(m, pr, tex, light, -0.085f, 0.08f, -0.14f, 0.085f, 0.19f, 0.14f, 255, 255, 255);
            hdBox(m, pr, tex, light, -0.015f, 0.04f, -0.10f, 0.015f, 0.08f, 0.14f, p[3], p[4], p[5]);
            m.push(); m.translate(0.0f, 0.02f, -0.13f);
            m.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(headTurn));
            hdBox(m, pr, tex, light, -0.10f, -0.08f, -0.08f, 0.10f, 0.07f, 0.07f, 255, 255, 255);
            for (float gy : new float[]{-0.06f, -0.01f, 0.04f}) {
                hdBox(m, pr, tex, 15728880, -0.18f, gy, -0.01f, -0.10f, gy + 0.025f, 0.02f, p[3], p[4], p[5]);
                hdBox(m, pr, tex, 15728880, 0.10f, gy, -0.01f, 0.18f, gy + 0.025f, 0.02f, p[3], p[4], p[5]);
            }
            hdBox(m, pr, tex, 15728880, -0.07f, -0.04f, -0.086f, -0.03f, 0.00f, -0.075f, 20, 20, 30);
            hdBox(m, pr, tex, 15728880, 0.03f, -0.04f, -0.086f, 0.07f, 0.00f, -0.075f, 20, 20, 30);
            hdBox(m, pr, tex, 15728880, -0.065f, -0.035f, -0.089f, -0.048f, -0.018f, -0.082f, 255, 255, 255);
            hdBox(m, pr, tex, 15728880, 0.048f, -0.035f, -0.089f, 0.065f, -0.018f, -0.082f, 255, 255, 255);
            m.pop();
            m.push(); m.translate(0.0f, 0.10f, 0.14f); m.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(wag));
            hdBox(m, pr, tex, light, -0.025f, -0.04f, 0.0f, 0.025f, 0.06f, 0.18f, p[3], p[4], p[5]);
            m.pop();
            hdBox(m, pr, tex, light, -0.075f, 0.19f, -0.10f + leg, -0.025f, 0.29f, -0.05f + leg, 255, 255, 255);
            hdBox(m, pr, tex, light, 0.025f, 0.19f, -0.10f - leg, 0.075f, 0.29f, -0.05f - leg, 255, 255, 255);
            hdBox(m, pr, tex, light, -0.075f, 0.19f, 0.05f - leg, -0.025f, 0.29f, 0.10f - leg, 255, 255, 255);
            hdBox(m, pr, tex, light, 0.025f, 0.19f, 0.05f + leg, 0.075f, 0.29f, 0.10f + leg, 255, 255, 255);
        } else if ("OWL_PET".equals(style)) {
            hdBox(m, pr, tex, light, -0.10f, -0.08f, -0.10f, 0.10f, 0.19f, 0.10f, 255, 255, 255);
            hdBox(m, pr, tex, light, -0.08f, 0.02f, -0.106f, 0.08f, 0.17f, -0.095f, p[3], p[4], p[5]);
            hdBox(m, pr, tex, light, -0.10f, -0.14f, -0.08f, -0.05f, -0.08f, -0.03f, 255, 255, 255);
            hdBox(m, pr, tex, light, 0.05f, -0.14f, -0.08f, 0.10f, -0.08f, -0.03f, 255, 255, 255);
            hdBox(m, pr, tex, 15728880, -0.075f, -0.04f, -0.112f, -0.02f, 0.015f, -0.10f, p[6], p[7], p[8]);
            hdBox(m, pr, tex, 15728880, 0.02f, -0.04f, -0.112f, 0.075f, 0.015f, -0.10f, p[6], p[7], p[8]);
            hdBox(m, pr, tex, light, -0.02f, 0.01f, -0.125f, 0.02f, 0.05f, -0.10f, 245, 165, 35);
            float wf = MathHelper.sin(age * 0.35f) * 18.0f;
            m.push(); m.translate(-0.10f, 0.02f, 0.0f); m.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(wf));
            hdBox(m, pr, tex, light, -0.03f, 0.0f, -0.07f, 0.0f, 0.14f, 0.07f, p[3], p[4], p[5]); m.pop();
            m.push(); m.translate(0.10f, 0.02f, 0.0f); m.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(-wf));
            hdBox(m, pr, tex, light, 0.0f, 0.0f, -0.07f, 0.03f, 0.14f, 0.07f, p[3], p[4], p[5]); m.pop();
            hdBox(m, pr, tex, light, -0.07f, 0.19f, -0.05f + leg, -0.02f, 0.29f, 0.02f + leg, 245, 165, 35);
            hdBox(m, pr, tex, light, 0.02f, 0.19f, -0.05f - leg, 0.07f, 0.29f, 0.02f - leg, 245, 165, 35);
        } else if ("TURTLE_PET".equals(style)) {
            hdBox(m, pr, tex, light, -0.14f, 0.05f, -0.15f, 0.14f, 0.18f, 0.15f, 255, 255, 255);
            hdBox(m, pr, tex, light, -0.11f, 0.02f, -0.12f, 0.11f, 0.05f, 0.12f, 235, 245, 235);
            hdBox(m, pr, tex, light, -0.15f, 0.16f, -0.16f, 0.15f, 0.21f, 0.16f, p[3], p[4], p[5]);
            hdBox(m, pr, tex, light, -0.055f, 0.10f, -0.24f, 0.055f, 0.18f, -0.15f, p[6], p[7], p[8]);
            hdBox(m, pr, tex, 15728880, -0.045f, 0.12f, -0.245f, -0.02f, 0.15f, -0.235f, 20, 20, 28);
            hdBox(m, pr, tex, 15728880, 0.02f, 0.12f, -0.245f, 0.045f, 0.15f, -0.235f, 20, 20, 28);
            hdBox(m, pr, tex, light, -0.12f, 0.21f, -0.12f + leg, -0.05f, 0.30f, -0.05f + leg, p[6], p[7], p[8]);
            hdBox(m, pr, tex, light, 0.05f, 0.21f, -0.12f - leg, 0.12f, 0.30f, -0.05f - leg, p[6], p[7], p[8]);
        } else if ("DRAGON".equals(style) || "PHOENIX_PET".equals(style) || "BAT_PET".equals(style) || "MINI_BEE".equals(style)) {
            hdBox(m, pr, tex, light, -0.09f, -0.02f, -0.13f, 0.09f, 0.13f, 0.13f, 255, 255, 255);
            hdBox(m, pr, tex, light, -0.07f, -0.10f, -0.21f, 0.07f, 0.02f, -0.11f, 255, 255, 255);
            hdBox(m, pr, tex, 15728880, -0.06f, -0.07f, -0.22f, -0.02f, -0.03f, -0.20f, p[6], p[7], p[8]);
            hdBox(m, pr, tex, 15728880, 0.02f, -0.07f, -0.22f, 0.06f, -0.03f, -0.20f, p[6], p[7], p[8]);
            m.push(); m.translate(0.0f, 0.05f, 0.13f); m.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(wag));
            hdBox(m, pr, tex, light, -0.03f, -0.02f, 0.0f, 0.03f, 0.04f, 0.18f, p[3], p[4], p[5]);
            m.pop();
            float wf = MathHelper.sin(age * 0.45f) * 32.0f;
            m.push(); m.translate(-0.09f, 0.02f, 0.0f); m.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(wf));
            hdBox(m, pr, tex, 15728880, -0.26f, -0.01f, -0.06f, 0.0f, 0.015f, 0.07f, p[3], p[4], p[5]); m.pop();
            m.push(); m.translate(0.09f, 0.02f, 0.0f); m.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(-wf));
            hdBox(m, pr, tex, 15728880, 0.0f, -0.01f, -0.06f, 0.26f, 0.015f, 0.07f, p[3], p[4], p[5]); m.pop();
        } else if ("UFO".equals(style) || "CYBER_DRONE".equals(style)) {
            m.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(age * 4.5f));
            hdBox(m, pr, tex, light, -0.20f, 0.02f, -0.20f, 0.20f, 0.08f, 0.20f, 255, 255, 255);
            hdBox(m, pr, tex, 15728880, -0.10f, -0.06f, -0.10f, 0.10f, 0.02f, 0.10f, p[3], p[4], p[5]);
            hdBox(m, pr, tex, 15728880, -0.22f, 0.04f, -0.03f, 0.22f, 0.06f, 0.03f, p[6], p[7], p[8]);
            hdBox(m, pr, tex, 15728880, -0.03f, 0.04f, -0.22f, 0.03f, 0.06f, 0.22f, p[6], p[7], p[8]);
        } else {
            // Котёнок / Лисёнок с подвижной головой, ушками, лапками и пушистым хвостом
            hdBox(m, pr, tex, light, -0.09f, 0.06f, -0.13f, 0.09f, 0.20f, 0.13f, 255, 255, 255);
            hdBox(m, pr, tex, light, -0.08f, 0.14f, -0.135f, 0.08f, 0.205f, 0.11f, p[3], p[4], p[5]);
            hdBox(m, pr, tex, light, -0.095f, 0.05f, -0.138f, 0.095f, 0.075f, 0.138f, p[6], p[7], p[8]);

            m.push(); m.translate(0.0f, -0.01f, -0.12f);
            m.multiply(RotationAxis.POSITIVE_X.rotationDegrees(headNod));
            m.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(headTurn));
            hdBox(m, pr, tex, light, -0.10f, -0.08f, -0.08f, 0.10f, 0.08f, 0.08f, 255, 255, 255);
            hdBox(m, pr, tex, light, -0.05f, 0.01f, -0.12f, 0.05f, 0.075f, -0.07f, p[3], p[4], p[5]);
            hdBox(m, pr, tex, light, -0.02f, 0.015f, -0.128f, 0.02f, 0.04f, -0.118f, 35, 30, 35);
            hdBox(m, pr, tex, light, -0.09f, -0.16f, -0.02f, -0.035f, -0.08f, 0.04f, 255, 255, 255);
            hdBox(m, pr, tex, light, 0.035f, -0.16f, -0.02f, 0.09f, -0.08f, 0.04f, 255, 255, 255);
            hdBox(m, pr, tex, light, -0.075f, -0.14f, -0.025f, -0.045f, -0.08f, -0.015f, p[3], p[4], p[5]);
            hdBox(m, pr, tex, light, 0.045f, -0.14f, -0.025f, 0.075f, -0.08f, -0.015f, p[3], p[4], p[5]);
            hdBox(m, pr, tex, 15728880, -0.07f, -0.03f, -0.088f, -0.025f, 0.02f, -0.075f, p[6], p[7], p[8]);
            hdBox(m, pr, tex, 15728880, 0.025f, -0.03f, -0.088f, 0.07f, 0.02f, -0.075f, p[6], p[7], p[8]);
            hdBox(m, pr, tex, 15728880, -0.065f, -0.025f, -0.092f, -0.045f, -0.005f, -0.085f, 255, 255, 255);
            hdBox(m, pr, tex, 15728880, 0.045f, -0.025f, -0.092f, 0.065f, -0.005f, -0.085f, 255, 255, 255);
            m.pop();

            m.push(); m.translate(0.0f, 0.08f, 0.13f); m.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(wag));
            hdBox(m, pr, tex, light, -0.03f, -0.03f, 0.0f, 0.03f, 0.03f, 0.10f, 255, 255, 255);
            hdBox(m, pr, tex, light, -0.035f, -0.06f, 0.09f, 0.035f, 0.01f, 0.18f, p[3], p[4], p[5]);
            m.pop();

            hdBox(m, pr, tex, light, -0.08f, 0.20f, -0.11f + leg, -0.025f, 0.30f, -0.055f + leg, 255, 255, 255);
            hdBox(m, pr, tex, light, 0.025f, 0.20f, -0.11f - leg, 0.08f, 0.30f, -0.055f - leg, 255, 255, 255);
            hdBox(m, pr, tex, light, -0.08f, 0.20f, 0.055f - leg, -0.025f, 0.30f, 0.11f - leg, 255, 255, 255);
            hdBox(m, pr, tex, light, 0.025f, 0.20f, 0.055f + leg, 0.08f, 0.30f, 0.11f + leg, 255, 255, 255);
        }
        m.pop();
    }

    private static void hdBox(MatrixStack matrices, VertexConsumerProvider pr, Identifier tex, int light, float x1, float y1, float z1, float x2, float y2, float z2, int r, int g, int b) {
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
