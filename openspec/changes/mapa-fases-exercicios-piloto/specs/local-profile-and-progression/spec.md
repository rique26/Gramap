# Spec Delta

## REMOVED Requirements

### Requirement: Fases sequenciais em lista
O sistema DEVE (MUST) apresentar as fases do conteúdo piloto em uma lista simples, identificando cada fase como concluída, atual ou bloqueada.

#### Scenario: Próxima fase desbloqueada
- **WHEN** a pessoa conclui uma fase
- **THEN** a fase seguinte fica disponível e as fases posteriores permanecem bloqueadas até sua vez

#### Scenario: Tentativa de abrir fase bloqueada
- **WHEN** a pessoa tenta iniciar uma fase bloqueada
- **THEN** o sistema informa que a fase anterior precisa ser concluída

**Reason**: A primeira fatia pós-MVP substitui a lista simples por um mapa visual do mundo piloto.

**Migration**: Manter os estados e a progressão sequencial das fases e apresentá-los nos nós do mapa.

## ADDED Requirements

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
