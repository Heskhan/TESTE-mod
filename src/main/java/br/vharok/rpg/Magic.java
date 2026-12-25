package br.vharok.rpg;

import br.vharok.Vharok;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.tick.EntityTickEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/** Clique direito com uma arma de Vharok lanca a magia; agachado, troca de magia. */
final class Magic {
    static int maxMana(ServerPlayer player) {
        return player.getData(Vharok.CHARACTER.get()).maxMana() + Progress.of(player).rank("arcano") * 25;
    }

    private static List<Spell> known(ServerPlayer player) {
        String clazz = Progress.clazz(player);
        String patron = Progress.patron(player);
        int level = Progress.of(player).level;
        List<Spell> out = new ArrayList<>();
        for (Spell s : Spell.values()) {
            if (s.clazz.equals(clazz) && s.level <= level && (s.patron.isEmpty() || s.patron.equals(patron))) out.add(s);
        }
        return out;
    }

    static void onUse(PlayerInteractEvent.RightClickItem event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        if (Weapons.info(event.getItemStack()) == null) return;
        List<Spell> spells = known(player);
        if (spells.isEmpty()) return;
        Progress p = Progress.of(player);
        if (player.isShiftKeyDown()) {
            p.spell = (p.spell + 1) % spells.size();
            Spell s = spells.get(p.spell);
            player.sendOverlayMessage(Component.translatable("vharok.spell.selected", Component.translatable(s.key()), s.cost));
        } else {
            Spell s = spells.get(p.spell % spells.size());
            if (p.mana < s.cost) {
                player.sendOverlayMessage(Component.translatable("vharok.spell.nomana", p.mana, s.cost));
            } else if (cast(player, s)) {
                p.mana -= s.cost;
                Anim.play(player, Anim.CAST, 1);
                player.sendOverlayMessage(Component.translatable("vharok.spell.cast", Component.translatable(s.key()), p.mana, maxMana(player)));
                player.getCooldowns().addCooldown(event.getItemStack(), 15);
            }
        }
        event.setCancellationResult(InteractionResult.SUCCESS);
        event.setCanceled(true);
    }

