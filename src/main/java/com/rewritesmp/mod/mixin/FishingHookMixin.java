package com.rewritesmp.mod.mixin;

import com.rewritesmp.mod.RWItems;
import com.rewritesmp.mod.RodGameplay;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.entity.projectile.FishingHook;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(FishingHook.class)
public abstract class FishingHookMixin {
    @Unique
    private ItemStack rewritesmp$castRod = ItemStack.EMPTY;
    @Unique
    private boolean rewritesmp$abilityTriggered;

    @Inject(method = "<init>(Lnet/minecraft/world/entity/player/Player;Lnet/minecraft/world/level/Level;II)V", at = @At("TAIL"))
    private void rewritesmp$captureRod(Player owner, Level level, int luck, int lure, CallbackInfo ci) {
        ItemStack main = owner.getMainHandItem();
        ItemStack off = owner.getOffhandItem();
        if (isTaggedCustomRod(main)) {
            rewritesmp$castRod = main.copy();
        } else if (isTaggedCustomRod(off)) {
            rewritesmp$castRod = off.copy();
        }
    }

    @Unique
    private boolean isTaggedCustomRod(ItemStack stack) {
        return (stack.is(RWItems.WIND_CHARGE_ROD) && RWItems.hasRodData(stack, "wind_charge"))
                || (stack.is(RWItems.MOB_SPAWNER_ROD) && RWItems.hasRodData(stack, "mob_spawner"))
                || (stack.is(RWItems.PORTAL_LINK_ROD) && RWItems.hasRodData(stack, "portal_link"));
    }

    @Inject(method = "onHitBlock", at = @At("HEAD"))
    private void rewritesmp$blockHit(BlockHitResult hit, CallbackInfo ci) {
        if (rewritesmp$abilityTriggered || rewritesmp$castRod.isEmpty()) return;
        rewritesmp$abilityTriggered = true;
        RodGameplay.onBlockHit((FishingHook) (Object) this, rewritesmp$castRod, hit);
    }

    @Inject(method = "onHitEntity", at = @At("HEAD"))
    private void rewritesmp$entityHit(EntityHitResult hit, CallbackInfo ci) {
        if (rewritesmp$abilityTriggered || rewritesmp$castRod.isEmpty()) return;
        rewritesmp$abilityTriggered = true;
        RodGameplay.onEntityHit((FishingHook) (Object) this, rewritesmp$castRod, hit);
    }
}
