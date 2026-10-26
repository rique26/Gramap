# Tasks

## 1. Fechar pré-requisitos de conteúdo e serviço

- [ ] 1.1 Definir quem aprova o conteúdo piloto e registrar um procedimento editorial; verificar que o procedimento cobre autoria, revisão de tópico, resposta e explicação antes de publicar questões.
- [ ] 1.2 Medir o tempo de resposta do intermediário e definir o timeout; verificar que timeout e nova tentativa estão descritos no contrato do serviço.
- [ ] 1.3 Confirmar a instalação e os fluxos principais no `minSdk` 24; verificar em dispositivo ou emulador API 24 e registrar a matriz mínima de compatibilidade.

## 2. Preparar conteúdo e persistência local

- [ ] 2.1 Definir e carregar o catálogo piloto com questões fixas; verificar automaticamente que cada lição tem de 3 a 6 questões, quatro alternativas, uma resposta correta, tópico e explicação revisada, e que cada tópico de revisão tem questão fixa.
- [ ] 2.2 Criar o esquema Room para perfil, lição em andamento, respostas, ocorrências de erro, itens de revisão e usos válidos da cota; verificar o esquema e confirmar que não contém texto enviado, trechos ou identificadores derivados.
- [ ] 2.3 Separar ocorrências de erro dos itens deduplicados de revisão; verificar que erros repetidos atualizam o item sem apagar ocorrências usadas nas estatísticas.

## 3. Implementar progressão e lições

- [ ] 3.1 Implementar perfil local, lista simples de fases e continuação da lição em andamento ou da próxima disponível; verificar estados concluído/atual/bloqueado e confirmar que a UI não exibe mapa de ilhas nem conteúdo além do piloto.
- [ ] 3.2 Implementar seleção, confirmação, feedback certo/errado, bloqueio de troca, resultado e retomada após fechamento; verificar cada cenário de `lesson-practice` com testes de domínio e de interface.
- [ ] 3.3 Conceder 10 XP por acerto somente na primeira conclusão; verificar que repetir a lição não altera o XP total e que reabrir após encerramento não concede XP duplicado.

## 4. Implementar revisão espaçada

- [ ] 4.1 Implementar a sequência de 1, 3, 7 e 14 dias, saída após quatro acertos, reinício em 1 dia após erro e cálculo da próxima data a partir da resposta; verificar com testes de domínio inclusive atraso, ausência e reincidência.
- [ ] 4.2 Implementar fila ordenada pelos vencimentos mais antigos e sessões de até 10 itens; verificar que a fila vazia é informada e que itens excedentes permanecem vencidos para a próxima sessão.
- [ ] 4.3 Implementar questões fixas de revisão por tópico e deduplicação por tópico + ID da questão; verificar que erros do "Corrige meu zap" não gravam o texto nem identificadores derivados e que um item dominado é reaberto ao reincidir.
- [ ] 4.4 Construir telas da fila e da sessão de revisão separada das lições novas; verificar os estados vazio, vencido, resposta certa, resposta errada e conclusão da sessão.

## 5. Implementar correção de texto segura

- [ ] 5.1 Definir e integrar o contrato do intermediário seguro sem chave de provedor no app; verificar autenticação do perfil local anônimo, validação de resposta e proteção contra registro de payloads em logs.
- [ ] 5.2 Aplicar o limite de 10 respostas válidas por dia; verificar que resposta válida com ou sem erros consome uma unidade e que falha de rede, timeout ou contrato inválido não consome cota.
- [ ] 5.3 Construir os estados de entrada, divulgação antes do envio, carregamento, resultado com erros, resultado sem erros, falha recuperável e cota esgotada; verificar que o contador de 500 caracteres funciona e que nova tentativa mantém o texto somente em memória.

## 6. Fechar estatísticas, operação offline e interface

- [ ] 6.1 Implementar percentual sobre o total de lições do piloto, contagem de erros por ocorrência e XP total; verificar estado inicial, ordenação de tópicos e consistência entre perfil e estatísticas.
- [ ] 6.2 Verificar persistência de respostas, XP e fila após encerramento abrupto e uso offline de conteúdo carregado; confirmar que somente a correção de texto exige conexão.
- [ ] 6.3 Remover streak, vidas, ranking e estatísticas extras da navegação do MVP e corrigir sobreposições dos protótipos; verificar a lista de telas MVP e os estados em pelo menos dois tamanhos de tela, com acessibilidade de toque, contraste e leitor de tela.
