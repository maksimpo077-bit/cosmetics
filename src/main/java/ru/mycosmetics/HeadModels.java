package ru.mycosmetics;

import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;

public class HeadModels {

    public static void render(MatrixStack m, VertexConsumerProvider pr, String style, int light, float age) {
        int[] p = CosmeticPalettes.get(style);
        Identifier tex = CosmeticModels.getHdTex(style);

        if (style.startsWith("CAP_")) {
            // Бейсболка с куполом, 4 швами, кнопкой-пимпочкой, козырьком и значком спереди
            CosmeticModels.hdBox(m, pr, tex, light, -0.268f, -0.545f, -0.268f, 0.268f, -0.465f, 0.268f, p[0], p[1], p[2]);
            CosmeticModels.hdBox(m, pr, tex, light, -0.235f, -0.595f, -0.235f, 0.235f, -0.545f, 0.235f, p[0], p[1], p[2]);
            CosmeticModels.hdBox(m, pr, tex, light, -0.17f, -0.618f, -0.17f, 0.17f, -0.595f, 0.17f, p[3], p[4], p[5]);
            // Кнопка сверху
            CosmeticModels.hdBox(m, pr, tex, 15728880, -0.028f, -0.642f, -0.028f, 0.028f, -0.618f, 0.028f, p[6], p[7], p[8]);
            // Изогнутый козырёк (центр + боковые скосы)
            CosmeticModels.hdBox(m, pr, tex, light, -0.21f, -0.492f, -0.45f, 0.21f, -0.468f, -0.26f, p[3], p[4], p[5]);
            CosmeticModels.hdBox(m, pr, tex, light, -0.24f, -0.485f, -0.41f, 0.24f, -0.465f, -0.26f, p[3], p[4], p[5]);
            // Неоновая эмблема спереди
            CosmeticModels.hdBox(m, pr, tex, 15728880, -0.06f, -0.565f, -0.278f, 0.06f, -0.505f, -0.265f, p[6], p[7], p[8]);

        } else if ("HAT_WITCH".equals(style)) {
            // Шляпа ведьмы с широкими полями, золотой пряжкой и загнутым кончиком колпака
            CosmeticModels.hdBox(m, pr, tex, light, -0.44f, -0.495f, -0.44f, 0.44f, -0.465f, 0.44f, p[0], p[1], p[2]);
            CosmeticModels.hdBox(m, pr, tex, light, -0.39f, -0.505f, -0.39f, 0.39f, -0.49f, 0.39f, p[3], p[4], p[5]);
            // Лента и золотая пряжка
            CosmeticModels.hdBox(m, pr, tex, light, -0.25f, -0.56f, -0.25f, 0.25f, -0.505f, 0.25f, p[3], p[4], p[5]);
            CosmeticModels.hdBox(m, pr, tex, 15728880, -0.065f, -0.565f, -0.265f, 0.065f, -0.50f, -0.248f, p[6], p[7], p[8]);
            // Ярусы колпака с наклоном назад
            CosmeticModels.hdBox(m, pr, tex, light, -0.21f, -0.66f, -0.20f, 0.21f, -0.56f, 0.22f, p[0], p[1], p[2]);
            CosmeticModels.hdBox(m, pr, tex, light, -0.15f, -0.76f, -0.12f, 0.15f, -0.66f, 0.20f, p[3], p[4], p[5]);
            CosmeticModels.hdBox(m, pr, tex, light, -0.09f, -0.86f, -0.02f, 0.09f, -0.76f, 0.22f, p[0], p[1], p[2]);
            CosmeticModels.hdBox(m, pr, tex, 15728880, -0.045f, -0.94f, 0.08f, 0.045f, -0.86f, 0.24f, p[6], p[7], p[8]);

        } else if ("HAT_COWBOY".equals(style)) {
            // Ковбойская шляпа с загнутыми вверх боковыми полями и кожаным ремешком
            CosmeticModels.hdBox(m, pr, tex, light, -0.38f, -0.495f, -0.42f, 0.38f, -0.468f, 0.42f, p[0], p[1], p[2]);
            CosmeticModels.hdBox(m, pr, tex, light, -0.44f, -0.545f, -0.35f, -0.37f, -0.485f, 0.35f, p[0], p[1], p[2]);
            CosmeticModels.hdBox(m, pr, tex, light, 0.37f, -0.545f, -0.35f, 0.44f, -0.485f, 0.35f, p[0], p[1], p[2]);
            // Тулья с вмятиной сверху
            CosmeticModels.hdBox(m, pr, tex, light, -0.23f, -0.63f, -0.25f, -0.03f, -0.495f, 0.25f, p[3], p[4], p[5]);
            CosmeticModels.hdBox(m, pr, tex, light, 0.03f, -0.63f, -0.25f, 0.23f, -0.495f, 0.25f, p[3], p[4], p[5]);
            CosmeticModels.hdBox(m, pr, tex, light, -0.05f, -0.60f, -0.24f, 0.05f, -0.495f, 0.24f, p[0], p[1], p[2]);
            // Кожаный ремешок с бляхой
            CosmeticModels.hdBox(m, pr, tex, light, -0.24f, -0.535f, -0.26f, 0.24f, -0.495f, 0.26f, 45, 30, 20);
            CosmeticModels.hdBox(m, pr, tex, 15728880, -0.045f, -0.54f, -0.27f, 0.045f, -0.49f, -0.255f, p[6], p[7], p[8]);

        } else if ("TOPHAT".equals(style)) {
            // Цилиндр с широкой лентой и золотой пряжкой
            CosmeticModels.hdBox(m, pr, tex, light, -0.37f, -0.495f, -0.37f, 0.37f, -0.468f, 0.37f, p[0], p[1], p[2]);
            CosmeticModels.hdBox(m, pr, tex, light, -0.23f, -0.76f, -0.23f, 0.23f, -0.495f, 0.23f, p[0], p[1], p[2]);
            CosmeticModels.hdBox(m, pr, tex, light, -0.245f, -0.78f, -0.245f, 0.245f, -0.755f, 0.245f, p[3], p[4], p[5]);
            CosmeticModels.hdBox(m, pr, tex, 15728880, -0.24f, -0.56f, -0.24f, 0.24f, -0.495f, 0.24f, p[3], p[4], p[5]);
            CosmeticModels.hdBox(m, pr, tex, 15728880, -0.05f, -0.565f, -0.25f, 0.05f, -0.495f, -0.235f, p[6], p[7], p[8]);

        } else if ("SAMURAI_HELM".equals(style)) {
            // Самурайский шлем Кабуто с назатыльником-сикоро и золотыми рогами кувагата
            CosmeticModels.hdBox(m, pr, tex, light, -0.28f, -0.56f, -0.28f, 0.28f, -0.45f, 0.28f, p[0], p[1], p[2]);
            CosmeticModels.hdBox(m, pr, tex, light, -0.23f, -0.60f, -0.23f, 0.23f, -0.56f, 0.23f, p[3], p[4], p[5]);
            // Козырёк и назатыльник
            CosmeticModels.hdBox(m, pr, tex, light, -0.31f, -0.47f, -0.33f, 0.31f, -0.44f, -0.26f, p[3], p[4], p[5]);
            CosmeticModels.hdBox(m, pr, tex, light, -0.32f, -0.46f, -0.05f, 0.32f, -0.30f, 0.32f, p[3], p[4], p[5]);
            // Рога Кувагата + центральный герб
            CosmeticModels.hdBox(m, pr, tex, 15728880, -0.045f, -0.58f, -0.305f, 0.045f, -0.48f, -0.275f, p[6], p[7], p[8]);
            CosmeticModels.hdBox(m, pr, tex, 15728880, -0.24f, -0.72f, -0.295f, -0.04f, -0.54f, -0.275f, p[6], p[7], p[8]);
            CosmeticModels.hdBox(m, pr, tex, 15728880, 0.04f, -0.72f, -0.295f, 0.24f, -0.54f, -0.275f, p[6], p[7], p[8]);

        } else if (style.startsWith("CROWN")) {
            // Королевская корона по всему периметру головы + бархатная шапочка внутри + самоцветы
            CosmeticModels.hdBox(m, pr, tex, light, -0.23f, -0.59f, -0.23f, 0.23f, -0.49f, 0.23f, p[3], p[4], p[5]);
            CosmeticModels.hdBox(m, pr, tex, light, -0.27f, -0.555f, -0.27f, 0.27f, -0.485f, 0.27f, p[0], p[1], p[2]);
            // 8 зубцов по кругу
            float[][] spikes = {
                {-0.27f, -0.27f, -0.18f, -0.18f}, {-0.05f, -0.27f, 0.05f, -0.18f}, {0.18f, -0.27f, 0.27f, -0.18f},
                {-0.27f, 0.18f, -0.18f, 0.27f}, {-0.05f, 0.18f, 0.05f, 0.27f}, {0.18f, 0.18f, 0.27f, 0.27f},
                {-0.27f, -0.05f, -0.18f, 0.05f}, {0.18f, -0.05f, 0.27f, 0.05f}
            };
            for (int i = 0; i < spikes.length; i++) {
                float topY = (i == 1) ? -0.68f : -0.64f;
                CosmeticModels.hdBox(m, pr, tex, light, spikes[i][0], topY, spikes[i][1], spikes[i][2], -0.555f, spikes[i][3], p[0], p[1], p[2]);
            }
            // Драгоценные камни спереди и по бокам
            CosmeticModels.hdBox(m, pr, tex, 15728880, -0.035f, -0.545f, -0.282f, 0.035f, -0.495f, -0.265f, p[6], p[7], p[8]);
            CosmeticModels.hdBox(m, pr, tex, 15728880, -0.18f, -0.535f, -0.28f, -0.13f, -0.505f, -0.265f, p[6], p[7], p[8]);
            CosmeticModels.hdBox(m, pr, tex, 15728880, 0.13f, -0.535f, -0.28f, 0.18f, -0.505f, -0.265f, p[6], p[7], p[8]);

        } else if (style.startsWith("HALO")) {
            // Парящий вращающийся нимб с 8 сегментами и энергетическими лучами
            m.push();
            m.translate(0.0f, -0.64f + MathHelper.sin(age * 0.15f) * 0.02f, 0.0f);
            m.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(age * 3.0f));
            CosmeticModels.hdBox(m, pr, tex, 15728880, -0.20f, -0.018f, -0.20f, 0.20f, 0.018f, -0.15f, p[0], p[1], p[2]);
            CosmeticModels.hdBox(m, pr, tex, 15728880, -0.20f, -0.018f, 0.15f, 0.20f, 0.018f, 0.20f, p[0], p[1], p[2]);
            CosmeticModels.hdBox(m, pr, tex, 15728880, -0.20f, -0.018f, -0.15f, -0.15f, 0.018f, 0.15f, p[3], p[4], p[5]);
            CosmeticModels.hdBox(m, pr, tex, 15728880, 0.15f, -0.018f, -0.15f, 0.20f, 0.018f, 0.15f, p[3], p[4], p[5]);
            // Светящиеся кристаллы по углам нимба
            CosmeticModels.hdBox(m, pr, tex, 15728880, -0.23f, -0.03f, -0.23f, -0.18f, 0.03f, -0.18f, p[6], p[7], p[8]);
            CosmeticModels.hdBox(m, pr, tex, 15728880, 0.18f, -0.03f, -0.23f, 0.23f, 0.03f, -0.18f, p[6], p[7], p[8]);
            CosmeticModels.hdBox(m, pr, tex, 15728880, -0.23f, -0.03f, 0.18f, -0.18f, 0.03f, 0.23f, p[6], p[7], p[8]);
            CosmeticModels.hdBox(m, pr, tex, 15728880, 0.18f, -0.03f, 0.18f, 0.23f, 0.03f, 0.23f, p[6], p[7], p[8]);
            m.pop();

        } else if ("HEADPHONES".equals(style)) {
            // Игровые наушники с мягкой дужкой сверху, амбушюрами и неоновой подсветкой
            CosmeticModels.hdBox(m, pr, tex, light, -0.29f, -0.53f, -0.045f, 0.29f, -0.49f, 0.045f, p[0], p[1], p[2]);
            CosmeticModels.hdBox(m, pr, tex, light, -0.22f, -0.545f, -0.035f, 0.22f, -0.525f, 0.035f, p[3], p[4], p[5]);
            // Левая и правая дужки + чашки амбушюров
            for (int side : new int[]{-1, 1}) {
                float x1 = side < 0 ? -0.31f : 0.26f, x2 = side < 0 ? -0.26f : 0.31f;
                CosmeticModels.hdBox(m, pr, tex, light, x1, -0.51f, -0.03f, x2, -0.26f, 0.03f, p[0], p[1], p[2]);
                float cx1 = side < 0 ? -0.34f : 0.26f, cx2 = side < 0 ? -0.26f : 0.34f;
                CosmeticModels.hdBox(m, pr, tex, light, cx1, -0.33f, -0.09f, cx2, -0.19f, 0.09f, 30, 32, 42);
                float nx1 = side < 0 ? -0.352f : 0.335f, nx2 = side < 0 ? -0.335f : 0.352f;
                CosmeticModels.hdBox(m, pr, tex, 15728880, nx1, -0.30f, -0.06f, nx2, -0.22f, 0.06f, p[6], p[7], p[8]);
            }

        } else if (style.startsWith("VISOR") || "AVIATORS".equals(style)) {
            // Кибер-визор с боковыми креплениями и светящимся экраном / очки-авиаторы
            CosmeticModels.hdBox(m, pr, tex, light, -0.28f, -0.32f, -0.26f, -0.255f, -0.24f, 0.08f, p[0], p[1], p[2]);
            CosmeticModels.hdBox(m, pr, tex, light, 0.255f, -0.32f, -0.26f, 0.28f, -0.24f, 0.08f, p[0], p[1], p[2]);
            if ("AVIATORS".equals(style)) {
                CosmeticModels.hdBox(m, pr, tex, light, -0.26f, -0.335f, -0.282f, 0.26f, -0.31f, -0.265f, p[6], p[7], p[8]);
                CosmeticModels.hdBox(m, pr, tex, 15728880, -0.24f, -0.315f, -0.288f, -0.035f, -0.205f, -0.27f, p[3], p[4], p[5]);
                CosmeticModels.hdBox(m, pr, tex, 15728880, 0.035f, -0.315f, -0.288f, 0.24f, -0.205f, -0.27f, p[3], p[4], p[5]);
            } else {
                CosmeticModels.hdBox(m, pr, tex, light, -0.275f, -0.345f, -0.29f, 0.275f, -0.195f, -0.255f, p[0], p[1], p[2]);
                CosmeticModels.hdBox(m, pr, tex, 15728880, -0.245f, -0.315f, -0.302f, 0.245f, -0.225f, -0.282f, p[3], p[4], p[5]);
                CosmeticModels.hdBox(m, pr, tex, 15728880, -0.20f, -0.28f, -0.308f, 0.20f, -0.26f, -0.295f, p[6], p[7], p[8]);
            }

        } else if ("NINJA_BAND".equals(style)) {
            // Повязка ниндзя с металлической пластиной-протектором и развевающимися лентами сзади
            CosmeticModels.hdBox(m, pr, tex, light, -0.272f, -0.43f, -0.272f, 0.272f, -0.35f, 0.272f, p[0], p[1], p[2]);
            CosmeticModels.hdBox(m, pr, tex, 15728880, -0.15f, -0.422f, -0.285f, 0.15f, -0.358f, -0.27f, p[3], p[4], p[5]);
            CosmeticModels.hdBox(m, pr, tex, 15728880, -0.08f, -0.40f, -0.29f, 0.08f, -0.38f, -0.28f, p[6], p[7], p[8]);
            float flutter = MathHelper.sin(age * 0.25f) * 12.0f;
            m.push();
            m.translate(0.0f, -0.39f, 0.27f);
            m.multiply(RotationAxis.POSITIVE_X.rotationDegrees(22.0f + flutter));
            CosmeticModels.hdBox(m, pr, tex, light, -0.07f, 0.0f, 0.0f, -0.01f, 0.28f, 0.025f, p[0], p[1], p[2]);
            CosmeticModels.hdBox(m, pr, tex, light, 0.01f, 0.0f, 0.0f, 0.07f, 0.25f, 0.025f, p[3], p[4], p[5]);
            m.pop();

        } else if (style.startsWith("CAT_EARS")) {
            // Объёмные кошачьи / лисьи ушки с ободком и пушистой внутренней вставкой
            CosmeticModels.hdBox(m, pr, tex, light, -0.27f, -0.51f, -0.035f, 0.27f, -0.48f, 0.035f, 32, 32, 40);
            for (int side : new int[]{-1, 1}) {
                float baseX = side * 0.16f;
                CosmeticModels.hdBox(m, pr, tex, light, baseX - 0.085f, -0.56f, -0.045f, baseX + 0.085f, -0.49f, 0.045f, p[0], p[1], p[2]);
                CosmeticModels.hdBox(m, pr, tex, light, baseX - 0.06f, -0.62f, -0.035f, baseX + 0.06f, -0.56f, 0.035f, p[0], p[1], p[2]);
                CosmeticModels.hdBox(m, pr, tex, light, baseX - 0.032f, -0.67f, -0.025f, baseX + 0.032f, -0.62f, 0.025f, p[6], p[7], p[8]);
                // Внутренняя цветная вставка
                CosmeticModels.hdBox(m, pr, tex, 15728880, baseX - 0.045f, -0.60f, -0.052f, baseX + 0.045f, -0.50f, -0.04f, p[3], p[4], p[5]);
            }

        } else {
            // Изогнутые многосегментные рога демона / бездны / золота
            for (int side : new int[]{-1, 1}) {
                m.push();
                m.translate(side * 0.19f, -0.48f, -0.04f);
                m.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(side * 24.0f));
                m.multiply(RotationAxis.POSITIVE_X.rotationDegrees(-14.0f));
                CosmeticModels.hdBox(m, pr, tex, light, -0.055f, -0.10f, -0.055f, 0.055f, 0.02f, 0.055f, p[0], p[1], p[2]);
                m.translate(0.0f, -0.10f, 0.0f);
                m.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(-side * 18.0f));
                m.multiply(RotationAxis.POSITIVE_X.rotationDegrees(18.0f));
                CosmeticModels.hdBox(m, pr, tex, light, -0.042f, -0.11f, -0.042f, 0.042f, 0.01f, 0.042f, p[3], p[4], p[5]);
                m.translate(0.0f, -0.11f, 0.0f);
                m.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(-side * 16.0f));
                CosmeticModels.hdBox(m, pr, tex, 15728880, -0.026f, -0.10f, -0.026f, 0.026f, 0.01f, 0.026f, p[6], p[7], p[8]);
                m.pop();
            }
        }
    }
}
