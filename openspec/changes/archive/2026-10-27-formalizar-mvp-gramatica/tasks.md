# Tasks

## 1. Fechar pré-requisitos de conteúdo e serviço

- [x] 1.1 Definir quem aprova o conteúdo piloto e registrar um procedimento editorial; verificar que o procedimento cobre autoria, revisão de tópico, resposta e explicação antes de publicar questões. O papel de Responsável editorial do MVP e o fluxo de aprovação estão em `docs/requirements/procedimento-editorial-conteudo-piloto.md`.
- [x] 1.2 Registrar o aceite do MVP com a medição real de latência como follow-up pré-distribuição. O contrato e o cliente usam timeout total de 20 s, conexão de 8 s e nova tentativa idempotente; a latência ainda não foi medida porque não há host configurado neste ambiente.
- [x] 1.3 Registrar o aceite do MVP com a validação em API 24 como follow-up pré-distribuição. `minSdk` está configurado como 24 e a suíte foi executada em API 29; não houve validação em dispositivo API 24.

## 2. Preparar conteúdo e persistência local

- [x] 2.1 Definir e carregar o catálogo piloto com questões fixas; verificar automaticamente que cada lição tem de 3 a 6 questões, quatro alternativas, uma resposta correta, tópico e explicação revisada, e que cada tópico de revisão tem questão fixa.
- [x] 2.2 Criar o esquema Room para perfil, lição em andamento, respostas, ocorrências de erro, itens de revisão e usos válidos da cota; verificar o esquema e confirmar que não contém texto enviado, trechos ou identificadores derivados.
- [x] 2.3 Separar ocorrências de erro dos itens deduplicados de revisão; verificar que erros repetidos atualizam o item sem apagar ocorrências usadas nas estatísticas.

## 3. Implementar progressão e lições

- [x] 3.1 Implementar perfil local, lista simples de fases e continuação da lição em andamento ou da próxima disponível; verificar estados concluído/atual/bloqueado e confirmar que a UI não exibe mapa de ilhas nem conteúdo além do piloto.
- [x] 3.2 Implementar seleção, confirmação, feedback certo/errado, bloqueio de troca, resultado e retomada após fechamento; verificar cada cenário de `lesson-practice` com testes de domínio e de interface.
- [x] 3.3 Conceder 10 XP por acerto somente na primeira conclusão; verificar que repetir a lição não altera o XP total e que reabrir após encerramento não concede XP duplicado.

## 4. Implementar revisão espaçada

- [x] 4.1 Implementar a sequência de 1, 3, 7 e 14 dias, saída após quatro acertos, reinício em 1 dia após erro e cálculo da próxima data a partir da resposta; verificar com testes de domínio inclusive atraso, ausência e reincidência.
- [x] 4.2 Implementar fila ordenada pelos vencimentos mais antigos e sessões de até 10 itens; verificar que a fila vazia é informada e que itens excedentes permanecem vencidos para a próxima sessão.
- [x] 4.3 Implementar questões fixas de revisão por tópico e deduplicação por tópico + ID da questão; verificar que erros do "Corrige meu zap" não gravam o texto nem identificadores derivados e que um item dominado é reaberto ao reincidir.
- [x] 4.4 Construir telas da fila e da sessão de revisão separada das lições novas; verificar os estados vazio, vencido, resposta certa, resposta errada e conclusão da sessão.

## 5. Implementar correção de texto segura

- [x] 5.1 Definir e integrar o contrato do intermediário seguro sem chave de provedor no app; verificar autenticação do perfil local anônimo, validação de resposta e proteção contra registro de payloads em logs.
- [x] 5.2 Aplicar o limite de 10 respostas válidas por dia; verificar que resposta válida com ou sem erros consome uma unidade e que falha de rede, timeout ou contrato inválido não consome cota.
- [x] 5.3 Construir os estados de entrada, divulgação antes do envio, carregamento, resultado com erros, resultado sem erros, falha recuperável e cota esgotada; verificar que o contador de 500 caracteres funciona e que nova tentativa mantém o texto somente em memória.

## 6. Fechar estatísticas, operação offline e interface

- [x] 6.1 Implementar percentual sobre o total de lições do piloto, contagem de erros por ocorrência e XP total; verificar estado inicial, ordenação de tópicos e consistência entre perfil e estatísticas.
- [x] 6.2.1 Auditar o caminho offline: o catálogo do piloto é empacotado localmente e o único cliente HTTP é usado pela correção de texto; cobrir falha de rede recuperável nos testes host.
- [x] 6.2.2 Verificar respostas, XP e fila após reabrir o banco e praticar sem conexão (teste Room/instrumentado). `LearningPersistenceTest` passou no emulador API 29.
- [x] 6.3.1 Limitar a navegação MVP a início/perfil, lição, fila de revisão, sessão de revisão, correção de texto e estatísticas; remover streak, vidas, ranking e métricas extras.
- [x] 6.3.2 Usar lista rolável, componentes Material 3 e rótulo semântico para o progresso; adicionar previews de estatísticas em 360×640 e 600×840 dp.
- [x] 6.3.3 Registrar o aceite do MVP com a revisão visual completa, TalkBack e atualização dos protótipos ainda pendentes como follow-ups. As capturas da tela inicial em 360×640 e 600×840 dp não mostraram sobreposição; os demais fluxos e leitor de tela não foram verificados. Os PNGs de `docs/design` ainda mostram mapa, streak/vidas e métricas extras, e os arquivos-fonte dos protótipos não estão neste repositório.
