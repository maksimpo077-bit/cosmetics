package ru.mycosmetics;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.LivingEntityFeatureRendererRegistrationCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.entity.PlayerEntityRenderer;
import net.minecraft.particle.DragonBreathParticleEffect;
import net.minecraft.particle.ParticleEffect;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.util.math.MathHelper;

public class MyCosmeticsClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        CosmeticConfig.load();
        TextureManager.init();

        LivingEntityFeatureRendererRegistrationCallback.EVENT.register((entityType, entityRenderer, registrationHelper, context) -> {
            if (entityRenderer instanceof PlayerEntityRenderer playerRenderer) {
                registrationHelper.register(new CosmeticFeatureRenderer(playerRenderer));
            }
        });

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.player != null && client.world != null) {
                spawnTrailParticles(client);
            }
        });
    }

    private void spawnTrailParticles(MinecraftClient client) {
        String t = CosmeticConfig.INSTANCE.trailType;
        if (t == null || "NONE".equals(t)) return;
        ParticleEffect effect = switch (t) {
            case "HEART" -> ParticleTypes.HEART;
            case "FLAME" -> ParticleTypes.FLAME;
            case "SNOWFLAKE" -> ParticleTypes.SNOWFLAKE;
            case "PORTAL" -> ParticleTypes.PORTAL;
            case "SPARKLE" -> ParticleTypes.END_ROD;
            case "SMOKE" -> ParticleTypes.LARGE_SMOKE;
            case "NOTES" -> ParticleTypes.NOTE;
            case "TOTEM" -> ParticleTypes.TOTEM_OF_UNDYING;
            case "SOUL" -> ParticleTypes.SOUL_FIRE_FLAME;
            case "WATER" -> ParticleTypes.DRIPPING_WATER;
            case "LAVA" -> ParticleTypes.DRIPPING_LAVA;
            case "SLIME_PART" -> ParticleTypes.ITEM_SLIME;
            case "CHERRY" -> ParticleTypes.CHERRY_LEAVES;
            case "END_ROD" -> ParticleTypes.END_ROD;
            case "DRAGON_BREATH" -> DragonBreathParticleEffect.of(ParticleTypes.DRAGON_BREATH, 1.0f);
            case "ENCHANT" -> ParticleTypes.ENCHANT;
            case "CRIT" -> ParticleTypes.CRIT;
            case "HAPPY" -> ParticleTypes.HAPPY_VILLAGER;
            case "WITCH" -> ParticleTypes.WITCH;
            case "CLOUD" -> ParticleTypes.CLOUD;
            default -> null;
        };
        if (effect != null && client.player.age % 2 == 0) {
            float angle = client.player.age * 0.22f;
            double rad = 0.58;
            double px = client.player.getX() + MathHelper.cos(angle) * rad;
            double pz = client.player.getZ() + MathHelper.sin(angle) * rad;
            double py = client.player.getY() + 0.12 + (client.world.random.nextDouble() * 0.35);
            client.world.addParticleClient(effect, px, py, pz, 0.0, 0.035, 0.0);
        }
    }
}
