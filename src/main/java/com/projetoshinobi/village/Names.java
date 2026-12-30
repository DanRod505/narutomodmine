package com.projetoshinobi.village;

import com.projetoshinobi.npc.NpcLook;

/** Chaves da lista única de nomes: assets/projetoshinobi_nomes/lang/en_us.json. */
public final class Names {
    public static final String ROOT = "nome.projetoshinobi.";

    public static final String VILLAGE = ROOT + "vila";
    public static final String LEADER = ROOT + "lider";
    public static final String MANSION = ROOT + "mansao";
    /** Sede administrativa, onde fica o gabinete de quem lidera a vila. */
    public static final String HEADQUARTERS = ROOT + "sede";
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
    public static final String TEUCHI = ROOT + "npc.teuchi";
    public static final String IRUKA = ROOT + "npc.iruka";
    public static final String IZUMO = ROOT + "npc.izumo";
    public static final String TSUNADE = ROOT + "npc.tsunade";
    public static final String ROCK_LEE = ROOT + "npc.rock_lee";

    /** Nome de um dos {@link NpcLook#NINJAS}. */
    public static String ninja(NpcLook look) {
        return ROOT + "npc." + look.getSerializedName();
    }

    /** Chaves de versões antigas. Só servem para reconhecer moradores de mundos já criados. */
    static final String OLD_COOK = ROOT + "npc.cozinheiro";
    static final String OLD_SENSEI = ROOT + "npc.sensei";
    static final String OLD_RAMEN_OWNER = ROOT + "npc.ichiraku";

    /** Ordem dos argumentos %1$s, %2$s... disponíveis em todas as falas. */
    public static final String[] DIALOGUE_ARGS = {
            VILLAGE, LEADER, RAMEN, MANSION, TRAINING, SPRINGS, ACADEMY, SHRINE,
            CLAN_FORGE, CLAN_HERON, CLAN_BAMBOO, CLAN_DAWN, TOWER, MARKET,
            HEADQUARTERS
    };

    private Names() {}
}
