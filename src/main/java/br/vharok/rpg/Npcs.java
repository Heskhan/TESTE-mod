package br.vharok.rpg;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.entity.npc.villager.VillagerProfession;

/** NPCs: aldeoes com nome gerado e profissao; a rotina (trabalho, praca, sono) e a do jogo. */
final class Npcs {
    static final String KEY = "vharok_npc";

    enum Job {
        ARAUTO(VillagerProfession.CARTOGRAPHER),
        GUARDA(VillagerProfession.WEAPONSMITH),
        FERREIRO(VillagerProfession.TOOLSMITH),
        ARMEIRO(VillagerProfession.ARMORER),
        TAVERNEIRO(VillagerProfession.BUTCHER),
        SACERDOTE(VillagerProfession.CLERIC),
        ESCRIBA(VillagerProfession.LIBRARIAN),
        FAZENDEIRO(VillagerProfession.FARMER),
        CACADOR(VillagerProfession.FLETCHER),
        PESCADOR(VillagerProfession.FISHERMAN);

        final ResourceKey<VillagerProfession> profession;

        Job(ResourceKey<VillagerProfession> profession) {
            this.profession = profession;
        }
    }

    private static final String[] FIRST = {"Al", "Bel", "Cor", "Dra", "El", "Fen", "Gar", "Hel", "Is", "Kor", "Lun", "Mor", "Nyx", "Or", "Per", "Ral", "Sev", "Tho", "Val", "Zul"};
    private static final String[] MIDDLE = {"a", "e", "i", "o", "an", "en", "ar", "or"};
    private static final String[] LAST = {"ric", "dan", "wyn", "mir", "th", "ra", "na", "dor", "lis", "gar", "vek", "ia"};

    static String name(RandomSource random) {
        return FIRST[random.nextInt(FIRST.length)] + MIDDLE[random.nextInt(MIDDLE.length)] + LAST[random.nextInt(LAST.length)];
    }

    static void spawn(ServerLevel level, BlockPos pos, Job job) {
        Villager villager = EntityTypes.VILLAGER.create(level, EntitySpawnReason.STRUCTURE);
        if (villager == null) return;
        villager.setPos(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5);
        villager.setCustomName(Component.translatable("vharok.npc.named", name(level.getRandom()),
                Component.translatable("vharok.job." + job.name().toLowerCase(java.util.Locale.ROOT))));
        villager.setVillagerData(villager.getVillagerData()
                .withProfession(level.registryAccess().lookupOrThrow(Registries.VILLAGER_PROFESSION).getOrThrow(job.profession))
                .withLevel(2));
        villager.setPersistenceRequired();
        villager.getPersistentData().putString(KEY, job.name());
        level.addFreshEntity(villager);
    }

    static boolean isNpc(Entity entity) {
        return !job(entity).isEmpty();
    }

    static String job(Entity entity) {
        return entity.getPersistentData().getStringOr(KEY, "");
    }

    private Npcs() {}
}