    static void onTick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || player.tickCount % 20 != 0) return;
        if (Progress.clazz(player).isEmpty()) return;
        Progress p = Progress.of(player);
        p.mana = Math.min(maxMana(player), p.mana + 3 + p.rank("arcano"));
    }

    private static boolean cast(ServerPlayer player, Spell spell) {
        ServerLevel level = (ServerLevel) player.level();
        float power = 1.0f + Progress.of(player).rank("arcano") * 0.1f + Progress.of(player).level * 0.03f;
        level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.EVOKER_CAST_SPELL, SoundSource.PLAYERS, 0.8f, 1.2f);
        switch (spell) {
            case MISSIL_ARCANO -> ray(player, ParticleTypes.END_ROD, 24, t -> hit(player, t, 6 * power));
            case BOLA_DE_FOGO -> {
                Vec3 at = ray(player, ParticleTypes.FLAME, 24, t -> { });
                for (LivingEntity t : around(player, at, 4)) {
                    hit(player, t, 9 * power);
                    t.igniteForSeconds(4);
                }
                level.sendParticles(ParticleTypes.EXPLOSION, at.x, at.y, at.z, 4, 1.0, 0.6, 1.0, 0.0);
            }
            case PASSO_NEBULOSO, PASSO_FEERICO -> {
                Vec3 look = player.getLookAngle();
                Vec3 flat = new Vec3(look.x, 0, look.z).normalize();
                double best = 0;
                for (double d = 1; d <= 10; d++) {
                    BlockPos pos = BlockPos.containing(player.getX() + flat.x * d, player.getY(), player.getZ() + flat.z * d);
                    if (!open(level, pos) || !open(level, pos.above())) break;
                    best = d;
                }
                if (best == 0) return false;
                level.sendParticles(ParticleTypes.PORTAL, player.getX(), player.getY() + 1, player.getZ(), 30, 0.3, 0.6, 0.3, 0.1);
                player.teleportTo(player.getX() + flat.x * best, player.getY(), player.getZ() + flat.z * best);
                if (spell == Spell.PASSO_FEERICO) effect(player, MobEffects.SPEED, 8, 1);
            }
            case RAIO_DE_FOGO -> ray(player, ParticleTypes.FLAME, 20, t -> {
                hit(player, t, 6 * power);
                t.igniteForSeconds(3);
            });
            case ONDA_TROVEJANTE -> {
                for (LivingEntity t : around(player, player.position(), 5)) {
                    hit(player, t, 7 * power);
                    Vec3 away = t.position().subtract(player.position()).normalize();
                    t.push(away.x * 1.4, 0.45, away.z * 1.4);
                    t.needsSync = true;
                }
                level.sendParticles(ParticleTypes.EXPLOSION, player.getX(), player.getY() + 1, player.getZ(), 6, 2.0, 0.2, 2.0, 0.0);
            }
            case RELAMPAGO, CHAMAR_RELAMPAGO -> {
                Vec3 at = ray(player, ParticleTypes.END_ROD, 30, t -> { });
                LightningBolt bolt = EntityTypes.LIGHTNING_BOLT.create(level, EntitySpawnReason.TRIGGERED);
                if (bolt == null) return false;
                bolt.setPos(at.x, at.y, at.z);
                level.addFreshEntity(bolt);
                for (LivingEntity t : around(player, at, 3)) hit(player, t, 8 * power);
            }
            case RAJADA_MISTICA -> ray(player, ParticleTypes.WITCH, 24, t -> hit(player, t, 6 * power));
            case CHAMA_INFERNAL -> {
                for (LivingEntity t : around(player, player.position(), 5)) {
                    hit(player, t, 6 * power);
                    t.igniteForSeconds(5);
                }
                level.sendParticles(ParticleTypes.FLAME, player.getX(), player.getY() + 0.5, player.getZ(), 80, 2.5, 0.3, 2.5, 0.02);
            }
            case SUSSURRO_DO_VAZIO -> {
                for (LivingEntity t : around(player, player.position(), 7)) {
                    hit(player, t, 4 * power);
                    effect(t, MobEffects.SLOWNESS, 6, 2);
                    effect(t, MobEffects.WEAKNESS, 6, 1);
                }
                level.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, player.getX(), player.getY() + 1, player.getZ(), 60, 3.0, 0.8, 3.0, 0.01);
            }
            case LUZ_CURATIVA, CURAR_FERIMENTOS, IMPOSICAO_DE_MAOS, PALAVRA_CURATIVA -> {
                for (ServerPlayer ally : level.getEntitiesOfClass(ServerPlayer.class, player.getBoundingBox().inflate(6))) {
                    ally.heal(8 * power);
                    level.sendParticles(ParticleTypes.HEART, ally.getX(), ally.getY() + 2, ally.getZ(), 5, 0.4, 0.3, 0.4, 0.0);
                }
            }
            case MALDICAO_DA_LAMINA, MARCA_DO_CACADOR -> {
                ray(player, ParticleTypes.WITCH, 24, t -> {
                    effect(t, MobEffects.GLOWING, 15, 0);
                    effect(t, MobEffects.WEAKNESS, 15, 0);
                    hit(player, t, 3 * power);
                });
                effect(player, MobEffects.STRENGTH, 10, 0);
            }
            case CHAMA_SAGRADA -> ray(player, ParticleTypes.END_ROD, 20, t -> {
                hit(player, t, (t.isInvertedHealAndHarm() ? 14 : 7) * power);
                t.igniteForSeconds(3);
            });
            case BENCAO -> party(player, MobEffects.RESISTANCE, MobEffects.REGENERATION);
            case CHICOTE_DE_ESPINHOS -> ray(player, ParticleTypes.HAPPY_VILLAGER, 10, t -> {
                hit(player, t, 7 * power);
                Vec3 pull = player.position().subtract(t.position()).normalize();
                t.push(pull.x, 0.3, pull.z);
                t.needsSync = true;
            });
            case ZOMBARIA -> ray(player, ParticleTypes.NOTE, 16, t -> {
                hit(player, t, 5 * power);
                effect(t, MobEffects.WEAKNESS, 8, 1);
            });
            case CANCAO_DE_CORAGEM -> party(player, MobEffects.STRENGTH, MobEffects.SPEED);
            case CANTIGA_DE_SONO -> {
                for (LivingEntity t : around(player, player.position(), 6)) effect(t, MobEffects.SLOWNESS, 8, 5);
                level.sendParticles(ParticleTypes.NOTE, player.getX(), player.getY() + 2, player.getZ(), 30, 3.0, 0.5, 3.0, 0.0);
            }
            case GOLPE_DIVINO -> {
                effect(player, MobEffects.STRENGTH, 8, 1);
                level.sendParticles(ParticleTypes.END_ROD, player.getX(), player.getY() + 1, player.getZ(), 30, 0.5, 0.8, 0.5, 0.05);
            }
            case PASSO_DO_VENTO -> {
                effect(player, MobEffects.SPEED, 10, 2);
                effect(player, MobEffects.JUMP_BOOST, 10, 1);
            }
            case ESCUDO_ARCANO -> {
                effect(player, MobEffects.ABSORPTION, 20, 2);
                effect(player, MobEffects.RESISTANCE, 10, 0);
                burst(player, ParticleTypes.END_ROD, 1.2, 40);
            }
            case NOVA_DE_GELO -> {
                for (LivingEntity t : around(player, player.position(), 6)) {
                    hit(player, t, 6 * power);
                    effect(t, MobEffects.SLOWNESS, 6, 4);
                    t.setTicksFrozen(t.getTicksRequiredToFreeze() + 120);
                }
                burst(player, ParticleTypes.SNOWFLAKE, 3.5, 140);
            }
            case CHUVA_DE_METEOROS -> {
                Vec3 at = ray(player, ParticleTypes.FLAME, 32, t -> { });
                for (LivingEntity t : around(player, at, 7)) {
                    hit(player, t, 18 * power);
                    t.igniteForSeconds(6);
                }
                for (int i = 0; i < 9; i++) {
                    double x = at.x + (level.getRandom().nextDouble() - 0.5) * 10;
                    double z = at.z + (level.getRandom().nextDouble() - 0.5) * 10;
                    for (int h = 0; h < 14; h++) level.sendParticles(ParticleTypes.FLAME, x, at.y + h, z, 3, 0.2, 0.3, 0.2, 0.01);
                    level.sendParticles(ParticleTypes.EXPLOSION, x, at.y + 0.5, z, 2, 0.5, 0.3, 0.5, 0.0);
                }
            }
            case RAIZES_PRENDEDORAS -> {
                Vec3 at = ray(player, ParticleTypes.HAPPY_VILLAGER, 20, t -> { });
                for (LivingEntity t : around(player, at, 4)) {
                    hit(player, t, 3 * power);
                    effect(t, MobEffects.SLOWNESS, 7, 6);
                }
                level.sendParticles(ParticleTypes.HAPPY_VILLAGER, at.x, at.y, at.z, 80, 2.5, 0.4, 2.5, 0.0);
            }
            case FORMA_SELVAGEM -> {
                effect(player, MobEffects.STRENGTH, 30, 1);
                effect(player, MobEffects.HEALTH_BOOST, 30, 2);
                effect(player, MobEffects.RESISTANCE, 30, 0);
                effect(player, MobEffects.SPEED, 30, 0);
                player.heal(12);
                burst(player, ParticleTypes.HAPPY_VILLAGER, 1.0, 50);
            }
            case ALCATEIA -> {
                for (int i = 0; i < 3; i++) {
                    var wolf = EntityTypes.WOLF.create(level, EntitySpawnReason.MOB_SUMMONED);
                    if (wolf == null) return false;
                    wolf.setPos(player.getX() + i - 1, player.getY(), player.getZ() + 1.5);
                    wolf.tame(player);
                    wolf.getPersistentData().putLong(SUMMON, level.getGameTime() + 20 * 45);
                    level.addFreshEntity(wolf);
                }
            }
            case ENCANTO_FEERICO -> {
                for (LivingEntity t : around(player, player.position(), 8)) {
                    if (t instanceof Mob mob) mob.setTarget(null);
                    effect(t, MobEffects.LEVITATION, 3, 0);
                    effect(t, MobEffects.WEAKNESS, 10, 2);
                }
                burst(player, ParticleTypes.CHERRY_LEAVES, 4.0, 100);
            }
            case VEU_DOS_SONHOS -> {
                effect(player, MobEffects.INVISIBILITY, 15, 0);
                effect(player, MobEffects.SPEED, 15, 2);
                for (LivingEntity t : around(player, player.position(), 16)) {
                    if (t instanceof Mob mob) mob.setTarget(null);
                }
                burst(player, ParticleTypes.PORTAL, 1.5, 80);
            }
            case PACTO_DE_SANGUE -> {
                if (player.getHealth() <= 5) return false;
                player.setHealth(player.getHealth() - 4);
                effect(player, MobEffects.STRENGTH, 20, 2);
                effect(player, MobEffects.FIRE_RESISTANCE, 20, 0);
                Progress p = Progress.of(player);
                p.mana = Math.min(maxMana(player), p.mana + 40);
                burst(player, ParticleTypes.SOUL_FIRE_FLAME, 1.0, 40);
            }
            case FOGO_DO_ABISMO -> {
                Vec3 at = ray(player, ParticleTypes.SOUL_FIRE_FLAME, 24, t -> { });
                for (LivingEntity t : around(player, at, 5)) {
                    hit(player, t, 14 * power);
                    t.igniteForSeconds(10);
                    effect(t, MobEffects.WITHER, 6, 1);
                }
                level.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, at.x, at.y + 1, at.z, 200, 2.5, 1.5, 2.5, 0.05);
            }
            case TENTACULOS_DO_VAZIO -> {
                Vec3 at = ray(player, ParticleTypes.SQUID_INK, 20, t -> { });
                for (LivingEntity t : around(player, at, 7)) {
                    Vec3 pull = at.subtract(t.position()).normalize();
                    t.push(pull.x, 0.35, pull.z);
                    t.needsSync = true;
                    hit(player, t, 6 * power);
                    effect(t, MobEffects.SLOWNESS, 5, 3);
                }
                level.sendParticles(ParticleTypes.SQUID_INK, at.x, at.y + 0.5, at.z, 90, 1.5, 0.8, 1.5, 0.02);
            }
            case OLHAR_DO_ALEM -> ray(player, ParticleTypes.SCULK_SOUL, 30, t -> {
                hit(player, t, 20 * power);
                effect(t, MobEffects.DARKNESS, 10, 0);
                effect(t, MobEffects.WEAKNESS, 10, 2);
                effect(t, MobEffects.GLOWING, 10, 0);
            });
            case LANCA_RADIANTE -> ray(player, ParticleTypes.END_ROD, 30, t -> {
                hit(player, t, (t.isInvertedHealAndHarm() ? 16 : 10) * power);
                player.heal(5 * power);
            });
            case ASAS_DE_LUZ -> {
                effect(player, MobEffects.LEVITATION, 2, 3);
                effect(player, MobEffects.SLOW_FALLING, 20, 0);
                party(player, MobEffects.REGENERATION, MobEffects.RESISTANCE);
                burst(player, ParticleTypes.END_ROD, 2.0, 70);
            }
            case LAMINA_ESPECTRAL -> {
                for (LivingEntity t : around(player, player.position(), 4.5)) hit(player, t, 10 * power);
                for (int i = 0; i < 36; i++) {
                    double a = Math.PI * 2 * i / 36;
                    level.sendParticles(ParticleTypes.SWEEP_ATTACK, player.getX() + Math.cos(a) * 3, player.getY() + 1, player.getZ() + Math.sin(a) * 3, 1, 0, 0, 0, 0);
                }
            }
            case ARMADURA_DE_SOMBRAS -> {
                effect(player, MobEffects.ABSORPTION, 30, 3);
                effect(player, MobEffects.RESISTANCE, 30, 1);
                burst(player, ParticleTypes.SQUID_INK, 0.8, 30);
            }
        }
        return true;
    }

    private static final String SUMMON = "vharok_summon";

    /** Criaturas chamadas por magia somem quando o tempo acaba. */
    static void onSummonTick(EntityTickEvent.Post event) {
        var entity = event.getEntity();
        if (entity.level().isClientSide() || entity.tickCount % 20 != 0) return;
        long until = entity.getPersistentData().getLongOr(SUMMON, 0L);
        if (until > 0 && entity.level().getGameTime() > until) entity.discard();
    }

    private static void burst(ServerPlayer player, SimpleParticleType particle, double spread, int count) {
        ((ServerLevel) player.level()).sendParticles(particle, player.getX(), player.getY() + 1, player.getZ(), count, spread, spread * 0.4, spread, 0.02);
    }

    private static boolean open(ServerLevel level, BlockPos pos) {
        return level.getBlockState(pos).getCollisionShape(level, pos).isEmpty();
    }

    /** Percorre a mira; aplica a acao no primeiro alvo e devolve o ponto de impacto. */
    private static Vec3 ray(ServerPlayer player, SimpleParticleType particle, double range, java.util.function.Consumer<LivingEntity> action) {
        ServerLevel level = (ServerLevel) player.level();
        Vec3 at = player.getEyePosition();
        Vec3 step = player.getLookAngle().scale(0.5);
        for (double d = 0; d < range; d += 0.5) {
            at = at.add(step);
            if (d > 1) level.sendParticles(particle, at.x, at.y, at.z, 1, 0.0, 0.0, 0.0, 0.0);
            if (!open(level, BlockPos.containing(at))) break;
            for (LivingEntity t : around(player, at, 0.6)) {
                action.accept(t);
                return at;
            }
        }
        return at;
    }

    private static List<LivingEntity> around(ServerPlayer player, Vec3 center, double radius) {
        return player.level().getEntitiesOfClass(LivingEntity.class,
                new net.minecraft.world.phys.AABB(center, center).inflate(radius),
                e -> e != player && e.isAlive() && !e.isAlliedTo(player) && !Npcs.isNpc(e) && !(e instanceof ServerPlayer));
    }

    private static void hit(ServerPlayer player, LivingEntity target, float damage) {
        target.hurtServer((ServerLevel) player.level(), player.damageSources().indirectMagic(player, player), damage);
    }

    private static void effect(LivingEntity target, net.minecraft.core.Holder<net.minecraft.world.effect.MobEffect> effect, int seconds, int amplifier) {
        target.addEffect(new MobEffectInstance(effect, seconds * 20, amplifier));
    }

    @SafeVarargs
    private static void party(ServerPlayer player, net.minecraft.core.Holder<net.minecraft.world.effect.MobEffect>... effects) {
        for (ServerPlayer ally : player.level().getEntitiesOfClass(ServerPlayer.class, player.getBoundingBox().inflate(8))) {
            for (var e : effects) effect(ally, e, 15, 0);
        }
    }

    private Magic() {}
}
