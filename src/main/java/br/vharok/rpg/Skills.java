package br.vharok.rpg;

import br.vharok.Vharok;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;

/** Arvore de habilidades: quatro ramos de tres niveis e um talento final. */
public final class Skills {
    public static final String[] BRANCHES = {"vigor", "forca", "agilidade", "arcano"};
    public static final String CAPSTONE = "mestre";
    private static final int CAPSTONE_LEVEL = 8;

    static boolean learn(ServerPlayer player, String id) {
        Progress p = Progress.of(player);
        if (p.points <= 0 || p.skills.contains(id) || !available(p, id)) return false;
        p.points--;
        p.skills.add(id);
        apply(player);
        return true;
    }

    /** O nivel anterior do mesmo ramo precisa estar aprendido. */
    private static boolean available(Progress p, String id) {
        if (id.equals(CAPSTONE)) {
            if (p.level < CAPSTONE_LEVEL) return false;
            for (String b : BRANCHES) {
                if (p.rank(b) == 3) return true;
            }
            return false;
        }
        for (String b : BRANCHES) {
            for (int tier = 1; tier <= 3; tier++) {
                if (id.equals(b + tier)) return tier == 1 || p.skills.contains(b + (tier - 1));
            }
        }
        return false;
    }

    static void apply(ServerPlayer player) {
        Progress p = Progress.of(player);
        boolean master = p.skills.contains(CAPSTONE);
        set(player, Attributes.MAX_HEALTH, "skill_health", p.rank("vigor") * 4.0 + (master ? 4.0 : 0), AttributeModifier.Operation.ADD_VALUE);
        set(player, Attributes.ATTACK_DAMAGE, "skill_damage", p.rank("forca") * 0.08 + (master ? 0.1 : 0), AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
        set(player, Attributes.MOVEMENT_SPEED, "skill_speed", p.rank("agilidade") * 0.05, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
        set(player, Attributes.ATTACK_SPEED, "skill_haste", p.rank("agilidade") * 0.05, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
    }

    private static void set(ServerPlayer player, Holder<Attribute> attribute, String name, double value, AttributeModifier.Operation op) {
        AttributeInstance instance = player.getAttribute(attribute);
        if (instance == null) return;
        instance.removeModifier(Vharok.id(name));
        if (value != 0) instance.addPermanentModifier(new AttributeModifier(Vharok.id(name), value, op));
    }

    static void gainXp(ServerPlayer player, int amount) {
        if (Progress.clazz(player).isEmpty()) return;
        Progress p = Progress.of(player);
        p.xp += amount;
        while (p.xp >= p.xpNeeded()) {
            p.xp -= p.xpNeeded();
            p.level++;
            p.points++;
            player.sendSystemMessage(Component.translatable("vharok.levelup", p.level));
            player.level().playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.PLAYER_LEVELUP, SoundSource.PLAYERS, 1.0f, 1.0f);
        }
    }

    private Skills() {}
}
