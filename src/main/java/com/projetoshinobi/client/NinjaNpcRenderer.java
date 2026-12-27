package com.projetoshinobi.client;

import java.util.EnumMap;
import java.util.Map;

import com.projetoshinobi.ProjetoShinobi;
import com.projetoshinobi.npc.NinjaNpc;
import com.projetoshinobi.npc.NpcLook;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.resources.Identifier;

public class NinjaNpcRenderer extends MobRenderer<NinjaNpc, NinjaNpcRenderState, NinjaNpcModel> {
    private static final Map<NpcLook, Identifier> TEXTURES = new EnumMap<>(NpcLook.class);

    static {
        for (NpcLook look : NpcLook.values()) {
            TEXTURES.put(look, Identifier.fromNamespaceAndPath(ProjetoShinobi.MOD_ID,
                    "textures/entity/npc/" + look.getSerializedName() + ".png"));
        }
    }

    public NinjaNpcRenderer(EntityRendererProvider.Context context) {
        super(context, new NinjaNpcModel(context.bakeLayer(NinjaNpcModel.LAYER)), 0.5F);
    }

    @Override
    public NinjaNpcRenderState createRenderState() {
        return new NinjaNpcRenderState();
    }

    @Override
    public void extractRenderState(NinjaNpc npc, NinjaNpcRenderState state, float partialTicks) {
        super.extractRenderState(npc, state, partialTicks);
        HumanoidMobRenderer.extractHumanoidRenderState(npc, state, partialTicks, itemModelResolver);
        state.look = npc.getLook();
    }

    @Override
    public Identifier getTextureLocation(NinjaNpcRenderState state) {
        return TEXTURES.get(state.look);
    }

    @Override
    protected void scale(NinjaNpcRenderState state, PoseStack poseStack) {
        float scale = 0.9375F * (state.look.isChild() ? NinjaNpc.CHILD_SCALE : 1);
        poseStack.scale(scale, scale, scale);
    }
}
