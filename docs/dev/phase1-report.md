> Nota de nomenclatura — identificadores e nomes de artefatos históricos foram normalizados para SlimGates. Os hashes e resultados históricos permanecem os registrados nas fases.

# SlimGates — Fase 1

## Fechamento da Fase 1 — GATE 1.7

**Artefato final** — `build/libs/slimgates-0.1.0-alpha.9.jar`, 80.054 bytes. SHA-256 `8F5A39FD18F9284BD58CF9BB1D58606D112426C7ED1C8DE089F34E186E3D6339`. As seções numeradas abaixo registram versões intermediárias e decisões na ordem em que foram tomadas.

### Escopo entregue

- Minecraft 1.12.2, Java 25, RetroFuturaGradle, modid `slimgates`. Container próprio de seis faces com suporte, seleção, quebra individual, drops, NBT e sincronização. Composto, lingote, placa e fio com receitas. Placeholder mantido para testes.
- Red Alloy com ligações retas, internas e de canto, sinal de 0 a 255, potência forte no apoio, saída fraca por direção e notificações externas agrupadas. Modelo baked com cache e snapshot imutável. Cor atualizada também quando a potência vanilla não muda.
- `/slimgates signal` usa o raytrace do servidor e o subHit da peça. Exige jogador com nível de permissão 2 e, no dedicado, entrada na lista de operadores. Sem referência a classes do cliente no comando.
- Diferenças para o original incluem container Java independente de multipart, render por quads, leitura de poeira como fonte comum, filtro de retorno sem reflexão e estabilização no fim do tick por mundo. Uma reação durante a entrega entra na rodada seguinte. O teste preserva o caso original de poeira 15 → 14 interno → 1 vanilla. O mod usa 15 → 255 → 15.
- A fila de prazos para portões permanece apenas como interface. Nenhum portão funcional ou fio isolado nesta fase.

### Evidências de validação

**Humana.** O usuário aprovou os GATEs anteriores, enviou capturas dos itens e do container, concluiu a validação visual da 1.4/1.6 e confirmou testes de borda de chunk e poeira mista na 1.5. Não foram fornecidas medições humanas de desempenho.

**Automatizada.** 24 testes JUnit passaram, sem falhas ou omissões. Cobrem regras de face e suporte, vizinhanças em mundo falso, forma e cor, grafos, queda, fontes concorrentes, FORCE e potência direcional. Os relatos históricos distinguem os testes por comando, jogador simulado e cliente conectado. Na 1.7 o dedicado e o cliente usaram Cleanroom 0.6.13-alpha, Zulu Java 25 e os arquivos `+Fugue-0.24.4.jar` e `Scalar Legacy-1.0.1.jar`. O handshake indica `scalar@1.0.0` apesar do nome do arquivo. Sem diferença funcional observada no circuito de quatro fios em relação ao teste anterior. O servidor negou o comando sem OP. Após conceder OP, o terceiro fio reportou `signal=0 vanilla=0 face=down`, depois `signal=253 vanilla=15 face=down` e novamente zero. A lâmpada na ponta passou nos dois testforblock. O auxiliar do cliente só envia comandos e lê o estado. O servidor deste ensaio usa apenas o mod e as duas dependências ambientais na raiz de mods.

**Ociosidade.** A busca `git grep -n -E "ITickable|extends TileEntity|pending.remove|batch != null|Phase.END" -- src/main/java` encontra só FaceTile como subclasse de TileEntity e nenhuma referência a ITickable. Em WireTicks.tick há o filtro de lado/fase e uma retirada no IdentityHashMap. Se a fila está vazia, não chama flush, não percorre tiles, não mede e não registra rodada. A verificação do bytecode também rejeita referências a ITickable.

### Medição das rodadas

Servidor dedicado isolado de mundo plano em Windows 11 x64, heap máximo 2 GiB, sem spark, sem jogador conectado. O comando do console coloca ou retira um bloco de redstone por vez. Foram oito alternâncias de aquecimento por cenário e 40 medidas, com 250 ms de intervalo solicitado. No anel, fontes nos cantos opostos, liga A, liga B, desliga A, desliga B. Na grade, liga as quatro em sequência e desliga na mesma ordem. Linha de consumidores com uma lâmpada lateral a cada dois fios. Os testes de alcance confirmaram 1 no fim da linha de 255, 177 no extremo oposto do anel e 217 no da grade com uma fonte.

