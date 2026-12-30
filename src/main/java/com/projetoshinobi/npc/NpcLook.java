package com.projetoshinobi.npc;

import java.util.Locale;

import net.minecraft.util.StringRepresentable;

/** Aparência e papel de cada NPC. A skin fica em textures/entity/npc/&lt;id&gt;.png. */
public enum NpcLook implements StringRepresentable {
    LEADER(3, Part.ROBE, Part.PONYTAIL, Part.SCARF),
    GUARD_A(3, Part.PLATE, Part.SCARF),
    GUARD_B(3, Part.PLATE, Part.PONYTAIL),
    SENSEI(3, Part.PLATE, Part.SCROLL),
    MERCHANT(3, Part.SCROLL, Part.ROBE),
    BATH_KEEPER(3, Part.ROBE, Part.PONYTAIL),
    MONK(3, Part.ROBE, Part.KASA),
    CIVILIAN_A(3, Part.ROBE),
    CIVILIAN_B(3, Part.PONYTAIL),
    CIVILIAN_C(3, Part.KASA),
    CHILD_A(3, Part.SCARF),
    CHILD_B(3, Part.PONYTAIL),
    FORGE_A(3, Part.PLATE),
    FORGE_B(3, Part.PONYTAIL),
    HERON_A(3, Part.ROBE, Part.PONYTAIL),
    HERON_B(3, Part.ROBE),
    BAMBOO_A(3, Part.KASA, Part.SCARF),
    BAMBOO_B(3, Part.PLATE, Part.PONYTAIL),
    DAWN_A(3, Part.SCARF),
    DAWN_B(3, Part.ROBE, Part.PONYTAIL),
    // Quem trabalha na sede administrativa.
    CLERK(3, Part.ROBE, Part.PONYTAIL),
    ARCHIVIST(3, Part.ROBE, Part.SCROLL),
    // Personagens com skin feita pelo Dalton, no formato comum de jogador (64x64).
    TEUCHI(3),
    IRUKA(3),
    IZUMO(3),
    // Ninjas com as roupas dessas skins e outro rosto (tools/gerar_ninjas.py).
    NOBORU(3),
    FUMIKA(3),
    RENZO(3),
    ORIE(3),
    YASUO(3),
    SAYURI(3),
    MASARU(3),
    CHISATO(3),
    // Guarda que protege a sede e o subsolo dela.
    ELITE_GUARD(3),
    // Outras personagens com skin feita pelo Dalton.
    TSUNADE(3),
    ROCK_LEE(3);

    /** Peças extras do modelo, além do corpo humano básico. */
    public enum Part { ROBE, PONYTAIL, SCARF, PLATE, SCROLL, KASA }

    /** Ninjas que circulam pelas ruas, um de cada na vila. */
    public static final java.util.List<NpcLook> NINJAS = java.util.List.of(
            NOBORU, FUMIKA, RENZO, ORIE, YASUO, SAYURI, MASARU, CHISATO);

    private final String id = name().toLowerCase(Locale.ROOT);
    private final int lines;
    private final java.util.Set<Part> parts;

    NpcLook(int lines, Part... parts) {
        this.lines = lines;
        this.parts = java.util.Set.of(parts);
    }

    public boolean has(Part part) {
        return parts.contains(part);
    }

    /** Quantas falas este papel tem no arquivo de idioma. */
    public int lines() {
        return lines;
    }

    public String roleKey() {
        return "npc.projetoshinobi." + id;
    }

    public boolean isChild() {
        return this == CHILD_A || this == CHILD_B;
    }

    public boolean isGuard() {
        return this == GUARD_A || this == GUARD_B || this == IZUMO;
    }

    /** Skin de jogador comum, com segunda camada e braços e pernas independentes. */
    public boolean usesPlayerSkin() {
        return ordinal() >= TEUCHI.ordinal();
    }

    @Override
    public String getSerializedName() {
        return id;
    }

    public static NpcLook byId(int ordinal) {
        NpcLook[] all = values();
        return ordinal >= 0 && ordinal < all.length ? all[ordinal] : CIVILIAN_A;
    }
}
