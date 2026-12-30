# Diário

O registro mais novo fica em cima. Cada vez ganha um registro, feito por quem trabalhou, no mesmo pull request.
As regras estão no `AGENTS.md`.

**Vez de:** quem o Dalton chamar depois de juntar o pull request deste registro.

Modelo:

```
## AAAA-MM-DD, quem fez: assunto
Situação: em andamento | encerrado
- Feito:
- Falta:
- Não testado:
```

---

## 2026-12-30, Claude: Tsunade e Rock Lee
Situação: encerrado
- Feito: 0.1.23. Tsunade Senju fica no gabinete da mansão (M10), entre a mesa e a cadeira. Rock Lee fica no tatame do dojo da Academia (A04). As skins são os arquivos do Dalton, sem alteração. Cada um tem três falas novas, em português e inglês, e o nome está na lista de nomes.
- Feito: mundos V2 já criados também recebem os dois, uma vez, quando o jogador chega perto. Nenhum bloco muda. Para acrescentar outra pessoa assim, use `NEWCOMERS` em `Residents.java`.
- Conferido: `verificar_entregas.py`, build, GameTest e cliente em português, sem shaders. Em mundo novo, os dois apareceram no lugar e disseram as três falas. Em um mundo criado na 0.1.22, os dois chegaram. Ao reabrir o mundo novo ninguém ficou duplicado, e a Tsunade, retirada de propósito, não voltou.
- Feito: 0.1.24. A pedido do Dalton, a líder na lista de nomes passou de Mestra Toriha para Tsunade. A troca vale para todas as falas e também para a líder da vila anterior (Akarigawa), que mantém a aparência antiga.
- Falta: a vila anterior não recebe os dois moradores novos.
- Não testado: shaders, multiplayer, falas em inglês dentro do jogo e o computador do Dalton. A troca do nome da líder passou por verificador, build e GameTest, sem abrir o jogo.

