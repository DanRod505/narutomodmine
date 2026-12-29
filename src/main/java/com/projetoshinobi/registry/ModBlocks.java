package com.projetoshinobi.registry;

import java.util.function.Function;

import com.projetoshinobi.ProjetoShinobi;
import com.projetoshinobi.block.DecorBlock;
import com.projetoshinobi.block.PipeBlock;
import com.projetoshinobi.block.ScreenBlock;
import com.projetoshinobi.block.TableBlock;
import com.projetoshinobi.block.TabletopBlock;
import com.projetoshinobi.block.TallDecorBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * Decoração retrofuturista japonesa: papel, laca, latão, válvulas e neon. Aparência, receita e nome de cada bloco saem
 * de tools/gerar_decoracao.py. As formas são dadas com a frente para o norte.
 */
public final class ModBlocks {
    private static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(ProjetoShinobi.MOD_ID);
    private static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(ProjetoShinobi.MOD_ID);
    private static final DeferredRegister<CreativeModeTab> TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, ProjetoShinobi.MOD_ID);

    private static final VoxelShape WALL_THIN = Block.box(0, 0, 13, 16, 16, 16);

    // Iluminação
    public static final DeferredBlock<Block> CHOCHIN = lantern("chochin");
    public static final DeferredBlock<Block> CHOCHIN_RED = lantern("chochin_vermelho");
    public static final DeferredBlock<Block> ANDON = tabletop("andon_valvula", 15, Block.box(3, 0, 3, 13, 15.5, 13));
    public static final DeferredBlock<Block> KUMIKO = decor("painel_kumiko", 15, Block.box(0, 13, 0, 16, 16, 16));
    public static final DeferredBlock<Block> SCONCE = decor("arandela_valvula", 14, Block.box(5, 3, 8, 11, 14, 16));
    public static final DeferredBlock<Block> CHANDELIER = decor("lustre_engrenagem", 15, Block.box(3, 1, 3, 13, 16, 13));
    public static final DeferredBlock<Block> NEON_CYAN = flat("neon_ciano", 12, Block.box(0, 6, 13, 16, 10, 16));
    public static final DeferredBlock<Block> NEON_RED = flat("neon_vermelho", 12, Block.box(0, 6, 13, 16, 10, 16));
    public static final DeferredBlock<Block> NEON_AMBER = flat("neon_ambar", 13, Block.box(0, 6, 13, 16, 10, 16));

    // Máquinas
    public static final DeferredBlock<Block> RADIO = tabletop("radio_valvulas", 7, Block.box(1, 0, 4, 15, 14, 13));
    public static final DeferredBlock<Block> TERMINAL = tabletop("terminal", 9, Block.box(1, 0, 3, 15, 15, 15));
    public static final DeferredBlock<Block> CLOCK = flat("relogio_engrenagem", 0, Block.box(0, 0, 14, 16, 16, 16));
    public static final DeferredBlock<Block> GAUGES = flat("painel_manometros", 0, WALL_THIN);
    public static final DeferredBlock<Block> PIPE = block("tubo_de_cobre",
            p -> new PipeBlock(p.sound(SoundType.COPPER).mapColor(MapColor.COLOR_ORANGE).noOcclusion()));

    // Móveis
    public static final DeferredBlock<Block> TABLE = block("chabudai", p -> new TableBlock(p.noOcclusion()));
    public static final DeferredBlock<Block> CUSHION_RED = decor("zabuton_vermelho", 0, Block.box(1, 0, 1, 15, 3, 15));
    public static final DeferredBlock<Block> CUSHION_BLUE = decor("zabuton_indigo", 0, Block.box(1, 0, 1, 15, 3, 15));
    public static final DeferredBlock<Block> DESK = decor("escrivaninha", 0, Shapes.block());
    public static final DeferredBlock<Block> CHAIR = decor("cadeira", 0,
            Shapes.or(Block.box(2, 0, 2, 14, 9, 14), Block.box(2, 9, 12, 14, 16, 14)));
    public static final DeferredBlock<Block> SOFA = decor("poltrona", 0,
            Shapes.or(Block.box(0, 0, 0, 16, 8, 16), Block.box(0, 8, 12, 16, 16, 16)));
    public static final DeferredBlock<Block> SCROLL_SHELF = cube("estante_pergaminhos", SoundType.WOOD);
    public static final DeferredBlock<Block> TANSU = cube("tansu", SoundType.WOOD);
    public static final DeferredBlock<Block> MEDICINE = cube("armario_remedios", SoundType.WOOD);
    public static final DeferredBlock<Block> TATAMI = cube("tatame", SoundType.GRASS);

    // Enfeites
    public static final DeferredBlock<Block> BONSAI = tabletop("bonsai", 0, Block.box(3, 0, 4, 13, 14, 12));
    public static final DeferredBlock<Block> TEA = tabletop("jogo_de_cha", 0, Block.box(1, 0, 3, 15, 5, 13));
    public static final DeferredBlock<Block> STUDY = block("material_escolar", p -> new TabletopBlock(p.noOcclusion().noCollision(), Block.box(2, 0, 3, 15, 3, 14)));
    public static final DeferredBlock<Block> SWORDS = flat("suporte_de_armas", 0, WALL_THIN);
    public static final DeferredBlock<Block> NOREN_BLUE = flat("noren_indigo", 0, Block.box(0, 1, 7, 16, 16, 9));
    public static final DeferredBlock<Block> NOREN_RED = flat("noren_vermelho", 0, Block.box(0, 1, 7, 16, 16, 9));
    public static final DeferredBlock<Block> SCREEN = block("biombo",
            p -> new ScreenBlock(p.noOcclusion(), Block.box(0, 0, 5, 16, 16, 11)));
    public static final DeferredBlock<Block> SCROLL_MOUNTAIN = tall("kakemono_montanha", true, Block.box(0, 0, 14, 16, 16, 16));
    public static final DeferredBlock<Block> SCROLL_GEAR = tall("kakemono_engrenagem", true, Block.box(0, 0, 14, 16, 16, 16));
    public static final DeferredBlock<Block> DUMMY = tall("boneco_de_treino", false, Block.box(4, 0, 4, 12, 16, 12));
    public static final DeferredBlock<Block> EASEL = tall("cavalete", false, Block.box(1, 0, 4, 15, 16, 12));

    static {
        TABS.register("decoracao", () -> CreativeModeTab.builder()
                .title(Component.translatable("aba.projetoshinobi.decoracao"))
                .icon(() -> CHOCHIN.asItem().getDefaultInstance())
                .displayItems((parameters, output) -> ITEMS.getEntries().forEach(item -> output.accept(item.get())))
                .build());
    }

    private ModBlocks() {}

    public static void register(IEventBus bus) {
        BLOCKS.register(bus);
        ITEMS.register(bus);
        TABS.register(bus);
    }

    private static <T extends Block> DeferredBlock<T> block(String id, Function<Properties, T> factory) {
        DeferredBlock<T> block = BLOCKS.registerBlock(id, p -> factory.apply(p.strength(0.8F).sound(SoundType.WOOD).mapColor(MapColor.WOOD)));
        ITEMS.registerSimpleBlockItem(block);
        return block;
    }

    private static Properties lit(Properties properties, int light) {
        return light == 0 ? properties : properties.lightLevel(state -> light);
    }

    private static DeferredBlock<Block> decor(String id, int light, VoxelShape shape) {
        return block(id, p -> new DecorBlock(lit(p.noOcclusion(), light), shape));
    }

    /** Peça de cima de móvel, que desce quando está na mesa baixa. */
    private static DeferredBlock<Block> tabletop(String id, int light, VoxelShape shape) {
        return block(id, p -> new TabletopBlock(lit(p.noOcclusion(), light), shape));
    }

    /** Peça que se atravessa: fica na parede, no alto da porta ou em cima de uma mesa. */
    private static DeferredBlock<Block> flat(String id, int light, VoxelShape shape) {
        return block(id, p -> new DecorBlock(lit(p.noOcclusion().noCollision(), light), shape));
    }

    private static DeferredBlock<Block> cube(String id, SoundType sound) {
        return block(id, p -> new DecorBlock(p.sound(sound), Shapes.block()));
    }

    private static DeferredBlock<Block> tall(String id, boolean thin, VoxelShape shape) {
        return block(id, p -> new TallDecorBlock(thin ? p.noOcclusion().noCollision() : p.noOcclusion(), shape));
    }

    private static DeferredBlock<Block> lantern(String id) {
        VoxelShape shape = Block.box(2, 0, 2, 14, 13, 14);
        return block(id, p -> new LanternBlock(p.noOcclusion().sound(SoundType.LANTERN).lightLevel(state -> 15)) {
            @Override
            protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
                return shape;
            }
        });
    }
}
