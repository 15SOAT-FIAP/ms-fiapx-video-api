# Diagrama de sequência da FIAP X

Diagrama de sequência do processamento de um vídeo, do login do usuário ao download do `.zip` com as imagens extraídas.

Participam o usuário, o AWS Cognito, o API Gateway, o `ms-fiapx-video-api` com o RDS Postgres, o `ms-fiapx-video-processor`, o AWS S3, o Resend e as filas do SQS.

Setas contínuas são chamadas, publicações e consumo de mensagens. Setas tracejadas são respostas e e-mails entregues ao usuário.

O diagrama omite dois detalhes. As respostas da API passam pelo API Gateway antes de chegar ao usuário. O API Gateway valida o JWT em todas as requisições, e não só na primeira.

## Fluxo completo

O fluxo tem 5 blocos:

| Bloco | O que acontece |
|---|---|
| 1. Autenticação | O usuário faz login no Cognito e recebe o JWT |
| 2. Envio do vídeo | A API registra o vídeo e devolve uma URL pré-assinada. O usuário envia o arquivo direto para o S3, que publica o evento de upload concluído na `video-uploaded` |
| 3. Processamento | O processor consome a mensagem, publica `PROCESSING` na `video-status`, baixa o vídeo, extrai os frames e gera o `.zip`. O KEDA escala o processor pelo tamanho da fila |
| 4. Resultado | O processor publica o resultado na `video-status`. A API atualiza o status e envia o e-mail pelo Resend |
| 5. Consulta e download | O usuário lista os vídeos com o status e baixa o `.zip` do S3 por uma URL pré-assinada |

![Fluxo de processamento de vídeo](resources/video-processing-flow.png)

Para editar o diagrama, abra no draw.io o arquivo [video-processing-flow.drawio](resources/video-processing-flow.drawio).

## Resultados e caminhos alternativos

| Caso | O que acontece |
|---|---|
| Sucesso | O processor grava o `.zip` no S3 e publica `COMPLETED`. O usuário recebe o e-mail com o link de download |
| Erro tratado pelo processor | O processor publica `FAILED` com o detalhe técnico. O usuário recebe o e-mail de erro |
| Processor cai sem publicar o resultado | Esgotadas as tentativas, o SQS move a mensagem para a `video-uploaded-dlq`. A API consome essa fila, marca o vídeo como `FAILED` e envia o e-mail de erro |
| API falha sempre ao consumir a `video-status` | Esgotadas as tentativas, o SQS move a mensagem para a `video-status-dlq`, e o Datadog emite um alerta |
| Usuário não envia o vídeo | A URL de upload expira e o vídeo continua em `AWAITING_UPLOAD` |

## Status do vídeo

| Status | Quando |
|---|---|
| `AWAITING_UPLOAD` | A API registrou o vídeo e ainda não recebeu a mensagem `PROCESSING` |
| `PROCESSING` | O processor começou a processar o vídeo |
| `COMPLETED` | O `.zip` está disponível para download |
| `FAILED` | O processamento falhou |

## Filas

| Fila | Quem publica | Quem consome |
|---|---|---|
| `video-uploaded` | S3 | `ms-fiapx-video-processor` |
| `video-uploaded-dlq` | SQS, após esgotar as tentativas | `ms-fiapx-video-api` |
| `video-status` | `ms-fiapx-video-processor` | `ms-fiapx-video-api` |
| `video-status-dlq` | SQS, após esgotar as tentativas | Ninguém. O Datadog emite um alerta |
