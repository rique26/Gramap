# Specification

## Purpose

Definir o registro de erros e uma sessão separada de revisão que retorna os itens no tempo certo e preserva o histórico de aprendizagem.

## Requirements

### Requirement: Registrar ocorrências de erro
O sistema DEVE (MUST) registrar cada resposta incorreta com a questão, o tópico gramatical e a data e hora da ocorrência.

#### Scenario: Resposta incorreta em lição
- **WHEN** a pessoa confirma uma resposta incorreta
- **THEN** o sistema registra uma ocorrência vinculada à questão e ao tópico correspondente

### Requirement: Criar itens de revisão sem duplicar
O sistema DEVE (MUST) criar ou atualizar o item de revisão correspondente a um erro, sem duplicar um item para a mesma questão fixa e tópico; a deduplicação não pode depender do texto enviado nem de identificadores derivados dele.

#### Scenario: Errar novamente um item ativo
- **WHEN** a pessoa erra de novo o mesmo conteúdo que já tem um item de revisão
- **THEN** o sistema atualiza o item existente, reinicia sua sequência de acertos e não cria uma duplicata

#### Scenario: Deduplicar erro do "Corrige meu zap"
- **WHEN** um erro de texto livre do mesmo tópico aponta para a mesma questão fixa de revisão
- **THEN** o sistema atualiza o item correspondente usando tópico e ID da questão, sem persistir o texto, trecho ou identificador derivado

#### Scenario: Reincidir em conteúdo já dominado
- **WHEN** a pessoa erra um conteúdo cujo item já havia saído da fila
- **THEN** o sistema reabre o item existente no primeiro intervalo sem criar outro item

### Requirement: Revisar erros de texto livre com questão fixa
Cada erro encontrado pelo “Corrige meu zap” DEVE (MUST) originar item vinculado ao tópico e à sua questão fixa preferencial, aprovada explicitamente no catálogo. O texto enviado não é armazenado nem usado como questão.

#### Scenario: Revisar um erro do "Corrige meu zap"
- **WHEN** a pessoa inicia uma revisão de item criado pela correção de texto
- **THEN** o sistema apresenta a questão fixa aprovada vinculada ao item, mesmo após mudança na ordem do catálogo

### Requirement: Agendar revisões espaçadas
O sistema DEVE (MUST) agendar o primeiro retorno para 1 dia após o erro e, a cada acerto consecutivo, avançar para os intervalos de 3, 7 e 14 dias; o próximo retorno é calculado a partir da data da resposta de revisão.

#### Scenario: Avançar após acerto
- **WHEN** a pessoa acerta um item em revisão antes de concluir o ciclo
- **THEN** o próximo retorno é agendado pelo próximo intervalo da sequência

#### Scenario: Reiniciar após erro
- **WHEN** a pessoa erra um item em revisão
- **THEN** a sequência de acertos zera e o próximo retorno é agendado para 1 dia depois

#### Scenario: Sair da fila após quatro acertos
- **WHEN** a pessoa acerta o item uma vez em cada intervalo de 1, 3, 7 e 14 dias
- **THEN** o sistema marca o item como dominado e o remove da fila de itens ativos

### Requirement: Listar itens vencidos
O sistema DEVE (MUST) listar itens cuja data de retorno seja igual ou anterior à data local atual, ordenados do vencimento mais antigo ao mais recente.

#### Scenario: Há itens vencidos
- **WHEN** a pessoa abre a área Revisão com itens vencidos
- **THEN** vê os itens em ordem de vencimento, com os mais antigos primeiro

#### Scenario: Fila vazia
- **WHEN** a pessoa abre a área Revisão sem itens vencidos
- **THEN** vê uma mensagem informando que não há itens para revisar

### Requirement: Limitar itens por sessão
Cada sessão DEVE (MUST) apresentar no máximo 10 itens vencidos; itens excedentes permanecem vencidos e disponíveis para sessões futuras, sem limite diário adicional.

#### Scenario: Mais de dez itens vencidos
- **WHEN** existem mais de 10 itens vencidos ao iniciar uma sessão
- **THEN** a sessão apresenta os 10 mais antigos e mantém os demais vencidos para a próxima sessão

### Requirement: Manter a revisão separada das lições novas
A revisão DEVE (MUST) acontecer em uma sessão própria, sem intercalar itens de revisão nas lições novas do MVP.

#### Scenario: Iniciar uma lição nova com revisões vencidas
- **WHEN** a pessoa inicia uma lição nova enquanto há itens vencidos
- **THEN** o sistema mantém a lição separada e não insere questões de revisão nela

### Requirement: Não penalizar ausência
O sistema DEVE (MUST) manter o progresso e exibir os itens vencidos acumulados quando a pessoa retorna após vários dias sem usar o app.

#### Scenario: Retornar após ausência
- **WHEN** a pessoa volta ao app após vários dias
- **THEN** os itens vencidos permanecem disponíveis em ordem de vencimento, sem apagar ou penalizar progresso anterior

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

### Requirement: Associar prática à revisão da habilidade
Cada lição da edição completa DEVE (MUST) ter uma questão de revisão inédita em relação à prática. Ao registrar erro, o sistema DEVE (MUST) usar a questão de revisão editorialmente vinculada à habilidade da lição, com deduplicação pelo par de tópico e ID de revisão.

#### Scenario: Duas lições aprofundam o mesmo tópico
- **WHEN** a pessoa erra em duas lições do mesmo tópico com questões de revisão distintas
- **THEN** os dois itens são identificados pelo vínculo próprio, e reincidir na mesma questão atualiza o item correspondente
