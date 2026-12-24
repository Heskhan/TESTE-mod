package br.vharok.model;

import com.tom.cpm.shared.model.Cube;
import com.tom.cpm.shared.model.render.PerFaceUV;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.function.Predicate;

/**
 * Cabecas por especie / species-specific heads.
 * Coordenadas do CPM: cabeca de x -4..4, y -8..0, z -4..4; Y para baixo, frente em -Z.
 * Os olhos pintados ficam em y -5..-4, |x| 1..3: nada pode cobri-los de frente.
 */
final class MuzzleFix {
    private static final int TOOTH = 0xF2EAD5, DARK = 0x151515, MOUTH = 0x5A1E22;
    private final ModelBuilder.Model m;
    private int next;
    private final Map<Integer, PerFaceUV> paint = new HashMap<>();

    private MuzzleFix(ModelBuilder.Model m) {
        this.m = m;
        for (Cube c : m.cubes) {
            next = Math.max(next, c.id + 1);
            PerFaceUV uv = m.uvs.get(c.id);
            if (uv != null) paint.putIfAbsent(c.rgb & 0xffffff, uv);
        }
    }

    /** Chamado no inicio de ModelBuilder.texturize, antes de as texturas serem geradas. */
    static void apply(ModelBuilder.Model m, String race, int[] c) {
        switch (race) {
            case "tyrannosaurian" -> { MuzzleFix f = new MuzzleFix(m); f.clearHead(q -> true); f.tyrannosaurus(c); }
            case "triceratopsian" -> { MuzzleFix f = new MuzzleFix(m); f.clearHead(q -> true); f.triceratops(c); }
            case "raptorsaurian" -> { MuzzleFix f = new MuzzleFix(m); f.clearHead(q -> true); f.raptor(c); }
            case "spinosaurian" -> { MuzzleFix f = new MuzzleFix(m); f.clearHead(q -> true); f.spinosaurus(c); }
            // Draconato: so o focinho antigo sai; chifres, nadadeiras e moicano continuam.
            case "dragonborn" -> { MuzzleFix f = new MuzzleFix(m); f.clearHead(q -> q.offset.z <= -6.9f || (q.size.z < 0.3f && q.offset.z < -4f)); f.dragon(c); }
            default -> { }
        }
    }

    private void clearHead(Predicate<Cube> which) {
        Set<Integer> gone = new HashSet<>();
        for (Cube q : m.cubes) {
            if ((q.parentId == 0 && which.test(q)) || gone.contains(q.parentId)) gone.add(q.id);
        }
        m.cubes.removeIf(q -> gone.contains(q.id));
        gone.forEach(m.uvs::remove);
    }

    // ---- helpers ----
    private int add(int parent, double px, double py, double pz, double ox, double oy, double oz,
                    double w, double h, double d, double rx, double ry, double rz, int rgb) {
        m.add(parent, px, py, pz, ox, oy, oz, w, h, d, rx, ry, rz, rgb);
        Cube q = m.cubes.get(m.cubes.size() - 1);
        q.id = next++;
        PerFaceUV uv = paint.get(rgb);
        if (uv != null) { q.texSize = 1; q.u = 0; q.v = 0; m.uvs.put(q.id, uv); }
        return q.id;
    }
    /** Caixa na cabeca, dada por limites. */
    private void box(double x0, double x1, double y0, double y1, double z0, double z1, int rgb) {
        add(0, 0, 0, 0, x0, y0, z0, x1 - x0, y1 - y0, z1 - z0, 0, 0, 0, rgb);
    }
    /** Caixa simetrica em X. */
    private void mid(double halfW, double y0, double y1, double z0, double z1, int rgb) {
        box(-halfW, halfW, y0, y1, z0, z1, rgb);
    }
    /** Par espelhado; x0..x1 sao do lado positivo. */
    private void pair(double x0, double x1, double y0, double y1, double z0, double z1, int rgb) {
        box(x0, x1, y0, y1, z0, z1, rgb);
        box(-x1, -x0, y0, y1, z0, z1, rgb);
    }
    private static int shade(int rgb, double f) { return ModelBuilder.shade(rgb, f); }

