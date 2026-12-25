package br.vharok.rpg;

import br.vharok.Vharok;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

/** Mensagens do livro de personagem. */
public final class Net {
    /** Cliente -> servidor: "open", "learn:<id>" ou "choose:<final>". */
    public record Action(String action) implements CustomPacketPayload {
        public static final Type<Action> TYPE = new Type<>(Vharok.id("action"));
        public static final StreamCodec<ByteBuf, Action> CODEC = ByteBufCodecs.STRING_UTF8.map(Action::new, Action::action);

        @Override
        public Type<Action> type() {
            return TYPE;
        }
    }

    /** Servidor -> cliente: nivel;xp;xp_total;pontos;mana;etapa;contagem;total;habilidades;secundaria;contagem;total. */
    public record Book(String data) implements CustomPacketPayload {
        public static final Type<Book> TYPE = new Type<>(Vharok.id("book"));
        public static final StreamCodec<ByteBuf, Book> CODEC = ByteBufCodecs.STRING_UTF8.map(Book::new, Book::data);

        @Override
        public Type<Book> type() {
            return TYPE;
        }
    }

    /** Servidor -> cliente: diario de missoes. */
    public record Journal(String data) implements CustomPacketPayload {
        public static final Type<Journal> TYPE = new Type<>(Vharok.id("journal"));
        public static final StreamCodec<ByteBuf, Journal> CODEC = ByteBufCodecs.STRING_UTF8.map(Journal::new, Journal::data);

        @Override
        public Type<Journal> type() {
            return TYPE;
        }
    }

    static void register(RegisterPayloadHandlersEvent event) {
        event.registrar("3")
                .playToServer(Action.TYPE, Action.CODEC, (payload, context) -> context.enqueueWork(() -> {
                    if (context.player() instanceof ServerPlayer player) handle(player, payload.action());
                }))
                .playToClient(Book.TYPE, Book.CODEC)
                .playToClient(Journal.TYPE, Journal.CODEC)
                .playToClient(Appearance.Open.TYPE, Appearance.Open.CODEC)
                .playToClient(Anim.Play.TYPE, Anim.Play.CODEC);
    }

    static void handle(ServerPlayer player, String action) {
        if (action.equals("swing")) {
            Combat.swing(player);
            return;
        }
        if (Progress.clazz(player).isEmpty()) return;
        if (action.equals("talk")) {
            Quests.talk(player);
            return;
        }
        if (action.equals("look")) {
            Appearance.open(player);
            return;
        }
        if (action.startsWith("look:")) {
            Appearance.set(player, action.substring(5));
            return;
        }
        if (action.startsWith("learn:")) Skills.learn(player, action.substring(6));
        if (action.startsWith("choose:")) {
            String c = action.substring(7);
            if (c.equals("reacender") || c.equals("matar") || c.equals("tomar")) Quests.choose(player, c);
        }
        Progress p = Progress.of(player);
        if (action.equals("journal") || action.startsWith("choose:")) {
            PacketDistributor.sendToPlayer(player, new Journal(String.join(";", "" + p.stage, "" + p.count,
                    "" + Quests.STAGES[p.stage].amount(), p.side, "" + p.sideCount, "" + SideQuests.amount(p.side), "" + p.bounty)));
            return;
        }
        String data = String.join(";", "" + p.level, "" + p.xp, "" + p.xpNeeded(), "" + p.points, "" + p.mana,
                "" + p.stage, String.join(",", p.skills));
        PacketDistributor.sendToPlayer(player, new Book(data));
    }

    private Net() {}
}