O log DEBUG de `slimgates` registra `dim`, `tick`, `signals`, `external`, `elapsedNs`, `solveNs` e `notifyNs`. O total cobre a entrada em flush até o fim das entregas. Cálculo inclui montagem das sementes e WireSignal.settle. Avisos somam exclusivamente os intervalos em torno de cada world.neighborChanged. O restante inclui publicação, sincronização, comparação, deduplicação e filtragem. O intervalo não inclui a escrita da linha de log nem trabalho agendado para ticks posteriores.

[Rodadas da alpha.9](../phase1-rounds.csv), em ms por rodada, p95 pela posição ⌈0,95 × n⌉ na série ordenada. Cada janela contém exatamente 40 rodadas, sem excluir picos dentro dela.

| Montagem | Slots alterados | Avisos | Média | Máximo | p95 | Média cálculo | Média avisos |
|---|---|---|---:|---:|---:|---:|---:|
| Linha de 255 | 255 | 255–256 | 0,986 | 2,340 | 1,485 | 0,435 | 0,016 |
| Anel 40×40, 156 fios | 77 ou 156 | 69–70 ou 156–157 | 0,434 | 3,127 | 0,539 | 0,191 | 0,005 |
| Grade 20×20, 400 fios | 100, 190 ou 400 | 59–60, 171–172 ou 400–401 | 0,836 | 1,686 | 1,588 | 0,578 | 0,006 |
| 100 fios e 50 lâmpadas | 100 | 150–151 | 32,625 | 87,807 | 68,599 | 0,182 | 32,282 |
| Apenas ligar, 20 rodadas | 100 | 151 | 64,781 | 87,807 | 68,751 | 0,124 | 64,485 |
| Apenas desligar, 20 rodadas | 100 | 150 | 0,468 | 2,516 | 0,602 | 0,240 | 0,079 |

O pico de 67,600 ms veio da [primeira série na alpha.8](../phase1-bench.csv), antes de separar os tempos. Naquela série, substituir as 50 lâmpadas por pedras manteve a quantidade de avisos e reduziu o p95 de 64,582 para 0,967 ms. Na repetição final, as 20 ativações passaram de 5 ms, nenhuma outra alternância medida passou. Fora das janelas, a montagem inicial da linha custou 10,913 ms com zero sinais alterados, e a primeira ativação das lâmpadas no aquecimento chegou a 114,756 ms.

### Lâmpadas e linha de base vanilla

O [CSV por alternância](../phase1-ticks.csv) contém 200 medições em outra execução da alpha.9. Um auxiliar de teste trocou o bloco de redstone por ar e vice-versa no START do tick do servidor, sempre na mesma posição. A linha tem 100 posições sobre pedra, uma lâmpada a cada duas, começando na primeira. Os cinco cenários reutilizaram as mesmas coordenadas no mesmo mundo. Em cada cenário foram descartadas oito alternâncias iniciais e medidas 20 ativações e 20 desativações. Intervalo de dez ticks, ou 19 com repetidores.

Um agente Java temporário mediu de entrada a retorno de `MinecraftServer.tick` e `World.checkLight` e delimitou a janela de `WireTicks.flush`. Os nomes SRG dos métodos vanilla são `func_71217_p` e `func_175664_x`. Esses auxiliares não fazem parte do JAR. T0 é o tick da troca. T1 a T8 são os **oito ticks completos seguintes**, sem T0. Os tempos incluem o trabalho de servidor e a instrumentação dentro do tick, excluindo a espera entre ticks. Não descontamos ticks ociosos nem descartamos outliers. Luz é tempo inclusivo dentro das chamadas a checkLight, não uma medição de toda atividade gráfica ou de cada operação interna da engine. Intervalos aninhados não devem ser somados. Como a série é separada do teste de rodadas, seus máximos e médias podem diferir.

**O mesmo layout não gera a mesma carga.** Na troca direta por 100 poeiras, os primeiros 15 trechos receberam energia e nenhuma das 50 lâmpadas laterais acendeu. A reta de poeira em 1.12.2 não emite lateralmente para essas lâmpadas. Para a comparação funcional, baixamos todas as lâmpadas um bloco, ao lado das pedras de apoio. A poeira direta então acendeu oito. Para acender 50, substituímos sete posições de poeira por repetidores de atraso mínimo nos índices 15, 29, 43, 57, 71, 85 e 99, contando de zero. O último fica depois da última lâmpada. Os 93 trechos de poeira receberam energia. A mesma linha rebaixada foi medida com Red Alloy sem repetidores.

