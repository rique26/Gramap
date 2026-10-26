# Tarefas

## 1. Idioma e restrição de versões

- [x] 1.1 Conferir `.openspec.yaml` na raiz e `openspec/config.yaml`; verificar que ambos determinam pt-BR para artefatos OpenSpec e documentação criada ou editada por mudanças OpenSpec.
- [x] 1.2 Manter proposta, desenho e tarefas desta mudança em pt-BR; verificar que a restrição de não alterar versões está explícita nos artefatos.

## 2. Documentação neutra quanto ao fornecedor

- [x] 2.1 Reescrever o README em pt-BR, preservando a estrutura das pastas e descrevendo instalação sem URL, CLI ou caminho pessoal de fornecedor; verificar que explica `SKILL.md`, `assets/` e `references/`.
- [x] 2.2 Substituir o caminho de script específico do fornecedor na `pr-quiz/SKILL.md` por referência relativa à skill/repositório; verificar que o script existe e que argumentos e comportamento do quiz não mudaram.
- [x] 2.3 Pesquisar `.agents/skills/`, excluindo `openspec-*`, por nomes de fornecedores; verificar que as menções-alvo foram removidas sem alterar as ferramentas OpenSpec.

## 3. Estrutura e consistência entre skills

- [x] 3.1 Inventariar as nove skills Android/KMP, a referência e os assets KMP; verificar delimitadores do front matter, campos `name` e `description`, e correspondência do inventário do README/changelog com os arquivos existentes.
- [x] 3.2 Resolver referências a skills incluídas e classificar as ausentes como externas; verificar que não restaram referências internas quebradas e que a lista de dependências externas foi preservada.
- [x] 3.3 Comparar as regras MVI, Clean Architecture, Koin, limites Root/Screen do Compose, source sets e testes; corrigir apenas contradições comprovadas e verificar que os princípios arquiteturais permanecem iguais.

## 4. Validação KMP com versões fixas

- [x] 4.1 Conferir source sets, plugin Android KMP, entry points iOS, recursos/previews Compose, Navigation, inicialização Koin e testes comuns com documentação primária; corrigir erros demonstrados em pt-BR e verificar coerência entre texto, imports e assets.
- [x] 4.2 Conferir os exemplos de Room/SQLite/KSP contra as versões já fixadas; não alterar nenhum número de versão, alias ou coordenada versionada. Se a documentação atual tratar de APIs mais novas, registrar a limitação em pt-BR e verificar que não há mistura de APIs/artefatos de Room 2 e Room 3.
- [x] 4.3 Comparar a catalog antes e depois; verificar que cada literal de versão permanece idêntico e que as alegações de compatibilidade não afirmam uma compilação que não foi executada.

## 5. Revisão final

- [x] 5.1 Revisar o diff completo; verificar que regras arquiteturais e comportamento do quiz não mudaram, nenhuma versão de biblioteca foi alterada, somente os arquivos documentais/skills previstos foram editados e a disponibilidade de build real foi registrada.
