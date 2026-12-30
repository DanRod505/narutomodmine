package com.projetoshinobi.village;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.decoration.HangingEntity;
import net.minecraft.world.entity.decoration.painting.Painting;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Blocks;

/** Os centros são absolutos. A moldura e a arte fazem parte de uma única pintura do jogo. */
final class MansionArt {
    private MansionArt() {}

    private record Picture(String id, int x, int y, int z) {}

    private static final Picture[] WALLS = {
        new Picture("planta", 464, 102, 442),
        new Picture("rotas", 464, 115, 440),
        new Picture("serra", 464, 130, 437),
        new Picture("poente", 473, 130, 437)
    };

    /** No primeiro instante do login, a parede pode estar carregada antes das pinturas. */
    static boolean loaded(ServerLevel level) {
        for (Picture p : WALLS) {
            BlockPos center = new BlockPos(p.x, p.y, p.z);
            if (!level.areEntitiesLoaded(ChunkPos.pack(center))) return false;
        }
        return true;
    }

    static int apply(ServerLevel level, boolean install) {
        var registry = level.registryAccess().lookupOrThrow(Registries.PAINTING_VARIANT);
        int count = 0;
        for (Picture p : WALLS) {
            var key = ResourceKey.create(Registries.PAINTING_VARIANT,
                    Identifier.fromNamespaceAndPath("projetoshinobi", p.id));
            var variant = registry.get(key).orElse(null);
            if (variant == null) continue;
            BlockPos center = new BlockPos(p.x, p.y, p.z);
            var picture = new Painting(level, center, Direction.SOUTH, variant);
            if (!level.getEntitiesOfClass(HangingEntity.class, picture.getBoundingBox()).isEmpty()) continue;
            int w = variant.value().width() / 2;
            int h = variant.value().height() / 2;
            boolean clear = BlockPos.betweenClosedStream(center.offset(-w, -h, 0), center.offset(w, h, 0))
                    .allMatch(pos -> level.isEmptyBlock(pos) || level.getBlockState(pos).is(Blocks.LIGHT));
            // Na prévia o painel de suporte da recepção ainda não foi construído.
            if (!clear || (!picture.survives() && (install || !p.id.equals("planta")))) continue;
            if (!install || level.addFreshEntity(picture)) count++;
        }
        return count;
    }
}
