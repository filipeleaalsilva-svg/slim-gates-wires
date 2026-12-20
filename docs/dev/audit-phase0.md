> Nota de nomenclatura — identificadores e nomes de artefatos históricos foram normalizados para SlimGates. Os hashes e resultados históricos permanecem os registrados nas fases.

# SlimGates — auditoria da Fase 0

**Manter o Caminho B.** O escopo cabe em um bloco com seis slots de face. A maior dificuldade é preservar a informação de face quando o mundo só identifica uma posição. Isso afeta quebra, potência, prazos concorrentes e eventos do Comparator. Não encontrei bloqueio estrutural. O primeiro teste de ambiente deve validar bytecode Java 25 no Cleanroom (§10).

Base da leitura — `docs/SCOPE.md`, modid `slimgates`, commit anotado em `docs/REFERENCE_COMMIT.txt` (`11da8db1f23ca9659f81ad6427e4f489b6dd82b5`). A árvore local em `reference/projectred-1.12.x/` não traz histórico próprio para autenticar o SHA. Caminhos de código abaixo partem de `src/mrtjp/projectred/` nessa árvore. Recursos e receitas partem da raiz dela. Inspecionei também bytecode com javap em `reference/jars/ForgeMultipart-1.12.2-2.6.2.83-universal.jar` (FMP, pacote `codechicken.multipart`) e `MrTJPCore-1.12.2-2.1.4.43-universal.jar`. Auditoria estática, sem execução do jogo. Propostas e previsões estão separadas do comportamento observado.

## 1. Faces, interação e conexões

**Colocação.** Em FMP, `TItemMultiPart$class.onItemUse` tenta a própria célula quando a profundidade projetada do impacto é menor que 1 e, se necessário, a célula deslocada na direção clicada. O auxiliar `place$1` chama `newPart`, `TileMultipart.canPlacePart` e, no servidor, `addPart`. Em `transmission/items.scala` (ItemPartWire) e `integration/items.scala` (ItemPartGate), o dano do item seleciona WireDef ou GateDefinition. O gate precisa estar implementado. Para alvo P e normal clicada n, a face de apoio é s = n XOR 1, suporte em P+s, testado pelo lado n. `core/PRLib.scala:32–50` aceita face sólida, glowstone, piston, sticky piston e piston_extension. Gate aceita também vidro.

`core/parttraits.scala` (TFaceOrient), `transmission/wireabstracts.scala` (WirePart) e `integration/gatepart.scala` (GatePart) usam `getSlotMask = 1 << side`, herdado pelo fio e explícito no gate. Orientação = face × 4 + rotação. Gate inicia com (getSidedRotation do jogador + 2) mod 4. Rotação absoluta = (local + rotação + 2) mod 4, inversa = (absoluta + 6 − rotação) mod 4. Preservar uma tabela de quatro tangentes por face, inclusive no teto. Em `transmission/RenderWire.scala`, WireModelGen documenta para DOWN a ordem SOUTH, WEST, NORTH, EAST.

**Acerto e perda de apoio.** WireBoxes usa seleção de face inteira retraída 0,005, altura (thickness+2)/16, logo 2/16 para Red Alloy e 3/16 para Insulated (`transmission/WireDef.scala:26–43`). A oclusão ocupa o quadrado central de 2/8 a 6/8. Gate usa FaceMicroFactory.aBounds(0x10 OR side), índice −1, e duas caixas de oclusão cruzadas com altura 1/8, cada uma recuada 1/8 num eixo. Não confundir volume selecionável com oclusão. Ambos são não sólidos, resistência relativa 2/30, pick e drop do próprio subtipo. FMP `BlockMultipart.collisionRayTrace` delega à tile, `removedByPlayer` refaz o raio e `TileMultipart.harvestPart` usa partIndex. `TMultiPart.harvest` gera drops fora do criativo e remove a parte. Em mudança de vizinho, `dropIfCantStay` derruba apenas a peça sem apoio. A remoção notifica conexões externas.

**Topologia.** Em `core/connectableparts.scala`, TFaceAcquisitions e TFaceConnectable, para cada rotação absoluta r, d é a tangente correspondente e −d sua oposta. Os grupos de quatro bits de connMap começam em 0 (canto), 4 (reto), 8 (interno), 12 (aberto) e 20 (desenhar canto). Bit 16 é centro, dispensável aqui.

| Ligação | Destino e retorno | Condição |
|---|---|---|
| Interna | P, slot d, retorno na direção s | Aresta livre, aceitação bilateral. Calculada separadamente, sem exigir abertura externa. Faces opostas não se tocam. |
| Reta | P+d, slot s, retorno (r+2) mod 4 | Abertura local e remota, tipos compatíveis. Sem IConnectable, o fio testa interseção de máscaras de redstone vanilla. |
| Canto externo | P+d+s, slot −d, retorno na direção −s | Só após falhar a reta. P+d deve ser ar ou multipart livre nas faces −d e s e na aresta comum. Exige abertura, compatibilidade bilateral e pelo menos um lado com canConnectCorner. |

