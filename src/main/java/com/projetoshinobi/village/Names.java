package com.projetoshinobi.village;

/** Chaves da lista única de nomes: assets/projetoshinobi_nomes/lang/en_us.json. */
public final class Names {
    private static final String ROOT = "nome.projetoshinobi.";

    public static final String VILLAGE = ROOT + "vila";
    public static final String LEADER = ROOT + "lider";
    public static final String MANSION = ROOT + "mansao";
    public static final String RAMEN = ROOT + "ramen";
    public static final String TRAINING = ROOT + "treinamento";
    public static final String SPRINGS = ROOT + "termas";
    public static final String ACADEMY = ROOT + "academia";
    public static final String HOSPITAL = ROOT + "hospital";
    public static final String SHRINE = ROOT + "santuario";
    public static final String INN = ROOT + "pousada";
    public static final String MARKET = ROOT + "mercado";
    public static final String TOWER = ROOT + "torre";
    public static final String CLAN_FORGE = ROOT + "cla.ferro";
    public static final String CLAN_HERON = ROOT + "cla.garca";
    public static final String CLAN_BAMBOO = ROOT + "cla.bambu";
    public static final String CLAN_DAWN = ROOT + "cla.aurora";
    public static final String COOK = ROOT + "npc.cozinheiro";
    public static final String SENSEI = ROOT + "npc.sensei";

    /** Ordem dos argumentos %1$s, %2$s... disponíveis em todas as falas. */
    public static final String[] DIALOGUE_ARGS = {
            VILLAGE, LEADER, RAMEN, MANSION, TRAINING, SPRINGS, ACADEMY, SHRINE,
            CLAN_FORGE, CLAN_HERON, CLAN_BAMBOO, CLAN_DAWN, TOWER, MARKET
    };

    private Names() {}
}
