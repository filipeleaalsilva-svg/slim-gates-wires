> Nota de nomenclatura — identificadores e nomes de artefatos históricos foram normalizados para SlimGates. Os hashes e resultados históricos permanecem os registrados nas fases.

# SlimGates (modid: slimgates)

Mod para Minecraft 1.12.2 (Forge, rodando no Cleanroom): um único .jar standalone e
ultraleve, em Java, sem dependências externas (sem ForgeMultipart, CodeChickenLib,
MrTJPCore nem Scala).

## Estado no GATE 6B

A versão `0.6.0-alpha.2` para Java 25 e Cleanroom 0.6.x contém os 14 portões, os dois tipos de fio e os ingredientes de fabricação. O Comparator tem modelo baked, ícone, duas configurações e saída analógica. [Relatório final](dev/phase6-report.md) e [roteiro visual](dev/tests-phase6.md). A validação humana do GATE 6B está pendente.

## Escopo
- Portões: OR, NOR, AND, NOT, NAND, Pulse Former, Repeater, RS Latch, Toggle Latch, Timer,
  Randomizer (o comum, não o Bus), Sequencer, Counter, Comparator
- Wires: Red Alloy Wire e Insulated Wire (16 cores)
- Itens de apoio: Screwdriver, red iron compound, red ingot, plate, conductive plate, anode, cathode, pointer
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
- Sem ITickable. Prazos persistentes em fila por mundo e propagação iterativa no fim do tick.
  Toda posição externa observável é borda, inclusive no meio de uma linha e sob o apoio.
  O log de rodadas é opcional e fica desligado por padrão.

## Referência (somente leitura)
- reference/projectred-1.12.x/ : fonte do Project Red, branch 1.12.x (commit em
  docs/REFERENCE_COMMIT.txt). Módulos: src/mrtjp/projectred/{core,integration,transmission}
- reference/jars/ : jars do Project Red 4.9.4.120, ForgeMultipart 2.6.2.83, MrTJPCore 2.1.4.43
