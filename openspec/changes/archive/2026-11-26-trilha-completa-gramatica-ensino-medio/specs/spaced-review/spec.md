# Delta de revisão espaçada

## ADDED Requirements

### Requirement: Associar prática à revisão da habilidade
Cada lição da edição completa DEVE (MUST) ter uma questão de revisão inédita em relação à prática. Ao registrar erro, o sistema DEVE (MUST) usar a questão de revisão editorialmente vinculada à habilidade da lição, com deduplicação pelo par de tópico e ID de revisão.

#### Scenario: Duas lições aprofundam o mesmo tópico
- **WHEN** a pessoa erra em duas lições do mesmo tópico com questões de revisão distintas
- **THEN** os dois itens são identificados pelo vínculo próprio, e reincidir na mesma questão atualiza o item correspondente

## MODIFIED Requirements

### Requirement: Revisar erros de texto livre com questão fixa
Cada erro encontrado pelo “Corrige meu zap” DEVE (MUST) originar item vinculado ao tópico e à sua questão fixa preferencial, aprovada explicitamente no catálogo. O texto enviado não é armazenado nem usado como questão.

#### Scenario: Revisar um erro do "Corrige meu zap"
- **WHEN** a pessoa inicia uma revisão de item criado pela correção de texto
- **THEN** o sistema apresenta a questão fixa aprovada vinculada ao item, mesmo após mudança na ordem do catálogo
