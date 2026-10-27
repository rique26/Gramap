# Spec Delta

## Purpose

Garantir que o progresso local sobreviva ao encerramento do app e que o conteúdo já carregado continue utilizável sem conexão.

## ADDED Requirements

### Requirement: Persistir progresso local
O sistema DEVE (MUST) persistir localmente o perfil, o progresso, o XP, as respostas, as ocorrências de erro e os itens e estados da fila de revisão.

#### Scenario: Reabrir o app
- **WHEN** a pessoa fecha e reabre o app
- **THEN** seu perfil e progresso persistidos continuam disponíveis sem exigir login

### Requirement: Recuperar estado após encerramento abrupto
O sistema DEVE (MUST) recuperar respostas confirmadas e o ponto de retomada de uma lição mesmo quando o processo do app é encerrado pelo sistema.

#### Scenario: Encerramento no meio de uma lição
- **WHEN** o processo termina depois de uma resposta ter sido confirmada
- **THEN** ao reabrir o app a resposta permanece registrada e a lição pode ser retomada sem duplicar XP ou erros

### Requirement: Disponibilizar conteúdo carregado offline
O sistema DEVE (MUST) permitir o uso offline de lições e revisões cujo conteúdo já esteja carregado; a correção de texto por IA é a única função do MVP que exige conexão.

#### Scenario: Acessar conteúdo offline
- **WHEN** a pessoa usa uma lição ou revisão carregada sem conexão
- **THEN** o conteúdo, os registros e o feedback continuam funcionando

#### Scenario: Solicitar correção offline
- **WHEN** a pessoa tenta usar o "Corrige meu zap" sem conexão
- **THEN** o sistema informa que a função exige internet e mantém o texto na tela enquanto a sessão estiver ativa

### Requirement: Não sincronizar perfis entre dispositivos no MVP
O sistema NÃO DEVE (MUST NOT) exigir login nem oferecer sincronização entre dispositivos como parte do MVP.

#### Scenario: Usar perfil em um dispositivo
- **WHEN** a pessoa usa o perfil local do MVP
- **THEN** o progresso permanece no armazenamento local desse dispositivo, sem fluxo de conta ou sincronização
