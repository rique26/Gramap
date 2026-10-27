# Design

## Context

`LearningHomeScreen` hoje mostra três `LessonStage` em uma lista; cada estágio envolve uma `PilotLesson` do catálogo de O Alicerce. `LearningNavigation` não tem uma rota de mapa. A prática, o repositório e `AnswerEntity` assumem múltipla escolha e guardam `selectedOptionIndex`; `AppDatabase` está na versão 1. O registro de resposta, ocorrência de erro, fila de revisão e avanço da lição já ocorre em uma transação local.

O catálogo existente contém três lições fixas e revisadas. O procedimento editorial atual cobre questões de múltipla escolha, então precisa ganhar critérios para ordenar peças de frase e identificar um trecho com erro. As imagens em `docs/design` e o commit `ecf55b2` orientam a direção visual; seus cinco mundos, contagem de sete fases e 12 nós demonstrativos não definem o conteúdo desta fatia.

## Goals / Non-Goals

**Goals:**

- Exibir o mapa de O Alicerce com uma fase para cada uma das três lições atuais.
- Levar da fase selecionada ao painel de progresso e, pela ação Continuar, à lição correspondente.
- Incluir respostas de múltipla escolha, montagem de frase e caça ao erro no mesmo fluxo persistente de lição.
- Preservar XP, registro de erros, revisão por tópico e uso offline para todos os formatos.

**Non-Goals:**

- Exibir os outros quatro mundos ou acrescentar fases sem lições disponíveis.
- Introduzir bloqueio por nota mínima, fase-chefe, geração de exercícios por IA ou novos formatos na sessão de revisão.
- Implementar ranking, sincronização, tutor ou outras linhas de backlog.
- Reutilizar o `App.kt` extenso do commit histórico como código do produto.
- Declarar concluídos os follow-ups pré-distribuição de latência do intermediário, API 24 e revisão completa de acessibilidade e protótipos.

## Decisions

### Manter o mapa numa rota própria e preservar a Home como entrada

Adicionar uma rota de mapa ao grafo de aprendizagem. A Home oferece acesso ao mapa; a rota apresenta o mundo e mantém o painel da fase selecionada visível junto ao caminho. Continuar navega para a `LessonPracticeRoute` da lição ligada à fase. Se houver uma lição em andamento, o mapa seleciona essa fase para que Continuar retome o ponto salvo; sem lição em andamento, seleciona a fase atual.

Uma rota dedicada mantém a navegação e as ações existentes da Home separadas da ilustração, que precisa de área rolável própria. Incorporar o mapa inteiro na lista atual da Home reduziria rotas, mas colocaria o percurso longo junto ao perfil, revisão, estatísticas e correção de texto.

### Usar fase como nó e mapear uma lição por fase no piloto

Representar o mundo piloto O Alicerce como contêiner das três fases derivadas da ordem das lições existentes. Cada fase mantém um identificador, título, referência à lição e estado de progresso. Não criar dados vazios para os quatro mundos ou fases futuras só para igualar as imagens de referência.

A fase só fica concluída depois de todos os exercícios da lição terem resposta confirmada. A próxima fase é liberada independentemente da quantidade de acertos. Fases concluídas podem ser refeitas pelas regras já existentes, sem XP adicional na repetição.

### Tratar exercícios como variantes de um mesmo item de lição

Representar os itens como variantes tipadas no domínio: múltipla escolha guarda opções e uma opção correta; montagem de frase guarda peças estáveis e uma única ordem correta; caça ao erro guarda um texto e um único trecho-alvo com sua correção. Todas as variantes carregam tópico, enunciado e explicação revisada.

Montagem de frase adiciona peças à resposta por toque e permite removê-las tocando nelas antes da confirmação. Caça ao erro seleciona o trecho-alvo exato. Depois da confirmação, todas as variantes usam o mesmo feedback binário, resposta correta e explicação. O catálogo editorial evita frases com mais de uma ordem gramaticalmente válida.

Uma alternativa seria manter uma tela e um contrato de resposta independentes por formato. Variantes tipadas mantêm a ordem dos exercícios, o contador, a confirmação, o feedback e o resultado como partes comuns da lição.

