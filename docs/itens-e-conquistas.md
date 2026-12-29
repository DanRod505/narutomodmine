# Itens, comidas e conquistas

Formatos do Minecraft **26.1.2** com NeoForge. Muitos exemplos da internet são de versões antigas e não funcionam aqui.
O exemplo é um dango. O código, a receita e a conquista abaixo já carregaram no jogo sem erros. O dango não está no mod:
serve só de modelo.

## 1. O item, em código

Se `src/main/java/com/projetoshinobi/registry/ModItems.java` ainda não existir, crie:

```java
package com.projetoshinobi.registry;

import com.projetoshinobi.ProjetoShinobi;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModItems {
    private static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(ProjetoShinobi.MOD_ID);

    public static final DeferredItem<Item> DANGO = ITEMS.registerSimpleItem("dango",
            properties -> properties.food(new FoodProperties.Builder().nutrition(4).saturationModifier(0.3F).build()));

    private ModItems() {}

    public static void register(IEventBus bus) {
        ITEMS.register(bus);
        bus.addListener(BuildCreativeModeTabContentsEvent.class, event -> {
            if (event.getTabKey() == CreativeModeTabs.FOOD_AND_DRINKS) {
                event.accept(DANGO);
            }
        });
    }
}
```

Depois chame `ModItems.register(modBus);` no construtor de `ProjetoShinobi.java`, ao lado de `ModEntities.register`.

- `nutrition`: quanto enche a fome. Cada 2 pontos são uma coxinha. O pão tem 5.
- `saturationModifier`: quanto tempo a fome demora a voltar. Pão tem 0.6; doce fica perto de 0.1 a 0.3.
- Item que não se come: `ITEMS.registerSimpleItem("moeda")`, na aba `CreativeModeTabs.INGREDIENTS`.

O id (`dango`) fica em minúsculas, sem acento e sem espaço, e **não muda depois** que alguém jogou com ele.

## 2. A aparência

Em `src/main/resources/assets/projetoshinobi/`:

- `textures/item/dango.png`: **16 x 16**, fundo transparente, pixels nítidos. Imagem gerada por IA costuma sair grande e
  borrada: ela serve de referência, e o desenho final é refeito em 16 x 16.
- `models/item/dango.json`:

```json
{
  "parent": "minecraft:item/generated",
  "textures": { "layer0": "projetoshinobi:item/dango" }
}
```

- `items/dango.json`:

```json
{
  "model": { "type": "minecraft:model", "model": "projetoshinobi:item/dango" }
}
```

## 3. O nome

Uma linha em `lang/pt_br.json` e a mesma chave em `lang/en_us.json`: `"item.projetoshinobi.dango": "Dango"`.
Um item com nome próprio de lugar ou pessoa segue a regra de nomes do `AGENTS.md`.

## 4. A receita

`src/main/resources/data/projetoshinobi/recipe/dango.json` (a pasta é `recipe`, no singular):

```json
{
  "type": "minecraft:crafting_shapeless",
  "category": "misc",
  "ingredients": ["minecraft:wheat", "minecraft:sugar", "minecraft:stick"],
  "result": { "id": "projetoshinobi:dango", "count": 2 }
}
```

Não use a mesma combinação de ingredientes de uma receita que já existe no Minecraft.

## 5. A conquista

`src/main/resources/data/projetoshinobi/advancement/dango.json` (também no singular):

```json
{
  "display": {
    "icon": { "id": "projetoshinobi:dango" },
    "title": { "translate": "conquista.projetoshinobi.dango" },
    "description": { "translate": "conquista.projetoshinobi.dango.descricao" },
    "background": "minecraft:gui/advancements/backgrounds/husbandry"
  },
  "criteria": {
    "comeu": {
      "trigger": "minecraft:consume_item",
      "conditions": { "item": { "items": "projetoshinobi:dango" } }
    }
  }
}
```

Só a primeira conquista da aba leva `background`. As outras levam `"parent": "projetoshinobi:<id da anterior>"`.
Título e descrição entram nos dois arquivos de idioma. Conquista de visitar um lugar da vila depende das coordenadas
dela, que ainda estão mudando: combine com o Dalton antes.

## 6. Conferir

1. `python3 tools/verificar_entregas.py`, `./gradlew build` e `./gradlew runGameTestServer`. Leia o log deste último:
   receita ou conquista com erro aparece como `Couldn't parse data file`, e o comando termina bem mesmo assim.
2. `./gradlew runClient`, em um mundo criativo: veja a textura na mão e no inventário, coma no modo sobrevivência, faça a
   receita na bancada e confira a conquista. Textura roxa e preta quer dizer caminho errado.
