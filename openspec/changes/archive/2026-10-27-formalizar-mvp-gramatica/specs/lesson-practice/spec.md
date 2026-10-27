# Spec Delta

## Purpose

Define a prática de lições curtas com conteúdo revisado, feedback imediato, recuperação de progresso e recompensa única por conclusão.

## ADDED Requirements

### Requirement: Lições com questões fixas
Cada lição do MVP DEVE (MUST) conter de 3 a 6 questões fixas e revisadas de múltipla escolha, cada uma com quatro alternativas, uma resposta correta e um tópico gramatical associado.

#### Scenario: Abrir uma questão
- **WHEN** a pessoa inicia ou retoma uma lição
- **THEN** o sistema mostra a questão fixa, as quatro alternativas, o tópico e a posição atual sobre o total de questões

### Requirement: Confirmar resposta e receber feedback
O sistema DEVE (MUST) exigir a confirmação de uma alternativa antes de revelar o feedback e, após a confirmação, mostrar acerto ou erro, a resposta correta e uma explicação curta.

#### Scenario: Confirmar uma resposta correta
- **WHEN** a pessoa confirma a alternativa correta
- **THEN** o sistema registra a resposta e apresenta feedback de acerto e a explicação

#### Scenario: Confirmar uma resposta incorreta
- **WHEN** a pessoa confirma uma alternativa incorreta
- **THEN** o sistema registra o erro e apresenta feedback de erro, a alternativa correta e a explicação

### Requirement: Bloquear alteração após feedback
Depois de apresentar o feedback, o sistema DEVE (MUST) impedir a alteração da resposta daquela questão e permitir avançar para a próxima questão ou concluir a lição.

#### Scenario: Tentar trocar uma resposta confirmada
- **WHEN** a pessoa já recebeu feedback para a questão
- **THEN** o sistema mantém a resposta registrada e não permite selecionar outra alternativa

### Requirement: Retomar lição interrompida
O sistema DEVE (MUST) persistir cada resposta confirmada e permitir retomar uma lição interrompida na questão pendente, preservando as respostas anteriores mesmo após encerramento abrupto do app.

#### Scenario: Retomar após fechar o app
- **WHEN** a pessoa reabre o app após sair no meio de uma lição
- **THEN** o sistema restaura a lição e as respostas confirmadas, apresentando a próxima questão ainda não respondida

### Requirement: Exibir resultado da lição
Ao concluir uma lição, o sistema DEVE (MUST) exibir acertos sobre o total, quantidade de erros, XP concedido e tópicos enviados para revisão com suas quantidades.

#### Scenario: Concluir uma lição com erros
- **WHEN** a pessoa conclui uma lição com respostas incorretas
- **THEN** o resultado mostra o desempenho, o XP concedido e os tópicos e quantidades que entraram na revisão

### Requirement: Conceder XP uma única vez por lição
O sistema DEVE (MUST) conceder 10 XP por resposta correta somente na primeira conclusão de cada lição; refazer uma lição concluída não concede XP adicional.

#### Scenario: Primeira conclusão
- **WHEN** a pessoa conclui uma lição pela primeira vez
- **THEN** o sistema concede 10 XP para cada resposta correta dessa conclusão

#### Scenario: Refazer uma lição concluída
- **WHEN** a pessoa conclui novamente uma lição já concluída
- **THEN** o sistema atualiza o resultado da tentativa sem acrescentar XP ao total

### Requirement: Funcionar sem conexão
O sistema DEVE (MUST) permitir iniciar, responder e concluir lições cujo conteúdo já esteja carregado sem exigir conexão à internet.

#### Scenario: Estudar offline
- **WHEN** a pessoa abre uma lição carregada enquanto está sem conexão
- **THEN** todas as questões, respostas, feedbacks e resultados da lição continuam disponíveis
