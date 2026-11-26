# Specification

## Purpose

Definir como a pessoa consulta progresso, XP total e tópicos em que mais erra durante o MVP.

## Requirements

### Requirement: Mostrar progresso geral
O sistema DEVE (MUST) mostrar a porcentagem e a contagem de lições publicadas concluídas sobre o total de lições publicadas. O cálculo usa IDs únicos e exclui material planejado sem publicação.

#### Scenario: Há lições concluídas
- **WHEN** a pessoa conclui lições publicadas em mundos diferentes
- **THEN** o total concluído e o percentual consideram todas essas lições sem duplicação

#### Scenario: Nenhuma lição concluída
- **WHEN** a pessoa abre as estatísticas antes de concluir uma lição
- **THEN** vê 0% e a contagem de 0 lições concluídas sobre o total publicado

#### Scenario: O catálogo recebe um novo lote
- **WHEN** o número de lições publicadas aumenta, sem novas conclusões nem retirada de lições do escopo em exibição
- **THEN** o denominador aumenta, a contagem concluída permanece e o percentual reflete os valores apresentados

#### Scenario: Histórico anterior à trilha ampliada
- **WHEN** a pessoa concluiu lições do piloto cujos lugares ainda não foram publicados na trilha ampliada
- **THEN** a interface mantém essas conclusões consultáveis no histórico do piloto e informa o total da trilha publicada em separado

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
