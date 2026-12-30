# Guia para quem trabalha neste projeto

Este arquivo vale para qualquer assistente (ChatGPT, Claude, Gemini ou outro) e para pessoas. Leia inteiro antes de começar.
Fale com o Dalton e com quem colabora com ele em português do Brasil, em linguagem simples.

## O projeto

Mod ninja, inspirado em Naruto, para **Minecraft 26.1.2** com **NeoForge**. O nome é provisório: Projeto Shinobi.
O jogador nasce em uma vila grande e original, com moradores que andam e conversam. O mapa é nosso: construções,
nomes e textos são feitos para este projeto. O `README.md` descreve o que já existe no jogo.

## Quem faz o quê

Não há divisão fixa. **O Dalton decide, a cada vez, quem faz e o que faz.** Quem está na vez pode construir, desenhar,
escrever, integrar no mod, programar e testar. Faça o que ele pediu nesta vez, por inteiro, e nada além.

Hoje colaboram: o Dalton, com o ChatGPT e o Claude, e um amigo dele, com o Gemini. A tarefa do amigo também é
combinada com o Dalton. Se um pedido sair dela, como mudar a vila ou uma mecânica principal, confirme com o Dalton antes.

## Um de cada vez

Nunca há dois mudando o repositório ao mesmo tempo. O `DIARIO.md` diz de quem é a vez.

**Ao começar:**

1. Atualize a `main` e leia a parte de cima do `DIARIO.md`.
2. Se o último registro não estiver encerrado, ou se houver pull request aberto de outra pessoa, pare e pergunte ao
   Dalton. Não continue por cima do trabalho dela.
3. Crie um ramo novo a partir da `main`, com quem fez e o assunto, como `chatgpt/ponte-do-lago` ou
   `gemini/comidas`.

**Ao terminar:**

1. Rode as conferências da seção "Testar".
2. Escreva um registro no alto do `DIARIO.md`: o que foi feito, o que falta, o que não foi testado.
3. Envie tudo para o GitHub e abra **um** pull request para a `main`, com o que mudou e como foi testado.
4. Avise o Dalton. **Só ele decide quando juntar.** A vez passa depois disso, quando ele disser para quem.

**Fora da vez** dá para adiantar o que não muda o repositório: desenhar texturas, escrever listas e falas, planejar.
Guarde no seu computador e não abra pull request até o Dalton passar a vez.

**Quem não é dono do repositório** trabalha em uma cópia (fork) na própria conta do GitHub. Antes de cada vez, clique em
**Sync fork** na `main` da cópia. O pull request sai do ramo da cópia para a `main` de `DanRod505/narutomodmine`.

Nunca envie direto para a `main`, nunca force o histórico e nunca apague o ramo de outra pessoa.

## Onde fica cada coisa

| Pasta ou arquivo | O que é |
| --- | --- |
| `entregas/` | Material pronto que ainda não entrou no jogo. Cada pasta tem um `LEIA-ME.md` com o formato |
| `src/main/java/com/projetoshinobi/village/` | A vila. `VillageLayout` é a planta; `Landmarks`, `Buildings` e `Headquarters` são as construções |
| `src/main/java/com/projetoshinobi/registry/ModBlocks.java` | Blocos de decoração. Aparência, receita e nome saem de `tools/gerar_decoracao.py` |
| `src/main/java/com/projetoshinobi/npc/` | Moradores. `NpcLook` lista cada um |
| `src/main/resources/assets/projetoshinobi_nomes/lang/en_us.json` | Lista única de nomes próprios |
| `src/main/resources/assets/projetoshinobi/lang/` | Falas e outros textos, em `pt_br.json` e `en_us.json` |
| `src/main/resources/assets/projetoshinobi/textures/` | Skins, quadros e estandartes |
| `src/main/resources/data/projetoshinobi/construcoes/` | Construções `.schem` que já estão no jogo |
| `docs/` | Explicações mais longas, por assunto |
| `tools/` | Scripts que geram texturas e conferem as entregas |

## Construir

Há dois jeitos. Pergunte ao Dalton se ele não disser qual prefere.

- **Em código**, com a classe `Frame`, como em `Landmarks.java`. É o melhor para o que fica dentro da vila: placas,
  moradores e estandartes entram junto, e a construção gira sozinha para o lado da rua.
