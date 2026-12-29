package com.projetoshinobi.client.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.projetoshinobi.village.NinjaWorld;
import net.minecraft.client.gui.screens.worldselection.CreateWorldScreen;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.levelgen.presets.WorldPreset;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** A tela de criar mundo abre com o Mundo Ninja escolhido. */
@Mixin(CreateWorldScreen.class)
public abstract class CreateWorldScreenMixin {
    @ModifyExpressionValue(
            method = "openFresh(Lnet/minecraft/client/Minecraft;Ljava/lang/Runnable;Lnet/minecraft/client/gui/screens/worldselection/CreateWorldCallback;)V",
            at = @At(value = "FIELD",
                    target = "Lnet/minecraft/world/level/levelgen/presets/WorldPresets;NORMAL:Lnet/minecraft/resources/ResourceKey;"))
    private static ResourceKey<WorldPreset> projetoshinobi$defaultType(ResourceKey<WorldPreset> normal) {
        return NinjaWorld.PRESET;
    }
}
