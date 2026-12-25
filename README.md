# Cinzas de Vharok

RPG sombrio para Minecraft 26.3 (NeoForge 26.3.0.119+). Não precisa de outros mods (o CPM vai embutido).

## Baixar
Depois de cada envio, o GitHub compila e testa sozinho. O `.jar` fica no ramo **resultado**.

## Como jogar
Use um **mundo novo**: os povoados limpam o terreno onde são construídos.

| Ação | Como |
|---|---|
| Livro do personagem (nível, missão, habilidades) | tecla **K** ou `/vharok livro` |
| Lançar magia | clique direito com uma arma de Vharok |
| Trocar de magia | agachado + clique direito |
| Achar povoados | `/vharok reinos` |
| Missão principal | clique direito no **Arauto** |
| Contrato repetível | clique direito no **Guarda** |
| Missões secundárias | **agachado + clique direito** nos outros NPCs (ferreiro, armeiro, fazendeiro, pescador, caçador, taverneiro, sacerdote, escriba) |

## Testes automáticos
A cada envio o GitHub compila, liga um servidor e abre o jogo de verdade; as fotos ficam no ramo **telas** (roteiro em `tools/roteiro.sh`).
Combate (dano e combos), magias e missões ainda não foram jogados até o fim.

`libs/vharok-base.jar` é o mod 0.1.1 já compilado (inclui o Customizable Player Models, MIT, de tom5454).
