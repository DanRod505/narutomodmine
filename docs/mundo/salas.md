# Índice de ambientes · Mundo Ninja

Cada placa tem um código permanente. M identifica a mansão e A identifica a Academia. O mesmo código em dois acessos indica um único ambiente. Use o código ao registrar mudanças no diário.

## Antes de decorar

1. Localize o código na entrada e confirme a altura do piso. As coordenadas são absolutas na seed 260190. A coluna das placas indica o bloco da placa, não um ponto de teleporte.
2. As faixas indicam áreas de referência. Confira as paredes curvas, estantes, passagens e escadas no jogo antes de editar. Evite preencher a caixa inteira de uma sala ou de uma torre. Preserve as placas e seus suportes.
3. Móveis, luz e acabamento ficam em [MansionInterior.java](../../src/main/java/com/projetoshinobi/village/MansionInterior.java) e [AcademyInterior.java](../../src/main/java/com/projetoshinobi/village/AcademyInterior.java), com um método por sala. Eles trabalham em um rascunho, e [Interiors.java](../../src/main/java/com/projetoshinobi/village/Interiors.java) só troca no mundo o bloco que ainda está como a construção original deixou. Paredes, andares e escadas continuam em [Academy.java](../../src/main/java/com/projetoshinobi/village/Academy.java), [Office.java](../../src/main/java/com/projetoshinobi/village/Office.java) e no esquema da mansão.
4. Se mover um acesso, atualize [RoomSigns.java](../../src/main/java/com/projetoshinobi/village/RoomSigns.java), os dois idiomas e esta tabela. Não recicle códigos.

## Trocar a mobília

- Uma sala pode ser refeita no método dela. Quem preferir construir direto em `Academy` ou `Office` deve tirar o método da sala em `MansionInterior` ou `AcademyInterior`, para as duas mobílias não se misturarem.
- Não ponha móveis sobre degraus, nem no caminho deles. As peças em pé descem sozinhas até a mesa baixa ou a laje que estiver embaixo (propriedade `apoio`, em `Support.java`). Uma peça nova desse tipo usa `standing(...)` em `ModBlocks` e entra em `STANDING`, no gerador.
- Mundos já decorados só recebem a troca porque `Interiors.RELEASED` lista o que cada versão pôs. A lista de cada uma fica em `data/projetoshinobi/interiores/<versão>.gz`. Ao publicar outra mobília, acrescente a lista dela. O formato está em `Interiors.released()`: nomes dos blocos e, para cada bloco diferente da construção original, a posição a partir de `NorthAxis.BASE` e o número do nome.

## Instalação

Novos mundos da V2 recebem as placas durante a construção. Em um save V2 anterior, um operador pode consultar `/vila placas` e executar `/vila placas confirmar`. O comando não reconstrói prédios nem move móveis. Ele ignora locais ocupados, placas existentes e paredes incompatíveis. A etapa original do save continua registrada. Os códigos identificam a distribuição da etapa 4 em diante. Em versões mais antigas ou reformadas, confira a planta antes de confirmar.

## Circulação da mansão

Desde a etapa 7, [MansionAccess.java](../../src/main/java/com/projetoshinobi/village/MansionAccess.java) fecha os vãos originais e constrói as escadas depois da mobília. As coordenadas abaixo são pontos de partida no mundo, na altura dos pés. Olhe para leste, suba, vire à esquerda no patamar e volte para oeste. O lance seguinte começa do mesmo lado da torre. A porta na cobertura abre para oeste.

| Torre | X | Z de partida | Y dos pés, incluindo a cobertura | Destino |
|---|---:|---:|---|---|
| Central | 458 | 434 | 98 → 111 → 126 → 140 | Conselho, gabinete e terraço |
| Oeste | 423 | 429 | 98 → 111 → 121 | Biblioteca, sala de aula e terraço |
| Leste | 493 | 429 | 98 → 111 → 121 | Enfermaria, descanso e terraço |

- Mantenha livres os patamares e o acesso pelo oeste. No gabinete, o jogador chega a oeste da mesa. Reserve a passagem sob o portal até a frente da mesa, incluindo a área de giro das portas.
- As galerias entre as torres ficam em X 438–444 e 484–490, com passagem em Z 431–435 nos pisos Y 97 e 110. As sete placas de escada são direcionais, além dos códigos de sala.
- Em um mundo existente, consulte `/vila interiores` antes de usar `/vila interiores confirmar`. A prévia conta os blocos de interiores, sem as placas adicionais. O comando inclui a decoração de versões anteriores nos dois edifícios. Ele não altera a etapa registrada no save. Em áreas personalizadas, faça uma cópia antes e inspecione os lances depois. A comparação é por bloco e não garante uma escada completa se algum trecho já foi editado.

## Mansão

