# Gramática em Fase — Requisitos Funcionais e Histórias de Usuário

Versão 1.0 · 23/10/2026 · App Android (Kotlin, Jetpack Compose, Room) · Escopo: MVP + backlog pós-MVP

## 1. Como ler este documento

Este documento detalha o que o app deve fazer, a partir de duas fontes: o **roteiro de etapas** (que fechou o escopo do MVP) e as **12 telas** desenhadas no canvas. Cada requisito tem prioridade:

- **MVP**: entra na versão 1.
- **Pós-MVP**: fica no backlog (decisão já registrada no roteiro, etapa 2).

Os valores marcados como **(proposta)** são sugestões iniciais. Eles ainda precisam ser decididos e testados nas etapas indicadas no roteiro (principalmente a etapa 7, revisão espaçada).

## 2. Persona

**Lucas Santos, 28 anos, trabalha em escritório.** Estudou gramática no ensino médio e no ENEM, mas trava na hora de escrever mensagens de trabalho e e-mails (crase, concordância, regência). Já usou corretor automático e ChatGPT, mas sente que só "corrige" sem ensinar, e esquece a regra na semana seguinte. Quer sessões curtas no celular, feedback específico por erro e um jeito de o erro voltar na hora certa.

## 3. Requisitos funcionais

### 3.1 Início e perfil

| ID | Requisito | Prioridade | Tela |
| --- | --- | --- | --- |
| RF-01 | Exibir tela de boas-vindas na primeira abertura, com a ação "Começar". | MVP | 1 |
| RF-02 | Criar perfil local sem login, pedindo no máximo um nome de exibição. | MVP | 1, 8 |
| RF-03 | Mostrar no perfil o nome, o nível e o XP total do usuário. | MVP | 8 |
| RF-04 | Conta com login e sincronização entre dispositivos. | Pós-MVP | — |

### 3.2 Trilha de mundos e fases

| ID | Requisito | Prioridade | Tela |
| --- | --- | --- | --- |
| RF-05 | Listar os mundos com nome, tema e progresso (fases concluídas / total). | MVP | 2, 8 |
| RF-06 | Listar as fases de um mundo com seu estado: concluída, atual ou bloqueada. No MVP é uma lista simples. | MVP | 3, 10 |
| RF-07 | Oferecer o atalho "Continuar de onde parou", que leva à próxima lição incompleta. | MVP | 2, 3 |
| RF-08 | Destravar a fase seguinte quando a anterior for concluída (ordem sequencial). | MVP | 3, 10 |
| RF-09 | Mapa visual de ilhas (skill tree) com caminho entre as fases. | Pós-MVP | 3, 10 |
| RF-10 | Bloqueio de mundo por nota mínima e fase-chefe. | Pós-MVP | — |
| RF-11 | Teste de nivelamento e modo revisão/fluência. | Pós-MVP | — |

Observação: o MVP terá só um **conjunto piloto de conteúdo** (por exemplo, parte de "O Alicerce"), não os 5 mundos completos.

### 3.3 Lição e exercícios

| ID | Requisito | Prioridade | Tela |
| --- | --- | --- | --- |
| RF-12 | Cada lição tem de 3 a 6 questões de múltipla escolha, com 4 alternativas e 1 correta. | MVP | 4 |
| RF-13 | Cada questão pertence a um tópico gramatical (ex.: acentuação, crase, regência). | MVP | 4 |
| RF-14 | Mostrar o progresso da lição (questão atual / total) e o tópico da questão. | MVP | 4 |
| RF-15 | Após o usuário confirmar a resposta, dar feedback imediato: certo ou errado, a resposta correta e uma explicação curta. | MVP | 4 |
| RF-16 | Impedir a troca da resposta depois do feedback e liberar o botão "Próxima". | MVP | 4 |
| RF-17 | Permitir sair no meio da lição e retomar do ponto em que parou, com as respostas já dadas. | MVP | 4 |
| RF-18 | Usar conteúdo fixo e revisado. Não gerar exercícios dinamicamente por IA. | MVP (restrição) | — |
| RF-19 | Outros tipos de exercício: montar frase e caçar erro. | Pós-MVP | — |
| RF-20 | Exercícios gerados dinamicamente por IA. | Pós-MVP | — |

### 3.4 Resultado da lição

