package br.vharok.rpg;

/**
 * Poses dos golpes, em radianos. Devolve {bracoDir x,y,z, bracoEsq x,y,z, torcao do corpo}.
 * t vai de 0 a 1: prepara ate 0.3, golpeia ate 0.65 e volta.
 */
public final class Poses {
    public static float[] pose(int style, int step, float t) {
        boolean cast = style == Anim.CAST;
        Style s = cast ? Style.ARCANO : Style.values()[style];
        boolean finisher = !cast && step >= s.combo;
        float[] from;
        float[] to;
        if (cast || s == Style.ARCANO && !finisher) {           // estende a arma / as maos
            from = new float[] {-0.6f, 0.3f, 0, -0.6f, -0.3f, 0, 0};
            to = new float[] {-1.6f, -0.2f, 0, -1.6f, 0.2f, 0, 0};
        } else if (s == Style.ESTOCADA) {                       // recua e estoca
            from = new float[] {-0.5f, 0.2f, 0, -1.0f, 0.3f, 0, 0.55f};
            to = new float[] {-1.55f, -0.1f, 0, 0.5f, 0, -0.2f, -0.45f};
        } else if (s == Style.VELOZ && !finisher) {             // golpes alternados
            float[] right = {-1.7f, -0.35f, 0, -0.4f, 0.2f, 0, -0.4f};
            float[] left = {-0.4f, -0.2f, 0, -1.7f, 0.35f, 0, 0.4f};
            from = step % 2 == 1 ? left : right;
            to = step % 2 == 1 ? right : left;
        } else if (finisher || s == Style.CONTUNDENTE || s == Style.PESADO && step % 3 == 2) {  // por cima da cabeca
            from = new float[] {-3.0f, -0.2f, 0, -3.0f, 0.2f, 0, 0};
            to = new float[] {-0.35f, -0.3f, 0, -0.35f, 0.3f, 0, 0};
        } else {                                                // cortes laterais, ida e volta
            boolean both = s == Style.PESADO;
            float[] right = {-1.5f, 1.2f, 0, both ? -1.3f : 0.1f, both ? 0.5f : 0, 0, 0.7f};
            float[] left = {-1.4f, -0.9f, 0, both ? -1.3f : 0.1f, both ? -0.3f : 0, 0, -0.7f};
            from = step % 2 == 1 ? right : left;
            to = step % 2 == 1 ? left : right;
        }
        float k = t < 0.3f ? 0 : t < 0.65f ? (t - 0.3f) / 0.35f : 1;
        k = k * k * (3 - 2 * k);
        float[] out = new float[7];
        for (int i = 0; i < 7; i++) out[i] = from[i] + (to[i] - from[i]) * k;
        return out;
    }

    /** Peso da pose sobre a postura normal: entra rapido e sai suave. */
    public static float weight(float t) {
        return t < 0.2f ? t / 0.2f : t > 0.75f ? Math.max(0, (1 - t) / 0.25f) : 1;
    }

    private Poses() {}
}
