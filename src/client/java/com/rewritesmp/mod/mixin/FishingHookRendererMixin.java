package com.rewritesmp.mod.mixin;

import com.rewritesmp.mod.RWItems;
import com.rewritesmp.mod.FishingHookRodAccess;
import net.minecraft.client.renderer.entity.FishingHookRenderer;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.projectile.FishingHook;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(FishingHookRenderer.class)
public abstract class FishingHookRendererMixin {
    @Inject(method = "getTextureLocation", at = @At("RETURN"), cancellable = true)
    private void rewritesmp$customBobberTexture(FishingHook hook, CallbackInfoReturnable<Identifier> cir) {
        if (!(hook instanceof FishingHookRodAccess access)) return;
        String rod = access.rewritesmp$getRodType();
        if (RWItems.WIND_CHARGE.equals(rod)) {
            cir.setReturnValue(Identifier.fromNamespaceAndPath("rewritesmpmod", "textures/entity/bobber_wind_charge.png"));
        } else if (RWItems.MOB_SPAWNER.equals(rod)) {
            cir.setReturnValue(Identifier.fromNamespaceAndPath("rewritesmpmod", "textures/entity/bobber_mob_spawner.png"));
        } else if (RWItems.PORTAL_LINK.equals(rod)) {
            cir.setReturnValue(Identifier.fromNamespaceAndPath("rewritesmpmod", "textures/entity/bobber_portal_link.png"));
        }
    }
}