| ID | Requisito | Prioridade | Tela |
| --- | --- | --- | --- |
| RF-21 | Ao terminar a lição, mostrar acertos / total, número de erros e XP ganho. | MVP | 5 |
| RF-22 | Conceder 10 XP por acerto somente na primeira conclusão da lição. Refazer uma lição concluída não concede XP adicional. | MVP | 5 |
| RF-23 | Mostrar os itens enviados para revisão (tópico e quantidade de erros). | MVP | 5 |
| RF-24 | Oferecer as ações "Revisar agora" e "Voltar para o mapa". | MVP | 5 |

### 3.5 Registro de erros e revisão espaçada

| ID | Requisito | Prioridade | Tela |
| --- | --- | --- | --- |
| RF-25 | Registrar cada resposta errada com a questão, o tópico gramatical e a data/hora. | MVP | 5 |
| RF-26 | Criar ou atualizar um item de revisão ao errar, sem duplicar um item existente. Para erros do "Corrige meu zap", deduplicar por tópico e ID da questão fixa de revisão correspondente. | MVP | 5, 7 |
| RF-27 | Calcular a data de retorno do item pelos intervalos de 1, 3, 7 e 14 dias. | MVP | — |
| RF-28 | Ter uma área de Revisão que lista os itens vencidos (data de retorno igual ou anterior a hoje). | MVP | 2, 8 |
| RF-29 | A sessão de revisão é separada das lições novas. Não intercalar revisão em lições no MVP. | MVP | — |
| RF-30 | Acerto em revisão avança o item para o próximo intervalo. Erro reinicia o ciclo no intervalo de 1 dia e zera a sequência de acertos. O item sai da fila após 4 acertos seguidos, um em cada intervalo (1, 3, 7 e 14 dias). Cada sessão de revisão processa no máximo 10 itens vencidos, dos mais antigos para os mais novos; itens excedentes permanecem vencidos para sessões futuras. | MVP | — |
| RF-31 | Tratar os casos extremos definidos na etapa 7: usuário some por dias, erra de novo, erro duplicado. Não há limite diário adicional de itens de revisão definido para o MVP. | MVP | — |
| RF-32 | Intercalar itens de revisão dentro de lições novas. | Pós-MVP | — |

### 3.6 Corrige meu zap (correção de texto por IA)

| ID | Requisito | Prioridade | Tela |
| --- | --- | --- | --- |
| RF-33 | Oferecer campo para colar ou digitar um texto de até 500 caracteres, com contador. | MVP | 6 |
| RF-34 | Enviar o texto para o serviço de correção, com timeout definido. | MVP | 6 |
| RF-35 | Mostrar o resultado em lista. Cada correção traz o trecho original, o trecho correto, a categoria (tópico) e uma explicação curta. | MVP | 7 |
| RF-36 | Se não houver erros, mostrar uma mensagem positiva. | MVP | 7 |
| RF-37 | Transformar cada erro encontrado em item de revisão ligado ao tópico gramatical (usa RF-26). Na sessão de revisão, usar uma questão fixa e revisada desse tópico; não persistir o texto enviado, trechos dele ou identificadores derivados do texto. | MVP | 7 |
| RF-38 | Em caso de falha (sem internet, serviço indisponível ou timeout), mostrar erro amigável, manter o texto digitado e permitir tentar de novo, sem travar. | MVP | 6 |
| RF-39 | Validar a resposta do serviço contra o contrato esperado. Resposta fora do contrato é tratada como falha. | MVP | 7 |
| RF-40 | A chave da API nunca fica no app. A chamada passa por um intermediário seguro. | MVP | — |
| RF-41 | Limitar o uso a 10 correções válidas por usuário ao dia. Falhas de rede, timeout ou resposta fora do contrato não consomem a cota. | MVP | 6 |
| RF-42 | Tutor de IA em chat ("Falar com o tutor"). | Pós-MVP | 6 |

### 3.7 Progresso e estatísticas

| ID | Requisito | Prioridade | Tela |
| --- | --- | --- | --- |
| RF-43 | Mostrar o progresso geral: percentual e "X de Y lições". | MVP | 9 |
| RF-44 | Mostrar os tópicos com mais erros, ordenados pela contagem. | MVP | 9 |
| RF-45 | Mostrar o XP total. | MVP | 8, 9 |
| RF-46 | Mostrar "mundo mais forte", "mais erros" e "melhor sequência" em cartões. | Pós-MVP | 9 |
| RF-47 | Streak (dias seguidos) e sistema de vidas. | Pós-MVP | 2, 8 |
| RF-48 | Ranking semanal, geral e entre amigos. | Pós-MVP | 11 |

