# Proposta

## Por quê

O conjunto de skills KMP ainda se apresenta como específico de um fornecedor, o que torna a documentação confusa para outros agentes de código. Uma revisão focada deve confirmar que arquivos, referências, exemplos e assets de Gradle são coerentes entre Android e KMP, preservando as regras arquiteturais existentes e mantendo toda documentação editada em pt-BR.

## O que muda

- Substituir menções a fornecedores nas documentações em `.agents/skills/` (exceto `openspec-*`) por linguagem neutra que use **Agente**. Reescrever instruções de instalação e caminhos específicos em vez de inventar URLs, comandos ou diretórios genéricos.
- Redigir em pt-BR toda documentação criada ou editada por esta mudança; preservar nomes oficiais, identificadores e trechos de código quando traduzi-los os tornaria incorretos.
- Revisar as nove skills Android/KMP, a referência e os assets de setup KMP, o README da coleção e o changelog quanto à estrutura do front matter, limites de escopo, referências internas e externas, source sets e consistência entre exemplos.
- Conferir as orientações de Gradle e bibliotecas KMP em documentação primária atual. As versões já definidas, inclusive Room e SQLite, devem permanecer exatamente iguais; corrigir somente inconsistências técnicas demonstradas sem alterar versões.
- Manter as ferramentas `openspec-*` fora do escopo. Na skill não-KMP `pr-quiz`, alterar apenas redação e caminho do script, sem mudar o comportamento do quiz.

## Capacidades

### Novas capacidades

Nenhuma.

### Capacidades modificadas

Nenhuma. Esta é uma manutenção documental sem mudança de comportamento do produto ou de requisitos de especificação.

## Impacto

Arquivos afetados: `.openspec.yaml`, `openspec/config.yaml`, `.agents/skills/README.md`, as oito skills `android-*/SKILL.md`, `kmp-project-setup/SKILL.md`, seus `assets/` e `references/`, `CHANGELOG-KMP.md` e a documentação de `pr-quiz/SKILL.md`. Nenhuma versão da catalog ou dependência de runtime deve mudar. A revisão distinguirá referências externas intencionais de links internos inválidos e não reescreverá as políticas arquiteturais durante a normalização.
