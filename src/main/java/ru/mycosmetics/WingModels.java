package ru.mycosmetics;

import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;

public class WingModels {

    public static void render(MatrixStack m, VertexConsumerProvider pr, String style, int light, float age, float flap, boolean left) {
        int[] p = CosmeticPalettes.get(style);
        Identifier tex = CosmeticModels.getHdTex(style);
        float dir = left ? -1.0f : 1.0f;

        m.push();
        m.translate(dir * 0.06f, 0.14f, 0.14f);
        m.multiply(RotationAxis.POSITIVE_Y.rotation(left ? flap : -flap));
        m.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(left ? 8.0f : -8.0f));

        switch (style) {
            case "MECHA", "CYBER_PINK", "ASTRAL" -> renderMechaWings(m, pr, tex, p, light, age, dir, left);
            case "ABYSS", "PREDATOR", "ANGEL_DARK", "SHADOW" -> renderDemonWings(m, pr, tex, p, light, age, dir, left);
            case "EMERALD", "RUBY", "SAPPHIRE", "AMETHYST", "FROST" -> renderCrystalWings(m, pr, tex, p, light, age, dir, left);
            case "SAKURA", "ROSE", "SOLAR", "TOXIC" -> renderButterflyWings(m, pr, tex, p, light, age, dir, left);
            default -> renderValkyrieWings(m, pr, tex, p, light, age, dir, left);
        }

