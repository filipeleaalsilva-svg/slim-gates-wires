# GATE 1.3 — teste manual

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
