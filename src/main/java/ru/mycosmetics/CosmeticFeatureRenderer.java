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
import net.minecraft.client.render.RenderLayers;
import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.client.render.entity.feature.FeatureRenderer;
import net.minecraft.client.render.entity.feature.FeatureRendererContext;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import net.minecraft.client.render.entity.state.PlayerEntityRenderState;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;

public class CosmeticFeatureRenderer extends FeatureRenderer<PlayerEntityRenderState, PlayerEntityModel> {
    private static final ModelPart WINGS_ROOT = createWingsData().createModel();
    private static final ModelPart LEFT_INNER = WINGS_ROOT.getChild("left_wing").getChild("left_inner");
    private static final ModelPart LEFT_MID = LEFT_INNER.getChild("left_mid");
    private static final ModelPart LEFT_OUTER = LEFT_MID.getChild("left_outer");
    private static final ModelPart RIGHT_INNER = WINGS_ROOT.getChild("right_wing").getChild("right_inner");
    private static final ModelPart RIGHT_MID = RIGHT_INNER.getChild("right_mid");
    private static final ModelPart RIGHT_OUTER = RIGHT_MID.getChild("right_outer");

    private static final ModelPart BACK_PACK = box(8, 10, 4);
    private static final ModelPart BACK_BLADE = box(2.5f, 20, 1.5f);
    private static final ModelPart CAPE_MESH = box(10, 16, 1);
    private static final ModelPart HEAD_CROWN = box(8.5f, 3.2f, 8.5f);
    private static final ModelPart HEAD_HORN = box(1.8f, 6.5f, 1.8f);
    private static final ModelPart NECK_RING = box(8.6f, 1.8f, 8.6f);
    private static final ModelPart NECK_GEM = box(2.6f, 2.6f, 1.8f);
    private static final ModelPart BELT_BAND = box(8.8f, 2.6f, 4.8f);
    private static final ModelPart BELT_SIDE = box(1.8f, 6.2f, 2.6f);
    private static final ModelPart PET_BODY = box(6, 6, 6);
    private static final ModelPart PET_WING = box(4.5f, 2.5f, 1);
    private static final ModelPart EFFECT_SHARD = box(1.8f, 1.8f, 1.8f);

    public CosmeticFeatureRenderer(FeatureRendererContext<PlayerEntityRenderState, PlayerEntityModel> ctx) {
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
        Dilation dil = new Dilation(0.01f);

        // Шарниры у лопаток: тело игрока в модельных единицах ~[-4..4] по X, [0..12] по Y, [-2..2] по Z
        ModelPartData lw = root.addChild("left_wing", ModelPartBuilder.create(), ModelTransform.of(1.6f, 3.6f, 2.2f, 0f, 0f, 0f));
        ModelPartData li = lw.addChild("left_inner",
            ModelPartBuilder.create().uv(0, 0).cuboid(0.0f, -2.5f, -0.8f, 12.0f, 10.0f, 1.6f, dil),
            ModelTransform.NONE);
        ModelPartData lm = li.addChild("left_mid",
            ModelPartBuilder.create().uv(0, 256).cuboid(0.0f, -2.0f, -0.7f, 14.0f, 12.0f, 1.4f, dil),
            ModelTransform.of(11.4f, -0.6f, 0.0f, 0f, 0f, 0f));
        lm.addChild("left_outer",
            ModelPartBuilder.create().uv(0, 512).cuboid(0.0f, -1.0f, -0.6f, 12.0f, 8.5f, 1.2f, dil),
            ModelTransform.of(13.2f, -0.5f, 0.0f, 0f, 0f, 0f));

        ModelPartData rw = root.addChild("right_wing", ModelPartBuilder.create(), ModelTransform.of(-1.6f, 3.6f, 2.2f, 0f, 0f, 0f));
        ModelPartData ri = rw.addChild("right_inner",
            ModelPartBuilder.create().uv(0, 0).mirrored().cuboid(-12.0f, -2.5f, -0.8f, 12.0f, 10.0f, 1.6f, dil),
            ModelTransform.NONE);
        ModelPartData rm = ri.addChild("right_mid",
            ModelPartBuilder.create().uv(0, 256).mirrored().cuboid(-14.0f, -2.0f, -0.7f, 14.0f, 12.0f, 1.4f, dil),
            ModelTransform.of(-11.4f, -0.6f, 0.0f, 0f, 0f, 0f));
        rm.addChild("right_outer",
            ModelPartBuilder.create().uv(0, 512).mirrored().cuboid(-12.0f, -1.0f, -0.6f, 12.0f, 8.5f, 1.2f, dil),
            ModelTransform.of(-13.2f, -0.5f, 0.0f, 0f, 0f, 0f));

        return TexturedModelData.of(data, 1024, 1024);
    }

