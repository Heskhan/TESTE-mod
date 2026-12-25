package br.vharok.rpg;

import br.vharok.Vharok;
import br.vharok.compat.CpmBridge;
import br.vharok.data.CharacterData;
import br.vharok.data.Race;
import br.vharok.model.Looks;
import com.mojang.serialization.Codec;
import com.tom.cpm.api.ICommonAPI;
import io.netty.buffer.ByteBuf;
import java.util.Base64;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.function.Supplier;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

/** Aparencia das racas humanoides, e a arma inicial da classe. */
public final class Appearance {
    /** Servidor -> cliente: abre a tela com "g,cabelo,cor,barba,pele,olhos,roupa". */
    public record Open(String look) implements CustomPacketPayload {
        public static final Type<Open> TYPE = new Type<>(Vharok.id("look"));
        public static final StreamCodec<ByteBuf, Open> CODEC = ByteBufCodecs.STRING_UTF8.map(Open::new, Open::look);

        @Override
        public Type<Open> type() {
            return TYPE;
        }
    }

    private static final DeferredRegister<AttachmentType<?>> ATTACHMENTS =
            DeferredRegister.create(NeoForgeRegistries.ATTACHMENT_TYPES, "vharok");
    private static final Supplier<AttachmentType<String>> LOOK = ATTACHMENTS.register("look",
            () -> AttachmentType.builder(() -> "").serialize(Codec.STRING.fieldOf("look")).copyOnDeath().build());
    private static final Supplier<AttachmentType<Boolean>> KIT = ATTACHMENTS.register("class_weapon",
            () -> AttachmentType.builder(() -> false).serialize(Codec.BOOL.fieldOf("given")).copyOnDeath().build());

    /** Ticks que faltam para reaplicar o modelo depois de entrar ou renascer. */
    private static final Map<UUID, Integer> WAIT = new HashMap<>();
    private static final java.util.Set<UUID> ASKED = new java.util.HashSet<>();

    static void register(IEventBus modBus) {
        ATTACHMENTS.register(modBus);
    }

    static boolean humanoid(Race race) {
        if (race == null) return false;
        return switch (race) {
            case DRAGONBORN, TYRANNOSAURIAN, TRICERATOPSIAN, RAPTORSAURIAN, SPINOSAURIAN -> false;
            default -> true;
        };
    }

    private static CharacterData data(Player player) {
        return player.getData(Vharok.CHARACTER.get());
    }

    private static int[] parse(String look) {
        int[] o = new int[Looks.OPTIONS];
        String[] s = look.split(",");
        for (int i = 0; i < o.length && i < s.length; i++) {
            try {
                o[i] = Math.floorMod(Integer.parseInt(s[i]), Looks.COUNT[i]);
            } catch (NumberFormatException ignored) {
                o[i] = 0;
            }
        }
        return o;
    }

    private static String format(int[] o) {
        StringBuilder b = new StringBuilder();
        for (int v : o) b.append(b.isEmpty() ? "" : ",").append(v);
        return b.toString();
    }

    private static String defaults(Race race) {
        return race == Race.DWARF ? "0,1,2,3,0,0,0" : "0,1,1,0,0,0,0";
    }

    static void open(ServerPlayer player) {
        CharacterData d = data(player);
        if (!d.isCreated() || !humanoid(d.raceValue())) {
            player.sendOverlayMessage(net.minecraft.network.chat.Component.translatable("vharok.look.unavailable"));
            return;
        }
        if (player.getData(LOOK.get()).isEmpty()) {
            player.setData(LOOK.get(), defaults(d.raceValue()));
            apply(player);
        }
        PacketDistributor.sendToPlayer(player, new Open(player.getData(LOOK.get())));
    }

    static void set(ServerPlayer player, String look) {
        CharacterData d = data(player);
        if (!d.isCreated() || !humanoid(d.raceValue())) return;
        player.setData(LOOK.get(), format(parse(look)));
        apply(player);
    }

    private static void apply(ServerPlayer player) {
        CharacterData d = data(player);
        String look = player.getData(LOOK.get());
        if (look.isEmpty() || !d.isCreated() || !humanoid(d.raceValue())) return;
        try {
            var field = CpmBridge.class.getDeclaredField("common");
            field.setAccessible(true);
            ICommonAPI cpm = (ICommonAPI) field.get(null);
            if (cpm == null) return;
            Race race = d.raceValue();
            var list = d.colors().size() == 4 ? d.colors() : race.colors();
            int[] colors = list.stream().mapToInt(Integer::intValue).toArray();
            byte[] model = Looks.encode(race.id(), race.hasModel, colors, parse(look));
            cpm.setPlayerModel(Player.class, player, Base64.getEncoder().encodeToString(model), true, false);
        } catch (Exception e) {
            com.mojang.logging.LogUtils.getLogger().error("vharok: aparencia nao aplicada", e);
        }
    }

    static void onTick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        UUID id = player.getUUID();
        Integer wait = WAIT.get(id);
        if (wait != null) {
            if (wait > 0) {
                WAIT.put(id, wait - 1);
            } else {
                WAIT.remove(id);
                apply(player);
            }
        }
        if (player.tickCount % 10 != 0) return;
        CharacterData d = data(player);
        if (!d.isCreated()) {   // personagem novo ou apagado
            if (!player.getData(LOOK.get()).isEmpty()) player.setData(LOOK.get(), "");
            if (player.getData(KIT.get())) player.setData(KIT.get(), false);
            ASKED.remove(id);
            return;
        }
        if (!player.getData(KIT.get())) {
            player.setData(KIT.get(), true);
            var weapon = Weapons.starter(d.classValue().name());
            if (weapon != null) Quests.give(player, new net.minecraft.world.item.ItemStack(weapon));
        }
        if (player.getData(LOOK.get()).isEmpty() && humanoid(d.raceValue()) && ASKED.add(id)) open(player);
    }

    static void onLogin(PlayerEvent.PlayerLoggedInEvent event) {
        WAIT.put(event.getEntity().getUUID(), 40);
    }

    static void onRespawn(PlayerEvent.PlayerRespawnEvent event) {
        WAIT.put(event.getEntity().getUUID(), 20);
    }

    static void onLogout(PlayerEvent.PlayerLoggedOutEvent event) {
        WAIT.remove(event.getEntity().getUUID());
        ASKED.remove(event.getEntity().getUUID());
    }

    private Appearance() {}
}
