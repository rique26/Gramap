# Currículo de gramática do Gramap

Base de autoria dos três anos do Ensino Médio. O curso organiza o português brasileiro em cinco mundos, da leitura dos sons e da escrita à edição de períodos, textos e redações.

**Estado editorial.** A matriz contém 150 lições, 900 exercícios de prática e 150 questões de revisão. O Alicerce e O Império das Palavras foram aprovados na versão 1 e incluídos no catálogo local, com 19 fases, 57 lições, 342 exercícios e 57 questões de revisão. Os três mundos restantes aguardam revisão humana e aprovação da versão exata. Os mapas do app e o formato de publicação constam na [proposta de implementação](../../openspec/changes/trilha-completa-gramatica-ensino-medio/proposal.md).

O [formato do catálogo](formato-do-catalogo.md) descreve a conversão e registra a aprovação dos dois primeiros lotes. Os [IDs legados](ids-legados-do-piloto.md) registram os vínculos com o piloto.

## Sumário

| Ano | Mundo | Fases | Lições | Prática | Revisão |
| --- | --- | ---: | ---: | ---: | ---: |
| 1º | [O Alicerce](01-o-alicerce.md) | 9 | 27 | 162 | 27 |
| 1º | [O Império das Palavras](02-o-imperio-das-palavras.md) | 10 | 30 | 180 | 30 |
| 2º | [A Engenharia da Frase](03-a-engenharia-da-frase.md) | 12 | 36 | 216 | 36 |
| 2º | [A Teia das Orações](04-a-teia-das-oracoes.md) | 9 | 27 | 162 | 27 |
| 3º | [O Mestrado](05-o-mestrado.md) | 10 | 30 | 180 | 30 |
| **Total** | **5 mundos** | **50** | **150** | **900** | **150** |

Cada documento segue a ordem do mundo. Um mapa mostra um nó por fase. Cada fase agrega três lições, com teoria, exemplo comentado e exercícios. O gabarito é acompanhado de feedback. O item marcado **Revisão** usa um exemplo novo e aparece na sessão de revisão espaçada.

## Progressão do curso

- **1º ano.** Distinguir sons e grafia, fazer escolhas ortográficas e interpretar como as classes de palavras funcionam. O Alicerce apresenta variação linguística desde o início.
- **2º ano.** Explicar como os termos se organizam e como as orações se relacionam. Praticar regência, crase, concordância, colocação, pontuação e reescrita.
- **3º ano.** Aplicar a gramática a gêneros, argumentos e situações diferentes. Analisar efeitos de sentido, variação, coesão e revisar textos em estilo ENEM.

As lições seguem a ordem dos pré-requisitos. Na prática, uma regra é apresentada em exemplo curto e aplicada em situações novas. Alguns temas voltam com outra finalidade. Por exemplo, a preposição é reconhecida no 1º ano e aplicada à regência e à crase no 2º. Os [desafios de aplicação](desafios-de-aplicacao.md) desenvolvem essa passagem entre reconhecer uma resposta, reescrever e justificar.

## Guia de autoria e publicação

1. Use um objetivo verificável por lição. Quando um grupo de regras compartilhar uma fase, separe a explicação em trechos curtos e mantenha o enunciado de cada item focado.
2. Leia a instrução junto com cada linha de exercício. Alternativas podem ser compartilhadas na documentação. Na versão do app, cada múltipla escolha é autônoma, com quatro alternativas plausíveis, só uma correta e posição do gabarito definida por versão. Um gênero ou trecho inteiro pode ser necessário para sustentar a resposta.
3. Nos itens de montagem, defina peças que admitam exatamente a ordem pedida no contexto. Nos itens de caça ao erro, separe o trecho de modo que só um segmento tenha o erro intencional. As [variantes de interação](desafios-de-aplicacao.md) especificam substituições para itens de prática selecionados. O total de exercícios permanece igual.
4. Escolha exemplos próprios e contextos diversos. Marque a convenção quando houver mais de uma variante aceita. O feedback mostra a pista e a regra. Substitua um item que não admita um gabarito defensável.
5. Registre as referências consultadas por bloco de conteúdo, revisão por pessoa diferente da autoria, versão aprovada, responsável editorial e data. Uma fase só vai para o app com as três lições aprovadas. Veja o [procedimento editorial do piloto](../requirements/procedimento-editorial-conteudo-piloto.md).

### Aproveitamento do piloto

| Lição do piloto | Ficha editorial | Aproveitamento |
| --- | --- | --- |
| Acentuação gráfica | `m01-f04-l03` | Mantém o ID histórico e entra como prática de hiatos e acentos especiais. |
| Crase em situações comuns | `m03-f11-l02` | Mantém o ID histórico e amplia a prática de horários, expressões fixas e construções comuns. |
| Concordância verbal | `m03-f09-l01` | Mantém o ID histórico. As regras de impessoalidade têm aprofundamento em `m03-f09-l03`. |

O lote aprovado de O Alicerce incorpora a ficha de acentuação. As fichas de crase e concordância aguardam a publicação de A Engenharia da Frase. O [desenho da implantação](../../openspec/changes/trilha-completa-gramatica-ensino-medio/design.md) registra como conservar os exercícios e resultados legados e como publicar novas versões sem alterar tentativas abertas.

## Referências de ensino

- [BNCC do Ensino Médio](https://www.gov.br/mec/pt-br/cne/bncc_ensino_medio.pdf) para o trabalho com sintaxe, efeitos de sentido, coesão, variação e revisão em contexto. A distribuição por anos acima é a proposta do Gramap.
- [Vocabulário Ortográfico da Língua Portuguesa](https://www.academia.org.br/nossa-lingua/busca-no-vocabulario) para grafias, hífen e acentuação.
- [Matriz de referência do ENEM](https://www.gov.br/inep/pt-br/centrais-de-conteudo/acervo-linha-editorial/publicacoes-institucionais/avaliacoes-e-exames-da-educacao-basica/matrizes-de-referencia-enem) e [cartilhas do Inep](https://www.gov.br/inep/pt-br/areas-de-atuacao/avaliacao-e-exames-educacionais/enem/outros-documentos) para as atividades de aplicação e redação.
- A lista de aulas de português do Professor Noslen sugerida pelo responsável pelo projeto inspira a ordem e a alternância de explicação com prática. Os textos e exercícios desta base são próprios do Gramap.
