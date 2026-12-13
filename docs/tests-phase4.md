# Roteiro manual · GATE 4

Use um mundo de teste com o mesmo `redlogicslim-0.4.0-alpha.1.jar` no servidor e cliente. Em criativo, procure os quatro itens na aba Redstone ou use `/give @p redlogicslim:gate 1 9` com meta 9, 10, 12 ou 13. Operadores de nível 2 podem mirar na placa e executar `/redlogicslim signal`. Confira id, face, rotation, shape, in, out, memory ou index, delay e deadline. Prazo −1 significa sem evento pendente.

Comece no piso, rotação 0. Frente norte = 1, direita leste = 2, traseira sul = 4, esquerda oeste = 8. Use alavancas independentes, fios curtos e repetidores vanilla voltados para fora como indicadores. Para contar ticks, registre o instante da amostra e da mudança em `World.getTotalWorldTime()` com uma sonda ou depurador no dedicado. O relógio de dia e a duração aparente da luz de uma lâmpada não servem para essa medição. Um tick de redstone convencional equivale a dois ticks de jogo.

## Pulse Former · 9

| Entrada traseira | Saída esperada |
|---|---|
| 0 estável | 0 |
| 0 → 4 no tick T | 1 no próprio T |
| 4 mantido ou retorno a 0 | 1 em T+1 e 0 em T+2 |
| Mantida alta após T+2 | 0 até outra subida |

Use uma fonte de pulso curto. Confira o prazo original ao retirar a fonte antes do fim. Para duas transições no mesmo tick use a simulação de eventos do JUnit ou uma sonda que entregue as duas amostras antes do vencimento. Uma nova subida durante a saída alta não estende T+2. Confira também a saída com um fio de liga vermelha e depois com um isolado.

## Repeater · 10

Clique sem chave ou use a chave agachado. O índice volta a 0 depois de 8. Para cada índice, faça uma subida e uma queda, aguardando a estabilização entre elas.

| Índice | 0 | 1 | 2 | 3 | 4 | 5 | 6 | 7 | 8 |
|---|---|---|---|---|---|---|---|---|---|
| Atraso D em ticks de jogo | 2 | 4 | 6 | 8 | 16 | 32 | 64 | 128 | 256 |

A saída frontal copia a entrada traseira de T em T+D. No índice 8, retire a fonte no meio do atraso. Confira que o prazo não muda e que a saída sobe em T+256, relê a entrada e cai em T+512. Alterar o índice durante a espera deve afetar apenas o próximo agendamento.

## RS Latch · 12

Teste os quatro shapes com a chave agachado. A troca espelha os bits laterais, limpa o nibble de saída e agenda nova avaliação. Após a estabilização, use a tabela decimal.

| Entrada lateral | Memória | Saída 0 | Saída 1 | Saída 2 | Saída 3 |
|---|---|---:|---:|---:|---:|
| 0 | mantém | mantém | mantém | mantém | mantém |
| 2 | 2 | 6 | 3 | 4 | 1 |
| 8 | 8 | 9 | 12 | 1 | 4 |
| 10 | conflito | 0 | 0 | 0 | 0 |

Mudar a memória derruba a saída imediatamente. Aguarde dois ticks para a nova saída. Em conflito, confira novo prazo a cada dois ticks. Solte primeiro um lado e veja o outro vencer. Depois, usando uma fonte comum com percursos iguais, solte ambos de uma vez. A memória deve ficar em 2 ou 8. Repita para os arranjos espelhados. Nos shapes 0 e 1 há contatos compartilhados de entrada e saída.

## Toggle Latch · 13

Comece sem fonte, memória 0 e saída 1. Uma subida isolada de 2 ou 8 alterna a memória imediatamente e a saída em dois ticks (memória 1 → saída 4, memória 0 → saída 1). Uma queda não alterna. Subir os dois lados simultaneamente a partir de zero não alterna. Com um lado já alto, elevar o outro alterna. Repita clicando sem a chave e observe a alavanca do modelo após a publicação da saída.

## Persistência, orientação e aparência

1. Na mesma célula, instale Repeater no piso com índice 8 e Pulse no teto, ambos com traseira sul. Ligue a fonte. Confira o pulso de dois ticks e o prazo longo independente. Remova o Repeater antes de vencer, desligue a fonte e recoloque. O antigo prazo não deve disparar na peça nova.
2. Repita sem remover. Salve e feche normalmente durante os 256 ticks. Reabra e confira o mesmo prazo absoluto, índice e saída no vencimento. Confira também a memória dos dois latches após recarga.
3. Com F3+G, monte uma linha cruzando a borda de chunk longe do spawn. Saia do alcance de carregamento enquanto o Repeater espera. Após mais de 256 ticks com o servidor ativo, volte. Um prazo vencido deve rodar no primeiro tick disponível. Teste também retirar e recolocar a fonte do outro lado da borda.
4. Em piso, quatro paredes e teto, gire cada portão quatro vezes com a chave. Use a [tabela de orientação](tests-phase3.md#gate-3b--comparação-visual). Em sobrevivência, confira desgaste a cada uso, inclusive agachado no Pulse e no Toggle, que preservam a configuração.
5. Compare cada ícone com o modelo colocado sem alimentação. Observe o pulso, as nove posições da tocha do Repeater, os dois arranjos e os dois espelhos do RS, a alavanca e as duas tochas do Toggle. Verifique GUI, mão, chão e F3+T. Compare um segundo cliente no dedicado. Repita os roteiros de [fios](tests-phase1.md), [isolados](tests-phase2.md) e [portões anteriores](tests-phase3.md).
