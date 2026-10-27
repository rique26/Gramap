# Spec Delta

## Purpose

Definir como a pessoa consulta progresso, XP total e tópicos em que mais erra durante o MVP.

## ADDED Requirements

### Requirement: Mostrar progresso geral
O sistema DEVE (MUST) mostrar a porcentagem de lições concluídas e a contagem de lições concluídas sobre o total disponível no conteúdo piloto.

#### Scenario: Há lições concluídas
- **WHEN** a pessoa abre as estatísticas após concluir lições
- **THEN** vê o percentual e a contagem atualizados em relação ao conteúdo disponível no MVP

#### Scenario: Nenhuma lição concluída
- **WHEN** a pessoa abre as estatísticas antes de concluir qualquer lição
- **THEN** vê 0% e a contagem de 0 lições concluídas sobre o total disponível

### Requirement: Ordenar tópicos por ocorrências de erro
O sistema DEVE (MUST) mostrar os tópicos gramaticais por quantidade decrescente de erros registrados, contando ocorrências de erro e não apenas itens únicos da fila de revisão.

#### Scenario: Há erros em vários tópicos
- **WHEN** existem erros registrados em mais de um tópico
- **THEN** as estatísticas apresentam os tópicos em ordem decrescente de ocorrências

#### Scenario: Não há erros registrados
- **WHEN** a pessoa abre as estatísticas sem erros registrados
- **THEN** o sistema apresenta um estado vazio para os tópicos com erros

### Requirement: Mostrar XP total
O sistema DEVE (MUST) mostrar o XP total acumulado nas estatísticas e no perfil com o mesmo valor.

#### Scenario: XP atualizado
- **WHEN** o XP da pessoa muda após a primeira conclusão de uma lição
- **THEN** o novo total aparece de forma consistente no perfil e nas estatísticas

### Requirement: Limitar estatísticas ao escopo do MVP
As estatísticas do MVP DEVE (MUST)M limitar-se ao progresso geral, tópicos com mais erros e XP total.

#### Scenario: Abrir estatísticas no MVP
- **WHEN** a pessoa consulta as estatísticas
- **THEN** o sistema não apresenta cartões de streak, melhor sequência ou ranking
