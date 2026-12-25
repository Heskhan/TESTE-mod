# Passos do teste (usa as funcoes cmd e shot de smoke.sh). Tela 1280x720, escala 2.
key() { xdotool key "$@"; sleep 1; }
click() { xdotool mousemove "$1" "$2"; sleep 0.5; xdotool click 1; sleep 1; }
next() { click 800 684; }
cmd op Dev; cmd time set noon; cmd gamerule advance_time false; cmd weather clear; cmd difficulty peaceful

# personagem 1: anao, monge, taverna
shot 02_racas 3
click 948 88; next
next
click 844 132; shot 03_monge 2; next
click 636 88; next
shot 04_aparencia 15
click 174 88; shot 05_feminino 4                 # genero
click 174 136; click 174 136; shot 06_cabelo 4   # cabelo
click 174 232; click 174 232; shot 07_barba 4
click 174 424; shot 08_jogo 4                    # pronto

cmd tp Dev 1000 -60 1000 0 10
sleep 8
cmd "summon vharok:npc 1000 -60 1003 {NoAI:1b,Rotation:[180f,0f],VillagerData:{profession:\"minecraft:farmer\",type:\"minecraft:plains\",level:2}}"
sleep 3
cmd item replace entity Dev weapon.mainhand with minecraft:air
key j; shot 09_diario 3; key Escape
cmd kill @e[type=vharok:npc]
key k; shot 10_livro 3; key Escape

# golpes desarmados em camera lenta
cmd tp Dev 1000 -60 1000 0 5
key F5; key F5
cmd tick rate 2
sleep 6
for i in 1 2 3 4 5; do xdotool click 1; shot 11_soco_$i 2.6; sleep 2; done
cmd tick rate 20
key F5

# armas orientais
for w in katana wakizashi nunchaku bo_staff sai naginata war_fan; do
  cmd item replace entity Dev weapon.mainhand with vharok:$w
  shot 12_arma_$w 3
done
i=0
for w in katana wakizashi nunchaku bo_staff sai naginata war_fan; do
  cmd item replace entity Dev hotbar.$i with vharok:$w; i=$((i + 1))
done
key e; shot 13_inventario 3; key Escape

# personagem 2: elfo bruxo do abismo, para conferir magia
cmd clear Dev
cmd vharok ficha reset
sleep 4
shot 14_reset 3
click 532 88; next
next
click 636 220; next
click 636 88; next
click 636 88; next
shot 15_aparencia_elfo 15
click 174 424
cmd tp Dev 1100 -60 1100 0 10
sleep 6
cmd item replace entity Dev weapon.mainhand with vharok:pact_blade
cmd "summon minecraft:husk 1100 -60 1105 {NoAI:1b}"
cmd difficulty easy
sleep 3
xdotool click 3; shot 16_magia 0.6
cmd difficulty peaceful
