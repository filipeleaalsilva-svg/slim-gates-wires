# Relatório da renomeação

## Resultado

A branch `rename-modid` partiu de `master` (`d5a54d9`), conforme a escolha do usuário. A branch `release` não existia no repositório. Não houve push ou tag.

O modid, o namespace dos recursos, o canal de rede e os registros usam `slimgates`. O comando é `/slimgates`, com os mesmos subcomandos. A propriedade de diagnóstico é `slimgates.debug`. O pacote Java passou a `io.github.filipeleaalsilva_svg.slimgates`. Não foram adicionados aliases.

Os 102 PNGs e 5 OBJs foram comparados byte a byte com a base. A única alteração nos arquivos de imagem e modelo foi o caminho. A documentação histórica teve os identificadores normalizados, preservando os hashes históricos registrados.

## Verificação

- Java 25 e Gradle `build` passaram com 89 testes JUnit e zero falhas.
- `python -B src/test/python/phase1.py build/libs/slimgates-0.6.0-alpha.2.jar` passou.
- Cleanroom 0.6.13-alpha, Java 25, dedicado em mundo novo. Passaram 19 receitas, 16 produções de fios, 256 recolorações, 32 rejeições e colocação com chave dos 14 portões.
- A sonda colocou os 16 tipos, aplicou energia e removeu o apoio de cada peça. Conferiu sinais dos fios e saídas de OR, AND e Repeater.
- Passaram as 56 verificações da sonda analógica.
- No cliente conectado ao dedicado, a tela do Timer abriu. `/slimgates signal` e `/slimgates stats` responderam. No ensaio do Comparator, a saída analógica passou de 1 para 15.
- O jar distribuído não contém as sondas. Seu SHA-256 coincide com o jar usado nas instâncias.

## Falhas e correções

A primeira tentativa offline falhou na preparação do Fernflower. O build normal passou. O `clean` posterior encontrou um jar do Minecraft aberto pelo daemon. A reconstrução normal passou.

A proteção de spawn bloqueou a colocação por jogador simulado em mundos com operador. A bancada usou `spawn-protection=0` em instância isolada. A primeira conexão também usou um perfil sem permissão. O ensaio seguinte pré-configurou o UUID offline correto. A sonda analógica original esperava energia no fio isolado a partir de um bloco de redstone. A bancada passou a usar uma alavanca energizada como fonte conectável. Nenhuma regra do mod foi alterada.

Os ensaios históricos de desempenho não foram repetidos. As medições registradas nas fases continuam sendo históricas.

## Sondas

Para compilar as sondas em um jar temporário, execute `gradlew.bat reobfJar -I src/test/integration/probe.gradle`. Extraia os mods de teste com `python -B src/test/integration/package-probes.py build/libs/slimgates-0.6.0-alpha.2.jar <pasta-de-sondas>`. Instale as sondas apenas nas instâncias de teste correspondentes. Execute `gradlew.bat build` sem o parâmetro `-I` para restaurar a distribuição antes de usá-la.

## Artefato

`build/libs/slimgates-0.6.0-alpha.2.jar`, 420828 bytes.

SHA-256 `7bdc499be5c511a4fcd6e284b2dc475a76dd9ac6b9447aba0f41dada36488808`.

## Busca final

A busca sem distinção de maiúsculas no conteúdo e nos caminhos rastreados não encontrou o identificador antigo fora de `docs/dev/rename-inventory.md`. Esse inventário conserva as ocorrências anteriores para auditoria. O relatório é a outra exceção permitida. Diretórios locais ignorados, como `run/`, `build/` e a referência somente leitura, ficam fora da busca do repositório.