        m.pop();
    }

    // 1. Многослойные перьевые крылья (Валькирия, Феникс, Изумрудный шип, Пустота)
    private static void renderValkyrieWings(MatrixStack m, VertexConsumerProvider pr, Identifier tex, int[] p, int light, float age, float dir, boolean left) {
        int[] c0 = {p[0], p[1], p[2]}, c1 = {p[3], p[4], p[5]}, c2 = {p[6], p[7], p[8]};
        // Плечевая дуга с золотой/энергетической накладкой
        for (int b = 0; b < 8; b++) {
            float t = b / 7.0f;
            float xA = b * 0.07f, xB = xA + 0.09f;
            float yOff = -MathHelper.sin(t * 2.2f) * 0.06f;
            CosmeticModels.hdBox(m, pr, tex, light, left ? -xB : xA, -0.09f + yOff, -0.035f, left ? -xA : xB, 0.05f + yOff, 0.035f,
                (int) MathHelper.lerp(t, c0[0], c1[0]), (int) MathHelper.lerp(t, c0[1], c1[1]), (int) MathHelper.lerp(t, c0[2], c1[2]));
            if (b % 2 == 0) {
                CosmeticModels.hdBox(m, pr, tex, 15728880, left ? -xB : xA, -0.105f + yOff, -0.04f, left ? -xA : xB, -0.085f + yOff, 0.04f, c2[0], c2[1], c2[2]);
            }
        }
        // Верхний ряд кроющих перьев (короткие, объёмные)
        for (int i = 0; i < 10; i++) {
            m.push();
            m.translate(dir * (0.08f + i * 0.048f), -0.04f - MathHelper.sin(i * 0.3f) * 0.04f, 0.028f);
            m.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(left ? -(12 + i * 5.5f) : (12 + i * 5.5f)));
            float len = 0.28f + MathHelper.sin(i * 0.28f) * 0.14f;
            CosmeticModels.hdBox(m, pr, tex, light, left ? -len : 0, -0.035f, -0.012f, left ? 0 : len, 0.035f, 0.012f, c1[0], c1[1], c1[2]);
            m.pop();
        }
        // Основной ряд длинных маховых перьев
        float[] lens = {1.12f, 1.08f, 1.02f, 0.95f, 0.88f, 0.80f, 0.72f, 0.64f, 0.56f, 0.48f, 0.40f, 0.33f, 0.26f, 0.20f};
        float[] angs = {-24, -16, -8, 0, 8, 16, 24, 32, 40, 48, 56, 64, 72, 80};
        for (int i = 0; i < 14; i++) {
            m.push();
            m.translate(dir * (0.52f - i * 0.035f), -0.01f, i % 2 == 0 ? 0.008f : -0.012f);
            m.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(left ? -angs[i] : angs[i]));
            m.multiply(RotationAxis.POSITIVE_Y.rotationDegrees((left ? 1 : -1) * MathHelper.sin(age * 0.18f - i * 0.25f) * 7.0f));
            float len = lens[i];
            for (int s = 0; s < 6; s++) {
                float t = (s + 0.5f) / 6.0f;
                float pA = len * (s / 6.0f), pB = len * ((s + 1) / 6.0f);
                float hH = 0.054f * (1.0f - (s / 6.0f) * 0.45f);
                int r = (int) MathHelper.lerp(t, c0[0], c2[0]);
                int g = (int) MathHelper.lerp(t, c0[1], c2[1]);
                int b = (int) MathHelper.lerp(t, c0[2], c2[2]);
                CosmeticModels.hdBox(m, pr, tex, s >= 4 ? 15728880 : light, left ? -pB : pA, -hH, -0.014f, left ? -pA : pB, hH, 0.014f, r, g, b);
            }
            m.pop();
        }
    }

    // 2. Демонические крылья с костяными дугами, когтями и перепонками
    private static void renderDemonWings(MatrixStack m, VertexConsumerProvider pr, Identifier tex, int[] p, int light, float age, float dir, boolean left) {
        int[] c0 = {p[0], p[1], p[2]}, c1 = {p[3], p[4], p[5]}, c2 = {p[6], p[7], p[8]};
        // Плечевая кость
        m.push();
        m.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(left ? 28.0f : -28.0f));
        CosmeticModels.hdBox(m, pr, tex, light, left ? -0.45f : 0.0f, -0.03f, -0.03f, left ? 0.0f : 0.45f, 0.03f, 0.03f, 35, 30, 40);
        // Верхний коготь на сгибе крыла
        CosmeticModels.hdBox(m, pr, tex, 15728880, left ? -0.48f : 0.42f, -0.14f, -0.018f, left ? -0.42f : 0.48f, 0.02f, 0.018f, c2[0], c2[1], c2[2]);
        m.pop();

        // 4 костяных луча и перепонки между ними
        float[] rayAngs = {-18.0f, 12.0f, 42.0f, 70.0f};
        float[] rayLens = {1.05f, 0.92f, 0.78f, 0.60f};
        for (int rIdx = 0; rIdx < 4; rIdx++) {
            m.push();
            m.translate(dir * 0.38f, -0.18f, 0.0f);
            m.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(left ? -rayAngs[rIdx] : rayAngs[rIdx]));
            m.multiply(RotationAxis.POSITIVE_Y.rotationDegrees((left ? 1 : -1) * MathHelper.sin(age * 0.22f - rIdx * 0.4f) * 9.0f));
            float len = rayLens[rIdx];
            // Костяной луч
            CosmeticModels.hdBox(m, pr, tex, light, left ? -len : 0.0f, -0.022f, -0.022f, left ? 0.0f : len, 0.022f, 0.022f, 30, 26, 36);
            // Светящийся коготь на конце луча
            CosmeticModels.hdBox(m, pr, tex, 15728880, left ? -len - 0.09f : len, -0.014f, -0.014f, left ? -len : len + 0.09f, 0.014f, 0.014f, c2[0], c2[1], c2[2]);
            // Перепонка вниз от луча
            if (rIdx < 3) {
                for (int seg = 0; seg < 5; seg++) {
                    float sA = len * (seg / 5.0f), sB = len * ((seg + 1) / 5.0f);
                    float drop = 0.24f * (1.0f - (seg / 5.0f) * 0.35f);
                    CosmeticModels.hdBox(m, pr, tex, 15728880, left ? -sB : sA, 0.01f, -0.006f, left ? -sA : sB, drop, 0.006f,
                        seg % 2 == 0 ? c0[0] : c1[0], seg % 2 == 0 ? c0[1] : c1[1], seg % 2 == 0 ? c0[2] : c1[2]);
                }
            }
            m.pop();
        }
    }

    // 3. Меха-кибер крылья (турбины, энергетические клинки, сопла)
    private static void renderMechaWings(MatrixStack m, VertexConsumerProvider pr, Identifier tex, int[] p, int light, float age, float dir, boolean left) {
        int[] c0 = {p[0], p[1], p[2]}, c1 = {p[3], p[4], p[5]}, c2 = {p[6], p[7], p[8]};
        // Силовой пилон от спины
        CosmeticModels.hdBox(m, pr, tex, light, left ? -0.28f : 0.0f, -0.06f, -0.04f, left ? 0.0f : 0.28f, 0.06f, 0.04f, 45, 50, 62);
        // Реактивная турбина с неоновым кольцом
        CosmeticModels.hdBox(m, pr, tex, light, left ? -0.44f : 0.26f, -0.14f, -0.08f, left ? -0.26f : 0.44f, 0.14f, 0.08f, 32, 36, 46);
        CosmeticModels.hdBox(m, pr, tex, 15728880, left ? -0.45f : 0.25f, -0.10f, 0.06f, left ? -0.25f : 0.45f, 0.10f, 0.095f, c2[0], c2[1], c2[2]);

        // 6 энергетических лезвий-перьев веером
        float[] bladeAngs = {-32.0f, -14.0f, 4.0f, 22.0f, 40.0f, 58.0f};
        float[] bladeLens = {0.95f, 1.05f, 0.92f, 0.80f, 0.66f, 0.52f};
        for (int i = 0; i < 6; i++) {
            m.push();
            m.translate(dir * 0.36f, -0.06f + i * 0.03f, 0.0f);
            m.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(left ? -bladeAngs[i] : bladeAngs[i]));
            float pulse = 0.015f * MathHelper.sin(age * 0.25f + i);
            float len = bladeLens[i] + pulse;
            // Металлический держатель
            CosmeticModels.hdBox(m, pr, tex, light, left ? -len * 0.35f : 0.0f, -0.028f, -0.02f, left ? 0.0f : len * 0.35f, 0.028f, 0.02f, 55, 60, 72);
            // Светящееся плазменное лезвие
            CosmeticModels.hdBox(m, pr, tex, 15728880, left ? -len : len * 0.32f, -0.036f, -0.008f, left ? -len * 0.32f : len, 0.036f, 0.008f, c1[0], c1[1], c1[2]);
            CosmeticModels.hdBox(m, pr, tex, 15728880, left ? -len - 0.08f : len * 0.40f, -0.015f, -0.012f, left ? -len * 0.40f : len + 0.08f, 0.015f, 0.012f, c2[0], c2[1], c2[2]);
            m.pop();
        }
    }

    // 4. Кристальные / астральные крылья (парящие грани кристаллов)
    private static void renderCrystalWings(MatrixStack m, VertexConsumerProvider pr, Identifier tex, int[] p, int light, float age, float dir, boolean left) {
        int[] c0 = {p[0], p[1], p[2]}, c1 = {p[3], p[4], p[5]}, c2 = {p[6], p[7], p[8]};
        // Центральный кристалл-ядро
        m.push();
        m.translate(dir * 0.22f, -0.04f, 0.02f);
        m.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(left ? 20.0f : -20.0f));
        CosmeticModels.hdBox(m, pr, tex, 15728880, -0.07f, -0.14f, -0.05f, 0.07f, 0.14f, 0.05f, c2[0], c2[1], c2[2]);
        m.pop();

        // 9 парящих осколков кристаллов без жёстких перемычек
        float[] dists = {0.38f, 0.56f, 0.74f, 0.90f, 0.48f, 0.66f, 0.82f, 0.42f, 0.58f};
        float[] yPos = {-0.26f, -0.22f, -0.14f, -0.04f, 0.04f, 0.12f, 0.22f, 0.26f, 0.36f};
        float[] tilts = {-35f, -25f, -15f, -5f, 10f, 22f, 35f, 45f, 58f};
        float[] sizes = {0.26f, 0.34f, 0.38f, 0.32f, 0.28f, 0.30f, 0.24f, 0.22f, 0.18f};

        for (int i = 0; i < 9; i++) {
            m.push();
            float floatY = MathHelper.sin(age * 0.16f + i * 0.7f) * 0.025f;
            m.translate(dir * dists[i], yPos[i] + floatY, (i % 2 == 0 ? 0.02f : -0.02f));
            m.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(left ? -tilts[i] : tilts[i]));
            m.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(age * 1.5f + i * 30f));
            float sz = sizes[i];
            CosmeticModels.hdBox(m, pr, tex, 15728880, -0.042f, -sz, -0.042f, 0.042f, sz, 0.042f,
                i % 2 == 0 ? c0[0] : c1[0], i % 2 == 0 ? c0[1] : c1[1], i % 2 == 0 ? c0[2] : c1[2]);
            CosmeticModels.hdBox(m, pr, tex, 15728880, -0.025f, -sz - 0.05f, -0.025f, 0.025f, sz + 0.05f, 0.025f, c2[0], c2[1], c2[2]);
            m.pop();
        }
    }

    // 5. Крылья бабочки / феи (верхние и нижние ажурные лопасти с узором)
    private static void renderButterflyWings(MatrixStack m, VertexConsumerProvider pr, Identifier tex, int[] p, int light, float age, float dir, boolean left) {
        int[] c0 = {p[0], p[1], p[2]}, c1 = {p[3], p[4], p[5]}, c2 = {p[6], p[7], p[8]};
        // Верхняя большая лопасть
        m.push();
        m.translate(dir * 0.05f, -0.06f, 0.0f);
        m.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(left ? 18.0f : -18.0f));
        for (int row = 0; row < 6; row++) {
            float w = 0.35f + MathHelper.sin((row / 5.0f) * 2.6f) * 0.52f;
            float yA = -0.28f + row * 0.075f, yB = yA + 0.078f;
            CosmeticModels.hdBox(m, pr, tex, 15728880, left ? -w : 0.0f, yA, -0.008f, left ? 0.0f : w, yB, 0.008f,
                row < 3 ? c0[0] : c1[0], row < 3 ? c0[1] : c1[1], row < 3 ? c0[2] : c1[2]);
            // Светящаяся кайма на краю лопасти
            CosmeticModels.hdBox(m, pr, tex, 15728880, left ? -w - 0.045f : w, yA, -0.011f, left ? -w : w + 0.045f, yB, 0.011f, c2[0], c2[1], c2[2]);
        }
        m.pop();

        // Нижняя меньшая лопасть
        m.push();
        m.translate(dir * 0.04f, 0.14f, -0.01f);
        m.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(left ? -22.0f : 22.0f));
        for (int row = 0; row < 4; row++) {
            float w = 0.25f + MathHelper.sin((row / 3.0f) * 2.5f) * 0.34f;
            float yA = row * 0.07f, yB = yA + 0.072f;
            CosmeticModels.hdBox(m, pr, tex, 15728880, left ? -w : 0.0f, yA, -0.007f, left ? 0.0f : w, yB, 0.007f, c1[0], c1[1], c1[2]);
            CosmeticModels.hdBox(m, pr, tex, 15728880, left ? -w - 0.035f : w, yA, -0.010f, left ? -w : w + 0.035f, yB, 0.010f, c2[0], c2[1], c2[2]);
        }
        m.pop();
    }
}
