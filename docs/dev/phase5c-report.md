> Nota de nomenclatura — identificadores e nomes de artefatos históricos foram normalizados para SlimGates. Os hashes e resultados históricos permanecem os registrados nas fases.

# GATE 5C · Render dos portões

## Entrega e escopo

`slimgates-0.5.0-alpha.3.jar` reobfuscado, 400.522 bytes. SHA-256 `d2a1525cdc6641bd9227a541d541523f205ec0a56e51f13a78ac6f707765fd2b`. JDK 25, 52 classes do pacote do mod com major 69, sem sondas. Inclui NOTICE.md, LICENSE-ProjectRed.md e mcmod.info com dependências vazias. Os 58 recursos de integração no JAR coincidem byte a byte com a referência, incluindo os 15 PNGs e dois OBJ do [inventário novo](../ASSETS.md#gate-5c). As tochas usam o atlas vanilla.

As regras de aparência seguem `reference/projectred-1.12.x/src/mrtjp/projectred/integration/gaterenders.scala` e `components.scala`. A base, as trilhas, os chips, as tochas e os quadros do Counter usam GateModel e o snapshot publicado para o chunk. Cada ícone tem estado fixo, com os mesmos modelos e transformações de inventário, mão e chão dos demais portões.

| Tipo | Quads no chunk | Quads no TESR | Quads no ícone |
|---|---:|---:|---:|
| Randomizer | 126 | 0 | 126 |
| Timer | 146 | 10 | 156 |
| Sequencer | 31 | 10 | 41 |
| Counter | 111 | 0 | 111 |

No Randomizer os chips respondem às saídas, enquanto as trilhas podem acender por realimentação. A tocha central do Timer segue o padrão apagado da classe OnOffModel. A do Sequencer e a do Counter ficam acesas. O ponteiro do Counter respeita os 220° no ícone e a faixa de 210° a 330° no mundo. O ângulo é arredondado ao grau mais próximo, com erro máximo de 0,5°. Os 121 quadros são compartilhados por estados de luz e possuem versões espelhadas. Valores sucessivos em escalas grandes podem ocupar o mesmo quadro.

## Ponteiros animados

O FastTESR escreve os 40 vértices de cada agulha no lote do Forge. O Timer deriva o início de prazo menos espera e interpola pelo tempo total do cliente mais a fração de tick. Durante inibição ou pulso fica na origem. O Sequencer usa a hora do mundo do cliente e a fração de tick sobre quatro passos, com sentido invertido no shape 1. Após um salto de hora a agulha pode anteceder a correção das tochas até o próximo prazo. O render não altera os agendamentos.

O container só habilita a passagem opaca se houver Timer ou Sequencer. O Forge testa o volume visível e a distância de 64 blocos antes do desenho. Isso não garante oclusão por todo obstáculo dentro do campo de visão.

A sonda externa envolveu a chamada real de renderTileEntityFast com nanoTime e leituras de bytes alocados na thread cliente. Usou um mundo plano com câmera acima de uma grade 20 × 10, 100 Timers e 100 Sequencers. O primeiro enquadramento incluiu mais quatro peças próximas e foi descartado. Na [amostra final](../phase5c-render.csv) de 233 quadros após aquecimento houve exatamente 200 chamadas por quadro, 46.600 no total, **1,806 µs por ponteiro** ou **0,361 ms por quadro**, zero bytes alocados nas chamadas. Os 93 quadros olhando para o céu e os 78 além do alcance tiveram zero chamadas. O tempo mede CPU para produzir os vértices. Não inclui render global, envio posterior do lote, GPU ou reconstrução do chunk.

## Diagnóstico de um vencimento

Uma cópia temporária instrumentada da 5B mediu os intervalos por nanoTime no mesmo dedicado plano, com heap fixo de 2 GiB, log de GC, 500 Timers de período 2.000 e 500 Sequencers de passo 1.000. Dos 2.000 ticks após aquecimento, [998 tinham um único vencimento](../phase5c-cost.csv), sempre de Timer. Os outros dois ticks com atividade tinham 501. Não havia consumidores ou fios ligados. Não houve mudança de algoritmo, política de logs ou orçamento.

| Trecho | Média em µs | Mediana em µs |
|---|---:|---:|
| Fila, pesquisa e entrada em expire | 11,901 | 8,4 |
| Disparo, enfileiramento e som quando aplicável | 15,325 | 9,6 |
| Substituição, prazo, marcação e sincronização | 12,888 | 11,3 |
| WireWorld.refresh | 7,897 | 7,2 |
| Retorno da fila | 0,260 | 0,1 |
| Preparação do lote e solução sem fios | 9,222 | 6,2 |
| Comparação de potência e destinos | 8,301 | 7,1 |
| Verificação dos destinos | 4,716 | 4,4 |
| Releitura das entradas | 16,829 | 16,7 |
| Obtenção do logger e chamada debug em WireTicks.flush | 177,950 | 144,05 |
| Handler completo | 265,437 | 217,45 |

A chamada de log ocupou **67,0% do tempo acumulado**. O debug.log confirma linhas mesmo com zero sinais e zero avisos externos. A medição inclui a execução dessa chamada e eventuais esperas, sem separar formatação e E/S. O tick 1148 levou 26,1064 ms, dos quais 26,0389 ms nesse intervalo, sem GC coincidente. As parcelas não somam exatamente o total devido às fronteiras de medição e ao retorno do handler. Não se deve extrapolar esse custo como constante por peça. Vários vencimentos compartilham o mesmo lote. Uma comparação futura com o logger em níveis diferentes isolaria melhor esse efeito.

### Repetição solicitada após fechar a instância

Os clientes de teste anteriores já tinham saído. A janela restante do Crash Assistant foi fechada normalmente. JUnit foi executado de novo com 83 aprovações e o mesmo hash do artefato. Os ensaios foram sequenciais e usaram mundos novos.

A [segunda medição dos 998 vencimentos únicos](../phase5c-cost-repeat.csv) teve média de **228,23 µs**, mediana de 212,95 µs e máximo de 768,2 µs. O logger continuou sendo a maior parcela, com média de **149,49 µs (65,5%)** e mediana de 143,5 µs. Os demais trechos somados, incluindo a instrumentação, levaram em média 78,74 µs. Nenhuma coleta coincidiu com os 2.000 ticks da repetição. O pico de 26 ms da primeira execução não se repetiu. As amostras de processos a cada quatro segundos detectaram o daemon Gradle e atividade de navegador em segundo plano, sem outra instância do jogo no diagnóstico.

A [nova medição do FastTESR](../phase5c-render-repeat.csv) registrou exatamente 200 ponteiros em cada um de 240 quadros. As 48.000 chamadas levaram **1,724 µs por ponteiro** em média, ou 0,345 ms por quadro, com zero bytes alocados na janela medida por ThreadMXBean. A sonda registrou zero chamadas em 93 quadros olhando para o céu e em 81 quadros além do alcance. Os intervalos usam os ticks de cliente 70 a 150, 190 a 220 e 245 a 270. No primeiro ensaio exploratório o fechamento abrupto do cliente gerou uma desconexão com Connection reset. A sonda passou a sair do mundo antes de fechar o cliente.

## Heap incremental dos modelos

A cena usou 252 peças carregadas em um mundo real de teste. Além da grade de 200 relógios, uma bancada tinha quatro exemplares de cada um dos 13 tipos nas quatro rotações do piso, com fontes, configurações e valores diferentes. A sonda leu os snapshots e populou modelos novos com esses estados e os ícones. A composição dos estados muda entre capturas por causa dos relógios e do sorteio.

Cada leitura usou a diferença de heap ocupado na JVM cliente (totalMemory menos freeMemory), com três solicitações de GC separadas por 100 ms antes de cada leitura. Os modelos já existiam vazios antes da medição. Os valores correspondem ao crescimento ao preencher caches, sem contar atlas, memória da GPU ou todo o jogo. Quatro amostras por cenário em cada execução.

| Cenário | Primeira média | Repetição após fechar a instância | Listas de estados e componentes na repetição |
|---|---:|---:|---:|
| Cena típica, leitura direta | 1,51 MiB | 1,44 MiB | 71 e 538 |
| Cena típica, 24 cópias divididas por 24 | 0,88 MiB | **0,89 MiB** | 71 e 544 por cópia |
| Todas as combinações | 33,44 MiB | **33,88 MiB** | 18.096 e 13.969 |

A leitura direta sofre interferência de outras alocações e liberações. Uma das diferenças da primeira série foi negativa. Por isso a estimativa escolhida é a média por cópia ao preencher 24 caches independentes com o mesmo conjunto. Na repetição, as quatro leituras por cópia ficaram entre 0,837 e 0,909 MiB. [Dados iniciais](../phase5c-heap.csv) e [repetição](../phase5c-heap-repeat.csv).

O ensaio exaustivo percorreu 13 tipos, seis faces, quatro rotações, todos os shapes, os 256 bytes de estado e todos os ângulos discretos do Counter, incluindo combinações que o jogo normal não produz. Os nove modelos anteriores tinham 10.944 listas de estado e 15,49 MiB na medição histórica. O acréscimo exaustivo foi de 7.152 listas e aproximadamente 18,39 MiB.

A cena realista ficou abaixo dos 25 MiB. Mantive o cache sem limite adicional. Se medições em modpacks mostrarem crescimento persistente, a proposta é limitar primeiro a retenção de agulhas do Counter por recência de uso e medir as reconstruções em chunks com muitos valores distintos. A sonda temporária e os contadores de diagnóstico ficaram fora do JAR.

## Validação de jogo

Cleanroom 0.6.13-alpha e Java 25 com Fugue e Scalar Legacy. Os ensaios locais automatizados confirmaram os 13 ícones sem sprites ausentes, as 18 receitas, colocação e uso da chave nos 13 tipos, os circuitos da bancada e a carga do dedicado. A conferência das capturas cobriu placas no piso. JUnit cobre máscaras e geometrias, orientação nas 24 combinações, bits das luzes, início, pulso, sentido e ângulos do Counter.

O [roteiro manual](tests-phase5.md) inclui a inspeção nas paredes e teto, itens na mão e no chão, recarga de recursos, sincronismo entre dois jogadores e a combinação com outros mods. Esses cenários não foram repetidos integralmente nesta etapa.
