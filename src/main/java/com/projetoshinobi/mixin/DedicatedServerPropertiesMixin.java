package com.projetoshinobi.mixin;

import java.util.OptionalLong;
import java.util.Properties;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import com.projetoshinobi.village.NinjaWorld;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.dedicated.DedicatedServerProperties;
import net.minecraft.world.level.levelgen.presets.WorldPreset;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** Servidor dedicado: o Mundo Ninja é o level-type inicial e usa sempre a mesma seed. */
@Mixin(DedicatedServerProperties.class)
public abstract class DedicatedServerPropertiesMixin {
    @ModifyExpressionValue(method = "<init>", at = @At(value = "FIELD",
            target = "Lnet/minecraft/world/level/levelgen/presets/WorldPresets;NORMAL:Lnet/minecraft/resources/ResourceKey;"))
    private ResourceKey<WorldPreset> projetoshinobi$defaultType(ResourceKey<WorldPreset> normal) {
        return NinjaWorld.PRESET;
    }

    @ModifyExpressionValue(method = "<init>", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/level/levelgen/WorldOptions;parseSeed(Ljava/lang/String;)Ljava/util/OptionalLong;"))
    private OptionalLong projetoshinobi$fixedSeed(OptionalLong typed, @Local(argsOnly = true) Properties settings) {
        String ninja = NinjaWorld.PRESET.identifier().toString();
        return ninja.equalsIgnoreCase(settings.getProperty("level-type", ninja)) ? OptionalLong.of(NinjaWorld.SEED) : typed;
    }
}
