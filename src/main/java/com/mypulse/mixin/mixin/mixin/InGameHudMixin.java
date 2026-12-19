package com.mypulse.mixin;

import com.mypulse.PulseConfig;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.hud.InGameHud;
import net.minecraft.client.render.RenderTickCounter;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(InGameHud.class)
public class InGameHudMixin {
    @Inject(method = "renderHotbar", at = @At("HEAD"))
    private void onRenderHotbar(DrawContext context, RenderTickCounter tickCounter, CallbackInfo ci) {
        if (PulseConfig.INSTANCE.customHud) {
            int x = context.getScaledWindowWidth() / 2 - 91;
            int y = context.getScaledWindowHeight() - 22;
            int alpha = (PulseConfig.INSTANCE.hudOpacity & 0xFF) << 24;
            context.fill(x, y, x + 182, y + 22, alpha | 0x0B0B14);
        }
    }
}
