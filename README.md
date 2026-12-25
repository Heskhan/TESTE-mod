# Cinzas de Vharok

RPG sombrio para Minecraft 26.3 (NeoForge 26.3.0.119+). Não precisa de outros mods (o CPM vai embutido).

## Baixar
Depois de cada envio, o GitHub compila e testa sozinho. O `.jar` fica no ramo **resultado**.

## Como jogar
Use um **mundo novo**: os povoados limpam o terreno onde são construídos.

| Ação | Como |
|---|---|
| Livro do personagem (nível, habilidades, aparência) | tecla **K** ou `/vharok livro` |
| Diário de missões | tecla **J** |
| Aceitar/entregar missão | olhe para o NPC e aperte **G** |
| Lançar magia / trocar de magia | clique direito / agachado + clique direito, com arma de Vharok |
| Achar povoados | `/vharok reinos` |
| Golpes desarmados | classe Monge, de mãos vazias |

## Testes automáticos
A cada envio o GitHub compila, liga um servidor e abre o jogo de verdade; as fotos ficam no ramo **telas** (roteiro em `tools/roteiro.sh`).
Combate (dano e combos), magias e missões ainda não foram jogados até o fim.

`libs/vharok-base.jar` é o mod 0.1.1 já compilado (inclui o Customizable Player Models, MIT, de tom5454).
