# GATE 5B · Contrato dos ajustes

Definido antes de implementar as telas. Referência em `reference/projectred-1.12.x/src/mrtjp/projectred/`, arquivos `integration/guis.scala`, `integration/gatepartseq.scala` e `core/Configurator.scala`.

| Campo | Original | Servidor Slim |
|---|---|---|
| Timer, ciclo completo | Mínimo de max(4, minTimerTicks), padrão 4. Sem teto explícito além de Int. | 4 a 2.147.483.647 ticks, incluindo dois de pulso. Armazena ciclo menos dois. |
| Sequencer, passo | Mesmo mínimo e tipo do Timer. | 4 a 2.147.483.647 ticks por fase. O cálculo do ciclo usa long. |
| Counter, máximo | 1 a 32.767 | 1 a 32.767 |
| Counter, incremento e decremento | 1 até o máximo ao editar o passo | Mesmo limite. Reduzir o máximo preserva os passos anteriores até editá-los. |
| Counter, valor | 0 até o máximo, apenas leitura na tela | Igual. O comando de operador continua separado. |

Os botões dos relógios enviam apenas ±1, ±20 ou ±200 ticks. Os do Counter enviam ±1, ±5 ou ±10 na linha escolhida. A soma usa long antes da conversão para int, saturando nos extremos. Mantêm-se as peculiaridades do Timer ao reduzir exatamente dois ticks e do Counter ao limitar o valor pelo pedido bruto.

O servidor calcula o resultado a partir do estado atual. Recusa mensagens malformadas, campos ou passos desconhecidos, espectadores, dimensão incorreta, distância superior a seis blocos do centro, chunk ausente, bloco errado, face inválida ou peça removida ou substituída, inclusive por outra do mesmo tipo. A identificação da instalação é temporária e muda ao recarregar. O cliente recebe os valores confirmados pela sincronização do container.
