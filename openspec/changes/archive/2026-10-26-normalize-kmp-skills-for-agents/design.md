# Desenho

## Contexto

Consulte [proposal.md](proposal.md) para motivação e escopo. O conjunto contém nove skills relevantes a KMP, README e changelog compartilhados, um baseline Gradle e instruções de script da `pr-quiz`. O baseline mapeia os módulos em camadas para pacotes em um único `:shared`, com hosts Android e iOS enxutos.

A verificação inicial indica que a configuração do plugin Android KMP (`kotlin { android { ... } }`), o `initKoin` compartilhado e a injeção de ViewModels com Koin, as rotas tipadas de Navigation e a estrutura de recursos do Compose Multiplatform estão alinhados às documentações primárias. A documentação oficial atual de Room KMP mostra versões mais recentes que as fixadas pelo projeto. Por instrução explícita do usuário, todas as versões da catalog — inclusive Room, SQLite, Kotlin, KSP, Compose, Navigation e Koin — são invariantes e não podem ser alteradas nesta mudança. A validação deve conferir as APIs e exemplos contra as versões existentes e registrar limitações sem atualizar números de versão.

## Objetivos e não objetivos

**Objetivos:**

- Tornar a documentação utilizável por qualquer Agente, sem afirmar suporte exclusivo a um fornecedor ou inventar comandos de instalação.
- Redigir em pt-BR os artefatos OpenSpec e toda documentação criada ou editada por esta mudança.
- Conferir metadados, referências locais e externas, assets, source sets, trechos Gradle e convenções compartilhadas como um baseline KMP coerente.
- Corrigir apenas inconsistências técnicas comprovadas, preservando arquitetura e regras existentes e todas as versões de bibliotecas.

**Não objetivos:**

- Redesenhar MVI, limites da Clean Architecture, composição de módulos Koin, padrões de UI Compose, política de navegação ou tratamento de erros.
- Alterar qualquer número de versão, coordenada versionada ou dependência de runtime.
- Atualizar código da aplicação ou criar uma funcionalidade de produto.
- Editar as ferramentas `openspec-*` ou mudar a lógica do quiz em `pr-quiz`.

## Decisões

1. **Normalizar pelo significado, não por substituição cega.** Usar “Agente” em texto explicativo. No README, remover URL de instalação, comando de CLI e diretório pessoal específicos do fornecedor; explicar a estrutura das pastas (`SKILL.md`, `assets/` e `references/`) e orientar o leitor a usar o mecanismo de skills do Agente escolhido. Na `pr-quiz/SKILL.md`, referenciar o script relativamente à pasta da skill ou à raiz do repositório. Isso evita instruções inválidas e mantém o comportamento do script.

2. **Tratar as regras arquiteturais como invariantes.** Manter o modelo MVI com `State` e `Action` por tela e `Event` somente quando necessário, o sentido das dependências da Clean Architecture, o composition root do Koin, a divisão Root/Screen do Compose e as regras de código comum/plataforma. Correções podem ajustar uma API ou instrução de source set comprovadamente incorreta, mas não podem alterar esses princípios.

3. **Classificar referências de skills antes de alterá-las.** Referências a skills presentes em `.agents/skills/` devem apontar para arquivos ou seções existentes. Skills que o changelog já identifica como ausentes neste pacote são dependências externas: preservá-las e identificá-las como externas, sem removê-las nem tratá-las como conteúdo local.

4. **Validar exemplos sem atualizar versões.** Conferir plugins, coordenadas, imports gerados, targets do KSP e APIs contra a documentação e as versões atualmente fixadas. Não editar números ou aliases de versão na catalog. Em particular, conferir se exemplos de Room e SQLite correspondem ao Room 2.7.0-alpha13 e SQLite 2.5.0-alpha13 existentes; se a documentação atual descrever outra geração, registrar isso claramente sem migrar para Room 3.

5. **Aplicar pt-BR ao conteúdo documental editado.** Traduzir prosa, metadados descritivos e instruções para português brasileiro. Manter código, nomes de bibliotecas, imports, rotas, identificadores, paths e texto que precise corresponder literalmente a APIs ou ferramentas.

6. **Validar estaticamente esta mudança documental.** Conferir front matter e diretórios, procurar menções a fornecedor fora de `openspec-*`, resolver referências locais e comparar regras compartilhadas. Não adicionar suíte de testes. Uma compilação Gradle real pode ser registrada como não executada se depender de um host KMP específico.

Referências primárias para a revisão: [plugin Android KMP](https://developer.android.com/kotlin/multiplatform/plugin), [Room para KMP](https://developer.android.com/kotlin/multiplatform/room), [Koin Compose](https://insert-koin.io/docs/reference/koin-compose/compose/), [Compose Navigation](https://kotlinlang.org/docs/multiplatform/compose-navigation.html) e [recursos Compose Multiplatform](https://kotlinlang.org/docs/multiplatform/compose-multiplatform-resources-setup.html).

## Riscos e compensações

- [As instruções neutras de instalação são menos prescritivas que as específicas de um fornecedor] → Descrever a estrutura portátil e direcionar o leitor ao mecanismo de skills do Agente escolhido, sem presumir um caminho.
- [A documentação atual de Room pode descrever uma versão diferente da catalog] → Validar exemplos com as versões fixadas e registrar eventuais limitações; não alterar versões nem misturar coordenadas de gerações distintas.
- [Algumas skills referenciadas não estão neste diretório] → Preservar a lista externa existente e distinguir referências externas de arquivos locais ausentes.
- [Traduzir texto técnico pode alterar sutilmente seu sentido] → Preservar identificadores e validar as regras arquiteturais antes e depois das edições.

## Plano de migração

Não há migração de runtime. Atualizar a documentação e os templates da skill, revisar o diff para confirmar que regras e versões permaneceram intactas e executar as verificações estáticas de `tasks.md`.

## Questões em aberto

Nenhuma. As versões existentes são fixas por solicitação explícita e não estão abertas a alteração nesta mudança.
