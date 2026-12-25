package br.vharok.rpg;

import br.vharok.Vharok;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.function.Supplier;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

/** Nivel, habilidades, mana e missoes de um personagem. */
public final class Progress {
    int level = 1;
    int xp;
    int points = 1;
    final List<String> skills = new ArrayList<>();
    int mana = 50;
    int spell;
    int stage;
    int count;
    int bounty = -1;   // -1: sem contrato
    long questPlace;   // povoado onde a ultima etapa foi entregue
    String side = "";  // profissao de quem deu a missao secundaria
    int sideCount;
    long sidePlace;

    private static final MapCodec<Progress> CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
            Codec.INT.optionalFieldOf("level", 1).forGetter(p -> p.level),
            Codec.INT.optionalFieldOf("xp", 0).forGetter(p -> p.xp),
            Codec.INT.optionalFieldOf("points", 1).forGetter(p -> p.points),
            Codec.STRING.listOf().optionalFieldOf("skills", List.of()).forGetter(p -> p.skills),
            Codec.INT.optionalFieldOf("mana", 50).forGetter(p -> p.mana),
            Codec.INT.optionalFieldOf("spell", 0).forGetter(p -> p.spell),
            Codec.INT.optionalFieldOf("stage", 0).forGetter(p -> p.stage),
            Codec.INT.optionalFieldOf("count", 0).forGetter(p -> p.count),
            Codec.INT.optionalFieldOf("bounty", -1).forGetter(p -> p.bounty),
            Codec.LONG.optionalFieldOf("quest_place", 0L).forGetter(p -> p.questPlace),
            Codec.STRING.optionalFieldOf("side", "").forGetter(p -> p.side),
            Codec.INT.optionalFieldOf("side_count", 0).forGetter(p -> p.sideCount),
            Codec.LONG.optionalFieldOf("side_place", 0L).forGetter(p -> p.sidePlace)
    ).apply(i, (level, xp, points, skills, mana, spell, stage, count, bounty, place, side, sideCount, sidePlace) -> {
        Progress p = new Progress();
        p.level = level;
        p.xp = xp;
        p.points = points;
        p.skills.addAll(skills);
        p.mana = mana;
        p.spell = spell;
        p.stage = stage;
        p.count = count;
        p.bounty = bounty;
        p.questPlace = place;
        p.side = side;
        p.sideCount = sideCount;
        p.sidePlace = sidePlace;
        return p;
    }));

    private static final DeferredRegister<AttachmentType<?>> ATTACHMENTS =
            DeferredRegister.create(NeoForgeRegistries.ATTACHMENT_TYPES, "vharok");
    private static final Supplier<AttachmentType<Progress>> TYPE = ATTACHMENTS.register("progress",
            () -> AttachmentType.builder(() -> new Progress()).serialize(CODEC).copyOnDeath().build());

    static void register(IEventBus modBus) {
        ATTACHMENTS.register(modBus);
    }

    static Progress of(Player player) {
        return player.getData(TYPE.get());
    }

    /** Classe do personagem em maiusculas; vazia antes da criacao. */
    static String clazz(Player player) {
        return player.getData(Vharok.CHARACTER.get()).clazz().toUpperCase(Locale.ROOT);
    }

    static String patron(Player player) {
        return player.getData(Vharok.CHARACTER.get()).patron().toUpperCase(Locale.ROOT);
    }

    int xpNeeded() {
        return 20 + level * 15;
    }

    /** Pontos gastos em um ramo (0 a 3). */
    int rank(String branch) {
        int n = 0;
        for (String s : skills) {
            if (s.startsWith(branch)) n++;
        }
        return n;
    }
}
