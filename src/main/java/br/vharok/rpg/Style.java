package br.vharok.rpg;

/** Estilo de combate: alcance do arco, abertura, tamanho do combo e efeito do golpe final. */
public enum Style {
    PESADO(3.5, 0.0, 3, 0.55f, 0.6),      // arco de 180 graus, arremessa
    ESPADA(3.0, 0.35, 3, 0.45f, 0.35),
    VELOZ(2.4, 0.7, 4, 0.35f, 0.15),      // combo longo, arco estreito
    ESTOCADA(4.5, 0.92, 3, 0.60f, 0.25),  // linha que atravessa inimigos
    CONTUNDENTE(3.0, 0.3, 3, 0.40f, 0.9), // atordoa e empurra
    ARCANO(3.5, 0.5, 3, 0.35f, 0.3),
    DESARMADO(2.6, 0.55, 5, 0.40f, 0.35);  // socos, gancho e chutes do monge

    final double reach;
    final double minDot;
    final int combo;
    final float splash;
    final double push;

    Style(double reach, double minDot, int combo, float splash, double push) {
        this.reach = reach;
        this.minDot = minDot;
        this.combo = combo;
        this.splash = splash;
        this.push = push;
    }
}
