# Slim Gates & Wires

[English](README.md) | **Português**

Mod independente de circuitos para Minecraft 1.12.2.
Inclui 14 portões e dois tipos de fio para construções compactas.
Funciona sem outros mods de conteúdo.

## REQUISITOS

**Minecraft 1.12.2, Cleanroom 0.6.x e Java 25.** Testado no Cleanroom 0.6.13-alpha.
Forge comum e Java 8 não são compatíveis.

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

- Red Alloy Wire conecta circuitos e cria pontes entre cores.
- Insulated Wire oferece 16 cores que mantêm circuitos separados.

## Como usar

Coloque peças sobre apoios sólidos nas seis faces. Quebre uma face para remover apenas aquela peça. Use o Screwdriver para girar e agache ao usar para configurar. Clique sem a ferramenta no Repeater para ajustar o atraso. Clique no Timer, Sequencer ou Counter para abrir suas telas de ajustes.

Use pontes de Red Alloy Wire para conectar fios isolados de cores diferentes. O Comparator lê A pela traseira e B pela maior entrada lateral. Agache e use o Screwdriver para alternar comparação e subtração.

## Fontes laterais do Comparator

| Fonte | Condição |
| --- | --- |
| Fio de liga / fio isolado | Fornece sinal quando ativo e conectado ou voltado para a lateral |
| Repetidor / comparador | Fornece sinal quando ativo e conectado ou voltado para a lateral |
| Alavanca / botão / placa de pressão | Fornece sinal quando ativo e conectado ou voltado para a lateral |
| Bloco de redstone / tocha / poeira | Fornece sinal quando ativo e conectado ou voltado para a lateral |
| Pedra alimentada fracamente por trás | Não fornece entrada lateral |

## Receitas

Os pontos representam espaços vazios. Os números entre colchetes são metadados do Minecraft.

