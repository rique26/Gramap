# Formato local do currículo

O aplicativo carrega `files/curriculum/release.json` dos recursos locais. O arquivo usa UTF-8, esquema 1 e uma lista `batches`. A lista vazia mantém o catálogo legado e as três fases do piloto. Cada lote registra o ID do mundo, uma versão crescente, seus tópicos e a versão aprovada do conteúdo. Para atualizar um mundo, acrescente um lote ao manifesto e inclua a árvore publicada anterior, com as fases completas e suas lições. As versões anteriores permanecem disponíveis para consultar a revisão e terminar tentativas salvas.

| Registro | Campos |
| --- | --- |
| Manifesto | `schemaVersion`, `batches` |
| Lote | `id`, `version`, `world`, `topics`, `approval` |
| Mundo | `id`, `title`, `theme`, `schoolYear`, `order`, `phases` |
| Fase | `id`, `title`, `order`, `prerequisitePhaseId`, `lessons` |
| Lição | `id`, `version`, `editorialCode`, `title`, `order`, `objectiveAndTheory`, `example`, `practice`, `reviewQuestionId`, `review` |
| Questão | `id`, `prompt`, `topicId`, `explanation` e campos do formato |
| Aprovação | `version`, `author`, `reviewer`, `approver`, `date` no formato ISO 8601, `references` |

A ordem começa em 1 em cada nível. A primeira fase da trilha usa pré-requisito nulo. As fases seguintes usam o ID da fase anterior, inclusive na transição entre mundos. Cada fase tem três lições e cada lição tem seis itens de prática. `editorialCode` identifica o lugar na matriz. `id` identifica a lição no histórico e permanece estável quando a ordem muda. Aumente `version` ao alterar o conteúdo e atribua novo ID a cada questão cujo enunciado, opções, ordem ou gabarito mudou.

Cada item em `practice` declara `format`. O formato `choice` tem quatro `options` distintas e um `correctOptionIndex` que começa em 0. O formato `phrase` contém `pieces` com ID e texto, e `correctPieceIds` usa todos os IDs na ordem correta. O formato `errorHunt` contém `spans` com ID e texto, `targetSpanId` e `correction`. A questão `review` usa os campos de múltipla escolha, com novo enunciado e mesmo tópico da prática. Seu ID deve coincidir com `reviewQuestionId`.

A [cópia de autoria de O Alicerce](lotes/o-alicerce-v1.rascunho.json) contém objetivos, teoria, exemplos, múltipla escolha, montagem de frase em `m01-f08-l02`, caça ao erro em `m01-f07-l01` e revisão por lição. O arquivo está em `docs/curriculo/lotes/`, fora dos recursos do aplicativo. O lote de 9 fases, 27 lições, 162 exercícios e 27 questões de revisão mantém a matriz. A importação expande a instrução e as alternativas de cada ficha, varia a posição do gabarito por item e incorpora as duas variantes de prática.

A [versão 1 no manifesto de distribuição](../../shared/src/commonMain/composeResources/files/curriculum/release.json) foi escrita pelo Codex e revisada e aprovada por Pedro Henrique em 26/11/2026. O registro usa a BNCC do Ensino Médio e o Vocabulário Ortográfico da Língua Portuguesa como referências do lote.

O [arquivo de autoria da versão 1 de O Império das Palavras](lotes/o-imperio-das-palavras-v1.rascunho.json) contém 10 fases, 30 lições, 180 exercícios e 30 questões de revisão. O Codex converteu as fichas para o formato do app, incluindo a atividade de montagem em `m02-f08-l02`. Pedro Henrique validou a versão em 26/11/2026. O manifesto de distribuição inclui o mesmo conteúdo com o registro da aprovação. A primeira fase depende da última fase de O Alicerce.

Os lotes de A Engenharia da Frase, A Teia das Orações e O Mestrado constam na versão 1 no manifesto de distribuição. O Codex converteu as fichas e as quatro variantes fechadas desses lotes após a aprovação editorial de Pedro Henrique em 26/11/2026. Em O Mestrado, a ficha `m05-f06-l02` usa o conjunto de quatro alternativas do grupo indicado em cada questão. A [proposta de redação, o texto de referência e os critérios de revisão](desafios-de-aplicacao.md) complementam as lições da fase de redação para o ENEM como material editorial.

Para publicar, siga o [procedimento editorial](../requirements/procedimento-editorial-conteudo-piloto.md). Registre a autoria, a revisão por pessoa diferente, a aprovação da versão exata, a data e as referências consultadas. O build de distribuição Android executa a validação antes de empacotar. Para conferir o manifesto separadamente, execute `./gradlew :shared:testAndroidHostTest` antes de gerar um pacote. Consulte a [tabela de IDs legados](ids-legados-do-piloto.md) para preservar tentativas, progresso e fila já gravados.
