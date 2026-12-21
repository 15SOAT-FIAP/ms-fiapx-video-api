# 0003. Armazenar os vídeos no S3

Data: 2026-12-20

## Status

Aceito

## Contexto

O cliente envia um vídeo para ser processado, e o resultado do processamento precisa
ficar disponível para download. Vídeos são arquivos grandes: se o upload passar pelo
`ms-fiapx-video-api`, cada envio ocupa uma conexão e memória da API durante toda a
transferência. O disco da aplicação não serve, porque não é visto por outras réplicas nem
pelo `ms-fiapx-video-processor`, e se perde quando a réplica reinicia. O processamento
também precisa começar sozinho quando o vídeo termina de chegar. O
[ADR-0001](0001-usar-o-resend-para-notificar-o-cliente.md) já prevê um link do S3 no
e-mail de concluído.

A discussão aconteceu na [RFC-0003](../rfc/0003-armazenar-os-videos-no-s3.md). As
alternativas avaliadas:

- **Upload pela API.** Permite validar o arquivo durante o envio, mas ocupa conexão e
  memória da API em cada upload, e o arquivo trafega duas vezes.
- **Cliente avisando a API que o upload terminou.** Dispensa a configuração de eventos,
  mas o processamento passa a depender de mais uma chamada do cliente.
- **Disco da aplicação ou volume compartilhado.** O disco local não é visto por outras
  réplicas; o volume compartilhado acrescenta infraestrutura para fazer o que o S3 já faz.
- **Banco de dados.** Arquivos grandes aumentam o tamanho do banco e passam pela API do
  mesmo jeito.

## Decisão

Vamos guardar os vídeos enviados e os resultados do processamento em um bucket privado do
Amazon S3, com upload e download por URL pré-assinada e o processamento disparado pelo
evento de upload concluído do S3.

- O `ms-fiapx-video-api` registra o vídeo e devolve ao cliente uma URL pré-assinada de
  upload, restrita a um objeto e válida por pouco tempo. O cliente envia o arquivo direto
  para o S3, sem passar pela API.
- Quando o upload termina, o S3 publica o evento de upload concluído. O
  `ms-fiapx-video-processor` escuta esse evento e processa o vídeo.
- O `ms-fiapx-video-processor` lê o vídeo do S3 e grava o resultado no mesmo bucket.
- O `ms-fiapx-video-api` gera uma URL pré-assinada de download para o resultado, que é o
  link do e-mail de concluído do ADR-0001.
- Só os dois microsserviços acessam o bucket com credenciais da AWS. O cliente recebe
  apenas URLs pré-assinadas.
- O acesso ao S3 fica em um gateway na camada `adapters`, atrás de uma porta do `domain`,
  e a escuta do evento é um adaptador de entrada do processor, como define o
  [ADR-0002](0002-adotar-clean-architecture-nos-microsservicos.md).

O canal que leva o evento ao processor, a forma como a API acompanha o status, a validade
das URLs, o tamanho máximo de vídeo, o tempo de retenção dos arquivos e a organização do
bucket ficam para a implementação.

## Consequências

- (+) Um upload grande não ocupa conexão nem memória do `ms-fiapx-video-api`.
- (+) O processamento começa assim que o upload termina, sem depender do cliente nem da
  API.
- (+) Os arquivos ficam acessíveis a qualquer réplica dos dois microsserviços e não se
  perdem quando uma réplica reinicia.
- (+) O cliente nunca recebe credenciais da AWS; cada URL vale para um objeto, uma
  operação e um prazo.
- (+) O S3 está disponível na AWS Academy, onde o projeto roda.
- (-) A API não vê o arquivo durante o envio, então tamanho e formato só são validados no
  processamento.
- (-) O evento vai para o processor, não para a API, que precisa de outro meio para saber
  que o upload terminou.
- (-) O S3 entrega o evento ao menos uma vez, e o processor precisa tratar entregas
  repetidas.
- (-) O canal do evento até o processor é mais um recurso de infraestrutura a provisionar.
- (-) Com as credenciais temporárias da AWS Academy, as URLs pré-assinadas expiram junto
  com as credenciais, mesmo que o prazo pedido seja maior.
- (-) Um único `PUT` aceita até 5 GB; vídeos maiores exigiriam upload em partes.
- (-) Quem tiver uma URL pode usá-la até ela expirar.
- (-) Sem regra de limpeza, os arquivos acumulam no bucket e consomem espaço e créditos.