### Preservar o fluxo de erro, revisão e XP

Uma resposta errada em qualquer formato grava uma ocorrência no tópico da atividade e encaminha o item à fila de revisão existente, que continua usando questões fixas de múltipla escolha. A pontuação de resultado continua binária por exercício: 10 XP por acerto na primeira conclusão da lição, sem XP adicional ao refazê-la.

Não persistir respostas parciais antes de confirmar, seguindo o fluxo atual. Cada resposta confirmada guarda a representação tipada necessária para retomar a lição após o encerramento do app.

### Persistir respostas tipadas com migração de Room

Generalizar o modelo de resposta no domínio e no contrato do repositório. Na tabela `answers`, guardar um discriminador de formato e um payload serializado: índice para múltipla escolha, sequência de identificadores de peças para montagem de frase e identificador do trecho para caça ao erro. `kotlinx.serialization.json` já é uma dependência do módulo compartilhado; não é necessário adicionar uma biblioteca.

Elevar a versão da base Room e migrar as respostas v1, convertendo cada `selectedOptionIndex` em uma resposta tipada de múltipla escolha. Preservar identificadores de tentativa e exercício, correção, horário, progresso, XP, ocorrências e fila de revisão. A chave única por tentativa e item continua impedindo resposta duplicada.

Manter a gravação da resposta, do erro derivado e do avanço da lição dentro da transação existente. Isso mantém a recuperação local consistente entre formatos e evita um caminho de persistência separado para cada exercício.

### Aplicar a referência visual sem copiar o protótipo

Construir a tela com os padrões Compose/Material 3 atuais. Usar as ilhas flutuantes, o caminho sinuoso, os marcadores e o painel de fase de `ecf55b2` e das telas 3 e 10 de `docs/design` como referência de composição. Os SVGs históricos podem informar a direção de arte; a implementação não depende de reaproveitar arquivos nem código do commit.

Os estados de fase devem usar ícone, texto e semântica acessível, além de cor. Os alvos interativos devem ter pelo menos 48 dp e o caminho precisa funcionar com rolagem e fontes ampliadas. A revisão visual completa e o TalkBack de todas as telas continuam como follow-up pré-distribuição.

### Ampliar a revisão editorial para os novos formatos

Estender o procedimento editorial do catálogo com campos e critérios por formato. Revisores devem confirmar o tópico, o trecho exato do erro e sua correção, ou a unicidade da sequência montada, além de validar a explicação. A aprovação final continua vinculada à versão exata do catálogo antes da distribuição.

## Risks / Trade-offs

- **A migração pode comprometer progresso local existente.** Migrar os registros de resposta sem apagar tentativas, XP ou erros e bloquear a distribuição se a migração não preservar o banco v1.
- **A seleção de trecho pode ficar difícil em telas pequenas ou com fonte ampliada.** Usar alvos de toque claros, realce que não dependa só de cor e rótulos semânticos; considerar o follow-up completo de acessibilidade antes da distribuição.
- **Uma frase correta pode ter mais de uma ordem aceitável.** Incluir somente itens cuja revisão editorial confirme uma ordem única.
- **A ilustração pode ocupar muito espaço em aparelhos compactos.** Permitir rolagem do mapa e manter o painel da fase utilizável sem cobrir nós interativos.
- **O protótipo sugere conteúdo além do catálogo atual.** Exibir apenas os três nós com lições reais de O Alicerce e tratar nomes e contagens restantes como referências, sem marcadores vazios.

## Migration Plan

1. Atualizar o esquema Room com uma migração v1 → v2 para respostas tipadas, preservando as respostas atuais de múltipla escolha e todo o progresso relacionado.
2. Carregar as três fases de O Alicerce a partir das três lições existentes, sem criar fases sem conteúdo.
3. Validar a migração e o caminho de resposta local antes de qualquer distribuição. A versão anterior não lê o esquema novo; se surgir falha depois da migração, corrigir com uma atualização para frente. Não descartar dados para fazer downgrade.