Gate sempre abre, não oferece canto, mas pode aceitar o de um fio. Gate–gate não dobra canto. O fio mais fino desenha a curva, em empate vence o menor side, contra gate desenha o fio. `RedwirePart.discoverOpen` sobrescreve WirePart e usa `scalatraits.TRedstoneTile.openConnections` do FMP, com condução de aresta e face. Máscaras de condução de Red Alloy, Insulated e gate são 0x1F, 0xF e 0 (padrão TFacePart). Insulated só aceita outro isolado da mesma cor, aceita Red Alloy. Gate aceita IRedwireEmitter em entrada ou saída habilitada. RedstoneGatePart é IFaceRedstonePart, não declara IRedwireEmitter. Não presumir enlace direto simétrico entre dois gates. A leitura elétrica também tem caminho vanilla.

**Equivalente Java proposto.** Block não cúbico + TileEntity com seis entradas opcionais indexadas por EnumFacing. Guardar tipo, cor, rotação, shape, estado específico e prazo em NBT. Reconstruir máscaras ao carregar. Em onItemUse validar suporte, slot, oclusão, permissões e colisão antes de consumir. Em collisionRayTrace escolher a interseção mais próxima, desempatar por slot e preencher subHit. Usar o mesmo cálculo para destaque, pick, ativação e removedByPlayer no servidor. Evitar harvest duplicado e só substituir por ar ao remover a última peça. Ao mudar uma face, recalcular internas, aberturas e externas de ambos os lados, inclusive diagonais antigas e novas. Não carregar chunks à força. Enviar snapshot na entrada e mudanças agrupadas por posição. Para o mundo expor máximo por direção, para a rede própria consultar o slot exato. Testar duas cores em faces distintas e um gate na mesma célula sem vazamento via máximo agregado.

## 2. Propagação e limites das notificações

`transmission/wireabstracts.scala` inicia RISING na adição e em mudança comum, FORCE ao mudar conexões. Em `core/propagation.scala`, WirePropagator reutiliza PropagationRun. Processa ondas de trabalhos, depois a fila analogDrops. Agrupa partes por tile em HashMultimap e posições externas em conjunto. Em finish executa onSignalUpdate, multiPartChange por tile e neighborChanged por posição. Uma reação durante o fechamento pode iniciar outra rodada.

`core/rsparttraits.scala`, TRSPropagationCommons e TFacePropagation, e `transmission/redwires.scala` mostram os detalhes.

- Sinal byte sem sinal 0…255. Tomar o máximo, com perda de 1 por ligação entre fios que diminuem sinal. Emissor direto entrega o valor próprio. Parte redstone usa máximo forte/fraco × 17. Potência vanilla de saída = (sinal + 16) div 17. **Exceção real** em calcDustRedwireSignal com dustLimit ativo na reta, poeira fornece max(POWER−1, 0) sem multiplicar por 17. Testar POWER 15 → 14 interno → nível 1 antes de decidir qualquer correção.
- Durante leitura, desliga emissão dos fios e tenta desligar poeira por reflexão. Em cada direção conectada, lê canto ou então reta se houver e interna mesmo sem testar o bit interno nesse ramo. Soma ao conjunto de candidatos o suporte do Red Alloy. Para propagação a prioridade é interna, depois reta, depois canto. A distinção merece teste com dois bits na mesma direção e cores diferentes.
- Queda zera primeiro, propaga DROPPING e reserva nova subida se restava fonte positiva. Zero em queda encerra. Aumento grava e propaga RISING. Valor igual em queda devolve RISING à origem, em FORCE transmite FORCED sem registrar alteração própria nessa etapa. Evita realimentação residual em anéis.
- Red Alloy emite forte no apoio e fraco salvo tangente com ligação interna. propagateOther inclui apoio, oposto, tangentes não conectadas e cinco vizinhos do apoio exceto o retorno. Insulated ignora apoio como entrada, não emite forte e só emite fraco em tangentes conectadas sem ligação interna. Em destino externo sem IWirePart entra aviso de bloco. Gates também notificam vizinho e entorno das saídas em `integration/gatepartrs.scala`.

**Proposta.** Usar fila iterativa por mundo no servidor e preservar queda antes da recomposição. Tratar como borda todo contato observável fora da rede, inclusive derivações no meio da linha, consumidores por suporte, poeira e portas de gates. Enfileirar diretamente fios e gates próprios por posição e face. Comparar potência forte/fraca agregada por direção antes e depois da estabilização, incluir contatos removidos e mudanças de conectividade, deduplicar avisos externos por destino e origem relevante. Adiar reentrância para a próxima rodada. Não divulgar o zero transitório. Atualizar visual independentemente do nível vanilla. Evitar reflexão por índice no bloco de poeira, filtrar retorno próprio durante a amostragem e testar laços mistos. Uma linha de Red Alloy com consumidores sob cada apoio continua tendo muitas bordas. Medir avisos em linha isolada, ramificação, anel com duas fontes e corte de chunk.

## 3. Portões e Screwdriver

