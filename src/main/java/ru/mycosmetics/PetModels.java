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
        render(m, pr, style, light, age, walkSpeed, false, 0.0f);
    }

    public static void render(MatrixStack m, VertexConsumerProvider pr, String style, int light, float age, float limbDistance, boolean inAir, float jumpHeight) {
        int[] p = CosmeticPalettes.get(style);
        Identifier tex = getPetHdTexture(style);
        int full = 15728880;
        m.push();
        m.scale(1.65f, 1.65f, 1.65f);

        float hover = MathHelper.sin(age * 0.11f) * 0.025f;
        float bob = Math.abs(MathHelper.sin(age * 0.11f)) * 0.02f;
        float headNod = MathHelper.sin(age * 0.11f) * 4.5f;
        float headTurn = MathHelper.cos(age * 0.08f) * 7.0f;
        float leg = inAir ? 0.055f : MathHelper.sin(age * 0.11f) * 0.035f;
        float wag = MathHelper.sin(age * 0.11f) * 18.0f;

        m.translate(0.0f, -bob - hover, 0.0f);

        if ("TUNG_SAHUR".equals(style)) {
            int woodDark = 92, woodDarkG = 58, woodDarkB = 33;
            int woodMain = 132, woodMainG = 86, woodMainB = 50;
            int woodLight = 166, woodLightG = 114, woodLightB = 72;

            // Основное бревно-туловище с рельефом коры и торцами
            hdBox(m, pr, tex, light, -0.095f, -0.22f, -0.095f, 0.095f, 0.19f, 0.095f, woodMain, woodMainG, woodMainB);
            hdBox(m, pr, tex, light, -0.105f, -0.19f, -0.075f, 0.105f, 0.17f, 0.075f, woodMain, woodMainG, woodMainB);
            hdBox(m, pr, tex, light, -0.075f, -0.19f, -0.105f, 0.075f, 0.17f, 0.105f, woodMain, woodMainG, woodMainB);
            // Светлый срез дерева на макушке
            hdBox(m, pr, tex, light, -0.085f, -0.23f, -0.085f, 0.085f, -0.22f, 0.085f, woodLight, woodLightG, woodLightB);
            hdBox(m, pr, tex, light, -0.055f, -0.233f, -0.055f, 0.055f, -0.228f, 0.055f, woodDark, woodDarkG, woodDarkB);
            // Вертикальные трещины коры
            hdBox(m, pr, tex, light, -0.065f, -0.18f, -0.108f, -0.052f, 0.14f, -0.102f, woodDark, woodDarkG, woodDarkB);
            hdBox(m, pr, tex, light, 0.055f, -0.16f, -0.108f, 0.068f, 0.15f, -0.102f, woodDark, woodDarkG, woodDarkB);

            // Брови, огромные выразительные глаза со зрачками и бликами + нос и рот
            hdBox(m, pr, tex, light, -0.085f, -0.165f, -0.114f, -0.025f, -0.148f, -0.102f, 55, 34, 20);
            hdBox(m, pr, tex, light, 0.025f, -0.165f, -0.114f, 0.085f, -0.148f, -0.102f, 55, 34, 20);
            drawEye(m, pr, tex, -0.052f, -0.115f, -0.106f, 0.028f, 35, 25, 20);
            drawEye(m, pr, tex, 0.052f, -0.115f, -0.106f, 0.028f, 35, 25, 20);

            // Деревянный нос-сучок
            hdBox(m, pr, tex, light, -0.016f, -0.105f, -0.132f, 0.016f, -0.072f, -0.104f, woodLight, woodLightG, woodLightB);
            // Широкий рот с зубами
            hdBox(m, pr, tex, light, -0.055f, -0.058f, -0.112f, 0.055f, -0.025f, -0.103f, 52, 26, 22);
            hdBox(m, pr, tex, full, -0.045f, -0.055f, -0.114f, 0.045f, -0.044f, -0.108f, 245, 242, 235);

            // Левая рука-ветка (покачивается)
            m.push();
            m.translate(-0.105f, -0.03f, 0.0f);
            m.multiply(RotationAxis.POSITIVE_X.rotationDegrees(-leg * 320.0f));
            hdBox(m, pr, tex, light, -0.038f, 0.0f, -0.022f, 0.0f, 0.16f, 0.022f, woodDark, woodDarkG, woodDarkB);
            hdBox(m, pr, tex, light, -0.042f, 0.14f, -0.026f, 0.004f, 0.18f, 0.026f, woodLight, woodLightG, woodLightB);
            m.pop();

            // Правая рука с легендарной деревянной дубинкой (замахивается в такт!)
            float swing = -28.0f + MathHelper.sin(age * 0.11f) * 32.0f;
            m.push();
            m.translate(0.105f, -0.03f, 0.0f);
            m.multiply(RotationAxis.POSITIVE_X.rotationDegrees(swing));
            hdBox(m, pr, tex, light, 0.0f, 0.0f, -0.022f, 0.038f, 0.15f, 0.022f, woodDark, woodDarkG, woodDarkB);
            // Сама дубинка в руке
            m.translate(0.02f, 0.14f, -0.02f);
            m.multiply(RotationAxis.POSITIVE_X.rotationDegrees(-65.0f));
            hdBox(m, pr, tex, light, -0.018f, -0.04f, -0.018f, 0.018f, 0.10f, 0.018f, woodDark, woodDarkG, woodDarkB);
            hdBox(m, pr, tex, light, -0.032f, 0.10f, -0.032f, 0.032f, 0.25f, 0.032f, woodLight, woodLightG, woodLightB);
            hdBox(m, pr, tex, light, -0.026f, 0.25f, -0.026f, 0.026f, 0.28f, 0.026f, woodDark, woodDarkG, woodDarkB);
            m.pop();

            // Ноги и ступни-корни
            hdBox(m, pr, tex, light, -0.068f, 0.19f, -0.025f + leg, -0.022f, 0.29f, 0.025f + leg, woodDark, woodDarkG, woodDarkB);
            hdBox(m, pr, tex, light, 0.022f, 0.19f, -0.025f - leg, 0.068f, 0.29f, 0.025f - leg, woodDark, woodDarkG, woodDarkB);
            hdBox(m, pr, tex, light, -0.075f, 0.28f, -0.055f + leg, -0.015f, 0.31f, 0.035f + leg, woodLight, woodLightG, woodLightB);
            hdBox(m, pr, tex, light, 0.015f, 0.28f, -0.055f - leg, 0.075f, 0.31f, 0.035f - leg, woodLight, woodLightG, woodLightB);

        } else if ("MINION".equals(style)) {
            hdBox(m, pr, tex, light, -0.12f, -0.19f, -0.10f, 0.12f, 0.09f, 0.10f, p[0], p[1], p[2]);
            hdBox(m, pr, tex, light, -0.125f, 0.05f, -0.105f, 0.125f, 0.22f, 0.105f, p[3], p[4], p[5]);
            hdBox(m, pr, tex, light, -0.075f, -0.02f, -0.112f, 0.075f, 0.06f, -0.10f, p[3], p[4], p[5]);
            hdBox(m, pr, tex, light, -0.13f, -0.10f, -0.108f, 0.13f, -0.05f, 0.108f, 25, 25, 30);
            hdBox(m, pr, tex, full, -0.06f, -0.13f, -0.126f, 0.06f, -0.02f, -0.10f, p[6], p[7], p[8]);
            drawEye(m, pr, tex, 0.0f, -0.075f, -0.124f, 0.038f, 110, 65, 30);
            hdBox(m, pr, tex, light, -0.16f, 0.02f, -0.03f - leg, -0.12f, 0.15f, 0.03f - leg, p[0], p[1], p[2]);
            hdBox(m, pr, tex, light, 0.12f, 0.02f, -0.03f + leg, 0.16f, 0.15f, 0.03f + leg, p[0], p[1], p[2]);
            hdBox(m, pr, tex, light, -0.08f, 0.22f, -0.04f + leg, -0.02f, 0.30f, 0.04f + leg, 25, 25, 30);
            hdBox(m, pr, tex, light, 0.02f, 0.22f, -0.04f - leg, 0.08f, 0.30f, 0.04f - leg, 25, 25, 30);

        } else if ("AMONGUS".equals(style)) {
            hdBox(m, pr, tex, light, -0.13f, -0.18f, -0.10f, 0.13f, 0.16f, 0.10f, p[0], p[1], p[2]);
            hdBox(m, pr, tex, light, -0.10f, -0.21f, -0.08f, 0.10f, -0.18f, 0.08f, p[0], p[1], p[2]);
            hdBox(m, pr, tex, light, -0.10f, -0.12f, 0.10f, 0.10f, 0.12f, 0.18f, p[3], p[4], p[5]);
            hdBox(m, pr, tex, full, -0.09f, -0.12f, -0.128f, 0.09f, -0.01f, -0.095f, p[6], p[7], p[8]);
            hdBox(m, pr, tex, full, -0.07f, -0.10f, -0.133f, 0.03f, -0.065f, -0.122f, 255, 255, 255);
            hdBox(m, pr, tex, light, -0.11f, 0.16f, -0.06f + leg, -0.02f, 0.30f, 0.06f + leg, p[0], p[1], p[2]);
            hdBox(m, pr, tex, light, 0.02f, 0.16f, -0.06f - leg, 0.11f, 0.30f, 0.06f - leg, p[0], p[1], p[2]);

        } else if ("SLIME".equals(style) || "CUBE".equals(style) || "WISP".equals(style)) {
            m.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(age * 1.4f));
            hdBox(m, pr, tex, full, -0.07f, -0.03f, -0.07f, 0.07f, 0.11f, 0.07f, p[6], p[7], p[8]);
            hdBox(m, pr, tex, light, -0.14f, -0.10f, -0.14f, 0.14f, 0.18f, 0.14f, p[0], p[1], p[2]);
            drawEye(m, pr, tex, -0.055f, -0.01f, -0.142f, 0.024f, p[6], p[7], p[8]);
            drawEye(m, pr, tex, 0.055f, -0.01f, -0.142f, 0.024f, p[6], p[7], p[8]);

        } else if ("GHOST".equals(style)) {
            hdBox(m, pr, tex, light, -0.11f, -0.16f, -0.11f, 0.11f, 0.12f, 0.11f, p[0], p[1], p[2]);
            drawEye(m, pr, tex, -0.048f, -0.05f, -0.112f, 0.024f, p[6], p[7], p[8]);
            drawEye(m, pr, tex, 0.048f, -0.05f, -0.112f, 0.024f, p[6], p[7], p[8]);
            for (int t = -1; t <= 1; t++) {
                float off = MathHelper.sin(age * 0.11f + t) * 0.025f;
                hdBox(m, pr, tex, light, t * 0.07f - 0.025f, 0.12f, -0.05f + off, t * 0.07f + 0.025f, 0.22f, 0.05f + off, p[3], p[4], p[5]);
            }

        } else if ("MINI_ROBOT".equals(style) || "MINI_GOLEM".equals(style)) {
            hdBox(m, pr, tex, light, -0.13f, -0.02f, -0.10f, 0.13f, 0.18f, 0.10f, p[0], p[1], p[2]);
            hdBox(m, pr, tex, full, -0.05f, 0.03f, -0.108f, 0.05f, 0.11f, -0.095f, p[6], p[7], p[8]);
            hdBox(m, pr, tex, light, -0.09f, -0.16f, -0.09f, 0.09f, -0.02f, 0.09f, p[3], p[4], p[5]);
            drawEye(m, pr, tex, -0.045f, -0.09f, -0.092f, 0.022f, p[6], p[7], p[8]);
            drawEye(m, pr, tex, 0.045f, -0.09f, -0.092f, 0.022f, p[6], p[7], p[8]);
            hdBox(m, pr, tex, full, -0.01f, -0.24f, -0.01f, 0.01f, -0.16f, 0.01f, p[6], p[7], p[8]);
            hdBox(m, pr, tex, light, -0.18f, 0.00f, -0.04f - leg, -0.13f, 0.16f, 0.04f - leg, p[3], p[4], p[5]);
            hdBox(m, pr, tex, light, 0.13f, 0.00f, -0.04f + leg, 0.18f, 0.16f, 0.04f + leg, p[3], p[4], p[5]);
            hdBox(m, pr, tex, light, -0.09f, 0.18f, -0.04f + leg, -0.03f, 0.29f, 0.04f + leg, p[3], p[4], p[5]);
            hdBox(m, pr, tex, light, 0.03f, 0.18f, -0.04f - leg, 0.09f, 0.29f, 0.04f - leg, p[3], p[4], p[5]);

        } else if ("STAR_PET".equals(style)) {
            m.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(MathHelper.sin(age * 0.11f) * 10.0f));
            hdBox(m, pr, tex, full, -0.06f, -0.18f, -0.04f, 0.06f, 0.16f, 0.04f, p[0], p[1], p[2]);
            hdBox(m, pr, tex, full, -0.18f, -0.06f, -0.04f, 0.18f, 0.05f, 0.04f, p[3], p[4], p[5]);
            hdBox(m, pr, tex, full, -0.13f, 0.05f, -0.035f, -0.03f, 0.19f, 0.035f, p[6], p[7], p[8]);
            hdBox(m, pr, tex, full, 0.03f, 0.05f, -0.035f, 0.13f, 0.19f, 0.035f, p[6], p[7], p[8]);
            drawEye(m, pr, tex, -0.035f, -0.015f, -0.042f, 0.018f, 30, 30, 50);
            drawEye(m, pr, tex, 0.035f, -0.015f, -0.042f, 0.018f, 30, 30, 50);

        } else if ("AXOLOTL_PET".equals(style)) {
            hdBox(m, pr, tex, light, -0.085f, 0.08f, -0.14f, 0.085f, 0.19f, 0.14f, p[0], p[1], p[2]);
            hdBox(m, pr, tex, light, -0.015f, 0.04f, -0.10f, 0.015f, 0.08f, 0.14f, p[3], p[4], p[5]);
            m.push();
            m.translate(0.0f, 0.02f, -0.13f);
            m.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(headTurn));
            hdBox(m, pr, tex, light, -0.10f, -0.08f, -0.08f, 0.10f, 0.07f, 0.07f, p[0], p[1], p[2]);
            for (float gy : new float[]{-0.06f, -0.01f, 0.04f}) {
                hdBox(m, pr, tex, full, -0.18f, gy, -0.01f, -0.10f, gy + 0.025f, 0.02f, p[3], p[4], p[5]);
                hdBox(m, pr, tex, full, 0.10f, gy, -0.01f, 0.18f, gy + 0.025f, 0.02f, p[3], p[4], p[5]);
            }
            drawEye(m, pr, tex, -0.052f, -0.015f, -0.082f, 0.022f, 25, 20, 40);
            drawEye(m, pr, tex, 0.052f, -0.015f, -0.082f, 0.022f, 25, 20, 40);
            m.pop();
            m.push();
            m.translate(0.0f, 0.10f, 0.14f);
            m.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(wag));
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
            drawEye(m, pr, tex, -0.048f, -0.015f, -0.102f, 0.026f, p[6], p[7], p[8]);
            drawEye(m, pr, tex, 0.048f, -0.015f, -0.102f, 0.026f, p[6], p[7], p[8]);
            hdBox(m, pr, tex, light, -0.02f, 0.01f, -0.125f, 0.02f, 0.05f, -0.10f, 245, 165, 35);
            float wf = MathHelper.sin(age * 0.11f) * 14.0f;
            m.push();
            m.translate(-0.10f, 0.02f, 0.0f);
            m.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(wf));
            hdBox(m, pr, tex, light, -0.03f, 0.0f, -0.07f, 0.0f, 0.14f, 0.07f, p[3], p[4], p[5]);
            m.pop();
            m.push();
            m.translate(0.10f, 0.02f, 0.0f);
            m.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(-wf));
            hdBox(m, pr, tex, light, 0.0f, 0.0f, -0.07f, 0.03f, 0.14f, 0.07f, p[3], p[4], p[5]);
            m.pop();
            hdBox(m, pr, tex, light, -0.07f, 0.19f, -0.05f + leg, -0.02f, 0.29f, 0.02f + leg, 245, 165, 35);
            hdBox(m, pr, tex, light, 0.02f, 0.19f, -0.05f - leg, 0.07f, 0.29f, 0.02f - leg, 245, 165, 35);

        } else if ("TURTLE_PET".equals(style)) {
            hdBox(m, pr, tex, light, -0.14f, 0.05f, -0.15f, 0.14f, 0.18f, 0.15f, p[0], p[1], p[2]);
            hdBox(m, pr, tex, light, -0.11f, 0.02f, -0.12f, 0.11f, 0.05f, 0.12f, 235, 245, 235);
            hdBox(m, pr, tex, light, -0.15f, 0.16f, -0.16f, 0.15f, 0.21f, 0.16f, p[3], p[4], p[5]);
            hdBox(m, pr, tex, light, -0.055f, 0.10f, -0.24f, 0.055f, 0.18f, -0.15f, p[6], p[7], p[8]);
            drawEye(m, pr, tex, -0.032f, 0.135f, -0.242f, 0.016f, 30, 60, 40);
            drawEye(m, pr, tex, 0.032f, 0.135f, -0.242f, 0.016f, 30, 60, 40);
            hdBox(m, pr, tex, light, -0.12f, 0.21f, -0.12f + leg, -0.05f, 0.30f, -0.05f + leg, p[6], p[7], p[8]);
            hdBox(m, pr, tex, light, 0.05f, 0.21f, -0.12f - leg, 0.12f, 0.30f, -0.05f - leg, p[6], p[7], p[8]);

        } else if ("DRAGON".equals(style) || "PHOENIX_PET".equals(style) || "BAT_PET".equals(style) || "MINI_BEE".equals(style)) {
            hdBox(m, pr, tex, light, -0.09f, -0.02f, -0.13f, 0.09f, 0.13f, 0.13f, p[0], p[1], p[2]);
            hdBox(m, pr, tex, light, -0.07f, -0.10f, -0.21f, 0.07f, 0.02f, -0.11f, p[0], p[1], p[2]);
            drawEye(m, pr, tex, -0.042f, -0.048f, -0.212f, 0.02f, p[6], p[7], p[8]);
            drawEye(m, pr, tex, 0.042f, -0.048f, -0.212f, 0.02f, p[6], p[7], p[8]);
            m.push();
            m.translate(0.0f, 0.05f, 0.13f);
            m.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(wag));
            hdBox(m, pr, tex, light, -0.03f, -0.02f, 0.0f, 0.03f, 0.04f, 0.18f, p[3], p[4], p[5]);
            m.pop();
            float wf = MathHelper.sin(age * 0.11f) * 24.0f;
            m.push();
            m.translate(-0.09f, 0.02f, 0.0f);
            m.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(wf));
            hdBox(m, pr, tex, full, -0.26f, -0.01f, -0.06f, 0.0f, 0.015f, 0.07f, p[3], p[4], p[5]);
            m.pop();
            m.push();
            m.translate(0.09f, 0.02f, 0.0f);
            m.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(-wf));
            hdBox(m, pr, tex, full, 0.0f, -0.01f, -0.06f, 0.26f, 0.015f, 0.07f, p[3], p[4], p[5]);
            m.pop();

        } else if ("UFO".equals(style) || "CYBER_DRONE".equals(style)) {
            m.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(age * 1.8f));
            hdBox(m, pr, tex, light, -0.20f, 0.02f, -0.20f, 0.20f, 0.08f, 0.20f, p[0], p[1], p[2]);
            hdBox(m, pr, tex, full, -0.10f, -0.06f, -0.10f, 0.10f, 0.02f, 0.10f, p[3], p[4], p[5]);
            drawEye(m, pr, tex, -0.045f, -0.02f, -0.102f, 0.018f, p[6], p[7], p[8]);
            drawEye(m, pr, tex, 0.045f, -0.02f, -0.102f, 0.018f, p[6], p[7], p[8]);
            hdBox(m, pr, tex, full, -0.22f, 0.04f, -0.03f, 0.22f, 0.06f, 0.03f, p[6], p[7], p[8]);
            hdBox(m, pr, tex, full, -0.03f, 0.04f, -0.22f, 0.03f, 0.06f, 0.22f, p[6], p[7], p[8]);

        } else {
            // Котёнок, Лисёнок, Звёздочка и остальные зверьки с объёмными глазами
            hdBox(m, pr, tex, light, -0.09f, 0.06f, -0.13f, 0.09f, 0.20f, 0.13f, p[0], p[1], p[2]);
            hdBox(m, pr, tex, light, -0.08f, 0.14f, -0.135f, 0.08f, 0.205f, 0.11f, p[3], p[4], p[5]);
            hdBox(m, pr, tex, light, -0.095f, 0.05f, -0.138f, 0.095f, 0.075f, 0.138f, p[6], p[7], p[8]);

            m.push();
            m.translate(0.0f, -0.01f, -0.12f);
            m.multiply(RotationAxis.POSITIVE_X.rotationDegrees(headNod));
            m.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(headTurn));
            hdBox(m, pr, tex, light, -0.10f, -0.08f, -0.08f, 0.10f, 0.08f, 0.08f, p[0], p[1], p[2]);
            hdBox(m, pr, tex, light, -0.05f, 0.01f, -0.12f, 0.05f, 0.075f, -0.07f, p[3], p[4], p[5]);
            hdBox(m, pr, tex, light, -0.02f, 0.015f, -0.128f, 0.02f, 0.04f, -0.118f, 35, 30, 35);
            hdBox(m, pr, tex, light, -0.09f, -0.16f, -0.02f, -0.035f, -0.08f, 0.04f, p[0], p[1], p[2]);
            hdBox(m, pr, tex, light, 0.035f, -0.16f, -0.02f, 0.09f, -0.08f, 0.04f, p[0], p[1], p[2]);
            hdBox(m, pr, tex, light, -0.075f, -0.14f, -0.025f, -0.045f, -0.08f, -0.015f, p[3], p[4], p[5]);
            hdBox(m, pr, tex, light, 0.045f, -0.14f, -0.025f, 0.075f, -0.08f, -0.015f, p[3], p[4], p[5]);
            drawEye(m, pr, tex, -0.048f, -0.015f, -0.082f, 0.024f, p[6], p[7], p[8]);
            drawEye(m, pr, tex, 0.048f, -0.015f, -0.082f, 0.024f, p[6], p[7], p[8]);
            m.pop();

            m.push();
            m.translate(0.0f, 0.08f, 0.13f);
            m.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(wag));
            hdBox(m, pr, tex, light, -0.03f, -0.03f, 0.0f, 0.03f, 0.03f, 0.10f, p[0], p[1], p[2]);
            hdBox(m, pr, tex, light, -0.035f, -0.06f, 0.09f, 0.035f, 0.01f, 0.18f, p[3], p[4], p[5]);
            m.pop();

            hdBox(m, pr, tex, light, -0.08f, 0.20f, -0.11f + leg, -0.025f, 0.30f, -0.055f + leg, p[0], p[1], p[2]);
            hdBox(m, pr, tex, light, 0.025f, 0.20f, -0.11f - leg, 0.08f, 0.30f, -0.055f - leg, p[0], p[1], p[2]);
            hdBox(m, pr, tex, light, -0.08f, 0.20f, 0.055f - leg, -0.025f, 0.30f, 0.11f - leg, p[0], p[1], p[2]);
            hdBox(m, pr, tex, light, 0.025f, 0.20f, 0.055f + leg, 0.08f, 0.30f, 0.11f + leg, p[0], p[1], p[2]);
        }
        m.pop();
    }

    // Многослойный 3D-глаз: белок + цветная радужка + чёрный зрачок + белый блик
    private static void drawEye(MatrixStack m, VertexConsumerProvider pr, Identifier tex, float cx, float cy, float z, float r, int ir, int ig, int ib) {
        int full = 15728880;
        hdBox(m, pr, tex, full, cx - r, cy - r, z - 0.006f, cx + r, cy + r, z + 0.002f, 248, 250, 255);
        hdBox(m, pr, tex, full, cx - r * 0.65f, cy - r * 0.65f, z - 0.010f, cx + r * 0.65f, cy + r * 0.65f, z - 0.005f, ir, ig, ib);
        hdBox(m, pr, tex, full, cx - r * 0.36f, cy - r * 0.36f, z - 0.013f, cx + r * 0.36f, cy + r * 0.36f, z - 0.009f, 18, 18, 24);
        hdBox(m, pr, tex, full, cx - r * 0.45f, cy - r * 0.48f, z - 0.015f, cx - r * 0.10f, cy - r * 0.14f, z - 0.012f, 255, 255, 255);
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
