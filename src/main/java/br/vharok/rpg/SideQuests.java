package br.vharok.rpg;

import java.util.Locale;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;

/** Uma missao secundaria por vez, diferente para cada profissao. */
final class SideQuests {
    static boolean offers(String job) {
        return amount(job) > 0;
    }

    static int amount(String job) {
        return switch (job) {
            case "FAZENDEIRO" -> 16;
            case "ARMEIRO" -> 12;
            case "FERREIRO", "SACERDOTE" -> 8;
            case "CACADOR" -> 6;
            case "PESCADOR" -> 5;
            case "TAVERNEIRO" -> 3;
            case "ESCRIBA" -> 1;
            default -> 0;
        };
    }

    private static Item wanted(String job) {
        return switch (job) {
            case "FERREIRO" -> Items.IRON_INGOT;
            case "ARMEIRO" -> Items.LEATHER;
            case "FAZENDEIRO" -> Items.WHEAT;
            case "PESCADOR" -> Items.COD;
            default -> null;
        };
    }

    static void talk(ServerPlayer player, String job, long place) {
        Progress p = Progress.of(player);
        if (p.side.isEmpty()) {
            p.side = job;
            p.sideCount = 0;
            p.sidePlace = place;
            say(player, "vharok.side." + job.toLowerCase(Locale.ROOT) + ".intro");
            say(player, "vharok.quest.new", Component.translatable("vharok.side." + job.toLowerCase(Locale.ROOT) + ".goal", amount(job)));
            return;
        }
        if (!p.side.equals(job)) {
            say(player, "vharok.side.busy");
            return;
        }
        Item item = wanted(job);
        if (item != null) p.sideCount += take(player, item, amount(job) - p.sideCount);
        // A carta do escriba vale em qualquer outro povoado.
        if (job.equals("ESCRIBA") && net.minecraft.core.BlockPos.of(place).distSqr(net.minecraft.core.BlockPos.of(p.sidePlace)) > 100 * 100) p.sideCount = 1;
        if (p.sideCount >= amount(job)) {
            p.side = "";
            p.sideCount = 0;
            Quests.give(player, new ItemStack(Items.EMERALD, 10));
            if (job.equals("FERREIRO")) Quests.give(player, new ItemStack(Weapons.LONGSWORD.get()));
            if (job.equals("CACADOR")) Quests.give(player, new ItemStack(Weapons.HUNTING_SPEAR.get()));
            if (job.equals("SACERDOTE")) Quests.give(player, new ItemStack(Weapons.WAR_MACE.get()));
            Skills.gainXp(player, 60);
            say(player, "vharok.side.done");
        } else {
            say(player, "vharok.quest.progress", p.sideCount, amount(job));
        }
    }

    private static int take(ServerPlayer player, Item item, int max) {
        int taken = 0;
        var inventory = player.getInventory();
        for (int i = 0; i < inventory.getContainerSize() && taken < max; i++) {
            ItemStack stack = inventory.getItem(i);
            if (!stack.is(item)) continue;
            int n = Math.min(stack.getCount(), max - taken);
            stack.shrink(n);
            taken += n;
        }
        return taken;
    }

    static void onDeath(LivingDeathEvent event) {
        if (!(event.getSource().getEntity() instanceof ServerPlayer player)) return;
        Progress p = Progress.of(player);
        LivingEntity victim = event.getEntity();
        boolean counts = switch (p.side) {
            case "CACADOR" -> victim.getType() == EntityTypes.SPIDER;
            case "TAVERNEIRO" -> victim.getType() == EntityTypes.CREEPER;
            case "SACERDOTE" -> victim.isInvertedHealAndHarm();
            default -> false;
        };
        if (counts && p.sideCount < amount(p.side)) {
            p.sideCount++;
            player.sendOverlayMessage(Component.translatable("vharok.quest.progress", p.sideCount, amount(p.side)));
        }
    }

    private static void say(ServerPlayer player, String key, Object... args) {
        player.sendSystemMessage(Component.translatable(key, args));
    }

    private SideQuests() {}
}
