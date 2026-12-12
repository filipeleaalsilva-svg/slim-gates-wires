# RedLogic Slim — Fase 1

## 1.1 — Build e GATE de carregamento

Em 12/12/2026, o JAR de teste compilado com Java 25 carregou no cliente e no servidor dedicado do **Cleanroom 0.6.13-alpha**, Minecraft 1.12.2. Os logs indicam FML 14.23.5.2864 e Zulu Java 25 em ambos. Nenhuma rejeição de bytecode pelo ASM ou scanner. A etapa 1.2 aguarda autorização.

### Build e artefato

- Branch `fase-1`. Gradle Wrapper 9.7.0, RetroFuturaGradle 2.0.3, MCP stable 39. Launcher e daemon do Gradle em Temurin 25.0.5.1, toolchain 25 e release 25 para o mod. Apontar JAVA_HOME para o JDK 25 e executar `.\gradlew.bat build`. Neste computador o java no PATH é 8, por isso também usei javap pelo caminho do JAVA_HOME.
- `build/libs/redlogicslim-0.1.0-alpha.1.jar`, saída de reobfJar, **7.972 bytes**. SHA-256 `18E22B5513A41C1ADA05F7B7679CB77B7C1DC8FC386F04DD5FF712B7C5A6134A`. Conferi o mesmo hash nas duas instalações de teste. A variante -dev não foi usada.
- `javap -verbose -classpath build/libs/redlogicslim-0.1.0-alpha.1.jar io.github.filipeleaalsilva.redlogicslim.RedLogicSlim io.github.filipeleaalsilva.redlogicslim.client.TestModels` confirmou **major 69 nas duas classes** e referências remapeadas, por exemplo Block.func_149663_c. TestModels é exclusiva do cliente.
- Conferi integridade ZIP, lista de classes, JSONs, mcmod.info com dependencies vazio e versão expandida, NOTICE.md e LICENSE-ProjectRed.md idênticos aos arquivos da raiz. Não há Scala ou Jabel no mod. Os modelos usam recursos vanilla. Ainda não há testes JUnit, a tarefa test retornou NO-SOURCE.

### JVM do Gradle na Fase 1

`gradle.properties` fixa `org.gradle.java.home=C:/Program Files/Eclipse Adoptium/jdk-25.0.5.10002-hotspot`. O [README](../README.md) explica como ajustar o caminho local e configurar `JAVA_HOME` para o wrapper.

O build passou com `JAVA_HOME` no JDK 25 e também sem a variável. No segundo teste o launcher iniciou com Java 8 do PATH e o daemon usou o JDK 25 da propriedade. Forcei a execução de compileJava e reobfJar nesse cenário e o SHA-256 permaneceu idêntico ao do GATE.

### Execução

O mesmo JAR registrou `redlogicslim:test_block`, seu ItemBlock e `redlogicslim:test_item`. O evento FMLLoadCompleteEvent registrou os dois nomes nos logs de ambos os lados.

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

Build aprovado, `redlogicslim-0.1.0-alpha.2.jar` com 21.137 bytes. Conferi os PNGs byte a byte, modelos, nomes em en_us e pt_br e grade JSON no JAR. Cliente isolado da instância 1.12.2 e dedicado carregaram em Cleanroom 0.6.13-alpha com Java 25. Nas fornalhas criadas por comando faltava CookTimeTotal no primeiro teste. Com o campo inicializado em 200, blockdata e testforblock confirmaram 1 composto → 1 lingote e 1 pedra → 2 placas no slot de saída. Não testei manualmente a bancada, o dicionário de minérios com outro mod ou a aparência no inventário. Ainda sem JUnit nesta etapa.

A captura enviada pelo usuário mostra os três ícones na aba Redstone e na barra rápida. A etapa seguinte confirmou o registro de ingotRedAlloy consultando o OreDictionary no dedicado.

## 1.3 — GATE do container

**Entrega.** FaceBlock não cúbico e FaceTile sem ITickable. Cada slot usa uma face EnumFacing e uma FacePart com tipo, cor, rotação, shape e prazo. A máscara de ocupação é reconstruída na leitura do NBT. A interface PartScheduler reserva o contrato de agendamento por mundo, sem fila ativa nesta etapa. Só existe o tipo provisório 0. Ele usa suporte de fio e placas vermelhas em JSON multipart vanilla. Ainda não há conexões, propagação ou render de fio.

FaceItem testa a própria célula quando o impacto permite e depois a deslocada. Valida apoio, permissão, ocupação e colisão antes de consumir. O raytrace testa caixas por slot e preserva o primeiro índice em empate. O destaque e o pick leem subHit. Ativação de mão vazia e quebra recalculam o raio a partir do jogador. A sincronização inicial usa getUpdateTag. Mudanças pedem atualização com flag 2, aproveitando a deduplicação por posição em PlayerChunkMapEntry. O pacote leva a ocupação completa ao fim do lote.

**Build.** Gradle build passou. Artefato redlogicslim-0.1.0-alpha.3.jar de 38.681 bytes. Conferi os JSONs e as nove classes major 69. SHA-256 DEF307C61CF97A27D848085EF7B9CEAD00F8B8987F4D89368AE4177B68E36415 idêntico no build, no cliente e no dedicado. Os auxiliares temporários de teste ficaram separados do JAR e do Git.

