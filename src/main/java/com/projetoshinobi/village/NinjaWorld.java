package com.projetoshinobi.village;

import com.projetoshinobi.ProjetoShinobi;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.biome.MultiNoiseBiomeSource;
import net.minecraft.world.level.levelgen.NoiseBasedChunkGenerator;
import net.minecraft.world.level.levelgen.NoiseGeneratorSettings;
import net.minecraft.world.level.levelgen.presets.WorldPreset;
import org.jspecify.annotations.Nullable;

/** Tipo de mundo do mod: o terreno normal do jogo, sempre com a mesma seed, para tudo ficar no mesmo lugar. */
public final class NinjaWorld {
    public static final long SEED = 260190L;
    /** Definido em data/projetoshinobi/worldgen/world_preset/mundo_ninja.json. */
    public static final ResourceKey<WorldPreset> PRESET = ResourceKey.create(Registries.WORLD_PRESET,
            Identifier.fromNamespaceAndPath(ProjetoShinobi.MOD_ID, "mundo_ninja"));

    private NinjaWorld() {}

    public static boolean is(@Nullable Holder<WorldPreset> preset) {
        return preset != null && preset.is(PRESET);
    }

    /**
     * O save não guarda o tipo escolhido, só a seed e o gerador. Por isso um mundo comum com esta seed também vale,
     * e os tipos plano, amplificado, biomas grandes e bioma único ficam de fora.
     */
    static boolean matches(ServerLevel level) {
        return level.getSeed() == SEED
                && level.getChunkSource().getGenerator() instanceof NoiseBasedChunkGenerator generator
                && generator.stable(NoiseGeneratorSettings.OVERWORLD)
                && generator.getBiomeSource() instanceof MultiNoiseBiomeSource;
    }
}
