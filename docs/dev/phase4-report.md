> Nota de nomenclatura — identificadores e nomes de artefatos históricos foram normalizados para SlimGates. Os hashes e resultados históricos permanecem os registrados nas fases.

# Fase 4 · GATE 4

[Instalação](../README.md) · [Roteiro manual](tests-phase4.md) · [Medições por tick](../phase4-bench.csv) · [Recursos](../ASSETS.md)

## Entrega

`build/libs/slimgates-0.4.0-alpha.1.jar`, **348.345 bytes**. SHA-256 `72c0100284b56e4e5588e42cb49ffaa33c9c3db69e640da5083a42de6c033390`. O build e as instâncias de teste usaram o mesmo artefato. As 45 classes são do pacote do mod, major 69. O JAR inclui os avisos de licença e mcmod.info com dependências vazias. Não inclui as sondas, os testes ou os sprites vanilla. Conferi os 41 arquivos de integração byte a byte contra Project Red, incluindo os 16 novos.

| Meta | Portão | Receita | Quads por peça | Novas malhas |
|---:|---|---|---:|---:|
| 9 | Pulse Former | ACA/CAC/WWP | 151 | 96 |
| 10 | Repeater | PCA/ACP/PWP | 76 | 864 |
| 12 | RS Latch | ACW/WPW/WCA | 116 nos shapes 0 e 1, 176 nos demais | 1.536 |
| 13 | Toggle Latch | CPP/WLW/CPP | 66 | 384 |

P é placa, W placa condutora, A ânodo e C cátodo do mod. L é alavanca vanilla. Os IDs são explícitos e preservam as lacunas. Os cinco portões anteriores mantêm as metas 0 a 4. O registro, o slot, o agendador por mundo e o modelo usam a estrutura da Fase 3.

## Decisões de paridade

- O Pulse publica a subida na amostragem e o RS pode apagar no mesmo instante. O handler drena iterativamente esses contatos antes de terminar o tick. Os eventos reentrantes de vizinhos vanilla continuam na rodada seguinte. Não há ITickable, varredura de peças ociosas ou orçamento de rodada.
- O Repeater mantém a primeira amostra e o prazo já marcado. Após publicar, volta a ler a entrada. O índice de atraso está em Shape. Os latches guardam a memória em State2, separada do byte de entradas e saídas.
- A frase “memória igual à entrada” se aplica ao conflito **10 com 10**. Em `integration/gatepartseq.scala`, SRLatch só reagenda repetidamente nesse caso. Memória 2 ou 8 mantida não causa conflito. O setup grava 0x30 e memória 2. O prazo inicial já vencido produz 0x60 no shape 0 sem fonte. Mantive a peculiaridade de `core/parttraits.scala` que limpa o nibble alto ao espelhar o estado inteiro na configuração. O sorteio injetável usa o mundo em produção.
- Repeater e Toggle atendem clique vazio ou com outro item que não seja a chave, como na referência. A chave gira ou configura e se desgasta em sobrevivência, inclusive nos shapes fixos. A alavanca do Toggle acompanha a saída publicada. A troca da memória pode antecedê-la por dois ticks.
- O render usa os mesmos quads em CUTOUT, sem TESR. No ensaio do cliente, considerando todos os bytes de estado e shapes válidos nas 24 orientações, o cache cresceu de 8.064 para **10.944 listas** e de 16.944 para **57.168 quads distintos**. Crescimento de 2.880 listas e 40.224 quads. São conjuntos sob demanda que incluem estados inalcançáveis em funcionamento normal. Não medi o heap. A primeira captura mostrou iluminação invertida no RS espelhado. Reproduzi com JUnit, corrigi a normal e conferi outra captura.

## Testes

Build JDK 25 e JUnit em cada etapa. **62 passaram**, incluindo os 52 anteriores. Os testes que percorriam implicitamente todo o enum antigo agora delimitam OR a NAND nas tabelas antigas. O teste de máscaras cobre também os novos recursos. O teste de orientação percorre os nove tipos e os shapes válidos.

| Classe | Novos métodos |
|---|---|
| TimedGateTest | `sparseIdsAndPortsAcross24Orientations`, `pulseShortEdgeAndRetriggerNeverExtend`, `repeaterFreezesSampleAndReadsAgainAtAllNineDelays`, `rsSetupConflictReleaseAndFixedDraws`, `rsCycleDropsHighNibbleAndKeepsFirstDeadline`, `toggleSingleDoubleAndManualWhilePending` |
| PartSchedulerTest | `repeaterAndPulseSharePositionAcrossSaveAndOverdueUnload`, `replaceRepeaterAndRetainLatchMemory` |
| GateGeometryTest | `latchMirrorTorchPositionsAndPulseStages`, `mirroredRsTopStillFacesOutward` |