#### Ligar

Milissegundos por ativação. A coluna fonte mede a chamada setBlockState e inclui a propagação síncrona da poeira. O Red Alloy processa a fila depois dessa chamada, dentro de T0. Por isso a comparação principal usa ticks completos.

| Caso | Acesas em T0 → final | Fonte média | T0 média | T0 máximo | T0 p95 | Luz média T0 | Última acesa |
|---|---:|---:|---:|---:|---:|---:|---|
| Red Alloy original | 50 → 50 | 0,095 | 67,524 | 108,608 | 67,267 | 66,586 | T0 |
| Poeira original | 0 → 0 | 0,370 | 0,483 | 0,719 | 0,716 | 0,002 | nenhuma |
| Red Alloy rebaixado | 50 → 50 | 0,105 | 66,232 | 77,517 | 70,226 | 64,954 | T0 |
| Poeira rebaixada | 8 → 8 | 11,482 | 12,040 | 20,855 | 15,477 | 11,212 | T0 |
| Poeira rebaixada com repetidores | 8 → 50 | 10,931 | 11,006 | 12,457 | 12,035 | 10,645 | T11 |

No Red Alloy original, a rodada ao ligar durou em média 67,095 ms. O cálculo consumiu 0,134 ms e as chamadas externas 66,715 ms. **Dentro da rodada, checkLight consumiu 66,586 ms**. O ensaio registra a luz dentro de flush, sem atribuí-la a um receptor específico. No arranjo rebaixado com repetidores, T0 a T16 somaram em média 50,706 ms ao ligar (máximo 61,615, p95 60,291). Esse tempo de processamento distribuiu-se por vários ticks, com maior latência até acender a última lâmpada.

#### Desligar

| Caso | T0 médio | Σ T1–T8 média | Σ máximo | Σ p95 | Luz média T1–T8 | Última apagada |
|---|---:|---:|---:|---:|---:|---|
| Red Alloy original | 0,700 | 153,342 | 158,043 | 157,310 | 152,615 | T4 |
| Poeira original | 1,989 | 1,054 | 2,564 | 1,843 | 0,000 | já apagadas |
| Red Alloy rebaixado | 1,084 | 154,919 | 176,770 | 160,629 | 154,112 | T4 |
| Poeira rebaixada | 1,346 | 28,782 | 203,635 | 30,451 | 18,756 | T3 |
| Poeira rebaixada com repetidores | 1,329 | 49,291 | 54,123 | 51,965 | 43,182 | T15 |

Médias de tempo total do servidor por tick após remover a fonte, em ms.

| Caso | T1 | T2 | T3 | T4 | T5 | T6 | T7 | T8 |
|---|---:|---:|---:|---:|---:|---:|---:|---:|
| Red Alloy original | 0,077 | 0,075 | 0,077 | 152,964 | 0,095 | 0,024 | 0,016 | 0,015 |
| Poeira original | 0,135 | 0,120 | 0,133 | 0,171 | 0,121 | 0,134 | 0,122 | 0,119 |
| Red Alloy rebaixado | 0,079 | 0,087 | 0,079 | 154,520 | 0,092 | 0,027 | 0,018 | 0,016 |
| Poeira rebaixada | 0,086 | 0,086 | 18,944 | 7,148 | 0,766 | 0,591 | 0,583 | 0,578 |
| Poeira com repetidores | 1,406 | 0,080 | 17,265 | 0,080 | 14,990 | 0,082 | 15,302 | 0,085 |

A poeira recebe a troca no START, antes de avançar o tempo do mundo, e o Red Alloy avisa ao fim do tick. Isso explica T3 e T4 para o atraso vanilla. O custo da série com repetidores continua após T8. T0 a T16 somaram 112,718 ms em média ao desligar (máximo 117,500, p95 116,997). O máximo de 203,635 ms da poeira rebaixada inclui um pico fora da troca das lâmpadas. Não foi determinada a causa desse pico.

### Diagnóstico e proposta

