package br.vharok.model;

import com.tom.cpm.shared.model.Cube;
import java.util.Random;

/**
 * Modelo CPM das racas humanoides com a aparencia escolhida. Fica no pacote do ModelBuilder
 * para reaproveitar orelhas, presas, chifres e cauda da raca.
 * Opcoes: {genero, cabelo, corCabelo, barba, pele, olhos, roupa}.
 */
public final class Looks {
    public static final int OPTIONS = 7;
    public static final int[] COUNT = {2, 7, 10, 4, 7, 7, 8};

    private static final int HEAD_PART = 0;
    private static final int BODY_PART = 1;
    private static final int[] HAIR = {0x1C1412, 0x3D2416, 0x6B4226, 0xA9713F, 0xD8B25C, 0xE8E2CF, 0x8E2F1E, 0x8A8A90, 0x2D4C8C, 0x4F7A3A};
    private static final int[] SKIN = {0xF1CBB0, 0xD9A885, 0xB98260, 0x8D5A3C, 0x5E3A28, 0x8FA27A};
    private static final int[] EYES = {0x5A3A22, 0x3F74C0, 0x4C9A55, 0x8A8F99, 0xD9A318, 0xC0352B, 0x9355C8};
    private static final int[] CLOTHES = {0x7A2A30, 0x2F4A78, 0x3F6B42, 0x5A4632, 0x2E2E36, 0xC9C1AE, 0x6B3F7A, 0x8A6A2A};

    /** raceColors sao as quatro cores escolhidas na criacao; a opcao de pele 0 mantem a cor da raca. */
    public static byte[] encode(String race, boolean hasModel, int[] raceColors, int[] o) throws java.io.IOException {
        int skin = o[4] > 0 ? SKIN[o[4] - 1] : raceColors[0] >= 0 ? raceColors[0] : SKIN[1];
        int hair = HAIR[o[2]];
        int eyes = EYES[o[5]];
        int cloth = CLOTHES[o[6]];
        int[] colors = raceColors.clone();
        if (colors[0] >= 0) colors[0] = skin;
        boolean dwarf = race.equals("dwarf");
        if (colors[2] >= 0 && (dwarf || race.equals("halfling"))) colors[2] = hair;

        ModelBuilder.Model m = hasModel ? ModelBuilder.build(race, colors) : new ModelBuilder.Model();
        // o anao ganha barba e cabelo pelas opcoes, nao a barba fixa
        if (dwarf) m.cubes.removeIf(c -> c.parentId == HEAD_PART && (c.rgb & 0xFFFFFF) == hair);
        // as pecas da raca usam cor lisa; a textura passa a ser a da aparencia
        m.uvs.clear();
        for (Cube c : m.cubes) c.texSize = 0;
        boolean female = o[0] == 1;
        m.skin = paint(skin, hair, eyes, cloth, female, o[1], o[3], race.hashCode() * 31L + o[1]);
        hair(m, o[1], hair);
        beard(m, o[3], hair);
        if (female) m.box(BODY_PART, -3.4, 2.0, -2.9, 6.8, 3.0, 1.0, ModelBuilder.shade(cloth, 1.08));
        return ModelBuilder.encode(m);
    }

    private static void hair(ModelBuilder.Model m, int style, int color) {
        if (style == 0) return;
        if (style == 5) { // moicano
            m.box(HEAD_PART, -1.0, -10.5, -4.3, 2.0, 2.6, 8.6, color);
            m.box(HEAD_PART, -1.0, -8.0, 4.0, 2.0, 5.0, 0.7, color);
            return;
        }
        m.box(HEAD_PART, -4.35, -8.55, -4.35, 8.7, 1.4, 8.7, color);            // topo
        m.box(HEAD_PART, -4.35, -7.2, 3.6, 8.7, 4.6, 0.75, color);              // nuca
        m.box(HEAD_PART, -4.4, -7.2, -1.0, 0.45, 3.2, 4.6, color);
        m.box(HEAD_PART, 3.95, -7.2, -1.0, 0.45, 3.2, 4.6, color);
        if (style == 2) { // longo
            m.box(HEAD_PART, -4.45, -4.2, 2.2, 8.9, 9.0, 2.3, color);
            m.box(HEAD_PART, -4.55, -4.2, -1.4, 0.7, 6.0, 3.6, color);
            m.box(HEAD_PART, 3.85, -4.2, -1.4, 0.7, 6.0, 3.6, color);
        } else if (style == 3) { // rabo de cavalo
            m.box(HEAD_PART, -1.3, -6.8, 4.3, 2.6, 2.0, 2.2, color);
            m.box(HEAD_PART, -1.1, -5.2, 5.2, 2.2, 8.0, 1.8, color);
        } else if (style == 4) { // trancas
            for (double x : new double[] {-4.6, 2.8}) {
                for (int i = 0; i < 4; i++) {
                    double in = i % 2 == 0 ? 0 : 0.25;
                    m.box(HEAD_PART, x + in, -3.6 + i * 2.1, -2.2 + in, 1.8 - 2 * in, 2.1, 1.8 - 2 * in, ModelBuilder.shade(color, i % 2 == 0 ? 1.0 : 0.8));
                }
            }
        } else if (style == 6) { // coque
            m.box(HEAD_PART, -2.0, -11.0, 0.5, 4.0, 3.0, 4.0, color);
        }
    }

