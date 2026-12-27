# 0001. Usar o Resend para notificar o cliente

Data: 2026-12-20

## Status

Aceito

## Contexto

O processamento de um vídeo na FIAP X termina em segundo plano, depois da requisição que o
envia. Sem um aviso, o cliente só descobre que o vídeo ficou pronto, ou que falhou,
consultando a API repetidamente. O enunciado do Tech Challenge exige que o usuário seja
notificado em caso de erro, por e-mail ou outro meio.

A discussão aconteceu na
[RFC-0001](../rfc/0001-notificar-o-cliente-pelo-resend.md). As alternativas avaliadas:

- **Amazon SES.** Ficaria dentro da AWS, sem mais um fornecedor, mas o projeto roda na AWS
  Academy, e o SES não está disponível nesse ambiente.
- **Outro provedor de e-mail transacional por API**, como SendGrid ou Mailgun. Equivalente
  ao Resend, com as mesmas dependências: serviço externo, chave de API e domínio
  verificado. Não traz ganho que justifique a troca. O Resend foi preferido pela API e pela
  documentação mais simples.
- **Não notificar.** Sem custo nem dependência, mas não atende o enunciado.

## Decisão

Vamos usar o Resend para enviar, a partir do `ms-fiapx-video-api`, um e-mail ao dono do
vídeo quando o processamento termina.

- O e-mail é enviado em dois casos, e em nenhum outro: quando o processamento termina com
  sucesso e quando termina com erro. Qualquer caminho que leve o vídeo a erro gera o e-mail
  de erro.
- O e-mail de concluído traz o link do S3 para baixar o resultado. O link expira.
- O e-mail de erro informa qual vídeo falhou com uma mensagem genérica, sem o detalhe
  técnico da falha, que fica só em log.
- O endereço do cliente vem do token JWT do Cognito. Ele é lido quando o vídeo é criado e
  guardado junto com o vídeo, porque o envio acontece fora de qualquer requisição do
  cliente.
- Quando o envio falha, ele é tentado de novo um número limitado de vezes. Esgotadas as
  tentativas, a falha é registrada em log com o identificador do vídeo e o motivo.
- Uma falha no envio não altera o status do vídeo.
- O remetente usa um domínio próprio verificado no Resend, e a chave de API é um segredo
  injetado por variável de ambiente.

O número de tentativas, o intervalo entre elas, o prazo de expiração do link e a forma de
renová-lo, e o domínio de envio ficam para a implementação.

## Consequências

- (+) O requisito do enunciado de avisar o usuário em caso de erro passa a ser atendido.
- (+) O cliente também é avisado quando o vídeo fica pronto, já com o link de download.
- (+) O envio funciona na AWS Academy, porque depende só de uma chave de API, e não de um
  serviço da AWS.
- (+) Um problema no Resend não quebra o processamento, porque o status do vídeo não
  depende do envio.
- (-) O projeto passa a depender de um serviço externo fora da AWS; se ele estiver fora do
  ar além das tentativas, o aviso se perde.
- (-) A chave de API é mais um segredo a guardar em cada ambiente.
- (-) Sem um domínio verificado, o Resend só entrega para o e-mail da própria conta, o que
  limita a demonstração até o domínio ser definido.
- (-) O link do S3 expira, e o cliente que abrir o e-mail tarde precisa de outro caminho
  para baixar o resultado.
- (-) O vídeo passa a guardar o e-mail do cliente, um dado pessoal, e um e-mail trocado no
  Cognito depois da criação do vídeo não é refletido no aviso.
