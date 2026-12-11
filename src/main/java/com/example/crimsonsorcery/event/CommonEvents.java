package com.example.crimsonsorcery.event;

import com.example.crimsonsorcery.CrimsonSorcery;
import com.example.crimsonsorcery.ability.AbilityHandler;
import com.example.crimsonsorcery.ability.ArmorUtil;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.player.Abilities;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingFallEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = CrimsonSorcery.MODID)
public class CommonEvents {

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || event.player.level().isClientSide) return;
        Player p = event.player;
        CompoundTag data = p.getPersistentData();
        Abilities ab = p.getAbilities();

        boolean set = ArmorUtil.hasFullSet(p);
        boolean wants = data.getBoolean(AbilityHandler.FLIGHT_WANTED);
        boolean granted = data.getBoolean(AbilityHandler.FLIGHT_GRANTED);
        boolean survival = !p.isCreative() && !p.isSpectator();

        if (set && wants && !granted && survival) {
            ab.mayfly = true;
            ab.setFlyingSpeed(0.07F);
            data.putBoolean(AbilityHandler.FLIGHT_GRANTED, true);
            p.onUpdateAbilities();
        } else if (granted && (!set || !wants)) {
            if (survival) {
                ab.mayfly = false;
                ab.flying = false;
            }
            ab.setFlyingSpeed(0.05F);
            data.putBoolean(AbilityHandler.FLIGHT_GRANTED, false);
            p.onUpdateAbilities();
        }
    }

    /** Костюм полностью гасит урон от падения. */
    @SubscribeEvent
    public static void onFall(LivingFallEvent event) {
        if (event.getEntity() instanceof Player p && ArmorUtil.hasFullSet(p)) {
            event.setCanceled(true);
        }
    }
}
