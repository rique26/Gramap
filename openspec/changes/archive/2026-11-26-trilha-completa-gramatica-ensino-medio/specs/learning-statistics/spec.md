# Delta de estatísticas

## MODIFIED Requirements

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
