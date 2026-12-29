package com.projetoshinobi.client.mixin;

import com.projetoshinobi.village.NinjaWorld;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.worldselection.CreateWorldScreen;
import net.minecraft.client.gui.screens.worldselection.WorldCreationUiState;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Mostra a seed do Mundo Ninja no campo, sem deixar editar. */
@Mixin(targets = "net.minecraft.client.gui.screens.worldselection.CreateWorldScreen$WorldTab")
public abstract class WorldTabMixin {
    @Shadow @Final private EditBox seedEdit;

    @Inject(method = "<init>", at = @At("TAIL"))
    private void projetoshinobi$followSeed(CreateWorldScreen screen, CallbackInfo info) {
        screen.getUiState().addListener(this::projetoshinobi$showSeed);
        projetoshinobi$showSeed(screen.getUiState());
    }

    @Unique
    private void projetoshinobi$showSeed(WorldCreationUiState state) {
        boolean free = !NinjaWorld.is(state.getWorldType().preset());
        seedEdit.active = free;
        seedEdit.setEditable(free);
        if (!seedEdit.getValue().equals(state.getSeed())) {
            seedEdit.setValue(state.getSeed());
        }
    }
}