### 3.8 Persistência e uso offline

| ID | Requisito | Prioridade | Tela |
| --- | --- | --- | --- |
| RF-49 | Guardar localmente (Room) o progresso, o XP, as respostas, os erros e os itens de revisão. | MVP | — |
| RF-50 | Recuperar o estado ao reabrir o app, inclusive depois de fechamento abrupto no meio de uma lição. | MVP | — |
| RF-51 | Funcionar offline para todo o conteúdo já carregado. Só a correção por IA exige conexão. | MVP | — |
| RF-52 | Sincronização entre dispositivos. | Pós-MVP | — |

## 4. Requisitos não funcionais (resumo)

- **Idioma:** português do Brasil em toda a interface e no conteúdo.
- **Arquitetura e testabilidade:** regras de negócio na camada de domínio, independentes da interface. Os casos de uso (por exemplo, responder questão, registrar erro, buscar itens para revisão) devem ser testáveis sem subir componentes Android.
- **Confiabilidade:** nenhuma resposta ou erro registrado pode se perder ao fechar o app (RF-50).
- **Desempenho:** a tela de questão e o feedback devem responder de forma imediata (sem espera perceptível), já que usam só dados locais.
- **Acessibilidade:** alvos de toque de pelo menos 48 dp, contraste de texto adequado, rótulos para leitor de tela e informação nunca transmitida só por cor (ex.: acerto e erro também têm ícone e texto).
- **Privacidade e segurança:** o texto colado no "Corrige meu zap" sai do aparelho. O app deve avisar isso ao usuário e não persistir o texto enviado no banco de dados local. A chave da API fica fora do app (RF-40).
- **Telas e tamanhos:** fluxo de exercícios testado em pelo menos 2 tamanhos de tela (checklist da etapa 5).

## 5. Histórias de usuário

Todas as histórias usam a persona **Lucas** e são escritas como "Como usuário, quero ... para ...". Os critérios de aceitação seguem o formato Dado / Quando / Então.

### Épico A — Início e perfil

**US-01 — Começar a usar sem burocracia** (RF-01, RF-02, MVP) Como usuário novo, quero começar a usar o app sem criar conta, para chegar logo na primeira lição.

- Dado que abri o app pela primeira vez, quando toco em "Começar", então chego à tela inicial sem precisar de e-mail ou senha.
- Dado que informei um nome, quando volto à tela inicial, então ela me cumprimenta pelo nome.

**US-02 — Ver meu nível e meu XP** (RF-03, RF-45, MVP) Como usuário, quero ver meu nível e meu XP no perfil, para sentir que estou evoluindo.

- Dado que ganhei XP em uma lição, quando abro o perfil, então o XP total e a barra de nível estão atualizados.

### Épico B — Trilha de mundos e fases

**US-03 — Ver meus mundos e meu progresso** (RF-05, MVP) Como usuário, quero ver os mundos e quantas fases concluí em cada um, para saber por onde seguir.

- Dado que concluí 2 de 7 fases de um mundo, quando abro a lista de mundos, então vejo "2/7" nesse mundo.

**US-04 — Escolher uma fase e começar** (RF-06, RF-08, MVP) Como usuário, quero ver as fases do mundo com seu estado, para escolher a próxima lição.

- Dado que concluí a fase 1, quando abro o mundo, então a fase 1 aparece como concluída, a fase 2 como atual e as demais como bloqueadas.
- Dado que toco em uma fase bloqueada, quando a ação é tentada, então o app informa que preciso concluir a fase anterior.

**US-05 — Continuar de onde parei** (RF-07, MVP) Como usuário, quero um botão "Continuar" na tela inicial, para voltar à lição em andamento com um toque.

- Dado que tenho uma lição incompleta, quando toco em "Continuar", então volto à questão em que parei.
- Dado que não tenho lição incompleta, quando toco em "Continuar", então começo a próxima fase disponível.

### Épico C — Lição e exercícios

**US-06 — Responder uma questão** (RF-12, RF-13, RF-14, MVP) Como usuário, quero responder questões curtas de múltipla escolha, para praticar sem perder muito tempo.

- Dado que estou em uma lição, quando seleciono uma alternativa e confirmo, então minha resposta é registrada.
- Dado que estou em uma questão, quando olho o topo da tela, então vejo meu progresso (ex.: 2/7) e o tópico da questão.

