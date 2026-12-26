package ru.mycosmetics;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.LivingEntityFeatureRendererRegistrationCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.render.entity.PlayerEntityRenderer;
import net.minecraft.client.util.InputUtil;
import net.minecraft.particle.DragonBreathParticleEffect;
import net.minecraft.particle.ParticleEffect;
import net.minecraft.particle.ParticleTypes;
import org.lwjgl.glfw.GLFW;

public class MyCosmeticsClient implements ClientModInitializer {
    private static KeyBinding openGuiKey;

    @Override
    public void onInitializeClient() {
        CosmeticConfig.load();
        TextureManager.init();

        openGuiKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
            "key.mycosmetics.open",
            InputUtil.Type.KEYSYM,
            GLFW.GLFW_KEY_RIGHT_SHIFT,
            KeyBinding.Category.MISC
        ));

        LivingEntityFeatureRendererRegistrationCallback.EVENT.register((entityType, entityRenderer, registrationHelper, context) -> {
            if (entityRenderer instanceof PlayerEntityRenderer playerRenderer) {
                registrationHelper.register(new CosmeticFeatureRenderer(playerRenderer));
            }
        });

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openGuiKey.wasPressed()) {
                client.setScreen(new CosmeticsScreen(client.currentScreen));
            }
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
            double rx = (client.world.random.nextDouble() - 0.5) * 0.7;
            double rz = (client.world.random.nextDouble() - 0.5) * 0.7;
            client.world.addParticleClient(effect, client.player.getX() + rx, client.player.getY() + 0.15, client.player.getZ() + rz, 0, 0.03, 0);
        }
    }
}
