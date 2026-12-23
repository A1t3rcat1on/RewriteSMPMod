package com.rewritesmp.mod.mixin;

import com.rewritesmp.mod.RWItems;
import com.rewritesmp.mod.FishingHookRodAccess;
import com.rewritesmp.mod.RewriteSMPMod;
import com.rewritesmp.mod.RodGameplay;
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
    @Unique private ItemStack rewritesmp$castRod = ItemStack.EMPTY;
    @Unique private boolean rewritesmp$abilityTriggered;
    @Unique private boolean rewritesmp$offhandRod;
    @Unique private boolean rewritesmp$linkSetThisCast;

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
        RewriteSMPMod.LOGGER.info("[RewriteSMPMod] Fishing hook created; capturedRod={}, hand={}",
                RWItems.getRodType(rewritesmp$castRod), rewritesmp$offhandRod ? "offhand" : "mainhand");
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
        String expected = RWItems.getRodType(rewritesmp$castRod);
        if (!held.isEmpty() && expected != null && expected.equals(RWItems.getRodType(held))) {
            held.shrink(1);
            RewriteSMPMod.LOGGER.info("[RewriteSMPMod] Consumed single-use {} rod.", expected);
        } else {
            RewriteSMPMod.LOGGER.warn("[RewriteSMPMod] Ability succeeded but matching {} rod was not in its captured hand; not consuming another item.", expected);
        }
    }

    @Inject(method = "onHitEntity", at = @At("HEAD"))
    private void rewritesmp$entityHit(EntityHitResult hit, CallbackInfo ci) {
        FishingHook hook = (FishingHook) (Object) this;
        if (!(hook.level() instanceof net.minecraft.server.level.ServerLevel)) return;
        if (rewritesmp$abilityTriggered || rewritesmp$castRod.isEmpty()) return;
        if (RodGameplay.tryLinkPlayer(hook, rewritesmp$castRod, hit.getEntity())) {
            rewritesmp$linkSetThisCast = true;
            rewritesmp$abilityTriggered = true;
            RewriteSMPMod.LOGGER.info("[RewriteSMPMod] Portal Link first cast recorded a player hit.");
        }
    }

    @Inject(method = "retrieve(Lnet/minecraft/world/item/ItemStack;)I", at = @At("HEAD"))
    private void rewritesmp$retrieve(ItemStack rod, CallbackInfoReturnable<Integer> cir) {
        FishingHook hook = (FishingHook) (Object) this;
        if (!(hook.level() instanceof net.minecraft.server.level.ServerLevel)) return;

        String argumentType = RWItems.getRodType(rod);
        Player owner = hook.getPlayerOwner();
        if (rewritesmp$castRod.isEmpty() && argumentType != null) {
            rewritesmp$castRod = rod.copy();
            if (owner != null) {
                String mainType = RWItems.getRodType(owner.getMainHandItem());
                String offType = RWItems.getRodType(owner.getOffhandItem());
                rewritesmp$offhandRod = argumentType.equals(offType) && !argumentType.equals(mainType);
            }
            RewriteSMPMod.LOGGER.info("[RewriteSMPMod] Recovered custom rod from retrieve argument: {}", argumentType);
        }

        // Vanilla may pass a non-tagged stack to retrieve. The actual held rod is
        // the authoritative fallback when the hook constructor did not capture it.
        if (rewritesmp$castRod.isEmpty() && owner != null) {
            ItemStack main = owner.getMainHandItem();
            ItemStack off = owner.getOffhandItem();
            if (RWItems.getRodType(main) != null) {
                rewritesmp$castRod = main.copy();
                rewritesmp$offhandRod = false;
            } else if (RWItems.getRodType(off) != null) {
                rewritesmp$castRod = off.copy();
                rewritesmp$offhandRod = true;
            }
            if (!rewritesmp$castRod.isEmpty()) {
                RewriteSMPMod.LOGGER.info("[RewriteSMPMod] Recovered custom rod from player's held item: {}",
                        RWItems.getRodType(rewritesmp$castRod));
            }
        }

        RewriteSMPMod.LOGGER.info("[RewriteSMPMod] Fishing rod retrieve; argumentType={}, capturedType={}, triggered={}",
                argumentType, RWItems.getRodType(rewritesmp$castRod), rewritesmp$abilityTriggered);

        if (rewritesmp$abilityTriggered || rewritesmp$castRod.isEmpty() || rewritesmp$linkSetThisCast) return;

        boolean success = RodGameplay.onRetrieve(hook, rewritesmp$castRod);
        RewriteSMPMod.LOGGER.info("[RewriteSMPMod] Rod ability result: type={}, success={}",
                RWItems.getRodType(rewritesmp$castRod), success);
        if (success) {
            rewritesmp$abilityTriggered = true;
            rewritesmp$consumeRod();
        }
    }
}
