# Fase 1 — testes manuais

## GATE 1.6 — validação visual do Red Alloy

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