O gargalo observado foi atualizar a iluminação de 50 lâmpadas juntas. Na montagem original, o servidor ultrapassou 50 ms ao acender e voltou a ultrapassar esse intervalo quatro ticks após desligar. Medir somente a fila de sinais omitiria o maior pico. Em WireSignal.settle o custo depende das visitas e das arestas percorridas. Numa linha simples de N fios com uma frente de subida, o trabalho é linear em N. Na queda há revisitas e recomposição. As medições não sustentam atribuir um custo quadrático ao cálculo ou extrapolar para redes arbitrárias.

**Proposta para avaliação futura, sem implementação.** Se houver necessidade de limitar picos, testar em ramo experimental um orçamento de 5 ms para entregar avisos externos por mundo, preservando a publicação atômica do sinal e carregando destinos pendentes para o tick seguinte. Uma chamada individual pode ultrapassar o orçamento. Escalonar avisos altera a simultaneidade dos consumidores, pode afetar pulsos e não controla diretamente o desligamento vanilla já agendado. Antes de adotar, comparar a paridade e os oito ticks seguintes. A versão entregue mantém todas as notificações na rodada, sem teto e sem otimização.

### Auditoria do artefato e procedência

A [listagem completa](../phase1-jar.txt) tem 47 arquivos. As 27 classes major 69 estão em `io.github.filipeleaalsilva_svg.slimgates` ou no subpacote client. ZIP íntegro, `mcmod.info` com `dependencies: []`, NOTICE.md e LICENSE-ProjectRed.md iguais aos da raiz. Não há testes, auxiliares de medição, classes externas, JARs internos ou Scala. Os hashes do artefato reobfuscado, do cliente e dos dedicados coincidiram.

O [inventário de assets](../ASSETS.md) registra quatro texturas Project Red/MIT, nenhuma recolorida em disco, uma renomeada e zero OBJ. As quatro conferem byte a byte com a referência. Nenhum sprite do Minecraft está no JAR.

Não incorporei trechos de ForgeMultipart, CodeChickenLib ou MrTJPCore. A CCL serviu para conferir a tabela de rotações. Revisei os caminhos históricos de src, busquei referências a esses pacotes em src e build.gradle e comparei os arquivos binários com os JARs locais de referência e o cliente vanilla. Não encontrei código importado dessas bibliotecas. A comparação binária verifica arquivos inteiros. A conclusão sobre trechos também se baseia na revisão da implementação e na procedência registrada.

### Como conferir e o que falta

Após o [build com JDK 25](../README.md), o comando abaixo lista o JAR, valida seus metadados e recalcula as estatísticas dos CSVs com Python 3.10 ou superior. Os CSVs contêm tempos em ns. A execução não inicia o jogo.

```powershell
python -B src/test/python/phase1.py build/libs/slimgates-0.1.0-alpha.9.jar
```

Nos dados de ticks, `alloy` e `dust` usam lâmpadas laterais. `lowerAlloy`, `lowerDust` e `repeat` usam lâmpadas rebaixadas. As sequências pares ligam, as ímpares desligam. Os campos de rodada ficam vazios para vanilla. Os logs originais locais ficam em run/server9, run/serverdiag2, run/serverjoin9 e run/preview9, ignorados pelo Git.

Pendências de validação incluem o modpack Enigmatica completo, dois jogadores humanos simultâneos e repetição em hardware diferente. Os números medidos aqui não caracterizam todos os mundos. O roteiro de regressão está em [tests-phase1.md](tests-phase1.md). A Fase 1 termina neste GATE. A Fase 2 não foi iniciada.

## Histórico dos GATEs anteriores

## 1.1 — Build e GATE de carregamento

Em 12/12/2026, o JAR de teste compilado com Java 25 carregou no cliente e no servidor dedicado do **Cleanroom 0.6.13-alpha**, Minecraft 1.12.2. Os logs indicam FML 14.23.5.2864 e Zulu Java 25 em ambos. Nenhuma rejeição de bytecode pelo ASM ou scanner. A etapa 1.2 aguarda autorização.

### Build e artefato

