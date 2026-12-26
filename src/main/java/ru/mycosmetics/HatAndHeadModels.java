package ru.mycosmetics;

import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;

public class HatAndHeadModels {
    public static void render(MatrixStack m, VertexConsumerProvider pr, String style, int light, float age) {
        int[] p = CosmeticPalettes.get(style);
        Identifier tex = CosmeticModels.getHdTex(style);
        int full = 15728880;

        if (style.startsWith("CAP_")) {
            // Бейсболка с куполом, 6 клиньями, кнопкой и изогнутым козырьком
            CosmeticModels.hdBox(m, pr, tex, light, -0.268f, -0.55f, -0.268f, 0.268f, -0.46f, 0.268f, p[0], p[1], p[2]);
            CosmeticModels.hdBox(m, pr, tex, light, -0.23f, -0.60f, -0.23f, 0.23f, -0.55f, 0.23f, p[0], p[1], p[2]);
            CosmeticModels.hdBox(m, pr, tex, light, -0.16f, -0.625f, -0.16f, 0.16f, -0.60f, 0.16f, p[3], p[4], p[5]);
            CosmeticModels.hdBox(m, pr, tex, full, -0.025f, -0.645f, -0.025f, 0.025f, -0.625f, 0.025f, p[6], p[7], p[8]);
            // Козырёк (основной + нижняя подкладка)
            CosmeticModels.hdBox(m, pr, tex, light, -0.235f, -0.495f, -0.46f, 0.235f, -0.47f, -0.25f, p[3], p[4], p[5]);
            CosmeticModels.hdBox(m, pr, tex, light, -0.20f, -0.47f, -0.48f, 0.20f, -0.458f, -0.26f, 25, 25, 32);
            // Эмблема спереди и ремешок сзади
            CosmeticModels.hdBox(m, pr, tex, full, -0.065f, -0.565f, -0.278f, 0.065f, -0.50f, -0.262f, p[6], p[7], p[8]);
            CosmeticModels.hdBox(m, pr, tex, light, -0.09f, -0.51f, 0.265f, 0.09f, -0.475f, 0.282f, 35, 35, 42);
        } else if ("HAT_WITCH".equals(style)) {
            // Широкополая шляпа ведьмы с изгибом колпака и золотой пряжкой
            CosmeticModels.hdBox(m, pr, tex, light, -0.44f, -0.50f, -0.44f, 0.44f, -0.465f, 0.44f, p[0], p[1], p[2]);
            CosmeticModels.hdBox(m, pr, tex, light, -0.38f, -0.515f, -0.38f, 0.38f, -0.50f, 0.38f, p[3], p[4], p[5]);
            CosmeticModels.hdBox(m, pr, tex, light, -0.24f, -0.62f, -0.24f, 0.24f, -0.51f, 0.24f, p[0], p[1], p[2]);
            // Лента и золотая пряжка
            CosmeticModels.hdBox(m, pr, tex, full, -0.252f, -0.555f, -0.252f, 0.252f, -0.51f, 0.252f, p[6], p[7], p[8]);
            CosmeticModels.hdBox(m, pr, tex, full, -0.055f, -0.562f, -0.264f, 0.055f, -0.502f, -0.248f, 255, 215, 50);
            CosmeticModels.hdBox(m, pr, tex, light, -0.025f, -0.542f, -0.268f, 0.025f, -0.522f, -0.252f, p[0], p[1], p[2]);
            // Наклонённый ярусный колпак
            m.push();
            m.translate(0.0f, -0.62f, 0.0f);
            m.multiply(RotationAxis.POSITIVE_X.rotationDegrees(-12.0f));
            CosmeticModels.hdBox(m, pr, tex, light, -0.18f, -0.13f, -0.18f, 0.18f, 0.0f, 0.18f, p[0], p[1], p[2]);
            m.translate(0.0f, -0.13f, 0.02f);
            m.multiply(RotationAxis.POSITIVE_X.rotationDegrees(-16.0f));
            CosmeticModels.hdBox(m, pr, tex, light, -0.12f, -0.13f, -0.12f, 0.12f, 0.0f, 0.12f, p[3], p[4], p[5]);
            m.translate(0.0f, -0.13f, 0.02f);
            m.multiply(RotationAxis.POSITIVE_X.rotationDegrees(-20.0f));
            CosmeticModels.hdBox(m, pr, tex, full, -0.06f, -0.12f, -0.06f, 0.06f, 0.0f, 0.06f, p[6], p[7], p[8]);
            m.pop();
        } else if ("HAT_COWBOY".equals(style)) {
            // Ковбойская шляпа с загнутыми вверх боковыми полями и шнурком
            CosmeticModels.hdBox(m, pr, tex, light, -0.36f, -0.50f, -0.40f, 0.36f, -0.465f, 0.40f, p[0], p[1], p[2]);
            CosmeticModels.hdBox(m, pr, tex, light, -0.43f, -0.545f, -0.34f, -0.35f, -0.48f, 0.34f, p[0], p[1], p[2]);
            CosmeticModels.hdBox(m, pr, tex, light, 0.35f, -0.545f, -0.34f, 0.43f, -0.48f, 0.34f, p[0], p[1], p[2]);
            CosmeticModels.hdBox(m, pr, tex, light, -0.22f, -0.64f, -0.23f, 0.22f, -0.50f, 0.23f, p[3], p[4], p[5]);
            CosmeticModels.hdBox(m, pr, tex, light, -0.04f, -0.655f, -0.20f, 0.04f, -0.635f, 0.20f, p[0], p[1], p[2]);
            CosmeticModels.hdBox(m, pr, tex, full, -0.23f, -0.54f, -0.24f, 0.23f, -0.50f, 0.24f, p[6], p[7], p[8]);
        } else if ("TOPHAT".equals(style)) {
            // Высокий цилиндр с атласной лентой и бляхой
            CosmeticModels.hdBox(m, pr, tex, light, -0.37f, -0.50f, -0.37f, 0.37f, -0.465f, 0.37f, 25, 25, 32);
            CosmeticModels.hdBox(m, pr, tex, light, -0.225f, -0.78f, -0.225f, 0.225f, -0.50f, 0.225f, 28, 28, 36);
            CosmeticModels.hdBox(m, pr, tex, full, -0.235f, -0.57f, -0.235f, 0.235f, -0.50f, 0.235f, p[0], p[1], p[2]);
            CosmeticModels.hdBox(m, pr, tex, full, -0.05f, -0.575f, -0.245f, 0.05f, -0.505f, -0.23f, p[6], p[7], p[8]);
        } else if ("SAMURAI_HELM".equals(style)) {
            // Шлем самурая Кабуто с защитой шеи Сикоро и золотыми рогами Кувагата
            CosmeticModels.hdBox(m, pr, tex, light, -0.295f, -0.58f, -0.295f, 0.295f, -0.45f, 0.295f, p[0], p[1], p[2]);
            CosmeticModels.hdBox(m, pr, tex, light, -0.24f, -0.62f, -0.24f, 0.24f, -0.58f, 0.24f, p[3], p[4], p[5]);
            CosmeticModels.hdBox(m, pr, tex, light, -0.33f, -0.47f, -0.08f, 0.33f, -0.34f, 0.33f, p[3], p[4], p[5]);
            CosmeticModels.hdBox(m, pr, tex, light, -0.35f, -0.34f, -0.04f, 0.35f, -0.23f, 0.35f, p[0], p[1], p[2]);
            // Рога Кувагата
            CosmeticModels.hdBox(m, pr, tex, full, -0.05f, -0.65f, -0.315f, 0.05f, -0.52f, -0.27f, p[6], p[7], p[8]);
            CosmeticModels.hdBox(m, pr, tex, full, -0.26f, -0.75f, -0.305f, -0.05f, -0.56f, -0.275f, p[6], p[7], p[8]);
            CosmeticModels.hdBox(m, pr, tex, full, 0.05f, -0.75f, -0.305f, 0.26f, -0.56f, -0.275f, p[6], p[7], p[8]);
        } else if ("AVIATORS".equals(style)) {
            // Очки-авиаторы с двойной переносицей и тонированными стёклами
            CosmeticModels.hdBox(m, pr, tex, full, -0.27f, -0.33f, -0.275f, 0.27f, -0.305f, -0.255f, p[6], p[7], p[8]);
            CosmeticModels.hdBox(m, pr, tex, full, -0.06f, -0.28f, -0.28f, 0.06f, -0.26f, -0.26f, p[6], p[7], p[8]);
            CosmeticModels.hdBox(m, pr, tex, light, -0.24f, -0.31f, -0.285f, -0.04f, -0.20f, -0.265f, p[0], p[1], p[2]);
            CosmeticModels.hdBox(m, pr, tex, light, 0.04f, -0.31f, -0.285f, 0.24f, -0.20f, -0.265f, p[0], p[1], p[2]);
            // Дужки по бокам
            CosmeticModels.hdBox(m, pr, tex, full, -0.275f, -0.32f, -0.26f, -0.26f, -0.30f, 0.14f, p[6], p[7], p[8]);
            CosmeticModels.hdBox(m, pr, tex, full, 0.26f, -0.32f, -0.26f, 0.275f, -0.30f, 0.14f, p[6], p[7], p[8]);
        } else if ("NINJA_BAND".equals(style)) {
            // Повязка ниндзя с металлической пластиной и двумя лентами сзади
            CosmeticModels.hdBox(m, pr, tex, light, -0.275f, -0.43f, -0.275f, 0.275f, -0.34f, 0.275f, p[0], p[1], p[2]);
            CosmeticModels.hdBox(m, pr, tex, full, -0.15f, -0.42f, -0.288f, 0.15f, -0.35f, -0.268f, 195, 205, 220);
            CosmeticModels.hdBox(m, pr, tex, full, -0.08f, -0.40f, -0.292f, 0.08f, -0.37f, -0.285f, p[6], p[7], p[8]);
            float sway = MathHelper.sin(age * 0.22f) * 14.0f;
            for (int side = -1; side <= 1; side += 2) {
                m.push();
                m.translate(side * 0.05f, -0.38f, 0.275f);
                m.multiply(RotationAxis.POSITIVE_X.rotationDegrees(22.0f + sway));
                m.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(side * 12.0f));
                CosmeticModels.hdBox(m, pr, tex, light, -0.035f, 0.0f, -0.01f, 0.035f, 0.34f, 0.01f, p[3], p[4], p[5]);
                m.pop();
            }
        } else if (style.startsWith("HALO")) {
            // Парящий вращающийся нимб с 4 руническими шипами
            m.push();
            float bob = MathHelper.sin(age * 0.15f) * 0.025f;
            m.translate(0.0f, -0.65f + bob, 0.0f);
            m.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(age * 3.2f));
            CosmeticModels.hdBox(m, pr, tex, full, -0.21f, -0.018f, -0.21f, 0.21f, 0.018f, -0.15f, p[3], p[4], p[5]);
            CosmeticModels.hdBox(m, pr, tex, full, -0.21f, -0.018f, 0.15f, 0.21f, 0.018f, 0.21f, p[3], p[4], p[5]);
            CosmeticModels.hdBox(m, pr, tex, full, -0.21f, -0.018f, -0.15f, -0.15f, 0.018f, 0.15f, p[0], p[1], p[2]);
            CosmeticModels.hdBox(m, pr, tex, full, 0.15f, -0.018f, -0.15f, 0.21f, 0.018f, 0.15f, p[0], p[1], p[2]);
            // 4 кристальных луча по сторонам нимба
            CosmeticModels.hdBox(m, pr, tex, full, -0.025f, -0.03f, -0.26f, 0.025f, 0.03f, -0.21f, p[6], p[7], p[8]);
            CosmeticModels.hdBox(m, pr, tex, full, -0.025f, -0.03f, 0.21f, 0.025f, 0.03f, 0.26f, p[6], p[7], p[8]);
            CosmeticModels.hdBox(m, pr, tex, full, -0.26f, -0.03f, -0.025f, -0.21f, 0.03f, 0.025f, p[6], p[7], p[8]);
            CosmeticModels.hdBox(m, pr, tex, full, 0.21f, -0.03f, -0.025f, 0.26f, 0.03f, 0.025f, p[6], p[7], p[8]);
            m.pop();
        } else if (style.startsWith("CROWN")) {
            // Царская корона с 8 зубцами, бархатной шапкой внутри и самоцветами по кругу
            CosmeticModels.hdBox(m, pr, tex, light, -0.27f, -0.56f, -0.27f, 0.27f, -0.475f, 0.27f, p[0], p[1], p[2]);
            CosmeticModels.hdBox(m, pr, tex, light, -0.22f, -0.60f, -0.22f, 0.22f, -0.54f, 0.22f, p[3], p[4], p[5]);
            for (float cx : new float[]{-0.22f, 0.0f, 0.22f}) {
                float h = cx == 0.0f ? -0.70f : -0.65f;
                CosmeticModels.hdBox(m, pr, tex, light, cx - 0.05f, h, -0.27f, cx + 0.05f, -0.56f, -0.20f, p[0], p[1], p[2]);
                CosmeticModels.hdBox(m, pr, tex, light, cx - 0.05f, h, 0.20f, cx + 0.05f, -0.56f, 0.27f, p[0], p[1], p[2]);
                CosmeticModels.hdBox(m, pr, tex, full, cx - 0.025f, h - 0.035f, -0.26f, cx + 0.025f, h, -0.21f, p[6], p[7], p[8]);
            }
            CosmeticModels.hdBox(m, pr, tex, full, -0.038f, -0.545f, -0.282f, 0.038f, -0.49f, -0.265f, p[6], p[7], p[8]);
            CosmeticModels.hdBox(m, pr, tex, full, -0.18f, -0.54f, -0.28f, -0.13f, -0.50f, -0.265f, p[6], p[7], p[8]);
            CosmeticModels.hdBox(m, pr, tex, full, 0.13f, -0.54f, -0.28f, 0.18f, -0.50f, -0.265f, p[6], p[7], p[8]);
        } else if ("HEADPHONES".equals(style)) {
            // Игровые наушники с мягкой дужкой, слайдерами и неоновыми кольцами на чашах
            CosmeticModels.hdBox(m, pr, tex, light, -0.295f, -0.545f, -0.045f, 0.295f, -0.50f, 0.045f, 32, 34, 44);
            CosmeticModels.hdBox(m, pr, tex, light, -0.22f, -0.555f, -0.035f, 0.22f, -0.54f, 0.035f, p[3], p[4], p[5]);
            CosmeticModels.hdBox(m, pr, tex, light, -0.305f, -0.50f, -0.03f, -0.265f, -0.34f, 0.03f, 45, 48, 60);
            CosmeticModels.hdBox(m, pr, tex, light, 0.265f, -0.50f, -0.03f, 0.305f, -0.34f, 0.03f, 45, 48, 60);
            // Амбушюры и чаши
            CosmeticModels.hdBox(m, pr, tex, light, -0.34f, -0.37f, -0.10f, -0.26f, -0.17f, 0.10f, p[0], p[1], p[2]);
            CosmeticModels.hdBox(m, pr, tex, light, 0.26f, -0.37f, -0.10f, 0.34f, -0.17f, 0.10f, p[0], p[1], p[2]);
            CosmeticModels.hdBox(m, pr, tex, full, -0.352f, -0.33f, -0.065f, -0.338f, -0.21f, 0.065f, p[6], p[7], p[8]);
            CosmeticModels.hdBox(m, pr, tex, full, 0.338f, -0.33f, -0.065f, 0.352f, -0.21f, 0.065f, p[6], p[7], p[8]);
        } else if (style.startsWith("VISOR")) {
            // Кибер-визор с боковыми модулями и светящимся экраном
            CosmeticModels.hdBox(m, pr, tex, light, -0.28f, -0.345f, -0.285f, 0.28f, -0.19f, -0.24f, 30, 32, 42);
            CosmeticModels.hdBox(m, pr, tex, full, -0.245f, -0.315f, -0.298f, 0.245f, -0.215f, -0.278f, p[3], p[4], p[5]);
            CosmeticModels.hdBox(m, pr, tex, full, -0.30f, -0.33f, -0.26f, -0.27f, -0.21f, 0.05f, p[6], p[7], p[8]);
            CosmeticModels.hdBox(m, pr, tex, full, 0.27f, -0.33f, -0.26f, 0.30f, -0.21f, 0.05f, p[6], p[7], p[8]);
        } else if (style.startsWith("CAT_EARS")) {
            // Объёмные кошачьи / лисьи ушки с ободком, пушистой внутренней частью и бантиком
            CosmeticModels.hdBox(m, pr, tex, light, -0.265f, -0.51f, -0.035f, 0.265f, -0.48f, 0.035f, 30, 30, 38);
            for (int side = -1; side <= 1; side += 2) {
                float sx = side * 0.16f;
                CosmeticModels.hdBox(m, pr, tex, light, sx - 0.085f, -0.58f, -0.045f, sx + 0.085f, -0.50f, 0.045f, p[0], p[1], p[2]);
                CosmeticModels.hdBox(m, pr, tex, light, sx - 0.06f, -0.64f, -0.035f, sx + 0.06f, -0.58f, 0.035f, p[0], p[1], p[2]);
                CosmeticModels.hdBox(m, pr, tex, full, sx - 0.03f, -0.68f, -0.025f, sx + 0.03f, -0.64f, 0.025f, p[6], p[7], p[8]);
                // Внутренняя мягкая вставка
                CosmeticModels.hdBox(m, pr, tex, light, sx - 0.045f, -0.61f, -0.052f, sx + 0.045f, -0.51f, -0.038f, p[3], p[4], p[5]);
            }
        } else {
            // Изогнутые многосегментные рога демона / бездны / золота
            for (int side = -1; side <= 1; side += 2) {
                m.push();
                m.translate(side * 0.19f, -0.50f, -0.04f);
                m.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(side * 24.0f));
                m.multiply(RotationAxis.POSITIVE_X.rotationDegrees(-12.0f));
                CosmeticModels.hdBox(m, pr, tex, light, -0.055f, -0.09f, -0.055f, 0.055f, 0.0f, 0.055f, p[0], p[1], p[2]);
                m.translate(0.0f, -0.09f, 0.0f);
                m.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(side * -18.0f));
                m.multiply(RotationAxis.POSITIVE_X.rotationDegrees(18.0f));
                CosmeticModels.hdBox(m, pr, tex, light, -0.042f, -0.09f, -0.042f, 0.042f, 0.0f, 0.042f, p[3], p[4], p[5]);
                m.translate(0.0f, -0.09f, 0.0f);
                m.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(side * -24.0f));
                m.multiply(RotationAxis.POSITIVE_X.rotationDegrees(22.0f));
                CosmeticModels.hdBox(m, pr, tex, full, -0.026f, -0.10f, -0.026f, 0.026f, 0.0f, 0.026f, p[6], p[7], p[8]);
                m.pop();
            }
        }
    }
}