## 2026-12-29, ChatGPT: reforma da Academia Ninja
Situação: encerrado
- Feito: 0.1.22, etapa 11 em uma entrega. A01–A13, anexos, mezanino, pátio e corredores. 27 blocos, 72 lugares numerados no exame. Mantidos os símbolos, a fachada principal, as placas e a mansão. [Guia dos ambientes](docs/mundo/salas.md#academia-na-versão-0122).
- Conferido: verificador, build, GameTest, cliente em português na seed 260190 e cópia da 0.1.21. Percursos em sobrevivência pelas entradas, corredores, escadas e mezanino, sem pular. A atualização alterou 3.992 blocos e repetiu com zero. Dos 38.546 estados comparados, só seis blocos de solo sob o muro sul diferiram entre grama e terra. Capturas de dia e de noite fora do repositório.
- Falta: equipamentos e provas são decorativos. A12 passou de 135 lugares para 72, considerar na futura integração de NPCs. O GameTest da vila antiga ainda avisa sobre guardas e arquivista.
- Não testado: fabricação manual, multiplayer, shaders e rotinas de navegação dos NPCs.

## 2026-12-29, ChatGPT: identidade das onze salas da mansão
Situação: encerrado
- Feito: versão 0.1.21, etapa 10. M01 a M11 ganharam detalhes por função, incluindo murais D a S, arquivo, leitura, enfermaria e formação tática. São 15 blocos decorativos. Veja [salas](docs/mundo/salas.md#salas-da-etapa-10). A divisória da escada recebe as estantes e a lousa em MansionAccess.
- Conferido: verificar_entregas.py, build, GameTest e cliente em português sem shaders. Em cópia da 0.1.20 o comando atualizou 350 blocos, preservou as quatro pinturas e voltou a zero. Os 35.069 estados registrados na região da mansão bateram com o mundo novo na seed 260190. Galeria externa com 22 imagens.
- Falta: as peças não têm interação. A Academia não mudou. O GameTest da vila antiga passou com avisos sobre a posição de guardas e arquivista. As receitas antigas das duas pontas de mesa são espelhadas e podem competir. Nenhuma das novas usa esses padrões.
- Não testado: fabricação manual, multiplayer e shaders.

## 2026-12-29, ChatGPT: móveis e gravuras da mansão
Situação: encerrado
- Feito: 0.1.20, etapa 9. Sete novos blocos com receitas e quatro pinturas originais na mansão. As duas cartas usam a planta V2 e as quinze regiões da seed 260190. As conexões da carta regional são ilustrativas. Consulte [as salas e os centros das pinturas](docs/mundo/salas.md#gravuras-e-móveis-da-etapa-9). O gerador de decoração agora importa moveis.py e gravuras.py.
- Conferido: verificar_entregas.py, build, GameTest, cliente em português sem shaders, mundo novo e cópia da 0.1.19. O comando de interiores atualizou 72 blocos e instalou quatro quadros, depois retornou zero nos dois contadores. Os estados dos 34.963 blocos registrados na região da mansão coincidiram nas duas leituras. A galeria foi verificada fora do repositório.
- Falta: as peças são decorativas. A revisão sala por sala e a Academia continuam para outras tarefas. Espere a mansão carregar antes de atualizar um mundo anterior para evitar duplicar quadros no início do login.
- Não testado: servidores com vários jogadores, shaders e fabricação manual das sete receitas.

## 2026-12-29, ChatGPT: gabinete e antessala da mansão
Situação: encerrado
- Feito: 0.1.19, etapa 8. Gabinete M10 com mesa de cinco módulos, insígnia da mansão, cadeira clara, processos e janela panorâmica. Antessala M11 com atendimento, espera e portas duplas. A escada da etapa 7 continua acessível. Dez blocos novos com receitas. Consulte [as coordenadas](docs/mundo/salas.md) antes de editar.
- Conferido: verificar_entregas.py, build, GameTest e cliente em português na seed 260190. Em mundo novo e cópia da 0.1.18 o jogador em sobrevivência parou na porta fechada e chegou à área de atendimento com as folhas abertas. A atualização retirou as dez molduras originais e mudou 2.026 blocos. Na repetição mudou zero. As leituras dos 5.164 blocos na faixa do gabinete coincidiram entre o novo e o atualizado.
- Falta: a cadeira é decorativa. Os ambientes M01 a M09 continuam para outras tarefas. Para atualizar a construção antiga, consulte /vila interiores e use /vila interiores confirmar.
- Não testado: multiplayer, shaders e todas as variações de personalização do painel em saves antigos.

## 2026-12-29, ChatGPT: acessos da mansão
Situação: encerrado
- Feito: versão 0.1.18, etapa 7. Três caixas de escada com retorno em U, portais, sete placas de direção, saídas cobertas e quatro galerias. O quadro da M08 e as carteiras mudaram para ficarem de frente um para o outro, a mesa de M06 recuou e a escada de M05 tem divisória. A chegada de M10 fica a oeste. As rotas e os limites estão em [salas.md](docs/mundo/salas.md).
- Conferido: verificar_entregas.py, build, GameTest e cliente em português sem shaders. Em mundo novo e numa cópia da 0.1.17, simulei o movimento do jogador em sobrevivência sem saltar pelas sete subidas e pelas quatro galerias. Na cópia, a prévia e a execução de /vila interiores indicaram 5.338 mudanças, a repetição deu zero. Entre 21.168 posições com blocos em pelo menos uma das duas leituras na faixa de circulação, só diferiu o bloco de diamante colocado para testar a preservação.
- Falta: reforma da mobília do gabinete e antessala dependem da próxima tarefa. Manter os portais e passagens livres. O comando para saves antigos compara bloco a bloco. Uma intervenção no meio de um lance pode deixar a passagem incompleta.
- Não testado: shaders, multiplayer, descidas automatizadas ou todos os layouts de mundos personalizados.

## 2026-12-29, Claude: peças que encostam sozinhas na mesa baixa
Situação: encerrado
- Feito: versão 0.1.17, no mesmo pull request. O Dalton avisou que os objetos ainda flutuavam na 0.1.16, e estava certo: a peça sabia que estava na mesa, mas `gerar_decoracao.py` gravava só o desenho da altura normal. Eu não tinha visto isso nas fotos.
- Feito: agora é uma propriedade das peças (`apoio`, em `Support.java`). Toda peça que fica em pé mede o topo do bloco de baixo e desce até a mesa baixa ou a laje. Vale para quem coloca à mão, para comandos e quando o bloco de baixo muda. As lanternas de papel também param em mesas e lajes. O que já estava no mundo se acerta quando o lugar carrega, sem comando.
- Conferido: `verificar_entregas.py`, que agora compara cada modelo com o apoio, build e runGameTestServer. No cliente, coloquei como jogador 12 tipos de peça sobre a mesa baixa e sobre uma laje e olhei as fotos com MakeUp. Também abri um mundo da 0.1.15 e um da 0.1.16.
- Atenção: nos testes com Iris e MakeUp, o jogo fechou algumas vezes com "Missing sampler Sampler1", na hora de desenhar os olhos de uma aranha, que são do próprio Minecraft. Uma aranha sozinha não repetiu o erro. A causa não foi encontrada.
- Falta: blocos do próprio Minecraft, como o vaso de flor, continuam na altura normal sobre a mesa baixa. A melhoria dos interiores fica com o ChatGPT.
- Não testado: computador do Dalton, BSL, multiplayer e servidor dedicado com jogadores.

## 2026-12-28, Claude: correções da decoração, com as fotos do Dalton
Situação: encerrado
- Feito: versão 0.1.16, no mesmo pull request. Só mexi no que eu tinha criado. Nas luzes, as faces de duas partes ocupavam o mesmo plano e piscavam com shaders: agora `gerar_decoracao.py` separa essas faces em todas as peças. O que fica sobre a mesa baixa desce até o tampo. Mesas baixas vizinhas viram uma só, com pés nas pontas. As folhas do biombo se emendam em zigue-zague.
- Feito: em M05, um leito meu tinha apagado dois degraus da escada. Tirei o leito e os degraus voltaram. Tirei as lanternas encaixadas nos corrimãos da mansão, três carteiras de M08 que ficavam sobre o vão, o biombo e o gaveteiro soltos de M02 e os pedaços curtos de neon nas paredes curvas.
- Em um mundo já decorado com a 0.1.15, use `/vila interiores confirmar` para receber as correções. O jogo reconhece a mobília antiga e só troca o que ninguém mexeu.
- Conferido: verificar_entregas.py, build e runGameTestServer. No cliente, com Iris, Sodium e os shaders MakeUp 9.6b e Complementary Reimagined r5.10.1, mundo da 0.1.15, mundo da etapa 5 e mundo novo. Nos três, a repetição do comando mudou zero blocos.
- Para o ChatGPT, já existia antes da decoração: na mansão, a abertura das escadas tem só três blocos de comprimento e a borda do piso fica baixa sobre os degraus. Em M05, a escada nasce dentro da fileira de leitos e a cabeceira desse vão ficou sem leito. Ao lado de M08 há um vão aberto entre as torres.
- Falta: a melhoria dos interiores fica com o ChatGPT, como o Dalton pediu. Leia antes a seção "Trocar a mobília" em [salas.md](docs/mundo/salas.md).
- Não testado: computador do Dalton, BSL, multiplayer e servidor dedicado com jogadores.

## 2026-12-28, Claude: interiores da mansão e da Academia
Situação: encerrado
- Feito: versão 0.1.15, etapa 6 da V2, por cima das placas do ChatGPT. Refiz a mobília, a luz e o acabamento de M01 a M10 e de A01 a A13, mais corredores e escadas. A função de cada sala, os andares e as placas continuam iguais. As salas de aula A02 e A03 mantêm os degraus e a posição das carteiras. Em A06, a mesa foi para o fundo, de frente para quem entra. Coloquei corrimão nos vãos dos andares, apoio embaixo das escadas da Academia e fechei os buracos das passagens da torre nos dois pisos de cima.
- Feito: 35 blocos de decoração originais, em estilo retrofuturista japonês, com aba própria no criativo e receita. Servem para as próximas construções. Veja `ModBlocks.java` e `tools/gerar_decoracao.py`.
- Em mundos V2 que já existem: `/vila interiores` mostra quantos blocos mudariam e `/vila interiores confirmar` instala. Só muda o que ainda está como a construção original deixou.
- Conferido: verificar_entregas.py, build e runGameTestServer. No cliente, um mundo novo, com fotos de todos os ambientes, e uma cópia da etapa 5: 10.526 blocos trocados, 2 mantidos, zero na repetição, e um bloco de diamante posto antes continuou no lugar. Em uma análise dos blocos, todo o piso livre das 23 salas é alcançado andando, sem pular. A luz média à noite subiu, por exemplo, de 0,4 para 9,5 em A01 e de 0,5 para 9,4 em A06.
- Falta: alguns cantos ainda têm luz entre 2 e 5 (A02, A03 e M04). O resto da vila continua com os interiores antigos.
- Não testado: servidor dedicado com jogadores, multiplayer, computador do Dalton, blocos novos com Iris, Sodium ou shaders, leitura visual em inglês, fabricação das receitas à mão e vila antiga (Akarigawa) aberta na 0.1.15.

## 2026-12-28, ChatGPT: sinalização interna da mansão e da Academia
Situação: encerrado
- Feito: versão 0.1.14, etapa 5 da V2. Instalei 39 placas para 23 ambientes. Use [o índice de salas](docs/mundo/salas.md) para localizar cada ambiente antes de decorar. Registre os códigos que alterar. A decoração e as paredes foram preservadas.
- Conferido: verificar_entregas.py, build e GameTest. No Minecraft com a seed 260190, conferi seis acessos visualmente e validei as coordenadas, códigos, chaves de tradução e cera das 39 placas no save. Em uma cópia da etapa 4, ocupei um ponto com um bloco de diamante. A prévia contou 38 posições livres, a instalação colocou 38 e a repetição colocou zero. Conferi o bloco e as 38 placas no save.
- Falta: em mundos V2 anteriores, consulte `/vila placas` e use `/vila placas confirmar` se quiser instalar. A decoração fica para a próxima tarefa.
- Não testado: leitura visual em inglês, servidor dedicado com jogadores e reformas que tenham mudado a função das salas.

## 2026-12-28, Claude: Mundo Ninja com seed fixa
Situação: encerrado
- Feito: versão 0.1.13. Tipo de mundo "Mundo Ninja", já escolhido na tela de criar mundo, sempre com a seed 260190. As quatro etapas do ChatGPT são construídas sozinhas nele, sem o argumento `plantaV2`, que saiu. Teuchi, Iruka, Izumo e os oito ninjas foram colocados na vila nova. O save guarda a etapa da planta. As construções do ChatGPT entraram sem mudança.
- Conferido: verificar_entregas.py, build e GameTest. No cliente, dois mundos novos com a mesma seed, o mesmo nascimento e as mesmas construções. De 23,8 milhões de blocos comparados, 738 diferiram: 732 de grama ou terra, que mudam sozinhas, e 6 isolados que não identifiquei. Ao reabrir, um bloco colocado continuou lá e nenhuma moldura se repetiu. Um mundo feito com a main anterior abriu normal, e um mundo de tipo Padrão com outra seed ainda recebe a vila antiga.
- Falta: muralha, portões, demais bairros e moradores. Falas de Teuchi, Izumo e alguns ninjas ainda citam lugares da vila anterior. Os letreiros das lojas são imagens e não seguem a lista de nomes.
- Não testado: servidor dedicado rodando de verdade (só a leitura do `server.properties`), multiplayer e o computador do Dalton.

## 2026-12-28, ChatGPT: entrega conjunta ao Claude
Situação: encerrado
- Feito: quatro etapas no mesmo PR, com [guia de integração](docs/mundo/README.md), planta interativa, altimetria, subsolo, ruas, vielas e coordenadas. As notas de trabalho local abaixo descrevem o estado antes deste envio.
- Conferido: arquivos da planta, 58 pontos, 15 regiões, caminhos nos dados do save e 16 molduras em cada uma das quatro lojas. Build, cliente e GameTest da 0.1.12 conforme a entrada a seguir.
- Falta: Claude vai definir a seed 260190 ao criar o mundo e ajustar a seleção da V2. Ela ainda é optativa. Preservar saves existentes.
- Não testado: seleção automática, ainda não implementada, e multiplayer.

## 2026-12-28, ChatGPT: primeiros quarteirões da planta V2
Situação: encerrado
- Feito: prévia optativa 0.1.12 para seed 260190. Streets usa coordenadas locais da planta, contorna os pátios e mantém o eixo central. Hospital, sete imóveis marcados na V2 e 58 prédios comuns. Ampliei o platô até Z 560 e atrasei o início da subida da avenida para encaixar as lojas. Atlas de quatro letreiros gerado em pixel art, independente da arte do Dalton.
- Conferido: verificar_entregas.py, build, GameTest padrão, mundos novos no Minecraft e reabertura de uma cópia da etapa 03. Arquivos de teste, prints e mundo ficam fora do repositório.
- Falta: concluir os bairros e as conexões externas, detalhar os interiores e integrar os moradores, missões e serviços. Os estabelecimentos são cenários. Sem publicação.
- Não testado: multiplayer, servidor dedicado com jogadores e instalação em outro computador.

## 2026-12-28, ChatGPT: escarpa, placas e ampliação da Academia
Situação: encerrado
- Feito: prévia optativa 0.1.11 da planta V2. Esculpi os cinco rostos na escarpa, acrescentei construções cenográficas na rocha e substituí os traços das placas por um atlas próprio gerado em pixel art. A Academia ganhou pátio com balanço, muros parciais, dojo, almoxarifado, salas especializadas e atendimento na torre. A disposição adapta a seção Locais da Wiki Naruto e combina épocas. O arquivo de símbolos do Dalton foi preservado.
- Conferido: build, verificar_entregas.py, GameTest padrão, duas gerações da seed 260190 e uma cópia da etapa 02 no cliente. Capturas locais. A etapa antiga conserva as construções.
- Falta: restante da vila e sistemas de jogo. Balanço, trilha na montanha, casas da escarpa e atendimento de missões são cenográficos. Sem publicação.
- Não testado: multiplayer, servidor dedicado com jogadores e instalação externa.

## 2026-12-28, ChatGPT: monumento, Academia e gabinete da planta V2
Situação: encerrado
- Feito: prévia 0.1.10. Cinco Hokages em níveis distintos, torre e seis salas em degraus, gabinete com mesa, janelas e emblemas. As partes fora das fotos são interpretações. Mapas em molduras guardam os letreiros. A geração continua opcional na seed 260190.
- Conferido: verificar_entregas.py, build, GameTest padrão, dois mundos novos no cliente e reabertura de uma cópia da prévia 0.1.9. Conferidos os prints, as bancadas e pontos de passagem no save. A prévia antiga manteve as construções.
- Falta: bairros, muralha, população e restante da planta. Para ver a nova construção use um mundo novo. Alteração local, sem publicação.
- Não testado: servidor dedicado com jogadores, multiplayer e instalação em outro computador.

## 2026-12-28, ChatGPT: primeira etapa da planta V2
Situação: encerrado
- Feito: prévia optativa 0.1.9 no mundo normal novo de seed 260190. Falésia com cinco relevos originais, mansão em escala real sem giro, Academia com salas e pátio, avenida e viaduto. Veja a ativação no README. Código de captura fora do mod de distribuição.
- Conferido: verificar_entregas.py, build, GameTest padrão e dois mundos novos no cliente de desenvolvimento. Capturas e conferência de passagem em pontos do save. A versão padrão segue disponível.
- Falta: bairros, muralha, moradores e restante da planta. A versão de estudo não substitui automaticamente vilas antigas.
- Não testado: migração de um mundo antigo, servidor dedicado, multiplayer e instalação em outro computador.

## 2026-12-28, Claude: preparar o projeto para dois colaboradores
Situação: encerrado
- Feito: guia (`AGENTS.md`), este diário, pastas de `entregas/` e o conferidor `tools/verificar_entregas.py`. Nada muda
  no jogo, que continua na versão 0.1.8.
- Falta: o Dalton vai preencher a lista de nomes. Até lá, os nomes atuais são provisórios.
- Não testado: o mod em servidor dedicado e com vários jogadores.

## 2026-12-28, Claude: resumo das versões 0.1.0 a 0.1.8
Situação: encerrado
- Feito: vila inicial, luz corrigida ao criar o mundo, nomes longos em duas linhas nas placas, Teuchi, Iruka e Izumo com
  as skins do Dalton, oito ninjas de rua, símbolo de clã no distrito da aurora, sede administrativa e a mansão
  que o Dalton fez com o ChatGPT, do lado de fora do portão leste (pull requests 1 a 5).
- Falta, na mansão: ela foi copiada como veio e tem defeitos conhecidos. Dois grupos de vidro soltos nos cantos da frente,
  telhado do prédio central entrando no térreo das alas, nenhuma porta, parede escura atrás da cadeira do líder e barris
  vazios.
- Falta, no jogo: missões, promoções e virar líder. Os balcões e o quadro da sede já têm lugar para isso.
