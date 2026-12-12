# Recursos distribuídos na Fase 1

O JAR `redlogicslim-0.1.0-alpha.9.jar` contém quatro PNGs e nenhum OBJ. Os quatro arquivos vêm do [Project Red](https://github.com/MrTJP/ProjectRed), sob a [licença MIT](LICENSE-ProjectRed.md). Copyright (c) 2023 MrTJP, ChickenBones, covers1624. Consulte também [NOTICE.md](NOTICE.md).

A origem abaixo é relativa a `reference/projectred-1.12.x/resources/assets/projectred/textures/`. O destino é relativo a `assets/redlogicslim/textures/` no JAR.

| Destino | Origem | Nome do arquivo | Recolorido no arquivo |
|---|---|---|---|
| `blocks/redalloy.png` | `blocks/integration/redalloy.png` | Mantido | Não |
| `items/plate.png` | `items/base/plate.png` | Mantido | Não |
| `items/red_ingot.png` | `items/base/red_ingot.png` | Mantido | Não |
| `items/red_iron_compound.png` | `items/base/red_iron_comp.png` | Renomeado | Não |

Os PNGs conferem byte a byte com os originais. O render aplica a cor do fio em tempo de execução. A geometria do fio e da peça de teste é gerada em Java.

A peça de teste referencia `minecraft:items/redstone_dust` no JSON e `minecraft:blocks/redstone_block` no atlas do cliente. O jogo fornece essas texturas. Nenhum sprite de Minecraft é redistribuído.
