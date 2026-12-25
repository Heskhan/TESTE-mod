package br.vharok.rpg;

/** Magias: custo de mana, nivel minimo, classe e (bruxo) patrono. */
public enum Spell {
    MISSIL_ARCANO(10, 1, "WIZARD", ""),
    BOLA_DE_FOGO(30, 3, "WIZARD", ""),
    PASSO_NEBULOSO(25, 5, "WIZARD", ""),
    RAIO_DE_FOGO(10, 1, "SORCERER", ""),
    ONDA_TROVEJANTE(25, 3, "SORCERER", ""),
    RELAMPAGO(40, 5, "SORCERER", ""),
    RAJADA_MISTICA(8, 1, "WARLOCK", ""),
    PASSO_FEERICO(20, 1, "WARLOCK", "ARCHFEY"),
    CHAMA_INFERNAL(25, 1, "WARLOCK", "FIEND"),
    SUSSURRO_DO_VAZIO(25, 1, "WARLOCK", "GREAT_OLD_ONE"),
    LUZ_CURATIVA(20, 1, "WARLOCK", "CELESTIAL"),
    MALDICAO_DA_LAMINA(20, 1, "WARLOCK", "HEXBLADE"),
    CURAR_FERIMENTOS(20, 1, "CLERIC", ""),
    CHAMA_SAGRADA(15, 3, "CLERIC", ""),
    BENCAO(30, 5, "CLERIC", ""),
    CHICOTE_DE_ESPINHOS(12, 1, "DRUID", ""),
    PALAVRA_CURATIVA(20, 3, "DRUID", ""),
    CHAMAR_RELAMPAGO(40, 5, "DRUID", ""),
    ZOMBARIA(10, 1, "BARD", ""),
    CANCAO_DE_CORAGEM(25, 3, "BARD", ""),
    CANTIGA_DE_SONO(30, 5, "BARD", ""),
    GOLPE_DIVINO(20, 1, "PALADIN", ""),
    IMPOSICAO_DE_MAOS(20, 3, "PALADIN", ""),
    MARCA_DO_CACADOR(10, 1, "RANGER", ""),
    PASSO_DO_VENTO(20, 3, "RANGER", ""),
    ESCUDO_ARCANO(20, 2, "WIZARD", ""),
    NOVA_DE_GELO(30, 4, "WIZARD", ""),
    CHUVA_DE_METEOROS(70, 7, "WIZARD", ""),
    RAIZES_PRENDEDORAS(20, 2, "DRUID", ""),
    FORMA_SELVAGEM(35, 4, "DRUID", ""),
    ALCATEIA(60, 6, "DRUID", ""),
    ENCANTO_FEERICO(30, 3, "WARLOCK", "ARCHFEY"),
    VEU_DOS_SONHOS(40, 6, "WARLOCK", "ARCHFEY"),
    PACTO_DE_SANGUE(10, 3, "WARLOCK", "FIEND"),
    FOGO_DO_ABISMO(55, 6, "WARLOCK", "FIEND"),
    TENTACULOS_DO_VAZIO(30, 3, "WARLOCK", "GREAT_OLD_ONE"),
    OLHAR_DO_ALEM(50, 6, "WARLOCK", "GREAT_OLD_ONE"),
    LANCA_RADIANTE(25, 3, "WARLOCK", "CELESTIAL"),
    ASAS_DE_LUZ(45, 6, "WARLOCK", "CELESTIAL"),
    LAMINA_ESPECTRAL(25, 3, "WARLOCK", "HEXBLADE"),
    ARMADURA_DE_SOMBRAS(40, 6, "WARLOCK", "HEXBLADE");

    final int cost;
    final int level;
    final String clazz;
    final String patron;

    Spell(int cost, int level, String clazz, String patron) {
        this.cost = cost;
        this.level = level;
        this.clazz = clazz;
        this.patron = patron;
    }

    String key() {
        return "vharok.spell." + name().toLowerCase(java.util.Locale.ROOT);
    }
}