Em `integration/gatepartrs.scala`, RedstoneGatePart guarda `OOOO IIII` em state. A metade baixa registra entradas, a alta saídas. Abaixo, máscaras em hexadecimal, tempos em ticks de jogo. Bits 1, 2, 4 e 8 representam r = 0 (frente), 1 (direita), 2 (trás), 3 (esquerda). Entrada digital se sinal > 0. Prioridade de leitura canto, reta, interna, senão calcMaxSignal com dustLimit falso e potência indireta de cubo normal se permitido. Saída digital forte e fraca 15 ou 0 somente nas tangentes habilitadas. onInputChange persiste e sincroniza, onOutputChange também avisa partes internas e saídas externas.

**Ferramenta em todos os 14.** `api/IScrewdriver.java`, `core/items.scala:159–175`, `core/Configurator.scala` e `integration/gatepart.scala`. Item unitário, maxDamage 128, sem reparo, permite uso agachado, canUse verdadeiro. A lógica específica recebe o clique primeiro. Com a chave, clique direito normal gira +1 mod 4. Agachado chama configure, conforme tabelas. No servidor há damageItem(1) mesmo se cycleShape retornar falso, salvo opção unbreakableScrewdriver (padrão falso) e regras de dano do jogador. Rotação ou configuração efetiva recalcula conexões, marca dirty, avisa partes, sincroniza orientação ou shape, notifica as quatro direções e reavalia. No Slim basta o item próprio. Sem chave inclui mão vazia ou outro item, conforme exceções abaixo.

### 3.1. Objetos Scala em `integration/gatepartcomb.scala`

ComboGatePart usa singletons ComboGateLogic. TSimpleRSGateLogic.setup calcula a saída inicial diretamente. onChange lê máscara de entrada mais feedback, grava mudanças, calcula só com entradas habilitadas e agenda se a saída mascarada difere. No vencimento recalcula sobre a amostra armazenada, publica se mudou e reavalia. Atraso padrão 2. Feedback é leitura visual adicional, não operando lógico.

Ciclo D de shape = 0 → 1 → 2 → 4 → 5 → 6 → 3 → 0, tabela advanceDead, até dois lados desligados. M = ((~shape) << 1) AND E. N começa em B e remove, para bits de shape 1, 2 e 4 respectivamente, as saídas 2, 1 e 8.

| Gate / objeto | Entrada → saída | Comportamento | Chave agachada |
|---|---|---|---|
| OR / OR | M → 1 | Qualquer entrada alta, 2 | D nas entradas |
| NOR / NOR | M → 1 | Nenhuma alta, feedback 1, 2 | D nas entradas |
| NOT / NOT | 4 → N | Todas habilitadas altas se entrada zero, feedback N, 2 | D nas saídas |
| AND / AND | M → 1 | Entrada igual a M, 2 | D nas entradas |
| NAND / NAND | M → 1 | Entrada diferente de M, 2 | D nas entradas |
| Pulse Former / Pulse | 4 → 1 | Subida com saída baixa liga imediatamente, apaga após 2. Nova subida durante pulso não prolonga. | Sem efeito lógico |
| Repeater / Repeater | 4 → 1 | Copia nível após 2, 4, 6, 8, 16, 32, 64, 128 ou 256. Ignora novas amostras enquanto pendente, relê ao vencer. | Avança índice mod 9. Clique sem chave também configura. |
| Randomizer / Randomizer | 4 → N | Feedback N. Alto sorteia inteiro 0…7 rotacionado 3 bits no nibble e filtrado por N, inclusive zero ou múltiplas saídas. Reagenda a cada 2 enquanto alto. Baixo mantém saída mascarada. | D nas saídas |

O Randomizer sorteia também ao avaliar a necessidade de agendar e em setup com entrada alta. O resultado publicado no vencimento vem de outro cálculo. Não substituir por escolha de uma única saída.

### 3.2. Classes em `integration/gatepartseq.scala`

SequentialGateLogic.create instancia uma lógica por peça. SequentialGatePartT é a variante do Comparator (`integration/items.scala`, `integration/proxies.scala`). Os demais usam SequentialGatePart.

| Gate / classe | Entrada → saída | Estado e transição | Chave agachada |
|---|---|---|---|
| RS Latch / SRLatch | A → F ou 5 | setup state2=2, state=0x30. Ao mudar para entrada não nula diferente da memória, se memória ≠ A, zera saída imediatamente, guarda entrada e agenda 2. Zero conserva memória. | shape +1 mod 4, espelha memória e state, avisa F e agenda 2 |
| Toggle Latch / ToggleLatch | A → 5 | Inicial state=0x10, state2=0. Se novos bits altos forem exatamente 2 ou 8, inverte state2, publica 1 para zero ou 4 para um após 2. Subida simultânea A não alterna. Clique sem chave alterna. | Sem efeito lógico |
| Timer / Timer + TTimerGateLogic | E → B | Inicia contagem em setup. Qualquer entrada alta fora do pulso zera e inibe. Ao liberar reinicia. Após 38 por padrão liga B por 2, desliga e relê. Clique sem chave abre GuiTimer. | Sem efeito lógico |
| Sequencer / Sequencer | Nenhuma → F | Um único bit alto, 1, 2, 4, 8 em sequência global, 40 por etapa inicialmente. Clique sem chave abre GuiTimer. | Alterna sentido espelhando 2 e 8 |
| Counter / Counter | A → 5 | value=0, max=10, incr=decr=1. Em subida de 2 soma, depois em subida de 8 subtrai, saturando a cada operação em [0,max]. Qualquer mudança de entrada agenda 2. No máximo sai 1, em zero 4, senão 0. Clique sem chave abre GuiCounter. | Alterna shape 0/1 e troca entradas antes de detectar bordas |
| Comparator / Comparator | E → 1 | state2 de 16 bits, saída analógica após 2 se mudou, detalhes no §5 | Alterna comparação e subtração |