**US-07 — Entender o erro na hora** (RF-15, RF-16, MVP) Como usuário, quero feedback imediato com uma explicação curta, para aprender a regra no momento em que errei.

- Dado que respondi uma questão, quando confirmo, então vejo se acertei, qual é a resposta correta e a explicação.
- Dado que já vi o feedback, quando tento trocar a resposta, então o app não permite.

**US-08 — Retomar uma lição interrompida** (RF-17, RF-50, MVP) Como usuário, quero poder sair no meio de uma lição e voltar depois, para não perder o que já fiz.

- Dado que fechei o app na questão 3 de 5, quando reabro e toco em "Continuar", então volto na questão 3 com as respostas anteriores preservadas.

### Épico D — Resultado da lição

**US-09 — Ver o resultado e o XP** (RF-21, RF-22, RF-23, RF-24, MVP) Como usuário, quero ver meu desempenho ao fim da lição, para saber como me saí e o que vou revisar.

- Dado que terminei uma lição com 4 acertos em 5, quando a tela de resultado abre, então vejo "4/5 acertos", "1 erro" e o XP ganho.
- Dado que errei uma questão, quando vejo o resultado, então o tópico dela aparece em "Itens para revisar".

### Épico E — Erros e revisão espaçada

**US-10 — Ter meus erros registrados por tópico** (RF-25, MVP) Como usuário, quero que o app registre cada erro com seu tópico, para que eu saiba onde estão minhas dificuldades.

- Dado que respondi uma questão incorretamente, quando a lição termina, então o erro fica registrado associado ao tópico gramatical correspondente.

**US-11 — Revisar os itens que voltaram** (RF-26, RF-27, RF-28, RF-29, MVP) Como usuário, quero uma área de revisão com os itens do dia, para reforçar o que errei no momento certo.

- Dado que um item tem data de retorno igual ou anterior a hoje, quando abro a Revisão, então ele aparece na fila.
- Dado que a fila está vazia, quando abro a Revisão, então vejo uma mensagem dizendo que não há nada para revisar hoje.

**US-12 — Ver o item sair da fila quando eu aprendi** (RF-30, MVP) Como usuário, quero que o item saia da fila depois de eu acertar várias vezes, para não revisar o que já sei.

- Dado que um item foi respondido corretamente N vezes seguidas (N definido na etapa 7), quando a fila é atualizada, então o item sai da fila.
- Dado que acertei um item na revisão, quando ele ainda não saiu, então o próximo retorno é em um intervalo maior.
- Dado que errei um item na revisão, quando a fila é atualizada, então o intervalo reinicia.

**US-13 — Voltar depois de dias sem usar o app** (RF-31, MVP) Como usuário, quero retomar a revisão depois de ficar dias sem abrir o app, para não me sentir sobrecarregado.

- Dado que fiquei vários dias ausente, quando abro a Revisão, então os itens vencidos aparecem juntos, dos mais antigos para os mais novos.
- Dado que há muitos itens vencidos, quando inicio a revisão, então a sessão é limitada a um número razoável de itens por vez (proposta: 10).
- Dado que fiquei ausente, quando volto, então nenhum progresso anterior é apagado ou penalizado.

**US-14 — Errar o mesmo item de novo sem bagunçar a fila** (RF-26, RF-31, MVP) Como usuário, quero que errar o mesmo conteúdo de novo não crie itens repetidos, para manter a fila organizada.

- Dado que já existe um item de revisão para uma questão, quando erro essa questão novamente, então o mesmo item é atualizado, sem duplicar.

### Épico F — Corrige meu zap

**US-15 — Corrigir um texto meu** (RF-33, RF-34, MVP) Como usuário, quero colar um texto meu e receber a correção, para escrever com mais segurança no dia a dia.

- Dado que colei um texto de até 500 caracteres, quando toco em "Corrigir", então o app envia o texto e mostra o resultado.
- Dado que o texto passou de 500 caracteres, quando tento corrigir, então o app me avisa do limite e não envia.

**US-16 — Entender cada correção** (RF-35, RF-36, MVP) Como usuário, quero ver o que mudou, em qual categoria e por quê, para aprender em vez de só aceitar a correção.

- Dado que o texto tinha erros, quando vejo o resultado, então cada correção mostra o trecho original, o correto, a categoria e uma explicação curta.
- Dado que o texto não tinha erros, quando vejo o resultado, então recebo uma mensagem positiva em vez de uma lista vazia.

