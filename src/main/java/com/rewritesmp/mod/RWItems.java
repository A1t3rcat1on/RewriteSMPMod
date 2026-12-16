package com.rewritesmp.mod;

import net.minecraft.item.FishingRodItem;
import net.minecraft.item.Item;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.util.Identifier;

public final class RWItems {
    public static final Item WIND_CHARGE_ROD = register("wind_charge_rod",
            new FishingRodItem(settings("wind_charge_rod").maxDamage(64)));
    public static final Item MOB_SPAWNER_ROD = register("mob_spawner_rod",
            new FishingRodItem(settings("mob_spawner_rod").maxDamage(1)));
    public static final Item PORTAL_LINK_ROD = register("portal_link_rod",
            new FishingRodItem(settings("portal_link_rod").maxDamage(1)));

    private RWItems() {}

    private static Item.Settings settings(String path) {
        Identifier id = Identifier.of(RewriteSMPMod.MOD_ID, path);
        return new Item.Settings().registryKey(RegistryKey.of(RegistryKeys.ITEM, id));
    }

    private static Item register(String path, Item item) {
        return Registry.register(Registries.ITEM, Identifier.of(RewriteSMPMod.MOD_ID, path), item);
    }

    public static void register() {
        RewriteSMPMod.LOGGER.info("Registered Rewrite SMP rods.");
    }
}
