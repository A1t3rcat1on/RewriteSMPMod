package com.rewritesmp.mod;

import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.FishingRodItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;

public final class RWItems {
    public static final Item WIND_CHARGE_ROD = register("wind_charge_rod");
    public static final Item MOB_SPAWNER_ROD = register("mob_spawner_rod");
    public static final Item PORTAL_LINK_ROD = register("portal_link_rod");

    private RWItems() {}

    private static Item register(String path) {
        Identifier id = Identifier.fromNamespaceAndPath(RewriteSMPMod.MOD_ID, path);
        ResourceKey<Item> key = ResourceKey.create(Registries.ITEM, id);
        Item.Properties properties = new Item.Properties().setId(key).durability(64);
        Item item = new FishingRodItem(properties);
        return Registry.register(BuiltInRegistries.ITEM, key, item);
    }

    public static boolean hasRodData(ItemStack stack, String expectedRod) {
        if (stack == null || stack.isEmpty()) return false;
        CustomData data = stack.get(DataComponents.CUSTOM_DATA);
        return data != null && expectedRod.equals(data.copyTag().getString("rewritesmp_rod"));
    }

    public static void register() {
        RewriteSMPMod.LOGGER.info("Registered Rewrite SMP rods.");
    }
}
