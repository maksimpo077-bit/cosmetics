package ru.mycosmetics;

import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayers;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;
import org.joml.Matrix4f;

public class CapePhysicsRenderer {
    public static void render(MatrixStack m, VertexConsumerProvider pr, String style, Identifier customTex, int light, float age, float limbDistance) {
        int[] p = CosmeticPalettes.get(style);
        Identifier tex = customTex != null ? customTex : CosmeticModels.getHdTex(style);

        m.push();
        m.translate(0.0f, 0.02f, 0.14f);

        // Плечевые застёжки-пряжки плаща
        CosmeticModels.hdBox(m, pr, tex, 15728880, -0.27f, -0.02f, -0.03f, -0.17f, 0.04f, 0.03f, p[6], p[7], p[8]);
        CosmeticModels.hdBox(m, pr, tex, 15728880, 0.17f, -0.02f, -0.03f, 0.27f, 0.04f, 0.03f, p[6], p[7], p[8]);
        CosmeticModels.hdBox(m, pr, tex, light, -0.18f, -0.01f, -0.01f, 0.18f, 0.03f, 0.02f, p[3], p[4], p[5]);

        int segments = 10;
        float segH = 0.095f;
        float baseTilt = 8.0f + limbDistance * 38.0f;

        m.multiply(RotationAxis.POSITIVE_X.rotationDegrees(baseTilt));

        for (int i = 0; i < segments; i++) {
            float t = i / (float) segments;
            float wave = MathHelper.sin(age * 0.18f - i * 0.55f) * (2.2f + limbDistance * 6.5f);
            m.multiply(RotationAxis.POSITIVE_X.rotationDegrees(wave));

            float halfW = 0.26f + t * 0.045f; // плащ слегка расширяется книзу
            int r = (int) MathHelper.lerp(t, p[0], p[3]);
            int g = (int) MathHelper.lerp(t, p[1], p[4]);
            int b = (int) MathHelper.lerp(t, p[2], p[5]);

            if (customTex != null) {
                drawStrip(m, pr, customTex, light, -halfW, 0.0f, halfW, segH, t, t + 1.0f / segments, 255, 255, 255);
            } else {
                // Основное полотно сегмента
                CosmeticModels.hdBox(m, pr, tex, light, -halfW, 0.0f, -0.008f, halfW, segH, 0.008f, r, g, b);
                // Светящаяся 3D-окантовка по левому и правому краям
                CosmeticModels.hdBox(m, pr, tex, 15728880, -halfW - 0.016f, 0.0f, -0.012f, -halfW, segH, 0.012f, p[6], p[7], p[8]);
                CosmeticModels.hdBox(m, pr, tex, 15728880, halfW, 0.0f, -0.012f, halfW + 0.016f, segH, 0.012f, p[6], p[7], p[8]);

                // Центральный гербовый узор в середине плаща
                if (i >= 3 && i <= 6) {
                    float emblemW = 0.045f * (1.0f - Math.abs(i - 4.5f) * 0.35f);
                    CosmeticModels.hdBox(m, pr, tex, 15728880, -emblemW, 0.01f, 0.008f, emblemW, segH - 0.01f, 0.015f, p[6], p[7], p[8]);
                }
                // Нижняя бахрома / кайма на последнем сегменте
                if (i == segments - 1) {
                    CosmeticModels.hdBox(m, pr, tex, 15728880, -halfW - 0.016f, segH, -0.013f, halfW + 0.016f, segH + 0.025f, 0.013f, p[6], p[7], p[8]);
                }
            }
            m.translate(0.0f, segH, 0.0f);
        }
        m.pop();
    }

    private static void drawStrip(MatrixStack matrices, VertexConsumerProvider pr, Identifier tex, int light, float x1, float y1, float x2, float y2, float v1, float v2, int r, int g, int b) {
        VertexConsumer vc = pr.getBuffer(RenderLayers.entityTranslucent(tex));
        Matrix4f m = matrices.peek().getPositionMatrix();
        vc.vertex(m, x1, y1, 0).color(r, g, b, 255).texture(0, v1).overlay(OverlayTexture.DEFAULT_UV).light(light).normal(0, 0, 1);
        vc.vertex(m, x1, y2, 0).color(r, g, b, 255).texture(0, v2).overlay(OverlayTexture.DEFAULT_UV).light(light).normal(0, 0, 1);
        vc.vertex(m, x2, y2, 0).color(r, g, b, 255).texture(1, v2).overlay(OverlayTexture.DEFAULT_UV).light(light).normal(0, 0, 1);
        vc.vertex(m, x2, y1, 0).color(r, g, b, 255).texture(1, v1).overlay(OverlayTexture.DEFAULT_UV).light(light).normal(0, 0, 1);
        vc.vertex(m, x2, y1, 0).color(r, g, b, 255).texture(1, v1).overlay(OverlayTexture.DEFAULT_UV).light(light).normal(0, 0, -1);
        vc.vertex(m, x2, y2, 0).color(r, g, b, 255).texture(1, v2).overlay(OverlayTexture.DEFAULT_UV).light(light).normal(0, 0, -1);
        vc.vertex(m, x1, y2, 0).color(r, g, b, 255).texture(0, v2).overlay(OverlayTexture.DEFAULT_UV).light(light).normal(0, 0, -1);
        vc.vertex(m, x1, y1, 0).color(r, g, b, 255).texture(0, v1).overlay(OverlayTexture.DEFAULT_UV).light(light).normal(0, 0, -1);
    }
}
