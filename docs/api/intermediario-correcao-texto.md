# Contrato do intermediário de correção de texto

Este contrato é consumido pelo app Gramap no endpoint `POST /v1/text-corrections`. O host do serviço é configuração de ambiente não secreta: `-Pgramap.correction.baseUrl=https://...` ou `GRAMAP_CORRECTION_BASE_URL`. O app aceita somente HTTPS. Não inclua chave de provedor nessa configuração, no Gradle, no app ou no repositório.

## Autenticação anônima

Ao criar o perfil local, o app gera um token aleatório UUID v4 com o gerador seguro do sistema operacional e o mantém no identificador do perfil local no Room. O token é enviado somente no cabeçalho `Authorization: Bearer <token>`. Ele identifica e autentica o perfil anônimo no intermediário; não é uma chave do provedor. O serviço deve validar o formato de 32 caracteres hexadecimais, aplicar a cota por token e nunca registrar o cabeçalho.

Perfis legados com o identificador fixo `local-profile` recebem um token aleatório na primeira leitura após esta versão. Nenhum texto, trecho ou hash do texto participa da criação do token ou do identificador da requisição.

## Requisição

```http
POST /v1/text-corrections
Authorization: Bearer 0123456789abcdef0123456789abcdef
Idempotency-Key: <identificador aleatório desta tentativa>
Content-Type: application/json
Accept: application/json
```

```json
{
  "text": "Enviei a mensagem a professora às 14h.",
  "clientLocalDate": "2026-10-26",
  "timeZoneId": "America/Fortaleza"
}
```

O app envia somente texto não vazio de até 500 pontos de código Unicode. `clientLocalDate` e `timeZoneId` informam o dia civil local usado pela cota. O `Idempotency-Key` é gerado em memória, sem derivação do texto, e reutilizado nas novas tentativas daquela mesma tentativa enquanto a tela estiver aberta. O intermediário deve devolver o mesmo resultado para chamadas repetidas com o mesmo token e chave de idempotência e contabilizar no máximo uma resposta válida.

## Resposta válida

```json
{
  "corrections": [
    {
      "original": "a professora",
      "corrected": "à professora",
      "topicId": "crase",
      "explanation": "O verbo pede a preposição a; antes do artigo a ocorre crase."
    }
  ],
  "remainingToday": 9,
  "resetsAtEpochMillis": 1793059200000
}
```

`corrections` pode ser vazio quando o texto não contém erros e pode ter no máximo 50 itens. Cada item precisa ter os quatro campos não vazios; `original` deve aparecer literalmente no texto enviado, `topicId` deve pertencer ao catálogo piloto e a explicação não pode exceder 500 pontos de código. `remainingToday` é a cota autoritativa após a resposta, entre 0 e 9. `resetsAtEpochMillis` é o instante futuro em milissegundos Unix em que a cota local será renovada. O app rejeita respostas fora dessas regras e não registra uso local nem erros de revisão para elas.

Qualquer resposta HTTP 2xx que cumpra esse contrato consome uma unidade, inclusive quando `corrections` está vazio. O intermediário deve contar somente respostas válidas, impor o máximo de 10 por perfil e `clientLocalDate`, calcular a renovação na próxima meia-noite de `timeZoneId` e retornar `remainingToday` após contabilizar a resposta. O serviço deve validar o fuso e a data e rejeitar datas futuras ou incompatíveis com sua janela de validade.

## Falhas

- `401` ou `403`: token anônimo inválido; o app mostra falha recuperável.
- `429`: cota diária esgotada; o app bloqueia novo envio na sessão atual.
- `5xx` e falhas de transporte: falha recuperável, sem uso local.
- Resposta 2xx inválida ou fora do contrato: falha recuperável, sem uso local.
- Timeout total da requisição: 20 segundos; timeout para conexão: 8 segundos.

O app não instala o plugin de log HTTP e não registra corpo, trechos, resposta bruta, token ou chave de idempotência. O intermediário e o provedor devem aplicar a mesma redação a logs, métricas, rastreamento e armazenamento de falhas. O provedor só é chamado pelo intermediário, onde sua chave e políticas de retenção ficam configuradas.

## Cota no dispositivo

O app mantém no Room somente a data local e o instante de cada resposta validada. Falha de rede, timeout, rejeição 4xx/5xx ou resposta fora do contrato não cria linha em `valid_quota_uses`. A contagem local bloqueia o décimo primeiro envio; o intermediário também impõe a cota para evitar que a alteração do relógio ou do banco no dispositivo a contorne.
