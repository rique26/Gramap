# Tasks

## 1. Generalizar catálogo e persistência de exercícios

- [x] 1.1 Modelar os três formatos de exercício e suas respostas tipadas no domínio e no catálogo; verificar que as três lições têm de 3 a 6 exercícios totais e que o piloto contém múltipla escolha, montagem de frase e caça ao erro.
- [x] 1.2 Atualizar a resposta do repositório e o registro transacional para aceitar cada formato; verificar que uma resposta confirmada produz acerto ou erro, avanço e ocorrência por tópico sem duplicar o item da tentativa.
- [x] 1.3 Migrar a base Room v1 para respostas com tipo e payload, preservando progresso, XP, tentativas, erros e fila de revisão; verificar que respostas antigas de múltipla escolha são recuperadas como respostas válidas após a migração.

## 2. Implementar os novos exercícios na lição

- [x] 2.1 Implementar montagem de frase por seleção de peças com toque e remoção antes da confirmação; verificar que a sequência única correta recebe acerto e que outra sequência recebe a resposta e explicação previstas.
- [x] 2.2 Implementar caça ao erro com seleção do trecho-alvo único; verificar que o feedback mostra a correção e a explicação para seleções corretas e incorretas.
- [x] 2.3 Integrar todos os formatos ao ciclo confirmar, feedback e avançar, à retomada, ao resultado, ao XP, à revisão e ao uso offline; verificar que cada formato mantém os mesmos critérios de conclusão da lição.

## 3. Substituir a lista pelo mapa piloto

- [x] 3.1 Adicionar a rota de mapa à navegação e um acesso a partir da Home; verificar que Continuar abre a fase em andamento ou a fase atual e retoma a lição correspondente.
- [x] 3.2 Construir o mapa visual de O Alicerce com três nós e painel da fase selecionada; verificar nome, progresso e estado para fases concluídas, atual e bloqueadas, com semântica além da cor e alvos de toque de pelo menos 48 dp.
- [x] 3.3 Conectar cada fase à sua lição e aplicar desbloqueio sequencial após todos os exercícios respondidos; verificar que erros não bloqueiam a próxima fase, fases futuras seguem bloqueadas e fases concluídas podem ser refeitas sem XP adicional.

## 4. Preparar conteúdo e integração

- [x] 4.1 Atualizar `docs/requirements/procedimento-editorial-conteudo-piloto.md` para autoria, revisão e aprovação de montagem de frase e caça ao erro; verificar que o processo exige resposta única, tópico, correção e explicação revisados por formato.
- [x] 4.2 Percorrer o fluxo integrado da Home ao mapa, da fase à lição e da conclusão à próxima fase; verificar retomada, painel de fase, estados bloqueados, resultado, XP e revisão com o catálogo local offline.
