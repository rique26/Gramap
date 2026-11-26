# Proposal

## Why

A lista simples do MVP comunica a ordem das lições, mas não representa a progressão visual por fases que os protótipos propõem. O catálogo também oferece somente múltipla escolha; esta fatia acrescenta duas formas de prática ao mesmo fluxo de lições revisadas.

## What Changes

- Apresentar um mapa visual apenas para o mundo piloto **O Alicerce**, com fases como nós e um painel para a fase selecionada, seu progresso e a ação de continuar.
- Associar uma lição a cada fase do piloto. Concluir todos os exercícios de uma fase libera a próxima, sem nota mínima ou fase-chefe.
- Manter lições com 3 a 6 exercícios fixos e revisados no total, combinando múltipla escolha, montagem de frase por peças selecionadas com toques e identificação de um erro em um trecho.
- Preservar o ciclo de responder, confirmar, receber feedback e avançar para todos os tipos de exercício.
- Manter os cinco nomes de mundos e as contagens mostradas em `docs/design`, assim como os 12 nós de `ecf55b2`, como referências visuais; o catálogo e o mapa desta fatia cobrem apenas as três lições atuais de **O Alicerce**.
- Deixar geração de exercícios por IA, bloqueio por nota mínima ou fase-chefe, ranking, sincronização, tutor e outras linhas de backlog fora desta mudança.

## Capabilities

### New Capabilities

Nenhuma.

### Modified Capabilities

- `local-profile-and-progression`: substituir a lista simples por mapa visual do mundo piloto, com fases e progressão sequencial.
- `lesson-practice`: permitir os novos tipos de exercício fixo e revisado no fluxo existente de lição.

## Impact

Afeta a navegação e a apresentação da progressão, o catálogo e os modelos de exercícios, a persistência das respostas por tipo, e as telas e regras de prática. Reutiliza o fluxo local e offline existente de lições, feedback, resultado, XP e revisão.
