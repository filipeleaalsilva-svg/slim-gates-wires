# RedLogic Slim (modid: redlogicslim)

Mod para Minecraft 1.12.2 (Forge, rodando no Cleanroom): um único .jar standalone e
ultraleve, em Java, sem dependências externas (sem ForgeMultipart, CodeChickenLib,
MrTJPCore nem Scala).

## Escopo
- Portões: OR, NOR, AND, NOT, NAND, Pulse Former, Repeater, RS Latch, Toggle Latch, Timer,
  Randomizer (o comum, não o Bus), Sequencer, Counter, Comparator
- Wires: Red Alloy Wire e Insulated Wire (16 cores)
- Itens de apoio: Screwdriver, red ingot, plate, conductive plate, anode, cathode, pointer
- FORA: Bundled, XOR, XNOR, Buffer, wires de energia, framed wires, portões array/bundled,
  microblocos e todo o resto do Project Red

## Decisões
- Caminho B: container próprio (Block + TileEntity com 6 slots de face, um wire OU um portão
  por face), em vez de ForgeMultipart. Outras partes de mods no mesmo bloco e microblocos
  não são necessários.
- Wires e portões colam em parede, chão e teto, no mesmo bloco, como no original.
- Tudo obtível em survival com receitas. Screwdriver entra no escopo (portões a exigem para
  girar/configurar). Randomizer: receita provisória PEP/WWW/EWE, com glowstone dust no
  lugar do energized silicon chip.
- Texturas extraídas do repositório de referência (MIT; manter o aviso em NOTICE.md).
- Otimização: sem ITickable nos portões combinacionais (só eventos de vizinhança e
  scheduleUpdate pontual); wires propagam como rede e notificam vizinhos só nas bordas.

## Referência (somente leitura)
- reference/projectred-1.12.x/ : fonte do Project Red, branch 1.12.x (commit em
  docs/REFERENCE_COMMIT.txt). Módulos: src/mrtjp/projectred/{core,integration,transmission}
- reference/jars/ : jars do Project Red 4.9.4.120, ForgeMultipart 2.6.2.83, MrTJPCore 2.1.4.43