    /** Fileira de dentes nas duas laterais; y e a base, len > 0 desce, len < 0 sobe. */
    private void teeth(double halfW, double y, double zFrom, double zTo, double step, double len, double thick) {
        int i = 0;
        for (double z = zFrom; z >= zTo; z -= step, i++) {
            double l = Math.abs(len) * (i % 2 == 0 ? 1.0 : 0.65);
            pair(halfW - thick * 0.7, halfW + thick * 0.3, len > 0 ? y : y - l, len > 0 ? y + l : y, z - thick, z, TOOTH);
        }
    }

    // ---- Tyrannosaurus: cranio largo e fundo, mandibula pesada, dentes grandes ----
    private void tyrannosaurus(int[] c) {
        int skin = c[0], belly = c[1], mark = c[2];
        mid(3.6, -4.0, -1.6, -7.4, -4.0, skin);
        mid(2.9, -3.8, -1.6, -10.4, -7.4, skin);
        mid(2.3, -3.3, -1.8, -11.3, -10.4, shade(skin, 0.9));
        mid(0.9, -4.5, -3.8, -10.0, -4.0, shade(skin, 0.8));       // crista nasal rugosa
        pair(1.5, 2.4, -4.25, -3.75, -10.2, -9.2, DARK);           // narinas
        mid(2.6, -1.7, -0.8, -9.6, -4.0, MOUTH);
        mid(3.2, -0.9, 0.8, -9.4, -4.0, shade(skin, 0.92));        // mandibula funda
        mid(2.3, -0.8, 0.7, -10.3, -9.4, shade(skin, 0.92));
        mid(2.4, 0.8, 1.3, -9.0, -4.0, belly);
        teeth(3.5, -1.65, -4.8, -7.0, 1.1, 1.25, 0.65);
        teeth(2.8, -1.65, -7.7, -10.2, 1.0, 1.25, 0.65);
        teeth(3.0, -0.85, -5.3, -8.8, 1.2, -0.7, 0.5);
        pair(0.4, 1.3, -1.9, -0.9, -11.35, -10.8, TOOTH);          // dentes da frente
        pair(3.9, 4.5, -2.6, 0.5, -3.6, 0.2, shade(skin, 0.9));    // musculos da mordida
        pair(0.8, 4.3, -6.3, -5.1, -4.9, -3.0, mark);              // sobrancelhas grossas
        pair(2.6, 4.2, -7.1, -6.3, -4.6, -2.8, shade(mark, 0.8));
        for (int i = 0; i < 4; i++) mid(0.7, -8.7, -7.9, -3.0 + i * 1.9, -1.8 + i * 1.9, mark);
    }

