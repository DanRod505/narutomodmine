package com.projetoshinobi.village;

import com.projetoshinobi.npc.NinjaNpc;
import com.projetoshinobi.npc.NpcLook;
import net.minecraft.server.level.ServerLevel;

/** Moradores com nome próprio na planta V2. Coordenadas a partir de {@link NorthAxis#BASE}. */
final class Residents {
    /** Pontos nas ruas de Streets, um para cada ninja, na ordem de {@link NpcLook#NINJAS}. */
    private static final int[][] STREET = {
            {12, 103}, {-30, 109}, {55, 101}, {-76, 91}, {99, 65}, {-105, 65}, {0, 88}, {111, 25}};

    private final ServerLevel level;
    private int count;

    private Residents(ServerLevel level) {
        this.level = level;
    }

    static int settle(ServerLevel level) {
        Residents residents = new Residents(level);
        residents.add(-20, 123, NpcLook.TEUCHI, Names.TEUCHI, 1);
        residents.add(-129, -27, NpcLook.IRUKA, Names.IRUKA, 3);
        residents.add(6, 135, NpcLook.IZUMO, Names.IZUMO, 4);
        for (int i = 0; i < STREET.length; i++) {
            NpcLook ninja = NpcLook.NINJAS.get(i);
            residents.add(STREET[i][0], STREET[i][1], ninja, Names.ninja(ninja), 16);
        }
        return residents.count;
    }

    private void add(int x, int z, NpcLook look, String name, int radius) {
        NinjaNpc npc = VillagePlacer.resident(level, NorthAxis.BASE.offset(x, 1, z), look, name, radius);
        if (npc != null && level.addFreshEntity(npc)) {
            count++;
        }
    }
}
