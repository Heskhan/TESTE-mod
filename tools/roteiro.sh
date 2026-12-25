# Passos do teste (usa as funcoes cmd e shot de smoke.sh)
key() { xdotool key "$@"; sleep 1; }
cmd op Dev; cmd time set noon; cmd gamerule advance_time false; cmd weather clear; cmd difficulty peaceful
key Escape
shot 02_apos_esc
