> Nota de nomenclatura — identificadores e nomes de artefatos históricos foram normalizados para SlimGates. Os hashes e resultados históricos permanecem os registrados nas fases.

# SlimGates — GATE da Fase 2

Na branch `fase-2`, as etapas 2.1 a 2.6 adicionaram o tipo 2, mantendo placeholder 0 e Red Alloy 1. As 16 metas usam a ordem da lã. A cor viaja no slot, no NBT, no pacote e no item recolhido. O [roteiro manual](tests-phase2.md) descreve como conferir cada caso.

## Resultado do build

`build/libs/slimgates-0.2.0-alpha.1.jar` tem **250.624 bytes**. SHA-256 `630AFCF4727876544170BA5B024EE60EB2632FCB7335C341A3A358E97DBA5A93` igual no build e nos dois lados do ensaio. ZIP íntegro, JSONs válidos, dependencies vazio e 28 classes major 69 no pacote do mod. Nenhum ITickable ou auxiliar de teste no artefato. NOTICE.md e LICENSE-ProjectRed.md conferem com a raiz.

Há 36 PNGs e zero OBJ. Os 32 PNGs novos conferem byte a byte com os originais de Project Red/MIT. [ASSETS.md](../ASSETS.md) registra cada arquivo e as renomeações. A seleção usa altura 3/16 com retração 0,005. A oclusão do fio ocupa o quadrado central de 2/8 até 6/8. A geometria visível segue RenderWire.scala, com largura 4/16 e altura 3/16 para o isolado. Red Alloy conserva 2/16 nas duas dimensões.

## Regras verificadas

- Em transmission/redwires.scala, um isolado aceita mesma cor e herda a aceitação de Red Alloy. O placeholder de quatro lados aceita as 16 cores. Continua sem lógica de portão. Máscaras de condução 0x1F e 0x0F permitem as quatro tangentes. O fio mais fino desenha a curva externa, com desempate pelo índice da face.
- O isolado não recebe pelo apoio, não emite forte e só emite fraco em tangentes conectadas sem contato interno. A consulta de rede usa posição e face. A saída vanilla agrega por direção. WireSignal continua compartilhado, com perda de um ponto por ligação e a política de poeira da Fase 1.
- Peculiaridade de referência em core/rsparttraits.scala e transmission/redwires.scala. Com bits interno e reto simultâneos, a leitura pode considerar ambos e o despacho original prioriza a interna. Mantivemos a topologia da Fase 1 com ambos os contatos compatíveis na fila. O teste de contato simultâneo registra as máscaras e o de potência fraca verifica a supressão pela interna. Não se reivindica ordem idêntica ao Scala nesse caso.
- FaceModel compartilha 2 × 6 × 256 geometrias sob demanda. A textura por cor e estado é aplicada em variantes reaproveitadas. Na curva interna mista, o isolado preenche a borda para não deixar uma lacuna ao encontrar o fio fino.

## JUnit

Build e testes executados a cada etapa. Resultado final de **34 testes aprovados**, incluindo os 24 da Fase 1, sem falhas ou omissões. A tabela lista os novos métodos.

| Classe | Método | Verificação |
|---|---|---|
| InsulatedTest | woolMetadataSurvivesNbt | 16 cores e rejeição de cor ausente ou inválida |
| InsulatedTest | selectionAndOcclusionUseDistinctBounds | Espessura e oclusão nas seis faces |
| ConnectionsTest | insulatedMatrixAndGatePorts | Matriz 16×16 bilateral e placeholder |
| ConnectionsTest | alloyBridgeAndRemoval | Ponte e remoção nos dois lados |
| ConnectionsTest | insulatedCornerThinnerWireOwnsBend | Curva externa, cor e propriedade do desenho |
| ConnectionsTest | internalColorIsolationWithStraightOnSameEdge | Contato interno, reta e máscaras |
| InsulatedTest | supportLampAndLeverAreIsolated | Entrada e potência no apoio |
| InsulatedTest | weakPowerRequiresConnectedTangentWithoutInternalLink | Tangente aberta, canto e interna |
| InsulatedTest | sameCellDoesNotUseAggregateSignal | Duas cores em faces distintas e transmissão entre iguais |
| InsulatedTest | mixedRingBridgesColorsAndDrains | Anel misto, perda e queda a zero |

## Cleanroom 0.6.13-alpha e Java 25

O dedicado e a cópia isolada do cliente 1.12.2 usaram Fugue e Scalar. Os auxiliares ficam em run/ fora do JAR.

- CraftingManager confirmou 16 produções de 12, 256 recolorações de uma unidade (16 entradas × 16 destinos, inclusive a própria cor) e 32 rejeições com liga vermelha ou meta 16. Conferi a ordem de 16 subitens. Um jogador simulado colocou as 16 cores, consumiu uma unidade por colocação e confirmou o subtipo do item da peça e a remoção ao perder apoio.
- A execução final registrou 111 verificações positivas por testforblock. Cobriu a recarga das 16 cores ligadas e desligadas, transmissão entre iguais, isolamento entre diferentes, ponte com 253 no destino, lâmpada e alavanca no apoio e regressão automatizada de Red Alloy da 1.5, incluindo poeira, pistão, repetidor, comparador, anel e fontes concorrentes. No primeiro ensaio dois comandos falharam porque setblock recusou substituir um container por outro idêntico. O roteiro temporário passou a remover o anterior antes da troca. Logs locais em run/serverp2/console.log e run/serverp2/first.log.
- O cliente conectado verificou os 16 ícones e 3.072 combinações sintéticas de geometria no modelo registrado. No mundo, conferiu os sprites de 32 slots acesos e 32 apagados. O comando mostrou type=insulated_wire color=red meta=14, face down, alternando de 254 para 0 e de volta a 254. Captura local em run/previewp2/screenshots/insulated.png e log em run/previewp2/prev.log.

## Pendente para validação humana

Ainda falta testar a interação manual, a bancada e o inventário em português, quebra e coleta em Sobrevivência, curvas mistas observadas de vários ângulos, dois jogadores simultâneos e modpack completo. A borda de chunk e a poeira mista foram aprovadas pelo usuário na Fase 1 e não foram repetidas manualmente com este JAR. A Fase 3 não foi iniciada.
