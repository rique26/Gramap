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
O sistema DEVE (MUST) mostrar nome de exibição, nível e XP total e apresentar a progressão nos mundos publicados, com nome, tema e fases concluídas sobre as fases disponíveis em cada mundo.

#### Scenario: Perfil com progresso
- **WHEN** a pessoa abre o perfil depois de concluir a última lição de uma fase
- **THEN** vê nome, nível, XP e a contagem de fases concluídas atualizada no mundo correspondente

#### Scenario: Conteúdo posterior ao piloto
- **WHEN** a pessoa consulta a trilha e um mundo planejado ainda não foi publicado
- **THEN** o sistema não apresenta esse mundo como disponível para estudo

### Requirement: Continuar a progressão
O sistema DEVE (MUST) oferecer uma ação de continuação que priorize a lição em andamento e, quando não houver uma, abra a próxima lição publicada incompleta elegível.

#### Scenario: Há lição em andamento
- **WHEN** a pessoa aciona “Continuar” e existe uma tentativa salva
- **THEN** abre a lição da tentativa no exercício pendente

#### Scenario: Não há lição em andamento
- **WHEN** a pessoa aciona “Continuar” sem tentativa salva
- **THEN** abre a próxima lição incompleta elegível na ordem da trilha

### Requirement: Mapa visual do mundo piloto
O sistema DEVE (MUST) mostrar o mapa do mundo selecionado, com um nó por fase publicada e estados de disponibilidade distintos por forma, ícone ou texto, além de cor. Cada nó interativo oferece área de toque mínima de 48 dp.

#### Scenario: Abrir o mapa piloto
- **WHEN** a pessoa abre o mapa na versão que ainda distribui apenas o piloto
- **THEN** a apresentação preserva os três acessos do piloto e o progresso correspondente

#### Scenario: Verificar os estados das fases
- **WHEN** a pessoa percorre o mapa de um mundo publicado
- **THEN** os estados concluído, disponível e bloqueado são distinguíveis sem depender apenas de cor

#### Scenario: Abrir O Alicerce completo
- **WHEN** a pessoa abre O Alicerce após a publicação das nove fases aprovadas
- **THEN** vê nove nós, um por fase, e não um nó por lição

### Requirement: Consultar uma fase selecionada
O sistema DEVE (MUST) mostrar nome, estado, contagem de lições concluídas sobre o total e a lista de lições da fase selecionada. O painel informa o pré-requisito quando o início estiver bloqueado.

#### Scenario: Selecionar uma fase disponível
- **WHEN** a pessoa seleciona uma fase publicada e disponível com uma lição concluída
- **THEN** vê a contagem 1 de 3 e as três lições com seus estados

#### Scenario: Selecionar uma fase bloqueada
- **WHEN** a pessoa seleciona uma fase cujo pré-requisito não foi concluído
- **THEN** o painel explica a condição para desbloqueio e impede iniciar suas lições

### Requirement: Liberar fases em sequência
O sistema DEVE (MUST) liberar a próxima lição elegível ao concluir a anterior e liberar a próxima fase ao concluir todas as lições da fase precedente. A progressão depende da conclusão das lições. A pessoa avança independentemente da nota e sem fase-chefe. A mesma ordem vale entre mundos publicados.

#### Scenario: Concluir a última lição de uma fase
- **WHEN** a pessoa conclui a terceira lição da fase e a próxima fase está publicada
- **THEN** a fase atual é concluída e a primeira lição da próxima fase é liberada

#### Scenario: Concluir uma fase com respostas incorretas
- **WHEN** a pessoa conclui as lições da fase, mesmo com respostas incorretas
- **THEN** a próxima fase publicada é liberada e as posteriores permanecem bloqueadas até sua vez

#### Scenario: Concluir a última fase do piloto
- **WHEN** a pessoa termina a última lição disponível na versão exclusivamente piloto
- **THEN** o mapa mostra o piloto concluído e não oferece lição ainda não publicada

#### Scenario: Refazer fase concluída
- **WHEN** a pessoa seleciona uma fase concluída
- **THEN** pode refazer suas lições sem perder progresso nem receber novamente o XP da primeira conclusão
