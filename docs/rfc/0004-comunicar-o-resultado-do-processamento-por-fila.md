# RFC-0004. Comunicar o resultado do processamento por fila

Data: 20/12/2026
Autor: @rogerbertan

## Status

`Encerrada - Aprovada`

## Resumo

O `ms-fiapx-video-processor` avisa o `ms-fiapx-video-api` de que um vídeo foi processado
ou teve erro publicando uma mensagem na fila `video-status` do Amazon SQS, em vez de chamar
a API por REST. A API consome a fila, atualiza o status do vídeo e envia o e-mail ao
cliente.

## Problema

O `ms-fiapx-video-processor` processa o vídeo em segundo plano, disparado pelo evento de
upload concluído do S3, como define a [RFC-0003](0003-armazenar-os-videos-no-s3.md). Quando
o processamento termina, o `ms-fiapx-video-api` precisa saber o resultado, porque é a API
que guarda o status do vídeo e que envia o e-mail de concluído ou de erro da
[RFC-0001](0001-notificar-o-cliente-pelo-resend.md).

O caminho mais direto é o processor chamar um endpoint REST da API ao terminar. Nesse
caso, se a API estiver fora do ar, reiniciando ou sobrecarregada no momento da chamada, o
resultado se perde, a menos que o processor guarde o aviso e tente de novo. O processor
também passa a conhecer o endereço da API e a se autenticar nela, e um vídeo processado
fica sem status atualizado sempre que a API não responder.

A questão é como o resultado do processamento chega à API sem depender de os dois serviços
estarem disponíveis no mesmo instante.

## Proposta Técnica

A comunicação do resultado passa a ser assíncrona, por uma fila do Amazon SQS chamada
`video-status`.

**Publicação.** Quando o processamento termina, o `ms-fiapx-video-processor` publica uma
mensagem na fila `video-status`. Ele publica em dois casos:

- o processamento terminou com sucesso, e o resultado já está gravado no S3;
- o processamento terminou com erro.

A mensagem identifica o vídeo e diz qual foi o resultado. A de sucesso informa onde o
resultado ficou no S3. A de erro traz o detalhe técnico da falha, que a API registra em log
e não mostra ao cliente, como define a RFC-0001.

**Consumo.** O `ms-fiapx-video-api` consome a fila `video-status`. Para cada mensagem, a
API atualiza o status do vídeo e dispara o e-mail de concluído ou de erro. A API só apaga a
mensagem da fila depois de atualizar o status. Se ela falhar antes disso, a mensagem volta
a ficar visível na fila e é lida de novo.

**Mensagens repetidas.** A fila pode entregar a mesma mensagem mais de uma vez e fora de
ordem. A API ignora uma mensagem de um vídeo que já está em estado final, de modo que uma
entrega repetida não muda o status nem dispara um segundo e-mail.

**Camadas.** Seguindo a Clean Architecture da
[RFC-0002](0002-organizar-o-codigo-dos-microsservicos.md), a publicação é um gateway na
camada `adapters` do processor, atrás de uma porta do `domain`. O consumo é um adaptador de
entrada na camada `adapters` da API, que chama o caso de uso de atualização de status.

Nenhum dos dois serviços chama o outro por REST para comunicar o resultado.

## Impacto esperado

**Benefícios.**

- O resultado não se perde quando a API está fora do ar. A mensagem fica na fila, por 4
  dias no padrão do SQS e até 14 dias se configurado, e a API a consome quando voltar.
- O processor não precisa conhecer o endereço da API nem se autenticar nela. Ele só
  conhece a fila.
- Um pico de vídeos terminando ao mesmo tempo vira mensagens na fila, que a API consome no
  próprio ritmo, em vez de chamadas simultâneas contra a API.
- O SQS está disponível na AWS Academy, onde o projeto roda.

**Riscos e custos.**

- A atualização do status passa a ser eventual: entre o fim do processamento e o consumo
  da mensagem, a API ainda mostra o vídeo como em processamento.
- O SQS entrega a mensagem ao menos uma vez e não garante a ordem. A API precisa tratar
  mensagens repetidas e fora de ordem sem atualizar o status duas vezes nem enviar dois
  e-mails.
- Uma mensagem que falha sempre ao ser consumida volta para a fila repetidamente. Sem uma
  fila de mensagens mortas, ela fica sendo lida até expirar a retenção.
- O fluxo fica mais difícil de rastrear: o resultado de um vídeo passa pelo processor, pela
  fila e pela API, e um problema exige olhar os três.
- A fila é mais um recurso de infraestrutura a provisionar, e os dois serviços passam a
  precisar de credenciais da AWS com permissão sobre ela.
- O formato da mensagem vira um contrato entre os dois repositórios. Uma mudança nele
  precisa ser feita nos dois ao mesmo tempo.

## Alternativas consideradas

- **REST direto do processor para a API.** É o mais simples de implementar e a API recebe o
  resultado na hora. Em compensação, o processor passa a depender de a API estar no ar no
  momento da chamada, precisa conhecer o endereço da API e se autenticar nela, e teria que
  implementar a própria lógica de novas tentativas para não perder resultados.
- **API consultando o processamento periodicamente**, no S3 ou em um endpoint do
  processor. Não exige fila, mas a API só descobre o resultado no próximo ciclo de
  consulta, e a maior parte das consultas volta sem novidade.
- **SNS com SQS**, publicando o resultado em um tópico assinado por uma fila. Permite que
  outros serviços recebam o mesmo evento no futuro, mas hoje a API é o único consumidor, e
  o tópico seria mais um recurso sem uso.
- **Banco de dados compartilhado**, com o processor gravando o status direto no banco da
  API. Dispensa fila e chamada, mas acopla o processor ao esquema do banco da API e quebra a
  separação entre os dois microsserviços.

## Pontos em aberto

- A fila `video-status` é do tipo padrão ou FIFO? A padrão tem vazão maior e pode repetir
  ou reordenar mensagens; a FIFO garante ordem e entrega única, com vazão limitada.
- Qual o formato exato da mensagem: campos, nomes e versão do contrato?
- A fila `video-status` tem uma fila de mensagens mortas, e com quantas tentativas uma
  mensagem vai para ela? O que a API faz com o que chegar lá?
- O processor também publica que começou a processar, para a API mostrar o vídeo como em
  processamento, ou só o resultado final?
- Qual o tempo de visibilidade da mensagem e o tempo de retenção da fila?

## Decisão registrada

- **Resultado**: `Encerrada - Aprovada`
- **Data**: 20/12/2026
- **Aprovada por**: @rogerbertan, @binhajus, @kalelfleith, @Tetheugas
- **ADR gerado**:
  [ADR-0004](../adr/0004-usar-sqs-para-comunicar-o-resultado-do-processamento.md)

O time concordou em comunicar o resultado do processamento pela fila `video-status` do
SQS, em vez de REST direto, para que o resultado não se perca quando a API estiver
indisponível. Os pontos em aberto ficam para a implementação.
