> Nota de nomenclatura — identificadores e nomes de artefatos históricos foram normalizados para SlimGates. Os hashes e resultados históricos permanecem os registrados nas fases.

# Fase 6 · GATE 6B

Versão `slimgates-0.6.0-alpha.2.jar`, **421.888 bytes**. SHA-256 `c7cef1f149cd7f165896ce26abb9f81086a000679537d2b738ce1708a180865d`.

## Entrega

O [GATE 6A](phase6a-report.md) introduziu o log opcional, o item de meta 26, a receita e a lógica. A 6.4 concluiu o modelo e a 6.5 corrigiu a leitura lateral vanilla após verificar o bytecode da dependência original. [Roteiro visual e tabela de fontes](tests-phase6.md).

### Render

Conferido com RenderComparator em `integration/gaterenders.scala` e os chips de `integration/components.scala`. Quatro máscaras de trilhas, tocha (8,2,6), menos em (5,8) e mais em (11,8). O shape 1 reflete a placa e troca as trilhas 1 e 3. Os chips usam a orientação sem reflexão, equivalente ao orient % 24 original. O bit 0 seleciona a indicação prevista e o bit 4 controla a tocha e a inversão da trilha 0. O ícone reutiliza o estado zero. Sem TESR do Comparator.

O cliente contou 151 quads no ícone e no bloco, com 12 retângulos de trilha, 1.536 malhas distintas de Comparator e nenhum sprite ausente. O JUnit novo percorre os 32 estados visuais nos dois modos e verifica a reflexão em 24 orientações. O teste da frente usa a mesma função de orientação do modelo.

Na cena de 256 peças com os 14 tipos, a mediana de quatro medidas do cache foi de 0,93 MiB por cópia usando 24 réplicas. Para uma cópia isolada foi 1,16 MiB e preenchendo todas as combinações foi 35,98 MiB. Em 179 quadros com 200 ponteiros visíveis entre os ticks 60 e 120, a sonda registrou média de 1,93 µs por ponteiro e zero bytes alocados no trecho instrumentado. Esses ensaios de cliente coincidiram parcialmente com outros processos de teste. São verificações funcionais e valores indicativos.

### Por que a lateral falhou

Dois problemas distintos. Na bancada 6A, as placas ponderadas de ouro de níveis 3 e 5 estavam sem apoio, separadas da lateral por um fio. Nos quatro controles, espaçar os circuitos em 5 ou 7 blocos não mudou o resultado. Sem apoio os dois níveis zeraram e a posição da fonte inspecionada continha ar. Com apoio, a memória das entradas foi 0x5030 em ambos os casos. Com A=7, as verificações de integração deram 0x5732 na subtração e 0x5737 na comparação.

Na leitura direta, o 6A interpretava forte como getStrongPower do vizinho. A sonda anterior à correção reproduziu B=0 para alavanca, botão, placa, bloco de redstone e tocha. A revisão da referência mostrou a divergência. Em `integration/gatepartrs.scala`, getRedstoneInput atende a conexão antes de calcMaxSignal. Em `core/rsparttraits.scala`, strong impede a tentativa extra de calcWeakSignal. calcStrongSignal chama RedstoneInteractions.getPowerTo. Conferimos com javap a classe RedstoneInteractions$ em ForgeMultipart 2.6.2.83 e o mapeamento MCP stable 39 de func_175651_c para World.getRedstonePower. No caminho vanilla a chamada considera a potência direcional e o POWER armazenado da poeira. WireWorld reproduz essa leitura lateral com verificação de vizinhos carregados. A traseira e os demais portões foram preservados. Nenhum código de FMP foi incorporado.

## Desempenho do dedicado

Cleanroom 0.6.13-alpha, Java 25, Fugue 0.24.4 e Scalar Legacy 1.0.1, heap fixo de 2 GiB e G1 com log de GC. Log de rodadas desligado, zero linhas de rodada nas medições. A propriedade de diagnóstico e o custo histórico de cerca de 150 µs estão no [README](../README.md). Os ensaios principais foram sequenciais e sem clientes conectados. A medição complementar de períodos longos coincidiu com testes de cliente em outras instâncias.

Tempos em ms do handler WireTicks.tick medido por nanoTime no fim do tick do mundo 0. Média, mediana, p95 por posto superior e máximo incluem ticks vazios. A coluna trabalho indica ticks com processamento sobre o total. [3.802 amostras da versão final](../phase6-bench.csv) e [baseline da Fase 4](../phase4-bench.csv).

| Cenário | Trabalho | Média | Mediana | p95 | Máximo |
|---|---:|---:|---:|---:|---:|
| Fase 4, 2.000 parados | 0/200 | 0,002878 | 0,002400 | 0,0045 | 0,0301 |
| 6B, 2.000 parados | 0/200 | 0,002401 | 0,002000 | 0,0037 | 0,0279 |
| 100 clocks | 100/200 | 1,339359 | 0,623500 | 3,9875 | 5,7828 |
| 1 clock e 50 lâmpadas | 100/200 | 6,624624 | 0,043650 | 52,4140 | 53,5981 |
| 500 Timers e 500 Sequencers ativos | 400/400 | 0,202500 | 0,173150 | 0,3754 | 0,6646 |
| 255 fios em linha | 40/200 | 0,223262 | 0,002300 | 1,4131 | 3,0317 |
| Anel 40 × 40, duas fontes | 40/201 | 0,086514 | 0,000900 | 0,5177 | 0,7503 |
| Grade 20 × 20, quatro fontes | 40/200 | 0,171858 | 0,000900 | 1,0098 | 1,8480 |
| Linha de 100 fios e 50 lâmpadas | 40/201 | 6,063753 | 0,000900 | 60,3424 | 68,9497 |
| Complemento, 500 + 500 longos | 1.000/2.000 | 0,087190 | 0,045000 | 0,1620 | 36,3789 |

