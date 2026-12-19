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
private void yahoostee$excludePanelFromArrowNavigation(
        FocusNavigationEvent event,
        CallbackInfoReturnable<ComponentPath> cir
) {
    if (event instanceof FocusNavigationEvent.ArrowNavigation
            && YahoosteePanel.isPanelWidget((AbstractWidget) (Object) this)) {
        cir.setReturnValue(null);
    }
}
}
