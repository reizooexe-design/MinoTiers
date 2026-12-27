package com.minotiers.mixin;

import com.minotiers.Tiers;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

// الاسم اللي فوق الراس
@Mixin(Player.class)
public class PlayerMixin {
    @Inject(method = "getDisplayName", at = @At("RETURN"), cancellable = true)
    private void minotiers$name(CallbackInfoReturnable<Component> cir) {
        String name = ((Player) (Object) this).getScoreboardName();
        cir.setReturnValue(Tiers.tag(name, cir.getReturnValue()));
    }
}
