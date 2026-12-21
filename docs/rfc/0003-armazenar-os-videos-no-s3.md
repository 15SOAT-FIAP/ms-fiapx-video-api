# RFC-0003. Armazenar os vídeos no S3

Data: 20/12/2026
Autor: @rogerbertan

## Status

`Encerrada - Aprovada`

## Resumo

Guardar no Amazon S3 os vídeos enviados pelos clientes e os resultados do processamento.
O cliente envia o vídeo direto para o S3 por uma URL pré-assinada gerada pelo
`ms-fiapx-video-api`. Quando o upload termina, o S3 publica um evento, e o
`ms-fiapx-video-processor` escuta esse evento para processar o vídeo.

## Problema

O cliente envia um vídeo para ser processado, e o resultado do processamento precisa
ficar disponível para download. Os dois arquivos precisam de um lugar para ficar entre o
envio, o processamento e o download.

Vídeos são arquivos grandes. Se o upload passar pelo `ms-fiapx-video-api`, cada envio
ocupa uma conexão e memória da API durante toda a transferência, e alguns envios
simultâneos já disputam os recursos com as requisições comuns.

Guardar os arquivos no disco da aplicação não funciona com mais de uma réplica: o arquivo
fica só na réplica que recebeu o envio, e o `ms-fiapx-video-processor` precisa ler o vídeo
de onde quer que esteja rodando. O disco também se perde quando a réplica reinicia.

O processamento também precisa começar sozinho quando o vídeo termina de chegar, sem que o
cliente tenha que avisar.

A [RFC-0001](0001-notificar-o-cliente-pelo-resend.md) já definiu que o e-mail de concluído
traz um link do S3 para o download, mas ainda não há decisão sobre onde os arquivos ficam,
como o vídeo chega até lá e como o processamento é disparado.

## Proposta Técnica

Os vídeos enviados e os resultados do processamento ficam em um bucket privado do Amazon
S3, sem acesso público.

**Upload.** O cliente pede ao `ms-fiapx-video-api` para enviar um vídeo. A API registra o
vídeo e devolve uma URL pré-assinada de upload, válida por pouco tempo e restrita a um
único objeto. O cliente envia o arquivo direto para o S3 com essa URL. O vídeo não passa
pela API.

**Disparo do processamento.** Quando o upload termina, o S3 publica o evento de upload
concluído. O `ms-fiapx-video-processor` escuta esse evento e começa a processar o vídeo.
Nem o cliente nem a API precisam avisar o processor.

**Processamento.** O `ms-fiapx-video-processor` lê o vídeo do S3, processa e grava o
resultado no mesmo bucket.

**Download.** O `ms-fiapx-video-api` gera uma URL pré-assinada de download para o
resultado. É esse o link do e-mail de concluído da RFC-0001.

**Acesso.** Só os dois microsserviços acessam o bucket com credenciais da AWS. O cliente
nunca recebe credenciais. Ele só recebe URLs pré-assinadas, cada uma para um objeto e uma
operação, com prazo de validade.

**Camadas.** Seguindo a Clean Architecture da
[RFC-0002](0002-organizar-o-codigo-dos-microsservicos.md), o acesso ao S3 fica em um
gateway na camada `adapters`, atrás de uma porta definida no `domain`, e o ponto que
escuta o evento do S3 é um adaptador de entrada do `ms-fiapx-video-processor`. O domínio
não conhece o S3.

## Impacto esperado

**Benefícios.**

- O vídeo não passa pela API, então um upload grande não ocupa conexão nem memória do
  `ms-fiapx-video-api`.
- O processamento começa assim que o upload termina, sem depender do cliente nem da API.
- Os arquivos ficam em um só lugar, acessível por qualquer réplica dos dois
  microsserviços, e não se perdem quando uma réplica reinicia.
- O cliente nunca recebe credenciais da AWS. Cada URL dá acesso a um objeto, para uma
  operação, por tempo limitado.
- O S3 está disponível na AWS Academy, ambiente onde o projeto roda.

**Riscos e custos.**

- A API não vê o arquivo durante o envio. O tamanho e o formato informados pelo cliente
  não são garantidos, e o vídeo precisa ser validado no processamento.
- O evento de upload concluído vai para o processor, não para a API. É preciso definir
  como o `ms-fiapx-video-api` fica sabendo que o upload terminou e que o processamento
  começou.
- O S3 entrega o evento ao menos uma vez, o que pode incluir entregas repetidas. O
  processor precisa reconhecer um vídeo que já processou ou que está processando.
- O evento precisa de um canal configurado na AWS até o processor. É mais um recurso de
  infraestrutura a provisionar.
- Uma URL pré-assinada assinada com credenciais temporárias expira junto com elas, mesmo
  que o prazo pedido seja maior. As credenciais da AWS Academy são temporárias, o que pode
  encurtar a validade dos links de upload e de download.
- Um único `PUT` no S3 aceita objetos de até 5 GB. Vídeos maiores exigiriam upload em
  partes, com várias URLs.
- Quem tiver a URL pode usá-la até ela expirar. Se um cliente repassar o link de download,
  quem o recebe acessa o resultado desse cliente durante esse prazo.
- Os arquivos acumulam no bucket se não houver regra de limpeza, o que consome espaço e
  créditos da AWS Academy.

## Alternativas consideradas

- **Upload pela API**, com o cliente enviando o vídeo para o `ms-fiapx-video-api`, que
  repassa o arquivo ao S3 e avisa o processor. A API pode validar o arquivo durante o
  envio e sabe na hora que ele chegou, mas cada upload ocupa uma conexão e memória da API
  durante toda a transferência, e o arquivo trafega duas vezes.
- **Cliente avisando a API que o upload terminou**, em vez do evento do S3. Não precisa de
  configuração de eventos na AWS, mas o processamento passa a depender de o cliente fazer
  mais uma chamada. Se ele fechar a página antes, o vídeo fica parado no bucket.
- **Disco da aplicação ou volume compartilhado.** Não traz serviço novo, mas o disco local
  não é visto por outras réplicas e se perde quando a réplica reinicia. Um volume
  compartilhado resolve a visibilidade, mas acrescenta infraestrutura para fazer o que o S3
  já faz.
- **Banco de dados**, guardando o vídeo como binário. Mantém tudo em um lugar só, mas
  arquivos de centenas de megabytes aumentam o tamanho do banco, deixam os backups lentos
  e passam pela API do mesmo jeito.

## Pontos em aberto

- Por qual canal o evento do S3 chega ao `ms-fiapx-video-processor`?
- Como o `ms-fiapx-video-api` fica sabendo que o upload terminou e acompanha o status do
  processamento?
- Qual a validade das URLs de upload e de download, considerando as credenciais temporárias
  da AWS Academy?
- Qual o tamanho máximo de vídeo aceito, e vale suportar upload em partes para arquivos
  acima de 5 GB?
- Por quanto tempo os vídeos e os resultados ficam no bucket antes de serem apagados?
- Como os objetos são organizados no bucket: nome do bucket, prefixos e nome de cada
  arquivo?

## Decisão registrada

- **Resultado**: `Encerrada - Aprovada`
- **Data**: 20/12/2026
- **Aprovada por**: @rogerbertan, @binhajus, @kalelfleith, @Tetheugas
- **ADR gerado**: [ADR-0003](../adr/0003-armazenar-os-videos-no-s3.md)

O time concordou em guardar os vídeos e os resultados no S3, com upload e download por URL
pré-assinada, e em disparar o processamento pelo evento de upload concluído do S3. Os
pontos em aberto ficam para a implementação.
