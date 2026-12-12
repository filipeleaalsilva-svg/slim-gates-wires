# RedLogic Slim

Mod de circuitos para Minecraft 1.12.2, com alvo no Cleanroom 0.6.13-alpha e Java 25.

## Compilar no Windows

Instale um **JDK 25**. Na Fase 1, `gradle.properties` fixa a JVM do daemon do Gradle em `C:/Program Files/Eclipse Adoptium/jdk-25.0.5.10002-hotspot`. Se o JDK estiver em outro diretório, ajuste `org.gradle.java.home` para a raiz da instalação, sem `bin`. Use barras normais e deixe o valor sem aspas.

Para iniciar também o wrapper com Java 25, configure `JAVA_HOME` na sessão do PowerShell e execute na raiz do projeto

```powershell
$env:JAVA_HOME = 'C:\Program Files\Eclipse Adoptium\jdk-25.0.5.10002-hotspot'
.\gradlew.bat --version
.\gradlew.bat build
```

Confira se `Launcher JVM` e `Daemon JVM` indicam o JDK 25. Sem `JAVA_HOME`, o wrapper procura `java` no `PATH`. O daemon continua usando `org.gradle.java.home`. Se o caminho fixado estiver incorreto, alterar só `JAVA_HOME` não resolve. Para substituir o caminho apenas nesta execução, use `.\gradlew.bat "-Dorg.gradle.java.home=$env:JAVA_HOME" build` com `JAVA_HOME` apontando para o JDK 25.

O JAR reobfuscado fica em `build/libs/`. Use o arquivo sem o sufixo `-dev`. Consulte o [relatório da Fase 1](docs/phase1-report.md) para os testes de carregamento.