**Jogo automatizado.** Cleanroom 0.6.13-alpha, Java 25, dedicado local com Fugue 0.24.4 e Scalar Legacy 1.0.1. Sondas temporárias separadas do mod, jogador simulado e circuitos por NBT e comandos.

- CraftingManager conferiu 13 receitas de materiais e portões. O jogador simulado colocou os nove portões em vidro, girou e configurou com a chave e clicou sem chave no Repeater e Toggle. Regressão de 16 produções de isolados, 256 recolorações e 32 rejeições.
- No mesmo bloco, Repeater no piso e Pulse no teto receberam a fonte no tick 31. O Pulse ficou alto em 31 e 32 e baixo em 33. O Repeater manteve o prazo 287 ao reabrir no tick 41, ainda estava baixo em 286 e ligou em 287. Um segundo Repeater removido e substituído não disparou o evento antigo. Um terceiro estava em chunk descarregado ao vencer e publicou no primeiro tick após recarregar.
- O dedicado confirmou os nove atrasos, verificando o tick anterior e o vencimento. Verificou também conflito e liberação simultânea do RS e subida dupla e simples no Toggle, totalizando 22 verificações. O ensaio adicional dos circuitos das fases anteriores confirmou 135 blocos/estados com testforblock.
- O cliente entrou no dedicado, percorreu os modelos dos nove portões, conferiu os ícones e as 3.072 formas de fio. Inspecionei capturas no piso, na mão e na barra rápida. O servidor registrou `Connection reset` quando a sonda fechou o cliente após as capturas. O dedicado salvou e encerrou com código 0.

## 4.6 · Handler de fim de tick

Em mundo plano sem jogadores, a sonda externa substituiu a inscrição automática de WireTicks por um encaminhamento que chama o mesmo método uma vez. Mediu `System.nanoTime()` imediatamente antes e depois de `WireTicks.tick` no END do mundo principal. A montagem, as conferências, a emissão dos dados da sonda e o restante do tick ficaram fora do intervalo. Descartei 50 ticks iniciais por cenário e registrei os 200 seguintes, incluindo ticks vazios. P95 é a 190ª observação em ordem crescente. No CSV as colunas finais vêm do debug.log da rodada, vazias quando não houve propagação.

| Cenário | Média ms | Máximo ms | P95 ms | Ticks acima de 5 ms |
|---|---:|---:|---:|---:|
| 2.000 parados | 0,002878 | 0,0301 | 0,0045 | 0 |
| 100 clocks | 1,223786 | 5,1042 | 3,6281 | 1 |
| 1 clock e 50 lâmpadas | 6,799899 | 60,4655 | 52,8187 | 25 |

1. Grade 50 × 40, mil Pulse e mil Repeaters sem fonte. Conferi que estavam carregados, sem prazo e sem rodada de propagação nos 200 ticks.
2. Cem laços sincronizados em grade 10 × 10. Cada NOT de shape 5 aciona um Repeater de dois ticks. Oito fios Red Alloy retornam à traseira. Os 100 Repeaters alternaram em conjunto. O pico no tick 444 incluiu 800 mudanças de sinal e 1.664 avisos.
3. Mesmo laço com mais 100 fios e uma lâmpada lateral a cada dois fios. A cada quatro ticks a saída muda. O desligamento vanilla ocorre antes da próxima subida no mesmo tick, de modo que as 50 lâmpadas aparecem acesas nas leituras de fim de tick. Houve 25 subidas com 108 sinais alterados e 266 avisos cada. Nessas subidas o handler levou em média **53,269212 ms**, dos quais 52,485604 ms nas chamadas externas e 0,135088 ms no cálculo dos fios. O desligamento agendado vanilla fora do handler não entra nessa média.

Na [Fase 1](phase1-report.md) a linha lateral teve média de 32,625 ms por rodada nas alternâncias e o controle de iluminação mediu 67,524 ms de tick total ao ligar. O clock atual inclui ticks sem transição e uma rede de retorno. Esses números não demonstram ganho de velocidade. A concentração nas chamadas a consumidores se repetiu. Nesta fase não cronometrei separadamente a iluminação dentro delas.

**Proposta, sem implementação.** Para investigar os picos, repetir com os clocks defasados e um controle com pedras. Se for necessário limitar trabalho, testar um orçamento de 5 ms entre redes independentes e medir o atraso introduzido. Isso não corta o pico de uma única rede de lâmpadas. Espalhar os avisos dessa rede por vários ticks pode alterar pulsos e sincronismo. Preservar a atomicidade até uma decisão explícita.

## Pendências

Validação humana dos [quatro portões](tests-phase4.md), especialmente instalação em parede e teto, iluminação em diferentes ângulos, desgaste em sobrevivência, itens no chão, recarga na borda entre chunks com jogadores e comparação com Project Red no modpack completo. O ensaio automatizado não substitui a repetição integral dos roteiros manuais anteriores. Nenhum trabalho da Fase 5 foi iniciado.
