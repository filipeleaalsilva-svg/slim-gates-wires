# Slim Gates & Wires

[English](README.md) | **Português**

SlimGates é um projeto independente e não oficial, sem vínculo com o Project Red ou seus autores. O mod reúne fios e circuitos básicos para Minecraft 1.12.2, com foco em desempenho, simplicidade e construções compactas.

O SlimGates possui um sistema próprio de peças por face. Fios e portões podem ocupar as seis faces de um bloco sem depender de ForgeMultipart ou de outros mods de conteúdo.

As texturas e os modelos reutilizados são distribuídos sob licença MIT, com créditos aos autores originais do Project Red.

## REQUISITOS

**Minecraft 1.12.2 e Forge 14.23.5 com Java 8**, ou **Cleanroom 0.6.x com Java 25**. O mesmo JAR usa bytecode Java 8 nos dois ambientes. Cleanroom é opcional. A validação completa desta compilação dentro do jogo está pendente.

## Instalação

Coloque o JAR de distribuição na pasta mods do cliente e do servidor. Mantenha uma única versão instalada.

## Recursos

| Portão | Função |
| --- | --- |
| OR | Liga quando qualquer entrada habilitada está ligada. |
| NOR | Inverte a saída OR. |
| NOT | Inverte a entrada nas saídas habilitadas. |
| AND | Liga quando todas as entradas habilitadas estão ligadas. |
| NAND | Inverte a saída AND. |
| Pulse Former | Emite um pulso de dois ticks na borda de subida. |
| Repeater | Atrasa o sinal de 2 a 256 ticks. |
| RS Latch | Memoriza o estado das entradas set e reset. |
| Toggle Latch | Alterna na borda de subida ou ao clicar. |
| Randomizer | Sorteia a saída quando acionado. |
| Timer | Emite pulsos em intervalo ajustável. |
| Sequencer | Alterna as saídas conforme o horário do mundo. |
| Counter | Incrementa e decrementa uma contagem ajustável. |
| Comparator | Compara entradas analógicas ou subtrai a maior entrada lateral. |
| Redstone Transmitter | Envia um sinal analógico por frequência na mesma dimensão. |
| Redstone Receiver | Recebe o sinal da frequência vinculada. |

- Red Alloy Wire conecta circuitos e cria pontes entre cores.
- Insulated Wire oferece 16 cores que mantêm circuitos separados.

## Redstone sem fio

Cada transmissor reserva a primeira frequência livre de 0 a 255 na dimensão. O sinal de 0 a 15 permanece no último valor enquanto o chunk estiver descarregado. Ao destruir o transmissor, os receptores desligam e a frequência fica livre.

No modo Normal, clique com o botão direito com a Screwdriver para girar o transmissor ou receptor. Para vincular, use Shift + clique direito no transmissor e repita no receptor. Shift + clique direito no ar limpa a frequência copiada. Também é possível clicar com o botão direito no transmissor segurando um Receiver.

Para desvincular um Receiver, coloque-o sozinho em qualquer espaço da grade de criação e retire o resultado. Ele mantém o nome personalizado.

## Compatibilidade e desempenho

Interage com lâmpadas, pistões, comparadores e repetidores vanilla. As conexões dos fios também foram testadas com RS Gauges 1.2.8. Construções do Project Red não são lidas nem convertidas. Microblocos e peças de outros mods não compartilham o bloco.

Portões parados não custam trabalho por tick. Muitas lâmpadas mudando juntas podem causar picos de iluminação vanilla. Um motor de luz como Alfheim ou Pulsar pode reduzir esses picos. Confira a compatibilidade com sua versão.

## Operadores e limitações

Use `/slimgates signal`, `/slimgates stats` e `/slimgates set <campo> <valor>`. Para diagnóstico, inicie a JVM com `-Dslimgates.debug=true`. O log detalhado fica desligado por padrão. O Sequencer acompanha a hora do mundo e fica constante quando o ciclo é congelado.

## Créditos e licença

Este projeto é independente, não oficial e sem vínculo com o Project Red ou seus autores. A lógica, geometria, texturas e modelos OBJ derivados do Project Red são creditados a MrTJP, ChickenBones e covers1624 sob MIT. O código próprio usa MIT. Consulte [LICENSE](LICENSE), [LICENSE-ProjectRed.md](LICENSE-ProjectRed.md) e [NOTICE](NOTICE.md).

[Repositório](https://github.com/filipeleaalsilva-svg/slim-gates-wires)
