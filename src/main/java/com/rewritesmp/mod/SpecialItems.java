package com.rewritesmp.mod;

import net.fabricmc.fabric.api.event.player.ItemEvents;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.network.chat.Component;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public final class SpecialItems {
    public static final String ITEM_DATA_KEY = "rewrite_smp_item";
    public static final String RIFTS_EYE = "rifts_eye";

    private static final long RIFTS_EYE_COOLDOWN_TICKS = 20L * 20L;
    private static final Map<UUID, Long> RIFTS_EYE_COOLDOWNS = new ConcurrentHashMap<>();

    private SpecialItems() {}

    public static void register() {
        ItemEvents.USE.register(SpecialItems::onUse);
        RewriteSMPMod.LOGGER.info("Rewrite SMP special items registered.");
    }

    private static InteractionResult onUse(Level level, Player player,
                                            net.minecraft.world.InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!isRiftsEye(stack)) return null;

        // The callback runs on both logical sides. Only the server applies effects and cooldowns.
        if (level.isClientSide()) return InteractionResult.SUCCESS;

        long now = level.getGameTime();
        long readyAt = RIFTS_EYE_COOLDOWNS.getOrDefault(player.getUUID(), 0L);
        if (now < readyAt) {
            long seconds = Math.max(1L, (readyAt - now + 19L) / 20L);
            player.sendSystemMessage(Component.literal("Rifts Eye cooldown: " + seconds + "s"));
            return InteractionResult.SUCCESS;
        }

        AABB range = player.getBoundingBox().inflate(50.0);
        for (Player target : level.getEntitiesOfClass(Player.class, range,
                candidate -> candidate != player && candidate.distanceToSqr(player) <= 2500.0)) {
            target.addEffect(new MobEffectInstance(
                    MobEffects.GLOWING, 200, 0, false, false, true), player);
        }

        RIFTS_EYE_COOLDOWNS.put(player.getUUID(), now + RIFTS_EYE_COOLDOWN_TICKS);
        player.sendSystemMessage(Component.literal("Rifts Eye activated."));
        return InteractionResult.SUCCESS;
    }

    public static boolean isRiftsEye(ItemStack stack) {
        if (stack == null || stack.isEmpty() || !stack.is(Items.ENDER_EYE)) return false;
        CustomData customData = stack.get(DataComponents.CUSTOM_DATA);
        return customData != null
                && RIFTS_EYE.equals(customData.copyTag().getString(ITEM_DATA_KEY));
    }

    public static String riftsEyeGiveCommand() {
        return "give @s minecraft:ender_eye[custom_data={rewrite_smp_item:\\"rifts_eye\\"},"
                + "custom_name='{\\"text\\":\\"Rifts Eye\\",\\"color\\":\\"light_purple\\",\\"italic\\":false}',"
                + "lore=['{\\"text\\":\\"Reveals nearby players for 10 seconds\\",\\"color\\":\\"gray\\",\\"italic\\":false}',"
                + "'{\\"text\\":\\"50 block range • 20 second cooldown\\",\\"color\\":\\"dark_gray\\",\\"italic\\":false}'],"
                + "enchantment_glint_override=true]";
    }
}
