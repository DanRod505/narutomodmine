package com.projetoshinobi.client.mixin;

import java.util.function.Function;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.projetoshinobi.client.SignNames;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.blockentity.AbstractSignRenderer;
import net.minecraft.client.renderer.blockentity.state.SignRenderState;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.level.block.entity.SignText;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(AbstractSignRenderer.class)
abstract class AbstractSignRendererMixin {
    @Shadow
    @Final
    private Font font;

    @WrapOperation(method = "submitSignText", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/level/block/entity/SignText;getRenderMessages(ZLjava/util/function/Function;)[Lnet/minecraft/util/FormattedCharSequence;"))
    private FormattedCharSequence[] projetoshinobi$wrapLongNames(SignText text, boolean filtered,
            Function<Component, FormattedCharSequence> prepare, Operation<FormattedCharSequence[]> original,
            @Local(argsOnly = true) SignRenderState state) {
        return SignNames.layout(text, filtered, font, state.maxTextLineWidth, original.call(text, filtered, prepare));
    }
}