| Código | Ambiente | Piso Y | Placas X, Y, Z | Referência |
|---|---|---:|---|---|
| M01 | Recepção | 97 | 458, 99, 477 / 470, 99, 471 / 454, 99, 441 | Entrada sul e balcão central. X 454–474, Z 440–476. |
| M02 | Espera | 97 | 452, 99, 451 / 476, 99, 451 | Poltronas laterais. X 446–453 e 475–482, Z 451–462. |
| M03 | Balcões de missões | 97 | 444, 99, 439 / 484, 99, 439 | Mesas laterais. X 439–449 e 479–489, Z 438–448. |
| M04 | Biblioteca | 97 | 445, 99, 430 / 439, 99, 435 | Torre oeste, estantes e leitura. X 416–438, Z 416–442. |
| M05 | Enfermaria | 97 | 483, 99, 430 / 489, 99, 435 | Torre leste com leitos. X 489–512, Z 416–446. |
| M06 | Arquivo | 97 | 455, 99, 424 / 473, 99, 424 | Estantes ao norte das escadas. X 451–477, Z 423–425. |
| M07 | Conselho | 110 | 454, 112, 438 / 474, 112, 440 | Mesa central e assessoria. X 445–483, Z 439–462. |
| M08 | Sala de aula | 110 | 445, 112, 430 / 439, 112, 435 | Torre oeste, quadro e bancos. X 420–438, Z 420–442. |
| M09 | Descanso | 110 | 483, 112, 430 / 489, 112, 435 | Torre leste, mesa e sofás. X 491–507, Z 420–442. |
| M10 | Gabinete | 125 | 459, 127, 443 / 472, 127, 429 / 476, 127, 432 | X 461–481, Z 437–454. Mesa em X 474, Z 443–447. Cadeira em X 476, Z 445. |
| M11 | Antessala e secretaria | 125 | 459, 127, 438 | X 450–459, Z 436–454. Balcão a oeste, espera ao sul e acesso pela porta dupla em X 460, Z 444–445. |

### M10 e M11 na versão 0.1.19

A escada da etapa 7 desemboca na antessala. Mantenha livre o caminho em X 456 e a entrada da sala em Z 444–445. A mesa está voltada para oeste, com o selo no centro, duas partes retas e duas pontas curvas. A cadeira é decorativa. A insígnia vem da metade inferior do atlas original de placas, empacotado por `packDesk` durante o build.

Em saves antigos, faça uma cópia antes de usar `/vila interiores confirmar`. A atualização retira as molduras do painel antigo quando posição, orientação e cores dos mapas bloqueados conferem com o original. Mapas diferentes e molduras personalizadas podem deixar resíduos da mesa antiga. Não remova a base de referência em `Office.build` sem atualizar a comparação dos saves. Para reconstruir os modelos e receitas, use `python tools/gerar_decoracao.py` com Pillow instalado.

### Gravuras e móveis da etapa 9

As pinturas são entidades do Minecraft. Os pontos a seguir são os centros nas paredes, em coordenadas absolutas. Deixe livres a superfície atrás e a frente dos quadros. Todas as obras estão voltadas para o sul.

| Sala | Pintura | Centro X, Y, Z | Largura × altura |
|---|---|---|---|
| M01 | Planta da vila | 464, 102, 442 | 7 × 5 |
| M07 | Carta das quinze regiões | 464, 115, 440 | 9 × 5 |
| M10 | Lua sobre os cedros | 464, 130, 437 | 7 × 3 |
| M10 | A ponte das caldeiras | 473, 130, 437 | 7 × 3 |

A planta usa as vias de superfície de `vias.json` e os primeiros 30 pontos de `konoha.csv`. A carta usa os 15 pontos de `regioes.csv` da seed 260190, com escala independente em cada eixo. Os pontos vermelhos são as cinco vilas principais. As linhas, cores do relevo e vegetação são ilustrações. Não representam estradas já construídas nem distâncias de viagem.

- M01 recebe o telefone de disco, a máquina de escrever e o ventilador. M03 recebe os fichários de missões, máquinas e ventiladores.
- A central de pressão fica em M07. O shogi aparece em M09 e M10. O vaso de ameixeira aparece em M09, M10 e M11. O gabinete tem um telefone lateral. A secretaria recebe fichário, ventilador e máquina de escrever.
- Todas as peças são decorativas. Os sete blocos ficam na aba de decoração e têm receitas. As pinturas são instaladas por `MansionArt`. Espere a mansão carregar perto do jogador antes de executar a atualização. Usar `/vila interiores confirmar` novamente repõe quadros removidos se as paredes estiverem livres e compatíveis.
- Para regenerar as artes, texturas e modelos, execute `python tools/gerar_decoracao.py` com Pillow. O script importa `gravuras.py` e `moveis.py`. As texturas das pinturas usam 32 pixels por bloco.

### Salas da etapa 10

Na versão 0.1.21 os objetos têm função visual. O cofre não guarda itens e o mural não distribui missões. Os cinco ranks e os três trechos de lousa são blocos independentes. A arte e os modelos ficam em `tools/salas.py`, importado pelo gerador de decoração.