    @Override
    public void render(MatrixStack matrices, OrderedRenderCommandQueue queue, int light,
                       PlayerEntityRenderState state, float yaw, float pitch) {
        CosmeticConfig.State cfg = CosmeticConfig.get();
        float time = cfg.animationsEnabled ? state.age : 0f;
        boolean gliding = state.glidingTicks > 0;
        float moveSpeed = state.limbSwingAmplitude;

        for (CosmeticPalettes.Slot slot : CosmeticPalettes.Slot.values()) {
            String id = cfg.equipped.get(slot);
            CosmeticPalettes.ItemDef item = CosmeticPalettes.find(slot, id);
            if (item == null) continue;

            Identifier baseTex = TextureManager.getBaseTexture(item);
            if (baseTex == null) continue;

            RenderLayer baseLayer = RenderLayers.entityTranslucent(baseTex);
            Identifier glowTex = TextureManager.getGlowTexture(item);
            RenderLayer glowLayer = glowTex != null ? RenderLayers.entityTranslucent(glowTex) : null;

            matrices.push();
            if (slot == CosmeticPalettes.Slot.HEAD) {
                getContextModel().head.applyTransform(matrices);
            } else if (slot == CosmeticPalettes.Slot.PETS) {
                // Питомец бежит за игроком по земле сзади/сбоку, не привязываясь к плечу
                float followDist = 1.35f + Math.min(0.65f, moveSpeed * 0.7f);
                float sideWave = MathHelper.sin(time * 0.14f) * 0.42f;
                float hop = Math.abs(MathHelper.sin(time * (0.18f + moveSpeed * 0.55f))) * (0.12f + moveSpeed * 0.25f);
                matrices.translate(sideWave, 1.18f - hop, -followDist);
            } else if (slot != CosmeticPalettes.Slot.EFFECTS) {
                getContextModel().body.applyTransform(matrices);
            }

            enqueueItem3D(item, matrices, queue, baseLayer, glowLayer, light, OverlayTexture.DEFAULT_UV, time, gliding, moveSpeed);
            matrices.pop();
        }
    }

