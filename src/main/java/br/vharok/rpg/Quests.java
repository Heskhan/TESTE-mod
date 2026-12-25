package br.vharok.rpg;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;

/** Historia principal em tres atos, entregue pelos Arautos, e contratos repetiveis dos Guardas. */
final class Quests {
    static final String BOSS = "vharok_boss";

    enum Kind { FALAR, MATAR, CHEFE, VIAJAR, ESCOLHA, FIM }

    record Stage(Kind kind, int amount) {}

    static final Stage[] STAGES = {
            new Stage(Kind.FALAR, 1),     // 0  o rei sumiu
            new Stage(Kind.MATAR, 8),     // 1  mortos que lembram
            new Stage(Kind.FALAR, 1),     // 2
            new Stage(Kind.VIAJAR, 1),    // 3  outro povoado
            new Stage(Kind.CHEFE, 1),     // 4  Cavaleiro de Cinzas
            new Stage(Kind.MATAR, 15),    // 5  Ato 2
            new Stage(Kind.VIAJAR, 1),    // 6
            new Stage(Kind.CHEFE, 1),     // 7  Guardiao do Coracao
            new Stage(Kind.VIAJAR, 1),    // 8  Ato 3
            new Stage(Kind.CHEFE, 1),     // 9  Vharok
            new Stage(Kind.ESCOLHA, 1),   // 10
            new Stage(Kind.FIM, 1)        // 11
    };

    static final int BOUNTY = 6;

    static void onInteract(PlayerInteractEvent.EntityInteract event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        String job = Npcs.job(event.getTarget());
        boolean herald = job.equals("ARAUTO");
        boolean guard = job.equals("GUARDA") && !player.isShiftKeyDown();
        // Agachado: os demais oferecem missoes secundarias. De pe, comercio normal.
        boolean side = player.isShiftKeyDown() && SideQuests.offers(job);
        if ((!herald && !guard && !side) || Progress.clazz(player).isEmpty()) return;
        event.setCancellationResult(InteractionResult.SUCCESS);
        event.setCanceled(true);
        if (event.getHand() != InteractionHand.MAIN_HAND) return;
        if (herald) herald(player, event.getTarget().blockPosition().asLong());
        else if (guard) bounty(player);
        else SideQuests.talk(player, job, event.getTarget().blockPosition().asLong());
    }

    /** Tecla G: missao do NPC que o jogador esta olhando. */
    static void talk(ServerPlayer player) {
        if (Progress.clazz(player).isEmpty()) return;
        var eye = player.getEyePosition();
        var look = player.getLookAngle();
        LivingEntity best = null;
        double bestDot = 0.9;
        for (LivingEntity e : player.level().getEntitiesOfClass(LivingEntity.class, player.getBoundingBox().inflate(5), Npcs::isNpc)) {
            double dot = e.getEyePosition().subtract(eye).normalize().dot(look);
            if (dot > bestDot && player.hasLineOfSight(e)) {
                best = e;
                bestDot = dot;
            }
        }
        if (best == null) {
            player.sendOverlayMessage(Component.translatable("vharok.talk.nobody"));
            return;
        }
        String job = Npcs.job(best);
        if (job.equals("ARAUTO")) herald(player, best.blockPosition().asLong());
        else if (job.equals("GUARDA")) bounty(player);
        else if (SideQuests.offers(job)) SideQuests.talk(player, job, best.blockPosition().asLong());
        else player.sendOverlayMessage(Component.translatable("vharok.talk.noquest"));
    }

    private static void say(ServerPlayer player, String key, Object... args) {
        player.sendSystemMessage(Component.translatable(key, args));
    }

    private static void herald(ServerPlayer player, long place) {
        Progress p = Progress.of(player);
        Stage stage = STAGES[p.stage];
        switch (stage.kind()) {
            case FALAR -> advance(player, place);
            case MATAR -> {
                if (p.count >= stage.amount()) advance(player, place);
                else say(player, "vharok.quest.progress", p.count, stage.amount());
            }
            case VIAJAR -> {
                // vale outro Arauto, longe do que entregou a etapa anterior
                if (net.minecraft.core.BlockPos.of(place).distSqr(net.minecraft.core.BlockPos.of(p.questPlace)) > 100 * 100) advance(player, place);
                else say(player, "vharok.quest.travel");
            }
            case CHEFE -> {
                if (p.count >= 1) advance(player, place);
                else summon(player, p.stage);
            }
            case ESCOLHA -> say(player, "vharok.quest.choose");
            case FIM -> say(player, "vharok.quest.done");
        }
    }

