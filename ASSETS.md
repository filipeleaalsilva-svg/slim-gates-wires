# Distributed assets

Release 1.0.0-beta.1 retains 102 PNGs and 5 OBJ models. All 107 files were compared byte for byte against the local Project Red reference. The reference is MIT licensed. See [LICENSE-ProjectRed.md](LICENSE-ProjectRed.md) and [NOTICE.md](NOTICE.md).

The historical paths and attribution below document the origin of each asset. The distribution namespace remains `slimgates`. Vanilla textures are referenced by name and are excluded from the JAR.

# Recursos distribuídos

No GATE 6B há **102 PNGs e 5 OBJs**. Os 107 arquivos gráficos coincidem byte a byte com o Project Red sob [MIT](LICENSE-ProjectRed.md). As contagens nas seções históricas referem-se às respectivas etapas. O [inventário do JAR](docs/phase6-jar.txt) lista os caminhos distribuídos. Texturas vanilla aparecem apenas como referências por nome.

## Fase 5A — item Pointer

`assets/slimgates/textures/items/pointer.png` é uma cópia byte a byte de `reference/projectred-1.12.x/resources/assets/projectred/textures/items/base/pointer.png`, Project Red sob [MIT](LICENSE-ProjectRed.md). É o ícone do ingrediente de fabricação.

## Fase 4 — portões temporizados e latches

Project Red, [MIT](LICENSE-ProjectRed.md). Cada arquivo foi copiado sem alteração de `reference/projectred-1.12.x/resources/assets/projectred/textures/` para `assets/slimgates/textures/` com o mesmo caminho relativo. As tochas continuam usando o atlas vanilla.

- `blocks/integration/lever.png`
- `obj/integration/leveron.obj`
- `obj/integration/leveroff.obj`
- `blocks/integration/surface/pulse-0.png`
- `blocks/integration/surface/pulse-1.png`
- `blocks/integration/surface/pulse-2.png`
- `blocks/integration/surface/repeater-0.png`
- `blocks/integration/surface/repeater-1.png`
- `blocks/integration/surface/rslatch-0.png`
- `blocks/integration/surface/rslatch-1.png`
- `blocks/integration/surface/rslatch2-0.png`
- `blocks/integration/surface/rslatch2-1.png`
- `blocks/integration/surface/rslatch2-2.png`
- `blocks/integration/surface/rslatch2-3.png`
- `blocks/integration/surface/toglatch-0.png`
- `blocks/integration/surface/toglatch-1.png`

## Fase 3B — portões

Project Red, [MIT](LICENSE-ProjectRed.md). Caminhos relativos a `reference/projectred-1.12.x/resources/assets/projectred/textures/` na origem e a `assets/slimgates/textures/` no JAR. Cópias idênticas, sem renomear nem recolorir. As máscaras são lidas na preparação dos modelos. Os sprites `minecraft:blocks/redstone_torch_on` e `minecraft:blocks/redstone_torch_off` vêm do atlas do jogo e não integram o JAR.

- `obj/integration/base.obj`
- `blocks/integration/base.png`
- `blocks/integration/surface/bordermatte.png`
- `blocks/integration/surface/wirematte-off.png`
- `blocks/integration/surface/wirematte-on.png`
- `blocks/integration/surface/or-0.png`
- `blocks/integration/surface/or-1.png`
- `blocks/integration/surface/or-2.png`
- `blocks/integration/surface/or-3.png`
- `blocks/integration/surface/nor-0.png`
- `blocks/integration/surface/nor-1.png`
- `blocks/integration/surface/nor-2.png`
- `blocks/integration/surface/nor-3.png`
- `blocks/integration/surface/not-0.png`
- `blocks/integration/surface/not-1.png`
- `blocks/integration/surface/not-2.png`
- `blocks/integration/surface/not-3.png`
- `blocks/integration/surface/and-0.png`
- `blocks/integration/surface/and-1.png`
- `blocks/integration/surface/and-2.png`
- `blocks/integration/surface/and-3.png`
- `blocks/integration/surface/nand-0.png`
- `blocks/integration/surface/nand-1.png`
- `blocks/integration/surface/nand-2.png`
- `blocks/integration/surface/nand-3.png`

## Fase 3A — materiais e ferramenta

Quatro PNGs do Project Red sob a [licença MIT](LICENSE-ProjectRed.md), idênticos aos originais de `reference/projectred-1.12.x/resources/assets/projectred/textures/items/base/`. No JAR ficam em `assets/slimgates/textures/items/`, sem renomear nem recolorir.

- `conductive_plate.png`
- `anode.png`
- `cathode.png`
- `screwdriver.png`

Total de 40 PNGs e zero OBJ. A placa provisória reutiliza recursos já disponíveis.

## Fase 2 — fios isolados