| Resultado | Receita |
| --- | --- |
| red_ingot | Funda red_iron_compound |
| plate ×2 | Funda stone |
| anode ×3 | ·r··/·rrr·/·PPP — r=redstone, P=plate |
| cathode | t·/·P — t=redstone_torch, P=plate |
| conductive_plate | r·/·P — r=redstone, P=plate |
| AND Gate | ACA·/·CCC·/·PWP — A=anode, C=cathode, P=plate, W=conductive_plate |
| Comparator Gate | WCW·/·QWQ·/·PWP — W=conductive_plate, C=cathode, Q=gemQuartz, P=plate |
| Counter Gate | PCP·/·WWT·/·PCP — P=plate, C=cathode, W=conductive_plate, T=pointer |
| NAND Gate | AAA·/·CCC·/·PWP — A=anode, C=cathode, P=plate, W=conductive_plate |
| NOR Gate | PAP·/·WCW·/·PWP — P=plate, A=anode, W=conductive_plate, C=cathode |
| NOT Gate | PCP·/·CAC·/·PWP — P=plate, C=cathode, A=anode, W=conductive_plate |
| OR Gate | PCP·/·WCW·/·PWP — P=plate, C=cathode, W=conductive_plate |
| Pulse Former Gate | ACA·/·CAC·/·WWP — A=anode, C=cathode, W=conductive_plate, P=plate |
| Randomizer Gate | PEP·/·WWW·/·EWE — P=plate, E=glowstone_dust, W=conductive_plate (glowstone no lugar do chip) |
| Repeater Gate | PCA·/·ACP·/·PWP — P=plate, C=cathode, A=anode, W=conductive_plate |
| RS Latch Gate | ACW·/·WPW·/·WCA — A=anode, C=cathode, W=conductive_plate, P=plate |
| Sequencer Gate | PCP·/·CTC·/·PCP — P=plate, C=cathode, T=pointer |
| Timer Gate | ACA·/·WTW·/·PWP — A=anode, C=cathode, W=conductive_plate, T=pointer, P=plate |
| Toggle Latch Gate | CPP·/·WLW·/·CPP — C=cathode, P=plate, W=conductive_plate, L=lever |
| insulated_black [15] ×12 | lRl·/·lRl·/·lRl — l=wool [15], R=red_ingot |
| insulated_black_recolor [15] | qualquer fio isolado + dye [0] |
| insulated_blue [11] ×12 | lRl·/·lRl·/·lRl — l=wool [11], R=red_ingot |
| insulated_blue_recolor [11] | qualquer fio isolado + dye [4] |
| insulated_brown [12] ×12 | lRl·/·lRl·/·lRl — l=wool [12], R=red_ingot |
| insulated_brown_recolor [12] | qualquer fio isolado + dye [3] |
| insulated_cyan [9] ×12 | lRl·/·lRl·/·lRl — l=wool [9], R=red_ingot |
| insulated_cyan_recolor [9] | qualquer fio isolado + dye [6] |
| insulated_gray [7] ×12 | lRl·/·lRl·/·lRl — l=wool [7], R=red_ingot |
| insulated_gray_recolor [7] | qualquer fio isolado + dye [8] |
| insulated_green [13] ×12 | lRl·/·lRl·/·lRl — l=wool [13], R=red_ingot |
| insulated_green_recolor [13] | qualquer fio isolado + dye [2] |
| insulated_light_blue [3] ×12 | lRl·/·lRl·/·lRl — l=wool [3], R=red_ingot |
| insulated_light_blue_recolor [3] | qualquer fio isolado + dye [12] |
| insulated_light_gray [8] ×12 | lRl·/·lRl·/·lRl — l=wool [8], R=red_ingot |
| insulated_light_gray_recolor [8] | qualquer fio isolado + dye [7] |
| insulated_lime [5] ×12 | lRl·/·lRl·/·lRl — l=wool [5], R=red_ingot |
| insulated_lime_recolor [5] | qualquer fio isolado + dye [10] |
| insulated_magenta [2] ×12 | lRl·/·lRl·/·lRl — l=wool [2], R=red_ingot |
| insulated_magenta_recolor [2] | qualquer fio isolado + dye [13] |
| insulated_orange [1] ×12 | lRl·/·lRl·/·lRl — l=wool [1], R=red_ingot |
| insulated_orange_recolor [1] | qualquer fio isolado + dye [14] |
| insulated_pink [6] ×12 | lRl·/·lRl·/·lRl — l=wool [6], R=red_ingot |
| insulated_pink_recolor [6] | qualquer fio isolado + dye [9] |
| insulated_purple [10] ×12 | lRl·/·lRl·/·lRl — l=wool [10], R=red_ingot |
| insulated_purple_recolor [10] | qualquer fio isolado + dye [5] |
| insulated_red [14] ×12 | lRl·/·lRl·/·lRl — l=wool [14], R=red_ingot |
| insulated_red_recolor [14] | qualquer fio isolado + dye [1] |
| insulated_white [0] ×12 | lRl·/·lRl·/·lRl — l=wool [0], R=red_ingot |
| insulated_white_recolor [0] | qualquer fio isolado + dye [15] |
| insulated_yellow [4] ×12 | lRl·/·lRl·/·lRl — l=wool [4], R=red_ingot |
| insulated_yellow_recolor [4] | qualquer fio isolado + dye [11] |
| pointer | s·/·t·/·P — s=stone, t=redstone_torch, P=plate |
| red_alloy_wire ×12 | r·/·r·/·r — r=red_ingot |
| red_iron_compound | rrr·/·rir·/·rrr — r=redstone, i=iron_ingot |
| screwdriver | i···/··ib·/··bi — i=iron_ingot, b=dye [4] |

## Compatibilidade e desempenho

Interage com lâmpadas, pistões, comparadores e repetidores vanilla. Construções do Project Red não são lidas nem convertidas. Microblocos e peças de outros mods não compartilham o bloco.

Portões parados não custam trabalho por tick. Muitas lâmpadas mudando juntas podem causar picos de iluminação vanilla. Um motor de luz como Alfheim ou Pulsar pode reduzir esses picos. Confira a compatibilidade com sua versão.

## Operadores e limitações

Use `/slimgates signal`, `/slimgates stats` e `/slimgates set <campo> <valor>`. Para diagnóstico, inicie a JVM com `-Dslimgates.debug=true`. O log detalhado fica desligado por padrão. O Sequencer acompanha a hora do mundo e fica constante quando o ciclo é congelado.

## Créditos e licença

Este projeto é independente, não oficial e sem vínculo com o Project Red ou seus autores. A lógica, geometria, texturas e modelos OBJ derivados do Project Red são creditados a MrTJP, ChickenBones e covers1624 sob MIT. O código próprio usa MIT. Consulte [LICENSE](LICENSE), [LICENSE-ProjectRed.md](LICENSE-ProjectRed.md) e [NOTICE](NOTICE.md).

[Repositório](https://github.com/filipeleaalsilva-svg/slim-gates-wires)
