# Relatório de auditoria exploratória

**Veredito:** as telas cobrem os principais caminhos felizes, mas não todos os requisitos funcionais nem os estados necessários para modelar o MVP. Também há recursos de pós-MVP nos protótipos que a documentação exclui do MVP. A seção 7 do documento já registra boa parte desses limites; falta alinhar os desenhos a essas regras. Consulte [requisitos-base.md — diferenças de escopo](requisitos-base.md#7-diferenças-entre-as-telas-e-o-escopo-do-mvp).

As 12 imagens também não representam 12 telas do app em escopo: a tela 11 é de ranking pós-MVP, a 12 é material promocional e a tela 3 é identificada como versão anterior. O maior fluxo de produto ausente é a Revisão: há atalhos para ela, mas nenhuma tela da fila ou da sessão.

## Cobertura dos requisitos

| Requisitos | Diagnóstico |
|---|---|
| **RF-01 a RF-03 — início e perfil** | Parcial. A tela 1 mostra “Começar”, e a tela 8 mostra nome, nível e XP. Não há estado para informar o nome; a saudação “Lucas” está fixa no protótipo. O bloco do perfil também tem texto sobreposto. |
| **RF-04 — login e sincronização** | Pós-MVP e corretamente ausente. |
| **RF-05 a RF-08 — mundos, fases, continuação e desbloqueio** | Parcial e com conflito de escopo. As telas 2, 3, 8 e 10 exibem progresso e estados, mas as telas de fases usam mapas de ilhas, embora o MVP peça uma lista simples. Há cinco mundos visíveis, apesar de o MVP prever apenas um conjunto piloto. |
| **RF-09 a RF-11 — mapa visual, bloqueio por nota, nivelamento e fluência** | Pós-MVP. Mapas visuais aparecem nas telas 3 e 10, contrariando a regra de deixar o mapa de ilhas para depois. Bloqueio sequencial simples é MVP; bloqueio por nota e fase-chefe não são. |
| **RF-12 a RF-20 — lições e exercícios** | Parcial. A tela 4 mostra tópico, alternativas, feedback e botão “Próxima”, mas apenas o estado de resposta correta. O contador `2/7` sugere sete questões, fora do limite de 3 a 6; o resultado da tela 5 mostra `4/5`. Faltam estados de resposta errada, confirmação antes do feedback e saída/retomada. Conteúdo fixo e revisado não é verificável pela imagem. Outros tipos de exercício e geração por IA são pós-MVP e não aparecem, corretamente. |
| **RF-21 a RF-24 — resultado** | Em geral, cobertos: `4/5`, `1 erro`, `+40 XP`, item para revisar e as ações esperadas aparecem na tela 5. O XP é coerente com 10 por acerto. O título do resultado, porém, tem texto sobreposto. |
| **RF-25 a RF-31 — registro e revisão espaçada** | Lacuna importante. A tela 5 informa que há item para revisão, mas não há tela para consultar os vencidos, começar ou conduzir a sessão, ver a fila vazia ou concluir uma revisão. Datas, intervalos, respostas e duplicidade também não são demonstráveis nas telas. |
| **RF-32 — revisão intercalada em lições novas** | Pós-MVP e ausente, corretamente. Deve ficar claro que isso não se aplica à sessão separada de revisão do MVP. |
| **RF-33 a RF-42 — correção de texto com IA** | Parcial. A tela 6 cobre o campo e o contador de 500 caracteres; a tela 7 mostra correções e informa que os erros foram para a fila. Faltam aviso de privacidade, cota restante, cota esgotada, estado sem erros, carregamento, falha com nova tentativa e preservação do texto. A tela 7 tem trechos sobrepostos, dificultando distinguir original e correção. Contrato da resposta, timeout e intermediário seguro são requisitos de serviço, não comprováveis pela imagem. Tutor de IA é pós-MVP e está ausente. |
| **RF-43 a RF-45 — progresso e estatísticas** | Parcial. A tela 9 exibe progresso e tópicos com contagem, e mostra XP. Mas `23%` não corresponde a `12 de 50` — o cálculo é 24% — e 50 lições não está alinhado ao conjunto piloto. |
| **RF-46 a RF-48 — estatísticas extras, streak, vidas e ranking** | Vazamento de escopo. A tela 9 inclui cartões pós-MVP; as telas 2 e 8 exibem streak e vidas; e a tela 11 apresenta ranking semanal. A documentação os classifica corretamente como pós-MVP, mas os desenhos ainda os apresentam como parte do produto. |
| **RF-49 a RF-52 — persistência e offline** | Persistência, recuperação após fechamento abrupto, segurança da API e funcionamento offline não podem ser validados por telas estáticas; precisam de regras e critérios de aceite. A tela 6 indica que a correção precisa de internet, mas não representa os estados de falha. Sincronização é pós-MVP e está ausente. |

Para rastrear requisitos e prioridades, consulte a [tabela funcional do documento](requisitos-base.md#3-requisitos-funcionais) e a [tabela de diferenças entre telas e MVP](requisitos-base.md#7-diferenças-entre-as-telas-e-o-escopo-do-mvp).

## Lacunas e aprimoramentos prioritários

### 1. Completar o fluxo de Revisão

A navegação da tela 2 e o botão da tela 5 levam a uma área sem protótipo. Para fechar esse fluxo, desenharia pelo menos:

- fila com itens vencidos ordenados, quantidade de itens da sessão e estado vazio;
- sessão de revisão com enunciado, resposta, feedback de acerto/erro e conclusão;
- comportamento para mais de 10 itens vencidos, preservando os restantes para depois;
- retomada da sessão se o app fechar durante a revisão.

Há também uma lacuna de modelagem: erros de lições têm uma questão associada; erros do “Corrige meu zap” têm trecho e tópico. O requisito manda ambos para revisão, mas não define **o que o usuário fará para revisar um erro vindo de um texto livre**. É preciso decidir se haverá uma pergunta de revisão própria, uma questão fixa do tópico ou outra forma.

### 2. Separar o registro de erros da fila de revisão

O documento exige registrar cada resposta errada e também evitar duplicatas na fila. Convém distinguir o histórico de ocorrências — necessário para estatísticas — do item de revisão deduplicado. Caso contrário, atualizar um item existente pode apagar a contagem de erros que alimenta a tela 9.

A chave de deduplicação proposta para erros do texto é “tópico + trecho incorreto normalizado”, mas não há uma regra equivalente definida para questões da lição, nem para um erro que reapareça depois de o item ter saído da fila. Consulte os [parâmetros a decidir](requisitos-base.md#6-regras-de-negócio-e-parâmetros-a-definir).

### 3. Resolver a regra dos intervalos

A proposta lista intervalos de **1, 3, 7 e 14 dias**, mas também propõe remover o item após **3 acertos seguidos**. Se cada acerto avança um intervalo, o item sai antes de usar o intervalo de 14 dias. Definam quantos acertos são necessários, se o primeiro intervalo começa no primeiro erro e a partir de qual data se calcula o próximo retorno quando o usuário revisa com atraso.

Também falta decidir se “10 itens por sessão” é somente um limite por sessão ou se haverá um limite diário. O documento já registra essa questão em aberto.

### 4. Projetar os estados do “Corrige meu zap”

O aviso atual diz que a função usa internet, mas não que o texto sai do aparelho. O requisito não funcional exige esse aviso, e a retenção do texto após a correção continua em aberto. Definam o momento e o conteúdo do aviso antes de finalizar a tela. Consulte os requisitos de [privacidade e segurança](requisitos-base.md#4-requisitos-não-funcionais-resumo) e as [perguntas em aberto](requisitos-base.md#8-perguntas-em-aberto).

Além do resultado com erros já desenhado, faltam estados para:

- texto vazio ou acima do limite;
- envio em andamento;
- texto sem erros;
- falha por conexão, serviço, timeout ou resposta inválida, com texto preservado e nova tentativa;
- limite diário atingido, número de correções restantes e momento de liberação.

Também precisam de regra para saber se falhas consomem a cota diária e como o limite se renova.

### 5. Alinhar o conteúdo e os indicadores

A seção de lição mostra `2/7`, mas o requisito limita cada lição a 3–6 questões e o resultado mostra total de 5. Confirmem se o `7` é realmente o total de questões; se não for, mudem o rótulo para esclarecer o que está sendo contado.

Há outra inconsistência entre a home, que aponta “Fase 1 — Acentuação”, e a tela 3, que apresenta “Fase 2 — Acentuação”. Definam a unidade de progresso — mundo, fase, lição ou questão — e usem os mesmos nomes e totais em todo o fluxo.

O total de lições das estatísticas deve refletir o conteúdo de fato incluído no MVP, e a porcentagem deve ser calculada a partir dos mesmos números exibidos.

### 6. Limpar os limites de escopo e revisar a renderização

Para o MVP, a recomendação é deixar visível apenas o conjunto piloto, converter a navegação de fases para lista simples e retirar streak, vidas, ranking e cartões estatísticos pós-MVP. Se as telas futuras forem mantidas no conjunto de protótipos, devem ser identificadas claramente como **pós-MVP — fora desta entrega**; a tela 12 deve permanecer separada como peça promocional.

Além do escopo, as imagens mostram problemas de legibilidade: título sobreposto no resultado da tela 5, conteúdo sobreposto na tela 7, texto do perfil na tela 8 e cabeçalho parcialmente encoberto na tela 2. Todas as telas têm 390 × 844 px; falta verificar o fluxo em um segundo tamanho, como prevê o documento. Consulte os [requisitos não funcionais](requisitos-base.md#4-requisitos-não-funcionais-resumo).

## Decisões a fechar antes das especificações formais

As decisões que mais afetam o modelo e os fluxos são: como revisar erros vindos de textos livres; como deduplicar e reabrir erros resolvidos; como reconciliar intervalos com o número de acertos; o limite por sessão versus por dia; a retenção do texto enviado à IA; e se refazer uma lição concede XP novamente. As últimas duas já constam entre as perguntas do documento, mas precisam de resposta antes de detalhar os critérios de aceite.