    // ---- Triceratops: bico curvo, tres chifres, grande gola ossea ----
    private void triceratops(int[] c) {
        int skin = c[0], belly = c[1], horn = c[2], mark = c[3];
        int beak = shade(horn, 0.62);
        mid(2.8, -4.0, -0.8, -6.4, -4.0, skin);
        mid(2.1, -3.7, -0.9, -8.4, -6.4, skin);
        mid(1.45, -3.1, -0.9, -9.7, -8.4, beak);                   // bico superior
        mid(0.85, -2.4, 0.1, -10.5, -9.5, beak);                   // ponta em gancho
        mid(1.2, -0.3, 0.9, -9.0, -7.0, shade(beak, 0.85));        // bico inferior
        mid(2.3, -0.8, 0.8, -7.0, -4.0, shade(skin, 0.9));
        mid(1.8, 0.8, 1.25, -6.8, -4.0, belly);
        pair(1.0, 1.7, -3.4, -2.8, -8.55, -8.0, DARK);             // narinas
        // chifre do nariz (curto)
        int n = add(0, 0, -3.5, -7.6, -0.75, -1.8, -0.75, 1.5, 2.0, 1.5, 22, 0, 0, horn);
        add(n, 0, -1.7, 0, -0.4, -1.2, -0.4, 0.8, 1.3, 0.8, 8, 0, 0, TOOTH);
        // chifres da testa (longos, para a frente e para cima)
        for (int s : new int[] {-1, 1}) {
            int a = add(0, s * 2.7, -6.4, -3.6, -0.9, -0.9, -3.6, 1.8, 1.8, 4.0, -30, s * -7, 0, horn);
            int b = add(a, 0, 0, -3.4, -0.65, -0.65, -3.2, 1.3, 1.3, 3.4, -4, 0, 0, horn);
            add(b, 0, 0, -3.0, -0.4, -0.4, -2.4, 0.8, 0.8, 2.6, 10, 0, 0, TOOTH);
            // espinhos da bochecha
            add(0, s * 3.9, -2.0, -3.0, -0.7, -0.2, -0.7, 1.4, 2.4, 1.4, 0, 0, s * -38, horn);
        }
        // gola: inclinada para tras
        int g = add(0, 0, -5.5, 2.6, -6.0, -6.6, 0, 12.0, 6.6, 1.3, -20, 0, 0, skin);
        add(g, 0, 0, 0, -4.4, -8.4, 0.05, 8.8, 1.8, 1.2, 0, 0, 0, skin);
        for (int s : new int[] {-1, 1}) {
            add(g, 0, 0, 0, s > 0 ? 6.0 : -7.4, -5.2, 0.05, 1.4, 6.0, 1.2, 0, 0, 0, skin);
            add(g, 0, 0, 0, s > 0 ? 1.4 : -4.4, -5.8, -0.2, 3.0, 3.0, 0.3, 0, 0, 0, shade(skin, 0.6)); // manchas
            add(g, 0, 0, 0, s > 0 ? 2.2 : -3.6, -5.0, -0.35, 1.4, 1.4, 0.2, 0, 0, 0, mark);
        }
        double[][] e = {{-7.6, -4.4}, {-7.6, -2.0}, {-6.4, -7.4}, {-4.0, -9.3}, {-1.6, -9.6}, {0.6, -9.6}, {3.0, -9.3}, {5.4, -7.4}, {6.6, -4.4}, {6.6, -2.0}};
        for (double[] p : e) add(g, 0, 0, 0, p[0], p[1], 0.15, 1.0, 1.4, 1.0, 0, 0, 0, horn);
    }

    // ---- Raptor: focinho longo, fino e baixo, dentinhos, penas jogadas para tras ----
    private void raptor(int[] c) {
        int skin = c[0], belly = c[1], feather = c[2];
        mid(2.3, -4.0, -1.9, -6.4, -4.0, skin);
        mid(1.7, -3.45, -1.9, -8.8, -6.4, skin);                   // perfil concavo
        mid(1.35, -3.85, -2.0, -11.0, -8.8, skin);
        mid(0.5, -4.25, -3.4, -6.6, -4.0, shade(skin, 0.8));
        pair(0.45, 1.05, -4.1, -3.75, -10.6, -9.8, DARK);
        mid(1.2, -2.0, -1.2, -9.6, -4.0, MOUTH);
        mid(1.75, -1.3, -0.2, -8.0, -4.0, shade(skin, 0.9));       // mandibula esguia
        mid(1.15, -1.25, -0.4, -10.4, -8.0, shade(skin, 0.9));
        mid(1.2, -0.2, 0.2, -7.8, -4.0, belly);
        teeth(2.2, -1.95, -4.8, -6.0, 0.8, 0.65, 0.35);
        teeth(1.6, -1.95, -6.8, -8.2, 0.8, 0.65, 0.35);
        teeth(1.25, -2.05, -9.0, -10.8, 0.7, 0.65, 0.35);
        teeth(1.35, -1.25, -7.2, -10.0, 0.85, -0.45, 0.3);
        pair(0.9, 4.25, -5.75, -5.15, -4.55, -3.2, shade(feather, 0.7));   // linha dos olhos afiada
        for (int i = 0; i < 6; i++) {                              // crista central
            add(0, 0, -7.7, -3.0 + i * 1.3, -0.4, -(2.6 + (i < 3 ? i : 5 - i) * 0.6), -0.5,
                0.8, 2.8 + (i < 3 ? i : 5 - i) * 0.6, 1.2, -52, 0, 0, i % 2 == 0 ? feather : shade(feather, 0.65));
        }
        for (int s : new int[] {-1, 1}) {                          // penas laterais
            for (int i = 0; i < 3; i++) {
                add(0, s * 4.0, -7.0 + i * 1.3, 1.6 + i * 0.3, -0.25, -0.45, 0, 0.5, 0.9, 3.8 - i * 0.6,
                    14 - i * 7, s * 8, 0, i == 1 ? shade(feather, 0.65) : feather);
            }
        }
    }

