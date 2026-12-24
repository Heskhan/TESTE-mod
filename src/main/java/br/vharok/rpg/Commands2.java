package br.vharok.rpg;

import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.event.RegisterCommandsEvent;

/** /vharok livro, /vharok reinos e um teste de construcao para administradores. */
final class Commands2 {
    static void register(RegisterCommandsEvent event) {
        event.getDispatcher().register(Commands.literal("vharok")
                .then(Commands.literal("livro").executes(c -> {
                    Net.handle(c.getSource().getPlayerOrException(), "open");
                    return 1;
                }))
                .then(Commands.literal("reinos").executes(c -> {
                    ServerPlayer player = c.getSource().getPlayerOrException();
                    for (Kingdoms.Site s : Kingdoms.nearby(player).subList(0, 4)) {
                        player.sendSystemMessage(Component.translatable("vharok.site.list",
                                Component.translatable("vharok.site." + s.type().name().toLowerCase(java.util.Locale.ROOT)),
                                s.name(), s.x(), s.z(), (int) Kingdoms.distance(player, s)));
                    }
                    return 1;
                }))
                .then(Commands.literal("testar_reinos")
                        .requires(Commands.hasPermission(Commands.LEVEL_GAMEMASTERS))
                        .executes(c -> {
                            var level = c.getSource().getLevel();
                            int i = 0;
                            for (Kingdoms.Type type : Kingdoms.Type.values()) {
                                Kingdoms.build(level, new Kingdoms.Site(i, type, i * 80, 0, "Teste"));
                                i++;
                            }
                            c.getSource().sendSuccess(() -> Component.literal("vharok: reinos de teste construidos"), false);
                            return 1;
                        })));
    }

    private Commands2() {}
}