**RS em detalhe.** Shape ímpar espelha entrada e memória antes do cálculo e resultado depois. Memória A com entrada A mantém tudo baixo e agenda mais 2. Ao soltar, a entrada restante vence, ou escolhe 2/8 aleatoriamente se ambas caíram. Grava memória de volta na orientação física. Saída = rotação circular da memória em 1, acrescida da memória por OR nos shapes 0/1. Assim, sem espelho, memórias 2/8 geram 6/9 no shape 0 e 4/1 no 2. Em `core/parttraits.scala`, flipMaskZ só devolve o nibble baixo. Aplicado ao state inteiro em cycleShape também limpa as saídas.

**Pontos de paridade.** No Counter, máximo 1…32767, passos 1…max ao editar. Alterar máximo limita value usando o pedido bruto com piso zero e só agenda se value mudou. Não reajusta passos automaticamente. scheduledTick compara nova saída com state inteiro, podendo notificar em excesso ou omitir mudança. No Timer o setter compara período solicitado com pointer_max interno antes de descontar 2. Isso pode ignorar uma redução de 2. Registrar testes dessas peculiaridades antes de corrigi-las. Na versão Slim recomendo comparar nibbles equivalentes, reavaliar limites após edição e persistir todas as alterações de GUI.

**Conversão direta.** Máscaras, tabelas, rotações de bits, expressões booleanas, detector de subida, saturação, digitize, calcOutput do Comparator, resolução do RS com sorteio fornecido e fórmulas temporais com relógio fornecido são independentes de FMP. Preservar byte/short sem sinal com máscaras. Reescrever aquisição, agendamento, registro, NBT, som, interação, rede e render. Não transportar hierarquia de traits ou singletons mutáveis por peça.

## 4. Ticks e prazos concorrentes

`integration/gatepart.scala` implementa ITickable. schedTime começa em **0**, é salvo como long, −1 indica livre. scheduleTick só aceita se livre, usa totalWorldTime + atraso. processScheduled libera antes do callback, roda em update no servidor e antes de onChange. onAdded faz setup, updateInward e onChange. O zero inicial provoca uma execução vencida, importante por exemplo para a saída zero do Counter. Reproduzir a inicialização explicitamente.

Em `integration/` há quatro overrides de onTick nas primitivas pesquisadas. LightSensor e RainSensor em `gatepartcomb.scala` estão fora. Em `gatepartseq.scala`, TTimerGateLogic atende Timer e o excluído StateCell, Sequencer tem implementação própria. GateLogic.onTick é vazio. Randomizer e RS em conflito se repetem por scheduledTick.

**Proposta sem varredura de TEs.** Guardar um prazo por slot, persistir e processar vencidos também antes de eventos. Para o primeiro prazo chamar World.scheduleUpdate e no Block.updateTick drenar faces vencidas em ordem estável, invalidar antes do callback, conferir identidade da peça e reagendar o próximo mínimo. Não depender de que um segundo pedido para o mesmo bloco e posição antecipe o primeiro. Se um prazo mais curto entrar enquanto há outro pendente, manter uma fila mínima por mundo só para antecipações, atendida no tick do servidor. Ignorar callbacks obsoletos, remover entradas no unload, reconstruir ao carregar. Alternativa simples para evitar a fila é acordar a posição a cada tick enquanto houver trabalho, com custo alto para prazos longos. Preferir a fila se houver concorrência. Teste decisivo com Repeater 256 e Pulse 2 em faces distintas, remoção e recolocação antes de vencer.

- **Timer** usa totalWorldTime, pointer_start = −1 parado, pointer_max = período − 2, período inicial 40 e mínimo max(4, Configurator.minTimerTicks), padrão 4 em `core/Configurator.scala`. Salva pmax e pelapsed, reconstrói início ao carregar, corrige início no futuro. Agendar fim da contagem e fim do pulso separadamente, invalidar contagem ao bloquear, recalcular prazo ao editar sem perder tempo decorrido. Durante pulso só memorizar entradas.
- **Sequencer** usa worldTime, período T por etapa com mesmo mínimo. Índice = piso((worldTime mod 4T)/T). O original verifica a cada tick no servidor, só publica quando muda. Para paridade com /time, sono e doDaylightCycle congelado, observar o relógio uma vez por mundo com sequenciadores carregados e recalcular nas fronteiras ou saltos. Só usar scheduleUpdate relativo ao tempo total pode dessincronizar. Salvar T, usar long para 4T. Ponteiros são client-side.

## 5. Comparator e alterações de inventário

