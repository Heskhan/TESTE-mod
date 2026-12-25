# Passos do teste (usa as funcoes cmd e shot de smoke.sh). Tela 1280x720, escala 2.
key() { xdotool key "$@"; sleep 1; }
click() { xdotool mousemove "$1" "$2"; sleep 0.5; xdotool click 1; sleep 1; }
next() { click 800 684; }
cmd op Dev; cmd time set noon; cmd gamerule advance_time false; cmd weather clear; cmd difficulty peaceful

# criacao do personagem: tiranossaurino, bruxo, primeiro patrono, taverna
shot 02_racas 3
click 324 220; shot 03_raca_escolhida 2; next
shot 04_cores 3; next
click 636 220; shot 05_classe 2; next
click 428 88; shot 06_patrono 2; next
click 636 88; shot 07_inicio 2; next
shot 08_taverna 20
key F5; shot 09_personagem_costas 4; key F5; shot 10_personagem_frente 4; key F5

# NPCs parados de frente para o jogador, em campo aberto
cmd tp Dev 1000 -60 1000 0 10
sleep 8
i=0
for p in farmer librarian cleric weaponsmith; do
  cmd "summon vharok:npc $((1003 - i * 2)) -60 1004 {NoAI:1b,Rotation:[180f,0f],VillagerData:{profession:\"minecraft:$p\",type:\"minecraft:plains\",level:2}}"
  i=$((i + 1))
done
shot 11_npcs 8
cmd kill @e[type=vharok:npc]

# armas na mao e no inventario
for w in greatsword rapier dagger war_mace wizard_staff pact_blade; do
  cmd item replace entity Dev weapon.mainhand with vharok:$w
  shot 12_arma_$w 3
done
i=0
for w in greataxe longsword handwraps oath_blade druid_staff sorcerer_focus hunting_spear greatsword; do
  cmd item replace entity Dev hotbar.$i with vharok:$w; i=$((i + 1))
done
cmd item replace entity Dev weapon.mainhand with vharok:greatsword
key e; shot 13_inventario 3; key Escape

# golpe em camera lenta
cmd tick rate 2
sleep 4
xdotool click 1; shot 14_golpe_1a_pessoa 2; sleep 6
key F5; key F5; sleep 4
xdotool click 1; shot 15_golpe_3a_pessoa_a 1.5; shot 16_golpe_3a_pessoa_b 1
sleep 6; key F5
cmd tick rate 20

# livro
key k; shot 17_livro 4; key Escape

# reino de teste com NPCs
cmd tp Dev 0 -60 0 0 0
sleep 5
cmd vharok testar_reinos
cmd tp Dev 160 -45 -35 0 25
shot 18_reino 25
for x in 0 80 160; do cmd tp Dev $x -48 -22 0 35; shot 19_povoado_$x 15; done
