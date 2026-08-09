package xyz.nikitacartes.disableinsecurechattoast.mixin;

import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.gui.components.toasts.Toast;
//? if >=1.21.2 {
import net.minecraft.client.gui.components.toasts.ToastManager;
//?} else {
/*import net.minecraft.client.gui.components.toasts.ToastComponent;
*///?}
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(ClientPacketListener.class)
public class ClientPacketListenerMixin {

    // Two independent moves in the target:
    // 1.20.5 raises the warning from handleLogin instead of handleServerData.
    // 1.21.2 renames ToastComponent to ToastManager.
    //? if >=1.21.2 {
    @Redirect(method = "handleLogin(Lnet/minecraft/network/protocol/game/ClientboundLoginPacket;)V",
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/client/gui/components/toasts/ToastManager;addToast(Lnet/minecraft/client/gui/components/toasts/Toast;)V"))
    private void cancelAdding(final ToastManager instance, final Toast toast) {
    }
    //?} elif >=1.20.5 {
    /*@Redirect(method = "handleLogin(Lnet/minecraft/network/protocol/game/ClientboundLoginPacket;)V",
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/client/gui/components/toasts/ToastComponent;addToast(Lnet/minecraft/client/gui/components/toasts/Toast;)V"))
    private void cancelAdding(final ToastComponent instance, final Toast toast) {
    }
    *///?} else {
    /*@Redirect(method = "handleServerData(Lnet/minecraft/network/protocol/game/ClientboundServerDataPacket;)V",
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/client/gui/components/toasts/ToastComponent;addToast(Lnet/minecraft/client/gui/components/toasts/Toast;)V"))
    private void cancelAdding(final ToastComponent instance, final Toast toast) {
    }
    *///?}
}
