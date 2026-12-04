package com.dreamtea.bedder_mod.mixin.client;

import com.dreamtea.bedder_mod.SpamTracker;
import com.dreamtea.bedder_mod.imixin.ISpamClick;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.Hud;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(Hud.class)
public abstract class InGameHudMixin {

    @Shadow @Final private Minecraft minecraft;

    @Redirect(
            method = "extractOverlayMessage",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;textWithBackdrop(Lnet/minecraft/client/gui/Font;Lnet/minecraft/network/chat/Component;IIII)V"
            )
    )
    public void adjustFont(
        GuiGraphicsExtractor instance,
        Font textRenderer,
        Component text,
        int x,
        int y,
        int width,
        int color
    ){
        int drawColor = color;
        if(this.minecraft.player instanceof ISpamClick isc) {
            SpamTracker spam = isc.getClicker();
            spam.setSpammedText(text);
            if(isc.getClicker().active()){
                spam.matricesTranslate(instance.pose());
                drawColor = isc.getClicker().getColor();
            }
        }
        instance.textWithBackdrop(textRenderer, text, x, y, width, drawColor);
    }
}