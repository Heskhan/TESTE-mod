package br.vharok.rpg;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;

/** Segunda entrada do mod "vharok": conteudo novo (armas e combate). */
@Mod("vharok")
public class VharokRpg {
    public VharokRpg(IEventBus modBus) {
        Weapons.register(modBus);
        NeoForge.EVENT_BUS.addListener(Combat::onAttack);
        NeoForge.EVENT_BUS.addListener(Combat::onLogout);
    }
}
