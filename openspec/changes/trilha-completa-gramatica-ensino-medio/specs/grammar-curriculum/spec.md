# Delta do currículo de gramática

## Purpose

Definir a estrutura editorial do curso de gramática do Gramap e as condições para publicar material dos três anos do Ensino Médio.

## ADDED Requirements

### Requirement: Organizar o currículo de gramática
O catálogo DEVE (MUST) representar ano, mundo, fase e lição, com ordem e identificadores estáveis. A edição completa contém 5 mundos, 50 fases e 150 lições. Cada uma das 50 fases tem três lições.

#### Scenario: Consultar a edição completa
- **WHEN** todos os lotes da edição estão aprovados e incluídos
- **THEN** o curso contém 27, 30, 36, 27 e 30 lições nos mundos O Alicerce, O Império das Palavras, A Engenharia da Frase, A Teia das Orações e O Mestrado, respectivamente

#### Scenario: Alterar a ordem
- **WHEN** a ordem de uma lição é atualizada
- **THEN** seu identificador de progresso permanece estável

### Requirement: Disponibilizar somente conteúdo editorial aprovado
Cada lote DEVE (MUST) registrar a versão exata aprovada, autoria, revisão gramatical, responsável pela aprovação e data. O app DEVE (MUST) disponibilizar apenas fases completas contidas em pacotes aprovados.

#### Scenario: Uma fase contém rascunhos
- **WHEN** uma fase tem duas lições validadas e uma sem aprovação
- **THEN** o lote não apresenta essa fase como conteúdo publicado

#### Scenario: Uma versão foi aprovada
- **WHEN** a versão aprovada entra no pacote publicado
- **THEN** suas explicações, exemplos, questões e revisões ficam disponíveis offline

### Requirement: Identificar dados de conteúdo incompatíveis
O catálogo DEVE (MUST) rejeitar publicação com IDs repetidos, referências ausentes, gabaritos inválidos ou falta de teoria, exemplo, seis exercícios e uma revisão inédita em lição da edição completa.

#### Scenario: Referência de revisão inválida
- **WHEN** uma questão de prática referencia uma revisão ausente
- **THEN** a validação impede a publicação e aponta a lição e a referência inválida

### Requirement: Preservar histórico ao atualizar o conteúdo
O sistema DEVE (MUST) conservar progresso, XP, respostas e itens de revisão que referenciem material de versões anteriores e retomar uma tentativa iniciada usando o material que ela recebeu.

#### Scenario: O gabarito muda após a primeira versão
- **WHEN** uma lição com tentativa pendente recebe uma nova versão com mudança de exercício ou gabarito
- **THEN** a tentativa antiga continua com sua versão, o XP acumulado é preservado e uma nova tentativa usa o conteúdo corrigido
