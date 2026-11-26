# Revisão por assunto

## ADDED Requirements

### Requirement: Escolher qualquer assunto disponível para revisão
O sistema DEVE (MUST) oferecer a ação Revisar na tela inicial e listar os assuntos com exercícios disponíveis offline, independentemente dos pré-requisitos da trilha. A lista DEVE (MUST) permitir buscar pelo nome, ignorando diferenças de maiúsculas e acentos.

#### Scenario: Revisar antes de avançar na trilha
- **WHEN** uma pessoa com perfil novo abre Revisar e seleciona um assunto de uma fase bloqueada
- **THEN** o sistema inicia uma sessão do assunto selecionado sem exigir a conclusão de fases anteriores

#### Scenario: Buscar sem acentos
- **WHEN** a pessoa busca "acentuacao"
- **THEN** a lista inclui "Acentuação" quando esse assunto tem exercícios disponíveis

### Requirement: Praticar um assunto em sessão curta
O sistema DEVE (MUST) apresentar de uma a cinco questões distintas de múltipla escolha do assunto escolhido, dar feedback com explicação após cada resposta e apresentar o total de acertos ao final. A sessão tem seu próprio progresso e não altera conclusões da trilha nem XP.

#### Scenario: Concluir uma sessão de um perfil novo
- **WHEN** a pessoa responde e avança após a última questão
- **THEN** vê o total de acertos da sessão e pode voltar à lista para escolher outro assunto

### Requirement: Agendar erros da revisão por assunto
Cada erro na revisão por assunto DEVE (MUST) registrar a ocorrência e usar a questão de revisão vinculada ao exercício no agendamento existente, deduplicado por tópico e questão fixa. Um acerto na revisão por assunto não avança o calendário de uma revisão já agendada.

#### Scenario: Errar em uma sessão sob demanda
- **WHEN** a pessoa confirma uma resposta incorreta
- **THEN** o sistema cria ou atualiza o item correspondente para o dia seguinte conforme a política existente

#### Scenario: Acertar conteúdo já agendado
- **WHEN** a pessoa acerta uma questão de um assunto que já tem revisão programada
- **THEN** o agendamento mantém a data e a sequência de acertos anteriores

### Requirement: Acessar revisões agendadas
A área Revisar DEVE (MUST) oferecer acesso a Revisões de hoje, com a fila de itens vencidos ou a informação de quando haverá revisão. O resultado da lição DEVE (MUST) oferecer acesso direto a essa fila.

#### Scenario: Usar revisão por assunto com fila vazia
- **WHEN** a pessoa abre Revisar sem itens vencidos
- **THEN** pode escolher um assunto e também consultar a fila agendada
