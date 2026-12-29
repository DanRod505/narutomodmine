# Projeto Shinobi

Mod ninja para **Minecraft 26.1.2** com **NeoForge** (26.1.2.130 ou mais novo). Nome provisório.

Ao criar um mundo, o jogador nasce em uma vila ninja original, murada, com cerca de 340 blocos de lado:
torre-lanterna na praça, sede administrativa de três andares com subsolo e terraço, castelo em uma ilha,
casa de lámen, termas que curam, campo de treinamento, academia, hospital, santuário, mercado e quatro distritos
de clã. Os moradores andam pelas ruas e conversam (botão direito).

A primeira abertura do mundo demora mais, porque a vila é construída antes de o jogador entrar.

## Prévia da planta V2

[Guia do mundo, planta interativa e integração da seed 260190](docs/mundo/README.md)

O primeiro trecho da planta de 1.024 × 1.024 ocupa a encosta norte e a avenida. A geração é opcional para não trocar a vila completa por uma construção em andamento. No cliente de desenvolvimento, use `./gradlew runClient -PplantaV2` e crie um mundo **novo**, de tipo normal e seed `260190`. Fora do Gradle, o argumento da JVM é `-Dprojetoshinobi.plantaV2=true`. Não é necessário para reabrir um save que já tem o trecho.

- A base local de `NorthAxis` está em X 464, Y 97, Z 416. O jogador nasce na avenida. O comando `/vila ir` volta a esse ponto.
- A mansão usa o mesmo arquivo, com a entrada para sul e centro em X 464, Z 440. A Academia fica em X 349, Z 416. A avenida chega a Z 813.
- Na prévia 0.1.12, o eixo central inclui o entorno da Academia, as ruas comerciais da praça e a ala do hospital. Os lotes prioritários usam as coordenadas da planta V2 e os prédios comuns são distribuídos com semente fixa. O primeiro anel contorna os pátios existentes. Os estabelecimentos são cenográficos. No norte, os cinco relevos se integram à escarpa. A Academia tem duas salas em degraus no térreo, salas especializadas nos andares superiores, torre administrativa, dojo, almoxarifado e balanço no pátio. A planta combina ambientes de épocas diferentes. O gabinete fica no piso superior da mansão. Os símbolos usam mapas em molduras. Para ver as mudanças da construção, gere um mundo novo. Os prédios já podem ser visitados, mas os moradores e sistemas da vila anterior ainda não foram transferidos para este traçado.
- A primeira abertura inclui a geração de terreno e iluminação. O mundo fica identificado no save. Nenhuma atualização automática da sede antiga é aplicada à prévia.

## Trocar os nomes

Todos os nomes próprios (vila, líder, clãs, lugares e personagens) ficam em um só arquivo, uma linha para cada:

`src/main/resources/assets/projetoshinobi_nomes/lang/en_us.json`

Placas, falas e nomes sobre os personagens leem dessa lista, inclusive em mundos já criados.
O nome do próprio mod fica em `gradle.properties` (`mod_name`).

## Comandos (precisa de permissão de operador)

- `/vila ir`: leva até a entrada da vila.
- `/vila construir`: constrói a vila em um mundo antigo que ainda não tem uma. Ela substitui o terreno que
  estiver no lugar escolhido, então faça uma cópia do mundo antes.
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
  As de Teuchi, Iruka e Izumo foram feitas pelo Dalton e o script não mexe nelas.
- `python3 tools/aplicar_simbolo.py` leva o símbolo de clã feito pelo Dalton (`tools/arte/simbolo_aurora.png`) para os
  estandartes, os painéis e as costas dos moradores do distrito da aurora, e
  o símbolo da vila (`tools/arte/simbolo_vila.png`) para a sede. Rode depois de `gerar_skins.py`.
- `python3 tools/gerar_ninjas.py` monta os ninjas de rua com as roupas dessas skins e outros rostos.

O Gradle baixa o Java 25 sozinho.
