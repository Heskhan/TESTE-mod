package br.vharok.rpg;

import br.vharok.Vharok;
import java.util.Locale;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.resources.Identifier;

/** Corpo humanoide com a roupa da profissao e um dos quatro rostos. */
public class NpcRenderer extends HumanoidMobRenderer<NpcEntity, NpcRenderer.State, HumanoidModel<NpcRenderer.State>> {
    static final ModelLayerLocation LAYER = new ModelLayerLocation(Vharok.id("npc"), "main");

    public static class State extends HumanoidRenderState {
        Identifier texture;
    }

    static LayerDefinition layer() {
        return LayerDefinition.create(HumanoidModel.createMesh(CubeDeformation.NONE, 0.0f), 64, 64);
    }

    NpcRenderer(EntityRendererProvider.Context context) {
        super(context, new HumanoidModel<>(context.bakeLayer(LAYER)), 0.5f);
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(NpcEntity npc, State state, float partialTick) {
        super.extractRenderState(npc, state, partialTick);
        // A profissao ja e sincronizada pelo jogo; o rosto vem do UUID.
        String job = "fazendeiro";
        for (Npcs.Job j : Npcs.Job.values()) {
            if (npc.getVillagerData().profession().is(j.profession)) job = j.name().toLowerCase(Locale.ROOT);
        }
        state.texture = Vharok.id("textures/entity/npc/" + job + "_" + Math.floorMod(npc.getUUID().hashCode(), 4) + ".png");
    }

    @Override
    public Identifier getTextureLocation(State state) {
        return state.texture;
    }
}
