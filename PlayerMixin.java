package id.customtier.mixin;

import id.customtier.CustomTier;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Player.class)
public class PlayerMixin {
    @Inject(method = "getDisplayName", at = @At("RETURN"), cancellable = true)
    private void customtier$name(CallbackInfoReturnable<Component> cir) {
        Player p = (Player) (Object) this;
        if (p.level().isClientSide()) {
            cir.setReturnValue(CustomTier.decorate(p.getGameProfile().name(), cir.getReturnValue()));
        }
    }
}
