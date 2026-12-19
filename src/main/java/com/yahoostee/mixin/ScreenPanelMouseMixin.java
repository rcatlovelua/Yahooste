package com.yahoostee.mixin;

import com.yahoostee.client.YahoosteePanel;
import net.minecraft.client.gui.screen.ChatScreen;
import net.minecraft.client.gui.screen.Screen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Screen.class)
public abstract class ScreenPanelMouseMixin {

    @Inject(method = "mouseClicked", at = @At("HEAD"), cancellable = true)
    private void yahoostee$startPanelDrag(double mouseX, double mouseY, int button,
            CallbackInfoReturnable<Boolean> cir) {
        if ((Object) this instanceof ChatScreen chat
                && YahoosteePanel.mouseClicked(mouseX, mouseY, button, chat.width, chat.height)) {
            cir.setReturnValue(true);
        }
    }

    @Inject(method = "mouseDragged", at = @At("HEAD"), cancellable = true)
    private void yahoostee$dragPanel(double mouseX, double mouseY, int button,
            double deltaX, double deltaY, CallbackInfoReturnable<Boolean> cir) {
        if ((Object) this instanceof ChatScreen chat
                && YahoosteePanel.mouseDragged(mouseX, mouseY, chat.width, chat.height)) {
            cir.setReturnValue(true);
        }
    }

    @Inject(method = "mouseReleased", at = @At("HEAD"))
    private void yahoostee$stopPanelDrag(double mouseX, double mouseY, int button,
            CallbackInfoReturnable<Boolean> cir) {
        if ((Object) this instanceof ChatScreen) {
            YahoosteePanel.mouseReleased();
        }
    }
}
