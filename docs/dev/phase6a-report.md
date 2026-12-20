> Nota de nomenclatura — identificadores e nomes de artefatos históricos foram normalizados para SlimGates. Os hashes e resultados históricos permanecem os registrados nas fases.

# Fase 6 · GATE 6A

Entregue até 6.3 na branch `fase-6`. O Comparator usa a placa plana provisória. O espelhamento gráfico, as trilhas, os chips, a tocha e o ícone definitivo aguardam 6.4. Nenhum PNG ou OBJ novo.

## Rodadas e custo do handler

`WireTicks.flush` mantém contadores cumulativos em memória, disponíveis para operador via `/slimgates stats`. A opção de inicialização `-Dslimgates.debug=true` habilita o log de rodadas. Desligada, o retorno precede a busca do logger, a montagem dos argumentos e a formatação. No ensaio de integração com a opção ligada, o dedicado escreveu 15 rodadas e o comando confirmou debug=true.

Medição por System.nanoTime em torno de WireTicks.tick no fim do tick do mundo 0, dedicado Cleanroom 0.6.13-alpha, Java 25, G1, `-Xms2G -Xmx2G -Xlog:gc*:file=gc.log:time,uptime`, sem jogadores. Descarte de 100 ticks de aquecimento por execução. Tempos em ms por chamada, p95 por posto superior. [Amostras em ns](../phase6a-bench.csv).

| Cenário | n | Média | Mediana | p95 | Máximo | > 5 ms |
|---|---:|---:|---:|---:|---:|---:|
| 5C, log original | 998 | 0,255814 | 0,19730 | 0,3385 | 23,7422 | 2 |
| 6.0, log desligado | 998 | 0,089133 | 0,08315 | 0,1454 | 0,4491 | 0 |
| 6.3, 200 Comparators ociosos | 400 | 0,001672 | 0,00100 | 0,0031 | 0,0338 | 0 |

As primeiras duas execuções usaram 500 Timers de período 2.000 com fases distribuídas e 500 Sequencers de passo 1.000, em grade 40 × 25 com espaçamento de três blocos. Dos 2.000 ticks por execução, selecionamos os 998 com um único Timer vencido. Excluímos 1.000 vazios e dois com 501 vencimentos. A média caiu 65,2% e as linhas de rodada em debug.log passaram de 1.051 para zero no processo completo. Nenhuma coleta nas três janelas, inclusive nos dois picos anteriores. A diferença entre execuções inclui variação do sistema e da JVM.

Com 200 Comparators, os contadores permaneceram em uma rodada de montagem, zero sinais alterados e zero avisos. Nenhum vencimento ou rodada adicional nos 400 ticks. Sem ITickable em src/main. Sem fila ou lote pendente, o handler retorna sem percorrer peças.

## Comportamento e paridade

- Item gate meta 26 em en_us e pt_br. A receita `recipes/gate_comparator.json` usa WCW/QWQ/PWP com gemQuartz.
- GateLogic recebe os lados r1 e r3 e a traseira r2. B é o maior lado. O modo 0 entrega A quando A ≥ B e zero no restante. O modo 1 entrega max(A − B, 0). Chave agachada alterna os modos. Os lados têm o mesmo peso.
- Como em `integration/gatepartseq.scala` (Comparator), State2 é um short NBT lido sem sinal. Do nibble baixo ao alto guarda saída publicada, r1, A e r3. PartScheduler mantém o prazo de dois ticks e usa a amostra mais recente. Mudar só o modo pode manter o bit de previsão anterior até mudar uma entrada. Preservamos essa peculiaridade. O comando `/slimgates signal` mostra A, B e analog para a saída publicada. O campo out continua binário.
- WireWorld usa a conexão do slot para ler fio Slim por (sinal + 16) / 17. A exigência de potência forte lateral vale para a consulta vanilla sem conexão. A infraestrutura binária anterior aceitava potência fraca. O caminho específico usa getStrongPower nas laterais e conserva os demais portões. Na frente, FaceSnapshot agrega por direção os níveis forte e fraco e o primeiro fio recebe nível × 17. FaceTile publica também mudanças entre dois níveis positivos.
- Na traseira prevalece o override direto. Com nível abaixo de 15 e cubo normal, consulta o segundo bloco. Na ausência de override e com ar, a busca própria aceita uma única moldura voltada para a direção da traseira. Consultas a posições não disponíveis são evitadas.
- FaceBlock filtra onNeighborChange pela traseira a uma ou duas células e enfileira a posição do container. getWeakChanges permite aviso através do sólido. Continua ativo o caminho comum de neighborChanged. O vanilla de base restringe o aviso de inventário ao plano horizontal. No fonte com patches Forge (`build/rfg/minecraft-src/java/net/minecraft/world/World.java`, updateComparatorOutputLevel), o laço usa EnumFacing.VALUES nas seis direções. No dedicado, um baú acima da placa de parede atualizou 0 → 1 → 15 → 0. Em ambientes com aviso apenas horizontal, mudanças verticais de conteúdo podem aguardar outro evento de vizinho. Não há polling.

## Verificação

Build Java 25 aprovado com 88 JUnit, incluindo os 83 anteriores. Os cinco novos métodos em ComparatorTest cobrem as 8.192 combinações dos modos, prazo e NBT até 65535, previsão após troca de modo, portas nas 24 orientações e potência direcional com conversão para fio.

No dedicado com Fugue e Scalar, a primeira montagem lateral falhou com entradas zeradas. A sonda foi repetida com apoio sob as placas de pressão e maior distância entre montagens, sem mudar o mod. Passaram 45 verificações analógicas. Os fios laterais forneceram 51 e 85 internos e A=7 produziu 7 ou 2 conforme o modo. O ensaio incluiu fonte lateral fraca rejeitada e forte aceita, atraso, baú direto, vertical e através de pedra, funil, forno, moldura girada de 1 para 7, remoção, lâmpada, pistão, repetidor, comparador vanilla e fio de 17 para 255. Também passaram 19 receitas, colocação em vidro e chave nos 14 portões, 16 cores de fio, 16 receitas de produção, 256 recolorações e 32 rejeições.

Cliente automatizado conectado ao dedicado confirmou pelo chat A e analog de 1 para 15 com B=0, e stats com a opção desligada e ligada. As sondas ficaram fora do artefato. O [roteiro manual](tests-phase6.md) permanece para o usuário, em particular rotações no mundo, baú abaixo, oito rotações da moldura, borda de chunk e recarga com prazo pendente. A regressão integral das fases anteriores fica para 6.5.

`build/libs/slimgates-0.6.0-alpha.1.jar` tem 403.941 bytes, 52 classes major 69 no pacote do mod, dependencies vazio e os dois avisos de licença. Os 58 recursos de integração conferidos coincidem byte a byte com a referência. SHA-256 idêntico no build, cliente e dedicado da última rodada.

`56bdd3c4f428fc3a3fdb7ab291bfe9cc0dbec0ec853f52cdc19cc992f10d5c27`
