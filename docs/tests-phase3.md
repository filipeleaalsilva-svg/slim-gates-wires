# Roteiro manual da Fase 3

Use um mundo de teste, cliente e servidor com o mesmo JAR. Na aba Redstone há cinco portões com ícones 3D distintos. Identifique-os pelo nome ou use `/give @p redlogicslim:gate 1 0` trocando o último número por 0 a 4. Pegue também `redlogicslim:screwdriver`. Use nível de operador 2 para `/redlogicslim signal`.

## Portas e tabela

No piso, ajuste a rotação para 2. A saída frontal fica ao sul (frente, bit 1). Oeste, norte e leste correspondem aos bits 2, 4 e 8. Em shape 0, ligue fontes independentes nessas três posições e uma lâmpada à frente. Para NOT só a traseira é entrada. Deixe as laterais livres para observar as saídas. Espere dois ticks de jogo após a amostra e considere o atraso adicional da lâmpada ao apagar.

| Oeste, norte, leste | OR 0 | NOR 1 | NOT 2 | AND 3 | NAND 4 |
|---|---|---|---|---|---|
| 000 | 0 | 1 | 1 | 0 | 1 |
| 001 | 1 | 0 | 1 | 0 | 1 |
| 010 | 1 | 0 | 0 | 0 | 1 |
| 011 | 1 | 0 | 0 | 0 | 1 |
| 100 | 1 | 0 | 1 | 0 | 1 |
| 101 | 1 | 0 | 1 | 0 | 1 |
| 110 | 1 | 0 | 0 | 0 | 1 |
| 111 | 1 | 0 | 0 | 1 | 0 |

A tabela mostra a frente. No comando, `out` contém a máscara completa, portanto o NOT ligado em shape 0 mostra 11. Em NOR e NOT, `in` também pode incluir retorno nas saídas. O retorno não deve inverter o resultado. Troque a lâmpada por um pistão voltado para fora e verifique extensão e retração.

## Orientação e chave

1. Coloque cada portão no piso, numa parede e no teto, inclusive em vidro. Olhe obliquamente para definir a direção. Confira a frente e o comando nas quatro rotações. No piso, 0, 1, 2 e 3 apontam para norte, leste, sul e oeste.
2. Clique sem chave e confirme que o estado não muda. Com a chave, cada clique gira um quarto de volta. Em sobrevivência, confira um ponto de desgaste por uso.
3. Agache e clique com a chave. Confira o ciclo 0 → 1 → 2 → 4 → 5 → 6 → 3 → 0. As máscaras de entrada de OR, NOR, AND e NAND são 14, 12, 10, 6, 4, 2 e 8. Para NOT a entrada é sempre 4 e as máscaras de saída são 11, 9, 10, 3, 1, 2 e 8. Um contato desativado perde o braço do fio. Confira as saídas antigas e novas com a fonte ligada.

## Contatos, persistência e regressão

- Repita com Red Alloy e com Insulated. Use OR no piso com frente sul. Na reta, ponha fios no piso ao norte e ao sul. Alterne uma fonte na ponta norte e confira 255 e 0 no fio sul.
- No canto externo, mantenha apenas o bloco sob o portão. Prenda os fios às faces norte e sul desse bloco e deixe livre o espaço acima de cada fio. Alimente por baixo do fio norte. Só o fio desenha a curva. Dois portões não fazem a curva.
- No canto interno, ponha uma parede ao norte e prenda o fio nela, dentro da célula do portão. Alimente por cima e leia a saída reta ao sul. Inverta a montagem com entrada reta e saída interna na parede sul. Evite alimentar entrada e saída diretamente pela mesma fonte.
- Coloque dois portões na mesma célula em apoios opostos, piso e teto. Gire, configure e quebre cada um separadamente. Um terceiro perpendicular deve ser recusado por oclusão.
- Com F3+G, atravesse uma borda de chunk com a entrada. Alterne a fonte, afaste-se além da distância de carregamento e volte. Confira os dois estados e a remoção do apoio. Repita no dedicado com outro jogador observando.
- Para capturar o atraso curto, use uma cópia do mundo com um depurador. Pare após a amostragem com `deadline` positivo e solicite o encerramento normal antes do vencimento. Verifique no NBT que o prazo salvo é positivo. Reabra e confira que sai a resposta armazenada, seguida de `deadline=-1`. Se o prazo já venceu, a execução deve ocorrer no primeiro tick disponível. Um salvamento com prazo -1 só testa o estado estável.
- Repita os [circuitos da Fase 1](tests-phase1.md) e as [16 cores e receitas da Fase 2](tests-phase2.md).

## GATE 3B — comparação visual

Use `redlogicslim-0.3.0-alpha.2.jar`. A faixa de orientação da 3A foi removida. Para comparar, use outra instância com Project Red 1.12.x e trilhas 3D. Monte os mesmos circuitos no mesmo sentido, com a mesma iluminação, FOV e pacote de recursos. Compare de cima e em ângulo baixo. Verifique a placa, a altura das trilhas, a borda, as posições das tochas e a ausência de tremulação.

1. Compare os cinco ícones na aba Redstone, na barra rápida, em cada mão em primeira e terceira pessoa e como itens soltos no chão. Compare cada ícone com o portão colocado, sem entradas ativas em shape 0.
2. Para cada um dos cinco portões, repita as quatro rotações em cada face de apoio da tabela abaixo, totalizando 120 montagens. Confira a frente com o comando e uma lâmpada ou fio. No NOT, a traseira é a única entrada. Não deve haver espelhamento entre direita e esquerda.

| Face do slot | Rotação 0 | 1 | 2 | 3 |
|---|---|---|---|---|
| down | norte | leste | sul | oeste |
| up | norte | oeste | sul | leste |
| north | baixo | oeste | cima | leste |
| south | baixo | leste | cima | oeste |
| west | baixo | sul | cima | norte |
| east | baixo | norte | cima | sul |

3. Em cada orientação alterne as entradas para produzir ambas as saídas da tabela. Confira também o estado durante os dois ticks de atraso, se possível em gravação. Em OR a trilha central é inversa à saída. Em NOR e NOT um retorno sobre uma saída pode acender a trilha sem mudar o resultado lógico. Em AND e NAND confira as três tochas de entrada individualmente.
4. Percorra todo o ciclo de shapes acima, com e sem potência. Diferencie a trilha ativa vermelha, a inativa escura e a desabilitada com material da borda. Confira em especial as três saídas do NOT e as entradas laterais de AND e NAND.
5. Misture um fio e um portão na mesma célula. Veja se ambos aparecem e se só a peça certa muda. Repita com dois portões opostos. Ao salvar e reabrir, trocar de chunk e recarregar os recursos com F3+T, confira se os modelos e os ícones continuam corretos. Repita no dedicado e compare a visão de dois jogadores.
