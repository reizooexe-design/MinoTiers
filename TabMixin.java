package com.minotiers.mixin;

import com.minotiers.Tiers;
import net.minecraft.client.gui.components.PlayerTabOverlay;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

// قائمة اللاعبين (Tab)
@Mixin(PlayerTabOverlay.class)
public class TabMixin {
    @Inject(method = "getNameForDisplay", at = @At("RETURN"), cancellable = true)
    private void minotiers$tab(PlayerInfo info, CallbackInfoReturnable<Component> cir) {
        cir.setReturnValue(Tiers.tag(info.getProfile().name(), cir.getReturnValue()));
    }
}
