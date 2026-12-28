# Nomes e falas

O que já existe no jogo é editado direto no lugar dele:

- **Nomes próprios:** `src/main/resources/assets/projetoshinobi_nomes/lang/en_us.json`. Mude só o texto da direita. O
  Dalton escolhe os nomes, então mude só os que ele pedir. A placa quebra nomes longos em linhas, mas nomes curtos ficam melhores.
- **Falas e outros textos:** `src/main/resources/assets/projetoshinobi/lang/pt_br.json` (português) e `en_us.json`
  (inglês), sempre os dois, com as mesmas chaves. Cada morador tem um papel e três falas curtas.

Nas falas, nomes próprios entram por número, para acompanhar a lista:

| Marcador | Nome | Marcador | Nome |
| --- | --- | --- | --- |
| `%1$s` | vila | `%9$s` | clã do ferro |
| `%2$s` | líder | `%10$s` | clã da garça |
| `%3$s` | casa de lámen | `%11$s` | clã do bambu |
| `%4$s` | castelo do lago | `%12$s` | clã da aurora |
| `%5$s` | campo de treinamento | `%13$s` | torre |
| `%6$s` | termas | `%14$s` | mercado |
| `%7$s` | academia | `%15$s` | sede |
| `%8$s` | santuário | | |

Textos de personagens, missões ou lugares que **ainda não existem** ficam nesta pasta, em um arquivo `.md` por assunto,
até alguém criar a parte de código.
