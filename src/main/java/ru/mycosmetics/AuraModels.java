package ru.mycosmetics;

import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;

public class AuraModels {
    public static void render(MatrixStack m, VertexConsumerProvider pr, String style, int light, float age) {
        if (style == null || "NONE".equals(style)) return;
        int[] p = CosmeticPalettes.get(style);
        Identifier tex = CosmeticModels.getHdTex(style);
        int full = 15728880;

        m.push();
        switch (style) {
            case "HEART", "CHERRY", "ROSE" -> {
                // Вращающийся венок из сердец / лепестков вокруг игрока
                for (int i = 0; i < 8; i++) {
                    m.push();
                    float ang = age * 2.4f + i * 45.0f;
                    float rad = 0.72f + MathHelper.sin(age * 0.12f + i) * 0.08f;
                    float y = 0.45f + MathHelper.sin(age * 0.15f + i * 0.9f) * 0.35f;
                    m.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(ang));
                    m.translate(rad, y, 0.0f);
                    m.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(-ang + age * 4.0f));
                    CosmeticModels.hdBox(m, pr, tex, full, -0.055f, -0.045f, -0.02f, 0.055f, 0.045f, 0.02f, p[0], p[1], p[2]);
                    CosmeticModels.hdBox(m, pr, tex, full, -0.035f, -0.07f, -0.02f, -0.005f, -0.045f, 0.02f, p[3], p[4], p[5]);
                    CosmeticModels.hdBox(m, pr, tex, full, 0.005f, -0.07f, -0.02f, 0.035f, -0.045f, 0.02f, p[3], p[4], p[5]);
                    CosmeticModels.hdBox(m, pr, tex, full, -0.025f, 0.045f, -0.015f, 0.025f, 0.075f, 0.015f, p[6], p[7], p[8]);
                    m.pop();
                }
            }
            case "FLAME", "LAVA", "DRAGON_BREATH" -> {
                // Двойная огненная спираль снизу вверх
                for (int i = 0; i < 16; i++) {
                    m.push();
                    float prog = ((age * 0.03f + i / 16.0f) % 1.0f);
                    float ang = prog * 720.0f + (i % 2) * 180.0f;
                    float rad = 0.68f - prog * 0.18f;
                    float y = 1.45f - prog * 1.65f;
                    float sz = 0.06f * (1.0f - prog * 0.5f);
                    m.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(ang));
                    m.translate(rad, y, 0.0f);
                    m.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(45.0f));
                    CosmeticModels.hdBox(m, pr, tex, full, -sz, -sz, -sz, sz, sz, sz, p[0], p[1], p[2]);
                    CosmeticModels.hdBox(m, pr, tex, full, -sz * 0.6f, -sz * 1.4f, -sz * 0.6f, sz * 0.6f, sz * 0.6f, sz * 0.6f, p[6], p[7], p[8]);
                    m.pop();
                }
            }
            case "PORTAL", "ENCHANT", "WITCH" -> {
                // Магический рунический круг под ногами + парящие глифы
                m.push();
                m.translate(0.0f, 1.46f, 0.0f);
                m.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(age * 1.8f));
                for (int s = 0; s < 12; s++) {
                    m.push();
                    m.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(s * 30.0f));
                    CosmeticModels.hdBox(m, pr, tex, full, -0.14f, -0.01f, 0.78f, 0.14f, 0.01f, 0.84f, p[0], p[1], p[2]);
                    CosmeticModels.hdBox(m, pr, tex, full, -0.08f, -0.012f, 0.56f, 0.08f, 0.012f, 0.61f, p[6], p[7], p[8]);
                    m.pop();
                }
                m.pop();
                for (int k = 0; k < 6; k++) {
                    m.push();
                    float a = -age * 3.0f + k * 60.0f;
                    m.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(a));
                    m.translate(0.65f, 0.35f + MathHelper.sin(age * 0.15f + k) * 0.25f, 0.0f);
                    CosmeticModels.hdBox(m, pr, tex, full, -0.04f, -0.06f, -0.01f, 0.04f, 0.06f, 0.01f, p[3], p[4], p[5]);
                    m.pop();
                }
            }
            case "END_ROD", "SPARKLE", "TOTEM", "HAPPY" -> {
                // Орбитальные кристаллы и лучи света вокруг торса
                for (int i = 0; i < 6; i++) {
                    m.push();
                    float a = age * 3.2f + i * 60.0f;
                    m.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(a));
                    m.translate(0.75f, 0.55f + MathHelper.cos(age * 0.14f + i) * 0.22f, 0.0f);
                    m.multiply(RotationAxis.POSITIVE_X.rotationDegrees(age * 4.0f));
                    m.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(age * 3.0f));
                    CosmeticModels.hdBox(m, pr, tex, full, -0.035f, -0.11f, -0.035f, 0.035f, 0.11f, 0.035f, p[0], p[1], p[2]);
                    CosmeticModels.hdBox(m, pr, tex, full, -0.055f, -0.035f, -0.055f, 0.055f, 0.035f, 0.055f, p[6], p[7], p[8]);
                    m.pop();
                }
            }
            default -> {
                // Снежинки, души, облака, криты — левитирующие сферы и кольца
                for (int i = 0; i < 10; i++) {
                    m.push();
                    float a = age * 2.0f + i * 36.0f;
                    float y = 0.20f + (i % 5) * 0.26f + MathHelper.sin(age * 0.16f + i) * 0.08f;
                    m.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(a));
                    m.translate(0.68f, y, 0.0f);
                    CosmeticModels.hdBox(m, pr, tex, full, -0.045f, -0.045f, -0.045f, 0.045f, 0.045f, 0.045f, p[0], p[1], p[2]);
                    CosmeticModels.hdBox(m, pr, tex, full, -0.06f, -0.015f, -0.015f, 0.06f, 0.015f, 0.015f, p[6], p[7], p[8]);
                    m.pop();
                }
            }
        }
        m.pop();
    }
}
