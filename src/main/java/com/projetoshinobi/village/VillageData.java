package com.projetoshinobi.village;

import java.util.Optional;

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
    private static final Codec<VillageData> CODEC = RecordCodecBuilder.create(i -> i.group(
            BlockPos.CODEC.optionalFieldOf("origin").forGetter(d -> d.origin),
            Codec.INT.optionalFieldOf("ninjas", 0).forGetter(d -> d.ninjas),
            Codec.BOOL.optionalFieldOf("simbolo_do_cla", false).forGetter(d -> d.clanSymbol)
    ).apply(i, VillageData::new));

    public static final SavedDataType<VillageData> TYPE = new SavedDataType<>(
            Identifier.fromNamespaceAndPath(ProjetoShinobi.MOD_ID, "vila"), VillageData::new, CODEC);

    /** Canto noroeste da vila, na altura da camada de grama. */
    private Optional<BlockPos> origin;
    /** Quantos dos ninjas com nome próprio já estão na vila. */
    private int ninjas;
    /** Se o distrito da aurora já tem o símbolo do clã. */
    private boolean clanSymbol;

    public VillageData() {
        this(Optional.empty(), 0, false);
    }

    private VillageData(Optional<BlockPos> origin, int ninjas, boolean clanSymbol) {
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

    public Optional<BlockPos> spawn() {
        return origin.map(o -> o.offset(VillageLayout.SPAWN_X, 1, VillageLayout.SPAWN_Z));
    }

    public boolean contains(BlockPos pos) {
        return origin.isPresent() && pos.getY() > origin.get().getY() - 12
                && VillageCanvas.octagon(pos.getX() - origin.get().getX(), pos.getZ() - origin.get().getZ()) <= VillageLayout.WALL;
    }

    public boolean inHotSprings(BlockPos pos) {
        if (origin.isEmpty()) {
            return false;
        }
        int x = pos.getX() - origin.get().getX();
        int z = pos.getZ() - origin.get().getZ();
        int[] s = VillageLayout.SPRINGS;
        return x >= s[0] && z >= s[1] && x <= s[2] && z <= s[3];
    }
}