- Branch `fase-1`. Gradle Wrapper 9.7.0, RetroFuturaGradle 2.0.3, MCP stable 39. Launcher e daemon do Gradle em Temurin 25.0.5.1, toolchain 25 e release 25 para o mod. Apontar JAVA_HOME para o JDK 25 e executar `.\gradlew.bat build`. Neste computador o java no PATH é 8, por isso também usei javap pelo caminho do JAVA_HOME.
- `build/libs/slimgates-0.1.0-alpha.1.jar`, saída de reobfJar, **7.972 bytes**. SHA-256 `18E22B5513A41C1ADA05F7B7679CB77B7C1DC8FC386F04DD5FF712B7C5A6134A`. Conferi o mesmo hash nas duas instalações de teste. A variante -dev não foi usada.
- `javap -verbose -classpath build/libs/slimgates-0.1.0-alpha.1.jar io.github.filipeleaalsilva_svg.slimgates.SlimGates io.github.filipeleaalsilva_svg.slimgates.client.TestModels` confirmou **major 69 nas duas classes** e referências remapeadas, por exemplo Block.func_149663_c. TestModels é exclusiva do cliente.
- Conferi integridade ZIP, lista de classes, JSONs, mcmod.info com dependencies vazio e versão expandida, NOTICE.md e LICENSE-ProjectRed.md idênticos aos arquivos da raiz. Não há Scala ou Jabel no mod. Os modelos usam recursos vanilla. Ainda não há testes JUnit, a tarefa test retornou NO-SOURCE.

### JVM do Gradle na Fase 1

`gradle.properties` fixa `org.gradle.java.home=C:/Program Files/Eclipse Adoptium/jdk-25.0.5.10002-hotspot`. O [README](../README.md) explica como ajustar o caminho local e configurar `JAVA_HOME` para o wrapper.

O build passou com `JAVA_HOME` no JDK 25 e também sem a variável. No segundo teste o launcher iniciou com Java 8 do PATH e o daemon usou o JDK 25 da propriedade. Forcei a execução de compileJava e reobfJar nesse cenário e o SHA-256 permaneceu idêntico ao do GATE.

### Execução

O mesmo JAR registrou `slimgates:test_block`, seu ItemBlock e `slimgates:test_item`. O evento FMLLoadCompleteEvent registrou os dois nomes nos logs de ambos os lados.

| Ambiente isolado | Procedimento e resultado |
|---|---|
| Servidor dedicado | ServerLaunchWrapper, nogui, mundo de teste plano em loopback. Sem outros mods na pasta mods, confirmação de ausência de Fugue/Scalar desativada apenas no teste. FML carregou 12 mods contando componentes internos. Chegou a Done. setblock e testforblock confirmaram o bloco em −488, 75, −138. Encerramento por stop com salvamento. |
| Cliente | Cópia de config e mods da instância PrismLauncher `1.12.2` indicada pelo usuário. Inicialização direta via Foundation com o Cleanroom do cache local, dispensando o relauncher. Fugue 0.24.4 e Scalar Legacy 1.0.1 presentes. FML carregou 14 mods contando componentes internos. |

Logs locais ignorados pelo Git em `run/build-log.txt`, `run/javap.txt`, `run/prism/console.log` e `run/server/console.log`. Os testes cobrem carregamento e registro. Não houve conexão multiplayer, inspeção visual em mundo, teste de receitas ou execução do Enigmatica 2 Expert Extended completo. A instância original foi preservada.

### Falhas e ajustes

- A primeira tentativa offline parou na resolução do Fernflower. O build com resolução normal passou. Gradle indica uso de APIs obsoletas para a versão 10.
- O primeiro início sem mods auxiliares pediu confirmação para Fugue/Scalar. A primeira colocação em 0, 75, 0 falhou fora da região carregada. Repeti junto ao spawn do mundo de teste. O aviso de versão do FML foi resolvido gerando version.properties com a mesma versão de mcmod.info.
- O cliente inicial carregou o mod, mas houve erro nativo do narrador do Windows com text2speech 1.11.3 e DLL 1.10.3. Com biblioteca e DLL 1.10.3, o log confirmou o carregamento do narrador x64 e a entrada de SlimTest no mundo local.

O GATE 1.1 foi aprovado com release 25. O README e a propriedade org.gradle.java.home foram reconferidos na etapa 1.2.

## 1.2 — Materiais

Substituí os registros provisórios por red_iron_compound, red_ingot e plate. A receita JSON usa oito redstones ao redor de uma barra de ferro. O lingote é registrado como ingotRedAlloy. As fundições via GameRegistry têm XP zero. As três texturas vieram de `reference/projectred-1.12.x/resources/assets/projectred/textures/items/base/`, com red_iron_comp renomeado para red_iron_compound no destino. Avisos MIT incluídos.

