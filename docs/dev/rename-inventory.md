# Inventário anterior à renomeação

Busca sem distinção de maiúsculas nos arquivos rastreados. Caminhos binários são incluídos por nome. As referências indiretas usam a constante ID para registros, canal, logger e recursos.

## Build / nome do jar / modid

~~~text
build.gradle:10: group = 'io.github.filipeleaalsilva.redlogicslim'
settings.gradle:15: rootProject.name = 'redlogicslim'
~~~

## Chaves de lang

~~~text
src/main/java/io/github/filipeleaalsilva/redlogicslim/client/GateScreen.java:74:         String name = I18n.format("item.redlogicslim.gate."+gate.name().toLowerCase(Locale.ROOT)+".name");
src/main/java/io/github/filipeleaalsilva/redlogicslim/client/GateScreen.java:80:                 drawCenteredString(fontRenderer,I18n.format("redlogicslim.gui."+FIELDS[i],n),
src/main/java/io/github/filipeleaalsilva/redlogicslim/client/GateScreen.java:83:             drawCenteredString(fontRenderer,I18n.format("redlogicslim.gui.value",s.value()),left+133,top+146,0xffd894);
src/main/java/io/github/filipeleaalsilva/redlogicslim/client/GateScreen.java:87:             drawCenteredString(fontRenderer,I18n.format("redlogicslim.gui.interval",seconds,ticks),
src/main/resources/assets/redlogicslim/lang/en_us.lang:1: item.redlogicslim.red_iron_compound.name=Red Iron Compound
src/main/resources/assets/redlogicslim/lang/en_us.lang:2: item.redlogicslim.red_ingot.name=Red Alloy Ingot
src/main/resources/assets/redlogicslim/lang/en_us.lang:3: item.redlogicslim.plate.name=Circuit Plate
src/main/resources/assets/redlogicslim/lang/en_us.lang:4: item.redlogicslim.placeholder.name=Face Placeholder
src/main/resources/assets/redlogicslim/lang/en_us.lang:5: item.redlogicslim.red_alloy_wire.name=Red Alloy Wire
src/main/resources/assets/redlogicslim/lang/en_us.lang:6: item.redlogicslim.insulated_wire.white.name=White Insulated Wire
src/main/resources/assets/redlogicslim/lang/en_us.lang:7: item.redlogicslim.insulated_wire.orange.name=Orange Insulated Wire
src/main/resources/assets/redlogicslim/lang/en_us.lang:8: item.redlogicslim.insulated_wire.magenta.name=Magenta Insulated Wire
src/main/resources/assets/redlogicslim/lang/en_us.lang:9: item.redlogicslim.insulated_wire.light_blue.name=Light Blue Insulated Wire
src/main/resources/assets/redlogicslim/lang/en_us.lang:10: item.redlogicslim.insulated_wire.yellow.name=Yellow Insulated Wire
src/main/resources/assets/redlogicslim/lang/en_us.lang:11: item.redlogicslim.insulated_wire.lime.name=Lime Insulated Wire
src/main/resources/assets/redlogicslim/lang/en_us.lang:12: item.redlogicslim.insulated_wire.pink.name=Pink Insulated Wire
src/main/resources/assets/redlogicslim/lang/en_us.lang:13: item.redlogicslim.insulated_wire.gray.name=Gray Insulated Wire
src/main/resources/assets/redlogicslim/lang/en_us.lang:14: item.redlogicslim.insulated_wire.light_gray.name=Light Gray Insulated Wire
src/main/resources/assets/redlogicslim/lang/en_us.lang:15: item.redlogicslim.insulated_wire.cyan.name=Cyan Insulated Wire
src/main/resources/assets/redlogicslim/lang/en_us.lang:16: item.redlogicslim.insulated_wire.purple.name=Purple Insulated Wire
src/main/resources/assets/redlogicslim/lang/en_us.lang:17: item.redlogicslim.insulated_wire.blue.name=Blue Insulated Wire
src/main/resources/assets/redlogicslim/lang/en_us.lang:18: item.redlogicslim.insulated_wire.brown.name=Brown Insulated Wire
src/main/resources/assets/redlogicslim/lang/en_us.lang:19: item.redlogicslim.insulated_wire.green.name=Green Insulated Wire
src/main/resources/assets/redlogicslim/lang/en_us.lang:20: item.redlogicslim.insulated_wire.red.name=Red Insulated Wire
src/main/resources/assets/redlogicslim/lang/en_us.lang:21: item.redlogicslim.insulated_wire.black.name=Black Insulated Wire
src/main/resources/assets/redlogicslim/lang/en_us.lang:22: item.redlogicslim.conductive_plate.name=Conductive Plate
src/main/resources/assets/redlogicslim/lang/en_us.lang:23: item.redlogicslim.anode.name=Anode
src/main/resources/assets/redlogicslim/lang/en_us.lang:24: item.redlogicslim.cathode.name=Cathode
src/main/resources/assets/redlogicslim/lang/en_us.lang:25: item.redlogicslim.screwdriver.name=Screwdriver
src/main/resources/assets/redlogicslim/lang/en_us.lang:26: item.redlogicslim.gate.or.name=OR Gate
src/main/resources/assets/redlogicslim/lang/en_us.lang:27: item.redlogicslim.gate.nor.name=NOR Gate
src/main/resources/assets/redlogicslim/lang/en_us.lang:28: item.redlogicslim.gate.not.name=NOT Gate
src/main/resources/assets/redlogicslim/lang/en_us.lang:29: item.redlogicslim.gate.and.name=AND Gate
src/main/resources/assets/redlogicslim/lang/en_us.lang:30: item.redlogicslim.gate.nand.name=NAND Gate
src/main/resources/assets/redlogicslim/lang/en_us.lang:31: item.redlogicslim.gate.pulse.name=Pulse Former
src/main/resources/assets/redlogicslim/lang/en_us.lang:32: item.redlogicslim.gate.repeater.name=Repeater
src/main/resources/assets/redlogicslim/lang/en_us.lang:33: item.redlogicslim.gate.rs_latch.name=RS Latch
src/main/resources/assets/redlogicslim/lang/en_us.lang:34: item.redlogicslim.gate.toggle_latch.name=Toggle Latch
src/main/resources/assets/redlogicslim/lang/en_us.lang:35: item.redlogicslim.pointer.name=Pointer
src/main/resources/assets/redlogicslim/lang/en_us.lang:36: item.redlogicslim.gate.randomizer.name=Randomizer
src/main/resources/assets/redlogicslim/lang/en_us.lang:37: item.redlogicslim.gate.timer.name=Timer
src/main/resources/assets/redlogicslim/lang/en_us.lang:38: item.redlogicslim.gate.sequencer.name=Sequencer
src/main/resources/assets/redlogicslim/lang/en_us.lang:39: item.redlogicslim.gate.counter.name=Counter
src/main/resources/assets/redlogicslim/lang/en_us.lang:40: item.redlogicslim.gate.comparator.name=Comparator
src/main/resources/assets/redlogicslim/lang/en_us.lang:42: redlogicslim.gui.maximum=Maximum  %s
src/main/resources/assets/redlogicslim/lang/en_us.lang:43: redlogicslim.gui.increment=Increment  %s
src/main/resources/assets/redlogicslim/lang/en_us.lang:44: redlogicslim.gui.decrement=Decrement  %s
src/main/resources/assets/redlogicslim/lang/en_us.lang:45: redlogicslim.gui.value=Value  %s
src/main/resources/assets/redlogicslim/lang/en_us.lang:46: redlogicslim.gui.interval=Interval  %s s  (%s ticks)
src/main/resources/assets/redlogicslim/lang/pt_br.lang:1: item.redlogicslim.red_iron_compound.name=Composto de ferro e redstone
src/main/resources/assets/redlogicslim/lang/pt_br.lang:2: item.redlogicslim.red_ingot.name=Lingote de liga vermelha
src/main/resources/assets/redlogicslim/lang/pt_br.lang:3: item.redlogicslim.plate.name=Placa de circuito
src/main/resources/assets/redlogicslim/lang/pt_br.lang:4: item.redlogicslim.placeholder.name=Peça de teste de face
src/main/resources/assets/redlogicslim/lang/pt_br.lang:5: item.redlogicslim.red_alloy_wire.name=Fio de liga vermelha
src/main/resources/assets/redlogicslim/lang/pt_br.lang:6: item.redlogicslim.insulated_wire.white.name=Fio Isolado Branco
src/main/resources/assets/redlogicslim/lang/pt_br.lang:7: item.redlogicslim.insulated_wire.orange.name=Fio Isolado Laranja
src/main/resources/assets/redlogicslim/lang/pt_br.lang:8: item.redlogicslim.insulated_wire.magenta.name=Fio Isolado Magenta
src/main/resources/assets/redlogicslim/lang/pt_br.lang:9: item.redlogicslim.insulated_wire.light_blue.name=Fio Isolado Azul-claro
src/main/resources/assets/redlogicslim/lang/pt_br.lang:10: item.redlogicslim.insulated_wire.yellow.name=Fio Isolado Amarelo
src/main/resources/assets/redlogicslim/lang/pt_br.lang:11: item.redlogicslim.insulated_wire.lime.name=Fio Isolado Verde-limão
src/main/resources/assets/redlogicslim/lang/pt_br.lang:12: item.redlogicslim.insulated_wire.pink.name=Fio Isolado Rosa
src/main/resources/assets/redlogicslim/lang/pt_br.lang:13: item.redlogicslim.insulated_wire.gray.name=Fio Isolado Cinza
src/main/resources/assets/redlogicslim/lang/pt_br.lang:14: item.redlogicslim.insulated_wire.light_gray.name=Fio Isolado Cinza-claro
src/main/resources/assets/redlogicslim/lang/pt_br.lang:15: item.redlogicslim.insulated_wire.cyan.name=Fio Isolado Ciano
src/main/resources/assets/redlogicslim/lang/pt_br.lang:16: item.redlogicslim.insulated_wire.purple.name=Fio Isolado Roxo
src/main/resources/assets/redlogicslim/lang/pt_br.lang:17: item.redlogicslim.insulated_wire.blue.name=Fio Isolado Azul
src/main/resources/assets/redlogicslim/lang/pt_br.lang:18: item.redlogicslim.insulated_wire.brown.name=Fio Isolado Marrom
src/main/resources/assets/redlogicslim/lang/pt_br.lang:19: item.redlogicslim.insulated_wire.green.name=Fio Isolado Verde
src/main/resources/assets/redlogicslim/lang/pt_br.lang:20: item.redlogicslim.insulated_wire.red.name=Fio Isolado Vermelho
src/main/resources/assets/redlogicslim/lang/pt_br.lang:21: item.redlogicslim.insulated_wire.black.name=Fio Isolado Preto
src/main/resources/assets/redlogicslim/lang/pt_br.lang:22: item.redlogicslim.conductive_plate.name=Placa Condutora
src/main/resources/assets/redlogicslim/lang/pt_br.lang:23: item.redlogicslim.anode.name=Ânodo
src/main/resources/assets/redlogicslim/lang/pt_br.lang:24: item.redlogicslim.cathode.name=Cátodo
src/main/resources/assets/redlogicslim/lang/pt_br.lang:25: item.redlogicslim.screwdriver.name=Chave de Fenda
src/main/resources/assets/redlogicslim/lang/pt_br.lang:26: item.redlogicslim.gate.or.name=Portão OR
src/main/resources/assets/redlogicslim/lang/pt_br.lang:27: item.redlogicslim.gate.nor.name=Portão NOR
src/main/resources/assets/redlogicslim/lang/pt_br.lang:28: item.redlogicslim.gate.not.name=Portão NOT
src/main/resources/assets/redlogicslim/lang/pt_br.lang:29: item.redlogicslim.gate.and.name=Portão AND
src/main/resources/assets/redlogicslim/lang/pt_br.lang:30: item.redlogicslim.gate.nand.name=Portão NAND
src/main/resources/assets/redlogicslim/lang/pt_br.lang:31: item.redlogicslim.gate.pulse.name=Formador de Pulso
src/main/resources/assets/redlogicslim/lang/pt_br.lang:32: item.redlogicslim.gate.repeater.name=Repetidor
src/main/resources/assets/redlogicslim/lang/pt_br.lang:33: item.redlogicslim.gate.rs_latch.name=Trava RS
src/main/resources/assets/redlogicslim/lang/pt_br.lang:34: item.redlogicslim.gate.toggle_latch.name=Trava de Alternância
src/main/resources/assets/redlogicslim/lang/pt_br.lang:35: item.redlogicslim.pointer.name=Ponteiro
src/main/resources/assets/redlogicslim/lang/pt_br.lang:36: item.redlogicslim.gate.randomizer.name=Aleatorizador
src/main/resources/assets/redlogicslim/lang/pt_br.lang:37: item.redlogicslim.gate.timer.name=Temporizador
src/main/resources/assets/redlogicslim/lang/pt_br.lang:38: item.redlogicslim.gate.sequencer.name=Sequenciador
src/main/resources/assets/redlogicslim/lang/pt_br.lang:39: item.redlogicslim.gate.counter.name=Contador
src/main/resources/assets/redlogicslim/lang/pt_br.lang:40: item.redlogicslim.gate.comparator.name=Comparador
src/main/resources/assets/redlogicslim/lang/pt_br.lang:42: redlogicslim.gui.maximum=Máximo  %s
src/main/resources/assets/redlogicslim/lang/pt_br.lang:43: redlogicslim.gui.increment=Incremento  %s
src/main/resources/assets/redlogicslim/lang/pt_br.lang:44: redlogicslim.gui.decrement=Decremento  %s
src/main/resources/assets/redlogicslim/lang/pt_br.lang:45: redlogicslim.gui.value=Valor  %s
src/main/resources/assets/redlogicslim/lang/pt_br.lang:46: redlogicslim.gui.interval=Intervalo  %s s  (%s ticks)
~~~

## Comando

~~~text
src/main/java/io/github/filipeleaalsilva/redlogicslim/SignalCommand.java:14:     @Override public String getName() { return RedLogicSlim.ID; }
src/main/java/io/github/filipeleaalsilva/redlogicslim/SignalCommand.java:15:     @Override public String getUsage(ICommandSender sender) { return "/redlogicslim signal | /redlogicslim stats | /redlogicslim set <max|incr|decr|valor> <valor>"; }
src/test/java/io/github/filipeleaalsilva/redlogicslim/client/GateGeometryTest.java:108:         String root = "/assets/redlogicslim/textures/";
~~~

## Documentação / listagens de jar

~~~text
ASSETS.md:7: `assets/redlogicslim/textures/items/pointer.png` é uma cópia byte a byte de `reference/projectred-1.12.x/resources/assets/projectred/textures/items/base/pointer.png`, Project Red sob [MIT](LICENSE-ProjectRed.md). É o ícone do ingrediente de fabricação.
ASSETS.md:11: Project Red, [MIT](LICENSE-ProjectRed.md). Cada arquivo foi copiado sem alteração de `reference/projectred-1.12.x/resources/assets/projectred/textures/` para `assets/redlogicslim/textures/` com o mesmo caminho relativo. As tochas continuam usando o atlas vanilla.
ASSETS.md:32: Project Red, [MIT](LICENSE-ProjectRed.md). Caminhos relativos a `reference/projectred-1.12.x/resources/assets/projectred/textures/` na origem e a `assets/redlogicslim/textures/` no JAR. Cópias idênticas, sem renomear nem recolorir. As máscaras são lidas na preparação dos modelos. Os sprites `minecraft:blocks/redstone_torch_on` e `minecraft:blocks/redstone_torch_off` vêm do atlas do jogo e não integram o JAR.
ASSETS.md:62: Quatro PNGs do Project Red sob a [licença MIT](LICENSE-ProjectRed.md), idênticos aos originais de `reference/projectred-1.12.x/resources/assets/projectred/textures/items/base/`. No JAR ficam em `assets/redlogicslim/textures/items/`, sem renomear nem recolorir.
ASSETS.md:75: Origem em `reference/projectred-1.12.x/resources/assets/projectred/textures/blocks/integration/insulated/`. Destino em `assets/redlogicslim/textures/blocks/insulated/`.
ASSETS.md:98: O JAR `redlogicslim-0.1.0-alpha.9.jar` contém quatro PNGs e nenhum OBJ. Os quatro arquivos vêm do [Project Red](https://github.com/MrTJP/ProjectRed), sob a [licença MIT](LICENSE-ProjectRed.md). Copyright (c) 2023 MrTJP, ChickenBones, covers1624. Consulte também [NOTICE.md](NOTICE.md).
ASSETS.md:100: A origem abaixo é relativa a `reference/projectred-1.12.x/resources/assets/projectred/textures/`. O destino é relativo a `assets/redlogicslim/textures/` no JAR.
ASSETS.md:115: Project Red, [MIT](LICENSE-ProjectRed.md). Cada caminho abaixo é relativo a `reference/projectred-1.12.x/resources/assets/projectred/textures/` na origem e `assets/redlogicslim/textures/` no JAR. Cópias binárias sem alterações nem renomeações.
ASSETS.md:137: Project Red, MIT. Cópias integrais de `reference/projectred-1.12.x/resources/assets/projectred/textures/` para `assets/redlogicslim/textures/` nos caminhos abaixo. Ambos os chips reutilizam `obj/integration/chip.obj`.
README.md:8: 2. Faça backup do mundo e feche o jogo e o servidor. Mantenha uma única versão do RedLogic Slim na pasta `mods` de cada instalação. Use `redlogicslim-0.6.0-alpha.2.jar` no cliente e no servidor.
README.md:9: 3. Abra o mundo. Procure o fio na aba Redstone ou use `/give @p redlogicslim:red_alloy_wire 64`. Com permissão de operador de nível 2 ou superior, mire no fio e execute `/redlogicslim signal` para consultar sinal interno, potência vanilla e face de apoio.
README.md:17: Na aba Redstone, escolha OR, NOR, NOT, AND ou NAND. A frente no piso com rotação 0 aponta para o norte. Cada um desses cinco tem modelo 3D e ícone próprio. Use a chave de fenda para girar e agache ao usar para mudar as entradas habilitadas (saídas no NOT). Esses cinco portões usam atraso de dois ticks de jogo. Mire na placa com `/redlogicslim signal` para consultar tipo, orientação, configuração, entradas, saídas e prazo.
README.md:19: O Pulse Former emite um pulso de dois ticks na subida. Clique no Repeater sem a chave para selecionar de 2 a 256 ticks. O RS Latch memoriza o lado acionado e tem quatro configurações. O Toggle Latch alterna com uma subida isolada ou clique sem chave. Consulte `/redlogicslim signal` para conferir memória, atraso e prazo pendente.
README.md:21: O Randomizer mostra o sorteio em três chips amarelos. Timer e Sequencer têm ponteiros animados. O ponteiro do Counter acompanha o valor em passos de um grau. Clique sem a chave no Timer ou Sequencer para ajustar o intervalo, ou no Counter para ajustar máximo e passos. Os botões enviam cada alteração ao servidor. Esc fecha a tela. Como operador, mire na placa e use `/redlogicslim set max 80` para ajustar o ciclo do Timer ou o passo do Sequencer em ticks. O Counter aceita `max`, `incr`, `decr` e `valor`. Consulte o [roteiro](docs/tests-phase5.md) e o [relatório do GATE 5C](docs/phase5c-report.md).
README.md:29: Resultados no dedicado com a placa no piso. Coloque a fonte na célula ao lado, na altura da placa, e mantenha o outro lado livre. Leia B com `/redlogicslim signal`. Uma fonte desligada fornece zero.
README.md:51: - `/redlogicslim signal` consulta a peça mirada. No Comparator, confira A, B e `analog` para a saída de 0 a 15.
README.md:52: - `/redlogicslim set <campo> <valor>` altera o portão mirado conforme os campos descritos acima.
README.md:53: - `/redlogicslim stats` mostra totais acumulados no processo do servidor. `rounds` conta rodadas, `signals` conta sinais alterados, `external` conta avisos externos, `elapsedNs` soma o tempo registrado em nanossegundos e `debug` informa se o log está ativo.
README.md:54: - Para detalhar cada rodada em `debug.log`, inicie a JVM do servidor com `-Dredlogicslim.debug=true`. Em jogo local, use a JVM do cliente. Por padrão está desligado. Deixe ligado apenas para diagnóstico. O custo observado foi de **cerca de 150 µs por vencimento isolado** na bancada da Fase 5, sujeito a variação. Veja a [comparação do 6A](docs/phase6a-report.md).
docs/SCOPE.md:1: # RedLogic Slim (modid: redlogicslim)
docs/audit-phase0.md:5: Base da leitura — `docs/SCOPE.md`, modid `redlogicslim`, commit anotado em `docs/REFERENCE_COMMIT.txt` (`11da8db1f23ca9659f81ad6427e4f489b6dd82b5`). A árvore local em `reference/projectred-1.12.x/` não traz histórico próprio para autenticar o SHA. Caminhos de código abaixo partem de `src/mrtjp/projectred/` nessa árvore. Recursos e receitas partem da raiz dela. Inspecionei também bytecode com javap em `reference/jars/ForgeMultipart-1.12.2-2.6.2.83-universal.jar` (FMP, pacote `codechicken.multipart`) e `MrTJPCore-1.12.2-2.1.4.43-universal.jar`. Auditoria estática, sem execução do jogo. Propostas e previsões estão separadas do comportamento observado.
docs/audit-phase0.md:210: - Em `src/main/resources/mcmod.info`, raiz array com um objeto, modid redlogicslim, nome RedLogic Slim, versão expandida, mcversion 1.12.2, `"dependencies": []`. Deixar também vazios requisitos de mods na anotação. [Metadados Forge 1.12](https://docs.minecraftforge.net/en/1.12.x/gettingstarted/structuring/). Não empacotar Scala, FMP, CodeChickenLib, MrTJPCore ou Project Red. Remover registro de mixins e coremods desnecessários.
docs/audit-phase0.md:227: **Medição em memória.** Os 102 PNGs somam 317.004 bytes e os 5 OBJ somam 6.705 bytes. Empacotando só esses 107 arquivos sob `assets/redlogicslim/`, mantendo os sufixos originais, com zipfile ZIP_DEFLATED padrão, obtive 235.531 bytes de dados comprimidos e **257.777 bytes de ZIP** com cabeçalhos. Não foi gravado arquivo de teste.
docs/phase1-jar.txt:4: assets/redlogicslim/blockstates/container.json
docs/phase1-jar.txt:5: assets/redlogicslim/lang/en_us.lang
docs/phase1-jar.txt:6: assets/redlogicslim/lang/pt_br.lang
docs/phase1-jar.txt:7: assets/redlogicslim/models/item/placeholder.json
docs/phase1-jar.txt:8: assets/redlogicslim/models/item/plate.json
docs/phase1-jar.txt:9: assets/redlogicslim/models/item/red_alloy_wire.json
docs/phase1-jar.txt:10: assets/redlogicslim/models/item/red_ingot.json
docs/phase1-jar.txt:11: assets/redlogicslim/models/item/red_iron_compound.json
docs/phase1-jar.txt:12: assets/redlogicslim/recipes/red_alloy_wire.json
docs/phase1-jar.txt:13: assets/redlogicslim/recipes/red_iron_compound.json
docs/phase1-jar.txt:14: assets/redlogicslim/textures/blocks/redalloy.png
docs/phase1-jar.txt:15: assets/redlogicslim/textures/items/plate.png
docs/phase1-jar.txt:16: assets/redlogicslim/textures/items/red_ingot.png
docs/phase1-jar.txt:17: assets/redlogicslim/textures/items/red_iron_compound.png
docs/phase1-jar.txt:18: io/github/filipeleaalsilva/redlogicslim/Connections$Node.class
docs/phase1-jar.txt:19: io/github/filipeleaalsilva/redlogicslim/Connections$View.class
docs/phase1-jar.txt:20: io/github/filipeleaalsilva/redlogicslim/Connections.class
docs/phase1-jar.txt:21: io/github/filipeleaalsilva/redlogicslim/FaceBlock.class
docs/phase1-jar.txt:22: io/github/filipeleaalsilva/redlogicslim/FaceItem$1.class
docs/phase1-jar.txt:23: io/github/filipeleaalsilva/redlogicslim/FaceItem.class
docs/phase1-jar.txt:24: io/github/filipeleaalsilva/redlogicslim/FacePart.class
docs/phase1-jar.txt:25: io/github/filipeleaalsilva/redlogicslim/FaceRules.class
docs/phase1-jar.txt:26: io/github/filipeleaalsilva/redlogicslim/FaceSnapshot$1.class
docs/phase1-jar.txt:27: io/github/filipeleaalsilva/redlogicslim/FaceSnapshot$Slot.class
docs/phase1-jar.txt:28: io/github/filipeleaalsilva/redlogicslim/FaceSnapshot.class
docs/phase1-jar.txt:29: io/github/filipeleaalsilva/redlogicslim/FaceTile.class
docs/phase1-jar.txt:30: io/github/filipeleaalsilva/redlogicslim/PartScheduler.class
docs/phase1-jar.txt:31: io/github/filipeleaalsilva/redlogicslim/RedLogicSlim.class
docs/phase1-jar.txt:32: io/github/filipeleaalsilva/redlogicslim/SignalCommand.class
docs/phase1-jar.txt:33: io/github/filipeleaalsilva/redlogicslim/WireAppearance.class
docs/phase1-jar.txt:34: io/github/filipeleaalsilva/redlogicslim/WireSignal$Graph.class
docs/phase1-jar.txt:35: io/github/filipeleaalsilva/redlogicslim/WireSignal$Mode.class
docs/phase1-jar.txt:36: io/github/filipeleaalsilva/redlogicslim/WireSignal$Work.class
docs/phase1-jar.txt:37: io/github/filipeleaalsilva/redlogicslim/WireSignal.class
docs/phase1-jar.txt:38: io/github/filipeleaalsilva/redlogicslim/WireTicks$DustWatch.class
docs/phase1-jar.txt:39: io/github/filipeleaalsilva/redlogicslim/WireTicks.class
docs/phase1-jar.txt:40: io/github/filipeleaalsilva/redlogicslim/WireWorld.class
docs/phase1-jar.txt:41: io/github/filipeleaalsilva/redlogicslim/client/ClientEvents.class
docs/phase1-jar.txt:42: io/github/filipeleaalsilva/redlogicslim/client/FaceModel$1.class
docs/phase1-jar.txt:43: io/github/filipeleaalsilva/redlogicslim/client/FaceModel$Box.class
docs/phase1-jar.txt:44: io/github/filipeleaalsilva/redlogicslim/client/FaceModel.class
docs/phase1-report.md:5: **Artefato final** — `build/libs/redlogicslim-0.1.0-alpha.9.jar`, 80.054 bytes. SHA-256 `8F5A39FD18F9284BD58CF9BB1D58606D112426C7ED1C8DE089F34E186E3D6339`. As seções numeradas abaixo registram versões intermediárias e decisões na ordem em que foram tomadas.
docs/phase1-report.md:9: - Minecraft 1.12.2, Java 25, RetroFuturaGradle, modid `redlogicslim`. Container próprio de seis faces com suporte, seleção, quebra individual, drops, NBT e sincronização. Composto, lingote, placa e fio com receitas. Placeholder mantido para testes.
docs/phase1-report.md:11: - `/redlogicslim signal` usa o raytrace do servidor e o subHit da peça. Exige jogador com nível de permissão 2 e, no dedicado, entrada na lista de operadores. Sem referência a classes do cliente no comando.
docs/phase1-report.md:27: O log DEBUG de `redlogicslim` registra `dim`, `tick`, `signals`, `external`, `elapsedNs`, `solveNs` e `notifyNs`. O total cobre a entrada em flush até o fim das entregas. Cálculo inclui montagem das sementes e WireSignal.settle. Avisos somam exclusivamente os intervalos em torno de cada world.neighborChanged. O restante inclui publicação, sincronização, comparação, deduplicação e filtragem. O intervalo não inclui a escrita da linha de log nem trabalho agendado para ticks posteriores.
docs/phase1-report.md:94: A [listagem completa](phase1-jar.txt) tem 47 arquivos. As 27 classes major 69 estão em `io.github.filipeleaalsilva.redlogicslim` ou no subpacote client. ZIP íntegro, `mcmod.info` com `dependencies: []`, NOTICE.md e LICENSE-ProjectRed.md iguais aos da raiz. Não há testes, auxiliares de medição, classes externas, JARs internos ou Scala. Os hashes do artefato reobfuscado, do cliente e dos dedicados coincidiram.
docs/phase1-report.md:105: python -B src/test/python/phase1.py build/libs/redlogicslim-0.1.0-alpha.9.jar
docs/phase1-report.md:121: - `build/libs/redlogicslim-0.1.0-alpha.1.jar`, saída de reobfJar, **7.972 bytes**. SHA-256 `18E22B5513A41C1ADA05F7B7679CB77B7C1DC8FC386F04DD5FF712B7C5A6134A`. Conferi o mesmo hash nas duas instalações de teste. A variante -dev não foi usada.
docs/phase1-report.md:122: - `javap -verbose -classpath build/libs/redlogicslim-0.1.0-alpha.1.jar io.github.filipeleaalsilva.redlogicslim.RedLogicSlim io.github.filipeleaalsilva.redlogicslim.client.TestModels` confirmou **major 69 nas duas classes** e referências remapeadas, por exemplo Block.func_149663_c. TestModels é exclusiva do cliente.
docs/phase1-report.md:133: O mesmo JAR registrou `redlogicslim:test_block`, seu ItemBlock e `redlogicslim:test_item`. O evento FMLLoadCompleteEvent registrou os dois nomes nos logs de ambos os lados.
docs/phase1-report.md:154: Build aprovado, `redlogicslim-0.1.0-alpha.2.jar` com 21.137 bytes. Conferi os PNGs byte a byte, modelos, nomes em en_us e pt_br e grade JSON no JAR. Cliente isolado da instância 1.12.2 e dedicado carregaram em Cleanroom 0.6.13-alpha com Java 25. Nas fornalhas criadas por comando faltava CookTimeTotal no primeiro teste. Com o campo inicializado em 200, blockdata e testforblock confirmaram 1 composto → 1 lingote e 1 pedra → 2 placas no slot de saída. Não testei manualmente a bancada, o dicionário de minérios com outro mod ou a aparência no inventário. Ainda sem JUnit nesta etapa.
docs/phase1-report.md:164: **Build.** Gradle build passou. Artefato redlogicslim-0.1.0-alpha.3.jar de 38.681 bytes. Conferi os JSONs e as nove classes major 69. SHA-256 DEF307C61CF97A27D848085EF7B9CEAD00F8B8987F4D89368AE4177B68E36415 idêntico no build, no cliente e no dedicado. Os auxiliares temporários de teste ficaram separados do JAR e do Git.
docs/phase1-report.md:184: Build e 11 testes JUnit passaram. O primeiro ensaio no dedicado mostrou uma diagonal obsoleta ao substituir o bloco inteiro por ar. Acrescentei atualização em breakBlock. No reteste em Cleanroom 0.6.13-alpha com Java 25, o auxiliar temporário registrou 25 verificações positivas com jogador simulado, incluindo bloqueio e reabertura, remoção diagonal, reta, interna, apoio removido, placeholder, corte e reposição no anel. Após reiniciar o dedicado, as máscaras da curva e do contato com o placeholder foram reconstruídas. Logs locais em run/server4/placement.log e run/server4/console.log. JAR intermediário redlogicslim-0.1.0-alpha.4.jar com 49.760 bytes. Validação de bancada e visual pendente nesta etapa.
docs/phase1-report.md:190: Build final com Java 25 e 14 testes JUnit passaram sem falhas ou testes ignorados. O JAR reobfuscado redlogicslim-0.1.0-alpha.6.jar tem 60.613 bytes e 19 classes major 69. SHA-256 idêntico no build, no cliente e no dedicado, FC9CD31C2164206048E3A6FA21FEDB7730400E16B4D40C15465BDBF91BBC395D.
docs/phase1-report.md:228: JAR redlogicslim-0.1.0-alpha.7.jar com 77.500 bytes, 26 classes major 69 e nenhum auxiliar de teste. SHA-256 igual no build, cliente e servidor, 6C599328211317BD0FD08F565CF49FABA4872C86A0D49204BA6CD2F1B28FC392.
docs/phase2-report.md:7: `build/libs/redlogicslim-0.2.0-alpha.1.jar` tem **250.624 bytes**. SHA-256 `630AFCF4727876544170BA5B024EE60EB2632FCB7335C341A3A358E97DBA5A93` igual no build e nos dois lados do ensaio. ZIP íntegro, JSONs válidos, dependencies vazio e 28 classes major 69 no pacote do mod. Nenhum ITickable ou auxiliar de teste no artefato. NOTICE.md e LICENSE-ProjectRed.md conferem com a raiz.
docs/phase3a-report.md:7: O JAR reobfuscado `build/libs/redlogicslim-0.3.0-alpha.1.jar` tem **285.864 bytes**. SHA-256 `3c36e9a8b909387a153475eaee4e3c3a9c2b5669019c28b906b3d54f5dd41600`, igual no build, no cliente e no dedicado. As 32 classes são do pacote do mod, major 69. Sem auxiliares de teste. O arquivo contém `NOTICE.md`, `LICENSE-ProjectRed.md` e `mcmod.info` com dependências vazias. Os quatro novos PNGs conferem byte a byte com os originais do Project Red.
docs/phase3b-report.md:7: `build/libs/redlogicslim-0.3.0-alpha.2.jar` · 329.608 bytes · SHA-256 `85298951035efedb4c07fc8b65fdaf3b40051d9adf45b7e1937e11d3b48f12ec`.
docs/phase4-report.md:7: `build/libs/redlogicslim-0.4.0-alpha.1.jar`, **348.345 bytes**. SHA-256 `72c0100284b56e4e5588e42cb49ffaa33c9c3db69e640da5083a42de6c033390`. O build e as instâncias de teste usaram o mesmo artefato. As 45 classes são do pacote do mod, major 69. O JAR inclui os avisos de licença e mcmod.info com dependências vazias. Não inclui as sondas, os testes ou os sprites vanilla. Conferi os 41 arquivos de integração byte a byte contra Project Red, incluindo os 16 novos.
docs/phase5a-report.md:5: `redlogicslim-0.5.0-alpha.1.jar` reobfuscado, 362.159 bytes, SHA-256 `e181a28613658aa502c1122d53f097b6f0545cf2c2e5bbf76b432805069ac126`. Mesmo arquivo no cliente e nos dedicados de regressão e desempenho. As 46 classes são do pacote do mod, major 69, sem auxiliares de ensaio. O JAR contém NOTICE.md, LICENSE-ProjectRed.md e mcmod.info com dependências vazias. A comparação binária confirmou os 41 recursos de integração anteriores e o novo ícone do ingrediente Pointer contra Project Red. Ver [inventário](../ASSETS.md).
docs/phase5b-report.md:5: `redlogicslim-0.5.0-alpha.2.jar`, 373.244 bytes, SHA-256 `bf8900f50c67c87a43f900cbe659b014d274a9fd5c6912727db6141c9f3b8d6a`. O build final e os arquivos usados nos dois clientes e nos dedicados têm o mesmo hash. O JAR inclui 51 classes do pacote do mod, major 69, sem sondas, com dependências vazias no mcmod.info e com os dois avisos legais. Nenhum recurso gráfico novo. As quatro placas continuam provisórias.
docs/phase5b-report.md:7: O [contrato de ajustes](phase5b-limits.md) foi registrado antes da implementação. A tela vanilla usa botões, texto e retângulos. Esc fecha e cada clique envia uma variação pelo canal `redlogicslim` com SimpleNetworkWrapper. O servidor processa na thread do mundo e confere alcance, dimensão, jogador, proteção do bloco, slot e identificador temporário da instalação. O valor absoluto vem do servidor. A sincronização normal do container leva o máximo, o valor e o prazo. Durante a contagem do Timer, o início é recuperável por `Deadline - PointerMax`. No Sequencer a referência é a hora do mundo. Não há pacote periódico de animação.
docs/phase5c-report.md:5: `redlogicslim-0.5.0-alpha.3.jar` reobfuscado, 400.522 bytes. SHA-256 `d2a1525cdc6641bd9227a541d541523f205ec0a56e51f13a78ac6f707765fd2b`. JDK 25, 52 classes do pacote do mod com major 69, sem sondas. Inclui NOTICE.md, LICENSE-ProjectRed.md e mcmod.info com dependências vazias. Os 58 recursos de integração no JAR coincidem byte a byte com a referência, incluindo os 15 PNGs e dois OBJ do [inventário novo](../ASSETS.md#gate-5c). As tochas usam o atlas vanilla.
docs/phase6-jar.txt:4: assets/redlogicslim/blockstates/container.json
docs/phase6-jar.txt:5: assets/redlogicslim/lang/en_us.lang
docs/phase6-jar.txt:6: assets/redlogicslim/lang/pt_br.lang
docs/phase6-jar.txt:7: assets/redlogicslim/models/item/anode.json
docs/phase6-jar.txt:8: assets/redlogicslim/models/item/cathode.json
docs/phase6-jar.txt:9: assets/redlogicslim/models/item/conductive_plate.json
docs/phase6-jar.txt:10: assets/redlogicslim/models/item/placeholder.json
docs/phase6-jar.txt:11: assets/redlogicslim/models/item/plate.json
docs/phase6-jar.txt:12: assets/redlogicslim/models/item/pointer.json
docs/phase6-jar.txt:13: assets/redlogicslim/models/item/red_alloy_wire.json
docs/phase6-jar.txt:14: assets/redlogicslim/models/item/red_ingot.json
docs/phase6-jar.txt:15: assets/redlogicslim/models/item/red_iron_compound.json
docs/phase6-jar.txt:16: assets/redlogicslim/models/item/screwdriver.json
docs/phase6-jar.txt:17: assets/redlogicslim/recipes/anode.json
docs/phase6-jar.txt:18: assets/redlogicslim/recipes/cathode.json
docs/phase6-jar.txt:19: assets/redlogicslim/recipes/conductive_plate.json
docs/phase6-jar.txt:20: assets/redlogicslim/recipes/gate_and.json
docs/phase6-jar.txt:21: assets/redlogicslim/recipes/gate_comparator.json
docs/phase6-jar.txt:22: assets/redlogicslim/recipes/gate_counter.json
docs/phase6-jar.txt:23: assets/redlogicslim/recipes/gate_nand.json
docs/phase6-jar.txt:24: assets/redlogicslim/recipes/gate_nor.json
docs/phase6-jar.txt:25: assets/redlogicslim/recipes/gate_not.json
docs/phase6-jar.txt:26: assets/redlogicslim/recipes/gate_or.json
docs/phase6-jar.txt:27: assets/redlogicslim/recipes/gate_pulse.json
docs/phase6-jar.txt:28: assets/redlogicslim/recipes/gate_randomizer.json
docs/phase6-jar.txt:29: assets/redlogicslim/recipes/gate_repeater.json
docs/phase6-jar.txt:30: assets/redlogicslim/recipes/gate_rs_latch.json
docs/phase6-jar.txt:31: assets/redlogicslim/recipes/gate_sequencer.json
docs/phase6-jar.txt:32: assets/redlogicslim/recipes/gate_timer.json
docs/phase6-jar.txt:33: assets/redlogicslim/recipes/gate_toggle_latch.json
docs/phase6-jar.txt:34: assets/redlogicslim/recipes/insulated_black.json
docs/phase6-jar.txt:35: assets/redlogicslim/recipes/insulated_black_recolor.json
docs/phase6-jar.txt:36: assets/redlogicslim/recipes/insulated_blue.json
docs/phase6-jar.txt:37: assets/redlogicslim/recipes/insulated_blue_recolor.json
docs/phase6-jar.txt:38: assets/redlogicslim/recipes/insulated_brown.json
docs/phase6-jar.txt:39: assets/redlogicslim/recipes/insulated_brown_recolor.json
docs/phase6-jar.txt:40: assets/redlogicslim/recipes/insulated_cyan.json
docs/phase6-jar.txt:41: assets/redlogicslim/recipes/insulated_cyan_recolor.json
docs/phase6-jar.txt:42: assets/redlogicslim/recipes/insulated_gray.json
docs/phase6-jar.txt:43: assets/redlogicslim/recipes/insulated_gray_recolor.json
docs/phase6-jar.txt:44: assets/redlogicslim/recipes/insulated_green.json
docs/phase6-jar.txt:45: assets/redlogicslim/recipes/insulated_green_recolor.json
docs/phase6-jar.txt:46: assets/redlogicslim/recipes/insulated_light_blue.json
docs/phase6-jar.txt:47: assets/redlogicslim/recipes/insulated_light_blue_recolor.json
docs/phase6-jar.txt:48: assets/redlogicslim/recipes/insulated_light_gray.json
docs/phase6-jar.txt:49: assets/redlogicslim/recipes/insulated_light_gray_recolor.json
docs/phase6-jar.txt:50: assets/redlogicslim/recipes/insulated_lime.json
docs/phase6-jar.txt:51: assets/redlogicslim/recipes/insulated_lime_recolor.json
docs/phase6-jar.txt:52: assets/redlogicslim/recipes/insulated_magenta.json
docs/phase6-jar.txt:53: assets/redlogicslim/recipes/insulated_magenta_recolor.json
docs/phase6-jar.txt:54: assets/redlogicslim/recipes/insulated_orange.json
docs/phase6-jar.txt:55: assets/redlogicslim/recipes/insulated_orange_recolor.json
docs/phase6-jar.txt:56: assets/redlogicslim/recipes/insulated_pink.json
docs/phase6-jar.txt:57: assets/redlogicslim/recipes/insulated_pink_recolor.json
docs/phase6-jar.txt:58: assets/redlogicslim/recipes/insulated_purple.json
docs/phase6-jar.txt:59: assets/redlogicslim/recipes/insulated_purple_recolor.json
docs/phase6-jar.txt:60: assets/redlogicslim/recipes/insulated_red.json
docs/phase6-jar.txt:61: assets/redlogicslim/recipes/insulated_red_recolor.json
docs/phase6-jar.txt:62: assets/redlogicslim/recipes/insulated_white.json
docs/phase6-jar.txt:63: assets/redlogicslim/recipes/insulated_white_recolor.json
docs/phase6-jar.txt:64: assets/redlogicslim/recipes/insulated_yellow.json
docs/phase6-jar.txt:65: assets/redlogicslim/recipes/insulated_yellow_recolor.json
docs/phase6-jar.txt:66: assets/redlogicslim/recipes/pointer.json
docs/phase6-jar.txt:67: assets/redlogicslim/recipes/red_alloy_wire.json
docs/phase6-jar.txt:68: assets/redlogicslim/recipes/red_iron_compound.json
docs/phase6-jar.txt:69: assets/redlogicslim/recipes/screwdriver.json
docs/phase6-jar.txt:70: assets/redlogicslim/textures/blocks/insulated/blackoff.png
docs/phase6-jar.txt:71: assets/redlogicslim/textures/blocks/insulated/blackon.png
docs/phase6-jar.txt:72: assets/redlogicslim/textures/blocks/insulated/blueoff.png
docs/phase6-jar.txt:73: assets/redlogicslim/textures/blocks/insulated/blueon.png
docs/phase6-jar.txt:74: assets/redlogicslim/textures/blocks/insulated/brownoff.png
docs/phase6-jar.txt:75: assets/redlogicslim/textures/blocks/insulated/brownon.png
docs/phase6-jar.txt:76: assets/redlogicslim/textures/blocks/insulated/cyanoff.png
docs/phase6-jar.txt:77: assets/redlogicslim/textures/blocks/insulated/cyanon.png
docs/phase6-jar.txt:78: assets/redlogicslim/textures/blocks/insulated/grayoff.png
docs/phase6-jar.txt:79: assets/redlogicslim/textures/blocks/insulated/grayon.png
docs/phase6-jar.txt:80: assets/redlogicslim/textures/blocks/insulated/greenoff.png
docs/phase6-jar.txt:81: assets/redlogicslim/textures/blocks/insulated/greenon.png
docs/phase6-jar.txt:82: assets/redlogicslim/textures/blocks/insulated/light_blueoff.png
docs/phase6-jar.txt:83: assets/redlogicslim/textures/blocks/insulated/light_blueon.png
docs/phase6-jar.txt:84: assets/redlogicslim/textures/blocks/insulated/light_grayoff.png
docs/phase6-jar.txt:85: assets/redlogicslim/textures/blocks/insulated/light_grayon.png
docs/phase6-jar.txt:86: assets/redlogicslim/textures/blocks/insulated/limeoff.png
docs/phase6-jar.txt:87: assets/redlogicslim/textures/blocks/insulated/limeon.png
docs/phase6-jar.txt:88: assets/redlogicslim/textures/blocks/insulated/magentaoff.png
docs/phase6-jar.txt:89: assets/redlogicslim/textures/blocks/insulated/magentaon.png
docs/phase6-jar.txt:90: assets/redlogicslim/textures/blocks/insulated/orangeoff.png
docs/phase6-jar.txt:91: assets/redlogicslim/textures/blocks/insulated/orangeon.png
docs/phase6-jar.txt:92: assets/redlogicslim/textures/blocks/insulated/pinkoff.png
docs/phase6-jar.txt:93: assets/redlogicslim/textures/blocks/insulated/pinkon.png
docs/phase6-jar.txt:94: assets/redlogicslim/textures/blocks/insulated/purpleoff.png
docs/phase6-jar.txt:95: assets/redlogicslim/textures/blocks/insulated/purpleon.png
docs/phase6-jar.txt:96: assets/redlogicslim/textures/blocks/insulated/redoff.png
docs/phase6-jar.txt:97: assets/redlogicslim/textures/blocks/insulated/redon.png
docs/phase6-jar.txt:98: assets/redlogicslim/textures/blocks/insulated/whiteoff.png
docs/phase6-jar.txt:99: assets/redlogicslim/textures/blocks/insulated/whiteon.png
docs/phase6-jar.txt:100: assets/redlogicslim/textures/blocks/insulated/yellowoff.png
docs/phase6-jar.txt:101: assets/redlogicslim/textures/blocks/insulated/yellowon.png
docs/phase6-jar.txt:102: assets/redlogicslim/textures/blocks/integration/base.png
docs/phase6-jar.txt:103: assets/redlogicslim/textures/blocks/integration/lever.png
docs/phase6-jar.txt:104: assets/redlogicslim/textures/blocks/integration/minuschipoff.png
docs/phase6-jar.txt:105: assets/redlogicslim/textures/blocks/integration/minuschipon.png
docs/phase6-jar.txt:106: assets/redlogicslim/textures/blocks/integration/pluschipoff.png
docs/phase6-jar.txt:107: assets/redlogicslim/textures/blocks/integration/pluschipon.png
docs/phase6-jar.txt:108: assets/redlogicslim/textures/blocks/integration/pointer.png
docs/phase6-jar.txt:109: assets/redlogicslim/textures/blocks/integration/surface/and-0.png
docs/phase6-jar.txt:110: assets/redlogicslim/textures/blocks/integration/surface/and-1.png
docs/phase6-jar.txt:111: assets/redlogicslim/textures/blocks/integration/surface/and-2.png
docs/phase6-jar.txt:112: assets/redlogicslim/textures/blocks/integration/surface/and-3.png
docs/phase6-jar.txt:113: assets/redlogicslim/textures/blocks/integration/surface/bordermatte.png
docs/phase6-jar.txt:114: assets/redlogicslim/textures/blocks/integration/surface/comparator-0.png
docs/phase6-jar.txt:115: assets/redlogicslim/textures/blocks/integration/surface/comparator-1.png
docs/phase6-jar.txt:116: assets/redlogicslim/textures/blocks/integration/surface/comparator-2.png
docs/phase6-jar.txt:117: assets/redlogicslim/textures/blocks/integration/surface/comparator-3.png
docs/phase6-jar.txt:118: assets/redlogicslim/textures/blocks/integration/surface/count-0.png
docs/phase6-jar.txt:119: assets/redlogicslim/textures/blocks/integration/surface/count-1.png
docs/phase6-jar.txt:120: assets/redlogicslim/textures/blocks/integration/surface/nand-0.png
docs/phase6-jar.txt:121: assets/redlogicslim/textures/blocks/integration/surface/nand-1.png
docs/phase6-jar.txt:122: assets/redlogicslim/textures/blocks/integration/surface/nand-2.png
docs/phase6-jar.txt:123: assets/redlogicslim/textures/blocks/integration/surface/nand-3.png
docs/phase6-jar.txt:124: assets/redlogicslim/textures/blocks/integration/surface/nor-0.png
docs/phase6-jar.txt:125: assets/redlogicslim/textures/blocks/integration/surface/nor-1.png
docs/phase6-jar.txt:126: assets/redlogicslim/textures/blocks/integration/surface/nor-2.png
docs/phase6-jar.txt:127: assets/redlogicslim/textures/blocks/integration/surface/nor-3.png
docs/phase6-jar.txt:128: assets/redlogicslim/textures/blocks/integration/surface/not-0.png
docs/phase6-jar.txt:129: assets/redlogicslim/textures/blocks/integration/surface/not-1.png
docs/phase6-jar.txt:130: assets/redlogicslim/textures/blocks/integration/surface/not-2.png
docs/phase6-jar.txt:131: assets/redlogicslim/textures/blocks/integration/surface/not-3.png
docs/phase6-jar.txt:132: assets/redlogicslim/textures/blocks/integration/surface/or-0.png
docs/phase6-jar.txt:133: assets/redlogicslim/textures/blocks/integration/surface/or-1.png
docs/phase6-jar.txt:134: assets/redlogicslim/textures/blocks/integration/surface/or-2.png
docs/phase6-jar.txt:135: assets/redlogicslim/textures/blocks/integration/surface/or-3.png
docs/phase6-jar.txt:136: assets/redlogicslim/textures/blocks/integration/surface/pulse-0.png
docs/phase6-jar.txt:137: assets/redlogicslim/textures/blocks/integration/surface/pulse-1.png
docs/phase6-jar.txt:138: assets/redlogicslim/textures/blocks/integration/surface/pulse-2.png
docs/phase6-jar.txt:139: assets/redlogicslim/textures/blocks/integration/surface/rand-0.png
docs/phase6-jar.txt:140: assets/redlogicslim/textures/blocks/integration/surface/rand-1.png
docs/phase6-jar.txt:141: assets/redlogicslim/textures/blocks/integration/surface/rand-2.png
docs/phase6-jar.txt:142: assets/redlogicslim/textures/blocks/integration/surface/rand-3.png
docs/phase6-jar.txt:143: assets/redlogicslim/textures/blocks/integration/surface/rand-4.png
docs/phase6-jar.txt:144: assets/redlogicslim/textures/blocks/integration/surface/rand-5.png
docs/phase6-jar.txt:145: assets/redlogicslim/textures/blocks/integration/surface/rand-6.png
docs/phase6-jar.txt:146: assets/redlogicslim/textures/blocks/integration/surface/repeater-0.png
docs/phase6-jar.txt:147: assets/redlogicslim/textures/blocks/integration/surface/repeater-1.png
docs/phase6-jar.txt:148: assets/redlogicslim/textures/blocks/integration/surface/rslatch-0.png
docs/phase6-jar.txt:149: assets/redlogicslim/textures/blocks/integration/surface/rslatch-1.png
docs/phase6-jar.txt:150: assets/redlogicslim/textures/blocks/integration/surface/rslatch2-0.png
docs/phase6-jar.txt:151: assets/redlogicslim/textures/blocks/integration/surface/rslatch2-1.png
docs/phase6-jar.txt:152: assets/redlogicslim/textures/blocks/integration/surface/rslatch2-2.png
docs/phase6-jar.txt:153: assets/redlogicslim/textures/blocks/integration/surface/rslatch2-3.png
docs/phase6-jar.txt:154: assets/redlogicslim/textures/blocks/integration/surface/time-0.png
docs/phase6-jar.txt:155: assets/redlogicslim/textures/blocks/integration/surface/time-1.png
docs/phase6-jar.txt:156: assets/redlogicslim/textures/blocks/integration/surface/time-2.png
docs/phase6-jar.txt:157: assets/redlogicslim/textures/blocks/integration/surface/toglatch-0.png
docs/phase6-jar.txt:158: assets/redlogicslim/textures/blocks/integration/surface/toglatch-1.png
docs/phase6-jar.txt:159: assets/redlogicslim/textures/blocks/integration/surface/wirematte-off.png
docs/phase6-jar.txt:160: assets/redlogicslim/textures/blocks/integration/surface/wirematte-on.png
docs/phase6-jar.txt:161: assets/redlogicslim/textures/blocks/integration/yellowchipoff.png
docs/phase6-jar.txt:162: assets/redlogicslim/textures/blocks/integration/yellowchipon.png
docs/phase6-jar.txt:163: assets/redlogicslim/textures/blocks/redalloy.png
docs/phase6-jar.txt:164: assets/redlogicslim/textures/items/anode.png
docs/phase6-jar.txt:165: assets/redlogicslim/textures/items/cathode.png
docs/phase6-jar.txt:166: assets/redlogicslim/textures/items/conductive_plate.png
docs/phase6-jar.txt:167: assets/redlogicslim/textures/items/plate.png
docs/phase6-jar.txt:168: assets/redlogicslim/textures/items/pointer.png
docs/phase6-jar.txt:169: assets/redlogicslim/textures/items/red_ingot.png
docs/phase6-jar.txt:170: assets/redlogicslim/textures/items/red_iron_compound.png
docs/phase6-jar.txt:171: assets/redlogicslim/textures/items/screwdriver.png
docs/phase6-jar.txt:172: assets/redlogicslim/textures/obj/integration/base.obj
docs/phase6-jar.txt:173: assets/redlogicslim/textures/obj/integration/chip.obj
docs/phase6-jar.txt:174: assets/redlogicslim/textures/obj/integration/leveroff.obj
docs/phase6-jar.txt:175: assets/redlogicslim/textures/obj/integration/leveron.obj
docs/phase6-jar.txt:176: assets/redlogicslim/textures/obj/integration/pointer.obj
docs/phase6-jar.txt:177: io/github/filipeleaalsilva/redlogicslim/Connections$Node.class
docs/phase6-jar.txt:178: io/github/filipeleaalsilva/redlogicslim/Connections$View.class
docs/phase6-jar.txt:179: io/github/filipeleaalsilva/redlogicslim/Connections.class
docs/phase6-jar.txt:180: io/github/filipeleaalsilva/redlogicslim/FaceBlock.class
docs/phase6-jar.txt:181: io/github/filipeleaalsilva/redlogicslim/FaceBounds.class
docs/phase6-jar.txt:182: io/github/filipeleaalsilva/redlogicslim/FaceItem$1.class
docs/phase6-jar.txt:183: io/github/filipeleaalsilva/redlogicslim/FaceItem.class
docs/phase6-jar.txt:184: io/github/filipeleaalsilva/redlogicslim/FacePart.class
docs/phase6-jar.txt:185: io/github/filipeleaalsilva/redlogicslim/FaceRules.class
docs/phase6-jar.txt:186: io/github/filipeleaalsilva/redlogicslim/FaceSnapshot$1.class
docs/phase6-jar.txt:187: io/github/filipeleaalsilva/redlogicslim/FaceSnapshot$Slot.class
docs/phase6-jar.txt:188: io/github/filipeleaalsilva/redlogicslim/FaceSnapshot.class
docs/phase6-jar.txt:189: io/github/filipeleaalsilva/redlogicslim/FaceTile.class
docs/phase6-jar.txt:190: io/github/filipeleaalsilva/redlogicslim/GateAdjustment.class
docs/phase6-jar.txt:191: io/github/filipeleaalsilva/redlogicslim/GateLogic$Settings.class
docs/phase6-jar.txt:192: io/github/filipeleaalsilva/redlogicslim/GateLogic$State.class
docs/phase6-jar.txt:193: io/github/filipeleaalsilva/redlogicslim/GateLogic.class
docs/phase6-jar.txt:194: io/github/filipeleaalsilva/redlogicslim/GateNetwork$Handler.class
docs/phase6-jar.txt:195: io/github/filipeleaalsilva/redlogicslim/GateNetwork$Press.class
docs/phase6-jar.txt:196: io/github/filipeleaalsilva/redlogicslim/GateNetwork.class
docs/phase6-jar.txt:197: io/github/filipeleaalsilva/redlogicslim/PartScheduler$Entry.class
docs/phase6-jar.txt:198: io/github/filipeleaalsilva/redlogicslim/PartScheduler.class
docs/phase6-jar.txt:199: io/github/filipeleaalsilva/redlogicslim/RedLogicSlim.class
docs/phase6-jar.txt:200: io/github/filipeleaalsilva/redlogicslim/Screwdriver.class
docs/phase6-jar.txt:201: io/github/filipeleaalsilva/redlogicslim/SignalCommand$1.class
docs/phase6-jar.txt:202: io/github/filipeleaalsilva/redlogicslim/SignalCommand.class
docs/phase6-jar.txt:203: io/github/filipeleaalsilva/redlogicslim/WireAppearance.class
docs/phase6-jar.txt:204: io/github/filipeleaalsilva/redlogicslim/WireSignal$Graph.class
docs/phase6-jar.txt:205: io/github/filipeleaalsilva/redlogicslim/WireSignal$Mode.class
docs/phase6-jar.txt:206: io/github/filipeleaalsilva/redlogicslim/WireSignal$Work.class
docs/phase6-jar.txt:207: io/github/filipeleaalsilva/redlogicslim/WireSignal.class
docs/phase6-jar.txt:208: io/github/filipeleaalsilva/redlogicslim/WireTicks$DustWatch.class
docs/phase6-jar.txt:209: io/github/filipeleaalsilva/redlogicslim/WireTicks.class
docs/phase6-jar.txt:210: io/github/filipeleaalsilva/redlogicslim/WireWorld.class
docs/phase6-jar.txt:211: io/github/filipeleaalsilva/redlogicslim/client/ClientEvents$1.class
docs/phase6-jar.txt:212: io/github/filipeleaalsilva/redlogicslim/client/ClientEvents.class
docs/phase6-jar.txt:213: io/github/filipeleaalsilva/redlogicslim/client/FaceModel$1.class
docs/phase6-jar.txt:214: io/github/filipeleaalsilva/redlogicslim/client/FaceModel$Box.class
docs/phase6-jar.txt:215: io/github/filipeleaalsilva/redlogicslim/client/FaceModel.class
docs/phase6-jar.txt:216: io/github/filipeleaalsilva/redlogicslim/client/GateGeometry$1.class
docs/phase6-jar.txt:217: io/github/filipeleaalsilva/redlogicslim/client/GateGeometry$Frame.class
docs/phase6-jar.txt:218: io/github/filipeleaalsilva/redlogicslim/client/GateGeometry$Layout.class
docs/phase6-jar.txt:219: io/github/filipeleaalsilva/redlogicslim/client/GateGeometry$Lights.class
docs/phase6-jar.txt:220: io/github/filipeleaalsilva/redlogicslim/client/GateGeometry$Rect.class
docs/phase6-jar.txt:221: io/github/filipeleaalsilva/redlogicslim/client/GateGeometry$Torch.class
docs/phase6-jar.txt:222: io/github/filipeleaalsilva/redlogicslim/client/GateGeometry$Vertex.class
docs/phase6-jar.txt:223: io/github/filipeleaalsilva/redlogicslim/client/GateGeometry.class
docs/phase6-jar.txt:224: io/github/filipeleaalsilva/redlogicslim/client/GateModel$Component.class
docs/phase6-jar.txt:225: io/github/filipeleaalsilva/redlogicslim/client/GateModel$Key.class
docs/phase6-jar.txt:226: io/github/filipeleaalsilva/redlogicslim/client/GateModel.class
docs/phase6-jar.txt:227: io/github/filipeleaalsilva/redlogicslim/client/GateScreen.class
docs/phase6-jar.txt:228: io/github/filipeleaalsilva/redlogicslim/client/PointerRenderer.class
docs/phase6-report.md:3: Versão `redlogicslim-0.6.0-alpha.2.jar`, **421.888 bytes**. SHA-256 `c7cef1f149cd7f165896ce26abb9f81086a000679537d2b738ce1708a180865d`.
docs/phase6a-report.md:7: `WireTicks.flush` mantém contadores cumulativos em memória, disponíveis para operador via `/redlogicslim stats`. A opção de inicialização `-Dredlogicslim.debug=true` habilita o log de rodadas. Desligada, o retorno precede a busca do logger, a montagem dos argumentos e a formatação. No ensaio de integração com a opção ligada, o dedicado escreveu 15 rodadas e o comando confirmou debug=true.
docs/phase6a-report.md:25: - Como em `integration/gatepartseq.scala` (Comparator), State2 é um short NBT lido sem sinal. Do nibble baixo ao alto guarda saída publicada, r1, A e r3. PartScheduler mantém o prazo de dois ticks e usa a amostra mais recente. Mudar só o modo pode manter o bit de previsão anterior até mudar uma entrada. Preservamos essa peculiaridade. O comando `/redlogicslim signal` mostra A, B e analog para a saída publicada. O campo out continua binário.
docs/phase6a-report.md:38: `build/libs/redlogicslim-0.6.0-alpha.1.jar` tem 403.941 bytes, 52 classes major 69 no pacote do mod, dependencies vazio e os dois avisos de licença. Os 58 recursos de integração conferidos coincidem byte a byte com a referência. SHA-256 idêntico no build, cliente e dedicado da última rodada.
docs/tests-phase1.md:5: Use `redlogicslim-0.1.0-alpha.9.jar` no lugar das versões históricas abaixo. No dedicado, confira Fugue e Scalar no log de inicialização.
docs/tests-phase1.md:7: 1. Sobre pedra, monte alavanca, quatro fios e lâmpada em linha. Sem OP, mire no terceiro fio e execute `/redlogicslim signal`. O servidor deve negar o comando.
docs/tests-phase1.md:10: 4. Em `logs/debug.log`, localize as linhas de `redlogicslim` com `elapsedNs`. Divida os tempos por 1.000.000 para obter milissegundos. O campo `solveNs` mede o cálculo e `notifyNs` soma as chamadas externas. As linhas só aparecem quando há uma rodada pendente.
docs/tests-phase1.md:16: Use `redlogicslim-0.1.0-alpha.7.jar` sozinho entre as versões do mod, em mundo de teste do Cleanroom 0.6.13-alpha com Java 25. Em Criativo, pegue o Red Alloy Wire na aba Redstone. Separe as montagens para evitar alimentação cruzada. Aguarde a estabilização de cada circuito e o atraso vanilla das lâmpadas.
docs/tests-phase1.md:32: Em `logs/debug.log` do servidor, procure `[redlogicslim]` e `external=`. Compare a quantidade de slots alterados (`signals`) e destinos externos avisados (`external`) no mesmo tick. O contador exclui o tráfego vanilla disparado pelos próprios receptores.
docs/tests-phase1.md:36: Em um mundo de teste do Cleanroom 0.6.13-alpha com Java 25, use apenas a versão `redlogicslim-0.1.0-alpha.6.jar` do mod. Pegue o fio e a peça de teste na aba Redstone ou use os comandos abaixo.
docs/tests-phase1.md:39: /give @p redlogicslim:red_alloy_wire 64
docs/tests-phase1.md:40: /give @p redlogicslim:placeholder 8
docs/tests-phase1.md:59: Use um mundo descartável do Cleanroom 0.6.13-alpha com Java 25 e o JAR `redlogicslim-0.1.0-alpha.3.jar`. Em Criativo, procure **Peça de teste de face** na aba Redstone ou use `/give @p redlogicslim:placeholder 16`. A peça é uma placa vermelha sem lógica elétrica.
docs/tests-phase1.md:72: /setblock 10 80 10 redlogicslim:container 0 replace {Faces:{down:{Type:0},up:{Type:0},north:{Type:0},south:{Type:0},west:{Type:0},east:{Type:0}}}
docs/tests-phase2.md:3: Use uma cópia de teste do mundo. Instale apenas uma versão de RedLogic Slim, `redlogicslim-0.2.0-alpha.1.jar`, em ambos os lados. Ambiente de referência com Minecraft 1.12.2, Cleanroom 0.6.13-alpha e Java 25. Em Criativo, abra a aba Redstone. Para obter vermelho, azul e liga vermelha por comando, execute
docs/tests-phase2.md:6: /give @p redlogicslim:insulated_wire 64 14
docs/tests-phase2.md:7: /give @p redlogicslim:insulated_wire 64 11
docs/tests-phase2.md:8: /give @p redlogicslim:red_alloy_wire 64
docs/tests-phase2.md:11: Com OP, mire no segmento e use `/redlogicslim signal`. Confira tipo, cor, meta, sinal, nível vanilla e face. Na liga vermelha a cor aparece como `none` e não há meta de lã.
docs/tests-phase3.md:3: Use um mundo de teste, cliente e servidor com o mesmo JAR. Na aba Redstone há cinco portões com ícones 3D distintos. Identifique-os pelo nome ou use `/give @p redlogicslim:gate 1 0` trocando o último número por 0 a 4. Pegue também `redlogicslim:screwdriver`. Use nível de operador 2 para `/redlogicslim signal`.
docs/tests-phase3.md:40: Use `redlogicslim-0.3.0-alpha.2.jar`. A faixa de orientação da 3A foi removida. Para comparar, use outra instância com Project Red 1.12.x e trilhas 3D. Monte os mesmos circuitos no mesmo sentido, com a mesma iluminação, FOV e pacote de recursos. Compare de cima e em ângulo baixo. Verifique a placa, a altura das trilhas, a borda, as posições das tochas e a ausência de tremulação.
docs/tests-phase4.md:3: Use um mundo de teste com o mesmo `redlogicslim-0.4.0-alpha.1.jar` no servidor e cliente. Em criativo, procure os quatro itens na aba Redstone ou use `/give @p redlogicslim:gate 1 9` com meta 9, 10, 12 ou 13. Operadores de nível 2 podem mirar na placa e executar `/redlogicslim signal`. Confira id, face, rotation, shape, in, out, memory ou index, delay e deadline. Prazo −1 significa sem evento pendente.
docs/tests-phase5.md:3: Use `redlogicslim-0.5.0-alpha.3.jar` no cliente e no dedicado, inclusive ao repetir os roteiros históricos abaixo. Procure as metas 11, 17, 18 e 19 na aba Redstone. Confira ícones distintos, item na mão, no chão e após recarregar recursos com F3+T.
docs/tests-phase5.md:5: 1. Monte os quatro no piso, paredes e teto. Gire cada peça quatro vezes. Confira a frente com [a tabela da Fase 3](tests-phase3.md#gate-3b--comparação-visual) e `/redlogicslim signal`. Verifique que os ponteiros ficam sobre a placa, sem atravessar outras faces.
docs/tests-phase5.md:9: 5. Counter. Com máximo 10 confira 0, 5 e 10 por pulsos ou `/redlogicslim set valor 5`. Espere ângulos de 210°, 270° e 330°. Repita espelhado e altere o máximo com valor parcial. A agulha fica imóvel entre eventos.
docs/tests-phase5.md:14: Use o mesmo `redlogicslim-0.5.0-alpha.2.jar` no cliente e no dedicado. O roteiro 5A abaixo permanece como referência histórica. Ao repeti-lo nesta versão, substitua o teste de clique vazio pelos passos seguintes.
docs/tests-phase5.md:20: 5. Salve e reinicie o dedicado. Confira os intervalos, máximo, passos e valor. Compare com `/redlogicslim signal` como operador. O Timer deve retomar o restante e o Sequencer deve acompanhar a hora atual.
docs/tests-phase5.md:21: 6. Em mundo de teste, execute `/gamerule doDaylightCycle false` e `/time set 6050`. Sobre um piso sólido, use `/setblock ~ ~ ~ redlogicslim:container 0 replace {Faces:{down:{Type:3,Gate:18}}}`. Confira `out=8` antes e depois de vários vencimentos. Repita em posições livres com 17 (ciclo iniciado) e 19 (valor zero, saída 4). Restaure o ciclo do dia e confira a fase após o próximo prazo. Se usar WorldEdit, repita com uma estrutura contendo as três peças e confira que não há pulsos duplicados.
docs/tests-phase5.md:25: Use um mundo descartável, com `redlogicslim-0.5.0-alpha.1.jar` no dedicado e no cliente. Faça uma cópia antes de testar em um mundo antigo. Use a aba Redstone ou `/give @p redlogicslim:gate 1 11`, trocando a meta por 17, 18 ou 19. As quatro placas são provisórias, sem GUI nem ponteiro. Coloque pelo item para inicializar as saídas e os prazos.
docs/tests-phase5.md:27: Como operador de nível 2, mire na peça e use `/redlogicslim signal`. Confira id, face, rotation, shape, in, out e deadline (−1 sem evento). `/redlogicslim set max 80` altera o portão mirado. Tente também um campo inválido e repita sem permissão. O estado deve permanecer intacto. Use ticks de jogo, 20 por segundo a 20 TPS. No piso em rotação 0, frente norte vale 1, direita leste 2, traseira sul 4 e esquerda oeste 8. Ligue indicadores independentes por repetidores voltados para fora. Lâmpadas prolongam o pulso visível.
docs/tests-phase5.md:36: 2. Use `/redlogicslim set max 100` durante a contagem. O decorrido deve ser preservado. Teste 4 para uma espera de dois ticks e pulso de dois. A redução exata de dois ticks é ignorada no original, por isso use um valor intermediário se necessário.
docs/tests-phase5.md:41: Deixe o dia correr. Use `/redlogicslim set max 40` e confira 1 → 2 → 4 → 8. Agache com a chave e espere 1 → 8 → 4 → 2. Compare a fase com a parte inteira de `(day % 160) / 40`. Mude o passo para 100 e confira o próximo múltiplo. Com shape 0, logo após começar a fase 1, execute `/time set 200`. Até o prazo antigo a saída pode permanecer em 1. No vencimento ela deve corresponder à hora daquele instante. Repita dormindo à noite com passo 137. Registre day, deadline e out antes e depois.
docs/tests-phase5.md:45: Confirme valor 0, máximo 10, passos 1 e saída traseira 4. Execute em sequência `/redlogicslim set max 9`, `/redlogicslim set incr 3` e `/redlogicslim set decr 2`. Dê três subidas à direita, soltando entre elas. Espere valores 3, 6 e 9, com saída frontal 1 após dois ticks no máximo. Manter alto não repete. A esquerda reduz para 7, depois até zero, sem ultrapassar. Em valores intermediários ambas as saídas ficam apagadas. Em 9, duas subidas simultâneas devem dar 7. Inverta os lados com a chave agachado. Teste também `/redlogicslim set valor 9` e confira a saída após dois ticks.
docs/tests-phase6.md:3: Use o mesmo `redlogicslim-0.6.0-alpha.2.jar` no dedicado e no cliente. Crie um mundo descartável e use `/give @p redlogicslim:gate 1 26` ou a aba Redstone. Como operador, mire e use `/redlogicslim signal` para consultar orientação, modo, A, B, saída e prazo. Na rotação 0 no piso a frente aponta para norte e a traseira para sul.
docs/tests-phase6.md:13: 9. Compare `/redlogicslim stats` antes e depois de um circuito. Por padrão não devem aparecer linhas de rodada em debug.log. Reinicie com `-Dredlogicslim.debug=true` para conferir a emissão opcional.
docs/tests-phase6.md:17: Resultados no dedicado com a placa no piso. Coloque a fonte na célula ao lado, na altura da placa, e mantenha o outro lado livre. Leia B com `/redlogicslim signal`. Uma fonte desligada fornece zero.
src/main/resources/version.properties:1: redlogicslim.version=${version}
~~~

## Loggers

~~~text
src/main/java/io/github/filipeleaalsilva/redlogicslim/WireTicks.java:129:             LogManager.getLogger(RedLogicSlim.ID).warn(
~~~

## Modelos e blockstates

~~~text
src/main/resources/assets/redlogicslim/models/item/anode.json:1: {"parent":"minecraft:item/generated","textures":{"layer0":"redlogicslim:items/anode"}}
src/main/resources/assets/redlogicslim/models/item/cathode.json:1: {"parent":"minecraft:item/generated","textures":{"layer0":"redlogicslim:items/cathode"}}
src/main/resources/assets/redlogicslim/models/item/conductive_plate.json:1: {"parent":"minecraft:item/generated","textures":{"layer0":"redlogicslim:items/conductive_plate"}}
src/main/resources/assets/redlogicslim/models/item/plate.json:1: {"parent":"minecraft:item/generated","textures":{"layer0":"redlogicslim:items/plate"}}
src/main/resources/assets/redlogicslim/models/item/pointer.json:1: {"parent":"minecraft:item/generated","textures":{"layer0":"redlogicslim:items/pointer"}}
src/main/resources/assets/redlogicslim/models/item/red_alloy_wire.json:1: {"parent":"minecraft:block/cube_all","textures":{"all":"redlogicslim:blocks/redalloy"}}
src/main/resources/assets/redlogicslim/models/item/red_ingot.json:1: {"parent":"minecraft:item/generated","textures":{"layer0":"redlogicslim:items/red_ingot"}}
src/main/resources/assets/redlogicslim/models/item/red_iron_compound.json:1: {"parent":"minecraft:item/generated","textures":{"layer0":"redlogicslim:items/red_iron_compound"}}
src/main/resources/assets/redlogicslim/models/item/screwdriver.json:1: {"parent":"minecraft:item/generated","textures":{"layer0":"redlogicslim:items/screwdriver"}}
~~~

## Pacote Java

~~~text
src/main/java/io/github/filipeleaalsilva/redlogicslim/Connections.java:1: package io.github.filipeleaalsilva.redlogicslim;
src/main/java/io/github/filipeleaalsilva/redlogicslim/Connections.java:10: import static io.github.filipeleaalsilva.redlogicslim.FacePart.*;
src/main/java/io/github/filipeleaalsilva/redlogicslim/FaceBlock.java:1: package io.github.filipeleaalsilva.redlogicslim;
src/main/java/io/github/filipeleaalsilva/redlogicslim/FaceBlock.java:3: import io.github.filipeleaalsilva.redlogicslim.client.ClientEvents;
src/main/java/io/github/filipeleaalsilva/redlogicslim/FaceBounds.java:1: package io.github.filipeleaalsilva.redlogicslim;
src/main/java/io/github/filipeleaalsilva/redlogicslim/FaceItem.java:1: package io.github.filipeleaalsilva.redlogicslim;
src/main/java/io/github/filipeleaalsilva/redlogicslim/FacePart.java:1: package io.github.filipeleaalsilva.redlogicslim;
src/main/java/io/github/filipeleaalsilva/redlogicslim/FaceRules.java:1: package io.github.filipeleaalsilva.redlogicslim;
src/main/java/io/github/filipeleaalsilva/redlogicslim/FaceSnapshot.java:1: package io.github.filipeleaalsilva.redlogicslim;
src/main/java/io/github/filipeleaalsilva/redlogicslim/FaceTile.java:1: package io.github.filipeleaalsilva.redlogicslim;
src/main/java/io/github/filipeleaalsilva/redlogicslim/GateAdjustment.java:1: package io.github.filipeleaalsilva.redlogicslim;
src/main/java/io/github/filipeleaalsilva/redlogicslim/GateLogic.java:1: package io.github.filipeleaalsilva.redlogicslim;
src/main/java/io/github/filipeleaalsilva/redlogicslim/GateNetwork.java:1: package io.github.filipeleaalsilva.redlogicslim;
src/main/java/io/github/filipeleaalsilva/redlogicslim/PartScheduler.java:1: package io.github.filipeleaalsilva.redlogicslim;
src/main/java/io/github/filipeleaalsilva/redlogicslim/PartScheduler.java:3: import io.github.filipeleaalsilva.redlogicslim.Connections.Node;
src/main/java/io/github/filipeleaalsilva/redlogicslim/RedLogicSlim.java:1: package io.github.filipeleaalsilva.redlogicslim;
src/main/java/io/github/filipeleaalsilva/redlogicslim/Screwdriver.java:1: package io.github.filipeleaalsilva.redlogicslim;
src/main/java/io/github/filipeleaalsilva/redlogicslim/SignalCommand.java:1: package io.github.filipeleaalsilva.redlogicslim;
src/main/java/io/github/filipeleaalsilva/redlogicslim/WireAppearance.java:1: package io.github.filipeleaalsilva.redlogicslim;
src/main/java/io/github/filipeleaalsilva/redlogicslim/WireSignal.java:1: package io.github.filipeleaalsilva.redlogicslim;
src/main/java/io/github/filipeleaalsilva/redlogicslim/WireTicks.java:1: package io.github.filipeleaalsilva.redlogicslim;
src/main/java/io/github/filipeleaalsilva/redlogicslim/WireTicks.java:4: import io.github.filipeleaalsilva.redlogicslim.Connections.Node;
src/main/java/io/github/filipeleaalsilva/redlogicslim/WireTicks.java:5: import io.github.filipeleaalsilva.redlogicslim.WireSignal.Mode;
src/main/java/io/github/filipeleaalsilva/redlogicslim/WireWorld.java:1: package io.github.filipeleaalsilva.redlogicslim;
src/main/java/io/github/filipeleaalsilva/redlogicslim/WireWorld.java:8: import io.github.filipeleaalsilva.redlogicslim.Connections.Node;
src/main/java/io/github/filipeleaalsilva/redlogicslim/client/ClientEvents.java:1: package io.github.filipeleaalsilva.redlogicslim.client;
src/main/java/io/github/filipeleaalsilva/redlogicslim/client/ClientEvents.java:3: import io.github.filipeleaalsilva.redlogicslim.FacePart;
src/main/java/io/github/filipeleaalsilva/redlogicslim/client/ClientEvents.java:4: import io.github.filipeleaalsilva.redlogicslim.FaceSnapshot;
src/main/java/io/github/filipeleaalsilva/redlogicslim/client/ClientEvents.java:9: import io.github.filipeleaalsilva.redlogicslim.FaceTile;
src/main/java/io/github/filipeleaalsilva/redlogicslim/client/ClientEvents.java:10: import io.github.filipeleaalsilva.redlogicslim.RedLogicSlim;
src/main/java/io/github/filipeleaalsilva/redlogicslim/client/ClientEvents.java:11: import io.github.filipeleaalsilva.redlogicslim.WireAppearance;
src/main/java/io/github/filipeleaalsilva/redlogicslim/client/ClientEvents.java:16: import io.github.filipeleaalsilva.redlogicslim.GateLogic;
src/main/java/io/github/filipeleaalsilva/redlogicslim/client/FaceModel.java:1: package io.github.filipeleaalsilva.redlogicslim.client;
src/main/java/io/github/filipeleaalsilva/redlogicslim/client/FaceModel.java:3: import io.github.filipeleaalsilva.redlogicslim.Connections;
src/main/java/io/github/filipeleaalsilva/redlogicslim/client/FaceModel.java:4: import io.github.filipeleaalsilva.redlogicslim.FacePart;
src/main/java/io/github/filipeleaalsilva/redlogicslim/client/FaceModel.java:5: import io.github.filipeleaalsilva.redlogicslim.FaceRules;
src/main/java/io/github/filipeleaalsilva/redlogicslim/client/FaceModel.java:6: import io.github.filipeleaalsilva.redlogicslim.GateLogic;
src/main/java/io/github/filipeleaalsilva/redlogicslim/client/FaceModel.java:7: import io.github.filipeleaalsilva.redlogicslim.FaceSnapshot;
src/main/java/io/github/filipeleaalsilva/redlogicslim/client/FaceModel.java:8: import io.github.filipeleaalsilva.redlogicslim.WireAppearance;
src/main/java/io/github/filipeleaalsilva/redlogicslim/client/GateGeometry.java:1: package io.github.filipeleaalsilva.redlogicslim.client;
src/main/java/io/github/filipeleaalsilva/redlogicslim/client/GateGeometry.java:3: import io.github.filipeleaalsilva.redlogicslim.GateLogic;
src/main/java/io/github/filipeleaalsilva/redlogicslim/client/GateGeometry.java:4: import io.github.filipeleaalsilva.redlogicslim.FacePart;
src/main/java/io/github/filipeleaalsilva/redlogicslim/client/GateModel.java:1: package io.github.filipeleaalsilva.redlogicslim.client;
src/main/java/io/github/filipeleaalsilva/redlogicslim/client/GateModel.java:3: import io.github.filipeleaalsilva.redlogicslim.GateLogic;
src/main/java/io/github/filipeleaalsilva/redlogicslim/client/GateModel.java:4: import io.github.filipeleaalsilva.redlogicslim.RedLogicSlim;
src/main/java/io/github/filipeleaalsilva/redlogicslim/client/GateModel.java:23: import static io.github.filipeleaalsilva.redlogicslim.client.GateGeometry.*;
src/main/java/io/github/filipeleaalsilva/redlogicslim/client/GateScreen.java:1: package io.github.filipeleaalsilva.redlogicslim.client;
src/main/java/io/github/filipeleaalsilva/redlogicslim/client/GateScreen.java:3: import io.github.filipeleaalsilva.redlogicslim.*;
src/main/java/io/github/filipeleaalsilva/redlogicslim/client/PointerRenderer.java:1: package io.github.filipeleaalsilva.redlogicslim.client;
src/main/java/io/github/filipeleaalsilva/redlogicslim/client/PointerRenderer.java:3: import io.github.filipeleaalsilva.redlogicslim.FaceTile;
src/main/java/io/github/filipeleaalsilva/redlogicslim/client/PointerRenderer.java:4: import io.github.filipeleaalsilva.redlogicslim.GateLogic;
src/main/java/io/github/filipeleaalsilva/redlogicslim/client/PointerRenderer.java:11: import static io.github.filipeleaalsilva.redlogicslim.client.GateGeometry.*;
src/test/java/io/github/filipeleaalsilva/redlogicslim/ClockLogicTest.java:1: package io.github.filipeleaalsilva.redlogicslim;
src/test/java/io/github/filipeleaalsilva/redlogicslim/ClockLogicTest.java:4: import static io.github.filipeleaalsilva.redlogicslim.GateLogic.*;
src/test/java/io/github/filipeleaalsilva/redlogicslim/ClockScheduleTest.java:1: package io.github.filipeleaalsilva.redlogicslim;
src/test/java/io/github/filipeleaalsilva/redlogicslim/ClockScheduleTest.java:8: import static io.github.filipeleaalsilva.redlogicslim.GateLogic.*;
src/test/java/io/github/filipeleaalsilva/redlogicslim/ClockScheduleTest.java:9: import static io.github.filipeleaalsilva.redlogicslim.ClockLogicTest.*;
src/test/java/io/github/filipeleaalsilva/redlogicslim/ComparatorTest.java:1: package io.github.filipeleaalsilva.redlogicslim;
src/test/java/io/github/filipeleaalsilva/redlogicslim/ComparatorTest.java:6: import static io.github.filipeleaalsilva.redlogicslim.GateLogic.*;
src/test/java/io/github/filipeleaalsilva/redlogicslim/ConnectionsTest.java:1: package io.github.filipeleaalsilva.redlogicslim;
src/test/java/io/github/filipeleaalsilva/redlogicslim/ConnectionsTest.java:13: import static io.github.filipeleaalsilva.redlogicslim.Connections.*;
src/test/java/io/github/filipeleaalsilva/redlogicslim/FaceRulesTest.java:1: package io.github.filipeleaalsilva.redlogicslim;
src/test/java/io/github/filipeleaalsilva/redlogicslim/GateAdjustmentTest.java:1: package io.github.filipeleaalsilva.redlogicslim;
src/test/java/io/github/filipeleaalsilva/redlogicslim/GateContactsTest.java:1: package io.github.filipeleaalsilva.redlogicslim;
src/test/java/io/github/filipeleaalsilva/redlogicslim/GateContactsTest.java:8: import static io.github.filipeleaalsilva.redlogicslim.Connections.*;
src/test/java/io/github/filipeleaalsilva/redlogicslim/GateContactsTest.java:9: import static io.github.filipeleaalsilva.redlogicslim.FacePart.*;
src/test/java/io/github/filipeleaalsilva/redlogicslim/GateLogicTest.java:1: package io.github.filipeleaalsilva.redlogicslim;
src/test/java/io/github/filipeleaalsilva/redlogicslim/GateLogicTest.java:5: import static io.github.filipeleaalsilva.redlogicslim.GateLogic.*;
src/test/java/io/github/filipeleaalsilva/redlogicslim/ImmediateTest.java:1: package io.github.filipeleaalsilva.redlogicslim;
src/test/java/io/github/filipeleaalsilva/redlogicslim/InsulatedTest.java:1: package io.github.filipeleaalsilva.redlogicslim;
src/test/java/io/github/filipeleaalsilva/redlogicslim/InsulatedTest.java:7: import static io.github.filipeleaalsilva.redlogicslim.Connections.*;
src/test/java/io/github/filipeleaalsilva/redlogicslim/InsulatedTest.java:9: import static io.github.filipeleaalsilva.redlogicslim.FacePart.*;
src/test/java/io/github/filipeleaalsilva/redlogicslim/PartSchedulerTest.java:1: package io.github.filipeleaalsilva.redlogicslim;
src/test/java/io/github/filipeleaalsilva/redlogicslim/PartSchedulerTest.java:3: import io.github.filipeleaalsilva.redlogicslim.Connections.Node;
src/test/java/io/github/filipeleaalsilva/redlogicslim/TimedGateTest.java:1: package io.github.filipeleaalsilva.redlogicslim;
src/test/java/io/github/filipeleaalsilva/redlogicslim/TimedGateTest.java:4: import static io.github.filipeleaalsilva.redlogicslim.GateLogic.*;
src/test/java/io/github/filipeleaalsilva/redlogicslim/WireAppearanceTest.java:1: package io.github.filipeleaalsilva.redlogicslim;
src/test/java/io/github/filipeleaalsilva/redlogicslim/WireSignalTest.java:1: package io.github.filipeleaalsilva.redlogicslim;
src/test/java/io/github/filipeleaalsilva/redlogicslim/WireSignalTest.java:6: import static io.github.filipeleaalsilva.redlogicslim.WireSignal.Mode.*;
src/test/java/io/github/filipeleaalsilva/redlogicslim/client/GateGeometryTest.java:1: package io.github.filipeleaalsilva.redlogicslim.client;
src/test/java/io/github/filipeleaalsilva/redlogicslim/client/GateGeometryTest.java:3: import io.github.filipeleaalsilva.redlogicslim.FaceRules;
src/test/java/io/github/filipeleaalsilva/redlogicslim/client/GateGeometryTest.java:4: import io.github.filipeleaalsilva.redlogicslim.FacePart;
src/test/java/io/github/filipeleaalsilva/redlogicslim/client/GateGeometryTest.java:5: import io.github.filipeleaalsilva.redlogicslim.GateLogic;
src/test/java/io/github/filipeleaalsilva/redlogicslim/client/GateGeometryTest.java:13: import static io.github.filipeleaalsilva.redlogicslim.client.GateGeometry.*;
src/test/java/io/github/filipeleaalsilva/redlogicslim/client/GateGeometryTest.java:14: import static io.github.filipeleaalsilva.redlogicslim.GateLogic.*;
~~~

## Pacote Java / nomes de arquivo

~~~text
src/main/java/io/github/filipeleaalsilva/redlogicslim/Connections.java [caminho]
src/main/java/io/github/filipeleaalsilva/redlogicslim/FaceBlock.java [caminho]
src/main/java/io/github/filipeleaalsilva/redlogicslim/FaceBounds.java [caminho]
src/main/java/io/github/filipeleaalsilva/redlogicslim/FaceItem.java [caminho]
src/main/java/io/github/filipeleaalsilva/redlogicslim/FacePart.java [caminho]
src/main/java/io/github/filipeleaalsilva/redlogicslim/FaceRules.java [caminho]
src/main/java/io/github/filipeleaalsilva/redlogicslim/FaceSnapshot.java [caminho]
src/main/java/io/github/filipeleaalsilva/redlogicslim/FaceTile.java [caminho]
src/main/java/io/github/filipeleaalsilva/redlogicslim/GateAdjustment.java [caminho]
src/main/java/io/github/filipeleaalsilva/redlogicslim/GateLogic.java [caminho]
src/main/java/io/github/filipeleaalsilva/redlogicslim/GateNetwork.java [caminho]
src/main/java/io/github/filipeleaalsilva/redlogicslim/PartScheduler.java [caminho]
src/main/java/io/github/filipeleaalsilva/redlogicslim/RedLogicSlim.java [caminho]
src/main/java/io/github/filipeleaalsilva/redlogicslim/Screwdriver.java [caminho]
src/main/java/io/github/filipeleaalsilva/redlogicslim/SignalCommand.java [caminho]
src/main/java/io/github/filipeleaalsilva/redlogicslim/WireAppearance.java [caminho]
src/main/java/io/github/filipeleaalsilva/redlogicslim/WireSignal.java [caminho]
src/main/java/io/github/filipeleaalsilva/redlogicslim/WireTicks.java [caminho]
src/main/java/io/github/filipeleaalsilva/redlogicslim/WireWorld.java [caminho]
src/main/java/io/github/filipeleaalsilva/redlogicslim/client/ClientEvents.java [caminho]
src/main/java/io/github/filipeleaalsilva/redlogicslim/client/FaceModel.java [caminho]
src/main/java/io/github/filipeleaalsilva/redlogicslim/client/GateGeometry.java [caminho]
src/main/java/io/github/filipeleaalsilva/redlogicslim/client/GateModel.java [caminho]
src/main/java/io/github/filipeleaalsilva/redlogicslim/client/GateScreen.java [caminho]
src/main/java/io/github/filipeleaalsilva/redlogicslim/client/PointerRenderer.java [caminho]
src/test/java/io/github/filipeleaalsilva/redlogicslim/ClockLogicTest.java [caminho]
src/test/java/io/github/filipeleaalsilva/redlogicslim/ClockScheduleTest.java [caminho]
src/test/java/io/github/filipeleaalsilva/redlogicslim/ComparatorTest.java [caminho]
src/test/java/io/github/filipeleaalsilva/redlogicslim/ConnectionsTest.java [caminho]
src/test/java/io/github/filipeleaalsilva/redlogicslim/FaceRulesTest.java [caminho]
src/test/java/io/github/filipeleaalsilva/redlogicslim/GateAdjustmentTest.java [caminho]
src/test/java/io/github/filipeleaalsilva/redlogicslim/GateContactsTest.java [caminho]
src/test/java/io/github/filipeleaalsilva/redlogicslim/GateLogicTest.java [caminho]
src/test/java/io/github/filipeleaalsilva/redlogicslim/ImmediateTest.java [caminho]
src/test/java/io/github/filipeleaalsilva/redlogicslim/InsulatedTest.java [caminho]
src/test/java/io/github/filipeleaalsilva/redlogicslim/PartSchedulerTest.java [caminho]
src/test/java/io/github/filipeleaalsilva/redlogicslim/TimedGateTest.java [caminho]
src/test/java/io/github/filipeleaalsilva/redlogicslim/WireAppearanceTest.java [caminho]
src/test/java/io/github/filipeleaalsilva/redlogicslim/WireSignalTest.java [caminho]
src/test/java/io/github/filipeleaalsilva/redlogicslim/client/GateGeometryTest.java [caminho]
~~~

## Pasta de assets / nomes de arquivo

~~~text
src/main/resources/assets/redlogicslim/blockstates/container.json [caminho]
src/main/resources/assets/redlogicslim/lang/en_us.lang [caminho]
src/main/resources/assets/redlogicslim/lang/pt_br.lang [caminho]
src/main/resources/assets/redlogicslim/models/item/anode.json [caminho]
src/main/resources/assets/redlogicslim/models/item/cathode.json [caminho]
src/main/resources/assets/redlogicslim/models/item/conductive_plate.json [caminho]
src/main/resources/assets/redlogicslim/models/item/placeholder.json [caminho]
src/main/resources/assets/redlogicslim/models/item/plate.json [caminho]
src/main/resources/assets/redlogicslim/models/item/pointer.json [caminho]
src/main/resources/assets/redlogicslim/models/item/red_alloy_wire.json [caminho]
src/main/resources/assets/redlogicslim/models/item/red_ingot.json [caminho]
src/main/resources/assets/redlogicslim/models/item/red_iron_compound.json [caminho]
src/main/resources/assets/redlogicslim/models/item/screwdriver.json [caminho]
src/main/resources/assets/redlogicslim/recipes/anode.json [caminho]
src/main/resources/assets/redlogicslim/recipes/cathode.json [caminho]
src/main/resources/assets/redlogicslim/recipes/conductive_plate.json [caminho]
src/main/resources/assets/redlogicslim/recipes/gate_and.json [caminho]
src/main/resources/assets/redlogicslim/recipes/gate_comparator.json [caminho]
src/main/resources/assets/redlogicslim/recipes/gate_counter.json [caminho]
src/main/resources/assets/redlogicslim/recipes/gate_nand.json [caminho]
src/main/resources/assets/redlogicslim/recipes/gate_nor.json [caminho]
src/main/resources/assets/redlogicslim/recipes/gate_not.json [caminho]
src/main/resources/assets/redlogicslim/recipes/gate_or.json [caminho]
src/main/resources/assets/redlogicslim/recipes/gate_pulse.json [caminho]
src/main/resources/assets/redlogicslim/recipes/gate_randomizer.json [caminho]
src/main/resources/assets/redlogicslim/recipes/gate_repeater.json [caminho]
src/main/resources/assets/redlogicslim/recipes/gate_rs_latch.json [caminho]
src/main/resources/assets/redlogicslim/recipes/gate_sequencer.json [caminho]
src/main/resources/assets/redlogicslim/recipes/gate_timer.json [caminho]
src/main/resources/assets/redlogicslim/recipes/gate_toggle_latch.json [caminho]
src/main/resources/assets/redlogicslim/recipes/insulated_black.json [caminho]
src/main/resources/assets/redlogicslim/recipes/insulated_black_recolor.json [caminho]
src/main/resources/assets/redlogicslim/recipes/insulated_blue.json [caminho]
src/main/resources/assets/redlogicslim/recipes/insulated_blue_recolor.json [caminho]
src/main/resources/assets/redlogicslim/recipes/insulated_brown.json [caminho]
src/main/resources/assets/redlogicslim/recipes/insulated_brown_recolor.json [caminho]
src/main/resources/assets/redlogicslim/recipes/insulated_cyan.json [caminho]
src/main/resources/assets/redlogicslim/recipes/insulated_cyan_recolor.json [caminho]
src/main/resources/assets/redlogicslim/recipes/insulated_gray.json [caminho]
src/main/resources/assets/redlogicslim/recipes/insulated_gray_recolor.json [caminho]
src/main/resources/assets/redlogicslim/recipes/insulated_green.json [caminho]
src/main/resources/assets/redlogicslim/recipes/insulated_green_recolor.json [caminho]
src/main/resources/assets/redlogicslim/recipes/insulated_light_blue.json [caminho]
src/main/resources/assets/redlogicslim/recipes/insulated_light_blue_recolor.json [caminho]
src/main/resources/assets/redlogicslim/recipes/insulated_light_gray.json [caminho]
src/main/resources/assets/redlogicslim/recipes/insulated_light_gray_recolor.json [caminho]
src/main/resources/assets/redlogicslim/recipes/insulated_lime.json [caminho]
src/main/resources/assets/redlogicslim/recipes/insulated_lime_recolor.json [caminho]
src/main/resources/assets/redlogicslim/recipes/insulated_magenta.json [caminho]
src/main/resources/assets/redlogicslim/recipes/insulated_magenta_recolor.json [caminho]
src/main/resources/assets/redlogicslim/recipes/insulated_orange.json [caminho]
src/main/resources/assets/redlogicslim/recipes/insulated_orange_recolor.json [caminho]
src/main/resources/assets/redlogicslim/recipes/insulated_pink.json [caminho]
src/main/resources/assets/redlogicslim/recipes/insulated_pink_recolor.json [caminho]
src/main/resources/assets/redlogicslim/recipes/insulated_purple.json [caminho]
src/main/resources/assets/redlogicslim/recipes/insulated_purple_recolor.json [caminho]
src/main/resources/assets/redlogicslim/recipes/insulated_red.json [caminho]
src/main/resources/assets/redlogicslim/recipes/insulated_red_recolor.json [caminho]
src/main/resources/assets/redlogicslim/recipes/insulated_white.json [caminho]
src/main/resources/assets/redlogicslim/recipes/insulated_white_recolor.json [caminho]
src/main/resources/assets/redlogicslim/recipes/insulated_yellow.json [caminho]
src/main/resources/assets/redlogicslim/recipes/insulated_yellow_recolor.json [caminho]
src/main/resources/assets/redlogicslim/recipes/pointer.json [caminho]
src/main/resources/assets/redlogicslim/recipes/red_alloy_wire.json [caminho]
src/main/resources/assets/redlogicslim/recipes/red_iron_compound.json [caminho]
src/main/resources/assets/redlogicslim/recipes/screwdriver.json [caminho]
src/main/resources/assets/redlogicslim/textures/blocks/insulated/blackoff.png [caminho]
src/main/resources/assets/redlogicslim/textures/blocks/insulated/blackon.png [caminho]
src/main/resources/assets/redlogicslim/textures/blocks/insulated/blueoff.png [caminho]
src/main/resources/assets/redlogicslim/textures/blocks/insulated/blueon.png [caminho]
src/main/resources/assets/redlogicslim/textures/blocks/insulated/brownoff.png [caminho]
src/main/resources/assets/redlogicslim/textures/blocks/insulated/brownon.png [caminho]
src/main/resources/assets/redlogicslim/textures/blocks/insulated/cyanoff.png [caminho]
src/main/resources/assets/redlogicslim/textures/blocks/insulated/cyanon.png [caminho]
src/main/resources/assets/redlogicslim/textures/blocks/insulated/grayoff.png [caminho]
src/main/resources/assets/redlogicslim/textures/blocks/insulated/grayon.png [caminho]
src/main/resources/assets/redlogicslim/textures/blocks/insulated/greenoff.png [caminho]
src/main/resources/assets/redlogicslim/textures/blocks/insulated/greenon.png [caminho]
src/main/resources/assets/redlogicslim/textures/blocks/insulated/light_blueoff.png [caminho]
src/main/resources/assets/redlogicslim/textures/blocks/insulated/light_blueon.png [caminho]
src/main/resources/assets/redlogicslim/textures/blocks/insulated/light_grayoff.png [caminho]
src/main/resources/assets/redlogicslim/textures/blocks/insulated/light_grayon.png [caminho]
src/main/resources/assets/redlogicslim/textures/blocks/insulated/limeoff.png [caminho]
src/main/resources/assets/redlogicslim/textures/blocks/insulated/limeon.png [caminho]
src/main/resources/assets/redlogicslim/textures/blocks/insulated/magentaoff.png [caminho]
src/main/resources/assets/redlogicslim/textures/blocks/insulated/magentaon.png [caminho]
src/main/resources/assets/redlogicslim/textures/blocks/insulated/orangeoff.png [caminho]
src/main/resources/assets/redlogicslim/textures/blocks/insulated/orangeon.png [caminho]
src/main/resources/assets/redlogicslim/textures/blocks/insulated/pinkoff.png [caminho]
src/main/resources/assets/redlogicslim/textures/blocks/insulated/pinkon.png [caminho]
src/main/resources/assets/redlogicslim/textures/blocks/insulated/purpleoff.png [caminho]
src/main/resources/assets/redlogicslim/textures/blocks/insulated/purpleon.png [caminho]
src/main/resources/assets/redlogicslim/textures/blocks/insulated/redoff.png [caminho]
src/main/resources/assets/redlogicslim/textures/blocks/insulated/redon.png [caminho]
src/main/resources/assets/redlogicslim/textures/blocks/insulated/whiteoff.png [caminho]
src/main/resources/assets/redlogicslim/textures/blocks/insulated/whiteon.png [caminho]
src/main/resources/assets/redlogicslim/textures/blocks/insulated/yellowoff.png [caminho]
src/main/resources/assets/redlogicslim/textures/blocks/insulated/yellowon.png [caminho]
src/main/resources/assets/redlogicslim/textures/blocks/integration/base.png [caminho]
src/main/resources/assets/redlogicslim/textures/blocks/integration/lever.png [caminho]
src/main/resources/assets/redlogicslim/textures/blocks/integration/minuschipoff.png [caminho]
src/main/resources/assets/redlogicslim/textures/blocks/integration/minuschipon.png [caminho]
src/main/resources/assets/redlogicslim/textures/blocks/integration/pluschipoff.png [caminho]
src/main/resources/assets/redlogicslim/textures/blocks/integration/pluschipon.png [caminho]
src/main/resources/assets/redlogicslim/textures/blocks/integration/pointer.png [caminho]
src/main/resources/assets/redlogicslim/textures/blocks/integration/surface/and-0.png [caminho]
src/main/resources/assets/redlogicslim/textures/blocks/integration/surface/and-1.png [caminho]
src/main/resources/assets/redlogicslim/textures/blocks/integration/surface/and-2.png [caminho]
src/main/resources/assets/redlogicslim/textures/blocks/integration/surface/and-3.png [caminho]
src/main/resources/assets/redlogicslim/textures/blocks/integration/surface/bordermatte.png [caminho]
src/main/resources/assets/redlogicslim/textures/blocks/integration/surface/comparator-0.png [caminho]
src/main/resources/assets/redlogicslim/textures/blocks/integration/surface/comparator-1.png [caminho]
src/main/resources/assets/redlogicslim/textures/blocks/integration/surface/comparator-2.png [caminho]
src/main/resources/assets/redlogicslim/textures/blocks/integration/surface/comparator-3.png [caminho]
src/main/resources/assets/redlogicslim/textures/blocks/integration/surface/count-0.png [caminho]
src/main/resources/assets/redlogicslim/textures/blocks/integration/surface/count-1.png [caminho]
src/main/resources/assets/redlogicslim/textures/blocks/integration/surface/nand-0.png [caminho]
src/main/resources/assets/redlogicslim/textures/blocks/integration/surface/nand-1.png [caminho]
src/main/resources/assets/redlogicslim/textures/blocks/integration/surface/nand-2.png [caminho]
src/main/resources/assets/redlogicslim/textures/blocks/integration/surface/nand-3.png [caminho]
src/main/resources/assets/redlogicslim/textures/blocks/integration/surface/nor-0.png [caminho]
src/main/resources/assets/redlogicslim/textures/blocks/integration/surface/nor-1.png [caminho]
src/main/resources/assets/redlogicslim/textures/blocks/integration/surface/nor-2.png [caminho]
src/main/resources/assets/redlogicslim/textures/blocks/integration/surface/nor-3.png [caminho]
src/main/resources/assets/redlogicslim/textures/blocks/integration/surface/not-0.png [caminho]
src/main/resources/assets/redlogicslim/textures/blocks/integration/surface/not-1.png [caminho]
src/main/resources/assets/redlogicslim/textures/blocks/integration/surface/not-2.png [caminho]
src/main/resources/assets/redlogicslim/textures/blocks/integration/surface/not-3.png [caminho]
src/main/resources/assets/redlogicslim/textures/blocks/integration/surface/or-0.png [caminho]
src/main/resources/assets/redlogicslim/textures/blocks/integration/surface/or-1.png [caminho]
src/main/resources/assets/redlogicslim/textures/blocks/integration/surface/or-2.png [caminho]
src/main/resources/assets/redlogicslim/textures/blocks/integration/surface/or-3.png [caminho]
src/main/resources/assets/redlogicslim/textures/blocks/integration/surface/pulse-0.png [caminho]
src/main/resources/assets/redlogicslim/textures/blocks/integration/surface/pulse-1.png [caminho]
src/main/resources/assets/redlogicslim/textures/blocks/integration/surface/pulse-2.png [caminho]
src/main/resources/assets/redlogicslim/textures/blocks/integration/surface/rand-0.png [caminho]
src/main/resources/assets/redlogicslim/textures/blocks/integration/surface/rand-1.png [caminho]
src/main/resources/assets/redlogicslim/textures/blocks/integration/surface/rand-2.png [caminho]
src/main/resources/assets/redlogicslim/textures/blocks/integration/surface/rand-3.png [caminho]
src/main/resources/assets/redlogicslim/textures/blocks/integration/surface/rand-4.png [caminho]
src/main/resources/assets/redlogicslim/textures/blocks/integration/surface/rand-5.png [caminho]
src/main/resources/assets/redlogicslim/textures/blocks/integration/surface/rand-6.png [caminho]
src/main/resources/assets/redlogicslim/textures/blocks/integration/surface/repeater-0.png [caminho]
src/main/resources/assets/redlogicslim/textures/blocks/integration/surface/repeater-1.png [caminho]
src/main/resources/assets/redlogicslim/textures/blocks/integration/surface/rslatch-0.png [caminho]
src/main/resources/assets/redlogicslim/textures/blocks/integration/surface/rslatch-1.png [caminho]
src/main/resources/assets/redlogicslim/textures/blocks/integration/surface/rslatch2-0.png [caminho]
src/main/resources/assets/redlogicslim/textures/blocks/integration/surface/rslatch2-1.png [caminho]
src/main/resources/assets/redlogicslim/textures/blocks/integration/surface/rslatch2-2.png [caminho]
src/main/resources/assets/redlogicslim/textures/blocks/integration/surface/rslatch2-3.png [caminho]
src/main/resources/assets/redlogicslim/textures/blocks/integration/surface/time-0.png [caminho]
src/main/resources/assets/redlogicslim/textures/blocks/integration/surface/time-1.png [caminho]
src/main/resources/assets/redlogicslim/textures/blocks/integration/surface/time-2.png [caminho]
src/main/resources/assets/redlogicslim/textures/blocks/integration/surface/toglatch-0.png [caminho]
src/main/resources/assets/redlogicslim/textures/blocks/integration/surface/toglatch-1.png [caminho]
src/main/resources/assets/redlogicslim/textures/blocks/integration/surface/wirematte-off.png [caminho]
src/main/resources/assets/redlogicslim/textures/blocks/integration/surface/wirematte-on.png [caminho]
src/main/resources/assets/redlogicslim/textures/blocks/integration/yellowchipoff.png [caminho]
src/main/resources/assets/redlogicslim/textures/blocks/integration/yellowchipon.png [caminho]
src/main/resources/assets/redlogicslim/textures/blocks/redalloy.png [caminho]
src/main/resources/assets/redlogicslim/textures/items/anode.png [caminho]
src/main/resources/assets/redlogicslim/textures/items/cathode.png [caminho]
src/main/resources/assets/redlogicslim/textures/items/conductive_plate.png [caminho]
src/main/resources/assets/redlogicslim/textures/items/plate.png [caminho]
src/main/resources/assets/redlogicslim/textures/items/pointer.png [caminho]
src/main/resources/assets/redlogicslim/textures/items/red_ingot.png [caminho]
src/main/resources/assets/redlogicslim/textures/items/red_iron_compound.png [caminho]
src/main/resources/assets/redlogicslim/textures/items/screwdriver.png [caminho]
src/main/resources/assets/redlogicslim/textures/obj/integration/base.obj [caminho]
src/main/resources/assets/redlogicslim/textures/obj/integration/chip.obj [caminho]
src/main/resources/assets/redlogicslim/textures/obj/integration/leveroff.obj [caminho]
src/main/resources/assets/redlogicslim/textures/obj/integration/leveron.obj [caminho]
src/main/resources/assets/redlogicslim/textures/obj/integration/pointer.obj [caminho]
~~~

## Propriedade de sistema

~~~text
src/main/java/io/github/filipeleaalsilva/redlogicslim/WireTicks.java:20:     private static final boolean DEBUG_ROUNDS = Boolean.getBoolean("redlogicslim.debug");
src/main/java/io/github/filipeleaalsilva/redlogicslim/WireTicks.java:232:         LogManager.getLogger(RedLogicSlim.ID).debug("dim={} tick={} signals={} external={} elapsedNs={} solveNs={} notifyNs={}",
~~~

## Receitas

~~~text
src/main/resources/assets/redlogicslim/recipes/anode.json:13:       "item": "redlogicslim:plate"
src/main/resources/assets/redlogicslim/recipes/anode.json:17:     "item": "redlogicslim:anode",
src/main/resources/assets/redlogicslim/recipes/cathode.json:12:       "item": "redlogicslim:plate"
src/main/resources/assets/redlogicslim/recipes/cathode.json:16:     "item": "redlogicslim:cathode",
src/main/resources/assets/redlogicslim/recipes/conductive_plate.json:12:       "item": "redlogicslim:plate"
src/main/resources/assets/redlogicslim/recipes/conductive_plate.json:16:     "item": "redlogicslim:conductive_plate",
src/main/resources/assets/redlogicslim/recipes/gate_and.json:10:       "item": "redlogicslim:anode"
src/main/resources/assets/redlogicslim/recipes/gate_and.json:13:       "item": "redlogicslim:cathode"
src/main/resources/assets/redlogicslim/recipes/gate_and.json:16:       "item": "redlogicslim:plate"
src/main/resources/assets/redlogicslim/recipes/gate_and.json:19:       "item": "redlogicslim:conductive_plate"
src/main/resources/assets/redlogicslim/recipes/gate_and.json:23:     "item": "redlogicslim:gate",
src/main/resources/assets/redlogicslim/recipes/gate_comparator.json:5:     "W": { "item": "redlogicslim:conductive_plate" },
src/main/resources/assets/redlogicslim/recipes/gate_comparator.json:6:     "C": { "item": "redlogicslim:cathode" },
src/main/resources/assets/redlogicslim/recipes/gate_comparator.json:8:     "P": { "item": "redlogicslim:plate" }
src/main/resources/assets/redlogicslim/recipes/gate_comparator.json:10:   "result": { "item": "redlogicslim:gate", "data": 26, "count": 1 }
src/main/resources/assets/redlogicslim/recipes/gate_counter.json:10:       "item": "redlogicslim:plate"
src/main/resources/assets/redlogicslim/recipes/gate_counter.json:13:       "item": "redlogicslim:cathode"
src/main/resources/assets/redlogicslim/recipes/gate_counter.json:16:       "item": "redlogicslim:conductive_plate"
src/main/resources/assets/redlogicslim/recipes/gate_counter.json:19:       "item": "redlogicslim:pointer"
src/main/resources/assets/redlogicslim/recipes/gate_counter.json:23:     "item": "redlogicslim:gate",
src/main/resources/assets/redlogicslim/recipes/gate_nand.json:10:       "item": "redlogicslim:anode"
src/main/resources/assets/redlogicslim/recipes/gate_nand.json:13:       "item": "redlogicslim:cathode"
src/main/resources/assets/redlogicslim/recipes/gate_nand.json:16:       "item": "redlogicslim:plate"
src/main/resources/assets/redlogicslim/recipes/gate_nand.json:19:       "item": "redlogicslim:conductive_plate"
src/main/resources/assets/redlogicslim/recipes/gate_nand.json:23:     "item": "redlogicslim:gate",
src/main/resources/assets/redlogicslim/recipes/gate_nor.json:10:       "item": "redlogicslim:plate"
src/main/resources/assets/redlogicslim/recipes/gate_nor.json:13:       "item": "redlogicslim:anode"
src/main/resources/assets/redlogicslim/recipes/gate_nor.json:16:       "item": "redlogicslim:conductive_plate"
src/main/resources/assets/redlogicslim/recipes/gate_nor.json:19:       "item": "redlogicslim:cathode"
src/main/resources/assets/redlogicslim/recipes/gate_nor.json:23:     "item": "redlogicslim:gate",
src/main/resources/assets/redlogicslim/recipes/gate_not.json:10:       "item": "redlogicslim:plate"
src/main/resources/assets/redlogicslim/recipes/gate_not.json:13:       "item": "redlogicslim:cathode"
src/main/resources/assets/redlogicslim/recipes/gate_not.json:16:       "item": "redlogicslim:anode"
src/main/resources/assets/redlogicslim/recipes/gate_not.json:19:       "item": "redlogicslim:conductive_plate"
src/main/resources/assets/redlogicslim/recipes/gate_not.json:23:     "item": "redlogicslim:gate",
src/main/resources/assets/redlogicslim/recipes/gate_or.json:10:       "item": "redlogicslim:plate"
src/main/resources/assets/redlogicslim/recipes/gate_or.json:13:       "item": "redlogicslim:cathode"
src/main/resources/assets/redlogicslim/recipes/gate_or.json:16:       "item": "redlogicslim:conductive_plate"
src/main/resources/assets/redlogicslim/recipes/gate_or.json:20:     "item": "redlogicslim:gate",
src/main/resources/assets/redlogicslim/recipes/gate_pulse.json:10:       "item": "redlogicslim:anode"
src/main/resources/assets/redlogicslim/recipes/gate_pulse.json:13:       "item": "redlogicslim:cathode"
src/main/resources/assets/redlogicslim/recipes/gate_pulse.json:16:       "item": "redlogicslim:conductive_plate"
src/main/resources/assets/redlogicslim/recipes/gate_pulse.json:19:       "item": "redlogicslim:plate"
src/main/resources/assets/redlogicslim/recipes/gate_pulse.json:23:     "item": "redlogicslim:gate",
src/main/resources/assets/redlogicslim/recipes/gate_randomizer.json:10:       "item": "redlogicslim:plate"
src/main/resources/assets/redlogicslim/recipes/gate_randomizer.json:16:       "item": "redlogicslim:conductive_plate"
src/main/resources/assets/redlogicslim/recipes/gate_randomizer.json:20:     "item": "redlogicslim:gate",
src/main/resources/assets/redlogicslim/recipes/gate_repeater.json:10:       "item": "redlogicslim:plate"
src/main/resources/assets/redlogicslim/recipes/gate_repeater.json:13:       "item": "redlogicslim:cathode"
src/main/resources/assets/redlogicslim/recipes/gate_repeater.json:16:       "item": "redlogicslim:anode"
src/main/resources/assets/redlogicslim/recipes/gate_repeater.json:19:       "item": "redlogicslim:conductive_plate"
src/main/resources/assets/redlogicslim/recipes/gate_repeater.json:23:     "item": "redlogicslim:gate",
src/main/resources/assets/redlogicslim/recipes/gate_rs_latch.json:10:       "item": "redlogicslim:anode"
src/main/resources/assets/redlogicslim/recipes/gate_rs_latch.json:13:       "item": "redlogicslim:cathode"
src/main/resources/assets/redlogicslim/recipes/gate_rs_latch.json:16:       "item": "redlogicslim:conductive_plate"
src/main/resources/assets/redlogicslim/recipes/gate_rs_latch.json:19:       "item": "redlogicslim:plate"
src/main/resources/assets/redlogicslim/recipes/gate_rs_latch.json:23:     "item": "redlogicslim:gate",
src/main/resources/assets/redlogicslim/recipes/gate_sequencer.json:10:       "item": "redlogicslim:plate"
src/main/resources/assets/redlogicslim/recipes/gate_sequencer.json:13:       "item": "redlogicslim:cathode"
src/main/resources/assets/redlogicslim/recipes/gate_sequencer.json:16:       "item": "redlogicslim:pointer"
src/main/resources/assets/redlogicslim/recipes/gate_sequencer.json:20:     "item": "redlogicslim:gate",
src/main/resources/assets/redlogicslim/recipes/gate_timer.json:10:       "item": "redlogicslim:anode"
src/main/resources/assets/redlogicslim/recipes/gate_timer.json:13:       "item": "redlogicslim:cathode"
src/main/resources/assets/redlogicslim/recipes/gate_timer.json:16:       "item": "redlogicslim:conductive_plate"
src/main/resources/assets/redlogicslim/recipes/gate_timer.json:19:       "item": "redlogicslim:pointer"
src/main/resources/assets/redlogicslim/recipes/gate_timer.json:22:       "item": "redlogicslim:plate"
src/main/resources/assets/redlogicslim/recipes/gate_timer.json:26:     "item": "redlogicslim:gate",
src/main/resources/assets/redlogicslim/recipes/gate_toggle_latch.json:10:       "item": "redlogicslim:cathode"
src/main/resources/assets/redlogicslim/recipes/gate_toggle_latch.json:13:       "item": "redlogicslim:plate"
src/main/resources/assets/redlogicslim/recipes/gate_toggle_latch.json:16:       "item": "redlogicslim:conductive_plate"
src/main/resources/assets/redlogicslim/recipes/gate_toggle_latch.json:23:     "item": "redlogicslim:gate",
src/main/resources/assets/redlogicslim/recipes/insulated_black.json:6:     "R": {"item": "redlogicslim:red_ingot"}
src/main/resources/assets/redlogicslim/recipes/insulated_black.json:8:   "result": {"item": "redlogicslim:insulated_wire", "data": 15, "count": 12}
src/main/resources/assets/redlogicslim/recipes/insulated_black_recolor.json:5:       {"item": "redlogicslim:insulated_wire", "data": 0},
src/main/resources/assets/redlogicslim/recipes/insulated_black_recolor.json:6:       {"item": "redlogicslim:insulated_wire", "data": 1},
src/main/resources/assets/redlogicslim/recipes/insulated_black_recolor.json:7:       {"item": "redlogicslim:insulated_wire", "data": 2},
src/main/resources/assets/redlogicslim/recipes/insulated_black_recolor.json:8:       {"item": "redlogicslim:insulated_wire", "data": 3},
src/main/resources/assets/redlogicslim/recipes/insulated_black_recolor.json:9:       {"item": "redlogicslim:insulated_wire", "data": 4},
src/main/resources/assets/redlogicslim/recipes/insulated_black_recolor.json:10:       {"item": "redlogicslim:insulated_wire", "data": 5},
src/main/resources/assets/redlogicslim/recipes/insulated_black_recolor.json:11:       {"item": "redlogicslim:insulated_wire", "data": 6},
src/main/resources/assets/redlogicslim/recipes/insulated_black_recolor.json:12:       {"item": "redlogicslim:insulated_wire", "data": 7},
src/main/resources/assets/redlogicslim/recipes/insulated_black_recolor.json:13:       {"item": "redlogicslim:insulated_wire", "data": 8},
src/main/resources/assets/redlogicslim/recipes/insulated_black_recolor.json:14:       {"item": "redlogicslim:insulated_wire", "data": 9},
src/main/resources/assets/redlogicslim/recipes/insulated_black_recolor.json:15:       {"item": "redlogicslim:insulated_wire", "data": 10},
src/main/resources/assets/redlogicslim/recipes/insulated_black_recolor.json:16:       {"item": "redlogicslim:insulated_wire", "data": 11},
src/main/resources/assets/redlogicslim/recipes/insulated_black_recolor.json:17:       {"item": "redlogicslim:insulated_wire", "data": 12},
src/main/resources/assets/redlogicslim/recipes/insulated_black_recolor.json:18:       {"item": "redlogicslim:insulated_wire", "data": 13},
src/main/resources/assets/redlogicslim/recipes/insulated_black_recolor.json:19:       {"item": "redlogicslim:insulated_wire", "data": 14},
src/main/resources/assets/redlogicslim/recipes/insulated_black_recolor.json:20:       {"item": "redlogicslim:insulated_wire", "data": 15}
src/main/resources/assets/redlogicslim/recipes/insulated_black_recolor.json:24:   "result": {"item": "redlogicslim:insulated_wire", "data": 15, "count": 1}
src/main/resources/assets/redlogicslim/recipes/insulated_blue.json:6:     "R": {"item": "redlogicslim:red_ingot"}
src/main/resources/assets/redlogicslim/recipes/insulated_blue.json:8:   "result": {"item": "redlogicslim:insulated_wire", "data": 11, "count": 12}
src/main/resources/assets/redlogicslim/recipes/insulated_blue_recolor.json:5:       {"item": "redlogicslim:insulated_wire", "data": 0},
src/main/resources/assets/redlogicslim/recipes/insulated_blue_recolor.json:6:       {"item": "redlogicslim:insulated_wire", "data": 1},
src/main/resources/assets/redlogicslim/recipes/insulated_blue_recolor.json:7:       {"item": "redlogicslim:insulated_wire", "data": 2},
src/main/resources/assets/redlogicslim/recipes/insulated_blue_recolor.json:8:       {"item": "redlogicslim:insulated_wire", "data": 3},
src/main/resources/assets/redlogicslim/recipes/insulated_blue_recolor.json:9:       {"item": "redlogicslim:insulated_wire", "data": 4},
src/main/resources/assets/redlogicslim/recipes/insulated_blue_recolor.json:10:       {"item": "redlogicslim:insulated_wire", "data": 5},
src/main/resources/assets/redlogicslim/recipes/insulated_blue_recolor.json:11:       {"item": "redlogicslim:insulated_wire", "data": 6},
src/main/resources/assets/redlogicslim/recipes/insulated_blue_recolor.json:12:       {"item": "redlogicslim:insulated_wire", "data": 7},
src/main/resources/assets/redlogicslim/recipes/insulated_blue_recolor.json:13:       {"item": "redlogicslim:insulated_wire", "data": 8},
src/main/resources/assets/redlogicslim/recipes/insulated_blue_recolor.json:14:       {"item": "redlogicslim:insulated_wire", "data": 9},
src/main/resources/assets/redlogicslim/recipes/insulated_blue_recolor.json:15:       {"item": "redlogicslim:insulated_wire", "data": 10},
src/main/resources/assets/redlogicslim/recipes/insulated_blue_recolor.json:16:       {"item": "redlogicslim:insulated_wire", "data": 11},
src/main/resources/assets/redlogicslim/recipes/insulated_blue_recolor.json:17:       {"item": "redlogicslim:insulated_wire", "data": 12},
src/main/resources/assets/redlogicslim/recipes/insulated_blue_recolor.json:18:       {"item": "redlogicslim:insulated_wire", "data": 13},
src/main/resources/assets/redlogicslim/recipes/insulated_blue_recolor.json:19:       {"item": "redlogicslim:insulated_wire", "data": 14},
src/main/resources/assets/redlogicslim/recipes/insulated_blue_recolor.json:20:       {"item": "redlogicslim:insulated_wire", "data": 15}
src/main/resources/assets/redlogicslim/recipes/insulated_blue_recolor.json:24:   "result": {"item": "redlogicslim:insulated_wire", "data": 11, "count": 1}
src/main/resources/assets/redlogicslim/recipes/insulated_brown.json:6:     "R": {"item": "redlogicslim:red_ingot"}
src/main/resources/assets/redlogicslim/recipes/insulated_brown.json:8:   "result": {"item": "redlogicslim:insulated_wire", "data": 12, "count": 12}
src/main/resources/assets/redlogicslim/recipes/insulated_brown_recolor.json:5:       {"item": "redlogicslim:insulated_wire", "data": 0},
src/main/resources/assets/redlogicslim/recipes/insulated_brown_recolor.json:6:       {"item": "redlogicslim:insulated_wire", "data": 1},
src/main/resources/assets/redlogicslim/recipes/insulated_brown_recolor.json:7:       {"item": "redlogicslim:insulated_wire", "data": 2},
src/main/resources/assets/redlogicslim/recipes/insulated_brown_recolor.json:8:       {"item": "redlogicslim:insulated_wire", "data": 3},
src/main/resources/assets/redlogicslim/recipes/insulated_brown_recolor.json:9:       {"item": "redlogicslim:insulated_wire", "data": 4},
src/main/resources/assets/redlogicslim/recipes/insulated_brown_recolor.json:10:       {"item": "redlogicslim:insulated_wire", "data": 5},
src/main/resources/assets/redlogicslim/recipes/insulated_brown_recolor.json:11:       {"item": "redlogicslim:insulated_wire", "data": 6},
src/main/resources/assets/redlogicslim/recipes/insulated_brown_recolor.json:12:       {"item": "redlogicslim:insulated_wire", "data": 7},
src/main/resources/assets/redlogicslim/recipes/insulated_brown_recolor.json:13:       {"item": "redlogicslim:insulated_wire", "data": 8},
src/main/resources/assets/redlogicslim/recipes/insulated_brown_recolor.json:14:       {"item": "redlogicslim:insulated_wire", "data": 9},
src/main/resources/assets/redlogicslim/recipes/insulated_brown_recolor.json:15:       {"item": "redlogicslim:insulated_wire", "data": 10},
src/main/resources/assets/redlogicslim/recipes/insulated_brown_recolor.json:16:       {"item": "redlogicslim:insulated_wire", "data": 11},
src/main/resources/assets/redlogicslim/recipes/insulated_brown_recolor.json:17:       {"item": "redlogicslim:insulated_wire", "data": 12},
src/main/resources/assets/redlogicslim/recipes/insulated_brown_recolor.json:18:       {"item": "redlogicslim:insulated_wire", "data": 13},
src/main/resources/assets/redlogicslim/recipes/insulated_brown_recolor.json:19:       {"item": "redlogicslim:insulated_wire", "data": 14},
src/main/resources/assets/redlogicslim/recipes/insulated_brown_recolor.json:20:       {"item": "redlogicslim:insulated_wire", "data": 15}
src/main/resources/assets/redlogicslim/recipes/insulated_brown_recolor.json:24:   "result": {"item": "redlogicslim:insulated_wire", "data": 12, "count": 1}
src/main/resources/assets/redlogicslim/recipes/insulated_cyan.json:6:     "R": {"item": "redlogicslim:red_ingot"}
src/main/resources/assets/redlogicslim/recipes/insulated_cyan.json:8:   "result": {"item": "redlogicslim:insulated_wire", "data": 9, "count": 12}
src/main/resources/assets/redlogicslim/recipes/insulated_cyan_recolor.json:5:       {"item": "redlogicslim:insulated_wire", "data": 0},
src/main/resources/assets/redlogicslim/recipes/insulated_cyan_recolor.json:6:       {"item": "redlogicslim:insulated_wire", "data": 1},
src/main/resources/assets/redlogicslim/recipes/insulated_cyan_recolor.json:7:       {"item": "redlogicslim:insulated_wire", "data": 2},
src/main/resources/assets/redlogicslim/recipes/insulated_cyan_recolor.json:8:       {"item": "redlogicslim:insulated_wire", "data": 3},
src/main/resources/assets/redlogicslim/recipes/insulated_cyan_recolor.json:9:       {"item": "redlogicslim:insulated_wire", "data": 4},
src/main/resources/assets/redlogicslim/recipes/insulated_cyan_recolor.json:10:       {"item": "redlogicslim:insulated_wire", "data": 5},
src/main/resources/assets/redlogicslim/recipes/insulated_cyan_recolor.json:11:       {"item": "redlogicslim:insulated_wire", "data": 6},
src/main/resources/assets/redlogicslim/recipes/insulated_cyan_recolor.json:12:       {"item": "redlogicslim:insulated_wire", "data": 7},
src/main/resources/assets/redlogicslim/recipes/insulated_cyan_recolor.json:13:       {"item": "redlogicslim:insulated_wire", "data": 8},
src/main/resources/assets/redlogicslim/recipes/insulated_cyan_recolor.json:14:       {"item": "redlogicslim:insulated_wire", "data": 9},
src/main/resources/assets/redlogicslim/recipes/insulated_cyan_recolor.json:15:       {"item": "redlogicslim:insulated_wire", "data": 10},
src/main/resources/assets/redlogicslim/recipes/insulated_cyan_recolor.json:16:       {"item": "redlogicslim:insulated_wire", "data": 11},
src/main/resources/assets/redlogicslim/recipes/insulated_cyan_recolor.json:17:       {"item": "redlogicslim:insulated_wire", "data": 12},
src/main/resources/assets/redlogicslim/recipes/insulated_cyan_recolor.json:18:       {"item": "redlogicslim:insulated_wire", "data": 13},
src/main/resources/assets/redlogicslim/recipes/insulated_cyan_recolor.json:19:       {"item": "redlogicslim:insulated_wire", "data": 14},
src/main/resources/assets/redlogicslim/recipes/insulated_cyan_recolor.json:20:       {"item": "redlogicslim:insulated_wire", "data": 15}
src/main/resources/assets/redlogicslim/recipes/insulated_cyan_recolor.json:24:   "result": {"item": "redlogicslim:insulated_wire", "data": 9, "count": 1}
src/main/resources/assets/redlogicslim/recipes/insulated_gray.json:6:     "R": {"item": "redlogicslim:red_ingot"}
src/main/resources/assets/redlogicslim/recipes/insulated_gray.json:8:   "result": {"item": "redlogicslim:insulated_wire", "data": 7, "count": 12}
src/main/resources/assets/redlogicslim/recipes/insulated_gray_recolor.json:5:       {"item": "redlogicslim:insulated_wire", "data": 0},
src/main/resources/assets/redlogicslim/recipes/insulated_gray_recolor.json:6:       {"item": "redlogicslim:insulated_wire", "data": 1},
src/main/resources/assets/redlogicslim/recipes/insulated_gray_recolor.json:7:       {"item": "redlogicslim:insulated_wire", "data": 2},
src/main/resources/assets/redlogicslim/recipes/insulated_gray_recolor.json:8:       {"item": "redlogicslim:insulated_wire", "data": 3},
src/main/resources/assets/redlogicslim/recipes/insulated_gray_recolor.json:9:       {"item": "redlogicslim:insulated_wire", "data": 4},
src/main/resources/assets/redlogicslim/recipes/insulated_gray_recolor.json:10:       {"item": "redlogicslim:insulated_wire", "data": 5},
src/main/resources/assets/redlogicslim/recipes/insulated_gray_recolor.json:11:       {"item": "redlogicslim:insulated_wire", "data": 6},
src/main/resources/assets/redlogicslim/recipes/insulated_gray_recolor.json:12:       {"item": "redlogicslim:insulated_wire", "data": 7},
src/main/resources/assets/redlogicslim/recipes/insulated_gray_recolor.json:13:       {"item": "redlogicslim:insulated_wire", "data": 8},
src/main/resources/assets/redlogicslim/recipes/insulated_gray_recolor.json:14:       {"item": "redlogicslim:insulated_wire", "data": 9},
src/main/resources/assets/redlogicslim/recipes/insulated_gray_recolor.json:15:       {"item": "redlogicslim:insulated_wire", "data": 10},
src/main/resources/assets/redlogicslim/recipes/insulated_gray_recolor.json:16:       {"item": "redlogicslim:insulated_wire", "data": 11},
src/main/resources/assets/redlogicslim/recipes/insulated_gray_recolor.json:17:       {"item": "redlogicslim:insulated_wire", "data": 12},
src/main/resources/assets/redlogicslim/recipes/insulated_gray_recolor.json:18:       {"item": "redlogicslim:insulated_wire", "data": 13},
src/main/resources/assets/redlogicslim/recipes/insulated_gray_recolor.json:19:       {"item": "redlogicslim:insulated_wire", "data": 14},
src/main/resources/assets/redlogicslim/recipes/insulated_gray_recolor.json:20:       {"item": "redlogicslim:insulated_wire", "data": 15}
src/main/resources/assets/redlogicslim/recipes/insulated_gray_recolor.json:24:   "result": {"item": "redlogicslim:insulated_wire", "data": 7, "count": 1}
src/main/resources/assets/redlogicslim/recipes/insulated_green.json:6:     "R": {"item": "redlogicslim:red_ingot"}
src/main/resources/assets/redlogicslim/recipes/insulated_green.json:8:   "result": {"item": "redlogicslim:insulated_wire", "data": 13, "count": 12}
src/main/resources/assets/redlogicslim/recipes/insulated_green_recolor.json:5:       {"item": "redlogicslim:insulated_wire", "data": 0},
src/main/resources/assets/redlogicslim/recipes/insulated_green_recolor.json:6:       {"item": "redlogicslim:insulated_wire", "data": 1},
src/main/resources/assets/redlogicslim/recipes/insulated_green_recolor.json:7:       {"item": "redlogicslim:insulated_wire", "data": 2},
src/main/resources/assets/redlogicslim/recipes/insulated_green_recolor.json:8:       {"item": "redlogicslim:insulated_wire", "data": 3},
src/main/resources/assets/redlogicslim/recipes/insulated_green_recolor.json:9:       {"item": "redlogicslim:insulated_wire", "data": 4},
src/main/resources/assets/redlogicslim/recipes/insulated_green_recolor.json:10:       {"item": "redlogicslim:insulated_wire", "data": 5},
src/main/resources/assets/redlogicslim/recipes/insulated_green_recolor.json:11:       {"item": "redlogicslim:insulated_wire", "data": 6},
src/main/resources/assets/redlogicslim/recipes/insulated_green_recolor.json:12:       {"item": "redlogicslim:insulated_wire", "data": 7},
src/main/resources/assets/redlogicslim/recipes/insulated_green_recolor.json:13:       {"item": "redlogicslim:insulated_wire", "data": 8},
src/main/resources/assets/redlogicslim/recipes/insulated_green_recolor.json:14:       {"item": "redlogicslim:insulated_wire", "data": 9},
src/main/resources/assets/redlogicslim/recipes/insulated_green_recolor.json:15:       {"item": "redlogicslim:insulated_wire", "data": 10},
src/main/resources/assets/redlogicslim/recipes/insulated_green_recolor.json:16:       {"item": "redlogicslim:insulated_wire", "data": 11},
src/main/resources/assets/redlogicslim/recipes/insulated_green_recolor.json:17:       {"item": "redlogicslim:insulated_wire", "data": 12},
src/main/resources/assets/redlogicslim/recipes/insulated_green_recolor.json:18:       {"item": "redlogicslim:insulated_wire", "data": 13},
src/main/resources/assets/redlogicslim/recipes/insulated_green_recolor.json:19:       {"item": "redlogicslim:insulated_wire", "data": 14},
src/main/resources/assets/redlogicslim/recipes/insulated_green_recolor.json:20:       {"item": "redlogicslim:insulated_wire", "data": 15}
src/main/resources/assets/redlogicslim/recipes/insulated_green_recolor.json:24:   "result": {"item": "redlogicslim:insulated_wire", "data": 13, "count": 1}
src/main/resources/assets/redlogicslim/recipes/insulated_light_blue.json:6:     "R": {"item": "redlogicslim:red_ingot"}
src/main/resources/assets/redlogicslim/recipes/insulated_light_blue.json:8:   "result": {"item": "redlogicslim:insulated_wire", "data": 3, "count": 12}
src/main/resources/assets/redlogicslim/recipes/insulated_light_blue_recolor.json:5:       {"item": "redlogicslim:insulated_wire", "data": 0},
src/main/resources/assets/redlogicslim/recipes/insulated_light_blue_recolor.json:6:       {"item": "redlogicslim:insulated_wire", "data": 1},
src/main/resources/assets/redlogicslim/recipes/insulated_light_blue_recolor.json:7:       {"item": "redlogicslim:insulated_wire", "data": 2},
src/main/resources/assets/redlogicslim/recipes/insulated_light_blue_recolor.json:8:       {"item": "redlogicslim:insulated_wire", "data": 3},
src/main/resources/assets/redlogicslim/recipes/insulated_light_blue_recolor.json:9:       {"item": "redlogicslim:insulated_wire", "data": 4},
src/main/resources/assets/redlogicslim/recipes/insulated_light_blue_recolor.json:10:       {"item": "redlogicslim:insulated_wire", "data": 5},
src/main/resources/assets/redlogicslim/recipes/insulated_light_blue_recolor.json:11:       {"item": "redlogicslim:insulated_wire", "data": 6},
src/main/resources/assets/redlogicslim/recipes/insulated_light_blue_recolor.json:12:       {"item": "redlogicslim:insulated_wire", "data": 7},
src/main/resources/assets/redlogicslim/recipes/insulated_light_blue_recolor.json:13:       {"item": "redlogicslim:insulated_wire", "data": 8},
src/main/resources/assets/redlogicslim/recipes/insulated_light_blue_recolor.json:14:       {"item": "redlogicslim:insulated_wire", "data": 9},
src/main/resources/assets/redlogicslim/recipes/insulated_light_blue_recolor.json:15:       {"item": "redlogicslim:insulated_wire", "data": 10},
src/main/resources/assets/redlogicslim/recipes/insulated_light_blue_recolor.json:16:       {"item": "redlogicslim:insulated_wire", "data": 11},
src/main/resources/assets/redlogicslim/recipes/insulated_light_blue_recolor.json:17:       {"item": "redlogicslim:insulated_wire", "data": 12},
src/main/resources/assets/redlogicslim/recipes/insulated_light_blue_recolor.json:18:       {"item": "redlogicslim:insulated_wire", "data": 13},
src/main/resources/assets/redlogicslim/recipes/insulated_light_blue_recolor.json:19:       {"item": "redlogicslim:insulated_wire", "data": 14},
src/main/resources/assets/redlogicslim/recipes/insulated_light_blue_recolor.json:20:       {"item": "redlogicslim:insulated_wire", "data": 15}
src/main/resources/assets/redlogicslim/recipes/insulated_light_blue_recolor.json:24:   "result": {"item": "redlogicslim:insulated_wire", "data": 3, "count": 1}
src/main/resources/assets/redlogicslim/recipes/insulated_light_gray.json:6:     "R": {"item": "redlogicslim:red_ingot"}
src/main/resources/assets/redlogicslim/recipes/insulated_light_gray.json:8:   "result": {"item": "redlogicslim:insulated_wire", "data": 8, "count": 12}
src/main/resources/assets/redlogicslim/recipes/insulated_light_gray_recolor.json:5:       {"item": "redlogicslim:insulated_wire", "data": 0},
src/main/resources/assets/redlogicslim/recipes/insulated_light_gray_recolor.json:6:       {"item": "redlogicslim:insulated_wire", "data": 1},
src/main/resources/assets/redlogicslim/recipes/insulated_light_gray_recolor.json:7:       {"item": "redlogicslim:insulated_wire", "data": 2},
src/main/resources/assets/redlogicslim/recipes/insulated_light_gray_recolor.json:8:       {"item": "redlogicslim:insulated_wire", "data": 3},
src/main/resources/assets/redlogicslim/recipes/insulated_light_gray_recolor.json:9:       {"item": "redlogicslim:insulated_wire", "data": 4},
src/main/resources/assets/redlogicslim/recipes/insulated_light_gray_recolor.json:10:       {"item": "redlogicslim:insulated_wire", "data": 5},
src/main/resources/assets/redlogicslim/recipes/insulated_light_gray_recolor.json:11:       {"item": "redlogicslim:insulated_wire", "data": 6},
src/main/resources/assets/redlogicslim/recipes/insulated_light_gray_recolor.json:12:       {"item": "redlogicslim:insulated_wire", "data": 7},
src/main/resources/assets/redlogicslim/recipes/insulated_light_gray_recolor.json:13:       {"item": "redlogicslim:insulated_wire", "data": 8},
src/main/resources/assets/redlogicslim/recipes/insulated_light_gray_recolor.json:14:       {"item": "redlogicslim:insulated_wire", "data": 9},
src/main/resources/assets/redlogicslim/recipes/insulated_light_gray_recolor.json:15:       {"item": "redlogicslim:insulated_wire", "data": 10},
src/main/resources/assets/redlogicslim/recipes/insulated_light_gray_recolor.json:16:       {"item": "redlogicslim:insulated_wire", "data": 11},
src/main/resources/assets/redlogicslim/recipes/insulated_light_gray_recolor.json:17:       {"item": "redlogicslim:insulated_wire", "data": 12},
src/main/resources/assets/redlogicslim/recipes/insulated_light_gray_recolor.json:18:       {"item": "redlogicslim:insulated_wire", "data": 13},
src/main/resources/assets/redlogicslim/recipes/insulated_light_gray_recolor.json:19:       {"item": "redlogicslim:insulated_wire", "data": 14},
src/main/resources/assets/redlogicslim/recipes/insulated_light_gray_recolor.json:20:       {"item": "redlogicslim:insulated_wire", "data": 15}
src/main/resources/assets/redlogicslim/recipes/insulated_light_gray_recolor.json:24:   "result": {"item": "redlogicslim:insulated_wire", "data": 8, "count": 1}
src/main/resources/assets/redlogicslim/recipes/insulated_lime.json:6:     "R": {"item": "redlogicslim:red_ingot"}
src/main/resources/assets/redlogicslim/recipes/insulated_lime.json:8:   "result": {"item": "redlogicslim:insulated_wire", "data": 5, "count": 12}
src/main/resources/assets/redlogicslim/recipes/insulated_lime_recolor.json:5:       {"item": "redlogicslim:insulated_wire", "data": 0},
src/main/resources/assets/redlogicslim/recipes/insulated_lime_recolor.json:6:       {"item": "redlogicslim:insulated_wire", "data": 1},
src/main/resources/assets/redlogicslim/recipes/insulated_lime_recolor.json:7:       {"item": "redlogicslim:insulated_wire", "data": 2},
src/main/resources/assets/redlogicslim/recipes/insulated_lime_recolor.json:8:       {"item": "redlogicslim:insulated_wire", "data": 3},
src/main/resources/assets/redlogicslim/recipes/insulated_lime_recolor.json:9:       {"item": "redlogicslim:insulated_wire", "data": 4},
src/main/resources/assets/redlogicslim/recipes/insulated_lime_recolor.json:10:       {"item": "redlogicslim:insulated_wire", "data": 5},
src/main/resources/assets/redlogicslim/recipes/insulated_lime_recolor.json:11:       {"item": "redlogicslim:insulated_wire", "data": 6},
src/main/resources/assets/redlogicslim/recipes/insulated_lime_recolor.json:12:       {"item": "redlogicslim:insulated_wire", "data": 7},
src/main/resources/assets/redlogicslim/recipes/insulated_lime_recolor.json:13:       {"item": "redlogicslim:insulated_wire", "data": 8},
src/main/resources/assets/redlogicslim/recipes/insulated_lime_recolor.json:14:       {"item": "redlogicslim:insulated_wire", "data": 9},
src/main/resources/assets/redlogicslim/recipes/insulated_lime_recolor.json:15:       {"item": "redlogicslim:insulated_wire", "data": 10},
src/main/resources/assets/redlogicslim/recipes/insulated_lime_recolor.json:16:       {"item": "redlogicslim:insulated_wire", "data": 11},
src/main/resources/assets/redlogicslim/recipes/insulated_lime_recolor.json:17:       {"item": "redlogicslim:insulated_wire", "data": 12},
src/main/resources/assets/redlogicslim/recipes/insulated_lime_recolor.json:18:       {"item": "redlogicslim:insulated_wire", "data": 13},
src/main/resources/assets/redlogicslim/recipes/insulated_lime_recolor.json:19:       {"item": "redlogicslim:insulated_wire", "data": 14},
src/main/resources/assets/redlogicslim/recipes/insulated_lime_recolor.json:20:       {"item": "redlogicslim:insulated_wire", "data": 15}
src/main/resources/assets/redlogicslim/recipes/insulated_lime_recolor.json:24:   "result": {"item": "redlogicslim:insulated_wire", "data": 5, "count": 1}
src/main/resources/assets/redlogicslim/recipes/insulated_magenta.json:6:     "R": {"item": "redlogicslim:red_ingot"}
src/main/resources/assets/redlogicslim/recipes/insulated_magenta.json:8:   "result": {"item": "redlogicslim:insulated_wire", "data": 2, "count": 12}
src/main/resources/assets/redlogicslim/recipes/insulated_magenta_recolor.json:5:       {"item": "redlogicslim:insulated_wire", "data": 0},
src/main/resources/assets/redlogicslim/recipes/insulated_magenta_recolor.json:6:       {"item": "redlogicslim:insulated_wire", "data": 1},
src/main/resources/assets/redlogicslim/recipes/insulated_magenta_recolor.json:7:       {"item": "redlogicslim:insulated_wire", "data": 2},
src/main/resources/assets/redlogicslim/recipes/insulated_magenta_recolor.json:8:       {"item": "redlogicslim:insulated_wire", "data": 3},
src/main/resources/assets/redlogicslim/recipes/insulated_magenta_recolor.json:9:       {"item": "redlogicslim:insulated_wire", "data": 4},
src/main/resources/assets/redlogicslim/recipes/insulated_magenta_recolor.json:10:       {"item": "redlogicslim:insulated_wire", "data": 5},
src/main/resources/assets/redlogicslim/recipes/insulated_magenta_recolor.json:11:       {"item": "redlogicslim:insulated_wire", "data": 6},
src/main/resources/assets/redlogicslim/recipes/insulated_magenta_recolor.json:12:       {"item": "redlogicslim:insulated_wire", "data": 7},
src/main/resources/assets/redlogicslim/recipes/insulated_magenta_recolor.json:13:       {"item": "redlogicslim:insulated_wire", "data": 8},
src/main/resources/assets/redlogicslim/recipes/insulated_magenta_recolor.json:14:       {"item": "redlogicslim:insulated_wire", "data": 9},
src/main/resources/assets/redlogicslim/recipes/insulated_magenta_recolor.json:15:       {"item": "redlogicslim:insulated_wire", "data": 10},
src/main/resources/assets/redlogicslim/recipes/insulated_magenta_recolor.json:16:       {"item": "redlogicslim:insulated_wire", "data": 11},
src/main/resources/assets/redlogicslim/recipes/insulated_magenta_recolor.json:17:       {"item": "redlogicslim:insulated_wire", "data": 12},
src/main/resources/assets/redlogicslim/recipes/insulated_magenta_recolor.json:18:       {"item": "redlogicslim:insulated_wire", "data": 13},
src/main/resources/assets/redlogicslim/recipes/insulated_magenta_recolor.json:19:       {"item": "redlogicslim:insulated_wire", "data": 14},
src/main/resources/assets/redlogicslim/recipes/insulated_magenta_recolor.json:20:       {"item": "redlogicslim:insulated_wire", "data": 15}
src/main/resources/assets/redlogicslim/recipes/insulated_magenta_recolor.json:24:   "result": {"item": "redlogicslim:insulated_wire", "data": 2, "count": 1}
src/main/resources/assets/redlogicslim/recipes/insulated_orange.json:6:     "R": {"item": "redlogicslim:red_ingot"}
src/main/resources/assets/redlogicslim/recipes/insulated_orange.json:8:   "result": {"item": "redlogicslim:insulated_wire", "data": 1, "count": 12}
src/main/resources/assets/redlogicslim/recipes/insulated_orange_recolor.json:5:       {"item": "redlogicslim:insulated_wire", "data": 0},
src/main/resources/assets/redlogicslim/recipes/insulated_orange_recolor.json:6:       {"item": "redlogicslim:insulated_wire", "data": 1},
src/main/resources/assets/redlogicslim/recipes/insulated_orange_recolor.json:7:       {"item": "redlogicslim:insulated_wire", "data": 2},
src/main/resources/assets/redlogicslim/recipes/insulated_orange_recolor.json:8:       {"item": "redlogicslim:insulated_wire", "data": 3},
src/main/resources/assets/redlogicslim/recipes/insulated_orange_recolor.json:9:       {"item": "redlogicslim:insulated_wire", "data": 4},
src/main/resources/assets/redlogicslim/recipes/insulated_orange_recolor.json:10:       {"item": "redlogicslim:insulated_wire", "data": 5},
src/main/resources/assets/redlogicslim/recipes/insulated_orange_recolor.json:11:       {"item": "redlogicslim:insulated_wire", "data": 6},
src/main/resources/assets/redlogicslim/recipes/insulated_orange_recolor.json:12:       {"item": "redlogicslim:insulated_wire", "data": 7},
src/main/resources/assets/redlogicslim/recipes/insulated_orange_recolor.json:13:       {"item": "redlogicslim:insulated_wire", "data": 8},
src/main/resources/assets/redlogicslim/recipes/insulated_orange_recolor.json:14:       {"item": "redlogicslim:insulated_wire", "data": 9},
src/main/resources/assets/redlogicslim/recipes/insulated_orange_recolor.json:15:       {"item": "redlogicslim:insulated_wire", "data": 10},
src/main/resources/assets/redlogicslim/recipes/insulated_orange_recolor.json:16:       {"item": "redlogicslim:insulated_wire", "data": 11},
src/main/resources/assets/redlogicslim/recipes/insulated_orange_recolor.json:17:       {"item": "redlogicslim:insulated_wire", "data": 12},
src/main/resources/assets/redlogicslim/recipes/insulated_orange_recolor.json:18:       {"item": "redlogicslim:insulated_wire", "data": 13},
src/main/resources/assets/redlogicslim/recipes/insulated_orange_recolor.json:19:       {"item": "redlogicslim:insulated_wire", "data": 14},
src/main/resources/assets/redlogicslim/recipes/insulated_orange_recolor.json:20:       {"item": "redlogicslim:insulated_wire", "data": 15}
src/main/resources/assets/redlogicslim/recipes/insulated_orange_recolor.json:24:   "result": {"item": "redlogicslim:insulated_wire", "data": 1, "count": 1}
src/main/resources/assets/redlogicslim/recipes/insulated_pink.json:6:     "R": {"item": "redlogicslim:red_ingot"}
src/main/resources/assets/redlogicslim/recipes/insulated_pink.json:8:   "result": {"item": "redlogicslim:insulated_wire", "data": 6, "count": 12}
src/main/resources/assets/redlogicslim/recipes/insulated_pink_recolor.json:5:       {"item": "redlogicslim:insulated_wire", "data": 0},
src/main/resources/assets/redlogicslim/recipes/insulated_pink_recolor.json:6:       {"item": "redlogicslim:insulated_wire", "data": 1},
src/main/resources/assets/redlogicslim/recipes/insulated_pink_recolor.json:7:       {"item": "redlogicslim:insulated_wire", "data": 2},
src/main/resources/assets/redlogicslim/recipes/insulated_pink_recolor.json:8:       {"item": "redlogicslim:insulated_wire", "data": 3},
src/main/resources/assets/redlogicslim/recipes/insulated_pink_recolor.json:9:       {"item": "redlogicslim:insulated_wire", "data": 4},
src/main/resources/assets/redlogicslim/recipes/insulated_pink_recolor.json:10:       {"item": "redlogicslim:insulated_wire", "data": 5},
src/main/resources/assets/redlogicslim/recipes/insulated_pink_recolor.json:11:       {"item": "redlogicslim:insulated_wire", "data": 6},
src/main/resources/assets/redlogicslim/recipes/insulated_pink_recolor.json:12:       {"item": "redlogicslim:insulated_wire", "data": 7},
src/main/resources/assets/redlogicslim/recipes/insulated_pink_recolor.json:13:       {"item": "redlogicslim:insulated_wire", "data": 8},
src/main/resources/assets/redlogicslim/recipes/insulated_pink_recolor.json:14:       {"item": "redlogicslim:insulated_wire", "data": 9},
src/main/resources/assets/redlogicslim/recipes/insulated_pink_recolor.json:15:       {"item": "redlogicslim:insulated_wire", "data": 10},
src/main/resources/assets/redlogicslim/recipes/insulated_pink_recolor.json:16:       {"item": "redlogicslim:insulated_wire", "data": 11},
src/main/resources/assets/redlogicslim/recipes/insulated_pink_recolor.json:17:       {"item": "redlogicslim:insulated_wire", "data": 12},
src/main/resources/assets/redlogicslim/recipes/insulated_pink_recolor.json:18:       {"item": "redlogicslim:insulated_wire", "data": 13},
src/main/resources/assets/redlogicslim/recipes/insulated_pink_recolor.json:19:       {"item": "redlogicslim:insulated_wire", "data": 14},
src/main/resources/assets/redlogicslim/recipes/insulated_pink_recolor.json:20:       {"item": "redlogicslim:insulated_wire", "data": 15}
src/main/resources/assets/redlogicslim/recipes/insulated_pink_recolor.json:24:   "result": {"item": "redlogicslim:insulated_wire", "data": 6, "count": 1}
src/main/resources/assets/redlogicslim/recipes/insulated_purple.json:6:     "R": {"item": "redlogicslim:red_ingot"}
src/main/resources/assets/redlogicslim/recipes/insulated_purple.json:8:   "result": {"item": "redlogicslim:insulated_wire", "data": 10, "count": 12}
src/main/resources/assets/redlogicslim/recipes/insulated_purple_recolor.json:5:       {"item": "redlogicslim:insulated_wire", "data": 0},
src/main/resources/assets/redlogicslim/recipes/insulated_purple_recolor.json:6:       {"item": "redlogicslim:insulated_wire", "data": 1},
src/main/resources/assets/redlogicslim/recipes/insulated_purple_recolor.json:7:       {"item": "redlogicslim:insulated_wire", "data": 2},
src/main/resources/assets/redlogicslim/recipes/insulated_purple_recolor.json:8:       {"item": "redlogicslim:insulated_wire", "data": 3},
src/main/resources/assets/redlogicslim/recipes/insulated_purple_recolor.json:9:       {"item": "redlogicslim:insulated_wire", "data": 4},
src/main/resources/assets/redlogicslim/recipes/insulated_purple_recolor.json:10:       {"item": "redlogicslim:insulated_wire", "data": 5},
src/main/resources/assets/redlogicslim/recipes/insulated_purple_recolor.json:11:       {"item": "redlogicslim:insulated_wire", "data": 6},
src/main/resources/assets/redlogicslim/recipes/insulated_purple_recolor.json:12:       {"item": "redlogicslim:insulated_wire", "data": 7},
src/main/resources/assets/redlogicslim/recipes/insulated_purple_recolor.json:13:       {"item": "redlogicslim:insulated_wire", "data": 8},
src/main/resources/assets/redlogicslim/recipes/insulated_purple_recolor.json:14:       {"item": "redlogicslim:insulated_wire", "data": 9},
src/main/resources/assets/redlogicslim/recipes/insulated_purple_recolor.json:15:       {"item": "redlogicslim:insulated_wire", "data": 10},
src/main/resources/assets/redlogicslim/recipes/insulated_purple_recolor.json:16:       {"item": "redlogicslim:insulated_wire", "data": 11},
src/main/resources/assets/redlogicslim/recipes/insulated_purple_recolor.json:17:       {"item": "redlogicslim:insulated_wire", "data": 12},
src/main/resources/assets/redlogicslim/recipes/insulated_purple_recolor.json:18:       {"item": "redlogicslim:insulated_wire", "data": 13},
src/main/resources/assets/redlogicslim/recipes/insulated_purple_recolor.json:19:       {"item": "redlogicslim:insulated_wire", "data": 14},
src/main/resources/assets/redlogicslim/recipes/insulated_purple_recolor.json:20:       {"item": "redlogicslim:insulated_wire", "data": 15}
src/main/resources/assets/redlogicslim/recipes/insulated_purple_recolor.json:24:   "result": {"item": "redlogicslim:insulated_wire", "data": 10, "count": 1}
src/main/resources/assets/redlogicslim/recipes/insulated_red.json:6:     "R": {"item": "redlogicslim:red_ingot"}
src/main/resources/assets/redlogicslim/recipes/insulated_red.json:8:   "result": {"item": "redlogicslim:insulated_wire", "data": 14, "count": 12}
src/main/resources/assets/redlogicslim/recipes/insulated_red_recolor.json:5:       {"item": "redlogicslim:insulated_wire", "data": 0},
src/main/resources/assets/redlogicslim/recipes/insulated_red_recolor.json:6:       {"item": "redlogicslim:insulated_wire", "data": 1},
src/main/resources/assets/redlogicslim/recipes/insulated_red_recolor.json:7:       {"item": "redlogicslim:insulated_wire", "data": 2},
src/main/resources/assets/redlogicslim/recipes/insulated_red_recolor.json:8:       {"item": "redlogicslim:insulated_wire", "data": 3},
src/main/resources/assets/redlogicslim/recipes/insulated_red_recolor.json:9:       {"item": "redlogicslim:insulated_wire", "data": 4},
src/main/resources/assets/redlogicslim/recipes/insulated_red_recolor.json:10:       {"item": "redlogicslim:insulated_wire", "data": 5},
src/main/resources/assets/redlogicslim/recipes/insulated_red_recolor.json:11:       {"item": "redlogicslim:insulated_wire", "data": 6},
src/main/resources/assets/redlogicslim/recipes/insulated_red_recolor.json:12:       {"item": "redlogicslim:insulated_wire", "data": 7},
src/main/resources/assets/redlogicslim/recipes/insulated_red_recolor.json:13:       {"item": "redlogicslim:insulated_wire", "data": 8},
src/main/resources/assets/redlogicslim/recipes/insulated_red_recolor.json:14:       {"item": "redlogicslim:insulated_wire", "data": 9},
src/main/resources/assets/redlogicslim/recipes/insulated_red_recolor.json:15:       {"item": "redlogicslim:insulated_wire", "data": 10},
src/main/resources/assets/redlogicslim/recipes/insulated_red_recolor.json:16:       {"item": "redlogicslim:insulated_wire", "data": 11},
src/main/resources/assets/redlogicslim/recipes/insulated_red_recolor.json:17:       {"item": "redlogicslim:insulated_wire", "data": 12},
src/main/resources/assets/redlogicslim/recipes/insulated_red_recolor.json:18:       {"item": "redlogicslim:insulated_wire", "data": 13},
src/main/resources/assets/redlogicslim/recipes/insulated_red_recolor.json:19:       {"item": "redlogicslim:insulated_wire", "data": 14},
src/main/resources/assets/redlogicslim/recipes/insulated_red_recolor.json:20:       {"item": "redlogicslim:insulated_wire", "data": 15}
src/main/resources/assets/redlogicslim/recipes/insulated_red_recolor.json:24:   "result": {"item": "redlogicslim:insulated_wire", "data": 14, "count": 1}
src/main/resources/assets/redlogicslim/recipes/insulated_white.json:6:     "R": {"item": "redlogicslim:red_ingot"}
src/main/resources/assets/redlogicslim/recipes/insulated_white.json:8:   "result": {"item": "redlogicslim:insulated_wire", "data": 0, "count": 12}
src/main/resources/assets/redlogicslim/recipes/insulated_white_recolor.json:5:       {"item": "redlogicslim:insulated_wire", "data": 0},
src/main/resources/assets/redlogicslim/recipes/insulated_white_recolor.json:6:       {"item": "redlogicslim:insulated_wire", "data": 1},
src/main/resources/assets/redlogicslim/recipes/insulated_white_recolor.json:7:       {"item": "redlogicslim:insulated_wire", "data": 2},
src/main/resources/assets/redlogicslim/recipes/insulated_white_recolor.json:8:       {"item": "redlogicslim:insulated_wire", "data": 3},
src/main/resources/assets/redlogicslim/recipes/insulated_white_recolor.json:9:       {"item": "redlogicslim:insulated_wire", "data": 4},
src/main/resources/assets/redlogicslim/recipes/insulated_white_recolor.json:10:       {"item": "redlogicslim:insulated_wire", "data": 5},
src/main/resources/assets/redlogicslim/recipes/insulated_white_recolor.json:11:       {"item": "redlogicslim:insulated_wire", "data": 6},
src/main/resources/assets/redlogicslim/recipes/insulated_white_recolor.json:12:       {"item": "redlogicslim:insulated_wire", "data": 7},
src/main/resources/assets/redlogicslim/recipes/insulated_white_recolor.json:13:       {"item": "redlogicslim:insulated_wire", "data": 8},
src/main/resources/assets/redlogicslim/recipes/insulated_white_recolor.json:14:       {"item": "redlogicslim:insulated_wire", "data": 9},
src/main/resources/assets/redlogicslim/recipes/insulated_white_recolor.json:15:       {"item": "redlogicslim:insulated_wire", "data": 10},
src/main/resources/assets/redlogicslim/recipes/insulated_white_recolor.json:16:       {"item": "redlogicslim:insulated_wire", "data": 11},
src/main/resources/assets/redlogicslim/recipes/insulated_white_recolor.json:17:       {"item": "redlogicslim:insulated_wire", "data": 12},
src/main/resources/assets/redlogicslim/recipes/insulated_white_recolor.json:18:       {"item": "redlogicslim:insulated_wire", "data": 13},
src/main/resources/assets/redlogicslim/recipes/insulated_white_recolor.json:19:       {"item": "redlogicslim:insulated_wire", "data": 14},
src/main/resources/assets/redlogicslim/recipes/insulated_white_recolor.json:20:       {"item": "redlogicslim:insulated_wire", "data": 15}
src/main/resources/assets/redlogicslim/recipes/insulated_white_recolor.json:24:   "result": {"item": "redlogicslim:insulated_wire", "data": 0, "count": 1}
src/main/resources/assets/redlogicslim/recipes/insulated_yellow.json:6:     "R": {"item": "redlogicslim:red_ingot"}
src/main/resources/assets/redlogicslim/recipes/insulated_yellow.json:8:   "result": {"item": "redlogicslim:insulated_wire", "data": 4, "count": 12}
src/main/resources/assets/redlogicslim/recipes/insulated_yellow_recolor.json:5:       {"item": "redlogicslim:insulated_wire", "data": 0},
src/main/resources/assets/redlogicslim/recipes/insulated_yellow_recolor.json:6:       {"item": "redlogicslim:insulated_wire", "data": 1},
src/main/resources/assets/redlogicslim/recipes/insulated_yellow_recolor.json:7:       {"item": "redlogicslim:insulated_wire", "data": 2},
src/main/resources/assets/redlogicslim/recipes/insulated_yellow_recolor.json:8:       {"item": "redlogicslim:insulated_wire", "data": 3},
src/main/resources/assets/redlogicslim/recipes/insulated_yellow_recolor.json:9:       {"item": "redlogicslim:insulated_wire", "data": 4},
src/main/resources/assets/redlogicslim/recipes/insulated_yellow_recolor.json:10:       {"item": "redlogicslim:insulated_wire", "data": 5},
src/main/resources/assets/redlogicslim/recipes/insulated_yellow_recolor.json:11:       {"item": "redlogicslim:insulated_wire", "data": 6},
src/main/resources/assets/redlogicslim/recipes/insulated_yellow_recolor.json:12:       {"item": "redlogicslim:insulated_wire", "data": 7},
src/main/resources/assets/redlogicslim/recipes/insulated_yellow_recolor.json:13:       {"item": "redlogicslim:insulated_wire", "data": 8},
src/main/resources/assets/redlogicslim/recipes/insulated_yellow_recolor.json:14:       {"item": "redlogicslim:insulated_wire", "data": 9},
src/main/resources/assets/redlogicslim/recipes/insulated_yellow_recolor.json:15:       {"item": "redlogicslim:insulated_wire", "data": 10},
src/main/resources/assets/redlogicslim/recipes/insulated_yellow_recolor.json:16:       {"item": "redlogicslim:insulated_wire", "data": 11},
src/main/resources/assets/redlogicslim/recipes/insulated_yellow_recolor.json:17:       {"item": "redlogicslim:insulated_wire", "data": 12},
src/main/resources/assets/redlogicslim/recipes/insulated_yellow_recolor.json:18:       {"item": "redlogicslim:insulated_wire", "data": 13},
src/main/resources/assets/redlogicslim/recipes/insulated_yellow_recolor.json:19:       {"item": "redlogicslim:insulated_wire", "data": 14},
src/main/resources/assets/redlogicslim/recipes/insulated_yellow_recolor.json:20:       {"item": "redlogicslim:insulated_wire", "data": 15}
src/main/resources/assets/redlogicslim/recipes/insulated_yellow_recolor.json:24:   "result": {"item": "redlogicslim:insulated_wire", "data": 4, "count": 1}
src/main/resources/assets/redlogicslim/recipes/pointer.json:17:       "item": "redlogicslim:plate"
src/main/resources/assets/redlogicslim/recipes/pointer.json:21:     "item": "redlogicslim:pointer",
src/main/resources/assets/redlogicslim/recipes/red_alloy_wire.json:4:   "key": {"r": {"item": "redlogicslim:red_ingot"}},
src/main/resources/assets/redlogicslim/recipes/red_alloy_wire.json:5:   "result": {"item": "redlogicslim:red_alloy_wire", "count": 12}
src/main/resources/assets/redlogicslim/recipes/red_iron_compound.json:8:   "result": {"item": "redlogicslim:red_iron_compound"}
src/main/resources/assets/redlogicslim/recipes/screwdriver.json:18:     "item": "redlogicslim:screwdriver",
~~~

## Sondas e testes

~~~text
src/test/python/phase1.py:12:     package = 'io/github/filipeleaalsilva/redlogicslim/'
src/test/python/phase1.py:19:         assert meta['modid'] == 'redlogicslim' and meta['dependencies'] == []
~~~

## modid / @Mod

~~~text
src/main/java/io/github/filipeleaalsilva/redlogicslim/RedLogicSlim.java:17: @Mod(modid = RedLogicSlim.ID, name = "RedLogic Slim", useMetadata = true,
src/main/java/io/github/filipeleaalsilva/redlogicslim/RedLogicSlim.java:19: @Mod.EventBusSubscriber(modid = RedLogicSlim.ID)
src/main/java/io/github/filipeleaalsilva/redlogicslim/RedLogicSlim.java:21:     public static final String ID = "redlogicslim";
src/main/java/io/github/filipeleaalsilva/redlogicslim/WireTicks.java:18: @Mod.EventBusSubscriber(modid = RedLogicSlim.ID)
src/main/java/io/github/filipeleaalsilva/redlogicslim/client/ClientEvents.java:30: @Mod.EventBusSubscriber(modid = RedLogicSlim.ID, value = Side.CLIENT)
src/main/resources/mcmod.info:3:     "modid": "redlogicslim",
~~~

## modid / nomes de registro / canal de rede

~~~text
src/main/java/io/github/filipeleaalsilva/redlogicslim/FaceBlock.java:35:         setRegistryName(RedLogicSlim.ID, "container");
src/main/java/io/github/filipeleaalsilva/redlogicslim/FaceBlock.java:228:             if (held.getItem() != RedLogicSlim.SCREWDRIVER) {
src/main/java/io/github/filipeleaalsilva/redlogicslim/FaceItem.java:22:         setRegistryName(RedLogicSlim.ID, name);
src/main/java/io/github/filipeleaalsilva/redlogicslim/FaceItem.java:23:         setTranslationKey(RedLogicSlim.ID + "." + name);
src/main/java/io/github/filipeleaalsilva/redlogicslim/FaceItem.java:69:             boolean fresh = world.getBlockState(pos).getBlock() != RedLogicSlim.CONTAINER;
src/main/java/io/github/filipeleaalsilva/redlogicslim/FaceItem.java:70:             if (fresh && !world.setBlockState(pos, RedLogicSlim.CONTAINER.getDefaultState(), 3)) {
src/main/java/io/github/filipeleaalsilva/redlogicslim/FaceItem.java:110:         if (world.getBlockState(pos).getBlock() != RedLogicSlim.CONTAINER) {
src/main/java/io/github/filipeleaalsilva/redlogicslim/FaceItem.java:111:             return world.mayPlace(RedLogicSlim.CONTAINER, pos, true, normal, player);
src/main/java/io/github/filipeleaalsilva/redlogicslim/FacePart.java:83:         if (type == GATE) return new ItemStack(RedLogicSlim.GATE, 1, gate.id);
src/main/java/io/github/filipeleaalsilva/redlogicslim/FacePart.java:84:         if (type == INSULATED) return new ItemStack(RedLogicSlim.INSULATED_WIRE, 1, color);
src/main/java/io/github/filipeleaalsilva/redlogicslim/FacePart.java:85:         return new ItemStack(type == RED_ALLOY ? RedLogicSlim.RED_ALLOY_WIRE : RedLogicSlim.PLACEHOLDER);
src/main/java/io/github/filipeleaalsilva/redlogicslim/GateNetwork.java:12:     private static final SimpleNetworkWrapper CHANNEL = NetworkRegistry.INSTANCE.newSimpleChannel(RedLogicSlim.ID);
src/main/java/io/github/filipeleaalsilva/redlogicslim/GateNetwork.java:53:                     || !world.isBlockLoaded(pos) || world.getBlockState(pos).getBlock() != RedLogicSlim.CONTAINER
src/main/java/io/github/filipeleaalsilva/redlogicslim/RedLogicSlim.java:20: public final class RedLogicSlim {
src/main/java/io/github/filipeleaalsilva/redlogicslim/Screwdriver.java:12:         setRegistryName(RedLogicSlim.ID, "screwdriver");
src/main/java/io/github/filipeleaalsilva/redlogicslim/Screwdriver.java:13:         setTranslationKey(RedLogicSlim.ID + ".screwdriver");
src/main/java/io/github/filipeleaalsilva/redlogicslim/WireTicks.java:218:             world.neighborChanged(dest, RedLogicSlim.CONTAINER, from);
src/main/java/io/github/filipeleaalsilva/redlogicslim/WireWorld.java:47:         return available(pos) && world.getBlockState(pos).getBlock() == RedLogicSlim.CONTAINER;
src/main/java/io/github/filipeleaalsilva/redlogicslim/WireWorld.java:187:         if (state.getBlock() == RedLogicSlim.CONTAINER || state.getBlock() == Blocks.AIR) return 0;
src/main/java/io/github/filipeleaalsilva/redlogicslim/WireWorld.java:197:                 if (other.getBlock() == RedLogicSlim.CONTAINER) continue;
src/main/java/io/github/filipeleaalsilva/redlogicslim/client/ClientEvents.java:43:         registerModel(RedLogicSlim.RED_IRON_COMPOUND);
src/main/java/io/github/filipeleaalsilva/redlogicslim/client/ClientEvents.java:44:         registerModel(RedLogicSlim.RED_INGOT);
src/main/java/io/github/filipeleaalsilva/redlogicslim/client/ClientEvents.java:45:         registerModel(RedLogicSlim.PLATE);
src/main/java/io/github/filipeleaalsilva/redlogicslim/client/ClientEvents.java:46:         registerModel(RedLogicSlim.CONDUCTIVE_PLATE);
src/main/java/io/github/filipeleaalsilva/redlogicslim/client/ClientEvents.java:47:         registerModel(RedLogicSlim.ANODE);
src/main/java/io/github/filipeleaalsilva/redlogicslim/client/ClientEvents.java:48:         registerModel(RedLogicSlim.POINTER);
src/main/java/io/github/filipeleaalsilva/redlogicslim/client/ClientEvents.java:49:         registerModel(RedLogicSlim.CATHODE);
src/main/java/io/github/filipeleaalsilva/redlogicslim/client/ClientEvents.java:50:         registerModel(RedLogicSlim.SCREWDRIVER);
src/main/java/io/github/filipeleaalsilva/redlogicslim/client/ClientEvents.java:51:         ModelBakery.registerItemVariants(RedLogicSlim.GATE);
src/main/java/io/github/filipeleaalsilva/redlogicslim/client/ClientEvents.java:52:         ModelLoader.setCustomMeshDefinition(RedLogicSlim.GATE, stack ->
src/main/java/io/github/filipeleaalsilva/redlogicslim/client/ClientEvents.java:54:         registerModel(RedLogicSlim.PLACEHOLDER);
src/main/java/io/github/filipeleaalsilva/redlogicslim/client/ClientEvents.java:55:         registerModel(RedLogicSlim.RED_ALLOY_WIRE);
src/main/java/io/github/filipeleaalsilva/redlogicslim/client/ClientEvents.java:56:         ModelBakery.registerItemVariants(RedLogicSlim.INSULATED_WIRE);
src/main/java/io/github/filipeleaalsilva/redlogicslim/client/ClientEvents.java:57:         ModelLoader.setCustomMeshDefinition(RedLogicSlim.INSULATED_WIRE, stack ->
src/main/java/io/github/filipeleaalsilva/redlogicslim/client/ClientEvents.java:62:         return new ModelResourceLocation(RedLogicSlim.ID + ":gate/" + meta, "inventory");
src/main/java/io/github/filipeleaalsilva/redlogicslim/client/ClientEvents.java:66:         return new ModelResourceLocation(RedLogicSlim.ID + ":insulated_wire/" + FacePart.COLORS.get(color), "inventory");
src/main/java/io/github/filipeleaalsilva/redlogicslim/client/ClientEvents.java:70:         return new ResourceLocation(RedLogicSlim.ID, "blocks/insulated/" + FacePart.COLORS.get(index / 2)
src/main/java/io/github/filipeleaalsilva/redlogicslim/client/ClientEvents.java:77:             event.getMap().registerSprite(new ResourceLocation(RedLogicSlim.ID, GateModel.ROOT + name));
src/main/java/io/github/filipeleaalsilva/redlogicslim/client/ClientEvents.java:90:         var block = new ModelResourceLocation(RedLogicSlim.CONTAINER.getRegistryName(), "normal");
src/main/java/io/github/filipeleaalsilva/redlogicslim/client/ClientEvents.java:91:         var item = new ModelResourceLocation(RedLogicSlim.RED_ALLOY_WIRE.getRegistryName(), "inventory");
src/main/java/io/github/filipeleaalsilva/redlogicslim/client/ClientEvents.java:93:         var wire = atlas.getAtlasSprite(RedLogicSlim.ID + ":blocks/redalloy");
src/main/java/io/github/filipeleaalsilva/redlogicslim/client/ClientEvents.java:100:         var base = atlas.getAtlasSprite(RedLogicSlim.ID + ":" + GateModel.ROOT + "base");
src/main/java/io/github/filipeleaalsilva/redlogicslim/client/ClientEvents.java:130:         }, RedLogicSlim.CONTAINER);
src/main/java/io/github/filipeleaalsilva/redlogicslim/client/ClientEvents.java:135:         event.getItemColors().registerItemColorHandler((stack, tint) -> 0xC80000, RedLogicSlim.RED_ALLOY_WIRE);
src/main/java/io/github/filipeleaalsilva/redlogicslim/client/GateModel.java:46:                 new ResourceLocation(RedLogicSlim.ID, "textures/" + path));
src/main/java/io/github/filipeleaalsilva/redlogicslim/client/GateModel.java:51:         String root = RedLogicSlim.ID + ":" + ROOT;
~~~

## Referências indiretas

- Registros: FaceBlock, FaceItem, Screwdriver e material() usam RedLogicSlim.ID ou ID.
- Canal: GateNetwork usa ID.
- Creative tab: CreativeTabs.REDSTONE permanece igual; não há ID próprio.
- Logger: WireTicks usa ID. Comando: SignalCommand.getName() usa ID.
