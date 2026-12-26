package ru.mycosmetics;

import net.minecraft.client.model.Dilation;
import net.minecraft.client.model.ModelData;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.model.ModelPartBuilder;
import net.minecraft.client.model.ModelPartData;
import net.minecraft.client.model.ModelTransform;
import net.minecraft.client.model.TexturedModelData;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.feature.FeatureRenderer;
import net.minecraft.client.render.entity.feature.FeatureRendererContext;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;

public class CosmeticFeatureRenderer extends FeatureRenderer<PlayerEntity, PlayerEntityModel<PlayerEntity>> {
    private static final ModelPart WINGS_ROOT = createWingsData().createModel();
    private static final ModelPart LEFT_INNER = WINGS_ROOT.getChild("left_wing").getChild("left_inner");
    private static final ModelPart LEFT_MID = LEFT_INNER.getChild("left_mid");
    private static final ModelPart LEFT_OUTER = LEFT_MID.getChild("left_outer");
    private static final ModelPart RIGHT_INNER = WINGS_ROOT.getChild("right_wing").getChild("right_inner");
    private static final ModelPart RIGHT_MID = RIGHT_INNER.getChild("right_mid");
    private static final ModelPart RIGHT_OUTER = RIGHT_MID.getChild("right_outer");

    private static final ModelPart BACK_PACK = box(10, 12, 5);
    private static final ModelPart BACK_BLADE = box(3, 22, 2);
    private static final ModelPart CAPE_MESH = box(10, 16, 1);
    private static final ModelPart HEAD_CROWN = box(10, 4, 10);
    private static final ModelPart HEAD_HORN = box(2, 7, 2);
    private static final ModelPart NECK_RING = box(9, 2, 9);
    private static final ModelPart NECK_GEM = box(3, 3, 2);
    private static final ModelPart BELT_BAND = box(9, 3, 5);
    private static final ModelPart BELT_SIDE = box(2, 7, 3);
    private static final ModelPart PET_BODY = box(6, 6, 6);
    private static final ModelPart PET_WING = box(5, 3, 1);
    private static final ModelPart EFFECT_SHARD = box(2, 2, 2);

    public CosmeticFeatureRenderer(FeatureRendererContext<PlayerEntity, PlayerEntityModel<PlayerEntity>> ctx) {
        super(ctx);
    }

    private static ModelPart box(float w, float h, float d) {
        ModelData data = new ModelData();
        data.getRoot().addChild("b",
            ModelPartBuilder.create().uv(0, 0).cuboid(-w / 2f, -h / 2f, -d / 2f, w, h, d, new Dilation(0.01f)),
            ModelTransform.NONE);
        return TexturedModelData.of(data, 256, 256).createModel();
    }

    private static TexturedModelData createWingsData() {
        ModelData data = new ModelData();
        ModelPartData root = data.getRoot();
        Dilation dil = new Dilation(0.02f);

        ModelPartData lw = root.addChild("left_wing", ModelPartBuilder.create(), ModelTransform.pivot(1.5f, 2.0f, 2.4f));
        ModelPartData li = lw.addChild("left_inner",
            ModelPartBuilder.create().uv(0, 0).cuboid(0.0f, -3.0f, -1.4f, 14.0f, 12.0f, 2.8f, dil),
            ModelTransform.NONE);
        ModelPartData lm = li.addChild("left_mid",
            ModelPartBuilder.create().uv(0, 256).cuboid(0.0f, -2.0f, -1.1f, 16.0f, 14.0f, 2.2f, dil),
            ModelTransform.of(13.0f, -1.0f, 0.0f, 0.0f, 0.0f, 0.0f));
        lm.addChild("left_outer",
            ModelPartBuilder.create().uv(0, 512).cuboid(0.0f, -1.0f, -0.8f, 14.0f, 10.0f, 1.6f, dil),
            ModelTransform.of(15.0f, -1.0f, 0.0f, 0.0f, 0.0f, 0.0f));

        ModelPartData rw = root.addChild("right_wing", ModelPartBuilder.create(), ModelTransform.pivot(-1.5f, 2.0f, 2.4f));
        ModelPartData ri = rw.addChild("right_inner",
            ModelPartBuilder.create().uv(0, 0).mirrored().cuboid(-14.0f, -3.0f, -1.4f, 14.0f, 12.0f, 2.8f, dil),
            ModelTransform.NONE);
        ModelPartData rm = ri.addChild("right_mid",
            ModelPartBuilder.create().uv(0, 256).mirrored().cuboid(-16.0f, -2.0f, -1.1f, 16.0f, 14.0f, 2.2f, dil),
            ModelTransform.of(-13.0f, -1.0f, 0.0f, 0.0f, 0.0f, 0.0f));
        rm.addChild("right_outer",
            ModelPartBuilder.create().uv(0, 512).mirrored().cuboid(-14.0f, -1.0f, -0.8f, 14.0f, 10.0f, 1.6f, dil),
            ModelTransform.of(-15.0f, -1.0f, 0.0f, 0.0f, 0.0f, 0.0f));

        return TexturedModelData.of(data, 1024, 1024);
    }

