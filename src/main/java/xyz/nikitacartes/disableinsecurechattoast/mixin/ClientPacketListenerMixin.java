package xyz.nikitacartes.disableinsecurechattoast.mixin;

//? if forge {
/*import org.spongepowered.asm.mixin.injection.Redirect;
*///?} else {
import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
//?}
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.gui.components.toasts.Toast;
//? if >=1.21.2 {
import net.minecraft.client.gui.components.toasts.ToastManager;
//?} else {
/*import net.minecraft.client.gui.components.toasts.ToastComponent;
*///?}
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(ClientPacketListener.class)
public class ClientPacketListenerMixin {

    // 1.20.5 raises the warning from handleLogin instead of handleServerData.
    // 1.21.2 renames ToastComponent to ToastManager.
    //? if >=1.21.2 {
    @WrapWithCondition(method = "handleLogin(Lnet/minecraft/network/protocol/game/ClientboundLoginPacket;)V",
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/client/gui/components/toasts/ToastManager;addToast(Lnet/minecraft/client/gui/components/toasts/Toast;)V"))
    private boolean cancelAdding(final ToastManager instance, final Toast toast) {
        return false;
    }
    //?} elif >=1.20.5 {
    /*@WrapWithCondition(method = "handleLogin(Lnet/minecraft/network/protocol/game/ClientboundLoginPacket;)V",
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/client/gui/components/toasts/ToastComponent;addToast(Lnet/minecraft/client/gui/components/toasts/Toast;)V"))
    private boolean cancelAdding(final ToastComponent instance, final Toast toast) {
        return false;
    }
    *///?} elif forge {
    /*// Forge does not ship MixinExtras; suppress the toast call with a plain Mixin redirect.
    @Redirect(method = "handleServerData(Lnet/minecraft/network/protocol/game/ClientboundServerDataPacket;)V",
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/client/gui/components/toasts/ToastComponent;addToast(Lnet/minecraft/client/gui/components/toasts/Toast;)V"))
    private void cancelAdding(final ToastComponent instance, final Toast toast) {
    }
    *///?} else {
    /*@WrapWithCondition(method = "handleServerData(Lnet/minecraft/network/protocol/game/ClientboundServerDataPacket;)V",
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/client/gui/components/toasts/ToastComponent;addToast(Lnet/minecraft/client/gui/components/toasts/Toast;)V"))
    private boolean cancelAdding(final ToastComponent instance, final Toast toast) {
        return false;
    }
    *///?}
}
