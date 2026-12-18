package com.rewritesmp.mod.mixin;

import com.rewritesmp.mod.RWItems;
import com.rewritesmp.mod.FishingHookRodAccess;
import com.rewritesmp.mod.RodGameplay;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.entity.projectile.FishingHook;
import net.minecraft.world.phys.EntityHitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(FishingHook.class)
public abstract class FishingHookMixin implements FishingHookRodAccess {
    @Unique
    private ItemStack rewritesmp$castRod = ItemStack.EMPTY;
    @Unique
    private boolean rewritesmp$abilityTriggered;
    @Unique
    private boolean rewritesmp$offhandRod;
    @Unique
    private boolean rewritesmp$linkSetThisCast;

    @Override
    public String rewritesmp$getRodType() {
        return RWItems.getRodType(rewritesmp$castRod);
    }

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
        return RWItems.getRodType(stack) != null;
    }

    @Unique
    private void rewritesmp$consumeRod() {
        Player owner = ((FishingHook) (Object) this).getPlayerOwner();
        if (owner == null || owner.getAbilities().instabuild) return;
        ItemStack held = rewritesmp$offhandRod ? owner.getOffhandItem() : owner.getMainHandItem();
        if (!held.isEmpty() && held.is(net.minecraft.world.item.Items.FISHING_ROD)
                && RWItems.getRodType(held) != null
                && RWItems.getRodType(held).equals(RWItems.getRodType(rewritesmp$castRod))) {
            held.shrink(1);
        }
    }

    // Portal Link only records a player hit on the first cast.
    @Inject(method = "onHitEntity", at = @At("HEAD"))
    private void rewritesmp$entityHit(EntityHitResult hit, CallbackInfo ci) {
        FishingHook hook = (FishingHook) (Object) this;
        if (!(hook.level() instanceof net.minecraft.server.level.ServerLevel)) return;
        if (rewritesmp$abilityTriggered || rewritesmp$castRod.isEmpty()) return;
        if (RodGameplay.tryLinkPlayer(hook, rewritesmp$castRod, hit.getEntity())) {
            rewritesmp$linkSetThisCast = true;
            rewritesmp$abilityTriggered = true;
        }
    }

    // Trigger on reel-in so the ability works even when the bobber is floating in water.
    @Inject(method = "retrieve(Lnet/minecraft/world/item/ItemStack;)I", at = @At("HEAD"))
    private void rewritesmp$retrieve(ItemStack rod, CallbackInfoReturnable<Integer> cir) {
        FishingHook hook = (FishingHook) (Object) this;
        if (!(hook.level() instanceof net.minecraft.server.level.ServerLevel)) return;
        if (rewritesmp$abilityTriggered || rewritesmp$castRod.isEmpty()) return;
        if (rewritesmp$linkSetThisCast) return;

        if (RodGameplay.onRetrieve(hook, rewritesmp$castRod)) {
            rewritesmp$abilityTriggered = true;
            rewritesmp$consumeRod();
        }
    }
}