- A mesma grade 50 × 40 com mil Pulse e mil Repeaters ficou sem prazo ou alteração. O custo médio ocioso foi 16,6% menor que na Fase 4, diferença de 0,477 µs. Não há regressão observada em repouso. A comparação de duas execuções não prova ganho causal nem estabilidade em todos os cenários. Nos 100 clocks ativos a média anterior era 1,223786 ms e o p95 era 3,6281 ms, ambos menores. Na bancada da Fase 4 o trabalho foi inferido pelas transições de estado e prazo observadas após o handler. Descarte de 50 ticks por etapa.
- Nos fios usamos a diferença do contador de rodadas fora do cronômetro. Oito alternâncias de aquecimento e 40 medidas por circuito, uma a cada 250 ms. Só nos ticks com trabalho, as médias foram 1,105 ms na linha, 0,431 no anel, 0,855 na grade e 30,467 com lâmpadas. Todos os 20 picos acima de 5 ms nos quatro circuitos ocorreram na linha com lâmpadas. O maior coincidiu com GC de 8,667 ms. O comportamento continua compatível com o [diagnóstico de luz e notificações da Fase 1](phase1-report.md). Não foi introduzido orçamento.
- Para os mil portões temporizados, 100 ticks de aquecimento e contagem dos prazos vencidos antes da chamada. Timer de período 40 e Sequencers com passos de 40 a 79 na rodada ativa. No complemento de períodos 2.000 e 1.000, os 998 ticks com um vencimento tiveram mediana 0,0903 ms. Os três picos acima de 5 ms não coincidiram com pausas de GC. A sobreposição com clientes impede atribuir esses picos ao mod. A [medição isolada do 6A](phase6a-report.md) é a referência para esse recorte.

## Regressão e auditoria

- 89 JUnit passaram, incluindo todos os 88 testes do 6A. O build normal e as sondas de integração foram separados. A verificação em src/main não encontrou ITickable.
- Fase 1. Duas fundições, 28 verificações da primeira montagem de slots e duas na reabertura. Cliente recebeu máscara 63 e depois 53. Fios passaram em 26 verificações no dedicado e duas na recarga. Cliente percorreu 1.536 formas de Red Alloy e confirmou sinais internos 0, 17, 136 e 255 com vermelho 60, 68, 128 e 187. A bancada de potência confirmou 39 blocos. O comando foi recusado sem permissão e retornou sinal 253 com a alavanca ligada. A lâmpada passou nos dois estados.
- Fases 2 e 3. O dedicado confirmou 16 produções, 256 recolorações, 32 rejeições, 16 colocações de isolados, 19 receitas de portões e componentes e colocação em vidro e chave nos 14 tipos. O cliente percorreu 3.072 formas dos dois fios com cache, ícones e malhas dos 14 tipos. Dois OR na borda de chunk conservaram prazos 33 e estados 4 e 8 ao reabrir no tick 32. No tick 33 publicaram 20 e 24 uma vez.
- Fases 4 e 5. A bancada de atrasos e latches confirmou 22 verificações e 135 blocos. A ampliada, que repete as anteriores, confirmou 37 verificações antes e depois de reabrir, incluindo pausa do Timer, sorteio, fases e Counter. Foram 135 blocos na criação e 168 na reabertura. Duas instâncias confirmaram Timer, Sequencer e Counter nas três GUIs. Não somar ensaios sobrepostos como casos distintos.
- Fase 6. Passaram 56 verificações analógicas incluindo as 11 de fontes e controle. O cliente consultou os níveis 1 e 15 e o estado de stats. Os testes usaram cópias isoladas do ambiente do usuário.
- [Listagem do artefato](../phase6-jar.txt). 231 arquivos, 52 classes major 69 pertencentes ao pacote do mod, nenhum auxiliar de teste, `dependencies: []` e ambos os avisos legais idênticos aos da raiz. Todos os 102 PNGs e 5 OBJs foram comparados byte a byte com o Project Red. Nenhum sprite vanilla empacotado. [Procedência](../ASSETS.md).

## Falhas de teste e pendências

Ao repetir a bancada em mundo já usado, duas expectativas do Counter falharam porque a montagem deixava as fontes anteriores ativas. Retirando-as antes do salvamento, a repetição completa passou sem mudar o mod. A sonda antiga do Sequencer esperava 32 no NBT. Com hora 6050 e passo 40 a fase é 3, saída 8 e byte −128. A repetição com essa expectativa confirmou duas leituras constantes e o Counter inicial. Na primeira prova do Insulated faltava a cor no NBT artificial. Com cor válida a peça carregou.

A primeira sonda de permissões chamou loadWorld(null) durante o tick de cliente e ocorreu uma NullPointerException em EntityRenderer ao encerrar. As consultas de permissão e os dois estados da lâmpada já haviam passado. Repetimos o circuito com um cliente sem a chamada forçada de loadWorld(null). O comando foi negado antes de op, mostrou 0 → 253 → 0 depois de op e o cliente encerrou normalmente. Três outras janelas de teste permaneceram abertas após desconectar. Elas foram fechadas normalmente e os processos de teste foram conferidos. O build de distribuição repetido sem sondas produziu o mesmo SHA-256 dos ensaios.

A validação humana do [roteiro visual](tests-phase6.md), o modpack completo e comparações lado a lado com Project Red ficam pendentes. As sondas de jogo não cobrem toda a interação manual nem substituem ensaios em mundos do usuário. O controle de poeira vanilla e o perfil interno instrumentado de versões anteriores permanecem como referências históricas. O fechamento mede o handler do JAR entregue.
