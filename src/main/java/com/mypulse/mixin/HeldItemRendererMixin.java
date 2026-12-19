package com.mypulse.mixin;

import com.mypulse.PulseConfig;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.item.HeldItemRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.item.BlockItem;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.tag.ItemTags;
import net.minecraft.util.Hand;
import net.minecraft.util.math.RotationAxis;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(HeldItemRenderer.class)
public class HeldItemRendererMixin {

    @Unique
    private static float currentAngle = 0.0f;

    @Unique
    private static long lastFrameTime = System.nanoTime();

    @ModifyVariable(method = "renderFirstPersonItem", at = @At("HEAD"), ordinal = 2, argsOnly = true)
    private float cancelSwingProgress(float swingProgress) {
        if (PulseConfig.INSTANCE.cancelSwing) {
            return 0.0f;
        }
        return swingProgress;
    }

    @Inject(
        method = "renderFirstPersonItem",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/render/item/HeldItemRenderer;renderItem(Lnet/minecraft/entity/LivingEntity;Lnet/minecraft/item/ItemStack;Lnet/minecraft/item/ModelTransformationMode;ZLnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumerProvider;I)V"
        )
    )
    private void applySpinAndScale(
            AbstractClientPlayerEntity player,
            float tickDelta,
            float pitch,
            Hand hand,
            float swingProgress,
            ItemStack item,
            float equipProgress,
            MatrixStack matrices,
            VertexConsumerProvider vertexConsumers,
            int light,
            CallbackInfo ci
    ) {
        if (hand != Hand.MAIN_HAND || item.isEmpty()) return;

        PulseConfig cfg = PulseConfig.INSTANCE;
        boolean isSword = item.isIn(ItemTags.SWORDS);

        if (cfg.spinEnabled && (cfg.spinAllItems || isSword)) {
            long now = System.nanoTime();
            float dt = (now - lastFrameTime) / 1_000_000_000.0f;
            lastFrameTime = now;
            if (dt > 0.1f) dt = 0.016f;

            currentAngle = (currentAngle + dt * cfg.spinSpeed * 60.0f) % 360.0f;

            matrices.translate(cfg.handX, cfg.handY, cfg.handZ);

            float scale = cfg.itemScale;
            if (item.getItem() instanceof BlockItem) {
                scale *= 0.85f;
            }
            matrices.scale(scale, scale, scale);

            matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(currentAngle));
            matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(currentAngle * 0.4f));
        }
    }
}
