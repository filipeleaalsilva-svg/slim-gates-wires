# Relatório de publicação

## Resultado

A branch `release` contém a preparação de 1.0.0-beta.1. O nome exibido é Slim Gates & Wires. Conforme a decisão do usuário, o modid, namespace, canal e comandos continuam `slimgates`. O nome do JAR é `redlogicslim-1.0.0-beta.1.jar`. A lógica de jogo permaneceu inalterada.

Foram publicados no repositório local a licença MIT do código próprio, os créditos e a licença dos recursos derivados. O JAR inclui LICENSE, LICENSE-ProjectRed.md e NOTICE.md. Os guias em inglês e português incluem as 53 receitas JSON e as duas receitas de fundição. Foram preparados os textos das lojas, a lista de capturas e o changelog. Os relatórios e roteiros históricos estão em docs/dev.

## Build e reprodução

O build passou com JDK 25. A versão vem de build.gradle e é expandida em mcmod.info e version.properties.

Duas reconstruções limpas do mod produziram o mesmo SHA-256. O clean padrão falhou porque recompiled_minecraft-1.12.2.jar estava aberto. Para as reconstruções, um script temporário de inicialização do Gradle excluiu build/rfg da limpeza. Os arquivos do mod foram reconstruídos nas duas execuções. O cache do Minecraft foi preservado.

## Auditoria

- 52 classes no pacote io.github.filipeleaalsilva_svg.slimgates.
- 102 PNGs e 5 OBJs conferidos byte a byte com a referência local. Nenhum sprite vanilla, JAR aninhado ou classe de sonda no JAR.
- en_us e pt_br têm 45 chaves cada. Nenhuma chave ausente ou extra.
- A busca por projectred, mrtjp e codechicken em src/main encontrou apenas a atribuição obrigatória em mcmod.info, linha 9. Nenhuma ocorrência em IDs ou recursos de registro.
- git ls-files não lista reference/, build/, run/ ou logs/. O único JAR rastreado é gradle/wrapper/gradle-wrapper.jar, necessário ao wrapper do Gradle. JARs locais adicionais estão ignorados.

A auditoria pode ser repetida com `python -B docs/dev/release_audit.py build/libs/redlogicslim-1.0.0-beta.1.jar`, com a referência local disponível.

## Regressão

- 89 testes JUnit passaram.
- O ensaio Python phase1 passou com o JAR final.
- Cleanroom 0.6.13-alpha e Java 25.0.5 carregaram o servidor dedicado. Passaram as 19 receitas da sonda, colocação dos 14 portões, 16 cores, 256 recolorações, 32 rejeições, colocação e quebra energizada de 16 tipos e 44 verificações analógicas.
- O cliente carregou o JAR final no Cleanroom 0.6.13-alpha com Java 25. Fugue e Scalar foram instalados apenas na instância de teste do cliente para suprimir o aviso do Cleanroom. O servidor de teste passou sem esses mods.
- O cliente registrou erro da biblioteca nativa do narrador após carregar os mods. O teste confirmou a carga, sem validação visual manual das telas.
- As medições históricas de desempenho e todos os roteiros visuais de fases anteriores não foram repetidos integralmente. Permanecem como verificação manual quando aplicável.

## Artefato

`build/libs/redlogicslim-1.0.0-beta.1.jar`

SHA-256 `5810a86c1dcab53a762583d957981ad88527b9afbf985991d8c87df19358d0c2`

## Pendências do usuário

1. Criar o repositório GitHub vazio https://github.com/filipeleaalsilva-svg/slim-gates-wires.
2. Publicar a branch e criar e enviar a tag v1.0.0-beta.1 quando estiver satisfeito com a revisão.
3. Capturar as imagens de docs/store/screenshots.md e enviar o JAR às lojas. Conferir os loaders disponíveis no envio à Modrinth.
4. Fazer a revisão visual em jogo e a validação manual adicional desejada.

Nenhum push ou tag foi feito.
