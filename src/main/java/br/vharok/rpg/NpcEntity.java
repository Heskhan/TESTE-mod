package br.vharok.rpg;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.level.Level;

/** NPC de Vharok: mesma mente (rotina, trabalho, comercio) de um aldeao, com corpo e roupa proprios. */
public class NpcEntity extends Villager {
    public NpcEntity(EntityType<? extends Villager> type, Level level) {
        super(type, level);
    }
}
