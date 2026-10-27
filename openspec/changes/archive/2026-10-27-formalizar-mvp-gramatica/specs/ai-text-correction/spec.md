# Spec Delta

## Purpose

Define a correção de textos fornecidos pela pessoa usuária, com explicações didáticas, proteção do texto e recuperação segura de falhas.

## ADDED Requirements

### Requirement: Limitar e validar a entrada de texto
O sistema DEVE (MUST) aceitar texto digitado ou colado de até 500 caracteres, mostrar a contagem e impedir o envio de texto vazio ou acima do limite.

#### Scenario: Texto dentro do limite
- **WHEN** a pessoa informa um texto não vazio com até 500 caracteres
- **THEN** o sistema mostra a contagem e habilita o envio

#### Scenario: Texto acima do limite
- **WHEN** a pessoa informa mais de 500 caracteres
- **THEN** o sistema informa o limite e não envia o texto

### Requirement: Informar o envio e proteger o texto
Antes de enviar o texto, o sistema DEVE (MUST) informar que ele será transmitido para o serviço de correção e DEVE (MUST) evitar sua persistência no banco de dados local.

#### Scenario: Enviar texto para correção
- **WHEN** a pessoa inicia uma correção
- **THEN** o sistema informa que o texto sai do aparelho e o mantém somente no estado em memória necessário para a tentativa atual

#### Scenario: Falha durante a tentativa
- **WHEN** a tentativa falha enquanto a tela permanece aberta
- **THEN** o sistema preserva o texto em memória para permitir nova tentativa sem gravá-lo no banco local

### Requirement: Encaminhar a correção com segurança
O sistema DEVE (MUST) enviar o texto ao serviço por um intermediário seguro, manter a chave de API fora do aplicativo e aplicar um timeout definido para a solicitação.

#### Scenario: Solicitação válida
- **WHEN** a pessoa envia um texto válido com conexão disponível
- **THEN** o serviço recebe a solicitação pelo intermediário seguro dentro do limite de tempo definido

### Requirement: Aplicar limite diário de correções
O sistema DEVE (MUST) limitar a pessoa usuária a 10 respostas válidas do serviço por dia, informar quantas ainda estão disponíveis e quando o uso será liberado novamente. Falhas de rede, timeout e respostas fora do contrato não consomem cota.

#### Scenario: Há cota disponível
- **WHEN** a pessoa abre a correção antes de atingir o limite diário
- **THEN** o sistema informa a cota restante e permite solicitar uma correção

#### Scenario: Cota diária esgotada
- **WHEN** a pessoa já usou as 10 correções do dia
- **THEN** o sistema bloqueia novo envio e informa quando a cota será renovada

#### Scenario: Tentativa falha
- **WHEN** uma solicitação termina por falha de rede, timeout ou resposta fora do contrato
- **THEN** o sistema não desconta uma correção da cota diária

### Requirement: Validar e apresentar o resultado
O sistema DEVE (MUST) validar a resposta do serviço e, quando válida, apresentar cada correção com trecho original, trecho correto, tópico gramatical e explicação curta.

#### Scenario: Resposta com correções
- **WHEN** o serviço retorna uma resposta válida com erros identificados
- **THEN** o sistema mostra cada trecho original e corrigido, a categoria e a explicação e encaminha cada erro para a revisão do tópico

#### Scenario: Texto sem erros
- **WHEN** o serviço retorna uma resposta válida sem erros
- **THEN** o sistema mostra uma mensagem positiva em vez de uma lista vazia

#### Scenario: Resposta fora do contrato
- **WHEN** o serviço retorna dados que não atendem ao contrato esperado
- **THEN** o sistema trata a resposta como falha e não a apresenta como correção

### Requirement: Recuperar falhas de correção
Em caso de ausência de conexão, indisponibilidade, timeout ou resposta inválida, o sistema DEVE (MUST) mostrar uma mensagem amigável, preservar o texto na sessão atual e permitir nova tentativa sem travar.

#### Scenario: Serviço indisponível ou timeout
- **WHEN** a solicitação não recebe resposta válida dentro do limite de tempo
- **THEN** o sistema informa a falha, mantém o texto na tela e oferece nova tentativa

#### Scenario: Sem conexão
- **WHEN** a pessoa tenta corrigir sem conexão à internet
- **THEN** o sistema informa que a correção exige conexão e mantém o texto na tela
