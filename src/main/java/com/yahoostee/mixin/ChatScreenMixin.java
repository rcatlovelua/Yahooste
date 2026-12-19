package com.yahoostee.mixin;

import com.yahoostee.client.YahoosteePanel;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.ChatScreen;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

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

    @Inject(method = "keyPressed", at = @At("HEAD"))
    private void yahoostee$keepKeyboardOnChatInput(
            int keyCode,
            int scanCode,
            int modifiers,
            CallbackInfo ci
    ) {
        if (this.chatField != null && (
                keyCode == GLFW.GLFW_KEY_TAB
                || keyCode == GLFW.GLFW_KEY_LEFT
                || keyCode == GLFW.GLFW_KEY_RIGHT
                || keyCode == GLFW.GLFW_KEY_UP
                || keyCode == GLFW.GLFW_KEY_DOWN
        )) {
            this.setFocused(this.chatField);
        }
    }

    @Inject(method = "mouseClicked", at = @At("HEAD"), cancellable = true)
    private void yahoostee$startPanelDrag(double mouseX, double mouseY, int button,
            CallbackInfoReturnable<Boolean> cir) {
        if (YahoosteePanel.mouseClicked(mouseX, mouseY, button, this.width, this.height)) {
            cir.setReturnValue(true);
        }
    }

    @Inject(method = "mouseDragged", at = @At("HEAD"), cancellable = true)
    private void yahoostee$dragPanel(double mouseX, double mouseY, int button,
            double deltaX, double deltaY, CallbackInfoReturnable<Boolean> cir) {
        if (YahoosteePanel.mouseDragged(mouseX, mouseY, this.width, this.height)) {
            cir.setReturnValue(true);
        }
    }

    @Inject(method = "mouseReleased", at = @At("HEAD"))
    private void yahoostee$stopPanelDrag(double mouseX, double mouseY, int button,
            CallbackInfoReturnable<Boolean> cir) {
        YahoosteePanel.mouseReleased();
    }

    @Inject(method = "render", at = @At("HEAD"))
    private void onRender(
            DrawContext context,
            int mouseX,
            int mouseY,
            float delta,
            CallbackInfo ci
    ) {
        YahoosteePanel.drawBackground(
                context,
                this.width,
                this.height
        );
    }
}
