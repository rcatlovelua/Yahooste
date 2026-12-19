package com.yahoostee.mixin;

import com.yahoostee.client.YahoosteePanel;
import net.minecraft.client.gui.ComponentPath;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.navigation.FocusNavigationEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(AbstractWidget.class)
public abstract class PanelButtonFocusMixin {

    @Inject(method = "nextFocusPath", at = @At("HEAD"), cancellable = true)
    private void yahoostee$excludePanelWidgetsFromKeyboardNavigation(
            FocusNavigationEvent event,
            CallbackInfoReturnable<ComponentPath> cir
    ) {
        AbstractWidget widget = (AbstractWidget) (Object) this;
        if (YahoosteePanel.isPanelWidget(widget)
                || YahoosteePanel.isPanelButton(widget)) {
            cir.setReturnValue(null);
        }
    }
}
