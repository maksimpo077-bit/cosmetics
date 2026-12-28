package ru.mycosmetics;

import net.minecraft.client.render.*;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.*;
import org.joml.Matrix4f;

public class PetModels {
    private static Identifier getPetHdTexture(String style) {
        return HighResAtlasManager.getAtlasFor(style);
    }

    public static void render(MatrixStack m, VertexConsumerProvider pr, String style, int light, float age, float walkSpeed) {
        int[] p = CosmeticPalettes.get(style);
        Identifier tex = getPetHdTexture(style);
        int full = 15728880;
        m.push();
        m.scale(1.65f, 1.65f, 1.65f);

        float hover = MathHelper.sin(age * 0.14f) * 0.035f;
        float bob = walkSpeed > 0.05f ? Math.abs(MathHelper.sin(age * 0.45f)) * 0.03f : hover;
        float headNod = MathHelper.sin(age * 0.12f) * 5.0f;
        float headTurn = MathHelper.cos(age * 0.08f) * 8.0f;
        float leg = walkSpeed > 0.05f ? MathHelper.sin(age * 0.45f) * 0.05f : 0.0f;
        float wag = MathHelper.sin(age * 0.22f) * 22.0f;

        m.translate(0.0f, -bob, 0.0f);

        if ("MINION".equals(style)) {
            hdBox(m, pr, tex, light, -0.12f, -0.19f, -0.10f, 0.12f, 0.09f, 0.10f, p[0], p[1], p[2]);
            hdBox(m, pr, tex, light, -0.125f, 0.05f, -0.105f, 0.125f, 0.22f, 0.105f, p[3], p[4], p[5]);
            hdBox(m, pr, tex, light, -0.075f, -0.02f, -0.112f, 0.075f, 0.06f, -0.10f, p[3], p[4], p[5]);
            hdBox(m, pr, tex, light, -0.13f, -0.10f, -0.108f, 0.13f, -0.05f, 0.108f, 25, 25, 30);
            hdBox(m, pr, tex, full, -0.06f, -0.13f, -0.126f, 0.06f, -0.02f, -0.10f, p[6], p[7], p[8]);
            hdBox(m, pr, tex, full, -0.042f, -0.112f, -0.132f, 0.042f, -0.038f, -0.12f, 255, 255, 255);
            hdBox(m, pr, tex, light, -0.016f, -0.09f, -0.136f, 0.016f, -0.06f, -0.128f, 25, 20, 20);
            hdBox(m, pr, tex, light, -0.16f, 0.02f, -0.03f - leg, -0.12f, 0.15f, 0.03f - leg, p[0], p[1], p[2]);
            hdBox(m, pr, tex, light, 0.12f, 0.02f, -0.03f + leg, 0.16f, 0.15f, 0.03f + leg, p[0], p[1], p[2]);
            hdBox(m, pr, tex, light, -0.08f, 0.22f, -0.04f + leg, -0.02f, 0.30f, 0.04f + leg, 25, 25, 30);
            hdBox(m, pr, tex, light, 0.02f, 0.22f, -0.04f - leg, 0.08f, 0.30f, 0.04f - leg, 25, 25, 30);
        } else if ("AMONGUS".equals(style)) {
            hdBox(m, pr, tex, light, -0.13f, -0.18f, -0.10f, 0.13f, 0.16f, 0.10f, p[0], p[1], p[2]);
            hdBox(m, pr, tex, light, -0.10f, -0.21f, -0.08f, 0.10f, -0.18f, 0.08f, p[0], p[1], p[2]);
            hdBox(m, pr, tex, light, -0.10f, -0.12f, 0.10f, 0.10f, 0.12f, 0.18f, p[3], p[4], p[5]);
            hdBox(m, pr, tex, full, -0.09f, -0.12f, -0.128f, 0.09f, -0.01f, -0.095f, p[6], p[7], p[8]);
            hdBox(m, pr, tex, full, -0.07f, -0.10f, -0.132f, 0.02f, -0.07f, -0.122f, 255, 255, 255);
            hdBox(m, pr, tex, light, -0.11f, 0.16f, -0.06f + leg, -0.02f, 0.30f, 0.06f + leg, p[0], p[1], p[2]);
            hdBox(m, pr, tex, light, 0.02f, 0.16f, -0.06f - leg, 0.11f, 0.30f, 0.06f - leg, p[0], p[1], p[2]);
        } else if ("SLIME".equals(style) || "CUBE".equals(style) || "WISP".equals(style)) {
            m.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(age * 2.5f));
            hdBox(m, pr, tex, full, -0.07f, -0.03f, -0.07f, 0.07f, 0.11f, 0.07f, p[6], p[7], p[8]);
            hdBox(m, pr, tex, light, -0.14f, -0.10f, -0.14f, 0.14f, 0.18f, 0.14f, p[0], p[1], p[2]);
            hdBox(m, pr, tex, full, -0.08f, -0.03f, -0.148f, -0.03f, 0.02f, -0.138f, 20, 20, 28);
            hdBox(m, pr, tex, full, 0.03f, -0.03f, -0.148f, 0.08f, 0.02f, -0.138f, 20, 20, 28);
        } else if ("GHOST".equals(style)) {
            hdBox(m, pr, tex, light, -0.11f, -0.16f, -0.11f, 0.11f, 0.12f, 0.11f, p[0], p[1], p[2]);
            hdBox(m, pr, tex, full, -0.07f, -0.08f, -0.118f, -0.025f, -0.02f, -0.108f, p[6], p[7], p[8]);
            hdBox(m, pr, tex, full, 0.025f, -0.08f, -0.118f, 0.07f, -0.02f, -0.108f, p[6], p[7], p[8]);
            for (int t = -1; t <= 1; t++) {
                float off = MathHelper.sin(age * 0.25f + t) * 0.03f;
                hdBox(m, pr, tex, light, t * 0.07f - 0.025f, 0.12f, -0.05f + off, t * 0.07f + 0.025f, 0.22f, 0.05f + off, p[3], p[4], p[5]);
            }
        } else if ("MINI_ROBOT".equals(style) || "MINI_GOLEM".equals(style)) {
            hdBox(m, pr, tex, light, -0.13f, -0.02f, -0.10f, 0.13f, 0.18f, 0.10f, p[0], p[1], p[2]);
            hdBox(m, pr, tex, full, -0.05f, 0.03f, -0.108f, 0.05f, 0.11f, -0.095f, p[6], p[7], p[8]);
            hdBox(m, pr, tex, light, -0.09f, -0.16f, -0.09f, 0.09f, -0.02f, 0.09f, p[3], p[4], p[5]);
            hdBox(m, pr, tex, full, -0.07f, -0.11f, -0.098f, 0.07f, -0.07f, -0.088f, p[6], p[7], p[8]);
            hdBox(m, pr, tex, full, -0.01f, -0.24f, -0.01f, 0.01f, -0.16f, 0.01f, p[6], p[7], p[8]);
            hdBox(m, pr, tex, light, -0.18f, 0.00f, -0.04f - leg, -0.13f, 0.16f, 0.04f - leg, p[3], p[4], p[5]);
            hdBox(m, pr, tex, light, 0.13f, 0.00f, -0.04f + leg, 0.18f, 0.16f, 0.04f + leg, p[3], p[4], p[5]);
            hdBox(m, pr, tex, light, -0.09f, 0.18f, -0.04f + leg, -0.03f, 0.29f, 0.04f + leg, p[3], p[4], p[5]);
            hdBox(m, pr, tex, light, 0.03f, 0.18f, -0.04f - leg, 0.09f, 0.29f, 0.04f - leg, p[3], p[4], p[5]);
        } else if ("STAR_PET".equals(style)) {
            m.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(MathHelper.sin(age * 0.1f) * 12.0f));
            hdBox(m, pr, tex, full, -0.06f, -0.18f, -0.04f, 0.06f, 0.16f, 0.04f, p[0], p[1], p[2]);
            hdBox(m, pr, tex, full, -0.18f, -0.06f, -0.04f, 0.18f, 0.05f, 0.04f, p[3], p[4], p[5]);
            hdBox(m, pr, tex, full, -0.13f, 0.05f, -0.035f, -0.03f, 0.19f, 0.035f, p[6], p[7], p[8]);
            hdBox(m, pr, tex, full, 0.03f, 0.05f, -0.035f, 0.13f, 0.19f, 0.035f, p[6], p[7], p[8]);
            hdBox(m, pr, tex, light, -0.045f, -0.04f, -0.046f, -0.02f, 0.01f, -0.038f, 20, 20, 28);
            hdBox(m, pr, tex, light, 0.02f, -0.04f, -0.046f, 0.045f, 0.01f, -0.038f, 20, 20, 28);
        } else if ("AXOLOTL_PET".equals(style)) {
            hdBox(m, pr, tex, light, -0.085f, 0.08f, -0.14f, 0.085f, 0.19f, 0.14f, p[0], p[1], p[2]);
            hdBox(m, pr, tex, light, -0.015f, 0.04f, -0.10f, 0.015f, 0.08f, 0.14f, p[3], p[4], p[5]);
            m.push(); m.translate(0.0f, 0.02f, -0.13f);
            m.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(headTurn));
            hdBox(m, pr, tex, light, -0.10f, -0.08f, -0.08f, 0.10f, 0.07f, 0.07f, p[0], p[1], p[2]);
            for (float gy : new float[]{-0.06f, -0.01f, 0.04f}) {
                hdBox(m, pr, tex, full, -0.18f, gy, -0.01f, -0.10f, gy + 0.025f, 0.02f, p[3], p[4], p[5]);
                hdBox(m, pr, tex, full, 0.10f, gy, -0.01f, 0.18f, gy + 0.025f, 0.02f, p[3], p[4], p[5]);
            }
            hdBox(m, pr, tex, full, -0.07f, -0.04f, -0.086f, -0.03f, 0.00f, -0.075f, 20, 20, 30);
            hdBox(m, pr, tex, full, 0.03f, -0.04f, -0.086f, 0.07f, 0.00f, -0.075f, 20, 20, 30);
            m.pop();
            m.push(); m.translate(0.0f, 0.10f, 0.14f); m.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(wag));
            hdBox(m, pr, tex, light, -0.025f, -0.04f, 0.0f, 0.025f, 0.06f, 0.18f, p[3], p[4], p[5]);
            m.pop();
            hdBox(m, pr, tex, light, -0.075f, 0.19f, -0.10f + leg, -0.025f, 0.29f, -0.05f + leg, p[0], p[1], p[2]);
            hdBox(m, pr, tex, light, 0.025f, 0.19f, -0.10f - leg, 0.075f, 0.29f, -0.05f - leg, p[0], p[1], p[2]);
            hdBox(m, pr, tex, light, -0.075f, 0.19f, 0.05f - leg, -0.025f, 0.29f, 0.10f - leg, p[0], p[1], p[2]);
            hdBox(m, pr, tex, light, 0.025f, 0.19f, 0.05f + leg, 0.075f, 0.29f, 0.10f + leg, p[0], p[1], p[2]);
        } else if ("OWL_PET".equals(style)) {
            hdBox(m, pr, tex, light, -0.10f, -0.08f, -0.10f, 0.10f, 0.19f, 0.10f, p[0], p[1], p[2]);
            hdBox(m, pr, tex, light, -0.08f, 0.02f, -0.106f, 0.08f, 0.17f, -0.095f, p[3], p[4], p[5]);
            hdBox(m, pr, tex, light, -0.10f, -0.14f, -0.08f, -0.05f, -0.08f, -0.03f, p[0], p[1], p[2]);
            hdBox(m, pr, tex, light, 0.05f, -0.14f, -0.08f, 0.10f, -0.08f, -0.03f, p[0], p[1], p[2]);
            hdBox(m, pr, tex, full, -0.075f, -0.04f, -0.112f, -0.02f, 0.015f, -0.10f, p[6], p[7], p[8]);
            hdBox(m, pr, tex, full, 0.02f, -0.04f, -0.112f, 0.075f, 0.015f, -0.10f, p[6], p[7], p[8]);
            hdBox(m, pr, tex, light, -0.02f, 0.01f, -0.125f, 0.02f, 0.05f, -0.10f, 245, 165, 35);
            float wf = MathHelper.sin(age * 0.35f) * 18.0f;
            m.push(); m.translate(-0.10f, 0.02f, 0.0f); m.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(wf));
            hdBox(m, pr, tex, light, -0.03f, 0.0f, -0.07f, 0.0f, 0.14f, 0.07f, p[3], p[4], p[5]); m.pop();
            m.push(); m.translate(0.10f, 0.02f, 0.0f); m.multiply(RotationAxis.POSITIVE_
