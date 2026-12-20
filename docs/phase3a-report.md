> Nota de nomenclatura — identificadores e nomes de artefatos históricos foram normalizados para SlimGates. Os hashes e resultados históricos permanecem os registrados nas fases.

# SlimGates 0.3.0-alpha.1 · GATE 3A

[Como testar](tests-phase3.md) · [Instalação e build](../README.md) · [Procedência dos recursos](../ASSETS.md)

## Entrega

O JAR reobfuscado `build/libs/slimgates-0.3.0-alpha.1.jar` tem **285.864 bytes**. SHA-256 `3c36e9a8b909387a153475eaee4e3c3a9c2b5669019c28b906b3d54f5dd41600`, igual no build, no cliente e no dedicado. As 32 classes são do pacote do mod, major 69. Sem auxiliares de teste. O arquivo contém `NOTICE.md`, `LICENSE-ProjectRed.md` e `mcmod.info` com dependências vazias. Os quatro novos PNGs conferem byte a byte com os originais do Project Red.

- **3.1** — Placa condutora, ânodo, cátodo, chave de fenda e cinco receitas de portões. A chave é unitária, sem reparo, com dano máximo 128. O desgaste segue a regra de sobrevivência do Minecraft. Sem pointer.
- **3.2** — `PartScheduler` usa uma fila por mundo, ordenada pelo prazo absoluto em `getTotalWorldTime()` e por ordem de inserção em empate. O índice por posição e face permite cancelar a peça ao remover ou descarregar. A referência da instância valida o callback. O prazo é limpo antes do cálculo. O carregamento reconstitui prazos por slot, inclusive vencidos. O único handler de fim de tick do mundo consulta o topo antes do lote dos fios. Sem fila nem lote, apenas consulta os mapas. A busca em `src/main` não encontrou `ITickable`.
- **3.3** — `GateLogic` guarda entradas nos quatro bits baixos e saídas nos altos. A inicialização escreve só a saída e processa o vencimento inicial com entrada armazenada zero. Assim, OR colocado sobre uma entrada ativa pode levar dois ticks para ligar. Mudanças durante a espera substituem a amostra sem adiar o prazo. NOR e NOT leem retorno para o estado visual. O NOT mascara uma saída desabilitada imediatamente e compara com o nibble anterior inteiro ao reagendar.
- **3.4** — Tipo de slot 3, metadados OR 0, NOR 1, NOT 2, AND 3 e NAND 4. O placeholder permanece como tipo 0 fora da aba criativa. A leitura usa canto, reta, interna e por fim redstone vanilla, com leitura indireta em cubo normal. O fio desenha a curva contra o portão. Dois portões não formam uma curva nem uma aresta direta no grafo de fios. A saída vanilla nas tangentes habilitadas é forte e fraca. A chave gira ou configura a peça mirada. O comando de operador mostra também os nibbles e o prazo. A placa plana com faixa frontal e o ícone comum são provisórios.

## Compilação e JUnit

Build com JDK 25 após cada etapa. Passaram 34 testes na 3.1, 40 na 3.2, 45 na 3.3 e 49 na 3.4, incluindo os 34 anteriores. A matriz pura cobre 5 portões × 7 shapes × 6 faces × 4 rotações × 16 amostras = 13.440 casos. O compilador avisa sobre API obsoleta em FaceBlock.

| Classe | Novos métodos |
|---|---|
| PartSchedulerTest | `independentFacesAndDeadlines`, `removeAndReplaceBeforeDue`, `equalButStaleInstanceNeverFires`, `unloadRestoreOverdueOnce`, `idleAndFutureNeverReadWorld`, `stableTiesAndRemoveBeforeCallback` |
| GateLogicTest | `allTablesAcrossShapesFacesAndRotations`, `initialDueTickUsesEmptyLowNibble`, `twoTicksUseLatestSampleWithoutPostponing`, `feedbackIsVisibleButNeverAnOperand`, `notComparesWithEntirePreviousOutputAfterReconfiguration` |
| GateContactsTest | `wireReadsExactGatePortInAllThreeLayouts`, `disabledSideDisconnectsBothEndsAndGatesDoNotOfferCorners`, `outputOnlyOnEnabledTangentsAndStateSurvivesReload`, `plateCrossOnlyAllowsOppositeGateFaces` |

## Execução automatizada no jogo

Minecraft 1.12.2, Java 25, Cleanroom 0.6.13-alpha em instâncias isoladas. Dedicado com Fugue 0.24.4 e Scalar Legacy 1.0.1. Os auxiliares locais usaram jogador simulado, comandos, montagem por NBT e cliente de teste.

- O CraftingManager confirmou as nove receitas. O jogador simulado colocou os cinco subtipos em vidro, girou e configurou cada um, com dois pontos de dano na chave. O cliente entrou e leu no chat `gate=OR id=0 face=down shape=0 rotation=2 in=4 out=1 deadline=-1`.
- A execução final dos circuitos teve 168 verificações positivas por `testforblock`. Inclui 40 leituras de lâmpadas nos cinco portões em shape 0 e rotação 2, pistão estendido pelo OR e entrada e saída por reta, canto externo e contato interno com ambos os fios, ao ligar e desligar. Na primeira montagem interna os dois fios ficaram sem sinal. A fonte atrás do apoio não servia para testar os dois tipos. O ensaio final separou entrada interna com fonte tangencial e saída interna com entrada reta.
- Persistência em dois OR montados por NBT na mesma célula, piso e teto, com fonte do outro lado da borda de chunk. A primeira parada ocorreu após o vencimento. Repetindo após a inicialização, o servidor encerrou no tick 2452 com estados 4 e 8 e prazo 2454. Ao reabrir, o tick 2453 conservou os estados e prazos. No 2454 os estados passaram a 20 e 24 e os dois prazos a -1. O caso de prazo já vencido foi simulado em JUnit.
- Regressão automatizada com linha, anel, fontes concorrentes, poeira, lâmpadas, apoio, pistão, repetidor, comparador, cores e ponte Red Alloy. O dedicado confirmou 16 produções, 256 recolorações, 32 rejeições e colocação das 16 cores. O cliente verificou os 16 ícones de isolados e as 3.072 formas de fio.

## Validação humana pendente

Conferir a orientação pela mira no piso, paredes e teto, a faixa frontal, o ciclo completo da chave, a seleção e quebra entre peças, unload parcial da borda de chunk com o mundo ativo e sincronização entre jogadores. Repetir o roteiro das Fases 1 e 2 no modpack completo. Não houve sessão manual humana nesta entrega. A etapa 3.5 aguarda aprovação do GATE 3A.