**JUnit 4.13.2.** Antes da integração e novamente no build final, os três testes de FaceRulesTest passaram sem erros ou omissões. Cobrem 24 tangentes, rotações e inversas, 64 máscaras de ocupação, índices inválidos, faces sólidas, lista de exceções e regra do vidro para portões. A tabela foi conferida com Rotation.sideRotMap no JAR CodeChickenLib de referência.

**Teste no jogo.** Cleanroom 0.6.13-alpha, Java 25, mundos isolados. O log local run/server3/placement.log registrou 28 verificações positivas com auxiliar de teste. No dedicado, FakePlayer acionou o item nas seis direções, inclusive com destino na própria célula. Verifiquei consumo, duplicata, pick e raio de cada face, perda do apoio sul, remoção seletiva ao mirar o norte, dois drops no total dessas duas remoções, remoção da última peça e recolocação em Criativo sem consumo. Os impactos simulados permitem exercitar até a face que ficaria inacessível entre seis cubos sólidos.

Após salvar e reiniciar, o servidor recuperou máscara 63 e prazo −1 na face superior. O cliente SlimTest da cópia da instância Prism 1.12.2 entrou pelo endereço local do dedicado. Em (193,8,235), o cliente registrou máscara 63 ao entrar e 53 após remoção dos apoios sul e superior, sem reconexão. Evidências em run/server3/console.log e run/prism3/console.log. A transição observada não mede a quantidade de pacotes na rede. Servidor de teste restrito a loopback com perfil local, encerrado após a verificação.

**Falhas encontradas.** No ensaio inicial, ajustar a rotação da cabeça do FakePlayer foi necessário para apontar ao norte. A leitura de SPacketUpdateTileEntity.getNbtCompound no dedicado gerou NoSuchMethodError no auxiliar, pois o método só existe no cliente. Marquei onDataPacket como exclusivo de cliente e validei o recebimento no cliente conectado. A primeira contagem de drops incluía sobras de execuções anteriores. O teste passou a comparar quantidades antes e depois.

**Pendente no GATE.** Não validei visualmente o contorno, a legibilidade da face indicada com mão vazia ou a quebra manual com o mouse. Não executei o modpack Enigmatica completo nem um teste com dois jogadores humanos. Ver [roteiro manual](tests-phase1.md). A etapa 1.4 aguarda aprovação.

## 1.4 — Red Alloy e topologia

GATE 1.3 aprovado. As capturas do usuário mostram placas em piso, parede e teto, destaque de uma face e resposta east ao clique vazio. A ordem aprovada passa de 1.4 a 1.6 e adia a propagação.

Mantive placeholder no tipo 0 e registrei red_alloy_wire no tipo 1. A receita usa três red_ingot próprios na vertical para 12 fios. O PNG em textures/blocks/redalloy.png confere byte a byte com resources/assets/projectred/textures/blocks/integration/redalloy.png da referência. A textura original e o aviso MIT acompanham o JAR.

Connections.resolve é uma consulta pura em Connections.View. O placeholder representa um portão com quatro lados habilitados, permite apoio em vidro e aceita fios. Não liga a outro placeholder. As ligações internas são independentes, a reta tem prioridade externa e o fio desenha o canto com portão. Entre fios, o menor índice de face desenha a extensão. WireWorld consulta somente posições carregadas, testa a célula, seis vizinhas e doze diagonais de aresta. As máscaras são recalculadas no servidor e enviadas nos dados de sincronização, sem gravação no NBT persistente.

Build e 11 testes JUnit passaram. O primeiro ensaio no dedicado mostrou uma diagonal obsoleta ao substituir o bloco inteiro por ar. Acrescentei atualização em breakBlock. No reteste em Cleanroom 0.6.13-alpha com Java 25, o auxiliar temporário registrou 25 verificações positivas com jogador simulado, incluindo bloqueio e reabertura, remoção diagonal, reta, interna, apoio removido, placeholder, corte e reposição no anel. Após reiniciar o dedicado, as máscaras da curva e do contato com o placeholder foram reconstruídas. Logs locais em run/server4/placement.log e run/server4/console.log. JAR intermediário redlogicslim-0.1.0-alpha.4.jar com 49.760 bytes. Validação de bancada e visual pendente nesta etapa.

## 1.6 — Render do Red Alloy e GATE visual

O ExtendedBlockState expõe um FaceSnapshot imutável. FaceModel monta centro e braços a partir dos quatro tipos de ligação por direção. O cache é recriado a cada bake e cobre 6 faces × 256 formas para a única espessura desta etapa. O placeholder continua como placa. O modelo, o registro de cores e o bake ficam no cliente. O canal vermelho usa piso(sinal/2) + 60. O mundo fornece sinal zero até a 1.5.

Build final com Java 25 e 14 testes JUnit passaram sem falhas ou testes ignorados. O JAR reobfuscado redlogicslim-0.1.0-alpha.6.jar tem 60.613 bytes e 19 classes major 69. SHA-256 idêntico no build, no cliente e no dedicado, FC9CD31C2164206048E3A6FA21FEDB7730400E16B4D40C15465BDBF91BBC395D.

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

JAR redlogicslim-0.1.0-alpha.7.jar com 77.500 bytes, 26 classes major 69 e nenhum auxiliar de teste. SHA-256 igual no build, cliente e servidor, 6C599328211317BD0FD08F565CF49FABA4872C86A0D49204BA6CD2F1B28FC392.