    // ---- Spinosaurus: focinho muito longo de crocodilo, ponta em roseta, crista pequena ----
    private void spinosaurus(int[] c) {
        int skin = c[0], belly = c[1], sail = c[2];
        mid(2.3, -4.0, -1.8, -6.4, -4.0, skin);
        mid(1.35, -3.3, -1.8, -11.8, -6.4, skin);
        mid(0.95, -3.1, -1.8, -12.6, -11.8, skin);                 // entalhe
        mid(1.8, -3.55, -1.7, -15.2, -12.6, skin);                 // roseta
        mid(1.0, -1.75, -0.7, -15.4, -14.4, shade(skin, 0.85));    // gancho
        pair(0.6, 1.4, -3.55, -3.15, -9.4, -8.4, DARK);            // narinas recuadas
        mid(0.9, -1.9, -1.0, -12.0, -4.0, MOUTH);
        mid(1.25, -1.1, 0.0, -11.8, -4.0, shade(skin, 0.9));
        mid(0.9, -1.0, -0.05, -12.6, -11.8, shade(skin, 0.9));
        mid(1.6, -1.0, 0.25, -14.2, -12.6, shade(skin, 0.9));
        mid(0.9, 0.0, 0.45, -11.6, -4.0, belly);
        teeth(1.3, -1.85, -6.8, -11.4, 0.9, 0.85, 0.4);
        teeth(1.75, -1.75, -13.0, -14.8, 0.8, 1.4, 0.5);
        teeth(1.25, -1.05, -7.25, -11.0, 0.9, -0.65, 0.35);
        teeth(1.55, -0.95, -13.2, -14.0, 0.8, -0.9, 0.45);
        teeth(2.2, -1.85, -4.8, -5.8, 0.9, 0.7, 0.4);
        mid(0.3, -5.3, -3.9, -6.4, -4.4, sail);                    // crista diante dos olhos
        mid(0.3, -6.1, -5.3, -5.4, -4.2, sail);
        pair(0.9, 4.2, -5.9, -5.2, -4.5, -3.2, shade(skin, 0.7));
        mid(0.35, -9.2, -7.9, -2.0, 0.0, sail);                    // inicio da vela
        mid(0.35, -10.3, -7.9, 0.0, 2.0, sail);
        mid(0.35, -11.2, -7.9, 2.0, 4.3, sail);
    }

    // ---- Draconato: focinho de dragao, narinas salientes, espinhos no queixo ----
    private void dragon(int[] c) {
        int skin = c[0], belly = c[1], horn = c[2];
        mid(2.7, -4.0, -1.6, -6.4, -4.0, skin);
        mid(2.0, -3.7, -1.6, -8.8, -6.4, skin);
        mid(0.65, -4.6, -3.6, -7.6, -4.0, shade(skin, 0.8));
        pair(0.7, 2.1, -4.35, -3.4, -9.0, -7.7, shade(skin, 1.15));
        pair(1.05, 1.75, -4.45, -4.2, -8.8, -8.1, DARK);
        mid(1.7, -1.7, -0.9, -8.0, -4.0, MOUTH);
        mid(2.2, -1.0, 0.4, -8.2, -4.0, shade(skin, 0.9));
        mid(1.7, 0.4, 0.85, -7.8, -4.0, belly);
        teeth(2.6, -1.65, -4.8, -6.0, 1.0, 0.8, 0.45);
        teeth(1.95, -1.65, -7.0, -8.6, 1.3, 1.2, 0.55);
        teeth(2.0, -0.95, -6.0, -7.8, 1.2, -0.6, 0.4);
        for (int s : new int[] {-1, 1}) {
            add(0, s * 1.3, 0.6, -6.0, -0.35, 0, -0.35, 0.7, 1.7, 0.7, 28, 0, 0, horn);      // queixo
            add(0, s * 3.9, -1.6, -2.4, -0.5, -0.5, 0, 1.0, 1.0, 3.4, 8, s * 28, 0, horn);   // mandibula
        }
        pair(0.9, 4.2, -6.2, -5.2, -4.8, -3.2, shade(skin, 0.7));
    }
}
