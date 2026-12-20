> Nota de nomenclatura — identificadores e nomes de artefatos históricos foram normalizados para SlimGates. Os hashes e resultados históricos permanecem os registrados nas fases.

# Fase 3 · GATE 3B

A validação manual da [3A](phase3a-report.md) foi concluída pelo usuário sem erros. Esta etapa substitui a placa provisória e o ícone comum. [Roteiro de comparação visual](tests-phase3.md#gate-3b--comparação-visual).

## Artefato

`build/libs/slimgates-0.3.0-alpha.2.jar` · 329.608 bytes · SHA-256 `85298951035efedb4c07fc8b65fdaf3b40051d9adf45b7e1937e11d3b48f12ec`.

O [inventário](../ASSETS.md) identifica os 24 PNGs e o OBJ adicionados do Project Red sob MIT. A comparação dos bytes descompactados com a referência cobre a base, as 20 máscaras, os três materiais e a geometria OBJ. As tochas usam somente os nomes do atlas vanilla. O JAR inclui NOTICE.md, LICENSE-ProjectRed.md e mcmod.info com dependências vazias.

## Render e cache

- `client/GateGeometry.java` lê os quads e UVs de base.obj, inverte X com correção da ordem dos vértices e converte as máscaras 32×32 em retângulos de segmentos 2×2. O referencial local aponta a frente para −Z, a direita para +X e a normal para +Y.
- `client/GateModel.java` monta a base, duas camadas de relevo por retângulo e as tochas procedurais. São seis quads de base, dez por retângulo e cinco por tocha. A trilha desabilitada usa a textura da borda nas duas camadas. O relevo 3D foi mantido.
- `FaceModel` usa o snapshot imutável de `ExtendedBlockState`, com portões em CUTOUT e fios em SOLID. O pacote de atualização solicita reconstrução local em `markBlockRangeForRenderUpdate(pos, pos)`. O agendamento de seções na borda fica com o Minecraft. Sem TESR, consultas de mundo no modelo ou reconstrução por frame.
- A chave inclui portão, face, rotação e estado visual das trilhas e tochas. Cada mudança de recursos recria o cache. As malhas são montadas sob demanda e compartilham os quads dos componentes. GUI, mãos e chão reutilizam o mesmo modelo em shape 0 com entradas inativas e transformações preparadas no bake.

| Portão | Retângulos | Tochas | Quads por peça | Malhas no teste exaustivo |
|---|---:|---:|---:|---:|
| OR | 8 | 2 | 96 | 1.536 |
| NOR | 8 | 1 | 91 | 1.536 |
| NOT | 8 | 1 | 91 | 2.496 |
| AND | 5 | 4 | 76 | 1.248 |
| NAND | 8 | 3 | 101 | 1.248 |

O cliente consultou 215.040 casos (5 × 24 orientações × 7 shapes × 256 estados, inclusive estados inalcançáveis no jogo). Ao ignorar o bit ativo de trilhas desabilitadas, o total de listas distintas caiu de 16.128 para **8.064**. Os cinco ícones reutilizam listas desse conjunto. Foram contados por identidade **16.944 quads distintos**. Seus dados de vértices ocupam 1.897.728 bytes (28 inteiros por quad). Esse valor exclui objetos, listas, chaves, mapas e atlas. Não foi medido o heap total.

## Verificação

Build com JDK 25. Passaram 52 JUnit, incluindo os 49 da 3A. Os três novos métodos pertencem a `GateGeometryTest`.

- `modelFrontAndRightMatchAll24LogicalOrientations` transforma os quatro vetores locais nas seis faces e quatro rotações e confere cada um contra a tabela lógica.
- `feedbackAndDelayedOutputHaveSeparateLights` cobre retorno, atraso, saídas desabilitadas do NOT e a ordem de trilhas de AND e NAND.
- `originalQuadsAndMaskCoverage` confere a base, UV e a cobertura exata dos pixels brancos nas 20 máscaras.

Cliente e servidor dedicado Cleanroom 0.6.13-alpha, Java 25, Fugue e Scalar em ambiente isolado. A sonda de cliente também verificou as 3.072 formas de fio, os 16 ícones de isolados e as matrizes dos cinco portões na GUI, chão e ambas as mãos em primeira e terceira pessoa. A sonda do dedicado repetiu as nove receitas, colocação em vidro e chave. Os auxiliares ficam fora do artefato.

Na primeira captura em primeira pessoa, a placa aparecia baixa demais. Ajustei as matrizes de GUI e mãos no bake. Durante o encerramento de uma sessão anterior, a sonda chamou `loadWorld(null)` no tick de cliente e houve uma exceção em EntityRenderer por jogador nulo. Com o encerramento normal via `shutdown()` a sessão terminou sem esse erro. A sonda é externa ao JAR.

## Validação restante

Foram inspecionadas capturas no piso e verificadas as malhas das 24 orientações por automação. Ainda falta a comparação humana lado a lado com Project Red, em especial paredes, teto, diferentes distâncias, itens no chão e em terceira pessoa, e a validação no modpack completo. A aprovação manual do GATE 3A cobre a lógica anterior. O GATE 3B aguarda validação visual.
