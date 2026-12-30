package com.projetoshinobi.registry;

import java.util.function.Function;

import com.projetoshinobi.ProjetoShinobi;
import com.projetoshinobi.block.ChochinBlock;
import com.projetoshinobi.block.DecorBlock;
import com.projetoshinobi.block.PipeBlock;
import com.projetoshinobi.block.ScreenBlock;
import com.projetoshinobi.block.StandingBlock;
import com.projetoshinobi.block.TableBlock;
import com.projetoshinobi.block.TallDecorBlock;
import com.projetoshinobi.block.TallStandingBlock;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.material.MapColor;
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
    public static final DeferredBlock<Block> ANDON = standing("andon_valvula", 15, Block.box(3, 0, 3, 13, 15.5, 13));
    public static final DeferredBlock<Block> KUMIKO = decor("painel_kumiko", 15, Block.box(0, 13, 0, 16, 16, 16));
    public static final DeferredBlock<Block> SCONCE = decor("arandela_valvula", 14, Block.box(5, 3, 8, 11, 14, 16));
    public static final DeferredBlock<Block> CHANDELIER = decor("lustre_engrenagem", 15, Block.box(3, 1, 3, 13, 16, 13));
    public static final DeferredBlock<Block> NEON_CYAN = flat("neon_ciano", 12, Block.box(0, 6, 13, 16, 10, 16));
    public static final DeferredBlock<Block> NEON_RED = flat("neon_vermelho", 12, Block.box(0, 6, 13, 16, 10, 16));
    public static final DeferredBlock<Block> NEON_AMBER = flat("neon_ambar", 13, Block.box(0, 6, 13, 16, 10, 16));

    // Máquinas
    public static final DeferredBlock<Block> RADIO = standing("radio_valvulas", 7, Block.box(1, 0, 4, 15, 14, 13));
    public static final DeferredBlock<Block> TERMINAL = standing("terminal", 9, Block.box(1, 0, 3, 15, 15, 15));
    public static final DeferredBlock<Block> CLOCK = flat("relogio_engrenagem", 0, Block.box(0, 0, 14, 16, 16, 16));
    public static final DeferredBlock<Block> GAUGES = flat("painel_manometros", 0, WALL_THIN);
    public static final DeferredBlock<Block> PIPE = block("tubo_de_cobre",
            p -> new PipeBlock(p.sound(SoundType.COPPER).mapColor(MapColor.COLOR_ORANGE).noOcclusion()));

    // Objetos por sala
    public static final DeferredBlock<Block> RANK_D = standing("missao_d", 0, Block.box(0,0,0,16,16,16));
    public static final DeferredBlock<Block> RANK_C = standing("missao_c", 0, Block.box(0,0,0,16,16,16));
    public static final DeferredBlock<Block> RANK_B = standing("missao_b", 0, Block.box(0,0,0,16,16,16));
    public static final DeferredBlock<Block> RANK_A = standing("missao_a", 0, Block.box(0,0,0,16,16,16));
    public static final DeferredBlock<Block> RANK_S = standing("missao_s", 0, Block.box(0,0,0,16,16,16));
    public static final DeferredBlock<Block> DRILL_0 = standing("formacao_0", 0, Block.box(0,0,0,16,16,16));
    public static final DeferredBlock<Block> DRILL_1 = standing("formacao_1", 0, Block.box(0,0,0,16,16,16));
    public static final DeferredBlock<Block> DRILL_2 = standing("formacao_2", 0, Block.box(0,0,0,16,16,16));
    public static final DeferredBlock<Block> ROLLS = standing("nicho_rolos", 0, Block.box(0,0,0,16,16,16));
    public static final DeferredBlock<Block> SEALED_SAFE = standing("cofre_selado", 0, Block.box(0,0,0,16,16,16));
    public static final DeferredBlock<Block> SCROLL_OPEN = standing("rolo_aberto", 0, Block.box(0,0,0,16,2,16));
    public static final DeferredBlock<Block> VITALS = standing("monitor_pulso", 7, Block.box(0,0,0,16,12,16));
    public static final DeferredBlock<Block> KETTLE = standing("chaleira", 5, Block.box(0,0,0,16,13,16));
    public static final DeferredBlock<Block> INK = standing("tinteiro", 0, Block.box(0,0,0,16,7,16));
    public static final DeferredBlock<Block> TACTICS = standing("campo_tatico", 0, Block.box(0,0,0,16,7,16));

    // Academia
    public static final DeferredBlock<Block> SCHOOL_DESK = standing("bancada_escolar", 0, Block.box(0, 0, 0, 16, 16, 16));
    public static final DeferredBlock<Block> SCHOOL_BENCH = standing("banco_escolar", 0, Block.box(0, 0, 0, 16, 8, 16));
    public static final DeferredBlock<Block> NOTEBOOK = standing("caderno", 0, Block.box(0, 0, 0, 16, 2, 16));
    public static final DeferredBlock<Block> TEST = block("prova", p -> new com.projetoshinobi.block.ExamPaper(p.noOcclusion()));
    public static final DeferredBlock<Block> CHALK = standing("giz", 0, Block.box(0, 0, 0, 16, 3, 16));
    public static final DeferredBlock<Block> NOTICE = standing("avisos", 0, Block.box(0, 0, 0, 16, 16, 16));
    public static final DeferredBlock<Block> DIPLOMA = standing("diploma", 0, Block.box(0, 0, 0, 16, 16, 16));
    public static final DeferredBlock<Block> SCHEDULE = standing("turmas", 0, Block.box(0, 0, 0, 16, 16, 16));
    public static final DeferredBlock<Block> LOCKER = standing("escaninho", 0, Block.box(0, 0, 0, 16, 16, 16));
    public static final DeferredBlock<Block> KIT = standing("mostruario", 0, Block.box(0, 0, 0, 16, 16, 16));
    public static final DeferredBlock<Block> PACK = standing("bolsa", 0, Block.box(0, 0, 0, 16, 10, 16));
    public static final DeferredBlock<Block> MATS = standing("esteiras", 0, Block.box(0, 0, 0, 16, 13, 16));
    public static final DeferredBlock<Block> SPORT = standing("protetores", 0, Block.box(0, 0, 0, 16, 10, 16));
    public static final DeferredBlock<Block> PIGMENTS = standing("pigmentos", 0, Block.box(0, 0, 0, 16, 9, 16));
    public static final DeferredBlock<Block> TRAY = standing("bandeja", 0, Block.box(0, 0, 0, 16, 6, 16));
    public static final DeferredBlock<Block> DRIP = tall("soro", false, Block.box(1, 0, 4, 15, 16, 12));
    public static final DeferredBlock<Block> CURTAIN = tall("cortina_leito", false, Block.box(0, 0, 6, 16, 16, 11));
    public static final DeferredBlock<Block> PINE = tall("cavalete_pinheiro", false, Block.box(1, 0, 4, 15, 16, 12));
    public static final DeferredBlock<Block> SKETCH = tall("cavalete_estudo", false, Block.box(1, 0, 4, 15, 16, 12));
    public static final DeferredBlock<Block> BLANK = tall("cavalete_branco", false, Block.box(1, 0, 4, 15, 16, 12));
    public static final DeferredBlock<Block> PAPER_ART = standing("varal", 0, Block.box(0, 0, 0, 16, 16, 16));
    public static final DeferredBlock<Block> ROUTE = standing("mapa_aula", 0, Block.box(0, 0, 0, 16, 16, 16));
    public static final DeferredBlock<Block> GRID = block("janela_escola", p -> new net.minecraft.world.level.block.TransparentBlock(p.noOcclusion().sound(SoundType.GLASS)));
    public static final DeferredBlock<Block> CEILING = standing("forro_escola", 0, Block.box(0, 0, 0, 16, 16, 16));
    public static final DeferredBlock<Block> LEVEL1 = standing("andar_1", 0, Block.box(0, 0, 0, 16, 16, 16));
    public static final DeferredBlock<Block> LEVEL2 = standing("andar_2", 0, Block.box(0, 0, 0, 16, 16, 16));
    public static final DeferredBlock<Block> LEVEL3 = standing("andar_3", 0, Block.box(0, 0, 0, 16, 16, 16));

    // Móveis
    public static final DeferredBlock<Block> TABLE = block("chabudai", p -> new TableBlock(p.noOcclusion()));
    public static final DeferredBlock<Block> CUSHION_RED = standing("zabuton_vermelho", 0, Block.box(1, 0, 1, 15, 3, 15));
    public static final DeferredBlock<Block> CUSHION_BLUE = standing("zabuton_indigo", 0, Block.box(1, 0, 1, 15, 3, 15));
    public static final DeferredBlock<Block> PHONE = standing("telefone", 0, Block.box(0,0,2,16,9,14));
    public static final DeferredBlock<Block> TYPEWRITER = standing("datilografa", 0, Block.box(0,0,1,16,14,15));
    public static final DeferredBlock<Block> FAN = standing("ventilador", 0, Block.box(1,0,3,15,16,14));
    public static final DeferredBlock<Block> MISSIONS = standing("arquivo_missoes", 0, Block.box(0,0,0,16,16,16));
    public static final DeferredBlock<Block> PRESSURE = standing("central_pressao", 6, Block.box(0,0,1,16,16,15));
    public static final DeferredBlock<Block> VASE = standing("vaso_ameixeira", 0, Block.box(4,0,4,12,16,12));
    public static final DeferredBlock<Block> SHOGI = standing("shogi", 0, Block.box(0,0,0,16,3,16));
    public static final DeferredBlock<Block> PANORAMIC = block("vidro_panoramico",
            p -> new net.minecraft.world.level.block.TransparentBlock(p.noOcclusion().sound(SoundType.GLASS)));
    public static final DeferredBlock<Block> FOLDERS = standing("pastas", 0, Block.box(1, 0, 2, 15, 5, 13));
    public static final DeferredBlock<Block> BINDERS = standing("classificadores", 0, Block.box(1, 0, 5, 15, 8, 13));
    public static final DeferredBlock<Block> SEAL_DESK = standing("mesa_selo", 0, Shapes.block());
    public static final DeferredBlock<Block> CEDAR_DESK = standing("mesa_cedro", 0, Shapes.block());
    public static final DeferredBlock<Block> LEFT_DESK = standing("mesa_curva_e", 0, Shapes.block());
    public static final DeferredBlock<Block> RIGHT_DESK = standing("mesa_curva_d", 0, Shapes.block());
    public static final DeferredBlock<Block> IVORY_CHAIR = tall("cadeira_marfim", false, Block.box(1, 0, 1, 15, 16, 16));
    public static final DeferredBlock<Block> FILES = standing("processos", 0, Block.box(1, 0, 2, 15, 11, 15));
    public static final DeferredBlock<Block> STAMP = standing("carimbo", 0, Block.box(1, 0, 3, 15, 5, 14));
    public static final DeferredBlock<Block> DESK = standing("escrivaninha", 0, Shapes.block());
    public static final DeferredBlock<Block> CHAIR = standing("cadeira", 0,
            Shapes.or(Block.box(2, 0, 2, 14, 9, 14), Block.box(2, 9, 12, 14, 16, 14)));
    public static final DeferredBlock<Block> SOFA = standing("poltrona", 0,
            Shapes.or(Block.box(0, 0, 0, 16, 8, 16), Block.box(0, 8, 12, 16, 16, 16)));
    public static final DeferredBlock<Block> SCROLL_SHELF = block("estante_pergaminhos", p -> new StandingBlock(p, Shapes.block()));
    public static final DeferredBlock<Block> TANSU = block("tansu", p -> new StandingBlock(p, Shapes.block()));
    public static final DeferredBlock<Block> MEDICINE = block("armario_remedios", p -> new StandingBlock(p, Shapes.block()));
    public static final DeferredBlock<Block> TATAMI = block("tatame",
            p -> new DecorBlock(p.sound(SoundType.GRASS), Shapes.block()));

    // Enfeites
    public static final DeferredBlock<Block> BONSAI = standing("bonsai", 0, Block.box(3, 0, 4, 13, 14, 12));
    public static final DeferredBlock<Block> TEA = standing("jogo_de_cha", 0, Block.box(1, 0, 3, 15, 5, 13));
    public static final DeferredBlock<Block> STUDY = block("material_escolar", p -> new StandingBlock(p.noOcclusion().noCollision(), Block.box(2, 0, 3, 15, 3, 14)));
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

    /** Peça em pé, que desce quando está na mesa baixa ou em uma laje. */
    private static DeferredBlock<Block> standing(String id, int light, VoxelShape shape) {
        return block(id, p -> new StandingBlock(lit(p.noOcclusion(), light), shape));
    }

    /** Peça que se atravessa: fica na parede, no alto da porta ou em cima de uma mesa. */
    private static DeferredBlock<Block> flat(String id, int light, VoxelShape shape) {
        return block(id, p -> new DecorBlock(lit(p.noOcclusion().noCollision(), light), shape));
    }

    /** Peça de dois blocos: de parede, que se atravessa, ou em pé no chão. */
    private static DeferredBlock<Block> tall(String id, boolean wall, VoxelShape shape) {
        return block(id, p -> wall
                ? new TallDecorBlock(p.noOcclusion().noCollision(), shape) : new TallStandingBlock(p.noOcclusion(), shape));
    }

    private static DeferredBlock<Block> lantern(String id) {
        return block(id, p -> new ChochinBlock(p.noOcclusion().sound(SoundType.LANTERN).lightLevel(state -> 15)));
    }
}
