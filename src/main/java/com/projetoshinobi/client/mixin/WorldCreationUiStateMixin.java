package com.projetoshinobi.client.mixin;

import com.projetoshinobi.village.NinjaWorld;
import net.minecraft.client.gui.screens.worldselection.WorldCreationUiState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** No Mundo Ninja a seed é sempre a mesma. Ao trocar de tipo, a seed volta a ser sorteada. */
@Mixin(WorldCreationUiState.class)
public abstract class WorldCreationUiStateMixin {
    @Shadow private WorldCreationUiState.WorldTypeEntry worldType;

    @Unique private boolean projetoshinobi$wasNinja;

    @Shadow public abstract void setSeed(String seed);

    @Unique
    private boolean projetoshinobi$isNinja() {
        return worldType != null && NinjaWorld.is(worldType.preset());
    }

    @ModifyVariable(method = "setSeed", at = @At("HEAD"), argsOnly = true)
    private String projetoshinobi$fixSeed(String seed) {
        return projetoshinobi$isNinja() ? Long.toString(NinjaWorld.SEED) : seed;
    }

    @Inject(method = "<init>", at = @At("TAIL"))
    private void projetoshinobi$start(CallbackInfo info) {
        projetoshinobi$applySeed();
    }

    @Inject(method = "setWorldType", at = @At("TAIL"))
    private void projetoshinobi$typeChanged(CallbackInfo info) {
        projetoshinobi$applySeed();
    }

    @Unique
    private void projetoshinobi$applySeed() {
        boolean ninja = projetoshinobi$isNinja();
        if (ninja || projetoshinobi$wasNinja) {
            projetoshinobi$wasNinja = ninja;
            setSeed("");
        }
    }
}
