# Construções

Cada construção tem dois arquivos com o mesmo nome, em minúsculas, sem acento e sem espaço:
`ponte-do-lago.schem` e `ponte-do-lago.json`.

## O arquivo .schem

- Formato **Sponge versão 2** (`Version: 2`, com `Palette` e `BlockData`), compactado em gzip. A versão 3 não é lida.
- Ordem dos blocos em `BlockData`: `x + z * Width + y * Width * Length`, cada número em varint.
- `x` cresce para leste, `z` cresce para o sul, `y` cresce para cima. **A frente fica para o sul**, no lado de `z` maior.
- Tamanho para caber na muralha: até **80 x 80** de lado, até **64** camadas acima do chão e até **6** do chão para baixo.
  Prefira até 40 x 40: não sobra terreno livre de 80 x 80, então algo como isso substitui uma parte da vila.
  Maior do que isso só fora da muralha, com o ok do Dalton e `"fora_da_muralha": true` na ficha.
- Só blocos comuns do Minecraft **26.1.2**. A lista completa, com as propriedades, está em `tools/blocos-26.1.2.txt`.
  Atenção aos nomes que mudaram: `chain` agora é `iron_chain`.
- Escreva as propriedades de escadas, portas, lajes, cercas e vidros (`facing`, `half`, `shape`, `north`...). O mod copia
  os blocos como estão, e o jogo não corrige as ligações.
- O arquivo não leva quadros, suportes, animais, texto de placa nem itens de baú. Descreva-os em `observacoes`, e quem
  integrar os coloca por código.

## A ficha .json

```json
{
  "nome": "Ponte do lago",
  "autor": "ChatGPT, a pedido do Dalton",
  "lugar": "Sobre o rio, ao sul da praça",
  "tamanho": [21, 12, 9],
  "frente": "sul",
  "camada_do_chao": 1,
  "entrada": [10, 1, 8],
  "comodos": ["passagem coberta", "mirante"],
  "observacoes": "Placa com o nome da vila no arco do sul."
}
```

- `tamanho`: largura (x), altura (y) e comprimento (z).
- `camada_do_chao`: a camada, contando de 0, que fica no nível da rua. O que está abaixo dela fica enterrado.
- `entrada`: o bloco de chão, na camada do chão, onde o jogador pisa ao entrar. Os dois blocos acima dele ficam livres.

## O que olhar antes de entregar

A primeira construção recebida em `.schem` teve estes problemas:

- blocos de vidro soltos no ar, sem parede;
- telhado de um prédio atravessando o térreo do prédio vizinho;
- nenhuma porta;
- 137 x 113 blocos, grande demais para a muralha;
- um bloco com nome de versão antiga.

O conferidor encontra os nomes, o tamanho, a falta de portas e os blocos soltos. Telhado atravessado, sala sem luz,
sala sem entrada e escada que exige pulo só se veem olhando camada por camada.

## O que já existe na vila

Coordenadas da vila (`x`, `z`), de 0 a 351. Casas ocupam os dois lados das ruas.

| Lugar | De | Até |
| --- | --- | --- |
| Praça e torre-lanterna (centro em 176, 200) | 154, 178 | 198, 222 |
| Castelo do lago | 162, 95 | 190, 121 |
| Sede administrativa | 250, 145 | 292, 195 |
| Casa de lámen | 155, 229 | 165, 243 |
| Academia | 116, 206 | 142, 220 |
| Hospital | 198, 226 | 220, 238 |
| Pousada | 186, 236 | 194, 246 |
| Santuário | 176, 20 | 204, 55 |
| Termas | 226, 54 | 275, 97 |
| Campo de treinamento | 36, 106 | 117, 189 |
| Clã do bambu | 84, 48 | 105, 79 |
| Clã da garça | 301, 118 | 322, 152 |
| Clã do ferro | 295, 208 | 316, 242 |
| Clã da aurora | 38, 212 | 59, 246 |
| Arrozal | 72, 268 | 104, 294 |
| Jardim memorial | 268, 270 | 284, 291 |
| Mercado | 110, 244 | 144, 261 |
| Mansão, fora da muralha | 366, 132 | 478, 268 |