**US-17 — Levar os erros do meu texto para a revisão** (RF-37, MVP) Como usuário, quero que os erros do meu texto virem itens de revisão, para praticá-los depois.

- Dado que a correção encontrou 2 erros, quando vejo o resultado, então os 2 erros entram na fila de revisão ligados ao tópico gramatical certo.

**US-18 — Não ser abandonado quando a IA falhar** (RF-38, RF-39, MVP) Como usuário, quero uma mensagem clara quando a correção não funcionar, para saber o que fazer.

- Dado que o serviço está indisponível ou estou sem internet, quando tento corrigir, então o app mostra um erro amigável e não trava.
- Dado que a correção falhou, quando volto à tela, então meu texto continua lá e posso tentar de novo.
- Dado que o serviço devolveu uma resposta fora do formato esperado, quando o app a recebe, então ela é tratada como falha e não aparece para mim como correção.

**US-19 — Saber meu limite de uso** (RF-41, MVP) Como usuário, quero saber quantas correções ainda tenho, para me organizar.

- Dado que usei todas as correções do dia, quando tento corrigir de novo, então o app explica o limite e diz quando volta a liberar.

### Épico G — Progresso e estatísticas

**US-20 — Ver meu progresso geral** (RF-43, MVP) Como usuário, quero ver quanto já avancei, para me manter motivado.

- Dado que concluí 12 de 50 lições, quando abro as estatísticas, então vejo 24% e "12 de 50 lições".

**US-21 — Descobrir meus pontos fracos** (RF-44, MVP) Como usuário, quero ver os tópicos em que mais erro, para saber o que estudar primeiro.

- Dado que tenho erros registrados em vários tópicos, quando abro as estatísticas, então vejo os tópicos ordenados do que mais erro para o que menos erro, com a contagem.

### Épico H — Persistência e uso offline

**US-22 — Não perder meu progresso** (RF-49, RF-50, MVP) Como usuário, quero que meu progresso, XP e erros sobrevivam ao fechar o app, para poder usar quando eu quiser.

- Dado que fechei o app (ou ele foi encerrado pelo sistema), quando reabro, então progresso, XP, erros e itens de revisão estão como eu deixei.

**US-23 — Usar sem internet** (RF-51, MVP) Como usuário, quero praticar sem conexão, para estudar no ônibus ou em qualquer lugar.

- Dado que estou offline, quando faço lições e revisões já carregadas, então tudo funciona normalmente.
- Dado que estou offline, quando abro "Corrige meu zap", então o app avisa que essa função precisa de internet.

### Backlog pós-MVP (histórias sem critérios detalhados)

- **US-P1** (RF-47) Como usuário, quero manter uma sequência de dias de estudo (streak), para criar o hábito.
- **US-P2** (RF-47) Como usuário, quero um sistema de vidas, para dar mais desafio ao jogo.
- **US-P3** (RF-48) Como usuário, quero um ranking semanal com amigos, para me motivar com a comparação.
- **US-P4** (RF-11) Como usuário, quero um teste de nivelamento, para começar no ponto certo.
- **US-P5** (RF-42) Como usuário, quero conversar com um tutor de IA, para tirar dúvidas de gramática.
- **US-P6** (RF-19) Como usuário, quero outros tipos de exercício (montar frase, caçar erro), para praticar de formas diferentes.
- **US-P7** (RF-09) Como usuário, quero um mapa visual de ilhas, para sentir a progressão como um jogo.
- **US-P8** (RF-04, RF-52) Como usuário, quero sincronizar meu progresso entre aparelhos, para não perder nada ao trocar de celular.
- **US-P9** (RF-32) Como usuário, quero que itens de revisão apareçam dentro das lições novas, para revisar sem uma sessão separada.

## 6. Regras de negócio e parâmetros a definir