Build aprovado, `slimgates-0.1.0-alpha.2.jar` com 21.137 bytes. Conferi os PNGs byte a byte, modelos, nomes em en_us e pt_br e grade JSON no JAR. Cliente isolado da instância 1.12.2 e dedicado carregaram em Cleanroom 0.6.13-alpha com Java 25. Nas fornalhas criadas por comando faltava CookTimeTotal no primeiro teste. Com o campo inicializado em 200, blockdata e testforblock confirmaram 1 composto → 1 lingote e 1 pedra → 2 placas no slot de saída. Não testei manualmente a bancada, o dicionário de minérios com outro mod ou a aparência no inventário. Ainda sem JUnit nesta etapa.

A captura enviada pelo usuário mostra os três ícones na aba Redstone e na barra rápida. A etapa seguinte confirmou o registro de ingotRedAlloy consultando o OreDictionary no dedicado.

## 1.3 — GATE do container

**Entrega.** FaceBlock não cúbico e FaceTile sem ITickable. Cada slot usa uma face EnumFacing e uma FacePart com tipo, cor, rotação, shape e prazo. A máscara de ocupação é reconstruída na leitura do NBT. A interface PartScheduler reserva o contrato de agendamento por mundo, sem fila ativa nesta etapa. Só existe o tipo provisório 0. Ele usa suporte de fio e placas vermelhas em JSON multipart vanilla. Ainda não há conexões, propagação ou render de fio.

FaceItem testa a própria célula quando o impacto permite e depois a deslocada. Valida apoio, permissão, ocupação e colisão antes de consumir. O raytrace testa caixas por slot e preserva o primeiro índice em empate. O destaque e o pick leem subHit. Ativação de mão vazia e quebra recalculam o raio a partir do jogador. A sincronização inicial usa getUpdateTag. Mudanças pedem atualização com flag 2, aproveitando a deduplicação por posição em PlayerChunkMapEntry. O pacote leva a ocupação completa ao fim do lote.

**Build.** Gradle build passou. Artefato slimgates-0.1.0-alpha.3.jar de 38.681 bytes. Conferi os JSONs e as nove classes major 69. SHA-256 DEF307C61CF97A27D848085EF7B9CEAD00F8B8987F4D89368AE4177B68E36415 idêntico no build, no cliente e no dedicado. Os auxiliares temporários de teste ficaram separados do JAR e do Git.

**JUnit 4.13.2.** Antes da integração e novamente no build final, os três testes de FaceRulesTest passaram sem erros ou omissões. Cobrem 24 tangentes, rotações e inversas, 64 máscaras de ocupação, índices inválidos, faces sólidas, lista de exceções e regra do vidro para portões. A tabela foi conferida com Rotation.sideRotMap no JAR CodeChickenLib de referência.

**Teste no jogo.** Cleanroom 0.6.13-alpha, Java 25, mundos isolados. O log local run/server3/placement.log registrou 28 verificações positivas com auxiliar de teste. No dedicado, FakePlayer acionou o item nas seis direções, inclusive com destino na própria célula. Verifiquei consumo, duplicata, pick e raio de cada face, perda do apoio sul, remoção seletiva ao mirar o norte, dois drops no total dessas duas remoções, remoção da última peça e recolocação em Criativo sem consumo. Os impactos simulados permitem exercitar até a face que ficaria inacessível entre seis cubos sólidos.

Após salvar e reiniciar, o servidor recuperou máscara 63 e prazo −1 na face superior. O cliente SlimTest da cópia da instância Prism 1.12.2 entrou pelo endereço local do dedicado. Em (193,8,235), o cliente registrou máscara 63 ao entrar e 53 após remoção dos apoios sul e superior, sem reconexão. Evidências em run/server3/console.log e run/prism3/console.log. A transição observada não mede a quantidade de pacotes na rede. Servidor de teste restrito a loopback com perfil local, encerrado após a verificação.

**Falhas encontradas.** No ensaio inicial, ajustar a rotação da cabeça do FakePlayer foi necessário para apontar ao norte. A leitura de SPacketUpdateTileEntity.getNbtCompound no dedicado gerou NoSuchMethodError no auxiliar, pois o método só existe no cliente. Marquei onDataPacket como exclusivo de cliente e validei o recebimento no cliente conectado. A primeira contagem de drops incluía sobras de execuções anteriores. O teste passou a comparar quantidades antes e depois.

