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
        int full = 15728880;

        m.push();
        m.translate(0.0f, 0.02f, 0.14f);

        CosmeticModels.hdBox(m, pr, tex, full, -0.275f, -0.025f, -0.032f, -0.165f, 0.045f, 0.032f, p[6], p[7], p[8]);
        CosmeticModels.hdBox(m, pr, tex, full, 0.165f, -0.025f, -0.032f, 0.275f, 0.045f, 0.032f, p[6], p[7], p[8]);
        CosmeticModels.hdBox(m, pr, tex, light, -0.18f, -0.01f, -0.01f, 0.18f, 0.03f, 0.02f, p[3], p[4], p[5]);

        int segments = 12;
        float segH = 0.082f;
        float baseTilt = 14.0f;

        m.multiply(RotationAxis.POSITIVE_X.rotationDegrees(baseTilt));

        for (int i = 0; i < segments; i++) {
            float t = i / (float) segments;
            float wave = MathHelper.sin(age * 0.11f - i * 0.45f) * 2.4f;
            m.multiply(RotationAxis.POSITIVE_X.rotationDegrees(wave));

            float halfW = 0.26f + t * 0.055f;
            int r = (int) MathHelper.lerp(t, p[0], p[3]);
            int g = (int) MathHelper.lerp(t, p[1], p[4]);
            int b = (int) MathHelper.lerp(t, p[2], p[5]);

            if (customTex != null) {
                drawStrip(m, pr, customTex, light, -halfW, 0.0f, halfW, segH, t, t + 1.0f / segments, 255, 255, 255);
            } else {
                CosmeticModels.hdBox(m, pr, tex, light, -halfW, 0.0f, -0.008f, halfW, segH, 0.008f, r, g, b);
                CosmeticModels.hdBox(m, pr, tex, full, -halfW - 0.018f, 0.0f, -0.012f, -halfW, segH, 0.012f, p[6], p[7], p[8]);
                CosmeticModels.hdBox(m, pr, tex, full, halfW, 0.0f, -0.012f, halfW + 0.018f, segH, 0.012f, p[6], p[7], p[8]);

                if (i >= 4 && i <= 7) {
                    float emblemW = 0.052f * (1.0f - Math.abs(i - 5.5f) * 0.32f);
                    CosmeticModels.hdBox(m, pr, tex, full, -emblemW, 0.008f, 0.008f, emblemW, segH - 0.008f, 0.016f, p[6], p[7], p[8]);
                }
                if (i == segments - 1) {
                    CosmeticModels.hdBox(m, pr, tex, full, -halfW - 0.018f, segH, -0.014f, halfW + 0.018f, segH + 0.028f, 0.014f, p[6], p[7], p[8]);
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
