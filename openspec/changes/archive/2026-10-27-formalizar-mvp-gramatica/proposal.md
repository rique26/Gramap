# Proposta: formalizar o MVP do Gramática em Fase

## Por quê

Os requisitos e protótipos já descrevem os principais fluxos, mas misturam elementos pós-MVP com o piloto e deixam regras importantes de lição, revisão e correção de texto sem contrato verificável. Esta mudança estabelece uma referência OpenSpec em pt-BR, alinhada ao MVP, para orientar implementação e validação sem ampliar o produto.

## O que muda

- Formalizar onboarding e perfil local, progressão sequencial por conteúdo piloto e retomada da próxima lição incompleta.
- Definir lições de múltipla escolha com conteúdo fixo, feedback imediato, recuperação de sessão e XP concedido apenas na primeira conclusão.
- Formalizar registro de erros e uma fila de revisão separada, limitada a 10 itens por sessão; erros do "Corrige meu zap" serão revistos com questões fixas e revisadas do tópico correspondente e deduplicados sem armazenar texto ou identificadores derivados dele.
- Definir a correção de texto de até 500 caracteres, uso de intermediário seguro, cota de 10 respostas válidas por dia, falhas recuperáveis e não retenção do texto no banco de dados local.
- Formalizar estatísticas MVP, persistência local e uso offline do conteúdo já carregado.
- Registrar como fora do MVP: mapa visual, cinco mundos completos, streak, vidas, ranking, tutor em chat, nivelamento, exercícios gerados por IA, revisão intercalada, estatísticas extras, login e sincronização.
- Usar o ciclo confirmado de revisão: intervalos de 1, 3, 7 e 14 dias e saída após quatro acertos seguidos, um em cada intervalo.
- Definir um processo editorial com aprovação final por uma pessoa designada como Responsável editorial do MVP, sem atribuir um nome que não foi informado. Manter `minSdk` 24; a validação nesse nível e a medição real do intermediário são pré-requisitos operacionais antes da distribuição.

## Capacidades

### Novas capacidades

- `local-profile-and-progression`: perfil local, conteúdo piloto, progressão sequencial e retomada.
- `lesson-practice`: lições fixas, feedback, resultado e concessão idempotente de XP.
- `spaced-review`: registro de erros, fila separada e sessões de revisão por tópico.
- `ai-text-correction`: correção segura de textos, cota, privacidade e falhas recuperáveis.
- `learning-statistics`: progresso geral, contagem de erros por tópico e XP total.
- `offline-learning`: persistência local e uso offline do conteúdo já carregado.

### Capacidades modificadas

Nenhuma. O projeto ainda não possui especificações de capacidades.

## Impacto

Afeta os fluxos Android, o catálogo de conteúdo revisado, a persistência local em Room, os dados de progresso/revisão e a integração do "Corrige meu zap" com o intermediário seguro. Não introduz login, sincronização ou novos tipos de exercício. A especificação de cada capacidade documentará contratos comportamentais; detalhes técnicos pendentes serão registrados como tarefas antes da implementação.