**Pendente no GATE.** Não validei visualmente o contorno, a legibilidade da face indicada com mão vazia ou a quebra manual com o mouse. Não executei o modpack Enigmatica completo nem um teste com dois jogadores humanos. Ver [roteiro manual](tests-phase1.md). A etapa 1.4 aguarda aprovação.

## 1.4 — Red Alloy e topologia

GATE 1.3 aprovado. As capturas do usuário mostram placas em piso, parede e teto, destaque de uma face e resposta east ao clique vazio. A ordem aprovada passa de 1.4 a 1.6 e adia a propagação.

Mantive placeholder no tipo 0 e registrei red_alloy_wire no tipo 1. A receita usa três red_ingot próprios na vertical para 12 fios. O PNG em textures/blocks/redalloy.png confere byte a byte com resources/assets/projectred/textures/blocks/integration/redalloy.png da referência. A textura original e o aviso MIT acompanham o JAR.

Connections.resolve é uma consulta pura em Connections.View. O placeholder representa um portão com quatro lados habilitados, permite apoio em vidro e aceita fios. Não liga a outro placeholder. As ligações internas são independentes, a reta tem prioridade externa e o fio desenha o canto com portão. Entre fios, o menor índice de face desenha a extensão. WireWorld consulta somente posições carregadas, testa a célula, seis vizinhas e doze diagonais de aresta. As máscaras são recalculadas no servidor e enviadas nos dados de sincronização, sem gravação no NBT persistente.

Build e 11 testes JUnit passaram. O primeiro ensaio no dedicado mostrou uma diagonal obsoleta ao substituir o bloco inteiro por ar. Acrescentei atualização em breakBlock. No reteste em Cleanroom 0.6.13-alpha com Java 25, o auxiliar temporário registrou 25 verificações positivas com jogador simulado, incluindo bloqueio e reabertura, remoção diagonal, reta, interna, apoio removido, placeholder, corte e reposição no anel. Após reiniciar o dedicado, as máscaras da curva e do contato com o placeholder foram reconstruídas. Logs locais em run/server4/placement.log e run/server4/console.log. JAR intermediário slimgates-0.1.0-alpha.4.jar com 49.760 bytes. Validação de bancada e visual pendente nesta etapa.

## 1.6 — Render do Red Alloy e GATE visual

O ExtendedBlockState expõe um FaceSnapshot imutável. FaceModel monta centro e braços a partir dos quatro tipos de ligação por direção. O cache é recriado a cada bake e cobre 6 faces × 256 formas para a única espessura desta etapa. O placeholder continua como placa. O modelo, o registro de cores e o bake ficam no cliente. O canal vermelho usa piso(sinal/2) + 60. O mundo fornece sinal zero até a 1.5.

Build final com Java 25 e 14 testes JUnit passaram sem falhas ou testes ignorados. O JAR reobfuscado slimgates-0.1.0-alpha.6.jar tem 60.613 bytes e 19 classes major 69. SHA-256 idêntico no build, no cliente e no dedicado, FC9CD31C2164206048E3A6FA21FEDB7730400E16B4D40C15465BDBF91BBC395D.

No Cleanroom 0.6.13-alpha, o servidor dedicado verificou a receita de 12 fios pelo CraftingManager. O cliente de teste baseado na instância 1.12.2 entrou no dedicado. Um auxiliar temporário consultou o modelo registrado nas 1.536 combinações sintéticas, conferiu cores, textura, limites, reutilização de malhas e os 22 quads do item. Os auxiliares ficam fora do JAR. No mundo, o cliente recebeu a mudança da máscara ao bloquear o canto e o retorno ao valor inicial ao desobstruí-lo. Conferi nas capturas locais run/preview6/screenshots/wire1.png e wire2.png a reta junto ao placeholder, o canto externo, o anel fechado e a ligação interna do piso à parede.

Falta validar manualmente o inventário, a colocação e a quebra com mira, os drops, faces opostas e teto, a recarga de recursos e o modpack completo. Ver docs/tests-phase1.md. A cor com sinal positivo foi exercitada apenas com dados sintéticos. GATE 1.6 aguardando aprovação antes da 1.5.

## 1.5 — propagação do Red Alloy Wire

GATE 1.4/1.6 aprovado pelo usuário. O artefato da etapa 1.5 usa alpha.7 para manter a sequência de versões após alpha.6.

### Implementação e limites

