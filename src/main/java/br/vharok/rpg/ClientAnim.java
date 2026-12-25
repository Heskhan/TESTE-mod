package br.vharok.rpg;

import br.vharok.Vharok;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.ClientAvatarEntity;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.util.context.ContextKey;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Avatar;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.InputEvent;
import net.neoforged.neoforge.client.event.RenderHandEvent;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;
import net.neoforged.neoforge.client.network.event.RegisterClientPayloadHandlersEvent;
import net.neoforged.neoforge.client.renderstate.AvatarRenderStateModifier;
import net.neoforged.neoforge.client.renderstate.RegisterRenderStateModifiersEvent;
import net.neoforged.neoforge.common.NeoForge;
import org.joml.Matrix4f;

/**
 * Animacoes de golpe no cliente. Em terceira pessoa giram os bracos do modelo humanoide,
 * e o modelo do CPM acompanha esses bracos; em primeira pessoa movem a arma na tela.
 */
public final class ClientAnim {
    public static final ContextKey<float[]> POSE = new ContextKey<>(Vharok.id("attack_pose"));

    private record Running(int style, int step, long start) {}

    private static final Map<Integer, Running> RUNNING = new HashMap<>();

    /** {estilo, passo, progresso} ou null. */
    private static float[] current(int entity, float partialTick) {
        Running r = RUNNING.get(entity);
        var level = Minecraft.getInstance().level;
        if (r == null || level == null) return null;
        float t = (level.getGameTime() - r.start() + partialTick) / Anim.TICKS;
        if (t < 0 || t >= 1) return null;
        return new float[] {r.style(), r.step(), t};
    }

    static void register(IEventBus modBus) {
        modBus.addListener((RegisterClientPayloadHandlersEvent event) -> event.register(Anim.Play.TYPE,
                (payload, context) -> context.enqueueWork(() -> {
                    var level = Minecraft.getInstance().level;
                    if (level == null) return;
                    String[] s = payload.code().split(";");
                    RUNNING.put(Integer.parseInt(s[0]), new Running(Integer.parseInt(s[1]), Integer.parseInt(s[2]), level.getGameTime()));
                })));
        modBus.addListener((RegisterRenderStateModifiersEvent event) -> event.registerAvatarEntityModifier(new AvatarRenderStateModifier() {
            @Override
            public <T extends Avatar & ClientAvatarEntity> void accept(T avatar, AvatarRenderState state) {
                state.setRenderData(POSE, current(avatar.getId(), Minecraft.getInstance().getDeltaTracker().getGameTimeDeltaPartialTick(false)));
            }
        }));
        // golpe no ar tambem anima
        NeoForge.EVENT_BUS.addListener((InputEvent.InteractionKeyMappingTriggered event) -> {
            var player = Minecraft.getInstance().player;
            if (event.isAttack() && player != null && (player.getMainHandItem().isEmpty() || Weapons.info(player.getMainHandItem()) != null)
                    && player.getAttackStrengthScale(0.5f) >= 0.85f) {
                ClientPacketDistributor.sendToServer(new Net.Action("swing"));
            }
        });
        NeoForge.EVENT_BUS.addListener((RenderHandEvent event) -> {
            var player = Minecraft.getInstance().player;
            if (player == null || event.getHand() != InteractionHand.MAIN_HAND) return;
            float[] a = current(player.getId(), event.getPartialTick());
            if (a == null) return;
            float[] p = Poses.pose((int) a[0], (int) a[1], a[2]);
            float w = Poses.weight(a[2]);
            var stack = event.getPoseStack();
            // o braco direito da terceira pessoa vira um movimento da arma na tela
            stack.translate(-0.25f * p[1] * w, 0.12f * (-p[0] - 1.3f) * w, -0.15f * w);
            stack.mulPose(new Matrix4f().rotateZ((float) Math.toRadians(25 * p[1] * w))
                    .rotateX((float) Math.toRadians(-22 * (p[0] + 1.5f) * w)));
        });
    }

    private ClientAnim() {}
}
