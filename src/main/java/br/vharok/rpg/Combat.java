package br.vharok.rpg;

import br.vharok.Vharok;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.entity.player.AttackEntityEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;

/**
 * Combate por estilo (inspirado no Better Combat): cada golpe varre um arco,
 * golpes seguidos formam um combo e o ultimo e um golpe final.
 * A classe certa para a arma causa mais dano.
 */
final class Combat {
    private static final int COMBO_WINDOW = 30; // ticks
    private static final Map<UUID, State> STATES = new HashMap<>();

    private record State(Style style, int step, int tick) {}

    static void onAttack(AttackEntityEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        if (!(event.getTarget() instanceof LivingEntity target)) return;
        Weapons.Info weapon = weapon(player);
        // Golpe sem recarga nao conta: evita combo por clique repetido.
        if (weapon == null || player.getAttackStrengthScale(0.5f) < 0.85f) return;

        Style style = weapon.style();
        State last = STATES.get(player.getUUID());
        boolean chained = last != null && last.style() == style && player.tickCount - last.tick() <= COMBO_WINDOW;
        int step = chained ? last.step() % style.combo + 1 : 1;
        STATES.put(player.getUUID(), new State(style, step, player.tickCount));
        boolean finisher = step == style.combo;
        Anim.play(player, style.ordinal(), step);

        boolean mastery = weapon.clazz().equals(player.getData(Vharok.CHARACTER.get()).clazz().toUpperCase(java.util.Locale.ROOT));
        float damage = (2.0f + 6.0f * style.splash) * (mastery ? 1.35f : 1.0f) * (finisher ? 1.8f : 1.0f);

        ServerLevel level = (ServerLevel) player.level();
        Vec3 look = player.getLookAngle();
        Vec3 flat = new Vec3(look.x, 0, look.z).normalize();
        double reach = style.reach + (finisher ? 0.8 : 0.0);
        for (LivingEntity other : level.getEntitiesOfClass(LivingEntity.class, player.getBoundingBox().inflate(reach),
                e -> e != player && e != target && e.isAlive() && !e.isAlliedTo(player))) {
            Vec3 to = new Vec3(other.getX() - player.getX(), 0, other.getZ() - player.getZ());
            if (to.length() > reach || to.normalize().dot(flat) < style.minDot) continue;
            if (!player.hasLineOfSight(other)) continue;
            if (other.hurtServer(level, player.damageSources().playerAttack(player), damage)) {
                shove(other, flat, style.push * (finisher ? 1.6 : 1.0));
            }
        }
        if (finisher) {
            shove(target, flat, style.push);
            level.sendParticles(ParticleTypes.SWEEP_ATTACK, target.getX(), target.getY() + 1.0, target.getZ(), 3, 0.6, 0.2, 0.6, 0.0);
            level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.PLAYER_ATTACK_CRIT, SoundSource.PLAYERS, 1.0f, 0.8f);
            player.sendOverlayMessage(Component.translatable("vharok.finisher"));
        } else {
            player.sendOverlayMessage(Component.translatable("vharok.combo", step, style.combo));
        }
    }

    /** Golpe no ar: so anima, seguindo a sequencia. */
    static void swing(ServerPlayer player) {
        Weapons.Info weapon = weapon(player);
        if (weapon == null) return;
        Style style = weapon.style();
        State last = STATES.get(player.getUUID());
        boolean chained = last != null && last.style() == style && player.tickCount - last.tick() <= COMBO_WINDOW;
        if (chained && player.tickCount - last.tick() < 6) return;
        int step = chained ? last.step() % style.combo + 1 : 1;
        STATES.put(player.getUUID(), new State(style, step, player.tickCount));
        Anim.play(player, style.ordinal(), step);
    }

    /** A arma na mao; o monge de maos vazias luta desarmado. */
    private static Weapons.Info weapon(ServerPlayer player) {
        if (player.getMainHandItem().isEmpty()) return monk(player) ? new Weapons.Info(Style.DESARMADO, "MONK") : null;
        return Weapons.info(player.getMainHandItem());
    }

    private static boolean monk(ServerPlayer player) {
        return Progress.clazz(player).equals("MONK");
    }

    /** Dano extra do monge sem arma, crescendo com o nivel. */
    static void onTick(net.neoforged.neoforge.event.tick.PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || player.tickCount % 5 != 0) return;
        var attribute = player.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.ATTACK_DAMAGE);
        if (attribute == null) return;
        var id = Vharok.id("unarmed");
        if (player.getMainHandItem().isEmpty() && monk(player)) {
            attribute.addOrUpdateTransientModifier(new net.minecraft.world.entity.ai.attributes.AttributeModifier(id,
                    4.0 + Progress.of(player).level * 0.4, net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation.ADD_VALUE));
        } else {
            attribute.removeModifier(id);
        }
    }

    private static void shove(LivingEntity entity, Vec3 direction, double force) {
        entity.push(direction.x * force, force * 0.25, direction.z * force);
        entity.needsSync = true;
    }

    static void onLogout(PlayerEvent.PlayerLoggedOutEvent event) {
        STATES.remove(event.getEntity().getUUID());
    }

    private Combat() {}
}
