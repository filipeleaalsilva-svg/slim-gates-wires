# Fase 2 — validação dos fios isolados

Use uma cópia de teste do mundo. Instale apenas uma versão de RedLogic Slim, `redlogicslim-0.2.0-alpha.1.jar`, em ambos os lados. Ambiente de referência com Minecraft 1.12.2, Cleanroom 0.6.13-alpha e Java 25. Em Criativo, abra a aba Redstone. Para obter vermelho, azul e liga vermelha por comando, execute

```text
/give @p redlogicslim:insulated_wire 64 14
/give @p redlogicslim:insulated_wire 64 11
/give @p redlogicslim:red_alloy_wire 64
```

Com OP, mire no segmento e use `/redlogicslim signal`. Confira tipo, cor, meta, sinal, nível vanilla e face. Na liga vermelha a cor aparece como `none` e não há meta de lã.

| Caso | Montagem e resultado esperado |
|---|---|
| Cores diferentes | Faça duas linhas paralelas encostadas, uma azul e outra vermelha, com uma alavanca na ponta da azul. Não deve haver braços entre linhas. Só a azul acende. |
| Mesma cor | Substitua o vermelho ao lado do segundo azul por outro azul. O braço lateral deve aparecer e transmitir sinal. Retire-o e confira a desconexão. |
| Ponte | Em linha reta, monte bloco de redstone → azul → liga vermelha → vermelho. Confira 255, 254 e 253. Retire a ponte e confirme zero no vermelho. |
| Curvas | Contorne uma pedra e faça uma dobra piso/parede dentro da mesma célula. Teste com cores iguais, depois distintas. Só as iguais se unem. Repita com liga vermelha de um dos lados. |
| Apoio | Em duas montagens separadas, coloque uma lâmpada diretamente sob a pedra de apoio do fio. Alimente cada fio pela tangente. Só a lâmpada sob a liga vermelha acende. Depois tire as fontes e troque cada lâmpada por alavanca presa à parte inferior da pedra. Ligue as alavancas. Só a liga vermelha recebe sinal. |
| Saída fraca | Aponte a entrada de um repetidor para a ponta de uma linha isolada e ponha uma lâmpada na saída do repetidor. Alterne a fonte. A lâmpada deve acompanhar. |
| 16 cores | Faça 16 linhas de dois fios na ordem da tabela de [assets](../ASSETS.md). Compare todas com e sem energia. O núcleo nas pontas muda de textura com qualquer sinal positivo. Verifique o inventário, os nomes em inglês e português e F3+T. |
| Produção | Preencha a coluna central da bancada com três lingotes de liga vermelha do mod. Nas colunas laterais use seis lãs da mesma cor. Espere 12 fios dessa cor. Misture lãs para testar a rejeição. |
| Recoloração | Combine um isolado com um corante vanilla, em posições quaisquer. Espere um fio da cor do corante. Com liga vermelha no lugar do isolado, não deve haver receita. |
| Sobrevivência | Quebre uma das duas peças de uma dobra. Só a peça mirada deve cair, na sua cor. Retire o apoio da outra e recolha o segundo item. Confira também o botão do meio em Criativo. |
| Persistência | Salve o mundo com duas linhas de cores diferentes, uma acesa. Reabra, confira cores e sinais e troque a fonte de lado. Repita cruzando uma borda de chunk com F3+G. |
| Dedicado | Entre depois de montar o circuito. Confira que o estado inicial está correto. Peça a outro jogador para remover e recolocar a ponte. Verifique o resultado sem reconectar e a negativa do comando para quem não é OP. |

Para regressão, repita o [roteiro da etapa 1.5](tests-phase1.md) usando o JAR desta fase. Veja os [resultados automatizados e as pendências](phase2-report.md).
