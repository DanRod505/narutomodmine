package com.projetoshinobi.client;

import com.projetoshinobi.ProjetoShinobi;
import com.projetoshinobi.npc.NpcLook;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;

/**
 * Corpo humano padrão mais peças opcionais (quimono, rabo de cavalo, cachecol, placa, pergaminho e chapéu de palha).
 * A textura tem 128x64: a metade esquerda segue o formato de skin comum, a direita guarda as peças extras.
 */
public class NinjaNpcModel extends HumanoidModel<NinjaNpcRenderState> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(
            Identifier.fromNamespaceAndPath(ProjetoShinobi.MOD_ID, "ninja_npc"), "main");
    public static final ModelLayerLocation PLAYER_SKIN_LAYER = new ModelLayerLocation(LAYER.model(), "player_skin");

    private final ModelPart kasa;
    private final ModelPart ponytail;
    private final ModelPart plate;
    private final ModelPart scarf;
    private final ModelPart scarfTail;
    private final ModelPart scroll;
    private final ModelPart robe;

    public NinjaNpcModel(ModelPart root) {
        super(root);
        this.kasa = head.getChild("kasa");
        this.ponytail = head.getChild("ponytail");
        this.plate = head.getChild("plate");
        this.scarf = body.getChild("scarf");
        this.scarfTail = scarf.getChild("tail");
        this.scroll = body.getChild("scroll");
        this.robe = body.getChild("robe");
    }

    public static LayerDefinition createLayer() {
        MeshDefinition mesh = HumanoidModel.createMesh(CubeDeformation.NONE, 0);
        PartDefinition head = mesh.getRoot().getChild("head");
        head.addOrReplaceChild("kasa", CubeListBuilder.create()
                .texOffs(64, 0).addBox(-7, -8.2F, -7, 14, 1, 14)
                .texOffs(64, 15).addBox(-5, -9.2F, -5, 10, 1, 10)
                .texOffs(64, 26).addBox(-3, -11.2F, -3, 6, 2, 6), PartPose.ZERO);
        head.addOrReplaceChild("ponytail", CubeListBuilder.create()
                .texOffs(104, 15).addBox(-1, 0, 0, 2, 8, 2), PartPose.offsetAndRotation(0, -7, 4, 0.35F, 0, 0));
        head.addOrReplaceChild("plate", CubeListBuilder.create()
                .texOffs(104, 34).addBox(-3, -7, -5, 6, 2, 1), PartPose.ZERO);
        PartDefinition body = mesh.getRoot().getChild("body");
        PartDefinition scarf = body.addOrReplaceChild("scarf", CubeListBuilder.create()
                .texOffs(64, 34).addBox(-4.5F, -1, -2.5F, 9, 2, 5, new CubeDeformation(0.1F)), PartPose.ZERO);
        scarf.addOrReplaceChild("tail", CubeListBuilder.create()
                .texOffs(92, 34).addBox(-1.5F, 0, 0, 3, 9, 1), PartPose.offset(2, 0, 2.6F));
        body.addOrReplaceChild("scroll", CubeListBuilder.create()
                .texOffs(64, 44).addBox(-6, -2, 0, 12, 4, 4), PartPose.offsetAndRotation(0, 4, 2, 0, 0, 0.35F));
        body.addOrReplaceChild("robe", CubeListBuilder.create()
                .texOffs(100, 44).addBox(-4.5F, 0, -2.5F, 9, 9, 5, new CubeDeformation(0.15F)), PartPose.offset(0, 11, 0));
        return LayerDefinition.create(mesh, 128, 64);
    }

    /** Mesmo corpo do jogador, para skins comuns de 64x64. As peças extras existem, mas vazias. */
    public static LayerDefinition createPlayerSkinLayer() {
        MeshDefinition mesh = PlayerModel.createMesh(CubeDeformation.NONE, false);
        PartDefinition head = mesh.getRoot().getChild("head");
        PartDefinition body = mesh.getRoot().getChild("body");
        for (String part : new String[] {"kasa", "ponytail", "plate"}) {
            head.addOrReplaceChild(part, CubeListBuilder.create(), PartPose.ZERO);
        }
        for (String part : new String[] {"scarf", "scroll", "robe"}) {
            body.addOrReplaceChild(part, CubeListBuilder.create(), PartPose.ZERO);
        }
        body.getChild("scarf").addOrReplaceChild("tail", CubeListBuilder.create(), PartPose.ZERO);
        return LayerDefinition.create(mesh, 64, 64);
    }

    @Override
    public void setupAnim(NinjaNpcRenderState state) {
        super.setupAnim(state);
        NpcLook look = state.look;
        kasa.visible = look.has(NpcLook.Part.KASA);
        ponytail.visible = look.has(NpcLook.Part.PONYTAIL);
        plate.visible = look.has(NpcLook.Part.PLATE);
        scarf.visible = look.has(NpcLook.Part.SCARF);
        // A ponta do cachecol cobriria o símbolo do clã nas costas.
        scarfTail.visible = look != NpcLook.DAWN_A;
        scroll.visible = look.has(NpcLook.Part.SCROLL);
        robe.visible = look.has(NpcLook.Part.ROBE);
        float sway = Mth.sin(state.ageInTicks * 0.08F) * 0.05F;
        float speed = Math.min(state.walkAnimationSpeed, 1);
        ponytail.xRot += sway + speed * 0.4F;
        scarfTail.xRot += 0.12F + sway + speed * 0.7F;
        if (robe.visible) {
            // Passos curtos, para as pernas não atravessarem o quimono.
            rightLeg.xRot *= 0.35F;
            leftLeg.xRot *= 0.35F;
        }
    }
}
