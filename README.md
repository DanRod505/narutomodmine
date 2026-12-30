# Projeto Shinobi

Mod ninja para **Minecraft 26.1.2** com **NeoForge** (26.1.2.130 ou mais novo). Nome provisório.

Em mundos de tipo Padrão, o jogador nasce em uma vila ninja original, murada, com cerca de 340 blocos de lado:
torre-lanterna na praça, sede administrativa de três andares com subsolo e terraço, castelo em uma ilha,
casa de lámen, termas que curam, campo de treinamento, academia, hospital, santuário, mercado e quatro distritos
de clã. Os moradores andam pelas ruas e conversam (botão direito).

A primeira abertura do mundo demora mais, porque a vila é construída antes de o jogador entrar.

## Mundo Ninja: a seed fixa

A tela de criar mundo já abre com o tipo **Mundo Ninja** escolhido. Ele usa o terreno normal do jogo, sempre com a seed `260190`, e o campo da seed fica travado. Assim a vila e tudo o que vier depois ficam nas mesmas coordenadas em qualquer mundo novo.

- O jogador nasce na avenida, em X 464, Y 98, Z 543. O comando `/vila ir` volta a esse ponto.
- O que já existe: monumento, mansão, Academia, hospital, praça, avenida, sete imóveis marcados na planta e 58 prédios comuns. Os estabelecimentos são cenográficos. Teuchi, Iruka, Izumo e os oito ninjas já moram lá, a Tsunade fica no gabinete da mansão e o Rock Lee no dojo da Academia.
- O que falta: muralha, portões, demais bairros, termas e outros moradores. Algumas falas ainda citam lugares da vila anterior.
- Um mundo de tipo Padrão com a seed `260190` também recebe esta vila. Nos outros tipos de mundo e nas outras seeds continua valendo a vila anterior, a Akarigawa.
- Mundos que já existem não mudam, a não ser por moradores novos, que chegam quando o jogador passa pelo lugar deles.
- Em servidor dedicado, um `server.properties` novo já vem com `level-type=projetoshinobi:mundo_ninja`. Em um arquivo que já existe, troque essa linha antes de criar o mundo.

Coordenadas, planta interativa e próximas etapas: [guia do mundo](docs/mundo/README.md). Veja também o [índice de salas da mansão e da Academia](docs/mundo/salas.md) com os códigos das placas, pisos e coordenadas.

## Trocar os nomes

Todos os nomes próprios (vila, líder, clãs, lugares e personagens) ficam em um só arquivo, uma linha para cada:

`src/main/resources/assets/projetoshinobi_nomes/lang/en_us.json`

Placas, falas e nomes sobre os personagens leem dessa lista, inclusive em mundos já criados.
O nome do próprio mod fica em `gradle.properties` (`mod_name`).

## Blocos de decoração

São 35 blocos originais que misturam Japão antigo e máquinas: lanternas de papel, luminárias de válvula, neon, rádio,
terminal, escrivaninha, tatame, biombo, bonsai e outros. Ficam na aba **Projeto Shinobi: decoração** do criativo e têm receita.

## Comandos (precisa de permissão de operador)

- `/vila ir`: leva até a entrada da vila.
- `/vila construir`: constrói a vila em um mundo antigo que ainda não tem uma. Ela substitui o terreno que
  estiver no lugar escolhido, então faça uma cópia do mundo antes.
- `/vila interiores`: em um Mundo Ninja que já existe, mostra quantos blocos da mansão e da Academia podem receber a
  decoração nova (`/vila interiores confirmar`). O que alguém já mudou fica como está. Mundos novos já nascem decorados.
- `/vila sede`: explica como construir a sede em uma vila antiga cujo terreno mudou (`/vila sede confirmar`).

Vilas criadas antes da versão 0.1.7 ganham a sede sozinhas, na avenida leste, se o quarteirão ainda estiver como a
vila foi criada. Se houver qualquer mudança ali, nada é alterado e o jogo avisa.

A mansão do lado de fora do portão leste vem de um arquivo do Dalton
(`src/main/resources/data/projetoshinobi/construcoes/mansao.schem`), copiado como está. Vilas novas já nascem com ela.
Nas anteriores à versão 0.1.8, `/vila mansao` explica o que será apagado e `/vila mansao confirmar` constrói.

## Desenvolver

Quem for trabalhar no projeto, pessoa ou assistente, começa pelo [AGENTS.md](AGENTS.md) e pelo [DIARIO.md](DIARIO.md).

- `./gradlew runClient` abre o jogo com o mod.
- `./gradlew build` gera o `.jar` em `build/libs`.
- `python3 tools/verificar_entregas.py` confere construções, imagens, nomes e falas.
- `python3 tools/gerar_skins.py` redesenha as skins dos moradores (precisa do Pillow).
  As de Teuchi, Iruka, Izumo, Tsunade e Rock Lee foram feitas pelo Dalton e o script não mexe nelas.
- `python3 tools/aplicar_simbolo.py` leva o símbolo de clã feito pelo Dalton (`tools/arte/simbolo_aurora.png`) para os
  estandartes, os painéis e as costas dos moradores do distrito da aurora, e
  o símbolo da vila (`tools/arte/simbolo_vila.png`) para a sede. Rode depois de `gerar_skins.py`.
- `python3 tools/gerar_decoracao.py` redesenha os blocos de decoração, com modelos, receitas e nomes (precisa do Pillow).
- `python3 tools/gerar_ninjas.py` monta os ninjas de rua com as roupas dessas skins e outros rostos.

O Gradle baixa o Java 25 sozinho.