    @Override
    public void render(MatrixStack matrices, VertexConsumerProvider consumers, int light,
                       PlayerEntity player, float limbAngle, float limbDistance, float tickDelta,
                       float animationProgress, float headYaw, float headPitch) {
        CosmeticConfig.State state = CosmeticConfig.get();
        float time = state.animationsEnabled ? (player.age + tickDelta) : 0f;

        for (CosmeticPalettes.Slot slot : CosmeticPalettes.Slot.values()) {
            String id = state.equipped.get(slot);
            CosmeticPalettes.ItemDef item = CosmeticPalettes.find(slot, id);
            if (item == null) continue;

            Identifier baseTex = TextureManager.getBaseTexture(item);
            if (baseTex == null) continue;

            VertexConsumer baseVc = consumers.getBuffer(RenderLayer.getEntityTranslucent(baseTex));
            Identifier glowTex = TextureManager.getGlowTexture(item);
            VertexConsumer glowVc = glowTex != null
                ? consumers.getBuffer(RenderLayer.getEntityTranslucentEmissive(glowTex))
                : null;

            matrices.push();
            if (slot == CosmeticPalettes.Slot.HEAD) {
                getContextModel().head.rotate(matrices);
            } else if (slot != CosmeticPalettes.Slot.PETS && slot != CosmeticPalettes.Slot.EFFECTS) {
                getContextModel().body.rotate(matrices);
            }

            renderItem3D(item, matrices, baseVc, glowVc, light, OverlayTexture.DEFAULT_UV, time, player.isFallFlying(), limbDistance);
            matrices.pop();
        }
    }

