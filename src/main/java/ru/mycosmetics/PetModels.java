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
                float edge = 1.0f - 0.25f * (Math.abs(u - 0.5f) + Math.abs(v - 0.5f));
                float fur = 0.92f + 0.08f * MathHelper.sin(u * 64.0f) * MathHelper.cos(v * 64.0f);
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

        float idleHover = MathHelper.sin(age * 0.14f) * 0.025f;
        float headNod = MathHelper.sin(age * 0.11f) * 5.5f;
        float headTurn = MathHelper.cos(age * 0.08f) * 8.0f;
        float runCycle = walkSpeed > 0.03f ? age * 0.65f : age * 0.12f;
        float legAmp = walkSpeed > 0.03f ? 0.065f : 0.012f;
        float leg = MathHelper.sin(runCycle) * legAmp;
        float wag = MathHelper.sin(age * (walkSpeed > 0.03f ? 0.42f : 0.18f)) * 22.0f;

        m.translate(0.0f, idleHover, 0.0f);

        if ("MINION".equals(style)) {
            hdBox(m, pr, tex, light, -0.12f, -0.19f, -0.10f, 0.12f, 0.09f, 0.10f, 255, 255, 255);
            hdBox(m, pr, tex, light, -0.125f, 0.05f, -0.105f, 0.125f, 0.22f, 0.105f, p[3], p[4], p[5]);
            hdBox(m, pr, tex, light, -0.075f, -0.02f, -0.112f, 0.075f, 0.06f, -0.10f, p[3], p[4], p[5]);
            hdBox(m, pr, tex, light, -0.045f, 0.00f, -0.116f, 0.045f, 0.045f, -0.110f, 35, 65, 140);
            hdBox(m, pr, tex, light, -0.13f, -0.10f, -0.108f, 0.13f, -0.05f, 0.108f, 25, 25, 30);
            hdBox(m, pr, tex, 15728880, -0.062f, -0.132f, -0.128f, 0.062f, -0.018f, -0.10f, p[6], p[7], p[8]);
            hdBox(m, pr, tex, 15728880, -0.044f, -0.114f, -0.134f, 0.044f, -0.036f, -0.12f, 255, 255, 255);
            hdBox(m, pr, tex, light, -0.018f, -0.092f, -0.138f, 0.018f, -0.058f, -0.128f, 65, 40, 20);
            hdBox(m, pr, tex, light, -0.008f, -0.082f, -0.140f, 0.008f, -0.068f, -0.134f, 15, 15, 20);
            hdBox(m, pr, tex, light, -0.03f, -0.25f, -0.01f, -0.015f, -0.19f, 0.01f, 25, 25, 30);
            hdBox(m, pr, tex, light, 0.015f, -0.25f, -0.01f, 0.03f, -0.19f, 0.01f, 25, 25, 30);
            m.push(); m.translate(-0.14f, 0.03f, 0.0f); m.multiply(RotationAxis.POSITIVE_X.rotationDegrees(-leg * 450f));
            hdBox(m, pr, tex, light, -0.02f, 0.0f, -0.025f, 0.02f, 0.13f, 0.025f, 255, 255, 255);
            hdBox(m, pr, tex, light, -0.025f, 0.12f, -0.03f, 0.025f, 0.16f, 0.03f, 25, 25, 30);
            m.pop();
            m.push(); m.translate(0.14f, 0.03f, 0.0f); m.multiply(RotationAxis.POSITIVE_X.rotationDegrees(leg * 450f));
            hdBox(m, pr, tex, light, -0.02f, 0.0f, -0.025f, 0.02f, 0.13f, 0.025f, 255, 255, 255);
            hdBox(m, pr, tex, light, -0.025f, 0.12f, -0.03f, 0.025f, 0.16f, 0.03f, 25, 25, 30);
            m.pop();
            hdBox(m, pr, tex, light, -0.08f, 0.22f, -0.04f + leg, -0.02f, 0.30f, 0.04f + leg, 25, 25, 30);
            hdBox(m, pr, tex, light, 0.02f, 0.22f, -0.04f - leg, 0.08f, 0.30f, 0.04f - leg, 25, 25, 30);
        } else if ("AMONGUS".equals(style)) {
            hdBox(m, pr, tex, light, -0.13f, -0.18f, -0.10f, 0.13f, 0.16f, 0.10f, 255, 255, 255);
            hdBox(m, pr, tex, light, -0.10f, -0.215f, -0.08f, 0.10f, -0.18f, 0.08f, 255, 255, 255);
            hdBox(m, pr, tex, light, -0.10f, -0.12f, 0.10f, 0.10f, 0.12f, 0.185f, 210, 210, 220);
            hdBox(m, pr, tex, 15728880, -0.095f, -0.125f, -0.13f, 0.095f, -0.01f, -0.095f, p[3], p[4], p[5]);
            hdBox(m, pr, tex, 15728880, -0.075f, -0.105f, -0.135f, 0.02f, -0.07f, -0.122f, 255, 255, 255);
            hdBox(m, pr, tex, light, -0.11f, 0.16f, -0.06f + leg, -0.02f, 0.30f, 0.06f + leg, 255, 255, 255);
            hdBox(m, pr, tex, light, 0.02f, 0.16f, -0.06f - leg, 0.11f, 0.30f, 0.06f - leg, 255, 255, 255);
        } else if ("AXOLOTL_PET".equals(style)) {
            hdBox(m, pr, tex, light, -0.085f, 0.08f, -0.14f, 0.085f, 0.19f, 0.14f, 255, 255, 255);
            hdBox(m, pr, tex, 15728880, -0.015f, 0.04f, -0.12f, 0.015f, 0.08f, 0.14f, p[3], p[4], p[5]);
            m.push(); m.translate(0.0f, 0.02f, -0.13f);
            m.multiply(RotationAxis.POSITIVE_X.rotationDegrees(headNod));
            m.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(headTurn));
            hdBox(m, pr, tex, light, -0.105f, -0.08f, -0.09f, 0.105f, 0.07f, 0.07f, 255, 255, 255);
            for (float gy : new float[]{-0.06f, -0.01f, 0.04f}) {
                hdBox(m, pr, tex, 15728880, -0.18f, gy, -0.02f, -0.105f, gy + 0.024f, 0.01f, p[3], p[4], p[5]);
                hdBox(m, pr, tex, 15728880, 0.105f, gy, -0.02f, 0.18f, gy + 0.024f, 0.01f, p[3], p[4], p[5]);
            }
            hdBox(m, pr, tex, 15728880, -0.075f, -0.03f, -0.096f, -0.032f, 0.015f, -0.085f, 20, 20, 30);
            hdBox(m, pr, tex, 15728880, 0.032f, -0.03f, -0.096f, 0.075f, 0.015f, -0.085f, 20, 20, 30);
            hdBox(m, pr, tex, 15728880, -0.068f, -0.024f, -0.099f, -0.050f, -0.006f, -0.092f, 255, 255, 255);
            hdBox(m, pr, tex, 15728880, 0.050f, -0.024f, -0.099f, 0.068f, -0.006f, -0.092f, 255, 255, 255);
            hdBox(m, pr, tex, 15728880, -0.03f, 0.03f, -0.094f, 0.03f, 0.045f, -0.088f, 180, 60, 90);
            m.pop();
            m.push(); m.translate(0.0f, 0.11f, 0.14f); m.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(wag));
            hdBox(m, pr, tex, light, -0.025f, -0.045f, 0.0f, 0.025f, 0.065f, 0.14f, p[3], p[4], p[5]);
            m.translate(0.0f, 0.0f, 0.13f); m.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(wag * 0.8f));
            hdBox(m, pr, tex, 15728880, -0.015f, -0.035f, 0.0f, 0.015f, 0.055f, 0.12f, p[6], p[7], p[8]);
            m.pop();
            hdBox(m, pr, tex, light, -0.075f, 0.19f, -0.10f + leg, -0.025f, 0.29f, -0.05f + leg, 255, 255, 255);
            hdBox(m, pr, tex, light, 0.025f, 0.19f, -0.10f - leg, 0.075f, 0.29f, -0.05f - leg, 255, 255, 255);
            hdBox(m, pr, tex, light, -0.075f, 0.19f, 0.05f - leg, -0.025f, 0.29f, 0.10f - leg, 255, 255, 255);
            hdBox(m, pr, tex, light, 0.025f, 0.19f, 0.05f + leg, 0.075f, 0.29f, 0.10f + leg, 255, 255, 255);
        } else if ("OWL_PET".equals(style)) {
            hdBox(m, pr, tex, light, -0.105f, -0.08f, -0.105f, 0.105f, 0.20f, 0.105f, 255, 255, 255);
            hdBox(m, pr, tex, light, -0.08f, 0.02f, -0.112f, 0.08f, 0.18f, -0.095f, p[3], p[4], p[5]);
            hdBox(m, pr, tex, light, -0.105f, -0.15f, -0.08f, -0.045f, -0.08f, -0.03f, 255, 255, 255);
            hdBox(m, pr, tex, light, 0.045f, -0.15f, -0.08f, 0.105f, -0.08f, -0.03f, 255, 255, 255);
            hdBox(m, pr, tex, 15728880, -0.082f, -0.05f, -0.116f, -0.018f, 0.018f, -0.10f, p[6], p[7], p[8]);
            hdBox(m, pr, tex, 15728880, 0.018f, -0.05f, -0.116f, 0.082f, 0.018f, -0.10f, p[6], p[7], p[8]);
            hdBox(m, pr, tex, light, -0.062f, -0.03f, -0.120f, -0.038f, -0.004f, -0.112f, 20, 20, 25);
            hdBox(m, pr, tex, light, 0.038f, -0.03f, -0.120f, 0.062f, -0.004f, -0.112f, 20, 20, 25);
            hdBox(m, pr, tex, light, -0.022f, 0.012f, -0.132f, 0.022f, 0.055f, -0.10f, 245, 165, 35);
            float wf = MathHelper.sin(age * 0.35f) * 20.0f;
            m.push(); m.translate(-0.105f, -0.01f, 0.0f); m.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(wf));
            hdBox(m, pr, tex, light, -0.03f, 0.0f, -0.07f, 0.0f, 0.16f, 0.08f, p[3], p[4], p[5]); m.pop();
            m.push(); m.translate(0.105f, -0.01f, 0.0f); m.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(-wf));
            hdBox(m, pr, tex, light, 0.0f, 0.0f, -0.07f, 0.03f, 0.16f, 0.08f, p[3], p[4], p[5]); m.pop();
            hdBox(m, pr, tex, light, -0.07f, 0.20f, -0.05f + leg, -0.02f, 0.30f, 0.02f + leg, 245, 165, 35);
            hdBox(m, pr, tex, light, 0.02f, 0.20f, -0.05f - leg, 0.07f, 0.30f, 0.02f - leg, 245, 165, 35);
        } else if ("TURTLE_PET".equals(style)) {
            hdBox(m, pr, tex, light, -0.145f, 0.05f, -0.155f, 0.145f, 0.18f, 0.155f, 255, 255, 255);
            hdBox(m, pr, tex, light, -0.115f, 0.015f, -0.125f, 0.115f, 0.05f, 0.125f, p[3], p[4], p[5]);
            hdBox(m, pr, tex, light, -0.155f, 0.16f, -0.165f, 0.155f, 0.21f, 0.165f, p[3], p[4], p[5]);
            m.push(); m.translate(0.0f, 0.14f, -0.16f); m.multiply(RotationAxis.POSITIVE_X.rotationDegrees(headNod));
            hdBox(m, pr, tex, light, -0.058f, -0.045f, -0.095f, 0.058f, 0.045f, 0.0f, p[6], p[7], p[8]);
            hdBox(m, pr, tex, 15728880, -0.048f, -0.025f, -0.10f, -0.022f, 0.005f, -0.09f, 20, 20, 28);
            hdBox(m, pr, tex, 15728880, 0.022f, -0.025f, -0.10f, 0.048f, 0.005f, -0.09f, 20, 20, 28);
            m.pop();
            hdBox(m, pr, tex, light, -0.13f, 0.21f, -0.13f + leg, -0.05f, 0.30f, -0.05f + leg, p[6], p[7], p[8]);
            hdBox(m, pr, tex, light, 0.05f, 0.21f, -0.13f - leg, 0.13f, 0.30f, -0.05f - leg, p[6], p[7], p[8]);
            hdBox(m, pr, tex, light, -0.13f, 0.21f, 0.05f - leg, -0.05f, 0.30f, 0.13f - leg, p[6], p[7], p[8]);
            hdBox(m, pr, tex, light, 0.05f, 0.21f, 0.05f + leg, 0.13f, 0.30f, 0.13f + leg, p[6], p[7], p[8]);
        } else if ("DRAGON".equals(style) || "PHOENIX_PET".equals(style) || "BAT_PET".equals(style) || "MINI_BEE".equals(style)) {
            hdBox(m, pr, tex, light, -0.095f, -0.02f, -0.14f, 0.095f, 0.14f, 0.14f, 255, 255, 255);
            if ("MINI_BEE".equals(style)) {
                hdBox(m, pr, tex, light, -0.098f, -0.01f, -0.06f, 0.098f, 0.13f, -0.01f, 25, 25, 30);
                hdBox(m, pr, tex, light, -0.098f, -0.01f, 0.04f, 0.098f, 0.13f, 0.09f, 25, 25, 30);
            }
            m.push(); m.translate(0.0f, -0.04f, -0.15f);
            m.multiply(RotationAxis.POSITIVE_X.rotationDegrees(headNod));
            m.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(headTurn));
            hdBox(m, pr, tex, light, -0.075f, -0.07f, -0.09f, 0.075f, 0.06f, 0.03f, 255, 255, 255);
            hdBox(m, pr, tex, 15728880, -0.065f, -0.13f, -0.04f, -0.035f, -0.07f, 0.00f, p[6], p[7], p[8]);
            hdBox(m, pr, tex, 15728880, 0.035f, -0.13f, -0.04f, 0.065f, -0.07f, 0.00f, p[6], p[7], p[8]);
            hdBox(m, pr, tex, 15728880, -0.065f, -0.035f, -0.096f, -0.025f, 0.005f, -0.085f, p[6], p[7], p[8]);
            hdBox(m, pr, tex, 15728880, 0.025f, -0.035f, -0.096f, 0.065f, 0.005f, -0.085f, p[6], p[7], p[8]);
            m.pop();
            m.push(); m.translate(0.0f, 0.06f, 0.14f); m.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(wag));
            hdBox(m, pr, tex, light, -0.035f, -0.03f, 0.0f, 0.035f, 0.03f, 0.12f, p[3], p[4], p[5]);
            m.translate(0.0f, 0.0f, 0.11f); m.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(wag * 0.9f));
            hdBox(m, pr, tex, 15728880, -0.02f, -0.02f, 0.0f, 0.02f, 0.02f, 0.11f, p[6], p[7], p[8]);
            m.pop();
            float wf = MathHelper.sin(age * 0.55f) * 34.0f;
            m.push(); m.translate(-0.095f, 0.01f, 0.0f); m.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(wf));
            hdBox(m, pr, tex, 15728880, -0.28f, -0.01f, -0.07f, 0.0f, 0.016f, 0.08f, p[3], p[4], p[5]); m.pop();
            m.push(); m.translate(0.095f, 0.01f, 0.0f); m.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(-wf));
            hdBox(m, pr, tex, 15728880, 0.0f, -0.01f, -0.07f, 0.28f, 0.016f, 0.08f, p[3], p[4], p[5]); m.pop();
        } else if ("UFO".equals(style) || "CYBER_DRONE".equals(style) || "STAR_PET".equals(style) || "CUBE".equals(style) || "WISP".equals(style)) {
            m.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(age * 4.5f));
            hdBox(m, pr, tex, light, -0.20f, 0.02f, -0.20f, 0.20f, 0.08f, 0.20f, 255, 255, 255);
            hdBox(m, pr, tex, 15728880, -0.11f, -0.07f, -0.11f, 0.11f, 0.02f, 0.11f, p[3], p[4], p[5]);
            hdBox(m, pr, tex, 15728880, -0.23f, 0.04f, -0.03f, 0.23f, 0.065f, 0.03f, p[6], p[7], p[8]);
            hdBox(m, pr, tex, 15728880, -0.03f, 0.04f, -0.23f, 0.03f, 0.065f, 0.23f, p[6], p[7], p[8]);
        } else if ("MINI_GOLEM".equals(style) || "MINI_ROBOT".equals(style)) {
            hdBox(m, pr, tex, light, -0.13f, -0.05f, -0.09f, 0.13f, 0.16f, 0.09f, 255, 255, 255);
            hdBox(m, pr, tex, light, -0.08f, -0.18f, -0.08f, 0.08f, -0.05f, 0.08f, 255, 255, 255);
            hdBox(m, pr, tex, 15728880, -0.06f, -0.13f, -0.086f, -0.02f, -0.09f, -0.078f, p[6], p[7], p[8]);
            hdBox(m, pr, tex, 15728880, 0.02f, -0.13f, -0.086f, 0.06f, -0.09f, -0.078f, p[6], p[7], p[8]);
            m.push(); m.translate(-0.155f, -0.03f, 0.0f); m.multiply(RotationAxis.POSITIVE_X.rotationDegrees(-leg * 480f));
            hdBox(m, pr, tex, light, -0.03f, 0.0f, -0.035f, 0.03f, 0.25f, 0.035f, p[3], p[4], p[5]); m.pop();
            m.push(); m.translate(0.155f, -0.03f, 0.0f); m.multiply(RotationAxis.POSITIVE_X.rotationDegrees(leg * 480f));
            hdBox(m, pr, tex, light, -0.03f, 0.0f, -0.035f, 0.03f, 0.25f, 0.035f, p[3], p[4], p[5]); m.pop();
            hdBox(m, pr, tex, light, -0.10f, 0.16f, -0.04f + leg, -0.03f, 0.30f, 0.04f + leg, 255, 255, 255);
            hdBox(m, pr, tex, light, 0.03f, 0.16f, -0.04f - leg, 0.10f, 0.30f, 0.04f - leg, 255, 255, 255);
        } else {
            // Котёнок / Лисёнок с шарнирной головой, ушками, усами, ошейником и пушистым хвостом
            hdBox(m, pr, tex, light, -0.095f, 0.06f, -0.135f, 0.095f, 0.20f, 0.135f, 255, 255, 255);
            hdBox(m, pr, tex, light, -0.082f, 0.14f, -0.14f, 0.082f, 0.205f, 0.115f, p[3], p[4], p[5]);
            hdBox(m, pr, tex, light, -0.10f, 0.05f, -0.142f, 0.10f, 0.076f, 0.142f, p[6], p[7], p[8]);
            hdBox(m, pr, tex, 15728880, -0.022f, 0.072f, -0.155f, 0.022f, 0.105f, -0.138f, 255, 215, 60);

            m.push();
            m.translate(0.0f, 0.01f, -0.12f);
            m.multiply(RotationAxis.POSITIVE_X.rotationDegrees(headNod));
            m.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(headTurn));
            hdBox(m, pr, tex, light, -0.105f, -0.10f, -0.09f, 0.105f, 0.065f, 0.08f, 255, 255, 255);
            hdBox(m, pr, tex, light, -0.055f, -0.01f, -0.132f, 0.055f, 0.06f, -0.08f, p[3], p[4], p[5]);
            hdBox(m, pr, tex, light, -0.022f, -0.005f, -0.140f, 0.022f, 0.022f, -0.130f, 35, 30, 35);
            hdBox(m, pr, tex, light, -0.135f, 0.015f, -0.11f, -0.055f, 0.025f, -0.102f, 240, 240, 245);
            hdBox(m, pr, tex, light, 0.055f, 0.015f, -0.11f, 0.135f, 0.025f, -0.102f, 240, 240, 245);
            hdBox(m, pr, tex, light, -0.095f, -0.185f, -0.03f, -0.035f, -0.10f, 0.03f, 255, 255, 255);
            hdBox(m, pr, tex, light, 0.035f, -0.185f, -0.03f, 0.095f, -0.10f, 0.03f, 255, 255, 255);
            hdBox(m, pr, tex, light, -0.080f, -0.165f, -0.036f, -0.048f, -0.10f, -0.025f, p[3], p[4], p[5]);
            hdBox(m, pr, tex, light, 0.048f, -0.165f, -0.036f, 0.080f, -0.10f, -0.025f, p[3], p[4], p[5]);
            hdBox(m, pr, tex, 15728880, -0.075f, -0.05f, -0.098f, -0.026f, 0.002f, -0.085f, p[6], p[7], p[8]);
            hdBox(m, pr, tex, 15728880, 0.026f, -0.05f, -0.098f, 0.075f, 0.002f, -0.085f, p[6], p[7], p[8]);
            hdBox(m, pr, tex, 15728880, -0.068f, -0.044f, -0.102f, -0.046f, -0.022f, -0.095f, 255, 255, 255);
            hdBox(m, pr, tex, 15728880, 0.046f, -0.044f, -0.102f, 0.068f, -0.022f, -0.095f, 255, 255, 255);
            m.pop();

            m.push(); m.translate(0.0f, 0.08f, 0.135f); m.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(wag));
            hdBox(m, pr, tex, light, -0.032f, -0.032f, 0.0f, 0.032f, 0.032f, 0.10f, 255, 255, 255);
            m.translate(0.0f, -0.02f, 0.09f); m.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(wag * 0.7f));
            hdBox(m, pr, tex, light, -0.038f, -0.055f, 0.0f, 0.038f, 0.02f, 0.10f, p[3], p[4], p[5]);
            m.pop();

            hdBox(m, pr, tex, light, -0.082f, 0.20f, -0.115f + leg, -0.026f, 0.30f, -0.055f + leg, 255, 255, 255);
            hdBox(m, pr, tex, light, 0.026f, 0.20f, -0.115f - leg, 0.082f, 0.30f, -0.055f - leg, 255, 255, 255);
            hdBox(m, pr, tex, light, -0.082f, 0.20f, 0.055f - leg, -0.026f, 0.30f, 0.115f - leg, 255, 255, 255);
            hdBox(m, pr, tex, light, 0.026f, 0.20f, 0.055f + leg, 0.082f, 0.30f, 0.115f + leg, 255, 255, 255);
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
