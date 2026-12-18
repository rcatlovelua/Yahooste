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

        // Keep the chat input as the initial keyboard target.
        this.setFocused(this.input);
    }

    @Inject(method = "keyPressed", at = @At("HEAD"))
    private void yahoostee$restoreChatFocusForTab(
            int keyCode,
            int scanCode,
            int modifiers,
            CallbackInfo ci
    ) {
        // Panel buttons are mouse controls; Tab should belong to chat
        // completion, not Screen's keyboard focus traversal.
        if (keyCode == GLFW.GLFW_KEY_TAB && this.input != null) {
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
