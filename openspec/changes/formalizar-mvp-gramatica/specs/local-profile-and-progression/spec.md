# Spec Delta

## Purpose

Define como uma pessoa começa a usar o app sem conta, acompanha o conteúdo piloto e retoma sua progressão local.

## ADDED Requirements

### Requirement: Início sem conta
O sistema DEVE (MUST) permitir iniciar o uso sem cadastro, login, e-mail ou senha, aceitando no máximo um nome de exibição opcional.

#### Scenario: Primeira abertura
- **WHEN** uma pessoa toca em “Começar” na primeira abertura
- **THEN** o sistema cria um perfil local e abre a área inicial sem solicitar credenciais

#### Scenario: Nome de exibição informado
- **WHEN** a pessoa informa um nome de exibição
- **THEN** o perfil local passa a usar esse nome nas saudações e no perfil

### Requirement: Exibição do perfil e da progressão disponível
O sistema DEVE (MUST) mostrar no perfil o nome de exibição, o nível e o XP total e listar somente o conteúdo piloto incluído no MVP com nome, tema e fases concluídas sobre fases disponíveis.

#### Scenario: Perfil com progresso
- **WHEN** a pessoa abre o perfil depois de concluir uma lição
- **THEN** vê o nome, o nível, o XP total e o progresso atualizado do conteúdo piloto

#### Scenario: Conteúdo posterior ao piloto
- **WHEN** a pessoa consulta a trilha no MVP
- **THEN** o sistema não apresenta os mundos completos reservados para versões futuras como conteúdo disponível do MVP

### Requirement: Fases sequenciais em lista
O sistema DEVE (MUST) apresentar as fases do conteúdo piloto em uma lista simples, identificando cada fase como concluída, atual ou bloqueada.

#### Scenario: Próxima fase desbloqueada
- **WHEN** a pessoa conclui uma fase
- **THEN** a fase seguinte fica disponível e as fases posteriores permanecem bloqueadas até sua vez

#### Scenario: Tentativa de abrir fase bloqueada
- **WHEN** a pessoa tenta iniciar uma fase bloqueada
- **THEN** o sistema informa que a fase anterior precisa ser concluída

### Requirement: Continuar a progressão
O sistema DEVE (MUST) oferecer uma ação de continuação que priorize a lição em andamento e, quando não houver uma, abra a próxima lição incompleta disponível.

#### Scenario: Há lição em andamento
- **WHEN** a pessoa aciona “Continuar” e existe uma lição incompleta
- **THEN** o sistema retoma essa lição no ponto salvo

#### Scenario: Não há lição em andamento
- **WHEN** a pessoa aciona “Continuar” sem uma lição incompleta
- **THEN** o sistema abre a próxima lição disponível na ordem da trilha
