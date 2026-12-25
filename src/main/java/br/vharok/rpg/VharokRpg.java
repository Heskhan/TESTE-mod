package br.vharok.rpg;

import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;

/** Segunda entrada do mod "vharok": armas, combate, magias, habilidades, reinos e missoes. */
@Mod("vharok")
public class VharokRpg {
    public VharokRpg(IEventBus modBus) {
        Weapons.register(modBus);
        Progress.register(modBus);
        Entities.register(modBus);
        Kingdoms.register(modBus);
        Appearance.register(modBus);
        NeoForge.EVENT_BUS.addListener(Appearance::onTick);
        NeoForge.EVENT_BUS.addListener(Appearance::onLogin);
        NeoForge.EVENT_BUS.addListener(Appearance::onRespawn);
        NeoForge.EVENT_BUS.addListener(Appearance::onLogout);
        NeoForge.EVENT_BUS.addListener(Combat::onTick);
        NeoForge.EVENT_BUS.addListener(Magic::onSummonTick);
        modBus.addListener(Net::register);
        NeoForge.EVENT_BUS.addListener(Combat::onAttack);
        NeoForge.EVENT_BUS.addListener(Combat::onLogout);
        NeoForge.EVENT_BUS.addListener(SideQuests::onDeath);
        NeoForge.EVENT_BUS.addListener(Magic::onUse);
        NeoForge.EVENT_BUS.addListener(Magic::onTick);
        NeoForge.EVENT_BUS.addListener(Kingdoms::onTick);
        NeoForge.EVENT_BUS.addListener(Quests::onInteract);
        NeoForge.EVENT_BUS.addListener(Quests::onDeath);
        NeoForge.EVENT_BUS.addListener(Commands2::register);
        NeoForge.EVENT_BUS.addListener((PlayerEvent.PlayerLoggedInEvent event) -> {
            if (event.getEntity() instanceof ServerPlayer player) Skills.apply(player);
        });
        NeoForge.EVENT_BUS.addListener((PlayerEvent.PlayerRespawnEvent event) -> {
            if (event.getEntity() instanceof ServerPlayer player) Skills.apply(player);
        });
    }
}
