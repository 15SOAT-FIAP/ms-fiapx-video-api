# 0004. Usar SQS para comunicar o resultado do processamento

Data: 2026-12-20

## Status

Aceito

## Contexto

O `ms-fiapx-video-processor` processa o vídeo em segundo plano, disparado pelo evento de
upload concluído do S3, como define o [ADR-0003](0003-armazenar-os-videos-no-s3.md).
Quando o processamento termina, o `ms-fiapx-video-api` precisa saber o resultado, porque
guarda o status do vídeo e envia o e-mail de concluído ou de erro do
[ADR-0001](0001-usar-o-resend-para-notificar-o-cliente.md). Se o processor chamar a API
por REST e a API não responder naquele instante, o resultado se perde.

A discussão aconteceu na
[RFC-0004](../rfc/0004-comunicar-o-resultado-do-processamento-por-fila.md). As
alternativas avaliadas:

- **REST direto do processor para a API.** Mais simples, mas depende de a API estar no ar
  na hora da chamada e obriga o processor a conhecer a API, se autenticar nela e repetir
  chamadas que falharem.
- **API consultando o processamento periodicamente.** Dispensa a fila, mas atrasa o
  resultado até o próximo ciclo e gera consultas sem novidade.
- **SNS com SQS.** Permite outros consumidores no futuro, mas hoje a API é o único.
- **Banco de dados compartilhado.** Acopla o processor ao esquema do banco da API.

## Decisão

Vamos comunicar o resultado do processamento de forma assíncrona, pela fila `video-status`
do Amazon SQS, em vez de REST direto entre os microsserviços.

- O `ms-fiapx-video-processor` publica uma mensagem na fila `video-status` quando o
  processamento termina com sucesso ou com erro. A mensagem identifica o vídeo e o
  resultado. A de sucesso informa onde o resultado ficou no S3, e a de erro traz o detalhe
  técnico da falha.
- O `ms-fiapx-video-api` consome a fila, atualiza o status do vídeo e dispara o e-mail do
  ADR-0001. A API só apaga a mensagem depois de atualizar o status.
- A API ignora mensagens de um vídeo que já está em estado final, para que entregas
  repetidas não mudem o status nem enviem um segundo e-mail.
- A publicação é um gateway na camada `adapters` do processor, e o consumo é um adaptador
  de entrada na camada `adapters` da API, como define o
  [ADR-0002](0002-adotar-clean-architecture-nos-microsservicos.md).

O tipo da fila, o formato da mensagem, a fila de mensagens mortas, a publicação do início
do processamento, o tempo de visibilidade e a retenção ficam para a implementação.

## Consequências

- (+) O resultado não se perde quando a API está fora do ar. A mensagem fica na fila até a
  API consumi-la, por 4 dias no padrão do SQS.
- (+) O processor não conhece o endereço da API nem se autentica nela.
- (+) Um pico de vídeos terminando ao mesmo tempo vira mensagens na fila, consumidas no
  ritmo da API.
- (+) O SQS está disponível na AWS Academy, onde o projeto roda.
- (-) O status do vídeo na API é atualizado com atraso em relação ao fim do processamento.
- (-) O SQS pode entregar a mesma mensagem mais de uma vez e fora de ordem, e a API precisa
  tratar esses casos.
- (-) Sem fila de mensagens mortas, uma mensagem que sempre falha é lida até expirar a
  retenção.
- (-) Rastrear um problema exige olhar o processor, a fila e a API.
- (-) A fila é mais um recurso de infraestrutura, e os dois serviços precisam de
  permissão sobre ela.
- (-) O formato da mensagem é um contrato entre os dois repositórios, e uma mudança nele
  precisa ser feita nos dois ao mesmo tempo.