    private static void advance(ServerPlayer player, long place) {
        Progress p = Progress.of(player);
        say(player, "vharok.quest." + p.stage + ".talk");
        Skills.gainXp(player, 30 + p.stage * 15);
        give(player, new ItemStack(Items.EMERALD, 3 + p.stage));
        p.stage++;
        p.count = 0;
        p.questPlace = place;
        say(player, "vharok.quest.new", Component.translatable("vharok.quest." + p.stage + ".goal"));
    }

    static void give(ServerPlayer player, ItemStack stack) {
        if (!player.getInventory().add(stack)) player.spawnAtLocation((ServerLevel) player.level(), stack);
    }

    private static void summon(ServerPlayer player, int stage) {
        ServerLevel level = (ServerLevel) player.level();
        if (!level.getEntitiesOfClass(Mob.class, player.getBoundingBox().inflate(64),
                m -> m.getPersistentData().getIntOr(BOSS, -1) == stage).isEmpty()) {
            say(player, "vharok.quest.boss_near");
            return;
        }
        EntityType<? extends Mob> type = stage == 7 ? EntityTypes.HUSK : EntityTypes.WITHER_SKELETON;
        Mob boss = type.create(level, EntitySpawnReason.EVENT);
        if (boss == null) return;
        boss.setPos(player.getX() + 6, player.getY() + 0.5, player.getZ() + 6);
        double health = stage == 4 ? 80 : stage == 7 ? 150 : 320;
        boss.getAttribute(Attributes.MAX_HEALTH).setBaseValue(health);
        boss.setHealth((float) health);
        if (stage == 9) boss.getAttribute(Attributes.SCALE).setBaseValue(2.0);
        boss.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 20 * 3600, 0));
        boss.setCustomName(Component.translatable("vharok.boss." + stage));
        boss.setCustomNameVisible(true);
        boss.setPersistenceRequired();
        boss.getPersistentData().putInt(BOSS, stage);
        boss.setTarget(player);
        level.addFreshEntity(boss);
        say(player, "vharok.boss." + stage + ".appear");
    }

    private static void bounty(ServerPlayer player) {
        Progress p = Progress.of(player);
        if (p.bounty < 0) {
            p.bounty = 0;
            say(player, "vharok.bounty.start", BOUNTY);
        } else if (p.bounty < BOUNTY) {
            say(player, "vharok.bounty.progress", p.bounty, BOUNTY);
        } else {
            p.bounty = -1;
            give(player, new ItemStack(Items.EMERALD, 8));
            Skills.gainXp(player, 40);
            say(player, "vharok.bounty.done");
        }
    }

    static void onDeath(LivingDeathEvent event) {
        if (!(event.getSource().getEntity() instanceof ServerPlayer player)) return;
        LivingEntity victim = event.getEntity();
        if (Npcs.isNpc(victim)) return;
        Progress p = Progress.of(player);
        Stage stage = STAGES[p.stage];
        int boss = victim.getPersistentData().getIntOr(BOSS, -1);
        if (stage.kind() == Kind.MATAR && victim.isInvertedHealAndHarm() && p.count < stage.amount()) {
            p.count++;
            player.sendOverlayMessage(Component.translatable("vharok.quest.progress", p.count, stage.amount()));
        } else if (stage.kind() == Kind.CHEFE && boss == p.stage) {
            p.count = 1;
            say(player, "vharok.quest.boss_down");
        }
        if (p.bounty >= 0 && p.bounty < BOUNTY && victim instanceof net.minecraft.world.entity.monster.Enemy) p.bounty++;
        Skills.gainXp(player, Math.max(1, (int) victim.getMaxHealth() / 3));
    }

    /** Escolha final: reacender, matar ou tomar. */
    static boolean choose(ServerPlayer player, String choice) {
        Progress p = Progress.of(player);
        if (STAGES[p.stage].kind() != Kind.ESCOLHA) return false;
        p.stage++;
        p.points += 3;
        say(player, "vharok.ending." + choice);
        return true;
    }

    private Quests() {}
}