`integration/gatepartseq.scala:786–905` e `integration/gatepartrs.scala`. Os nibbles de state2 do menos significativo ao maior guardam saída, lateral 1, traseira A e lateral 3. Laterais pedem entrada forte no fallback vanilla, B é o maior valor delas. Conversão analógica (sinal+16) div 17. Todas as tangentes aceitam conexão.

1. Projetar r=2 pela orientação. Priorizar hasComparatorInputOverride/getComparatorInputOverride do vizinho imediato.
2. Senão obter A analógico. Se A < 15 e vizinho é cubo normal, tentar override um bloco adiante. Se for ar, buscar exatamente um EntityItemFrame no AABB unitário com horizontalFacing igual à direção projetada. Usar seu valor analógico. Caso contrário manter A.
3. Shape 0 entrega A se A ≥ B, senão 0. Shape 1 entrega max(A−B, 0). Mudando entradas, atualizar os três nibbles e os bits visuais de presença, incluindo bit 1 do resultado previsto. Se a saída real difere, agendar 2 e recalcular ao vencer. Só então substituir nibble baixo de state2 e o indicador alto de state e avisar saída 1.

SequentialGatePartT encaminha INeighborTileChangePart, weakTileChanges verdadeiro, só chama onChange para direção traseira, independente do parâmetro weak. Em FMP `BlockMultipart.onNeighborChange` delega a TileMultipart.onNeighborTileChange e getWeakChanges consulta a tile. Implementar os dois hooks Forge no Block, além de neighborChanged e eventos internos. Filtrar por face e origem imediata ou através do cubo. Conferir inventário mudando sem troca de bloco, funil, moldura girada, removida ou duplicada, laterais fracas e montagem vertical. A fonte traz TODO de precisão. Não foi comprovada a entrega de eventos verticais pelo runtime alvo.

## 6. Modelos e estado visual

`integration/components.scala`, ComponentStore, carrega base, chip, alavancas e ponteiro com loadModel, OBJParser em quads e InvertX, combina CCModel, calcula normais e encolhe UVs em 0,0005. A base translada (0,5, 0, 0,5) e recua 0,0002 nas normais. bakeCopy aplica luz, 24 orientações e variantes refletidas com ordem de vértices invertida. TWireModel.rectangulate lê máscaras 32×32, agrupa pixels brancos em segmentos 2×2 e retângulos. WireModel3D gera relevo e WireModel2D compõe sprites. `integration/gaterenders.scala` monta cada Render*, seleciona componentes, torches e trilhas ligadas, desligadas ou desabilitadas em prepare, com prepareInv para itens. GatePart usa CUTOUT estático quando habilitado e passe dinâmico 0.

`transmission/RenderWire.scala` gera centro e braços em DOWN e transforma para a face. modelKey usa dois planos de bits por direção, 00 ausente, 01 canto, 10 reto, 11 interno. Canto desenhado pelo outro lado vira reto. Cache original 3 × 6 × 256 = 4.608 posições sob demanda, aqui 2 × 6 × 256 = 3.072 combinações geométricas antes de cor. Inventário separado. Em `transmission/redwires.scala` o canal vermelho é piso(sinal/2)+60, isolado escolhe off/on por sinal zero ou positivo.

**Java.** Pré-converter os cinco OBJ em quads no preparo de recursos ou no bake, preservando UV e orientação. Registrar sprites antes do stitch e invalidar caches no reload. Usar ExtendedBlockState com propriedade não listada contendo snapshot imutável dos slots, obtido em getExtendedState. IBakedModel.getQuads combina peças por face e máscara, sem mutar a TE nem consultar mundo durante a montagem assíncrona. Separar SOLID dos fios e CUTOUT dos gates e evitar emitir a mesma malha para cada argumento side. Usar tint por slot ou sprite conforme o fio. Invalidar render ao mudar estado visual. Para inventário reutilizar componentes com estado fixo.

Somente três ponteiros exigem tratamento próprio no escopo (`integration/gaterenders.scala:746–879`). Um TESR compartilhado pode pular células sem ponteiros e desenhar só esses componentes. Não reconstruir o chunk a cada frame.

- Timer, centro (8,8), ângulo 2π × (decorrido + fração de tick)/pointer_max ou zero parado.
- Sequencer, mesmo centro, ângulo 2π × ((worldTime mod 4T) + fração)/(4T), negativo no shape 1.
- Counter, centro (11,8), escala 1,2, ângulo **210° + 120° × value/max**, espelhado no shape 1. Inventário 220°. Pode atualizar a malha só ao mudar valor, máximo ou orientação.

## 7. Inventário de recursos e licença

Raiz A = `resources/assets/projectred/`. G = `A/textures/blocks/integration/`, O = `A/textures/obj/integration/`. Na tabela, nome × n significa `G/surface/nome-0.png` até índice n−1. Todos usam `G/base.png` e `O/base.obj`. Trilhas compartilham `G/surface/{bordermatte,wirematte-off,wirematte-on}.png`. Usar minúsculas reais no destino. Todos exceto Randomizer usam tochas procedurais com sprites do jogo `minecraft:blocks/redstone_torch_off` e `minecraft:blocks/redstone_torch_on`, sem redistribuí-los.

