package com.stylestars;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.particle.v1.ParticleFactoryRegistry;
import net.fabricmc.fabric.api.particle.v1.FabricParticleTypes;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.core.Registry;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import org.lwjgl.glfw.GLFW;

public class StyleStarsMod implements ClientModInitializer {
    public static final String MOD_ID = "stylestars";

    public static SimpleParticleType STAR;
    private static KeyMapping toggleKey;
    private static boolean enabled = true;

    @Override
    public void onInitializeClient() {
        // ResourceLocation.tryParse có ở cả 1.20.1 lẫn 1.21.1 (tránh khác biệt constructor giữa 2 bản)
        STAR = FabricParticleTypes.simple();
        Registry.register(BuiltInRegistries.PARTICLE_TYPE,
                ResourceLocation.tryParse(MOD_ID + ":style_star"), STAR);
        ParticleFactoryRegistry.getInstance().register(STAR, StarParticle.Provider::new);

        toggleKey = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.stylestars.toggle", InputConstants.Type.KEYSYM,
                GLFW.GLFW_KEY_J, "key.categories.stylestars"));

        ClientTickEvents.END_CLIENT_TICK.register(StyleStarsMod::onTick);
    }

    private static void onTick(Minecraft mc) {
        while (toggleKey.consumeClick()) {
            enabled = !enabled;
            if (mc.player != null) {
                mc.player.displayClientMessage(Component.translatable(
                        enabled ? "stylestars.message.on" : "stylestars.message.off"), true);
            }
        }
        if (!enabled || mc.level == null || mc.isPaused()) return;

        boolean firstPerson = mc.options.getCameraType().isFirstPerson();
        for (AbstractClientPlayer p : mc.level.players()) {
            if (p.isInvisible() || p.isSpectator()) continue;
            if (p == mc.player && firstPerson) continue;   // không che tầm nhìn ở góc nhìn thứ nhất

            RandomSource rnd = mc.level.random;
            if (rnd.nextInt(3) != 0) continue;             // ~ 1 đợt / 3 tick
            int count = 1 + (rnd.nextInt(4) == 0 ? 1 : 0);
            for (int i = 0; i < count; i++) {
                double ang = rnd.nextDouble() * Math.PI * 2.0;
                double rad = 0.45 + rnd.nextDouble() * 0.75;
                double h = p.getBbHeight();
                double x = p.getX() + Math.cos(ang) * rad;
                double y = p.getY() + (rnd.nextDouble() * 1.15 - 0.05) * h;
                double z = p.getZ() + Math.sin(ang) * rad;
                // trôi nhẹ theo phương tiếp tuyến + hơi bay lên
                double vx = -Math.sin(ang) * 0.01 + (rnd.nextDouble() - 0.5) * 0.01;
                double vy = 0.004 + rnd.nextDouble() * 0.014;
                double vz = Math.cos(ang) * 0.01 + (rnd.nextDouble() - 0.5) * 0.01;
                mc.level.addParticle(STAR, x, y, z, vx, vy, vz);
            }
        }
    }
}
