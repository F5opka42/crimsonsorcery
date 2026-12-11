package com.example.crimsonsorcery.ability;

import com.example.crimsonsorcery.ModItems;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;

public class ArmorUtil {
    public static boolean hasFullSet(Player p) {
        return p.getItemBySlot(EquipmentSlot.HEAD).is(ModItems.CRIMSON_CROWN.get())
                && p.getItemBySlot(EquipmentSlot.CHEST).is(ModItems.CRIMSON_ROBE.get())
                && p.getItemBySlot(EquipmentSlot.LEGS).is(ModItems.CRIMSON_LEGGINGS.get())
                && p.getItemBySlot(EquipmentSlot.FEET).is(ModItems.CRIMSON_BOOTS.get());
    }
}
