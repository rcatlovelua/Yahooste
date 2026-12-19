package com.yahoostee.mixin;

import com.yahoostee.client.YahoosteePanel;
import net.minecraft.client.gui.navigation.GuiNavigation;
import net.minecraft.client.gui.navigation.GuiNavigationPath;
import net.minecraft.client.gui.widget.ClickableWidget;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ClickableWidget.class)
public abstract class PanelButtonFocusMixin {

    @Inject(method = "getNavigationPath", at = @At("HEAD"), cancellable = true)
    private void yahoostee$excludePanelWidgetsFromKeyboardNavigation(
            GuiNavigation navigation,
            CallbackInfoReturnable<GuiNavigationPath> cir
    ) {
        if (YahoosteePanel.isPanelWidget((ClickableWidget) (Object) this)
                || YahoosteePanel.isPanelButton((ClickableWidget) (Object) this)) {
            cir.setReturnValue(null);
        }
    }
}