    public static void renderItem3D(CosmeticPalettes.ItemDef item, MatrixStack m, VertexConsumer baseVc,
                                    VertexConsumer glowVc, int light, int overlay,
                                    float time, boolean gliding, float moveSpeed) {
        if (item.slot() == CosmeticPalettes.Slot.WINGS) {
            float amp = gliding ? 0.72f : 0.34f + Math.min(0.25f, moveSpeed * 0.4f);
            float freq = gliding ? 0.32f : 0.14f;
            float flap = MathHelper.sin(time * freq) * amp;
            float waveMid = MathHelper.cos(time * freq - 0.6f) * 0.25f;
            float waveOuter = MathHelper.cos(time * freq - 1.2f) * 0.35f;

            LEFT_INNER.yaw = 0.42f + flap;
            LEFT_INNER.roll = -0.16f - flap * 0.35f;
            LEFT_MID.yaw = -0.34f + waveMid;
            LEFT_OUTER.yaw = -0.24f + waveOuter;

            RIGHT_INNER.yaw = -(0.42f + flap);
            RIGHT_INNER.roll = 0.16f + flap * 0.35f;
            RIGHT_MID.yaw = 0.34f - waveMid;
            RIGHT_OUTER.yaw = 0.24f - waveOuter;

            m.push();
            m.multiply(RotationAxis.POSITIVE_X.rotationDegrees(180f));
            m.translate(0.0, -0.78, -0.16);
            float s = 0.0625f * (item.shapeVariant() == 2 ? 1.05f : 1.18f);
            m.scale(s, s, s);
            drawBoth(WINGS_ROOT, m, baseVc, glowVc, light, overlay);
            m.pop();
            return;
        }

        float s = 0.0625f;
        m.push();
        m.scale(s, s, s);

        switch (item.slot()) {
            case BACK -> {
                m.translate(0.0, 5.5, 3.6);
                if (item.shapeVariant() == 0) {
                    m.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(38f + MathHelper.sin(time * 0.08f) * 2f));
                    drawBoth(BACK_BLADE, m, baseVc, glowVc, light, overlay);
                } else if (item.shapeVariant() == 2) {
                    m.multiply(RotationAxis.POSITIVE_Z.rotation(time * 0.04f));
                    drawBoth(BACK_BLADE, m, baseVc, glowVc, light, overlay);
                    m.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(90f));
                    drawBoth(BACK_BLADE, m, baseVc, glowVc, light, overlay);
                } else {
                    m.translate(0.0, MathHelper.sin(time * 0.1f) * 0.25f, 0.0);
                    drawBoth(BACK_PACK, m, baseVc, glowVc, light, overlay);
                }
            }
            case CAPE -> {
                m.translate(0.0, 8.0, 2.4);
                float sway = 0.14f + Math.min(0.65f, moveSpeed * 0.55f) + MathHelper.sin(time * 0.1f) * 0.05f;
                m.multiply(RotationAxis.POSITIVE_X.rotation(sway));
                drawBoth(CAPE_MESH, m, baseVc, glowVc, light, overlay);
            }
            case HEAD -> {
                if (item.shapeVariant() == 1) {
                    m.translate(0.0, -9.8 + MathHelper.sin(time * 0.1f) * 0.35f, 0.0);
                    m.multiply(RotationAxis.POSITIVE_Y.rotation(time * 0.05f));
                    drawBoth(HEAD_CROWN, m, baseVc, glowVc, light, overlay);
                } else if (item.shapeVariant() == 2) {
                    for (int side : new int[]{-1, 1}) {
                        m.push();
                        m.translate(side * 4.2, -9.2, -1.0);
                        m.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(side * 22f));
                        drawBoth(HEAD_HORN, m, baseVc, glowVc, light, overlay);
                        m.pop();
                    }
                } else {
                    m.translate(0.0, -8.5, 0.0);
                    drawBoth(HEAD_CROWN, m, baseVc, glowVc, light, overlay);
                }
            }
            case NECK -> {
                m.translate(0.0, 0.6, 0.0);
                drawBoth(NECK_RING, m, baseVc, glowVc, light, overlay);
                m.translate(0.0, 1.5, -4.6);
                m.multiply(RotationAxis.POSITIVE_Y.rotation(MathHelper.sin(time * 0.08f) * 0.2f));
                drawBoth(NECK_GEM, m, baseVc, glowVc, light, overlay);
            }
            case BELT -> {
                m.translate(0.0, 11.2, 0.0);
                drawBoth(BELT_BAND, m, baseVc, glowVc, light, overlay);
                m.translate(5.2, 1.5, 0.0);
                m.multiply(RotationAxis.POSITIVE_X.rotation(MathHelper.sin(time * 0.12f) * 0.12f));
                drawBoth(BELT_SIDE, m, baseVc, glowVc, light, overlay);
            }
            case PETS -> {
                double orbit = time * 0.06;
                m.translate(Math.cos(orbit) * 14.0, -8.0 + MathHelper.sin(time * 0.14f) * 2.0, Math.sin(orbit) * 14.0);
                m.multiply(RotationAxis.POSITIVE_Y.rotation((float) -orbit));
                drawBoth(PET_BODY, m, baseVc, glowVc, light, overlay);
                for (int side : new int[]{-1, 1}) {
                    m.push();
                    m.translate(side * 4.5, -1.0, 0.0);
                    m.multiply(RotationAxis.POSITIVE_Z.rotation(side * MathHelper.sin(time * 0.35f) * 0.6f));
                    drawBoth(PET_WING, m, baseVc, glowVc, light, overlay);
                    m.pop();
                }
            }
            case EFFECTS -> {
                for (int i = 0; i < 6; i++) {
                    double a = time * 0.08 + i * (Math.PI / 3.0);
                    float yOff = 2.0f + (float) Math.sin(time * 0.12 + i) * 6.0f;
                    m.push();
                    m.translate(Math.cos(a) * 11.5, yOff, Math.sin(a) * 11.5);
                    m.multiply(RotationAxis.POSITIVE_Y.rotation(time * 0.15f + i));
                    m.multiply(RotationAxis.POSITIVE_X.rotation(time * 0.12f));
                    drawBoth(EFFECT_SHARD, m, baseVc, glowVc, light, overlay);
                    m.pop();
                }
            }
            case WINGS -> {
            }
        }
        m.pop();
    }

    private static void drawBoth(ModelPart part, MatrixStack m, VertexConsumer baseVc, VertexConsumer glowVc, int light, int overlay) {
        part.render(m, baseVc, light, overlay, 0xFFFFFFFF);
        if (glowVc != null) {
            part.render(m, glowVc, 0xF000F0, overlay, 0xFFFFFFFF);
        }
    }
}
