package com.projetoshinobi.village;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.projetoshinobi.ProjetoShinobi;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;

/** Guarda no save onde a vila foi construída. */
public class VillageData extends SavedData {
    /** Situação da sede administrativa em vilas feitas antes dela. */
    private static final String WAITING = "esperando";
    private static final String BUILT = "pronta";
    private static final String REFUSED = "terreno_mexido";

    private static final Codec<VillageData> CODEC = RecordCodecBuilder.create(i -> i.group(
            BlockPos.CODEC.optionalFieldOf("origin").forGetter(d -> d.origin),
            Codec.INT.optionalFieldOf("ninjas", 0).forGetter(d -> d.ninjas),
            Codec.BOOL.optionalFieldOf("simbolo_do_cla", false).forGetter(d -> d.clanSymbol),
            Codec.STRING.optionalFieldOf("sede", WAITING).forGetter(d -> d.headquarters),
            Codec.BOOL.optionalFieldOf("mansao", false).forGetter(d -> d.mansion),
            Codec.BOOL.optionalFieldOf("eixo_norte", false).forGetter(d -> d.northAxis),
            Codec.INT.optionalFieldOf("etapa_v2", 0).forGetter(d -> d.stage),
            Codec.STRING.listOf().optionalFieldOf("moradores_v2", List.of()).forGetter(d -> List.copyOf(d.residents))
    ).apply(i, VillageData::new));

    public static final SavedDataType<VillageData> TYPE = new SavedDataType<>(
            Identifier.fromNamespaceAndPath(ProjetoShinobi.MOD_ID, "vila"), VillageData::new, CODEC);

    /** Canto noroeste da vila, na altura da camada de grama. */
    private Optional<BlockPos> origin;
    /** Quantos dos ninjas com nome próprio já estão na vila. */
    private int ninjas;
    /** Se o distrito da aurora já tem o símbolo do clã. */
    private boolean clanSymbol;
    private String headquarters;
    /** Se a mansão do lado de fora do portão leste já foi construída. */
    private boolean mansion;
    private boolean northAxis;
    /** Etapa da planta V2 que o mundo recebeu ao ser criado. Zero: vila anterior ou prévia de antes da 0.1.13. */
    private int stage;
    /** Moradores da planta V2 criados depois da primeira leva que já chegaram a este mundo. */
    private final Set<String> residents;

    public VillageData() {
        this(Optional.empty(), 0, false, WAITING, false, false, 0, List.of());
    }

    private VillageData(Optional<BlockPos> origin, int ninjas, boolean clanSymbol, String headquarters, boolean mansion, boolean northAxis,
            int stage, List<String> residents) {
        this.residents = new LinkedHashSet<>(residents);
        this.stage = stage;
        this.northAxis = northAxis;
        this.mansion = mansion;
        this.headquarters = headquarters;
        this.origin = origin;
        this.ninjas = ninjas;
        this.clanSymbol = clanSymbol;
    }

    public static VillageData get(ServerLevel level) {
        return level.getDataStorage().computeIfAbsent(TYPE);
    }

    public Optional<BlockPos> origin() {
        return origin;
    }

    public void setOrigin(BlockPos pos) {
        this.origin = Optional.of(pos.immutable());
        setDirty();
    }

    public int ninjas() {
        return ninjas;
    }

    public void setNinjas(int count) {
        this.ninjas = count;
        setDirty();
    }

    public boolean hasClanSymbol() {
        return clanSymbol;
    }

    public void markClanSymbol() {
        this.clanSymbol = true;
        setDirty();
    }

    public boolean hasHeadquarters() {
        return BUILT.equals(headquarters);
    }

    public boolean waitsForHeadquarters() {
        return origin.isPresent() && WAITING.equals(headquarters);
    }

    public void markHeadquarters(boolean built) {
        this.headquarters = built ? BUILT : REFUSED;
        setDirty();
    }

    public boolean hasMansion() {
        return mansion;
    }

    public void markMansion() {
        this.mansion = true;
        setDirty();
    }

    void markNorthAxis() {
        northAxis = true;
        stage = NorthAxis.STAGE;
        origin = Optional.of(NorthAxis.BASE);
        clanSymbol = true;
        headquarters = REFUSED;
        mansion = true;
        setDirty();
    }

    boolean hasResident(String id) {
        return residents.contains(id);
    }

    void markResident(String id) {
        residents.add(id);
        setDirty();
    }

    boolean isNorthAxis() {
        return northAxis;
    }

    public Optional<BlockPos> spawn() {
        if (northAxis) return Optional.of(NorthAxis.SPAWN);
        return origin.map(o -> o.offset(VillageLayout.SPAWN_X, 1, VillageLayout.SPAWN_Z));
    }

    public boolean contains(BlockPos pos) {
        if (northAxis) return NorthAxis.contains(pos);
        if (origin.isEmpty() || pos.getY() <= origin.get().getY() - 12) {
            return false;
        }
        int x = pos.getX() - origin.get().getX();
        int z = pos.getZ() - origin.get().getZ();
        return VillageCanvas.octagon(x, z) <= VillageLayout.WALL || mansion && ImportedMansion.AREA.contains(x, z);
    }

    public boolean inHotSprings(BlockPos pos) {
        if (northAxis) return false;
        if (origin.isEmpty()) {
            return false;
        }
        int x = pos.getX() - origin.get().getX();
        int z = pos.getZ() - origin.get().getZ();
        int[] s = VillageLayout.SPRINGS;
        return x >= s[0] && z >= s[1] && x <= s[2] && z <= s[3];
    }
}
