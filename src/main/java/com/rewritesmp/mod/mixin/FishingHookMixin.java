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
    @Unique
    private boolean rewritesmp$offhandRod;

    @Inject(method = "<init>(Lnet/minecraft/world/entity/player/Player;Lnet/minecraft/world/level/Level;II)V", at = @At("TAIL"))
    private void rewritesmp$captureRod(Player owner, Level level, int luck, int lure, CallbackInfo ci) {
        ItemStack main = owner.getMainHandItem();
        ItemStack off = owner.getOffhandItem();
        if (isTaggedCustomRod(main)) {
            rewritesmp$castRod = main.copy();
            rewritesmp$offhandRod = false;
        } else if (isTaggedCustomRod(off)) {
            rewritesmp$castRod = off.copy();
            rewritesmp$offhandRod = true;
        }
    }

    @Unique
    private boolean isTaggedCustomRod(ItemStack stack) {
        return (stack.is(RWItems.WIND_CHARGE_ROD) && RWItems.hasRodData(stack, "wind_charge"))
                || (stack.is(RWItems.MOB_SPAWNER_ROD) && RWItems.hasRodData(stack, "mob_spawner"))
                || (stack.is(RWItems.PORTAL_LINK_ROD) && RWItems.hasRodData(stack, "portal_link"));
    }

    @Unique
    private void rewritesmp$consumeRod() {
        Player owner = ((FishingHook) (Object) this).getPlayerOwner();
        if (owner == null || owner.getAbilities().instabuild) return;
        ItemStack held = rewritesmp$offhandRod ? owner.getOffhandItem() : owner.getMainHandItem();
        if (!held.isEmpty() && held.is(rewritesmp$castRod.getItem())
                && RWItems.hasRodData(held, rewritesmp$castRod.getItem() == RWItems.WIND_CHARGE_ROD ? "wind_charge"
                : rewritesmp$castRod.getItem() == RWItems.MOB_SPAWNER_ROD ? "mob_spawner" : "portal_link")) {
            held.shrink(1);
        }
    }

    @Inject(method = "onHitBlock", at = @At("HEAD"))
    private void rewritesmp$blockHit(BlockHitResult hit, CallbackInfo ci) {
        if (rewritesmp$abilityTriggered || rewritesmp$castRod.isEmpty()) return;
        rewritesmp$abilityTriggered = true;
        if (RodGameplay.onBlockHit((FishingHook) (Object) this, rewritesmp$castRod, hit)) {
            rewritesmp$consumeRod();
        }
    }

    @Inject(method = "onHitEntity", at = @At("HEAD"))
    private void rewritesmp$entityHit(EntityHitResult hit, CallbackInfo ci) {
        if (rewritesmp$abilityTriggered || rewritesmp$castRod.isEmpty()) return;
        rewritesmp$abilityTriggered = true;
        if (RodGameplay.onEntityHit((FishingHook) (Object) this, rewritesmp$castRod, hit)) {
            rewritesmp$consumeRod();
        }
    }
}
