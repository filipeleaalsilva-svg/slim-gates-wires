# GATE 5A · Testes de jogo

Use um mundo descartável, com `redlogicslim-0.5.0-alpha.1.jar` no dedicado e no cliente. Faça uma cópia antes de testar em um mundo antigo. Use a aba Redstone ou `/give @p redlogicslim:gate 1 11`, trocando a meta por 17, 18 ou 19. As quatro placas são provisórias, sem GUI nem ponteiro. Coloque pelo item para inicializar as saídas e os prazos.

Como operador de nível 2, mire na peça e use `/redlogicslim signal`. Confira id, face, rotation, shape, in, out e deadline (−1 sem evento). `/redlogicslim set max 80` altera o portão mirado. Tente também um campo inválido e repita sem permissão. O estado deve permanecer intacto. Use ticks de jogo, 20 por segundo a 20 TPS. No piso em rotação 0, frente norte vale 1, direita leste 2, traseira sul 4 e esquerda oeste 8. Ligue indicadores independentes por repetidores voltados para fora. Lâmpadas prolongam o pulso visível.

## Randomizer · 11

Alimente a traseira por dez segundos. Verifique combinações nas três saídas a cada dois ticks, inclusive a possibilidade de repetição ou de todas apagadas. Corte a entrada e confira que conserva o último resultado. Agache e use a chave sucessivamente. Os bits de saída devem ficar restritos às máscaras 11, 9, 10, 3, 1, 2 e 8 na sequência de shapes 0, 1, 2, 4, 5, 6 e 3. Confira a fabricação provisória com pó de glowstone.

## Timer · 17

1. Sem entradas, observe 38 ticks de espera e dois com `out=11`. Confira `max=40` e `pointer_max=38`. Energize a traseira durante a espera, mantenha por mais de um ciclo e confirme prazo −1. Solte e confira uma espera inteira antes do pulso.
2. Use `/redlogicslim set max 100` durante a contagem. O decorrido deve ser preservado. Teste 4 para uma espera de dois ticks e pulso de dois. A redução exata de dois ticks é ignorada no original, por isso use um valor intermediário se necessário.
3. Fora dos chunks de spawn e sem carregadores, ajuste para 600, reinicie pela entrada e anote elapsed após cerca de 200 ticks. Teleporte todos para bem longe, aguarde a descarga e mais de 600 ticks no dedicado. Volte e confira que falta aproximadamente o restante, descontando o tempo que o chunk continuou carregado. Repita com a entrada mantida ativa e confira que permanece parado.

## Sequencer · 18

Deixe o dia correr. Use `/redlogicslim set max 40` e confira 1 → 2 → 4 → 8. Agache com a chave e espere 1 → 8 → 4 → 2. Compare a fase com a parte inteira de `(day % 160) / 40`. Mude o passo para 100 e confira o próximo múltiplo. Com shape 0, logo após começar a fase 1, execute `/time set 200`. Até o prazo antigo a saída pode permanecer em 1. No vencimento ela deve corresponder à hora daquele instante. Repita dormindo à noite com passo 137. Registre day, deadline e out antes e depois.

## Counter · 19

Confirme valor 0, máximo 10, passos 1 e saída traseira 4. Execute em sequência `/redlogicslim set max 9`, `/redlogicslim set incr 3` e `/redlogicslim set decr 2`. Dê três subidas à direita, soltando entre elas. Espere valores 3, 6 e 9, com saída frontal 1 após dois ticks no máximo. Manter alto não repete. A esquerda reduz para 7, depois até zero, sem ultrapassar. Em valores intermediários ambas as saídas ficam apagadas. Em 9, duas subidas simultâneas devem dar 7. Inverta os lados com a chave agachado. Teste também `/redlogicslim set valor 9` e confira a saída após dois ticks.

## Montagem e persistência

- Gire cada tipo quatro vezes no piso, em cada parede e no teto. Compare entradas e saídas com a [tabela da Fase 3](tests-phase3.md#gate-3b--comparação-visual). Teste a chave normal e agachado e o clique vazio. Confira que Timer e Sequencer ainda não abrem tela.
- Use F3+G. Passe um fio pela borda com o portão de um lado e o indicador do outro. Descarregue e recarregue cada lado. Inverta a montagem e quebre uma peça com prazo pendente, recolocando outra no mesmo slot. Nenhum evento antigo deve atingir a substituta.
- Salve, pare e reinicie o dedicado com Timer no meio da espera, Sequencer espelhado, Randomizer sem entrada e Counter em 7. Verifique tempo restante, fase pela hora atual, sorteio retido e valor, limites e passos. Repita no jogo local. Com dois clientes confira a mesma saída nos dois.
- Refaça os roteiros das [fases 1](tests-phase1.md), [2](tests-phase2.md), [3](tests-phase3.md) e [4](tests-phase4.md) com o JAR atual. Anote versão, posição, orientação, estado e passos de qualquer divergência.