- **Em arquivo `.schem`**, feito fora do jogo. O formato está em `entregas/construcoes/LEIA-ME.md`.

Cuide para que toda sala tenha entrada, luz e altura para andar, para que as escadas subam sem pulo, e para que
nada fique solto no ar.

## Criar itens, comidas e conquistas

O passo a passo, com os formatos da 26.1.2, está em `docs/itens-e-conquistas.md`.

## Integrar na vila

- Coordenadas da vila: `x` cresce para leste, `z` cresce para o sul, de 0 a 351. `y = 0` é o chão e `y = 1` é onde se
  pisa. A muralha é um octógono de raio 168 em volta de (176, 176).
- Uma construção desenhada em código ganha um lote em `VillageLayout.landmarks()`. Lotes não podem se cruzar.
- **Não mude a ordem dos sorteios** (`random`) em `VillageLayout`. Um sorteio a mais muda casas e árvores de lugar, e as
  vilas antigas deixam de ser reconhecidas. Veja como `houses()` trata o terreno da sede.
- Para um `.schem`, use `ImportedMansion.java` como exemplo. Ele lê o Sponge versão 2, gira e nivela o terreno. Tamanho,
  entrada e camada do chão são constantes daquela mansão, então adapte para o arquivo novo.
- Ao integrar, mova o `.schem` e a ficha de `entregas/construcoes/` para
  `src/main/resources/data/projetoshinobi/construcoes/`.
- **Mundos antigos:** nunca apague o que o jogador construiu. Mude um mundo antigo sozinho só se o terreno estiver
  intacto; senão, crie um comando com confirmação, como `/vila sede confirmar`.
- Morador novo com skin: textura em `textures/entity/npc/<id>.png`, uma entrada depois de `TEUCHI` em `NpcLook`, o nome
  na lista de nomes, e o papel mais três falas nos dois arquivos de idioma.
- Nome próprio nunca vai escrito em placa, fala ou código. Crie a chave na lista de nomes e em `Names.java`. Nas falas,
  use `%1$s`, `%2$s` e assim por diante, na ordem de `Names.DIALOGUE_ARGS`. Um nome novo entra no fim dessa ordem.

## Testar

Rode da raiz do projeto. O Gradle baixa o Java 25 e o Minecraft na primeira vez, então precisa de internet.

| Comando | O que confere |
| --- | --- |
| `python3 tools/verificar_entregas.py` | Construções, imagens, nomes e falas. Também roda sozinho em cada pull request |
| `./gradlew build` | Se o mod compila. O `.jar` sai em `build/libs` |
| `./gradlew runGameTestServer` | Se o mod carrega em um servidor sem erros |
| `./gradlew runClient` | O jogo aberto com o mod. Sem tela, use `LIBGL_ALWAYS_SOFTWARE=1 xvfb-run ./gradlew runClient` |

Para tirar fotos sem tela, um código temporário pode criar o mundo, levar o jogador ao lugar e salvar a captura. Ele não
vai para o repositório.

Mudou algo que se vê? Olhe no jogo, em um mundo novo e, se mexer na vila, em um mundo da versão anterior. Se não der
para testar alguma coisa, **diga isso** no diário e no pull request. Nunca diga que testou sem ter testado.

Quando a mudança vai para o jogo do Dalton, aumente `mod_version` em `gradle.properties`.

## Não mexer sem o Dalton pedir

- Skins de Teuchi, Iruka, Izumo, Tsunade e Rock Lee e os símbolos em `tools/arte/`: são arquivos do Dalton. Use como estão, sem redesenhar.
- Nomes que o Dalton escolheu na lista de nomes.
- Uniforme dos ninjas desta vila: colete verde, espiral vermelha no braço, bandana sem símbolo. Só a roupa por baixo do
  colete muda de cor.
- `mod_id`, versões do Minecraft e do NeoForge, e chaves que já existem nos arquivos de idioma.
- A mansão e a sede, a não ser que o pedido seja sobre elas.

## Nunca colocar no repositório

- Mapas, construções, skins, imagens ou código de outras pessoas sem permissão escrita. Isso inclui o mapa antigo que
  está no computador do Dalton: parece ser de outro autor, com direitos reservados.
- Senhas, chaves de acesso ou dados pessoais. O repositório é público.
- Arquivos `.jar`, mundos salvos e a pasta `build/`.
