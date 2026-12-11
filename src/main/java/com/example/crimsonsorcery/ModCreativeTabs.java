package com.example.crimsonsorcery;

import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

public class ModCreativeTabs {
    public static final DeferredRegister<CreativeModeTab> TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, CrimsonSorcery.MODID);

    public static final RegistryObject<CreativeModeTab> MAIN = TABS.register("main",
            () -> CreativeModeTab.builder()
                    .title(Component.translatable("creativetab.crimsonsorcery.main"))
                    .icon(() -> new ItemStack(ModItems.CRIMSON_CROWN.get()))
                    .displayItems((params, out) -> {
                        out.accept(ModItems.CRIMSON_ESSENCE.get());
                        out.accept(ModItems.CRIMSON_CROWN.get());
                        out.accept(ModItems.CRIMSON_ROBE.get());
                        out.accept(ModItems.CRIMSON_LEGGINGS.get());
                        out.accept(ModItems.CRIMSON_BOOTS.get());
                    })
                    .build());
}
