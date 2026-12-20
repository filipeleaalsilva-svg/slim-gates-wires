> Nota de nomenclatura — identificadores e nomes de artefatos históricos foram normalizados para SlimGates. Os hashes e resultados históricos permanecem os registrados nas fases.

# Fase 5 · GATE 5A

## Entrega

`slimgates-0.5.0-alpha.1.jar` reobfuscado, 362.159 bytes, SHA-256 `e181a28613658aa502c1122d53f097b6f0545cf2c2e5bbf76b432805069ac126`. Mesmo arquivo no cliente e nos dedicados de regressão e desempenho. As 46 classes são do pacote do mod, major 69, sem auxiliares de ensaio. O JAR contém NOTICE.md, LICENSE-ProjectRed.md e mcmod.info com dependências vazias. A comparação binária confirmou os 41 recursos de integração anteriores e o novo ícone do ingrediente Pointer contra Project Red. Ver [inventário](../ASSETS.md).

O GATE cobre 5.0 a 5.4. As quatro placas reutilizam a base de seis quads. Os nomes estão em inglês e português. Ainda não há telas, rede de ajustes por GUI, ponteiros, arte final ou Comparator. Use o [roteiro de jogo](tests-phase5.md) para os comandos de operador e critérios de aprovação.

## Comportamento

| Meta | Portão | Regra verificada |
|---|---|---|
| 11 | Randomizer | Entrada 4. Sorteios de 0 a 7 deslocados para os três bits de saída e filtrados pelo shape. Mantém ao desligar. A amostragem ativa também consome sorteio antes do disparo. Receita provisória com glowstone. |
| 17 | Timer | Entradas 14, saídas 11. A espera padrão de 38 ticks mais o pulso de dois dá período 40. O mínimo exibido de 4 corresponde a 2 internos. A comparação original com o máximo interno ignora uma redução exata de dois. |
| 18 | Sequencer | Uma saída ativa por passo de 40 ticks, mínimo 4. Usa a hora do mundo e inverte as laterais no shape 1. |
| 19 | Counter | Começa em zero, máximo 10, passos 1. Nas subidas simultâneas soma, satura, subtrai e satura. Inverte as entradas antes de detectar bordas. Saída 4 em zero, 1 no máximo. |

O Counter conserva a comparação da saída com o byte inteiro e as peculiaridades de limitar o valor pelo pedido bruto e preservar os passos ao reduzir o máximo. O comando de depuração `set valor` publica a mudança após dois ticks. Ajustes de máximo aceitam 1 a 32.767 no Counter e os passos são limitados ao máximo quando editados.

`WireTicks` consulta as filas por mundo no fim do tick. Sem prazos e sem lote retorna sem percorrer peças. Não há ITickable em src/main. O limite de segurança de 10.000 rodadas imediatas emite aviso e guarda o restante para o tick seguinte. Não foi aplicado orçamento de tempo ou de portões.

O Timer inibido fica sem prazo. O NBT guarda o decorrido da contagem para retomar pelo restante no carregamento. Se já venceu, roda na primeira oportunidade. O fim do pulso usa prazo absoluto. A edição preserva a contagem corrente. O Sequencer agenda o próximo limite usando o resto da hora pelo passo e refaz o cálculo ao editar, carregar ou espelhar.

**Salto de hora.** Após dormir ou usar `/time set`, o original corrige no tick seguinte. Aqui a saída pode ficar antiga até o vencimento já agendado, no máximo um passo em condições normais. Nesse instante lê a hora atual e volta a alinhar os limites. O teste simula o salto. Uma opção futura seria manter um índice de Sequencers carregados e comparar a variação da hora com a do tempo total uma vez por mundo com índice ativo. Só uma descontinuidade exigiria recalcular os prazos desse índice. Seria preciso distinguir também o ciclo de dia congelado. Essa proposta não foi implementada.

## Medições

### Heap anterior à expansão

Em quatro inicializações isoladas do cliente 0.4.0-alpha.1, a sonda mediu heap usado com `totalMemory() - freeMemory()` antes e depois de preencher 10.944 listas de um GateModel novo, mantendo o modelo alcançável e solicitando GC três vezes por leitura. A média do aumento foi **16.246.728 bytes (15,49 MiB)**. É uma aproximação pela diferença da JVM inteira, sujeita a outras alocações. [Leituras em bytes](../phase5a-heap.csv).

### Dedicado com 1.000 portões

Minecraft 1.12.2, Cleanroom 0.6.13-alpha, Java 25, Fugue 0.24.4 e Scalar Legacy 1.0.1. Sem cliente conectado, fios ou consumidores. Grade 40 × 25 com três blocos entre centros. Os 500 Timers têm período 40 e início distribuído pelas 40 posições do ciclo. Os 500 Sequencers usam passos de 40 a 79 em rodízio, pois os de mesmo passo compartilham a fase da hora do mundo. Hora inicial 6000.

A sonda externa encaminhou o evento ao handler real uma vez e mediu apenas a chamada a `WireTicks.tick` com `System.nanoTime()`. Fora da janela contou vencimentos antes e verificou se cada prazo avançou depois. Após 100 ticks de aquecimento registrou [400 ticks consecutivos](../phase5a-bench.csv), de 126 a 525. Os números medem o handler, não a duração total do tick do servidor.

| Média | p95 por posto 380 | Máximo | Ticks com trabalho |
|---:|---:|---:|---:|
| 0,434620 ms | 0,591900 ms | 13,935800 ms | 400/400 |

Os Timers tiveram 10.000 vencimentos, de 24 a 26 por tick. Os Sequencers tiveram 3.550 em 155 ticks, até 87 juntos. Dois ticks ultrapassaram 5 ms. O tick 381 levou 8,9808 ms com 26 Timers e 13 Sequencers. O 408 levou 13,9358 ms com 26 Timers e nenhum Sequencer. A medição não identifica a causa dos picos. Uma repetição com registro de GC e amostragem da thread do servidor ajudaria a investigá-los.

## Validação e limites

- Gradle com JDK 25 passou com 75 JUnit, incluindo 13 novos. Cobrem o laço patológico, sorteios injetados, máscaras, inibição, edição durante ciclo e pulso, pausa, prazo vencido, hora e espelhamento, salto temporal, múltiplos slots, saturação, comparação do byte e persistência dos campos.
- No dedicado, 18 receitas conferidas pelo CraftingManager, 13 tipos colocados em vidro e ajustados com chave, 16 isolados, 16 receitas de produção, 256 recolorações e 32 rejeições. O Forge recusou a primeira receita de Pointer por faltar variante na pedra. O ensaio passou após fixar meta 0.
- O dedicado confirmou 135 consultas de bloco e 37 verificações da sonda, incluindo os atrasos e latches anteriores. Observou oito saídas distintas do Randomizer e retenção, Counter até o máximo e descida, quatro fases espelhadas, pulso e reinício do Timer. A primeira descarga falhou porque markDirty em onChunkUnload consultava o bloco após a gravação e recarregava o chunk. Removida a chamada, o chunk remoto permaneceu fora por 50 ticks e o Timer retomou com 28 restantes.
- Na bancada com cliente automatizado, os comandos consultaram os quatro tipos e editaram os dois relógios e o Counter. A montagem artificial por NBT com `/setblock` ignora a inicialização do item e pode deixar o Sequencer sem prazo ou o Counter sem saída inicial. A sonda de colocação normal confirmou a inicialização de ambos.
- Pendem validação humana das montagens, bordas, rotações, sono real, persistência após reiniciar o processo, dois clientes e repetição integral dos roteiros anteriores no modpack. Os ensaios automatizados usaram instâncias isoladas.
