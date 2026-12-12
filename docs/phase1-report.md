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

Não há indicação de que seja necessário reduzir o release. O bloco e o item são provisórios para este GATE. As etapas 1.2 a 1.7 não foram iniciadas.