    public static void enqueueItem3D(CosmeticPalettes.ItemDef item, MatrixStack m, OrderedRenderCommandQueue queue,
                                     RenderLayer baseLayer, RenderLayer glowLayer, int light, int overlay,
                                     float time, boolean gliding, float moveSpeed) {
        if (item.slot() == CosmeticPalettes.Slot.WINGS) {
            float amp = gliding ? 0.68f : 0.26f + Math.min(0.25f, moveSpeed * 0.4f);
            float freq = gliding ? 0.30f : 0.14f;
            float flap = MathHelper.sin(time * freq) * amp;
            float waveMid = MathHelper.cos(time * freq - 0.55f) * 0.22f;
            float waveOuter = MathHelper.cos(time * freq - 1.1f) * 0.30f;

            LEFT_INNER.yaw = 0.38f + flap;
            LEFT_INNER.roll = -0.14f - flap * 0.3f;
            LEFT_MID.yaw = -0.32f + waveMid;
            LEFT_OUTER.yaw = -0.22f + waveOuter;

            RIGHT_INNER.yaw = -(0.38f + flap);
            RIGHT_INNER.roll = 0.14f + flap * 0.3f;
            RIGHT_MID.yaw = 0.32f - waveMid;
            RIGHT_OUTER.yaw = 0.22f - waveOuter;

            m.push();
            m.translate(0.0, 0.08, 0.06);
            float s = 0.0625f * (item.shapeVariant() == 2 ? 0.96f : 1.05f);
            m.scale(s, s, s);
            enqueuePart(WINGS_ROOT, m, queue, baseLayer, glowLayer, light, overlay);
            m.pop();
            return;
        }

        float s = 0.0625f;
        m.push();
        m.scale(s, s, s);

        switch (item.slot()) {
            case BACK -> {
                m.translate(0.0, 5.8, 4.2);
                if (item.shapeVariant() == 0) {
                    m.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(35f + MathHelper.sin(time * 0.08f) * 2f));
                    enqueuePart(BACK_BLADE, m, queue, baseLayer, glowLayer, light, overlay);
                } else if (item.shapeVariant() == 2) {
                    m.multiply(RotationAxis.POSITIVE_Z.rotation(time * 0.04f));
                    enqueuePart(BACK_BLADE, m, queue, baseLayer, glowLayer, light, overlay);
                    m.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(90f));
                    enqueuePart(BACK_BLADE, m, queue, baseLayer, glowLayer, light, overlay);
                } else {
                    m.translate(0.0, MathHelper.sin(time * 0.1f) * 0.2f, 0.0);
                    enqueuePart(BACK_PACK, m, queue, baseLayer, glowLayer, light, overlay);
                }
            }
            case CAPE -> {
                m.translate(0.0, 8.2, 2.5);
                float sway = 0.16f + Math.min(0.65f, moveSpeed * 0.65f) + MathHelper.sin(time * 0.12f) * 0.06f;
                m.multiply(RotationAxis.POSITIVE_X.rotation(sway));
                m.translate(0.0, -7.5, 0.0);
                enqueuePart(CAPE_MESH, m, queue, baseLayer, glowLayer, light, overlay);
            }
            case HEAD -> {
                if (item.shapeVariant() == 1) {
                    m.translate(0.0, -10.8 + MathHelper.sin(time * 0.1f) * 0.35f, 0.0);
                    m.multiply(RotationAxis.POSITIVE_Y.rotation(time * 0.05f));
                    enqueuePart(HEAD_CROWN, m, queue, baseLayer, glowLayer, light, overlay);
                } else if (item.shapeVariant() == 2) {
                    for (int side : new int[]{-1, 1}) {
                        m.push();
                        m.translate(side * 4.0, -9.8, -0.6);
                        m.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(side * 24f));
                        enqueuePart(HEAD_HORN, m, queue, baseLayer, glowLayer, light, overlay);
                        m.pop();
                    }
                } else {
                    m.translate(0.0, -8.8, 0.0);
                    enqueuePart(HEAD_CROWN, m, queue, baseLayer, glowLayer, light, overlay);
                }
            }
            case NECK -> {
                m.translate(0.0, 0.6, 0.0);
                enqueuePart(NECK_RING, m, queue, baseLayer, glowLayer, light, overlay);
                m.translate(0.0, 1.4, -2.5);
                m.multiply(RotationAxis.POSITIVE_Y.rotation(MathHelper.sin(time * 0.08f) * 0.2f));
                enqueuePart(NECK_GEM, m, queue, baseLayer, glowLayer, light, overlay);
            }
            case BELT -> {
                m.translate(0.0, 11.2, 0.0);
                enqueuePart(BELT_BAND, m, queue, baseLayer, glowLayer, light, overlay);
                m.translate(4.8, 1.2, 0.0);
                m.multiply(RotationAxis.POSITIVE_X.rotation(MathHelper.sin(time * 0.12f) * 0.12f));
                enqueuePart(BELT_SIDE, m, queue, baseLayer, glowLayer, light, overlay);
            }
            case PETS -> {
                float runLean = Math.min(0.45f, moveSpeed * 0.45f);
                m.multiply(RotationAxis.POSITIVE_X.rotation(runLean));
                m.multiply(RotationAxis.POSITIVE_Y.rotation(MathHelper.sin(time * 0.14f) * 0.25f));
                enqueuePart(PET_BODY, m, queue, baseLayer, glowLayer, light, overlay);
                for (int side : new int[]{-1, 1}) {
                    m.push();
                    m.translate(side * 4.2, -0.5, 0.0);
                    m.multiply(RotationAxis.POSITIVE_Z.rotation(side * MathHelper.sin(time * 0.35f) * 0.55f));
                    enqueuePart(PET_WING, m, queue, baseLayer, glowLayer, light, overlay);
                    m.pop();
                }
            }
            case EFFECTS -> {
                for (int i = 0; i < 6; i++) {
                    double a = time * 0.08 + i * (Math.PI / 3.0);
                    float yOff = 10.0f + (float) Math.sin(time * 0.12 + i) * 5.0f;
                    m.push();
                    m.translate(Math.cos(a) * 11.5, yOff, Math.sin(a) * 11.5);
                    m.multiply(RotationAxis.POSITIVE_Y.rotation(time * 0.15f + i));
                    m.multiply(RotationAxis.POSITIVE_X.rotation(time * 0.12f));
                    enqueuePart(EFFECT_SHARD, m, queue, baseLayer, glowLayer, light, overlay);
                    m.pop();
                }
            }
            case WINGS -> {
            }
        }
        m.pop();
    }

    private static void enqueuePart(ModelPart part, MatrixStack m, OrderedRenderCommandQueue queue,
                                    RenderLayer baseLayer, RenderLayer glowLayer, int light, int overlay) {
        queue.submitModelPart(part, m, baseLayer, light, overlay, null);
        if (glowLayer != null) {
            queue.submitModelPart(part, m, glowLayer, 0xF000F0, overlay, null);
        }
    }
}
