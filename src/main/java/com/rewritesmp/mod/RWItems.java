package com.rewritesmp.mod;

import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.CustomData;

public final class RWItems {
    public static final String ROD_DATA_KEY = "rewritesmp_rod";
    public static final String WIND_CHARGE = "wind_charge";
    public static final String MOB_SPAWNER = "mob_spawner";
    public static final String PORTAL_LINK = "portal_link";

    private RWItems() {}

    public static boolean hasRodData(ItemStack stack, String expectedRod) {
        if (stack == null || stack.isEmpty() || !stack.is(Items.FISHING_ROD)) return false;
        CustomData data = stack.get(DataComponents.CUSTOM_DATA);
        return data != null && expectedRod.equals(data.copyTag().getString(ROD_DATA_KEY));
    }

    public static String getRodType(ItemStack stack) {
        if (hasRodData(stack, WIND_CHARGE)) return WIND_CHARGE;
        if (hasRodData(stack, MOB_SPAWNER)) return MOB_SPAWNER;
        if (hasRodData(stack, PORTAL_LINK)) return PORTAL_LINK;
        return null;
    }

    public static void register() {
        RewriteSMPMod.LOGGER.info("Rewrite SMP special rods use vanilla fishing rods with custom data.");
    }
}