| Sala | Referência para edições |
|---|---|
| M01 | Carimbo e pastas de protocolo ao lado do telefone central. |
| M02 | Tatames e chaleira em cada ilha de espera. |
| M03 | Murais nos dois balcões, em Z 440. De oeste a leste, D, C, B, A e S em Y 101. Preservar Z 441–442 atrás das cadeiras. |
| M04 | Pergaminhos abertos, pincéis e tinta nas mesas de leitura. |
| M05 | Monitores de pulso junto às cabeceiras e na bancada de atendimento. |
| M06 | Nichos de rolos e cofres lacrados nas estantes em Z 423. |
| M07 | Maquete no centro da mesa e pergaminhos dos dois lados. |
| M08 | O exercício de formação integra a divisória em MansionAccess, X 427–429, Y 113, Z 430. A maquete fica na mesa do professor. |
| M09 | Chá e partida de shogi sobre o tatame. |
| M10 | Pincéis e rolo aberto nas pontas da mesa, preservando o selo central. |
| M11 | Estojo no balcão e cofres na estante sul. |

## Academia na versão 0.1.22

A etapa 11 atualiza A01–A13, corredores, pátio e anexos ao mesmo tempo. Em uma cópia de um mundo V2 antigo, espere a região carregar. Como operador, confira `/vila interiores` antes de aplicar `/vila interiores confirmar`. O comando verifica o conjunto da mansão e da Academia. Se houver alterações manuais, confira os blocos preservados. Não execute uma reconstrução da vila para decorar. Conserve os manifestos de versões anteriores.

- As coordenadas locais de `AcademyInterior` somam (349, 97, 416) no mundo. Os lances centrais sobem ao norte. Os recuos ao lado do guarda-corpo ocupam Z 392–401 nos pisos superiores. Não instalar armários salientes nos retornos. As barras nas placas de andar indicam os pisos 1, 2 e 3.
- A02 e A03 mantêm sete patamares com 3 + 5 + 3 lugares cada. A02 tem quadro livre e janelas à direita de quem olha do quadro para a turma. A03 recebe o exercício. Não pendurar luminárias na linha de visão.
- A04 mantém a subida ao mezanino em X 379–380. A05 guarda ferramentas pequenas e A08 recebe material esportivo. A10 tem três leitos e duas passagens entre as divisórias. A11 conserva o orbe.
- Em A12, os grupos começam em X 327, 333 e 339. Cada fileira começa em Z 391 + 3 × índice, com índice de 0 a 5. Os dois corredores internos passam por X 331–332 e X 337–338. Cada prova recebe em `ExamPaper.SEAT` o número 1 a 72, de oeste a leste e depois de norte a sul. O zero é a folha avulsa. Os números são visuais e não atribuem NPCs aos lugares. A13 usa quatro variantes de cavalete.
- Para regenerar os 27 blocos, execute `python tools/gerar_decoracao.py` com Pillow. O gerador chama `tools/escola.py`. A folha de prova tem modelo multipart com dois dígitos sobrepostos à base nos três apoios. As salas não implementam mecânica de exames ou missões.

## Academia

No prédio retangular, a ala oeste ocupa X 325–344 e a leste X 354–373. Nos pisos de aula e exames, Z 386–410. No piso intermediário, a metade norte usa Z 386–396 e a sul Z 398–410. Preserve o corredor e a escada entre as alas. A torre fica ao sul do corredor, centrada em X 349, Z 423.

| Código | Ambiente | Piso Y | Placas X, Y, Z | Referência |
|---|---|---:|---|---|
| A01 | Recepção de missões | 97 | 346, 99, 434 / 352, 99, 411 | Torre central, térreo. Balcões dos dois lados da entrada. |
| A02 | Sala de aula Oeste | 97 | 346, 99, 390 | Sala em degraus, ala oeste. |
| A03 | Sala de aula Leste | 97 | 352, 99, 390 | Sala em degraus, ala leste. |
| A04 | Dojo | 97 | 364, 99, 438 / 366, 99, 446 | Anexo leste. X 366–380, Z 430–458. Manter escada e mezanino. |
| A05 | Ferramentas ninja | 97 | 331, 99, 432 / 329, 99, 437 | Anexo oeste. X 318–329, Z 430–439. |
| A06 | Diretoria | 110 | 346, 112, 411 | Torre central. Mesa ao fundo, de frente para a entrada, estantes e sofás. |
| A07 | Sala dos professores | 110 | 346, 112, 390 | Oeste, metade norte. |
| A08 | Armazém | 110 | 352, 112, 390 | Leste, metade norte. Materiais esportivos. |
| A09 | Entrevistas | 110 | 346, 112, 403 | Oeste, metade sul. |
| A10 | Enfermaria | 110 | 352, 112, 403 | Leste, metade sul. Leitos e divisórias. |
| A11 | Sala dos jounin | 123 | 346, 125, 411 | Torre central, mesa com orbe. |
| A12 | Exames chuunin | 123 | 346, 125, 390 / 346, 125, 403 | Prova escrita, ala oeste. |
| A13 | Sala de artes | 123 | 352, 125, 390 / 352, 125, 403 | Ateliê, ala leste. |
