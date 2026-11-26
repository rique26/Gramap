# Specification

## Purpose

Define como uma pessoa começa a usar o app sem conta, acompanha o conteúdo piloto e retoma sua progressão local.

## Requirements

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

### Requirement: Continuar a progressão
O sistema DEVE (MUST) oferecer uma ação de continuação que priorize a lição em andamento e, quando não houver uma, abra a próxima lição incompleta disponível.

#### Scenario: Há lição em andamento
- **WHEN** a pessoa aciona “Continuar” e existe uma lição incompleta
- **THEN** o sistema retoma essa lição no ponto salvo

#### Scenario: Não há lição em andamento
- **WHEN** a pessoa aciona “Continuar” sem uma lição incompleta
- **THEN** o sistema abre a próxima lição disponível na ordem da trilha

### Requirement: Mapa visual do mundo piloto
O sistema DEVE (MUST) apresentar um mapa visual somente para o mundo piloto O Alicerce, com três fases como nós conectados e identificados como concluídos, atual ou bloqueados.

#### Scenario: Abrir o mapa piloto
- **WHEN** a pessoa abre o mapa de progressão
- **THEN** vê O Alicerce com as três fases correspondentes às lições disponíveis no piloto

#### Scenario: Verificar os estados das fases
- **WHEN** a pessoa consulta o mapa durante a progressão
- **THEN** cada fase mostra seu estado de conclusão, disponibilidade atual ou bloqueio

### Requirement: Consultar uma fase selecionada
O sistema DEVE (MUST) mostrar um painel para a fase selecionada com seu nome, progresso e estado, oferecendo a ação de continuar quando a fase estiver disponível.

#### Scenario: Selecionar uma fase disponível
- **WHEN** a pessoa seleciona a fase atual ou uma fase concluída
- **THEN** o painel exibe o progresso da lição e oferece iniciar, retomar ou refazer a prática conforme o estado salvo

#### Scenario: Selecionar uma fase bloqueada
- **WHEN** a pessoa seleciona uma fase bloqueada
- **THEN** o painel explica que a fase anterior precisa ser concluída e não permite iniciar a lição

### Requirement: Liberar fases em sequência
O sistema DEVE (MUST) liberar a fase seguinte depois que todos os exercícios da fase atual forem respondidos, sem exigir nota mínima ou fase-chefe.

#### Scenario: Concluir uma fase com respostas incorretas
- **WHEN** a pessoa responde todos os exercícios da fase, ainda que erre alguns
- **THEN** a fase seguinte passa a ser atual e as fases posteriores permanecem bloqueadas

#### Scenario: Concluir a última fase do piloto
- **WHEN** a pessoa responde todos os exercícios da última fase disponível
- **THEN** o mapa mostra todas as fases do piloto como concluídas e não apresenta uma próxima fase desbloqueável
