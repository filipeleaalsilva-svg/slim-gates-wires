# GATE 6B · Comparator

Use o mesmo `redlogicslim-0.6.0-alpha.2.jar` no dedicado e no cliente. Crie um mundo descartável e use `/give @p redlogicslim:gate 1 26` ou a aba Redstone. Como operador, mire e use `/redlogicslim signal` para consultar orientação, modo, A, B, saída e prazo. Na rotação 0 no piso a frente aponta para norte e a traseira para sul.

1. Fabrique WCW / QWQ / PWP com placas condutivas W, cátodo C, quartzo Q registrado em gemQuartz e placas P. Confira resultado único de meta 26 e o subtipo ao quebrar.
2. Coloque um baú atrás. Comece vazio, ponha uma pilha de pedra, preencha e esvazie. Espere 0, 1, 15 e 0 depois de dois ticks de jogo por mudança. Repita com um bloco de pedra entre a placa e o baú. Teste funil sem drenar e forno com um slot cheio de pedra (nível 5).
3. Na face distante da pedra de apoio da moldura, coloque uma moldura voltada para longe do Comparator. Sem item espere 0. Insira um item e gire pelas oito posições. Confira 1 a 8, retorno a 1 e zero após remover. Energize a pedra com nível 15 e confirme que a leitura distante deixa de prevalecer.
4. Use A=5 e alimente as duas laterais separadamente com fios Slim ligados a placas de pressão de ouro sobre apoios sólidos. Use entidades separadas para obter o nível desejado e confira cada fio com o comando. Reserve repetidores para testar nível 15. Com B1=2 e B2=5 espere 5 no modo comparação. Com B2=6 espere 0. Agache e use a chave para subtrair. Com B1=2 e B2=3 espere 2. Inverter os lados deve preservar o nível. Compare entrada direta forte e alimentação indireta por um sólido lateral.
5. Na frente conecte lâmpada, pistão, repetidor e comparador vanilla, um de cada vez. Confira desligado em zero e ativação nos níveis 1, 5 e 15. A lâmpada tem brilho binário e atraso próprio para apagar. Confira o valor pelo comparador vanilla e pelo primeiro fio Slim, respectivamente 17, 85 e 255 internos. Teste variação positiva para positiva.
6. Em piso, teto e quatro paredes, use as quatro rotações com a chave. Confirme a traseira pela [tabela de orientação](tests-phase3.md#orientação-e-chave). Teste baú acima e abaixo na parede, com e sem bloco intermediário. Registre se só muda após um aviso comum de vizinho.
7. Posicione a entrada e a saída em lados opostos de uma borda com F3+G. Descarregue e recarregue cada lado. Confira reconexão, remoção e reposição sem pulsos antigos. Repita no dedicado.
8. Para testar prazo pendente com precisão, pause o servidor em um depurador depois da amostragem e antes do vencimento. Salve o chunk com prazo positivo, descarregue e recarregue. Confira que a saída antiga permanece até o prazo e que o novo valor aparece uma única vez, no primeiro tick disponível se já venceu. Repita trocando o modo durante a espera.
9. Compare `/redlogicslim stats` antes e depois de um circuito. Por padrão não devem aparecer linhas de rodada em debug.log. Reinicie com `-Dredlogicslim.debug=true` para conferir a emissão opcional.

### Entradas laterais do Comparator

Resultados no dedicado com a placa no piso. Coloque a fonte na célula ao lado, na altura da placa, e mantenha o outro lado livre. Leia B com `/redlogicslim signal`. Uma fonte desligada fornece zero.

| Fonte lateral | Alimenta? | Condição e resultado observado |
|---|---|---|
| Red Alloy | Sim | Fio conectado, 255 internos → 15 |
| Insulated | Sim | Fio conectado, 255 → 15, independente da cor |
| Repetidor vanilla | Sim | Saída voltada para a lateral, 15. Invertido não fornece sinal nessa direção |
| Comparador vanilla | Sim | Saída voltada para a lateral, nível da saída. Ensaio em 15 |
| Alavanca | Sim | Ligada no piso ao lado, 15 |
| Botão | Sim | Botão de pedra pressionado no piso, 15 |
| Placa de pressão | Sim | Sobre apoio válido. Placa de ouro testada em 6 |
| Bloco de redstone | Sim | Diretamente ao lado, 15 |
| Tocha de redstone | Sim | Acesa em pé ao lado, 15 |
| Poeira | Sim | Considera também POWER da poeira adjacente. Ensaio em 15 |
| Pedra com bloco de redstone do outro lado | Não | Controle com alimentação fraca da pedra, B=0 |

No Project Red, `requireStrongInput` nas laterais elimina a segunda tentativa de leitura indireta de `calcMaxSignal`. Um fio conectado usa a conexão da peça antes dessa regra. Para fontes vanilla, `calcStrongSignal` delega ao ForgeMultipart, que consulta `World.getRedstonePower`. Esse método lê a potência fraca direcional da fonte ou, se o bloco pede verificação indireta, a potência forte que chega a ele. Exigir `getStrongPower` diretamente de toda fonte, como fazia o GATE 6A, excluía fontes válidas.

A primeira montagem do 6A usava placas de pressão de ouro a dois blocos da placa lógica, com Red Alloy entre cada fonte e a lateral. Faltava apoio sob as placas de pressão. Ao atualizar a vizinhança, elas desapareceram. O controle com espaçamentos de 5 e 7 blocos entre circuitos deu zero sem apoio e níveis 3 e 5 com apoio em ambos os espaçamentos. A falha dessa montagem independe da regra de potência forte.

### Verificação visual do GATE 6B

1. Confira o ícone com as quatro trilhas, sinais de menos e mais apagados e tocha apagada. Compare inventário, mãos e item no chão. Recarregue recursos com F3+T.
2. Comece sem entrada. A trilha 0 está acesa e a tocha apagada. Ligue A, depois alimente uma lateral de cada vez. Verifique que a trilha acesa acompanha o lado físico em ambos os modos. Confira também a trilha traseira.
3. Com A=7 e B=5, espere 7 em comparação e 2 em subtração. O chip mais acende no primeiro caso, o menos no segundo. Os chips mantêm a posição ao espelhar. Tocha acesa acompanha saída positiva e inverte a trilha 0.
4. Compare A=B nos dois modos. Depois de trocar apenas o modo, o bit de previsão pode manter o chip ativo até mudar uma entrada, como no original. Confira a saída real por `analog` e pela tocha.
5. Repita a verificação da frente em seis faces × quatro rotações. Confira a leitura em outro cliente, ao reabrir o mundo e após descarregar o chunk.
