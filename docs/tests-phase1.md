# Fase 1 — testes manuais

## GATE 1.7 — comando e verificação final

Use `redlogicslim-0.1.0-alpha.9.jar` no lugar das versões históricas abaixo. No dedicado, confira Fugue e Scalar no log de inicialização.

1. Sobre pedra, monte alavanca, quatro fios e lâmpada em linha. Sem OP, mire no terceiro fio e execute `/redlogicslim signal`. O servidor deve negar o comando.
2. Com OP de nível 2 ou superior, repita. Confira `signal=0 vanilla=0 face=down`. Ligue a alavanca e confira `signal=253 vanilla=15 face=down` e a lâmpada acesa. Desligue e espere a lâmpada apagar.
3. Mire em cada uma de duas faces na mesma célula. Confira a face de apoio individual. Mire na placa de teste e confira que o comando pede um fio.
4. Em `logs/debug.log`, localize as linhas de `redlogicslim` com `elapsedNs`. Divida os tempos por 1.000.000 para obter milissegundos. O campo `solveNs` mede o cálculo e `notifyNs` soma as chamadas externas. As linhas só aparecem quando há uma rodada pendente.

Os ensaios de carga com lâmpadas devem ser reproduzidos em mundo descartável. Consulte [metodologia, medições e ressalvas](phase1-report.md).

## GATE 1.5 — propagação

Use `redlogicslim-0.1.0-alpha.7.jar` sozinho entre as versões do mod, em mundo de teste do Cleanroom 0.6.13-alpha com Java 25. Em Criativo, pegue o Red Alloy Wire na aba Redstone. Separe as montagens para evitar alimentação cruzada. Aguarde a estabilização de cada circuito e o atraso vanilla das lâmpadas.

| Caso | Montagem e resultado esperado |
|---|---|
| Alavanca | Ligue uma alavanca ao primeiro de oito fios sobre pedra. A lâmpada na ponta deve acender e apagar. Repita com botão e tocha. |
| Meio da linha | Encoste uma segunda lâmpada na lateral do quarto fio. As duas devem acompanhar a alavanca. Corte o quinto fio e confirme que só a ponta apaga. Recoloque-o. |
| Pistão | Coloque um pistão ao lado da linha, apontado para o espaço livre. Confira extensão e retração. |
| Repetidor e comparador | Encoste a entrada traseira de cada componente na linha, com as saídas voltadas para lâmpadas separadas. Alterne a fonte. Inverta cada componente e teste como entrada para o fio. |
| Apoio | Coloque uma lâmpada diretamente **sob** a pedra que sustenta um fio no meio. Remova o fio aceso e confirme que a lâmpada apaga. Refaça no teto e na parede. |
| Duas fontes | Faça um anel 3×3 com o centro vazio e duas alavancas em lados opostos. Ligue ambas, desligue uma e confira que a lâmpada permanece acesa. Desligue a última e verifique que não sobra sinal. |
| Poeira | Ligue bloco de redstone → poeira → fio → lâmpada. Remova o bloco. A lâmpada deve apagar. Repita com uma trilha de poeira. |
| Cor | Alimente quatro linhas com placas de pressão de ouro com 0, 1, 8 e 15 entidades separadas. O primeiro fio deve ficar progressivamente mais vermelho. Só a linha de nível zero deve permanecer apagada. |
| Borda de chunk | Use F3+G e atravesse a borda com a linha. Corte e recoloque o fio na divisa. Afaste-se até descarregar a região, volte e alterne a fonte dos dois lados. |
| Persistência | Salve e reabra com o fio aceso. Confira a cor e a lâmpada antes de tocar na alavanca. Desligue e confira que ambas voltam ao repouso. |
| Dedicado | Use o mesmo JAR nos dois lados. Entre com o circuito já aceso e peça a outro jogador para alterar a fonte e quebrar uma ligação. Verifique o resultado sem reconectar. |

Em `logs/debug.log` do servidor, procure `[redlogicslim]` e `external=`. Compare a quantidade de slots alterados (`signals`) e destinos externos avisados (`external`) no mesmo tick. O contador exclui o tráfego vanilla disparado pelos próprios receptores.

## GATE 1.6 — histórico da validação visual aprovada

Em um mundo de teste do Cleanroom 0.6.13-alpha com Java 25, use apenas a versão `redlogicslim-0.1.0-alpha.6.jar` do mod. Pegue o fio e a peça de teste na aba Redstone ou use os comandos abaixo.

```text
/give @p redlogicslim:red_alloy_wire 64
/give @p redlogicslim:placeholder 8
```

