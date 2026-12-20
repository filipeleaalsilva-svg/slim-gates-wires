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

| Fonte lateral | Alimenta? | Condição |
| --- | --- | --- |
| Red Alloy Wire | Sim | Conectado, 255 internos equivalem a 15. |
| Insulated Wire | Sim | Conectado, em qualquer cor. |
| Repetidor vanilla | Sim | Saída voltada para a lateral, nível 15. |
| Comparador vanilla | Sim | Saída voltada para a lateral, nível da saída. |
| Alavanca | Sim | Ligada e voltada para a lateral. |
| Botão | Sim | Pressionado e fornecendo potência à lateral. |
| Placa de pressão | Sim | Sobre apoio válido e fornecendo potência à lateral. |
| Bloco de redstone | Sim | Diretamente ao lado, nível 15. |
| Tocha de redstone | Sim | Acesa e fornecendo potência à lateral. |
| Poeira de redstone | Sim | Nível da poeira adjacente. |
| Pedra alimentada fracamente por trás | Não | A leitura lateral indireta retorna zero. |

## Compatibilidade e desempenho

Interage com lâmpadas, pistões, comparadores e repetidores vanilla. Construções do Project Red não são lidas nem convertidas. Microblocos e peças de outros mods não compartilham o bloco.

Portões parados não custam trabalho por tick. Muitas lâmpadas mudando juntas podem causar picos de iluminação vanilla. Um motor de luz como Alfheim ou Pulsar pode reduzir esses picos. Confira a compatibilidade com sua versão.

## Operadores e limitações

Use `/slimgates signal`, `/slimgates stats` e `/slimgates set <campo> <valor>`. Para diagnóstico, inicie a JVM com `-Dslimgates.debug=true`. O log detalhado fica desligado por padrão. O Sequencer acompanha a hora do mundo e fica constante quando o ciclo é congelado.

## Créditos e licença

Este projeto é independente, não oficial e sem vínculo com o Project Red ou seus autores. A lógica, geometria, texturas e modelos OBJ derivados do Project Red são creditados a MrTJP, ChickenBones e covers1624 sob MIT. O código próprio usa MIT. Consulte [LICENSE](LICENSE), [LICENSE-ProjectRed.md](LICENSE-ProjectRed.md) e [NOTICE](NOTICE.md).

[Repositório](https://github.com/filipeleaalsilva-svg/slim-gates-wires)