| Gate | Máscaras PNG | Extras além dos comuns | GUI |
|---|---|---|---|
| OR | or × 4 | — | — |
| NOR | nor × 4 | — | — |
| NOT | not × 4 | — | — |
| AND | and × 4 | — | — |
| NAND | nand × 4 | — | — |
| Pulse Former | pulse × 3 | — | — |
| Repeater | repeater × 2 | 9 posições da tocha variável | — |
| Randomizer | rand × 7 | O/chip.obj, G/yellowchip{off,on}.png | — |
| RS Latch | rslatch × 2 e rslatch2 × 4 | dois arranjos | — |
| Toggle Latch | toglatch × 2 | O/lever{off,on}.obj, G/lever.png | — |
| Timer | time × 3 | O/pointer.obj, G/pointer.png | GuiTimer |
| Sequencer | nenhuma | O/pointer.obj, G/pointer.png | GuiTimer |
| Counter | count × 2 | O/pointer.obj, G/pointer.png | GuiCounter |
| Comparator | comparator × 4 | O/chip.obj, G/{minus,plus}chip{off,on}.png | — |

Sem OBJ ou GUI próprios nos fios e itens de apoio. Red Alloy usa `G/redalloy.png`. Para Insulated, `G/insulated/<cor>{off,on}.png`, em ordem de meta 1…16 e lã 0…15, conforme WireDef. Na ordem abaixo também se obtém o nome das receitas substituindo lightblue por light_blue, grey por gray e lightgrey por light_gray.

`white, orange, magenta, lightblue, yellow, lime, pink, grey, lightgrey, cyan, purple, blue, brown, green, red, black`

Cada apoio tem um PNG em `A/textures/items/base/{screwdriver,plate,conductive_plate,anode,cathode,pointer,red_ingot,red_iron_comp}.png`. O composto é necessário à fundição original mesmo sem linha própria em SCOPE. O ícone de pointer é distinto da textura do ponteiro no mundo.

**Contagem física do recorte.** 49 máscaras + 3 materiais de trilha + 9 PNGs de base, chips, alavanca e ponteiro + 33 de fios + 8 de itens = **102 PNGs**, mais **5 OBJ**. Conferi os caminhos também nas entradas de `reference/jars/ProjectRed-1.12.2-4.9.4.120-{Base,integration}.jar`, 8 no Base e 99 no integration. Isto verifica presença, não identidade de versões. Não há PNG específico de Timer ou Counter em `A/textures/gui/`.

**Idioma.** 11 arquivos `A/lang/<locale>.lang`. Procurei as chaves exatas `item.projectred.integration.gate|<meta>.name` (metas no §9), `item.projectred.transmission.wire|<meta>.name` (0…16), `item.projectred.core.itemResource.<nome do PNG sem extensão>.name` para os sete materiais e `item.projectred.core.screwdriver.name`. Das 39 chaves, de_DE, en_US, ja_JP, ru_RU, uk_UA, zh_CN e zh_TW contêm 39 cada. fr_FR, it_IT, nl_NL e pt_BR contêm 32 cada. Em pt_BR há nomes antigos como partplate. Remapear e revisar traduções em arquivos de destino minúsculos, inclusive rótulos de GUI hoje literais. A contagem mede chaves, não qualidade da tradução.

