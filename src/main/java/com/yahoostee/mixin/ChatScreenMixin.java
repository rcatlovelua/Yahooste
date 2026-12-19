package com.yahoostee.mixin;

import com.yahoostee.client.YahoosteePanel;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.network.chat.Component;
import org.lwjgl.glfw.GLFW;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ChatScreen.class)
public abstract class ChatScreenMixin extends Screen {

    @Shadow
    protected EditBox input;

    protected ChatScreenMixin(Component title) {
        super(title);
    }

    @Inject(method = "init", at = @At("TAIL"))
    private void onInit(CallbackInfo ci) {
        YahoosteePanel.init(
                (ChatScreen) (Object) this,
                this.width,
                this.height,
                this::addRenderableWidget,
                this.input
        );

        this.setFocused(this.input);
    }

    @Inject(method = "keyPressed", at = @At("HEAD"))
    private void yahoostee$keepKeyboardOnChatInput(
            int keyCode,
            int scanCode,
            int modifiers,
            CallbackInfo ci
    ) {
        if (this.input != null && (
                keyCode == GLFW.GLFW_KEY_TAB
                || keyCode == GLFW.GLFW_KEY_LEFT
                || keyCode == GLFW.GLFW_KEY_RIGHT
                || keyCode == GLFW.GLFW_KEY_UP
                || keyCode == GLFW.GLFW_KEY_DOWN
        )) {
            this.setFocused(this.input);
        }
    }

    @Inject(method = "extractRenderState", at = @At("HEAD"))
    private void onRender(
            GuiGraphicsExtractor context,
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