    private static void beard(ModelBuilder.Model m, int style, int color) {
        if (style < 2) return;
        m.box(HEAD_PART, -3.2, -2.3, -4.55, 6.4, 2.6, 0.6, color);
        m.box(HEAD_PART, -2.0, -2.9, -4.5, 4.0, 0.7, 0.5, color);
        if (style == 3) {
            m.box(HEAD_PART, -2.8, 0.3, -4.5, 5.6, 2.8, 0.9, color);
            m.box(HEAD_PART, -1.6, 3.1, -4.3, 3.2, 2.4, 0.8, ModelBuilder.shade(color, 0.85));
        }
    }

    // ---------------- textura 64x64 no formato de skin ----------------
    private static int[] paint(int skin, int hair, int eyes, int cloth, boolean female, int style, int beard, long seed) {
        int[] p = new int[4096];
        Random r = new Random(seed);
        int legs = ModelBuilder.shade(cloth, 0.55);
        part(p, r, 0, 0, 8, 8, 8, skin);
        part(p, r, 16, 16, 8, 12, 4, cloth);
        part(p, r, 40, 16, 4, 12, 4, cloth);
        part(p, r, 32, 48, 4, 12, 4, cloth);
        part(p, r, 0, 16, 4, 12, 4, legs);
        part(p, r, 16, 48, 4, 12, 4, legs);
        rect(p, r, 40, 26, 16, 6, skin);   // antebracos e maos
        rect(p, r, 32, 58, 16, 6, skin);
        rect(p, r, 0, 28, 16, 4, ModelBuilder.shade(cloth, 0.3));  // botas
        rect(p, r, 16, 60, 16, 4, ModelBuilder.shade(cloth, 0.3));
        rect(p, r, 16, 29, 24, 2, 0x4A331F);                        // cinto
        rect(p, r, 23, 20, 2, 7, ModelBuilder.shade(cloth, 1.45));  // gola
        rect(p, r, 22, 29, 4, 2, 0xC9A14A);                         // fivela

        if (style == 5) {
            rect(p, r, 11, 0, 2, 8, hair);
        } else if (style > 0) {
            rect(p, r, 8, 0, 8, 8, hair);      // topo
            rect(p, r, 0, 8, 8, 4, hair);      // laterais
            rect(p, r, 16, 8, 8, 4, hair);
            rect(p, r, 24, 8, 8, 6, hair);     // nuca
            rect(p, r, 8, 8, 8, 1, hair);      // franja
            if (female) {
                set(p, 8, 9, hair);
                set(p, 15, 9, hair);
            }
        }
        // rosto: a frente ocupa (8,8)-(16,16)
        for (int x : new int[] {9, 13}) {
            set(p, x, 11, x == 9 ? 0xF0F0EB : eyes);
            set(p, x + 1, 11, x == 9 ? eyes : 0xF0F0EB);
            set(p, x, 10, ModelBuilder.shade(hair, 0.75));
            set(p, x + 1, 10, ModelBuilder.shade(hair, 0.75));
        }
        if (female) {
            set(p, 9, 10, 0x1A1010);
            set(p, 14, 10, 0x1A1010);
            rect(p, r, 11, 14, 2, 1, 0xB4535A);
        } else {
            rect(p, r, 10, 14, 4, 1, ModelBuilder.shade(skin, 0.65));
        }
        rect(p, r, 11, 12, 2, 1, ModelBuilder.shade(skin, 0.86));
        if (beard > 0) {
            int stubble = beard == 1 ? mix(skin, hair) : hair;
            rect(p, r, 9, 13, 6, 3, stubble);
            rect(p, r, 11, 14, 2, 1, ModelBuilder.shade(skin, 0.6));
        }
        return p;
    }

    private static int mix(int a, int b) {
        return ((a & 0xFEFEFE) >> 1) + ((b & 0xFEFEFE) >> 1);
    }

    private static void part(int[] p, Random r, int u, int v, int w, int h, int d, int color) {
        rect(p, r, u + d, v, w * 2, d, color);
        rect(p, r, u, v + d, 2 * d + 2 * w, h, color);
    }

    private static void rect(int[] p, Random r, int x, int y, int w, int h, int color) {
        for (int i = x; i < x + w; i++) {
            for (int j = y; j < y + h; j++) set(p, i, j, ModelBuilder.shade(color, 0.95 + r.nextDouble() * 0.1));
        }
    }

    private static void set(int[] p, int x, int y, int color) {
        p[y * 64 + x] = 0xFF000000 | color;
    }

    private Looks() {}
}
