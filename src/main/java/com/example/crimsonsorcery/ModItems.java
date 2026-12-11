package com.example.crimsonsorcery;

import com.example.crimsonsorcery.item.CrimsonArmorItem;
import com.example.crimsonsorcery.item.CrimsonArmorMaterial;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModItems {
    public static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, CrimsonSorcery.MODID);

    public static final RegistryObject<Item> CRIMSON_ESSENCE = ITEMS.register("crimson_essence",
            () -> new Item(new Item.Properties().rarity(Rarity.RARE)));

    public static final RegistryObject<Item> CRIMSON_CROWN = ITEMS.register("crimson_crown",
            () -> new CrimsonArmorItem(CrimsonArmorMaterial.CRIMSON, ArmorItem.Type.HELMET));
    public static final RegistryObject<Item> CRIMSON_ROBE = ITEMS.register("crimson_robe",
            () -> new CrimsonArmorItem(CrimsonArmorMaterial.CRIMSON, ArmorItem.Type.CHESTPLATE));
    public static final RegistryObject<Item> CRIMSON_LEGGINGS = ITEMS.register("crimson_leggings",
            () -> new CrimsonArmorItem(CrimsonArmorMaterial.CRIMSON, ArmorItem.Type.LEGGINGS));
    public static final RegistryObject<Item> CRIMSON_BOOTS = ITEMS.register("crimson_boots",
            () -> new CrimsonArmorItem(CrimsonArmorMaterial.CRIMSON, ArmorItem.Type.BOOTS));
}
