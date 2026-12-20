> Nota de nomenclatura — identificadores e nomes de artefatos históricos foram normalizados para SlimGates. Os hashes e resultados históricos permanecem os registrados nas fases.

# GATE 5B · Telas, rede e medições

## Entrega

`slimgates-0.5.0-alpha.2.jar`, 373.244 bytes, SHA-256 `bf8900f50c67c87a43f900cbe659b014d274a9fd5c6912727db6141c9f3b8d6a`. O build final e os arquivos usados nos dois clientes e nos dedicados têm o mesmo hash. O JAR inclui 51 classes do pacote do mod, major 69, sem sondas, com dependências vazias no mcmod.info e com os dois avisos legais. Nenhum recurso gráfico novo. As quatro placas continuam provisórias.

O [contrato de ajustes](phase5b-limits.md) foi registrado antes da implementação. A tela vanilla usa botões, texto e retângulos. Esc fecha e cada clique envia uma variação pelo canal `slimgates` com SimpleNetworkWrapper. O servidor processa na thread do mundo e confere alcance, dimensão, jogador, proteção do bloco, slot e identificador temporário da instalação. O valor absoluto vem do servidor. A sincronização normal do container leva o máximo, o valor e o prazo. Durante a contagem do Timer, o início é recuperável por `Deadline - PointerMax`. No Sequencer a referência é a hora do mundo. Não há pacote periódico de animação.

## Testes

- Gradle em JDK 25 passou com 81 JUnit, nenhum ignorado. Os seis novos são `minimalNbtStartsOnceAndRetainsPendingOutput`, `frozenDayKeepsSameOutputAcrossDeadlines`, `rejectsMissingWrongOrReplacedGateAndInvalidReach`, `onlyExposedButtonsCanEditAndStepsClamp`, `periodsSaturateWithoutOverflow` e `packetRoundTripRejectsExtraOrMissingBytes`.
- Dedicado Cleanroom 0.6.13-alpha com Fugue 0.24.4 e Scalar Legacy 1.0.1, dois clientes automatizados locais. Ambos abriram e fecharam as três telas. A sonda acionou os botões de um jogador. Os dois viram Timer com 60 ticks, Sequencer com passo 60 e Counter com máximo 20, incremento 6 e decremento 2. As capturas em inglês foram conferidas. Reiniciar o processo e consultar o mundo salvo confirmou os três ajustes.
- O JUnit de NBT mínimo falhou antes da correção. O carregamento inicial e a leitura de NBT em uma peça já carregada agora restauram as saídas e prazos, cancelando entradas substituídas. O dedicado recebeu `/setblock` só com Type e Gate. O Timer avançou de prazo 842 para 922. O Counter partiu de 0 com saída 4. Os sete testes de bloco da reabertura e nova montagem passaram.
- Com `doDaylightCycle=false`, hora 6050 e passo 40, a fase é 3 e a saída permanece 8, como no original. A primeira sonda esperava incorretamente 2. Corrigida a expectativa, o dedicado confirmou o byte −128 nas duas leituras, com prazos 834 e 924. O teste unitário verificou cem disparos nos dois sentidos. O agendador continua recalculando o limite. Com a hora congelada um tick antes da fronteira, isso pode ocorrer a cada tick. Não foi criado índice de alteração de hora.
- A receita original em `reference/projectred-1.12.x/resources/assets/projectred-core/recipes/parts/pointer.json` usa `forge:ore_dict` com `stone`. O Slim agora faz o mesmo. O CraftingManager concordou com o registro nas metas 0 a 6. Neste ambiente apenas 0 pertence a `stone`. Outros mods podem acrescentar entradas. A sonda confirmou as 18 receitas e a colocação e configuração dos 13 portões.
- [Validação manual restante](tests-phase5.md) inclui interfaces em português, cliques simultâneos, proteção de spawn, afastamento ou remoção com tela aberta e importação via WorldEdit ou estruturas no modpack. A validação dos pacotes inválidos foi unitária. A bancada usou jogadores operadores e não repetiu integralmente os roteiros antigos.

## Desempenho do handler

Mesmo método do [5A](phase5a-report.md), uma chamada real de WireTicks.tick por END do mundo principal, entre leituras de nanoTime. Sonda externa, grade 40 × 25, sem consumidores ou jogadores. Contagem de prazos, validação dos slots, horário de parede e impressão fora do intervalo. Cada execução descartou 100 ticks antes das amostras. JVM Java 25 com G1, `-Xms2G -Xmx2G -Xlog:gc*:file=gc.log:time,uptime`. Tempos em ms e p95 pelo posto superior. [CSV das duas rodadas válidas](../phase5b-bench.csv) e [CSV anterior](../phase5a-bench.csv).

| Cenário | Média | Mediana | p95 | Máximo | Ticks com vencimento |
|---|---:|---:|---:|---:|---:|
| 5A original | 0,434620 | 0,350050 | 0,5919 | 13,9358 | 400/400 |
| 5B, repetição curta | 0,368729 | 0,336350 | 0,5757 | 1,5386 | 400/400 |
| 5B, períodos longos | 0,117963 | 0,087200 | 0,2966 | 4,9214 | 1.000/2.000 |
| Longos, apenas ticks sem vencimento | 0,002536 | 0,002000 | 0,0054 | 0,0366 | 0/1.000 |
| Longos, apenas ticks com vencimento | 0,233389 | 0,210900 | 0,3111 | 4,9214 | 1.000/1.000 |

Nos períodos curtos, 500 Timers de ciclo 40 e 500 Sequencers com passos de 40 a 79 produziram 13.550 vencimentos. Nos longos, os 500 Timers de ciclo 2.000 começaram com defasagens de quatro ticks. Houve mil transições de Timer, incluindo o fim de cada pulso. Os 500 Sequencers com passo 1.000 compartilham a hora e venceram juntos duas vezes. O máximo ocorreu no tick 1026, com 501 vencimentos.

A média sem vencimentos ficou próxima dos 0,002878 ms da Fase 4 com 2.000 peças paradas. A média da rodada longa inteira foi maior, pois metade dos ticks tinha trabalho. A comparação com mil peças fixas é compatível com custo ligado aos vencimentos. Não estabelece por si só uma lei de escala para outros tamanhos de fila. Não houve otimização nem orçamento.

### Interferência e GC

Amostras de processos a cada quatro segundos, registrando uso acima de 0,02 s de CPU no intervalo ou memória residente acima de 1 GiB. Na primeira rodada longa havia um javaw com até 13.309 MiB e 8,03 s de CPU em um intervalo. Descartei a rodada e repeti após o fechamento dos clientes. O único pico acima de 5 ms nessa rodada descartada ocorreu às 00:33:58,016 de 13/12/2026 (UTC−3), tick 1026, 5,0127 ms. O gc.log não registrou coleta coincidente.

Nas janelas válidas, 00:35:12,392–00:35:32,343 e 00:48:40,250–00:50:20,200, nenhuma outra JVM apareceu nessas amostras. Não foi identificado processo externo comparável em carga. O maior uso externo por processo em um intervalo foi 1,14 s de CPU e o maior conjunto residente foi 614 MiB. A amostragem pode perder processos breves. Nenhuma coleta apareceu nos logs nessas janelas e nenhum tick passou de 5 ms. Não há como atribuir os picos históricos do 5A a GC com os dados disponíveis.
