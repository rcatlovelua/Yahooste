package com.yahoostee.mixin;

import com.yahoostee.client.YahoosteePanel;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.ChatScreen;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.text.Text;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import org.spongepowered.asm.mixin.injection.Coerce;

@Mixin(ChatScreen.class)
public abstract class ChatScreenMixin extends Screen {

    @Shadow
    protected TextFieldWidget chatField;

    protected ChatScreenMixin(Text title) {
        super(title);
    }

    @Inject(method = "init", at = @At("TAIL"))
    private void onInit(CallbackInfo ci) {
        YahoosteePanel.init(
                (ChatScreen) (Object) this,
                this.width,
                this.height,
                this::addDrawableChild,
                this.chatField
        );
        this.setFocused(this.chatField);
    }

    @Inject(method = "keyPressed", at = @At("HEAD"), cancellable = true)
    private void yahoostee$routePanelNavigationKeys(
            @Coerce Object keyInput,
            CallbackInfoReturnable<Boolean> cir
    ) {
        if (!YahoosteePanel.isPanelWidgetFocused(this)) return;

        int key = yahoostee$getKeyCode(keyInput);
        if (key == 258) {
            this.setFocused(this.chatField);
            cir.setReturnValue(true);
        } else if (key == 262 || key == 263 || key == 264 || key == 265) {
            this.setFocused(this.chatField);
        }
    }

    private static int yahoostee$getKeyCode(Object input) {
        for (String name : new String[]{"key", "keyCode", "getKeyCode"}) {
            try {
                var method = input.getClass().getMethod(name);
                Object value = method.invoke(input);
                if (value instanceof Number number) return number.intValue();
            } catch (ReflectiveOperationException ignored) {
            }
        }
        return -1;
    }

    @Inject(method = "render", at = @At("HEAD"))
    private void onRender(
            DrawContext context,
            int mouseX,
            int mouseY,
            float delta,
            CallbackInfo ci
    ) {
        YahoosteePanel.drawBackground(context, this.width, this.height);
    }
}
