# Mundo do Projeto Shinobi · integração da planta V2

**Versão 0.1.22 • Minecraft Java 26.1.2 • NeoForge 26.1.2.130 • Overworld normal • seed decimal 260190**

As quatro primeiras etapas de Konoha foram feitas na 0.1.12. Desde a 0.1.13 elas são construídas sozinhas em todo mundo novo do tipo **Mundo Ninja**, que já vem escolhido e usa sempre esta seed.

## Como ver no jogo

1. Execute `./gradlew runClient` na raiz e crie um mundo sem mudar o tipo. A construção inicial leva de um a dois minutos.
2. O jogador nasce na avenida em **464, 98, 543**, olhando para norte. `/vila ir` volta a esse ponto. Para a vista geral use `/gamemode spectator` e `/tp @s 464 181 599 180 22`.
3. A etapa 5 acrescenta placas à mansão e à Academia. Consulte o [índice de ambientes](salas.md) antes de decorar. Mundos anteriores não recebem etapas automaticamente. Para adicionar somente as placas em uma V2 existente, consulte `/vila placas` e instale com `/vila placas confirmar`.
4. A etapa 6 decora e ilumina os interiores da mansão e da Academia. Em uma V2 existente, consulte `/vila interiores` e instale com `/vila interiores confirmar`.
5. A etapa 7 reorganiza os acessos da mansão. A escada principal fica atrás da recepção, no lado oeste do arquivo. Use o mesmo comando de interiores em uma V2 antiga. Confira as [rotas e os cuidados para reformar](salas.md#circulação-da-mansão).
6. A etapa 8 substitui a mesa de mapas do gabinete (M10) pela de cedro e cria a antessala (M11). No piso Y 125, entre pelo portal oeste e vire à esquerda depois do balcão. As duas folhas de carvalho escuro abrem separadamente. Para inspecionar em modo espectador, use `/tp @s 468.7 126 445.5 -90 5.5`.
7. A etapa 9 traz [móveis, mapas e gravuras da mansão](salas.md#gravuras-e-móveis-da-etapa-9). A prévia e a instalação usam os comandos de interiores da etapa 6. Os mapas são pinturas fixas com dados da planta V2.
8. A etapa 10 diferencia [as onze salas da mansão](salas.md#salas-da-etapa-10) com móveis próprios. Use os mesmos comandos de interiores para atualizar uma cópia de um mundo anterior.

9. A etapa 11 reúne a [reforma da Academia](salas.md#academia-na-versão-0122). Aplique pela atualização de interiores. A fachada e as placas existentes ficam nas posições anteriores.

## Mapa do mundo

O [levantamento de 15 regiões](regioes.csv) usa X e Z absolutos. As cinco âncoras principais são pontos de planejamento. A altura na tabela é uma amostra do terreno natural, anterior ao nivelamento.

| Região | X | Z | Terreno central observado | Situação |
|---|---:|---:|---|---|
| Konoha | 464 | 416 | Planície na encosta | Eixo norte e primeiro bairro |
| Suna | -5536 | 1088 | Deserto | Reserva |
| Iwa | -1792 | -1568 | Picos rochosos | Reserva |
| Kumo | 2816 | 64 | Bosque de altitude | Reserva |
| Kiri | 3072 | 7232 | Planície próxima de floresta e rio | Reserva |

O campo Lado de 704 na primeira linha mede a janela da pesquisa inicial. Para construir Konoha vale a **V2 de 1.024 × 1.024**. Para a Floresta da Morte, a V2 reserva a entrada do Campo 44 em X 846, Z 793. O ponto distante em X -2496, Z 448 é uma alternativa de bioma do levantamento, sem conexão implementada.

## Planta e coordenadas

Abra [planta.html](planta.html) no navegador após baixar ou clonar **a pasta inteira**. As imagens são locais. O GitHub mostra o código do HTML. Para consulta direta há [superfície](v2surface.jpg), [altimetria](v2height.jpg), [subsolo](sub.jpg) e [58 pontos planejados](konoha.csv). Os CSV usam ponto e vírgula e UTF-8.

- A planta cobre X de -48 a 975 e Z de -96 a 927 inclusive. Norte fica no topo, leste em +X e sul em +Z.
- A origem de projeto é `NorthAxis.BASE = (464, 97, 416)`. Para converter um deslocamento local some 464 a X, 97 a Y e 416 a Z. O piso central em Y 97 deixa os pés em Y 98. Recalcule a cota em encostas, viadutos e demais regiões.
- [vias.json](vias.json) contém dois conjuntos, ruas e vielas. Cada entrada agrupa a polilinha de pares locais [x, z] e a largura planejada em blocos. Há curvas fracionárias. Os CSV já estão em coordenadas absolutas.
- Os arquivos da planta são referências de projeto. O jogo executa o código Java. O primeiro anel desvia dos prédios existentes, a avenida sobe depois do platô comercial e os acessos da escola preservam o pátio. A planta também mostra construções futuras.

| Local | X | Z | O que existe nesta prévia |
|---|---:|---:|---|
| Monumento | 464 | 325 | Cinco relevos, escarpa e elementos cenográficos |
| Mansão | 464 | 440 | Entrada sul, pátio e gabinete. Reservar X 396–532 e Z 384–496 |
| Academia | 349 | 416 | Torre, salas, dojo, almoxarifado e balanço |
| Hospital | 579 | 414 | Três volumes e interior básico |
| Praça | 464 | 519 | Conexão entre o eixo principal e os bairros |
| Yakiniku Q | 381 | 494 | Restaurante |
| Casa da Sakura | 556 | 491 | Volume residencial inicial |
| Loja de doces | 548 | 516 | Loja |
| Ichiraku | 441 | 539 | Fachada e balcão |
| Ferramentas ninja | 488 | 539 | Loja |
| Floricultura | 521 | 546 | Loja |
| Apartamento do Naruto | 415 | 551 | Volume residencial inicial |

Além desses pontos há 58 prédios comuns e a avenida até Z 813. A muralha completa, os distritos, o subsolo e as outras vilas ainda são planos. Teuchi, Iruka, Izumo e os oito ninjas já moram aqui. Os demais moradores, comércio, cura e missões da vila anterior ainda precisam de integração.

## Como a seed fixa funciona

- **Tipo de mundo.** `data/projetoshinobi/worldgen/world_preset/mundo_ninja.json` é uma cópia do tipo normal. A seed e a chave do tipo ficam em [NinjaWorld.java](../../src/main/java/com/projetoshinobi/village/NinjaWorld.java).
- **Criação no cliente.** Os mixins em `client/mixin` deixam o tipo já escolhido e aplicam a seed antes de qualquer terreno ser gerado. Ao trocar de tipo, a seed volta a ser livre.
- **Servidor dedicado.** `DedicatedServerPropertiesMixin` faz o mesmo com o `level-type` de um `server.properties` novo.
- **Escolha da vila.** `VillageEvents.onServerStarted` chama `NinjaWorld.matches`: seed certa, gerador e biomas normais. O save não guarda o tipo, então um mundo Padrão com essa seed também vale. Os dois construtores nunca rodam no mesmo mundo.
- **Etapa no save.** `VillageData` guarda `eixo_norte` e, desde a 0.1.13, `etapa_v2`. Ao terminar uma etapa nova, aumente `NorthAxis.STAGE`. O campo permite que uma atualização futura saiba o que cada mundo tem.
- **Moradores.** [Residents.java](../../src/main/java/com/projetoshinobi/village/Residents.java) lista cada um com coordenadas locais. Ao crescer a cidade, acrescente ali.
- **Ainda sem tratamento.** O limite de `NorthAxis.contains`, que impede monstros, cobre só o trecho construído. As termas da V2 ainda não existem.

## Arquitetura da construção

O [pacote village](../../src/main/java/com/projetoshinobi/village/) concentra a geração. [NorthAxis.java](../../src/main/java/com/projetoshinobi/village/NorthAxis.java) carrega as áreas norte e sul, ajusta o terreno, chama os construtores em ordem e solicita iluminação ao final. A área carregada inclui margens de transição. O limite de `contains` é menor e não protege toda a planta futura.

| Componente | Responsabilidade |
|---|---|
| Monument | Altura da encosta, rocha e esculturas |
| ImportedMansion e Office | Posicionamento do esquema existente e adaptação do gabinete |
| Academy | Prédios, interiores e pátio com origem local X -115 |
| Interiors, MansionInterior e AcademyInterior | Móveis, luz e acabamento dos interiores, aplicados por cima da construção |
| Decorator | Ferramentas de decoração: parede, tapete, corrimão, neon, noren e luz |
| Streets | Traçado viário, reservas, lojas, hospital e preenchimento com aleatoriedade de seed fixa |
| Plaques | Conversão dos dois atlas PNG em mapas bloqueados e molduras |

Para ampliar a cidade, reserve primeiro os lotes institucionais e os acessos. Modificar a ordem de sorteios em Streets pode deslocar os prédios comuns em mundos novos. Ao crescer além dos limites atuais, revise as áreas de geração, nivelamento, iluminação e proteção juntas. Mantenha a paleta de reboco claro, madeira, telhados coloridos, volumes cilíndricos e caixas d’água. Preserve a vista da montanha a partir da avenida e o espaço das placas na frente das lojas.
