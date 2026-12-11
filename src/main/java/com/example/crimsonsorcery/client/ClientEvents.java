package com.example.crimsonsorcery.client;

import com.example.crimsonsorcery.CrimsonSorcery;
import com.example.crimsonsorcery.ability.Ability;
import com.example.crimsonsorcery.ability.ArmorUtil;
import com.example.crimsonsorcery.network.AbilityPacket;
import com.example.crimsonsorcery.network.ModNetwork;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.lwjgl.glfw.GLFW;

public class ClientEvents {
    private static final String CATEGORY = "key.categories.crimsonsorcery";

    public static final KeyMapping HEX_KEY = new KeyMapping("key.crimsonsorcery.hex_bolt", GLFW.GLFW_KEY_R, CATEGORY);
    public static final KeyMapping WAVE_KEY = new KeyMapping("key.crimsonsorcery.wave", GLFW.GLFW_KEY_G, CATEGORY);
    public static final KeyMapping FLIGHT_KEY = new KeyMapping("key.crimsonsorcery.flight", GLFW.GLFW_KEY_V, CATEGORY);
    public static final KeyMapping BARRIER_KEY = new KeyMapping("key.crimsonsorcery.barrier", GLFW.GLFW_KEY_B, CATEGORY);
    public static final KeyMapping WARP_KEY = new KeyMapping("key.crimsonsorcery.warp", GLFW.GLFW_KEY_Z, CATEGORY);

    @Mod.EventBusSubscriber(modid = CrimsonSorcery.MODID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
    public static class ModBus {
        @SubscribeEvent
        public static void registerKeys(RegisterKeyMappingsEvent event) {
            event.register(HEX_KEY);
            event.register(WAVE_KEY);
            event.register(FLIGHT_KEY);
            event.register(BARRIER_KEY);
            event.register(WARP_KEY);
        }
    }

    @Mod.EventBusSubscriber(modid = CrimsonSorcery.MODID, value = Dist.CLIENT)
    public static class ForgeBus {
        @SubscribeEvent
        public static void onClientTick(TickEvent.ClientTickEvent event) {
            if (event.phase != TickEvent.Phase.END) return;
            Minecraft mc = Minecraft.getInstance();
            if (mc.player == null || !ArmorUtil.hasFullSet(mc.player)) {
                // сбрасываем накопленные нажатия, чтобы они не "стреляли" после надевания костюма
                while (HEX_KEY.consumeClick()) { }
                while (WAVE_KEY.consumeClick()) { }
                while (FLIGHT_KEY.consumeClick()) { }
                while (BARRIER_KEY.consumeClick()) { }
                while (WARP_KEY.consumeClick()) { }
                return;
            }
            while (HEX_KEY.consumeClick()) send(Ability.HEX_BOLT);
            while (WAVE_KEY.consumeClick()) send(Ability.TELEKINETIC_WAVE);
            while (FLIGHT_KEY.consumeClick()) send(Ability.FLIGHT);
            while (BARRIER_KEY.consumeClick()) send(Ability.CHAOS_BARRIER);
            while (WARP_KEY.consumeClick()) send(Ability.REALITY_WARP);
        }

        private static void send(Ability a) {
            ModNetwork.CHANNEL.sendToServer(new AbilityPacket(a));
        }
    }
}