O item deve aparecer como cruz vermelha em 3D. No mundo, espere um fio vermelho escuro de 2/16 de bloco de largura e altura. **O sinal fica em zero** mesmo junto a uma alavanca ligada. O destaque continua cobrindo a face para facilitar a seleção.

| Caso | Montagem | O que observar |
|---|---|---|
| Reta | Alinhe quatro fios sobre pedras. Repita na parede e no teto. | As partes centrais se unem sem frestas. Nas pontas sobra um trecho curto. |
| Canto externo | Numa pedra suspensa, ponha um fio no topo e outro na face leste. | A curva contorna a quina. Preencha o ar logo acima do fio lateral com pedra. A curva deve sumir dos dois lados e voltar ao tirar a pedra. |
| Canto interno | Monte um L de piso e parede. Clique nas duas superfícies voltadas para a mesma célula de ar. | Dois fios na mesma célula se encontram na dobra, sem atravessar o suporte. |
| Anel | Cubra um piso 2×2 com quatro fios. | Cada centro tem duas saídas em ângulo reto. Não deve aparecer ligação diagonal pelo meio do quadrado. |
| Faces opostas | Deixe um bloco de ar entre piso e teto. Aplique um fio na face superior do piso e outro na inferior do teto, na mesma célula. | Dois segmentos separados, sem ponte vertical. Ao mirar cada um com a mão vazia, confira down e up. |
| Portão placeholder | Sobre um piso plano, coloque a placa de teste ao lado de um fio. | O braço chega à borda da placa. Ela continua vermelha e não muda de estado. |
| Quebra e reposição | Quebre uma peça do anel e uma do canto interno, depois recoloque. | Os vizinhos perdem apenas os braços afetados. A outra face permanece e a ligação volta sem recarregar. Em Sobrevivência confira o drop do fio. |

Observe as quinas de vários ângulos para detectar faces piscando ou duplicadas. Reabra o mundo e repita em servidor dedicado com o mesmo JAR, entrando após a montagem. Compare a geometria antes e depois de F3+T. Na bancada, três lingotes de liga vermelha em coluna devem render 12 fios.

## GATE 1.3 — regressão do container

Use um mundo descartável do Cleanroom 0.6.13-alpha com Java 25 e o JAR `redlogicslim-0.1.0-alpha.3.jar`. Em Criativo, procure **Peça de teste de face** na aba Redstone ou use `/give @p redlogicslim:placeholder 16`. A peça é uma placa vermelha sem lógica elétrica.

1. **Seis faces.** Clique por cima, por baixo e pelos quatro lados de um cubo de pedra. Cada lado deve receber uma peça na célula adjacente. Confira a face de apoio com clique direito de mão vazia. Para testar várias peças na mesma célula, faça um canto de piso e duas paredes. Clique nas três superfícies internas junto ao canto.
2. **Mira e quebra.** Em Sobrevivência, mire o centro de cada peça do canto e confira o contorno. Quebre só uma. Deve cair uma peça e as outras devem ficar. Tire um dos apoios e confira a queda só da respectiva peça. A última remoção deve deixar ar. No Criativo, confira o botão do meio e a quebra sem drop.
3. **Persistência.** Refaça o canto, salve, saia do mundo e recarregue. Confira faces, seleção e ocupação. Tente colocar outra peça no mesmo slot em Sobrevivência e confira que o item não foi consumido.
4. **Dedicado.** Use o mesmo JAR no cliente e no servidor. Entre depois de montar o canto, ou saia e reconecte. Peça a outro jogador que remova um apoio. Confira a mudança sem reconectar e verifique que a peça restante ainda pode ser selecionada.

### Seis slots simultâneos

Seis apoios sólidos fecham o acesso ao centro. Para conferir o caso completo, em uma área livre de um mundo **de teste** com comandos, fique fora do volume de (9,79,9) a (11,81,11). Os comandos abaixo substituem blocos nesse volume.

```text
/fill 9 79 9 11 81 11 minecraft:stone
/setblock 10 80 10 redlogicslim:container 0 replace {Faces:{down:{Type:0},up:{Type:0},north:{Type:0},south:{Type:0},west:{Type:0},east:{Type:0}}}
/blockdata 10 80 10 {}
```

O último comando exibe o NBT na mensagem de dados inalterados. Confira as seis entradas em Faces antes e depois de reabrir o mundo. Retire a pedra em (10,80,11) para enxergar o interior. A entrada south deve desaparecer, deixando cinco. A montagem por NBT verifica a persistência separadamente da colocação com o item.
