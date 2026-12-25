package br.vharok.rpg;

import br.vharok.Vharok;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.PacketDistributor;

/** Avisa os clientes qual golpe animar. */
public final class Anim {
    /** Depois dos estilos de combate vem a pose de conjurar. */
    public static final int CAST = Style.values().length;
    public static final int TICKS = 10;

    /** code = entidade;estilo;passo */
    public record Play(String code) implements CustomPacketPayload {
        public static final Type<Play> TYPE = new Type<>(Vharok.id("anim"));
        public static final StreamCodec<ByteBuf, Play> CODEC = ByteBufCodecs.STRING_UTF8.map(Play::new, Play::code);

        @Override
        public Type<Play> type() {
            return TYPE;
        }
    }

    static void play(ServerPlayer player, int style, int step) {
        PacketDistributor.sendToPlayersTrackingEntityAndSelf(player, new Play(player.getId() + ";" + style + ";" + step));
    }

    private Anim() {}
}
