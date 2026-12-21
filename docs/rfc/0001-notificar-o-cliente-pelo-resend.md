# RFC-0001. Notificar o cliente pelo Resend

Data: 20/12/2026
Autor: @rogerbertan

## Status

`Encerrada - Aprovada`

## Resumo

Enviar um e-mail ao dono do vídeo, pelo Resend, quando o processamento do vídeo termina com
sucesso ou com erro. O e-mail de sucesso traz o link do S3 para baixar o resultado; o de
erro avisa, com uma mensagem genérica, que o vídeo não pôde ser processado.

## Problema

O processamento de um vídeo na FIAP X não termina dentro da requisição que o envia: o
cliente manda o vídeo e o resultado fica pronto depois, em segundo plano. Um vídeo grande
pode levar minutos.

Sem um aviso, o cliente não sabe quando o processamento terminou. Para descobrir se o
resultado está pronto, ou se algo deu errado, ele precisa consultar o status do vídeo pela
API repetidamente.

O caso de erro é o mais grave. O enunciado do Tech Challenge exige que o usuário seja
notificado em caso de erro, por e-mail ou outro meio. Um vídeo corrompido ou em formato
inválido falha sem que o cliente fique sabendo, e ele pode esperar por um resultado que
nunca vai chegar.

A questão é qual serviço usar para enviar esse aviso, em quais momentos notificar e o que
fazer quando o envio falha.

## Proposta Técnica

O `ms-fiapx-video-api` envia um e-mail ao dono do vídeo, pelo Resend, sempre que o
processamento do vídeo termina.

**Eventos.** O e-mail é enviado em dois casos, e em nenhum outro:

- o processamento termina com sucesso, e o vídeo fica concluído;
- o processamento termina com erro.

O upload e o andamento do processamento não geram e-mail. Qualquer caminho que leve o
vídeo a erro gera o e-mail de erro, seja uma falha ao processar o arquivo, seja o
esgotamento das tentativas de processamento.

**E-mail de concluído.** Informa qual vídeo ficou pronto e traz o link do S3 para baixar o
resultado do processamento. O link expira; o prazo e a forma de obter um link novo ficam em
aberto para a implementação.

**E-mail de erro.** Informa qual vídeo não pôde ser processado, com uma mensagem genérica.
O detalhe técnico da falha não é mostrado ao cliente: ele fica registrado em log, para
diagnóstico do time.

**Endereço do cliente.** O endereço de e-mail vem do token JWT emitido pelo Cognito. Como o
e-mail é enviado quando o processamento termina, fora de qualquer requisição do cliente,
não há token disponível nesse momento. Por isso o endereço é lido do token quando o vídeo é
criado e guardado junto com o vídeo.

**Falha de envio.** Quando a chamada ao Resend falha, o envio é tentado de novo um número
limitado de vezes. Esgotadas as tentativas, o sistema desiste e registra a falha em log,
com o identificador do vídeo e o motivo. O número de tentativas e o intervalo entre elas
ficam para a implementação.

**Status independente do envio.** Uma falha no envio do e-mail não altera o status do
vídeo. Um vídeo concluído continua concluído mesmo que o aviso não chegue, e o cliente
ainda o encontra ao consultar a API.

**Remetente e credencial.** O envio usa um domínio próprio verificado no Resend, ainda a
definir. A chave de API do Resend é tratada como segredo: fica fora do repositório e entra
na aplicação por variável de ambiente, como as demais credenciais do projeto.

## Impacto esperado

**Benefícios.**

- O requisito do enunciado de avisar o usuário em caso de erro passa a ser atendido, para
  qualquer caminho que leve o vídeo a erro.
- O cliente também é avisado quando o vídeo fica pronto, já com o link de download, sem
  precisar consultar a API repetidamente.
- O envio é uma chamada HTTP autenticada por uma chave de API, que funciona fora da AWS
  Academy, onde o serviço de e-mail da AWS não está disponível.
- Como o status do vídeo não depende do envio, um problema no Resend não quebra o fluxo de
  processamento.

**Riscos e custos.**

- O projeto passa a depender de um serviço externo fora da AWS. Se o Resend estiver fora do
  ar além das tentativas previstas, o aviso se perde, e só o log registra o fato.
- A chave de API do Resend é mais um segredo a guardar e injetar em cada ambiente.
- Para enviar a qualquer destinatário é preciso um domínio próprio verificado, com acesso
  ao DNS. Sem ele, o remetente de testes do Resend (`onboarding@resend.dev`) só entrega
  para o e-mail da própria conta do Resend, o que limita a demonstração.
- O link do S3 no e-mail expira. Um cliente que abrir o e-mail tarde demais vai precisar de
  outro caminho para baixar o resultado.
- O endereço é guardado na criação do vídeo. Se o cliente trocar o e-mail no Cognito
  depois disso, o aviso daquele vídeo vai para o endereço antigo.
- O vídeo passa a guardar o e-mail do cliente, um dado pessoal que antes ficava só no
  Cognito.

## Alternativas consideradas

- **Amazon SES.** Seria a escolha natural, por ficar dentro da AWS e não trazer mais um
  fornecedor. Não foi usado porque o projeto roda na AWS Academy, e o SES não está
  disponível nesse ambiente.
- **Outro provedor de e-mail transacional por API**, como SendGrid ou Mailgun. Resolveria o
  problema do mesmo jeito que o Resend, com as mesmas dependências: serviço externo, chave
  de API e domínio verificado. Não há ganho que justifique a troca; o Resend foi preferido
  pela API e pela documentação mais simples.
- **Não notificar**, deixando o cliente consultar o status do vídeo pela API. Não tem custo
  nem dependência nova, mas não atende o enunciado, que exige avisar o usuário em caso de
  erro.

## Pontos em aberto

- Quantas novas tentativas o envio faz e com qual intervalo? Fica para a implementação.
- Qual o prazo de expiração do link do S3 no e-mail de concluído, e como o cliente obtém um
  link novo depois que ele expira? Fica para a implementação.
- Qual domínio será verificado no Resend? Ainda a definir.

## Decisão registrada

- **Resultado**: `Encerrada - Aprovada`
- **Data**: 20/12/2026
- **Aprovada por**: @rogerbertan, @binhajus, @kalelfleith, @Tetheugas
- **ADR gerado**:
  [ADR-0001](../adr/0001-usar-o-resend-para-notificar-o-cliente.md)

O time concordou em notificar o cliente nos dois desfechos do processamento, sucesso e
erro, usando o Resend. O número de tentativas, o intervalo entre elas, a expiração do link
e o domínio de envio ficam para a implementação.
