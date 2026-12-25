package br.vharok.rpg;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;
import net.neoforged.neoforge.client.network.event.RegisterClientPayloadHandlersEvent;
import net.neoforged.neoforge.common.NeoForge;

/** Tecla K abre o livro do personagem. */
@Mod(value = "vharok", dist = Dist.CLIENT)
public class VharokRpgClient {
    private static final KeyMapping BOOK = new KeyMapping("key.vharok.book", InputConstants.KEY_K, KeyMapping.Category.MISC);

    public VharokRpgClient(IEventBus modBus) {
        modBus.addListener((RegisterKeyMappingsEvent event) -> event.register(BOOK));
        modBus.addListener((RegisterClientPayloadHandlersEvent event) -> event.register(Net.Book.TYPE,
                (payload, context) -> context.enqueueWork(() -> Minecraft.getInstance().gui.setScreen(new BookScreen(payload.data())))));
        modBus.addListener((EntityRenderersEvent.RegisterRenderers event) -> event.registerEntityRenderer(Entities.NPC.get(), NpcRenderer::new));
        modBus.addListener((EntityRenderersEvent.RegisterLayerDefinitions event) -> event.registerLayerDefinition(NpcRenderer.LAYER, NpcRenderer::layer));
        ClientAnim.register(modBus);
        NeoForge.EVENT_BUS.addListener((ClientTickEvent.Post event) -> {
            while (BOOK.consumeClick()) ClientPacketDistributor.sendToServer(new Net.Action("open"));
        });
    }
}