| Parâmetro | Proposta inicial | Onde decidir |
| --- | --- | --- |
| Intervalos da revisão espaçada | 1, 3, 7 e 14 dias | Etapa 7 |
| Acertos seguidos para sair da fila (N) | N = 4, um acerto em cada intervalo: 1, 3, 7 e 14 dias | Etapa 7 |
| Itens por sessão de revisão | Máximo de 10, dos mais antigos para os mais novos; sem limite diário adicional definido | Etapa 7 |
| XP por lição | 10 XP por acerto somente na primeira conclusão; sem XP adicional ao refazer | Etapa 2 / 5 |
| Deduplicação de erros do "Corrige meu zap" | Tópico + ID da questão fixa e revisada usada na revisão; nenhum trecho nem identificador derivado do texto é persistido | Etapa 3 / 7 |
| Retenção do texto do "Corrige meu zap" | Não persistir o texto enviado no banco de dados local; mantê-lo somente no estado em memória necessário para a tentativa e nova tentativa na sessão atual | Etapa 8 |
| Limite de caracteres do texto | 500 | Etapa 8 |
| Limite de correções por dia | 10 correções válidas; falhas de rede, timeout e respostas fora do contrato não consomem cota | Etapa 8 |
| Timeout da correção por IA | A definir após medir o tempo de resposta | Etapa 8 |
| Nível: XP necessário por nível | A definir (a tela 8 sugere 1.500 XP para sair do nível 5) | Etapa 5 / 6 |

## 7. Diferenças entre as telas e o escopo do MVP

As 12 telas do canvas mostram mais do que o MVP entrega. Antes de implementar, vale decidir o que fica escondido ou removido:

- **Streak e vidas** (telas 2 e 8): no MVP, esconder esses cartões ou trocá-los por XP e lições concluídas.
- **Mapa visual de ilhas** (telas 3 e 10): o MVP usa lista simples de fases. O mapa fica como evolução (RF-09).
- **5 mundos** (telas 2, 8 e 10): o MVP tem só um conjunto piloto de conteúdo.
- **"Falar com o tutor de IA"**: já foi retirado da tela 6.
- **Ranking semanal** (tela 11): fica fora do MVP.
- **Estatísticas extras** (tela 9): no MVP ficam só o progresso geral e os tópicos com mais erros (mais o XP total).
- **Tela 12 (Promoção)**: é material de divulgação, não uma tela do app.

## 8. Decisões registradas e perguntas em aberto

### Decisões registradas

1. O texto enviado ao "Corrige meu zap" não será persistido no banco de dados local. Ele pode permanecer somente em memória durante a sessão atual para permitir nova tentativa. Antes de enviar, o app informa que o texto sai do aparelho.
2. Erros encontrados pelo "Corrige meu zap" serão revisados por meio de questões fixas e revisadas do tópico gramatical correspondente; o texto enviado não será armazenado como questão de revisão.
3. O usuário poderá refazer uma lição concluída, mas essa repetição não concederá XP adicional.
4. Cada sessão de revisão terá no máximo 10 itens, começando pelos vencidos há mais tempo. Os itens excedentes continuam vencidos e poderão ser vistos em sessões futuras. Não há limite diário adicional definido para o MVP.
5. A revisão usa os intervalos de 1, 3, 7 e 14 dias. O item sai da fila após quatro acertos seguidos, um em cada intervalo; qualquer erro reinicia o ciclo no intervalo de 1 dia.
6. A cota diária do "Corrige meu zap" é consumida somente por uma resposta válida do serviço. Falhas de rede, timeout e respostas fora do contrato não consomem uma das 10 correções.
7. Erros do "Corrige meu zap" são deduplicados por tópico e ID da questão fixa de revisão; nem o texto original, nem trechos ou identificadores derivados dele são persistidos.
8. O piso de compatibilidade Android do MVP segue o `minSdk` 24 já configurado no projeto.

### Perguntas ainda em aberto

1. Quem escreverá e revisará as questões do conteúdo piloto, e qual será o processo de revisão?
2. Qual timeout será adotado para a correção por IA após medir o tempo de resposta do serviço?

## 9. Rastreabilidade: telas e requisitos

| Tela | Requisitos relacionados |
| --- | --- |
| 1. Splash / Onboarding | RF-01, RF-02 |
| 2. Home / Dashboard | RF-05, RF-07, RF-28 |
| 3. Mapa do mundo / Fases | RF-06, RF-07, RF-08 (mapa visual: RF-09) |
| 4. Lição / Exercício | RF-12 a RF-17 |
| 5. Resultado da lição | RF-21 a RF-26 |
| 6. Corrige meu zap | RF-33, RF-34, RF-38, RF-41 |
| 7. Correção com IA | RF-35, RF-36, RF-37, RF-39 |
| 8. Perfil / Progresso | RF-03, RF-05, RF-45 |
| 9. Estatísticas | RF-43, RF-44, RF-45 |
| 10. Outro mundo / Fases | RF-06, RF-08 (mapa visual: RF-09) |
| 11. Ranking | RF-48 (pós-MVP) |
| 12. Tela final / Promoção | Material de divulgação, sem requisito de app |
