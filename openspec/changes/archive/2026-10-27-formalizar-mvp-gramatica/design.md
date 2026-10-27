# Design

## Context

Consulte `proposal.md` para a motivação e os arquivos `specs/*/spec.md` para os contratos comportamentais. O repositório já está organizado como Kotlin Multiplatform, com `:androidApp` e `:shared`; a lógica compartilhada tem alvos Android e iOS. `:shared` já declara Compose Multiplatform, Room, SQLite, coroutines, `kotlinx-datetime`, serialization e Koin, mas ainda não há entidades, DAOs, repositórios ou cliente de rede de produto. A interface inicial concentra-se em `App.kt` e inclui o mapa visual, que não pertence ao MVP.

O documento base delimita o primeiro produto como app Android. A configuração Gradle atual usa `minSdk` 24 e esse valor fica como piso de compatibilidade do MVP.

## Goals / Non-Goals

**Goals:**

- Separar regras de conteúdo, sessão, progresso, revisão e correção da interface Compose.
- Persistir o estado necessário para retomada e uso offline sem gravar o texto enviado à IA.
- Manter as questões de lição e revisão fixas, revisadas e incluídas no conteúdo carregado.
- Manter a integração de IA atrás de um intermediário seguro e aplicar cota por perfil local.

**Non-Goals:**

- Implementar o mapa de ilhas, mundos completos, streak, vidas, ranking ou estatísticas extras.
- Adicionar login, sincronização, tutor em chat, nivelamento, exercícios gerados por IA ou revisão intercalada.
- Definir a experiência de lançamento para iOS; o escopo de produto registrado é Android.

## Decisions

1. **Manter a lógica de produto em `:shared` e o host Android em `:androidApp`.** O projeto já compartilha Compose e dependências entre plataformas. Os casos de uso e contratos de dados ficam independentes da tela, permitindo testes em memória; a UI Android consome estado e ações. Concentrar regras em composables aceleraria o protótipo, mas dificultaria persistência, retomada e testes sem Android.

2. **Usar Room como fonte local durável e incluir o conteúdo piloto no pacote carregado.** A resposta confirmada, a ocorrência de erro, o estado da lição, o XP e a fila de revisão são gravados em operações idempotentes. A correção de texto fica somente em memória durante a sessão, inclusive durante nova tentativa; corpo, resultado bruto, trechos e hashes do texto não são gravados no banco nem em logs do app. Guardar todo o estado apenas na memória seria mais simples, mas perderia progresso ao encerrar o processo.

3. **Separar ocorrência de erro de item deduplicado de revisão.** A ocorrência registra a contagem usada pelas estatísticas; o item de revisão mantém o próximo vencimento, índice do intervalo, sequência de acertos e estado ativo/dominado. Erros de lição são identificados pela questão. Erros do "Corrige meu zap" usam tópico + ID da questão fixa de revisão como chave, sem texto original ou derivado. Uma única tabela deduplicada perderia ocorrências e poderia reter texto sensível.

4. **Implementar o ciclo de revisão como quatro etapas explícitas.** Um erro agenda o primeiro retorno em 1 dia; acertos sucessivos avançam para 3, 7 e 14 dias; o acerto após o intervalo de 14 dias conclui o ciclo. Um erro zera a sequência e volta ao intervalo de 1 dia. A próxima data é calculada a partir da resposta atual, para que uma revisão atrasada não reapareça imediatamente. A fila é ordenada por vencimento e cada sessão consome até 10 itens; os restantes continuam vencidos.

5. **Selecionar questões de revisão somente de um catálogo fixo por tópico.** Cada tópico disponível no piloto precisa ter questões revisadas associadas. A questão associada ao erro do "Corrige meu zap" é escolhida desse catálogo; nenhuma pergunta de revisão é gerada pela IA. Gerar uma questão a partir do texto do usuário daria maior personalização, mas contrariaria a decisão de não reter texto e ampliaria o escopo de geração dinâmica.

6. **Encaminhar correções por um intermediário e limitar cota por perfil local anônimo.** O app não inclui chave de provedor; o intermediário controla as chamadas e a cota de 10 respostas válidas por dia. O app mantém contagem local para exibição, e o intermediário é autoritativo. Um identificador aleatório do perfil local pode distinguir instalações sem exigir nome ou login. A cota usa a data local do dispositivo; falhas de rede, timeout e resposta inválida não contam. Chamar o provedor diretamente ou usar apenas uma contagem visual no cliente exporia a chave ou permitiria ignorar a cota.

7. **Atualizar os protótipos para refletir estados de MVP.** Substituir mapas de ilhas por listas simples, remover recursos pós-MVP da navegação e completar os estados ausentes de revisão e correção. A UI deve mostrar a divulgação de privacidade antes de enviar cada texto, manter falhas e novas tentativas sem persistir o texto e representar estados vazios e cota esgotada.

## Riscos / Trade-offs

- **O intermediário ou provedor pode registrar corpos de requisição fora do banco local.** Configurar redação de payloads em logs, verificar retenção do provedor e revisar o fluxo de dados antes de liberar a função.
- **Um perfil sem conta não acompanha uma pessoa entre instalações ou dispositivos.** A cota fica vinculada ao perfil local anônimo; sincronização e cota entre dispositivos continuam fora do MVP.
- **Conteúdo fixo exige revisão editorial antes de cada publicação.** Versionar o pacote de conteúdo e bloquear a disponibilização de questões sem tópico, resposta correta e explicação revisados.
- **O piso `minSdk` 24 pode restringir aparelhos compatíveis.** Verificar os fluxos do MVP nesse nível e documentar a compatibilidade antes de publicar.
- **Uma chave de deduplicação por tópico e questão fixa pode agrupar erros diferentes do mesmo tópico.** Manter o histórico de ocorrências separado e revisar a granularidade dos tópicos no catálogo piloto.

## Migration Plan

Não há esquema Room de produto nem registros existentes no código inspecionado. Criar o primeiro esquema persistente e carregar o conteúdo piloto de forma idempotente. Antes de qualquer distribuição que já contenha dados de usuário, versionar o esquema e adicionar migrações Room; não armazenar texto de correção em migrações, logs ou backups do app.

## Follow-ups pré-distribuição

- Registrar a pessoa designada como Responsável editorial do MVP e a pessoa revisora no primeiro registro de aprovação; o processo editorial está em `docs/requirements/procedimento-editorial-conteudo-piloto.md`.
- Medir a latência contra o host real do intermediário e confirmar o timeout total de 20 s e o timeout de conexão de 8 s antes da distribuição; nenhum host está configurado neste ambiente.
- Validar instalação e fluxos principais em API 24 antes da distribuição; o emulador disponível para esta execução é API 29.

## Decisão de encerramento do MVP — 2026-10-27

A pessoa usuária considera o escopo implementado suficiente para encerrar o MVP e aceita as três verificações acima como follow-ups pré-distribuição. O encerramento desta change não afirma que a latência foi medida, que API 24 foi testada ou que todos os fluxos passaram por revisão visual e TalkBack. As capturas em 360×640 e 600×840 dp cobriram a tela inicial; os PNGs de protótipo continuam desatualizados e os arquivos-fonte não estão neste repositório.