- WireTicks destaca a fila de cada mundo no fim do tick de servidor. Reações durante a entrega entram na rodada seguinte. WireSignal usa RISING, DROPPING, FORCE e FORCED sobre os contatos decodificados por Connections.wires. A queda e a retomada usam memória temporária. Só as diferenças finais entram nos bytes Signal de Faces, no FaceSnapshot e na sincronização com flag 2. O carregamento refaz conexões e agenda o recálculo do sinal persistido.
- Cada slot recebe o máximo entre apoio, entradas vanilla retas e fios conectados com perda de 1. O bloco compara as saídas por direção, com forte no apoio e fraca salvo tangente interna. O cálculo inclui o estado anterior à troca de peça e o visto pelos contatos novos. A entrega agrupa destinos externos, inclusive ao redor do apoio. Em logs/debug.log, signals conta slots com mudança final e external conta chamadas diretas a neighborChanged, sem ar, containers próprios ou eventos subsequentes do vanilla.
- A fila iterativa dispensa ITickable e recursão na rede. Com 255 na origem há sinal positivo até 254 ligações, zero na ligação 255. Não há teto artificial de peças nem orçamento de processamento por rodada. Redes grandes com várias fontes podem consumir mais tempo e memória no mesmo tick. As consultas da topologia se restringem aos chunks carregados.
- Registrei primeiro a peculiaridade original de dustLimit em JUnit (15 → 14 → 1). Por decisão de tratar poeira como fonte comum, a implementação usa 15 → 255 → 15. Descarta retornos do container e limita a contribuição da poeira à alimentação independente encontrada em até 14 passos de poeira. Sem reflexão. Um índice por mundo acompanha avisos dos pontos de poeira amostrados, inclusive quando o estado POWER continua igual.

### Resultados

Build Java 25 e 24 testes JUnit passaram. Os dez de WireSignalTest cobrem a exceção antiga, conversão, alcance, ramificação, anel, concorrência, FORCE, potência por face, bloqueio de tangente e mudança de cor dentro de um nível.

Em Cleanroom 0.6.13-alpha, o dedicado passou em 40 verificações por testforblock. O roteiro automatizado montou blocos e estados por comandos. Verifiquei a leitura de alavanca, placa de pressão, bloco de redstone, poeira, botão, tocha, repetidor e comparador. Testei também lâmpadas na ponta, no meio e sob o apoio, extensão de pistão, repetidor e comparador de saída, faces opostas, anel com duas fontes, retirada de fio aceso e retorno do sinal 255 após reiniciar o servidor. No anel, retirar a primeira fonte alterou um sinal sem avisos externos. Retirar a segunda alterou quatro sinais e gerou 12 avisos. Logs locais em run/server7/console.log e run/server7/logs/debug.log.

O cliente baseado na instância 1.12.2 entrou no dedicado. O auxiliar leu o snapshot e a cor do modelo no mundo. A captura run/preview7/screenshots/levels.png mostra as linhas na ordem da tabela. O brilho corresponde à intensidade do vermelho da textura, sem emissão de luz ambiente.

| Nível vanilla | Sinal no primeiro fio | Canal vermelho |
|---|---|---|
| 0 | 0 | 60 |
| 1 | 17 | 68 |
| 8 | 136 | 128 |
| 15 | 255 | 187 |

O cliente registrou também 253 → 255 → 253, com vermelho 186 → 187 → 186. Cada transição teve signals=1 e external=0. Ver run/preview7/console.log.

Dois defeitos encontrados e corrigidos no ensaio foram o retorno de poeira que mantinha a linha ligada e as lâmpadas apagadas ao substituir todo o circuito por outro de potência idêntica no mesmo tick. O encerramento abrupto do auxiliar de cliente gerou Connection reset em um ensaio. A repetição final usou desconexão normal.

Faltam a descarga parcial na divisa de chunks, interação manual em Sobrevivência, circuitos mistos complexos de poeira, teste simultâneo com dois jogadores e o modpack completo. Roteiro em docs/tests-phase1.md. A etapa 1.7 aguarda novo GATE.

JAR slimgates-0.1.0-alpha.7.jar com 77.500 bytes, 26 classes major 69 e nenhum auxiliar de teste. SHA-256 igual no build, cliente e servidor, 6C599328211317BD0FD08F565CF49FABA4872C86A0D49204BA6CD2F1B28FC392.
