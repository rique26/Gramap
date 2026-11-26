# Desenho da revisão por assunto

## Contexto

A tela inicial já oferece acesso à fila agendada. O repositório local mantém as questões fixas de revisão, os vínculos editoriais com os exercícios e o registro deduplicado de erros. A elegibilidade da trilha é calculada a partir do progresso e dos pré-requisitos.

## Objetivos e limites

- Viabilizar acesso imediato à prática por assunto com o catálogo do aparelho.
- Reaproveitar a interação de múltipla escolha e a política de revisão espaçada.
- Reservar simulados e novos formatos de questões para entregas próprias.

## Decisões

- **Navegação.** A ação Revisar entra antes dos cartões dos mundos na tela inicial. O catálogo abre a sessão do assunto com uma rota por ID, e Revisões de hoje continua disponível por uma rota própria. O resultado da lição abre essa fila diretamente.
- **Conjunto de questões.** Usar a prática de múltipla escolha das lições publicadas com vínculo de revisão válido. Para um assunto que só dispõe de uma questão fixa publicada, usar essa questão. Incluir a questão fixa original de assuntos do piloto que continuem disponíveis no catálogo, mesmo enquanto a lição correspondente aguarda sua integração à trilha completa. Limitar cada sessão a cinco itens distintos e variar a seleção quando a oferta ultrapassar esse limite.
- **Persistência.** Avaliar pelo mesmo gabarito da prática. Para erros, usar uma origem de revisão por assunto e a mesma transação que registra ocorrências e cria ou atualiza o item agendado. A aprovação de uma resposta trata a sessão avulsa e a agendada como operações diferentes. A sessão avulsa contabiliza acertos para o próprio resultado.
- **Sessão.** Compartilhar a interação de múltipla escolha com a revisão espaçada. A seleção de assunto e o agendamento diário têm pontos de entrada próprios. Ao reabrir uma sessão descartada, gerar outra seleção. Erros já confirmados permanecem registrados.
- **Pesquisa.** Comparar nomes de assuntos sem distinção de caixa, acentos ou espaços marginais. Apresentar o nome editorial completo na lista e o estado vazio quando a consulta não tiver resultados.

## Riscos e cuidados

- Alguns assuntos têm uma questão compatível. A sessão usa a quantidade disponível e informa o total real.
- Uma questão de prática pode ter mudado entre versões do currículo. Resolver as perguntas e seus vínculos pelo catálogo ativo e pelos IDs editoriais.
- Toques repetidos em Confirmar podem causar lançamentos duplicados. Desabilitar a confirmação enquanto a resposta é gravada e manter a seleção em caso de falha recuperável.
- Uma sessão agendada pode mudar enquanto o app está em segundo plano. Preservar a validação de disponibilidade e o agendamento já existentes.

## Implantação

Usar as tabelas atuais e preservar os identificadores das revisões do piloto. Validar o fluxo com uma base nova, com uma fila anterior e com o aparelho offline.
