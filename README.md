# RedLogic Slim

Mod de circuitos para Minecraft 1.12.2. O GATE 6B oferece 14 portões, fios de liga vermelha e fios isolados em 16 cores, montáveis nas seis faces, com curvas, remoção por peça e integração com redstone vanilla. O container é próprio. Não exige ForgeMultipart, CodeChickenLib, MrTJPCore ou Project Red.

## Instalação

1. Prepare Minecraft 1.12.2 com Cleanroom 0.6.x e **Java 25**. A versão testada foi 0.6.13-alpha.
2. Faça backup do mundo e feche o jogo e o servidor. Mantenha uma única versão do RedLogic Slim na pasta `mods` de cada instalação. Use `redlogicslim-0.6.0-alpha.2.jar` no cliente e no servidor.
3. Abra o mundo. Procure o fio na aba Redstone ou use `/give @p redlogicslim:red_alloy_wire 64`. Com permissão de operador de nível 2 ou superior, mire no fio e execute `/redlogicslim signal` para consultar sinal interno, potência vanilla e face de apoio.

## Como jogar

Cerque um lingote de ferro com oito pós de redstone para produzir o composto. Funda o composto para obter um lingote de liga vermelha. Três lingotes em coluna rendem 12 fios. Uma pedra na fornalha rende duas placas. Aplique os fios sobre apoios sólidos e quebre apenas a face desejada. Uma fonte de nível 15 alimenta até 255 fios em sequência, incluindo o primeiro.

Para produzir 12 fios isolados, preencha a coluna do meio com três lingotes de liga vermelha e as laterais com seis lãs da mesma cor. Um fio isolado e um corante mudam a cor de uma unidade. Cores diferentes só se comunicam por uma ponte de liga vermelha. O isolado não recebe nem fornece potência pelo apoio. O comando de operador também mostra tipo e cor.

Na aba Redstone, escolha OR, NOR, NOT, AND ou NAND. A frente no piso com rotação 0 aponta para o norte. Cada um desses cinco tem modelo 3D e ícone próprio. Use a chave de fenda para girar e agache ao usar para mudar as entradas habilitadas (saídas no NOT). Esses cinco portões usam atraso de dois ticks de jogo. Mire na placa com `/redlogicslim signal` para consultar tipo, orientação, configuração, entradas, saídas e prazo.

O Pulse Former emite um pulso de dois ticks na subida. Clique no Repeater sem a chave para selecionar de 2 a 256 ticks. O RS Latch memoriza o lado acionado e tem quatro configurações. O Toggle Latch alterna com uma subida isolada ou clique sem chave. Consulte `/redlogicslim signal` para conferir memória, atraso e prazo pendente.

O Randomizer mostra o sorteio em três chips amarelos. Timer e Sequencer têm ponteiros animados. O ponteiro do Counter acompanha o valor em passos de um grau. Clique sem a chave no Timer ou Sequencer para ajustar o intervalo, ou no Counter para ajustar máximo e passos. Os botões enviam cada alteração ao servidor. Esc fecha a tela. Como operador, mire na placa e use `/redlogicslim set max 80` para ajustar o ciclo do Timer ou o passo do Sequencer em ticks. O Counter aceita `max`, `incr`, `decr` e `valor`. Consulte o [roteiro](docs/tests-phase5.md) e o [relatório do GATE 5C](docs/phase5c-report.md).

### Comparator

Use a placa de meta 26. A traseira lê o nível A de um fio, inventário ou outra fonte. Pode ler um inventário ou uma moldura através de um cubo normal quando a potência recebida é inferior a 15. B é o maior nível entre os lados. No modo comparação, A passa quando A ≥ B. Caso contrário a saída fica em zero. Use a chave agachado para alternar para subtração, que entrega A − B com mínimo zero. A saída muda após dois ticks. O chip indica a previsão e a tocha indica a saída publicada.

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

## Diagnóstico de operador

- `/redlogicslim signal` consulta a peça mirada. No Comparator, confira A, B e `analog` para a saída de 0 a 15.
- `/redlogicslim set <campo> <valor>` altera o portão mirado conforme os campos descritos acima.
- `/redlogicslim stats` mostra totais acumulados no processo do servidor. `rounds` conta rodadas, `signals` conta sinais alterados, `external` conta avisos externos, `elapsedNs` soma o tempo registrado em nanossegundos e `debug` informa se o log está ativo.
- Para detalhar cada rodada em `debug.log`, inicie a JVM do servidor com `-Dredlogicslim.debug=true`. Em jogo local, use a JVM do cliente. Por padrão está desligado. Deixe ligado apenas para diagnóstico. O custo observado foi de **cerca de 150 µs por vencimento isolado** na bancada da Fase 5, sujeito a variação. Veja a [comparação do 6A](docs/phase6a-report.md).

## Limitações

- O container aceita apenas peças Slim, sem microblocos ou outras partes ForgeMultipart. A peça de teste antiga continua registrada, oculta no criativo.
- A poeira fornece potência comum, inclusive nível 15. O mod processa as mudanças no fim do tick do mundo. Reações podem chegar na rodada seguinte.
- Muitas lâmpadas mudando juntas podem causar picos de tempo no servidor. Não há orçamento de processamento por rodada.
- Os ensaios com Fugue e Scalar usaram ambientes isolados. A combinação completa de mods do usuário permanece sem validação nesta versão.
- A receita do Randomizer usa pó de glowstone no lugar do chip de silício energizado. O Sequencer acompanha a hora do mundo e fica constante com o ciclo do dia congelado.

Consulte o [relatório](docs/phase6-report.md), o [roteiro manual](docs/tests-phase6.md) e o [inventário de recursos](ASSETS.md).

## Compilar no Windows

Instale um **JDK 25**. O arquivo `gradle.properties` fixa a JVM do daemon do Gradle em `C:/Program Files/Eclipse Adoptium/jdk-25.0.5.10002-hotspot`. Se o JDK estiver em outro diretório, ajuste `org.gradle.java.home` para a raiz da instalação, sem `bin`. Use barras normais e deixe o valor sem aspas.

Para iniciar também o wrapper com Java 25, configure `JAVA_HOME` na sessão do PowerShell e execute na raiz do projeto

```powershell
$env:JAVA_HOME = 'C:\Program Files\Eclipse Adoptium\jdk-25.0.5.10002-hotspot'
.\gradlew.bat --version
.\gradlew.bat build
```

Confira se `Launcher JVM` e `Daemon JVM` indicam o JDK 25. Sem `JAVA_HOME`, o wrapper procura `java` no `PATH`. O daemon continua usando `org.gradle.java.home`. Se o caminho fixado estiver incorreto, alterar só `JAVA_HOME` não resolve. Para substituir o caminho apenas nesta execução, use `.\gradlew.bat "-Dorg.gradle.java.home=$env:JAVA_HOME" build` com `JAVA_HOME` apontando para o JDK 25.

O JAR reobfuscado fica em `build/libs/`. Use o arquivo sem o sufixo `-dev`. Consulte o [relatório da Fase 1](docs/phase1-report.md) para os testes de carregamento.
