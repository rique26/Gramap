# Specification

## Purpose

Definir a prática de lições curtas com conteúdo revisado, feedback imediato, recuperação de progresso e recompensa única por conclusão.

## Requirements

### Requirement: Lições com questões fixas
Cada lição DEVE (MUST) conter exercícios fixos, revisados e associados a tópico, gabarito e explicação. As lições da edição completa têm seis exercícios no total, considerando todos os formatos. Cada múltipla escolha oferece quatro alternativas distintas e uma correta. A combinação de formatos segue o objetivo editorial.

#### Scenario: Abrir uma questão
- **WHEN** a pessoa inicia ou retoma uma lição
- **THEN** o sistema mostra enunciado, tópico, posição e interação do formato correspondente

#### Scenario: Contar os exercícios da lição
- **WHEN** a pessoa abre uma lição com mais de um formato
- **THEN** o progresso considera os seis exercícios no total

#### Scenario: Lição de análise de texto
- **WHEN** todos os seis exercícios de uma lição de análise são de múltipla escolha e foram aprovados
- **THEN** o catálogo pode publicá-la como lição completa

### Requirement: Confirmar resposta e receber feedback
O sistema DEVE (MUST) exigir que a pessoa confirme a resposta montada ou selecionada antes de revelar o feedback e, após a confirmação, mostrar acerto ou erro, a resposta correta e uma explicação curta.

#### Scenario: Confirmar uma resposta correta
- **WHEN** a pessoa confirma a alternativa correta
- **THEN** o sistema registra a resposta e apresenta feedback de acerto e a explicação

#### Scenario: Confirmar uma resposta incorreta
- **WHEN** a pessoa confirma uma alternativa incorreta
- **THEN** o sistema registra o erro e apresenta feedback de erro, a alternativa correta e a explicação

#### Scenario: Confirmar uma frase montada corretamente
- **WHEN** a pessoa confirma a sequência correta de peças
- **THEN** o sistema apresenta feedback de acerto e a explicação curta

#### Scenario: Confirmar uma frase montada incorretamente
- **WHEN** a pessoa confirma uma sequência diferente da única ordem prevista
- **THEN** o sistema apresenta feedback de erro, a ordem correta e a explicação curta

#### Scenario: Confirmar a identificação do erro
- **WHEN** a pessoa confirma o trecho que contém o erro intencional
- **THEN** o sistema apresenta feedback de acerto e a explicação curta

#### Scenario: Confirmar um trecho sem o erro
- **WHEN** a pessoa confirma um trecho diferente do erro intencional
- **THEN** o sistema apresenta feedback de erro, destaca o trecho correto e explica a correção

### Requirement: Bloquear alteração após feedback
Depois de apresentar o feedback para qualquer formato de exercício, o sistema DEVE (MUST) impedir a alteração da resposta confirmada e permitir avançar para o próximo exercício ou concluir a lição.

#### Scenario: Tentar trocar uma resposta confirmada
- **WHEN** a pessoa já recebeu feedback para o exercício
- **THEN** o sistema mantém a resposta registrada e não permite selecionar ou montar outra resposta

### Requirement: Retomar lição interrompida
O sistema DEVE (MUST) persistir cada resposta confirmada de qualquer formato e permitir retomar uma lição interrompida no exercício pendente, preservando as respostas anteriores mesmo após encerramento abrupto do app.

#### Scenario: Retomar após fechar o app
- **WHEN** a pessoa reabre o app após sair no meio de uma lição
- **THEN** o sistema restaura a lição e as respostas confirmadas, apresentando o próximo exercício ainda não respondido

### Requirement: Exibir resultado da lição
Ao concluir uma lição, o sistema DEVE (MUST) exibir acertos sobre o total de exercícios, quantidade de erros, XP concedido e tópicos enviados para revisão com suas quantidades, considerando todos os formatos.

#### Scenario: Concluir uma lição com erros
- **WHEN** a pessoa conclui uma lição após errar exercícios de formatos diferentes
- **THEN** o resultado mostra acertos e erros totais, o XP concedido e os tópicos e quantidades enviados para revisão

### Requirement: Conceder XP uma única vez por lição
O sistema DEVE (MUST) conceder 10 XP por exercício respondido corretamente, independentemente do formato, somente na primeira conclusão de cada lição; refazer uma lição concluída não concede XP adicional.

#### Scenario: Primeira conclusão
- **WHEN** a pessoa conclui uma lição pela primeira vez com acertos em mais de um formato
- **THEN** o sistema concede 10 XP por exercício respondido corretamente

#### Scenario: Refazer uma lição concluída
- **WHEN** a pessoa conclui novamente uma lição já concluída
- **THEN** o sistema atualiza o resultado da tentativa sem acrescentar XP ao total

### Requirement: Funcionar sem conexão
O sistema DEVE (MUST) permitir iniciar, responder e concluir sem internet as lições de conteúdo fixo já carregadas, em todos os formatos disponíveis.

#### Scenario: Estudar offline
- **WHEN** a pessoa abre uma lição carregada enquanto está sem conexão
- **THEN** as questões de múltipla escolha, montagem de frase, identificação de erro, feedback e resultados continuam disponíveis

### Requirement: Montar frase por seleção de peças
O sistema DEVE (MUST) permitir montar uma frase fixa e revisada selecionando peças por toque, com uma única ordem correta e clara para cada exercício.

#### Scenario: Montar e corrigir a sequência antes de confirmar
- **WHEN** a pessoa seleciona peças para formar uma frase e toca numa peça já incluída
- **THEN** o sistema adiciona a peça na resposta na ordem selecionada ou a remove da resposta antes da confirmação

### Requirement: Identificar um erro em um trecho
O sistema DEVE (MUST) apresentar em cada exercício de caça ao erro um único erro gramatical intencional para a pessoa identificar por meio da seleção do trecho exato.

#### Scenario: Selecionar o trecho com erro
- **WHEN** a pessoa seleciona o trecho que contém o erro intencional
- **THEN** o sistema mantém essa seleção para confirmação e feedback

### Requirement: Registrar erros de todos os formatos
Uma resposta incorreta confirmada em qualquer formato DEVE (MUST) ser registrada para seu tópico gramatical e enviada à fila de revisão existente.

#### Scenario: Revisar um erro de formato novo
- **WHEN** a pessoa erra um exercício de montagem de frase ou de caça ao erro
- **THEN** o erro fica associado ao tópico do exercício e aparece no resultado da lição como enviado para revisão

### Requirement: Ensinar antes da prática
Cada lição da edição completa DEVE (MUST) exibir objetivo, teoria curta e exemplo comentado antes de iniciar a prática, mantendo-os disponíveis para consulta.

#### Scenario: Iniciar uma lição nova
- **WHEN** a pessoa abre uma lição ainda não iniciada
- **THEN** pode ler a explicação e o exemplo antes de responder e consultar essa seção sem registrar resposta nem mudar sua posição

### Requirement: Acessar a revisão pelo resultado
A tela de resultado DEVE (MUST) oferecer acesso à área de revisão quando a lição enviar itens para a fila. A disponibilidade do item respeita seu vencimento.

#### Scenario: Concluir uma lição com erros hoje
- **WHEN** a pessoa aciona o atalho de revisão no resultado
- **THEN** abre a área de revisão, que informa a situação da fila e mantém os prazos programados