O JAR da Fase 2 mantém os quatro PNGs da Fase 1 e acrescenta 32 PNGs de [Project Red](https://github.com/MrTJP/ProjectRed), sob [licença MIT](LICENSE-ProjectRed.md). Total de 36 PNGs e nenhum OBJ. Todos os arquivos abaixo foram comparados byte a byte, sem recoloração. Os ícones usam as mesmas texturas apagadas.

Origem em `reference/projectred-1.12.x/resources/assets/projectred/textures/blocks/integration/insulated/`. Destino em `assets/slimgates/textures/blocks/insulated/`.

| Meta da lã | Originais | Destinos |
|---|---|---|
| 0 | `whiteoff.png`, `whiteon.png` | `whiteoff.png`, `whiteon.png` |
| 1 | `orangeoff.png`, `orangeon.png` | `orangeoff.png`, `orangeon.png` |
| 2 | `magentaoff.png`, `magentaon.png` | `magentaoff.png`, `magentaon.png` |
| 3 | `lightblueoff.png`, `lightblueon.png` | `light_blueoff.png`, `light_blueon.png` |
| 4 | `yellowoff.png`, `yellowon.png` | `yellowoff.png`, `yellowon.png` |
| 5 | `limeoff.png`, `limeon.png` | `limeoff.png`, `limeon.png` |
| 6 | `pinkoff.png`, `pinkon.png` | `pinkoff.png`, `pinkon.png` |
| 7 | `greyoff.png`, `greyon.png` | `grayoff.png`, `grayon.png` |
| 8 | `lightgreyoff.png`, `lightgreyon.png` | `light_grayoff.png`, `light_grayon.png` |
| 9 | `cyanoff.png`, `cyanon.png` | `cyanoff.png`, `cyanon.png` |
| 10 | `purpleoff.png`, `purpleon.png` | `purpleoff.png`, `purpleon.png` |
| 11 | `blueoff.png`, `blueon.png` | `blueoff.png`, `blueon.png` |
| 12 | `brownoff.png`, `brownon.png` | `brownoff.png`, `brownon.png` |
| 13 | `greenoff.png`, `greenon.png` | `greenoff.png`, `greenon.png` |
| 14 | `redoff.png`, `redon.png` | `redoff.png`, `redon.png` |
| 15 | `blackoff.png`, `blackon.png` | `blackoff.png`, `blackon.png` |

## Fase 1 — recursos mantidos

O JAR `slimgates-0.1.0-alpha.9.jar` contém quatro PNGs e nenhum OBJ. Os quatro arquivos vêm do [Project Red](https://github.com/MrTJP/ProjectRed), sob a [licença MIT](LICENSE-ProjectRed.md). Copyright (c) 2023 MrTJP, ChickenBones, covers1624. Consulte também [NOTICE.md](NOTICE.md).

A origem abaixo é relativa a `reference/projectred-1.12.x/resources/assets/projectred/textures/`. O destino é relativo a `assets/slimgates/textures/` no JAR.

| Destino | Origem | Nome do arquivo | Recolorido no arquivo |
|---|---|---|---|
| `blocks/redalloy.png` | `blocks/integration/redalloy.png` | Mantido | Não |
| `items/plate.png` | `items/base/plate.png` | Mantido | Não |
| `items/red_ingot.png` | `items/base/red_ingot.png` | Mantido | Não |
| `items/red_iron_compound.png` | `items/base/red_iron_comp.png` | Renomeado | Não |

Os PNGs conferem byte a byte com os originais. O render aplica a cor do fio em tempo de execução. A geometria do fio e da peça de teste é gerada em Java.

A peça de teste referencia `minecraft:items/redstone_dust` no JSON e `minecraft:blocks/redstone_block` no atlas do cliente. O jogo fornece essas texturas. Nenhum sprite de Minecraft é redistribuído.

## GATE 5C

Project Red, [MIT](LICENSE-ProjectRed.md). Cada caminho abaixo é relativo a `reference/projectred-1.12.x/resources/assets/projectred/textures/` na origem e `assets/slimgates/textures/` no JAR. Cópias binárias sem alterações nem renomeações.

- `obj/integration/chip.obj`
- `obj/integration/pointer.obj`
- `blocks/integration/pointer.png`
- `blocks/integration/yellowchipoff.png`
- `blocks/integration/yellowchipon.png`
- `blocks/integration/surface/rand-0.png`
- `blocks/integration/surface/rand-1.png`
- `blocks/integration/surface/rand-2.png`
- `blocks/integration/surface/rand-3.png`
- `blocks/integration/surface/rand-4.png`
- `blocks/integration/surface/rand-5.png`
- `blocks/integration/surface/rand-6.png`
- `blocks/integration/surface/time-0.png`
- `blocks/integration/surface/time-1.png`
- `blocks/integration/surface/time-2.png`
- `blocks/integration/surface/count-0.png`
- `blocks/integration/surface/count-1.png`

## Comparator · 6.4

Project Red, MIT. Cópias integrais de `reference/projectred-1.12.x/resources/assets/projectred/textures/` para `assets/slimgates/textures/` nos caminhos abaixo. Ambos os chips reutilizam `obj/integration/chip.obj`.

- `blocks/integration/minuschipoff.png`
- `blocks/integration/minuschipon.png`
- `blocks/integration/pluschipoff.png`
- `blocks/integration/pluschipon.png`
- `blocks/integration/surface/comparator-0.png`
- `blocks/integration/surface/comparator-1.png`
- `blocks/integration/surface/comparator-2.png`
- `blocks/integration/surface/comparator-3.png`
