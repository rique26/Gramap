# Delta de prática das lições

## MODIFIED Requirements

### Requirement: Lições com questões fixas
Cada lição DEVE (MUST) conter exercícios fixos, revisados e associados a tópico, gabarito e explicação. As lições da edição completa têm seis exercícios. Cada múltipla escolha oferece quatro alternativas distintas e uma correta. A combinação de formatos segue o objetivo editorial.

#### Scenario: Abrir uma questão
- **WHEN** a pessoa inicia ou retoma uma lição
- **THEN** o sistema mostra enunciado, tópico, posição e interação do formato correspondente

#### Scenario: Contar os exercícios da lição
- **WHEN** a pessoa abre uma lição com mais de um formato
- **THEN** o progresso considera os seis exercícios no total

#### Scenario: Lição de análise de texto
- **WHEN** todos os seis exercícios de uma lição de análise são de múltipla escolha e foram aprovados
- **THEN** o catálogo pode publicá-la como lição completa

## ADDED Requirements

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
