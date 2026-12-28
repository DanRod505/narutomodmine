# Projeto Shinobi

Mod ninja para **Minecraft 26.1.2** com **NeoForge** (26.1.2.130 ou mais novo). Nome provisório.

Ao criar um mundo, o jogador nasce em uma vila ninja original, murada, com cerca de 340 blocos de lado:
torre-lanterna na praça, castelo do líder em uma ilha, casa de lámen, termas que curam, campo de treinamento,
academia, hospital, santuário, mercado e quatro distritos de clã. Os moradores andam pelas ruas e conversam
(botão direito).

A primeira abertura do mundo demora mais, porque a vila é construída antes de o jogador entrar.

## Trocar os nomes

Todos os nomes próprios (vila, líder, clãs, lugares e personagens) ficam em um só arquivo, uma linha para cada:

`src/main/resources/assets/projetoshinobi_nomes/lang/en_us.json`

Placas, falas e nomes sobre os personagens leem dessa lista, inclusive em mundos já criados.
O nome do próprio mod fica em `gradle.properties` (`mod_name`).

## Comandos (precisa de permissão de operador)

- `/vila ir`: leva até a entrada da vila.
- `/vila construir`: constrói a vila em um mundo antigo que ainda não tem uma. Ela substitui o terreno que
  estiver no lugar escolhido, então faça uma cópia do mundo antes.

## Desenvolver

- `./gradlew runClient` abre o jogo com o mod.
- `./gradlew build` gera o `.jar` em `build/libs`.
- `python3 tools/gerar_skins.py` redesenha as skins dos moradores (precisa do Pillow).
  As de Teuchi, Iruka e Izumo foram feitas pelo Dalton e o script não mexe nelas.
- `python3 tools/aplicar_simbolo.py` leva o símbolo de clã feito pelo Dalton (`tools/arte/simbolo_aurora.png`) para os
  estandartes, os painéis e as costas dos moradores do distrito da aurora. Rode depois de `gerar_skins.py`.
- `python3 tools/gerar_ninjas.py` monta os ninjas de rua com as roupas dessas skins e outros rostos.

O Gradle baixa o Java 25 sozinho.
