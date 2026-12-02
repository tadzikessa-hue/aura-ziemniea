package pl.auravisuals;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.particle.ParticleEffect;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

public class AuraVisualsClient implements ClientModInitializer {
    private static final String[] NAMES = {"Biała", "Soul (niebieska)", "Ogień", "Fioletowa", "Magiczna", "Iskry"};

    private static boolean enabled = true;
    private static int style = 0;
    private static int tick = 0;

    private static KeyBinding toggleKey;
    private static KeyBinding styleKey;

    private static ParticleEffect effect(int s) {
        return switch (s) {
            case 1 -> ParticleTypes.SOUL_FIRE_FLAME;
            case 2 -> ParticleTypes.FLAME;
            case 3 -> ParticleTypes.WITCH;
            case 4 -> ParticleTypes.ENCHANT;
            case 5 -> ParticleTypes.ELECTRIC_SPARK;
            default -> ParticleTypes.END_ROD;
        };
    }

    @Override
    public void onInitializeClient() {
        toggleKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.auravisuals.toggle", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_R, "category.auravisuals"));
        styleKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.auravisuals.style", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_G, "category.auravisuals"));

        ClientTickEvents.END_CLIENT_TICK.register(this::onTick);
    }

    private void onTick(MinecraftClient client) {
        while (toggleKey.wasPressed()) {
            enabled = !enabled;
            if (client.player != null) {
                client.player.sendMessage(Text.literal("Aura: " + (enabled ? "włączona" : "wyłączona")), true);
            }
        }
        while (styleKey.wasPressed()) {
            style = (style + 1) % NAMES.length;
            if (client.player != null) {
                client.player.sendMessage(Text.literal("Styl aury: " + NAMES[style]), true);
            }
        }

        ClientWorld world = client.world;
        if (!enabled || world == null || client.player == null || client.isPaused()) return;

        tick++;
        var p = client.player;
        ParticleEffect fx = effect(style);
        double t = tick * 0.15;

        for (int i = 0; i < 3; i++) {
            double a = t + i * (Math.PI * 2 / 3);
            double r = 0.85;
            double y = p.getY() + 0.9 + 0.8 * Math.sin(t * 0.7 + i * 2.0);
            world.addParticle(fx,
                    p.getX() + Math.cos(a) * r, y, p.getZ() + Math.sin(a) * r,
                    0.0, 0.01, 0.0);
        }

        if (tick % 6 == 0) {
            for (int i = 0; i < 12; i++) {
                double a = i * (Math.PI * 2 / 12);
                world.addParticle(fx,
                        p.getX() + Math.cos(a) * 0.9, p.getY() + 0.05, p.getZ() + Math.sin(a) * 0.9,
                        0.0, 0.06, 0.0);
            }
        }
    }
}
