package br.vharok.rpg;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.npc.villager.Villager;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class Entities {
    private static final DeferredRegister.Entities ENTITIES = DeferredRegister.createEntities("vharok");

    static final DeferredHolder<EntityType<?>, EntityType<NpcEntity>> NPC = ENTITIES.registerEntityType(
            "npc", NpcEntity::new, MobCategory.MISC, builder -> builder.sized(0.6f, 1.95f).eyeHeight(1.62f).clientTrackingRange(10));

    static void register(IEventBus modBus) {
        ENTITIES.register(modBus);
        modBus.addListener((EntityAttributeCreationEvent event) -> event.put(NPC.get(), Villager.createAttributes().build()));
    }

    private Entities() {}
}
