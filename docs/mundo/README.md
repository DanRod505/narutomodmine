# Mundo do Projeto Shinobi · integração da planta V2

**Entrega 0.1.12 • Minecraft Java 26.1.2 • NeoForge 26.1.2.130 • Overworld normal • seed decimal 260190**

O PR entrega quatro etapas da construção de Konoha. A escolha automática da seed é a próxima tarefa do Claude. Hoje a seed sozinha não ativa o bairro. A vila anterior continua como padrão.

## Como reproduzir agora

1. Execute `./gradlew runClient -PplantaV2` na raiz. No PowerShell use `.\gradlew.bat runClient -PplantaV2`. Num perfil instalado, use o argumento de JVM `-Dprojetoshinobi.plantaV2=true` no processo que hospeda o mundo.
2. Crie um mundo **novo**, tipo normal, seed `260190`, com geração de estruturas ligada. Para inspecionar, habilite comandos. Aguarde a mensagem de eixo norte pronto no log. A construção inicial carrega terreno e recalcula iluminação.
3. Confira `/seed` e use `/vila ir` com permissão. O jogador deve chegar à avenida em **464, 98, 543**, olhando para norte. Use `/gamemode spectator` e `/tp @s 464 181 599 180 22` para a vista geral.
4. Salve e reabra sem o argumento. A marca persistida mantém o traçado. Uma construção anterior não recebe as novas quadras automaticamente. Use uma cópia para testar saves existentes.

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

Além desses pontos há 58 prédios comuns e a avenida até Z 813. A muralha completa, os distritos, o subsolo e as outras vilas ainda são planos. Moradores, comércio, cura e missões da vila anterior ainda precisam de integração.

## Para o Claude implementar a seed fixa

1. **Criação do mundo.** Aplique `260190L` às opções de geração antes de criar o Overworld e de gerar o primeiro chunk. Considere separadamente o cliente integrado e o servidor dedicado. Preserve as opções de mundos existentes e os mundos especiais de testes. Não tente mudar a seed em `ServerStartedEvent`, quando parte do terreno já existe.
2. **Seleção da construção.** Em [VillageEvents.java](../../src/main/java/com/projetoshinobi/village/VillageEvents.java), revise a condição de `onServerStarted`. Hoje ela exige origem ausente, tempo zero, propriedade da prévia, seed correta e gerador `NoiseBasedChunkGenerator`. Essa classe sozinha não garante o preset normal. Ao tornar a V2 padrão nos mundos novos do mod, substitua a dependência da propriedade e mantenha uma decisão explícita sobre o gerador. Se só fixar a seed, o caminho alternativo ainda chama `findSite` e cria a vila antiga.
3. **Persistência.** Chame `NorthAxis.build(level)` uma vez, depois `data.markNorthAxis()`, defina o respawn em `NorthAxis.SPAWN` com yaw 180 e raio zero. Nunca execute os dois construtores no mesmo mundo. [VillageData.java](../../src/main/java/com/projetoshinobi/village/VillageData.java) lê `eixo_norte` como falso se ausente. O marcador também evita a segunda mansão e atualizações legadas da sede. Ele não distingue as quatro etapas. Planeje um campo de versão antes de qualquer migração futura.
4. **Sistemas.** Revise posições de NPCs, comandos, limites de proteção e termas antes de reaproveitar deslocamentos de `VillageLayout`. O traçado novo tem outra origem e tamanho. A marca da V2 desativa a verificação das termas antigas. Não remova o caminho legado dos saves antigos.
5. **Aceite.** Crie dois mundos novos com a seleção automática e confirme seed, spawn, entradas e coordenadas iguais. Reabra após alterar um bloco e verifique que a alteração sobreviveu e as molduras não duplicaram. Reabra uma cópia da vila antiga e uma da prévia. Teste servidor dedicado e jogador novo. Rode `python tools/verificar_entregas.py` e `./gradlew build runGameTestServer`. O GameTest padrão não valida visualmente a V2.

## Arquitetura da construção

O [pacote village](../../src/main/java/com/projetoshinobi/village/) concentra a geração. [NorthAxis.java](../../src/main/java/com/projetoshinobi/village/NorthAxis.java) carrega as áreas norte e sul, ajusta o terreno, chama os construtores em ordem e solicita iluminação ao final. A área carregada inclui margens de transição. O limite de `contains` é menor e não protege toda a planta futura.

| Componente | Responsabilidade |
|---|---|
| Monument | Altura da encosta, rocha e esculturas |
| ImportedMansion e Office | Posicionamento do esquema existente e adaptação do gabinete |
| Academy | Prédios, interiores e pátio com origem local X -115 |
| Streets | Traçado viário, reservas, lojas, hospital e preenchimento com aleatoriedade de seed fixa |
| Plaques | Conversão dos dois atlas PNG em mapas bloqueados e molduras |

Para ampliar a cidade, reserve primeiro os lotes institucionais e os acessos. Modificar a ordem de sorteios em Streets pode deslocar os prédios comuns em mundos novos. Ao crescer além dos limites atuais, revise as áreas de geração, nivelamento, iluminação e proteção juntas. Mantenha a paleta de reboco claro, madeira, telhados coloridos, volumes cilíndricos e caixas d’água. Preserve a vista da montanha a partir da avenida e o espaço das placas na frente das lojas.
