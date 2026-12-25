#!/usr/bin/env bash
# Liga servidor e cliente, executa um roteiro e salva fotos em telas/.
set -u
ROOT=$PWD; OUT=$ROOT/telas; mkdir -p "$OUT" smoke/mods server/mods
V=$(grep '^neo_version=' gradle.properties | cut -d= -f2)
( cd server
  curl -fsSL -o installer.jar "https://maven.neoforged.net/releases/net/neoforged/neoforge/$V/neoforge-$V-installer.jar"
  java -jar installer.jar --installServer > install.log
  echo eula=true > eula.txt
  printf 'level-type=minecraft:flat\nonline-mode=false\nwhite-list=false\nenforce-whitelist=false\nspawn-protection=0\ngenerate-structures=false\n' > server.properties )
cp jar/*.jar server/mods/; cp jar/*.jar smoke/mods/
printf 'onboardAccessibility:false\nskipMultiplayerWarning:true\njoinedFirstServer:true\ntutorialStep:none\npauseOnLostFocus:false\nfullscreen:false\nguiScale:2\nrenderDistance:6\nsimulationDistance:6\nsoundCategory_master:0.0\nnarrator:0\n' > smoke/options.txt

mkfifo server/in; ( cd server && tail -f in | bash run.sh nogui > "$OUT/servidor.log" 2>&1 ) &
cmd() { echo "$*" > server/in; sleep 1; }
shot() { sleep "${2:-3}"; import -window root "$OUT/$1.png"; }
waitfor() { for i in $(seq 1 "$3"); do grep -q "$1" "$2" 2>/dev/null && return 0; sleep 2; done; return 1; }

waitfor 'Done (' "$OUT/servidor.log" 90
printf '%s' '<?xml version="1.0"?><openbox_config xmlns="http://openbox.org/3.4/rc"><applications><application class="*"><decor>no</decor><position force="yes"><x>0</x><y>0</y></position></application></applications></openbox_config>' > "$ROOT/smoke/openbox.xml"
openbox --config-file "$ROOT/smoke/openbox.xml" > /dev/null 2>&1 &   # sem gerenciador de janelas o jogo nao recebe teclado
./gradlew runSmoke --no-daemon > "$OUT/cliente.log" 2>&1 &
if ! waitfor 'Dev joined the game' "$OUT/servidor.log" 240; then shot 00_falha 1; exit 1; fi
shot 01_entrada 25
WIN=$(xdotool search --name Minecraft | tail -1); xdotool windowactivate "$WIN" windowmove "$WIN" 0 0 windowsize "$WIN" 1280 720 2>/dev/null; sleep 3
xdotool getwindowgeometry "$WIN" > "$OUT/janela.log" 2>&1
. tools/roteiro.sh
cmd stop; sleep 5; pkill -f runSmoke || true; pkill -f 'gradle' || true
grep -q 'Dev joined the game' "$OUT/servidor.log"