**Licença e origem.** `reference/projectred-1.12.x/LICENSE.md` declara MIT, Copyright (c) 2023 MrTJP, ChickenBones, covers1624. É a licença de repositório encontrada para o conjunto local, sem exceção específica identificada em resources. Na distribuição futura incluir o texto integral e atribuição em NOTICE.md e dentro do JAR, conforme a [licença MIT](https://opensource.org/license/mit). Não foi possível autenticar autoria individual de cada PNG, OBJ ou tradução. Os cinco OBJ indicam exportação pelo Blender 2.67, o que não estabelece autoria. Os cabeçalhos Scala antigos dizem “All rights reserved”. Preservar avisos pertinentes. Dependências visuais externas verificadas são as tochas vanilla e a moldura de MrTJPCore (§8). Não estender automaticamente a MIT a esses arquivos nem ao trecho findItemFrame marcado como cópia vanilla. Reimplementar a consulta.

## 8. Telas e mensagens

`integration/guis.scala`, `integration/proxies.scala`, `integration/packethandlers.scala`. TGuiFactory abre NodeGui sem inventário. O cliente recupera a peça por BlockPos + índice byte em partList e confere a interface. MCButtonNode envia PacketCustom no canal PR|Integr. GuiLib.drawGuiBox usa guiExtras, confirmado em `mrtjp/core/gui/GuiLib$.class` no JAR MrTJPCore, recurso `assets/mrtjpcore/textures/gui/guiextras.png`.

| Tela | Controles | Mensagem de edição |
|---|---|---|
| GuiTimer, ID 10, 256×55 | Timer e Sequencer, 6 botões 40×20, ±10 s, ±1 s, ±50 ms. Mostra T × 0,05 com duas casas. | Tipo 1, delta short ±200, ±20 ou ±1 |
| GuiCounter, ID 11, 256×145 | 18 botões 40×20 em 3 linhas, ±10, ±5, ±1. Valor atual só para leitura. Fecha se perder a tile. | Tipo 2, byte 0 máximo, 1 incremento, 2 decremento, depois delta short |

**Custo relativo baixo para desenho, moderado para sincronização.** Dois GuiScreen, 24 GuiButton ao todo, fundo por retângulos vanilla e textos localizados. Reutilizar abertura e envio de delta com posição, slot e identidade da peça. Servidor valida dimensão, distância, chunk carregado, permissão, tipo, campo e delta permitido na thread do mundo. Aplicar limites, marcar dirty, devolver estado autoritativo e fechar ambas as telas ao perder o alvo. Testar dois jogadores editando e remoção durante edição. Esforço incluído na fase 5.

## 9. Survival

As receitas ficam em namespaces irmãos de projectred. Nesta seção C = `resources/assets/projectred-core/recipes/`, I = `resources/assets/projectred-integration/recipes/`, T = `resources/assets/projectred-transmission/recipes/`. Barras separam linhas, ponto é célula vazia. Metas originais de resource_item conferidas em `core/items.scala`. Para o Slim trocar todas as referências projectred-* por itens próprios.

| Resultado | Fonte | Grade ou operação e rendimento |
|---|---|---|
| Plate P, meta 0 | `core/proxies.scala:59` | Fundir Blocks.STONE → 2, XP 0 |
| Conductive plate W, 1 | C/parts/conductive_plate.json | `r/P` → 1 |
| Anode A, 10 | C/parts/anode.json | `.r./rrr/PPP` → 3 |
| Cathode C, 11 | C/parts/cathode.json | `t/P` → 1 |
| Pointer T, 12 | C/parts/pointer.json | `s/t/P` → 1 |
| Red Iron Compound, 251 | C/resource/red_iron_compound.json | `rrr/rir/rrr` → 1 |
| Red Alloy Ingot, 103 | `core/proxies.scala:67` | Fundir 1 Red Iron Compound → 1, XP 0 |
| Screwdriver | C/tools/screwdriver.json | `i../.ib/.bi` → 1, três ferros e duas tintas azuis |
| Red Alloy Wire, 0 | T/red_alloy_wire.json | `.R./.R./.R.` → 12 |
| Insulated Wire, 1…16 | T/insulated/<cor>_insulated_wire.json | `lRl/lRl/lRl` → 12 da cor da lã |
| Recoloração, 1…16 | T/insulated/<cor>_insulated_wire_re_colour.json | Sem forma, um corante alvo + um projredInsulatedWire → 1 |

r = dustRedstone, i = ingotIron, b = dyeBlue, s = stone, t = minecraft:redstone_torch, R = ingotRedAlloy, l = minecraft:wool com meta conforme §7. Nos JSONs com Ore Dictionary usar equivalentes vanilla redstone, iron_ingot, dye meta 4 (lápis-lazúli na 1.12.2), stone e quartz para gemQuartz. Usar o red_ingot próprio para R. Para recoloração aceitar explicitamente os 16 isolados próprios e dye meta 15 − meta da lã. Não incluir Red Alloy no curinga de recoloração. As 16 receitas de produção e as 16 de recoloração foram lidas individualmente.

**Portões.** Cada arquivo em I produz 1 gate. P, W, A, C e T são os componentes acima. W é conductive plate. L = minecraft:lever, Q = gemQuartz. E original = energized silicon chip, meta 21.

| Gate | Meta | Arquivo em I | Grade |
|---|---:|---|---|
| OR | 0 | or_gate.json | PCP/WCW/PWP |
| NOR | 1 | nor_gate.json | PAP/WCW/PWP |
| NOT | 2 | not_gate.json | PCP/CAC/PWP |
| AND | 3 | and_gate.json | ACA/CCC/PWP |
| NAND | 4 | nand_gate.json | AAA/CCC/PWP |
| Pulse Former | 9 | pulse_former_gate.json | ACA/CAC/WWP |
| Repeater | 10 | repeater_gate.json | PCA/ACP/PWP |
| Randomizer | 11 | randomizer_gate.json | PEP/WWW/EWE |
| RS Latch | 12 | rs_latch.json | ACW/WPW/WCA |
| Toggle Latch | 13 | toggle_latch.json | CPP/WLW/CPP |
| Timer | 17 | timer_gate.json | ACA/WTW/PWP |
| Sequencer | 18 | sequencer_gate.json | PCP/CTC/PCP |
| Counter | 19 | counter_gate.json | PCP/WWT/PCP |
| Comparator | 26 | comparator.json | WCW/QWQ/PWP |

**Decisão aplicada à proposta.** Manter PEP/WWW/EWE e substituir os três E por minecraft:glowstone_dust. O original em C/parts/energized_silicon_chip.json usa energized silicon (341) central sobre três plates, com fundição de GLOWINGSILICONCOMPOUND em `core/proxies.scala:65`. Eliminar essa cadeia. O único material adicional à lista de apoio de SCOPE necessário para preservar a fundição é o composto 251, explicitamente pedido nesta auditoria. Mantê-lo como intermediário próprio. Se fosse excluído, seria preciso alterar a obtenção do lingote, por exemplo usando diretamente a grade de ferro e redstone. Não encontrei outro ingrediente que exija mod externo após as substituições. O recorte soma 14 + 33 + 6 = **53 JSONs de crafting** e **2 fundições**, excluindo a cadeia de silício.

## 10. Cleanroom, Java 25 e build futuro

**Alvo confirmado pelo usuário — Java 25 para compilação e execução.** O [Cleanroom](https://github.com/CleanroomMC/Cleanroom) indica Java 25+ e alerta sobre compatibilidade binária antes da versão 1.0. Fixar uma versão do loader e testar o artefato reobfuscado nela. Nenhuma instalação ou versão local do Cleanroom foi validada.

- O [ForgeDevEnv do CleanroomMC](https://github.com/CleanroomMC/ForgeDevEnv) documenta Gradle 9.7.0, RetroFuturaGradle 2.0.3 e Forge 14.23.5.2847 para 1.12.2. É referência de configuração para RFG. Conferir a disponibilidade do par wrapper/plugin na fase 1. Não transportar o build Scala da referência.
- O [build.gradle consultado](https://github.com/CleanroomMC/ForgeDevEnv/blob/master/build.gradle) ainda escolhe toolchain 8/16 e contém opções de compatibilidade ou release 8. Fixar JVM do Gradle, toolchain, compilação do mod com release 25 e launchers de teste em 25. Remover opções conflitantes e Jabel. Não mudar indiscriminadamente a recompilação de fontes legadas do jogo. Confirmar que remapper, ASM, scanner de mods e loader aceitam classes major 69 antes de implementar a rede completa. Executar javap -verbose no artefato final. O template Forge por si só não comprova esse suporte.
- Em `src/main/resources/mcmod.info`, raiz array com um objeto, modid slimgates, nome SlimGates, versão expandida, mcversion 1.12.2, `"dependencies": []`. Deixar também vazios requisitos de mods na anotação. [Metadados Forge 1.12](https://docs.minecraftforge.net/en/1.12.x/gettingstarted/structuring/). Não empacotar Scala, FMP, CodeChickenLib, MrTJPCore ou Project Red. Remover registro de mixins e coremods desnecessários.
- Isolar classes de cliente, GUI, atlas e TESR do carregamento no dedicado. Evitar getDeclaredFields()[0] e mutação global da poeira de `core/propagation.scala`. Conferir nomes e capitalização de recursos em ambiente sensível a caixa. Testar cliente, servidor dedicado, entrada tardia, reload de recursos e reabertura de mundo com o mesmo JAR e sem os mods de referência. Build e compatibilidade real permanecem por verificar.

## 11. Fases, esforço e tamanho

Estimativas de planejamento solicitadas, separadas das medições. Hipótese de uma pessoa familiarizada com Forge 1.12.2, testes funcionais incluídos, sem migração de mundos FMP nem compatibilidade multipart externa.

| Fase | Entrega | Esforço previsto em dias-pessoa | Critério de saída |
|---|---|---:|---|
| 1 | Build Java 25, container, Red Alloy, composto e lingote, render básico e sincronização | 8–13 | JAR carrega no dedicado, seis faces, remoção unitária, cantos, anel, fontes concorrentes, potência por apoio e reload |
| 2 | Insulated nas 16 cores, crafting e recoloração | 2–4 | Matriz 16×16 conecta só diagonal entre isolados, Red Alloy faz ponte, sem potência no apoio |
| 3 | OR, NOR, NOT, AND, NAND, chave e componentes comuns, modelos e agenda | 4–7 | Tabelas verdade por shape, quatro rotações por face, sem polling ocioso |
| 4 | Repeater, Pulse Former, RS e Toggle Latch | 3–5 | Nove atrasos, pulsos curtos, conflito e liberação simultânea, dois prazos na mesma posição |
| 5 | Timer, Randomizer, Sequencer, Counter, pointer e duas GUIs | 6–10 | Parada e retomada, mudança de hora, limites, ponteiros, edição concorrente e persistência |
| 6 | Comparator e regressão integrada | 3–6 | Modos analógicos, inventário direto e indireto, molduras, survival completo |
| **Total** | **14 gates, 17 fios e 8 apoios incluindo composto** | **26–45** | **39 variantes obtíveis, sem dependências externas de mods** |

**Medição em memória.** Os 102 PNGs somam 317.004 bytes e os 5 OBJ somam 6.705 bytes. Empacotando só esses 107 arquivos sob `assets/slimgates/`, mantendo os sufixos originais, com zipfile ZIP_DEFLATED padrão, obtive 235.531 bytes de dados comprimidos e **257.777 bytes de ZIP** com cabeçalhos. Não foi gravado arquivo de teste.

**Previsão do JAR final — 350 a 550 KiB.** Pressupõe os recursos acima sem otimização adicional e orçamento arredondado de 100 a 300 KiB para classes Java, receitas, modelos auxiliares, traduções selecionadas, licença e metadados com suas entradas ZIP. É uma hipótese de tamanho, sem medição de classes futuras. Revisar após o primeiro build reobfuscado e ao fechar a fase 5. O tamanho em disco não mede custo de ticks nem memória de malhas.
