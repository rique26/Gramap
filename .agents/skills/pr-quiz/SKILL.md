---
name: pr-quiz
description: Adiciona um quiz de múltipla escolha a uma pull request do GitHub que a pessoa revisora precisa acertar antes da integração. O quiz avalia decisões importantes desta PR (desenho do sistema, estratégias como cache, novas tentativas ou offline-first, integração arquitetural e compensações), não detalhes de código nem conhecimentos gerais de programação. Use esta skill após criar uma pull request com `gh pr create`, quando a pessoa executar `/pr-quiz` ou `/pr-quiz <número>`, pedir para adicionar ou regenerar o quiz, ou configurar o quiz em um repositório.
---

# Quiz de PR

Escreve um quiz de múltipla escolha na descrição de uma PR, com cada opção em uma caixa de seleção. A pessoa revisora responde marcando uma opção por pergunta ou comentando `/answer 1B 2D 3A`. Uma GitHub Action (`.github/workflows/pr-quiz.yml`) avalia as respostas, publica o resultado em um comentário que atualiza no mesmo lugar e define o status `pr-quiz` do commit. A proteção de branch que exigir `pr-quiz` bloqueia a integração até alguém acertar o quiz.

Esta ferramenta ajuda a manter a disciplina; não é uma barreira de segurança. O gabarito fica codificado em base64 na descrição da PR.

## 1. Encontrar a PR

- Se a pessoa informar um número, use-o.
- Caso contrário, use a PR da branch atual: `gh pr view --json number,title,baseRefName,headRefName,url`.
- Se não houver PR, pare e informe isso. Não crie uma PR sem solicitação explícita.

## 2. Conferir a configuração do repositório

Confira se `.github/workflows/pr-quiz.yml` existe na branch padrão:

```bash
gh api "repos/{owner}/{repo}/contents/.github/workflows/pr-quiz.yml" --silent && echo present
```

Se o arquivo não existir, informe a pessoa e ofereça adicioná-lo a partir de `assets/pr-quiz.yml`, na pasta desta skill. Explique que:

- O workflow precisa ser integrado primeiro à **branch padrão**. Workflows de `issue_comment` sempre são executados a partir dela; por isso, a alternativa `/answer` não funcionará antes da integração.
- A integração só será bloqueada se a proteção de branch ou um ruleset da branch padrão exigir a verificação de status `pr-quiz`. Em repositórios privados, isso exige um plano pago do GitHub.

Não deixe de criar o quiz por causa dessa configuração. Ele ainda será útil depois que o workflow for integrado.

## 3. Entender a mudança

- Leia o diff completo: `gh pr diff <número>`. Em diffs grandes, leia também o código relacionado aos principais arquivos alterados para que as perguntas abordem as conexões entre componentes, e não apenas as linhas modificadas.
- Se esta sessão escreveu o código, use o contexto da conversa: alternativas rejeitadas, restrições e compensações. Essas informações ajudam a criar perguntas melhores porque nem sempre aparecem no diff.

## 4. Escrever as perguntas

Quantidade de perguntas conforme o tamanho da mudança:

- Pequena (menos de aproximadamente 150 linhas alteradas, um único tema): 3
- Média: 4–5
- Grande ou transversal: 6–7

O quiz verifica se a pessoa revisora entendeu as **decisões importantes** desta PR e sabe mantê-la ou identificar uma escolha inadequada. Não verifica se ela leu todas as linhas.

Comece listando as decisões da PR e escreva uma pergunta por decisão, da mais importante à menos importante. Priorize:

- **Decisões de desenho do sistema:** divisão de responsabilidades, responsabilidade de cada componente, origem da verdade e comunicação entre partes.
- **Estratégias e mecanismos:** como um comportamento transversal funciona, por exemplo cache, novas tentativas e quais falhas elas cobrem, sincronização, resolução de conflitos ou tratamento de erros.
- **Integração arquitetural:** como as partes se conectam, quem as cria e quem é responsável por seus ciclos de vida e escopos, como a configuração de DI.
- **Compensações e alternativas rejeitadas:** por que esta abordagem foi escolhida em vez de uma alternativa óbvia e qual é o custo.
- **Aspectos incomuns:** desvios dos padrões do código-base ou das práticas comuns, soluções temporárias e comportamentos surpreendentes que podem confundir quem mantiver o código.
- **Alcance da mudança:** qual comportamento existente mudou e quais funcionalidades ou chamadores são afetados.

Antes de manter uma pergunta, confira: alguém que entendeu o desenho, mas nunca leu o corpo das funções, conseguiria respondê-la? Se não, a pergunta está detalhada demais. Reescreva-a no nível da decisão ou remova-a.

Não pergunte sobre:

- Detalhes internos de um composable, função ou algoritmo: disposição de componentes de UI, filtragem ou ordenação de listas, fluxo de controle local.
- Constantes ou parâmetros exatos, como atrasos, timeouts ou valores de debounce. Pergunte sobre o comportamento e a justificativa. Por exemplo, prefira “quais falhas são repetidas e por quê?” a “qual é o intervalo entre as tentativas?”.
- Recursos de linguagem ou framework, sintaxe ou boas práticas gerais.
- Nomes, formatação, localização de arquivos ou detalhes triviais.
- Algo que possa ser respondido sem ler esta PR.

Opções:

- Exatamente 4 opções por pergunta, sendo defensável apenas uma resposta correta.
- Distratores devem parecer plausíveis para quem apenas leu a PR por alto: uma alternativa razoável, o comportamento anterior ou uma opção realmente considerada.
- Mantenha comprimentos parecidos para que a resposta correta não se destaque. Não use “todas as anteriores” nem “nenhuma das anteriores”.
- Se não for possível escrever uma pergunta com uma única resposta claramente correta, remova-a.

Cada pergunta também recebe uma explicação de 1–2 frases sobre por que a resposta correta está certa. Ela será exibida à pessoa revisora após uma resposta errada.

## 5. Publicar

Escreva o quiz em um arquivo temporário na área de trabalho temporária, neste formato. A resposta correta pode estar em qualquer posição; o script embaralha as opções.

```json
{
  "questions": [
    {
      "question": "...",
      "options": ["...", "...", "...", "..."],
      "correct": 0,
      "explanation": "..."
    }
  ]
}
```

Faça uma prévia antes de publicar:

Execute os comandos a seguir a partir da raiz do repositório:

```bash
python3 .agents/skills/pr-quiz/scripts/publish_quiz.py <número> <quiz.json> --dry-run
python3 .agents/skills/pr-quiz/scripts/publish_quiz.py <número> <quiz.json>
```

O script substitui um bloco de quiz existente na descrição. Um quiz novo recebe um identificador novo; uma aprovação anterior deixa de valer, e a PR fica bloqueada até que o novo quiz seja aprovado. Só regenere o quiz se a pessoa pedir.

## 6. Informar o resultado

Informe brevemente:

- A URL da PR e quantas perguntas foram adicionadas.
- Que a pessoa revisora responde marcando uma opção por pergunta na descrição.
- Qual configuração está faltando, se houver, conforme a etapa 2.

Não mostre as respostas.
