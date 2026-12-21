# PRD: Estrutura de RFCs e ADRs, com a decisão de notificar o cliente pelo Resend

Branch: `docs/rfc-adr-structure`

## Overview

O `ms-fiapx-video-api` ainda é só um esqueleto, e não existe neste repositório um lugar
para registrar decisões de arquitetura com data, status e alternativas descartadas.

Esta entrega cria a estrutura de RFCs e ADRs neste repositório, copiando a que o time já
usa no `techchallenge-ofisy` (`docs/rfc` e `docs/adr`, com READMEs, templates, convenção
de nomes e ciclo de status), mas com um processo de revisão mais leve, adequado a um
trabalho acadêmico.

Junto com a estrutura entram os dois primeiros documentos:

- **RFC-0001**: notificar o cliente por e-mail pelo Resend quando o processamento do vídeo
  termina com sucesso ou com erro. Nasce aprovada, com o debate e as alternativas
  registrados.
- **ADR-0001**: usar o Resend para notificar o cliente, gerado pela RFC-0001.

Como no `techchallenge-ofisy`, cada RFC ganha uma Discussion no GitHub, na categoria
**RFC**, com o texto completo da proposta e um link para o documento versionado. Esta
entrega liga as Discussions no repositório, cria a categoria e abre a Discussion da
RFC-0001.

Fora as Discussions, esta entrega é só documentação. O código que envia o e-mail fica para
uma entrega posterior, que vai seguir o ADR-0001.

## Goals

1. Ter `docs/adr` e `docs/rfc` neste repositório, cada um com `README.md` e `template.md`,
   na mesma estrutura do `techchallenge-ofisy`.
2. Ter o processo de revisão ajustado ao trabalho acadêmico: sem prazo de 72 horas e sem
   quórum de duas aprovações, só os quatro integrantes registrados como de acordo.
3. Ter a decisão de notificação pelo Resend registrada em uma RFC aprovada e em um ADR
   aceito, ligados entre si e listados nos índices.
4. Deixar a decisão do Resend detalhada o bastante para que quem for implementar o envio
   não precise perguntar quais eventos notificar, o que cada e-mail diz, de onde vem o
   endereço do cliente e o que fazer quando o envio falha.
5. Ter as Discussions ligadas, com a categoria **RFC** e a Discussion da RFC-0001 aberta,
   ligada ao índice e fechada como encerrada.

## User stories

1. Como integrante do time, quero um lugar único e versionado para as decisões de
   arquitetura, para entender meses depois por que algo foi feito de certa maneira e o que
   foi descartado.
2. Como integrante do time, quero um template de RFC e de ADR pronto para copiar, para
   registrar uma nova decisão sem reinventar o formato.
3. Como avaliador da FIAP, quero ler as decisões com contexto, alternativas e
   consequências, para avaliar a maturidade arquitetural do projeto.
4. Como desenvolvedor que vai implementar a notificação, quero um ADR que diga quais
   eventos geram e-mail, o que cada um contém e como tratar falhas de envio, para
   implementar sem adivinhar.
5. Como cliente da FIAP X, quero receber um e-mail quando meu vídeo terminar de processar,
   com o link para baixar o resultado ou o aviso de que deu erro, para não precisar
   consultar o status manualmente.

## Functional requirements

### Estrutura

1. O repositório deve ter os diretórios `docs/adr` e `docs/rfc`.
2. `docs/adr/template.md` deve seguir o formato Nygard do `techchallenge-ofisy`: título
   `NNNN. Título`, linha `Data: AAAA-MM-DD` e as seções **Status**, **Contexto**,
   **Decisão** e **Consequências**, com consequências prefixadas por `(+)` e `(-)`.
3. `docs/rfc/template.md` deve seguir o formato do `techchallenge-ofisy`: título
   `RFC-NNNN. Título`, linhas `Data: DD/MM/AAAA` e `Autor:` e as seções **Status**,
   **Resumo**, **Problema**, **Proposta Técnica**, **Impacto esperado**, **Alternativas
   consideradas**, **Pontos em aberto** e **Decisão registrada**.
4. `docs/adr/README.md` deve conter: para que serve um ADR, a diferença para a RFC, o
   índice, o formato, a convenção de nomes (`NNNN-titulo-em-kebab-case.md`, números nunca
   reaproveitados), o ciclo de status (`Proposto`, `Aceito`, `Substituído por ADR-XXXX`,
   `Descontinuado`), a regra de que um ADR aceito não é reescrito, quando escrever um ADR e
   como criar um.
5. `docs/rfc/README.md` deve conter: para que serve uma RFC, a tabela "RFC ou ADR?", o
   índice, o formato, a convenção de nomes (numeração independente da dos ADRs), o ciclo de
   status, o processo de revisão, quando escrever uma RFC e como criar uma.
6. Os textos que citam o contexto do Ofisy (quatro repositórios, Fase 3, oficina, API
   Gateway com authorizer de Lambda, avaliação da Fase 3) devem ser trocados pelo contexto
   da FIAP X.
7. Como não haverá um ADR sobre a adoção dos próprios ADRs, o `docs/adr/README.md` não
   deve apontar para um ADR de adoção, como o do `techchallenge-ofisy` faz.

### Processo de revisão

8. O processo de revisão da RFC não deve exigir prazo mínimo de comentários nem número
   mínimo de aprovações.
9. Uma RFC deve passar a `Encerrada - Aprovada` quando os quatro integrantes do time
   estiverem de acordo, e os quatro devem ser listados em **Aprovada por** na seção
   **Decisão registrada**.
10. O ciclo de status da RFC deve continuar o mesmo do `techchallenge-ofisy` (`Rascunho`,
    `Aberta para comentários`, `Revisada`, `Encerrada - Aprovada`,
    `Encerrada - Rejeitada`, `Cancelada`), já que a revisão continua acontecendo no Pull
    Request.

### RFC-0001

11. Deve existir `docs/rfc/0001-notificar-o-cliente-pelo-resend.md`, com autor
    `@rogerbertan`, data `20/12/2026` e status `Encerrada - Aprovada`.
12. A RFC-0001 deve propor que o `ms-fiapx-video-api` envie um e-mail ao dono do vídeo
    pelo Resend em dois casos: quando o processamento do vídeo termina com sucesso
    (concluído) e quando termina com erro.
13. A RFC-0001 deve definir que qualquer caminho que leve o vídeo a erro gera o e-mail de
    erro, sem amarrar a proposta a nomes de status, filas ou componentes que ainda não
    existem neste repositório.
14. A RFC-0001 deve definir que o e-mail de concluído traz o link do S3 para baixar o
    resultado do processamento.
15. A RFC-0001 deve registrar que esse link expira e deixar o prazo e a forma de obter um
    link novo como pontos em aberto para a implementação.
16. A RFC-0001 deve definir que o e-mail de erro informa qual vídeo falhou com uma
    mensagem genérica, sem expor ao cliente o detalhe técnico do erro (`errorMessage`)
    vindo do processador.
17. A RFC-0001 deve definir que o endereço de e-mail do cliente vem do token JWT emitido
    pelo Cognito.
18. A RFC-0001 deve registrar que, como o e-mail é enviado ao consumir uma fila, fora de
    qualquer requisição do cliente, o endereço precisa ser lido do token quando o vídeo é
    criado e guardado junto com o vídeo.
19. A RFC-0001 deve definir que, quando o envio pelo Resend falha, o sistema tenta de novo
    um número limitado de vezes e, esgotadas as tentativas, desiste e registra a falha em
    log, com o identificador do vídeo e o motivo. O número de tentativas e o intervalo
    entre elas ficam para a implementação.
20. A RFC-0001 deve definir que uma falha no envio do e-mail não altera o status do vídeo:
    um vídeo concluído continua concluído mesmo que o aviso não chegue.
21. A seção **Alternativas consideradas** da RFC-0001 deve trazer no mínimo: Amazon SES,
    outro provedor de e-mail transacional por API, e não notificar ninguém (o cliente
    consulta o status do vídeo pela API).
22. A seção **Impacto esperado** da RFC-0001 deve listar riscos e custos concretos, sem
    aceitar "nenhum", incluindo a dependência de um serviço externo fora da AWS, a chave de
    API a guardar como segredo e a exigência de um domínio próprio verificado para enviar a
    qualquer destinatário.
23. A RFC-0001 deve tratar o domínio de envio de forma genérica, sem fixar um nome, já que
    ele ainda não foi escolhido.
24. A seção **Decisão registrada** da RFC-0001 deve trazer resultado
    `Encerrada - Aprovada`, a data, os quatro integrantes em **Aprovada por**
    (`@rogerbertan`, `@binhajus`, `@kalelfleith`, `@Tetheugas`) e o link para o ADR-0001.

### ADR-0001

25. Deve existir `docs/adr/0001-usar-o-resend-para-notificar-o-cliente.md`, com status
    `Aceito` e data `2026-12-20`.
26. O ADR-0001 deve registrar a mesma decisão da RFC-0001: eventos concluído e erro,
    conteúdo de cada e-mail, origem do endereço no token do Cognito, novas tentativas
    limitadas em caso de falha e status do vídeo independente do envio.
27. O contexto do ADR-0001 deve resumir as alternativas descartadas e apontar a RFC-0001
    como origem da discussão.

### Índices e ligações

28. O índice de `docs/adr/README.md` deve listar o ADR-0001 com título, status e data.
29. O índice de `docs/rfc/README.md` deve listar a RFC-0001 com título, status, data, o
    ADR gerado e o link da Discussion, na coluna **Discussão**.
30. O `README.md` da raiz deve ganhar uma seção que aponte para `docs/adr` e `docs/rfc`.

### GitHub Discussions

31. O repositório `15SOAT-FIAP/ms-fiapx-video-api` deve ter as Discussions ligadas.
32. Deve existir uma categoria de Discussion chamada **RFC**.
33. Deve existir uma Discussion na categoria **RFC**, com o título
    `RFC-0001. Notificar o cliente pelo Resend`, cujo corpo começa com um link para o
    arquivo da RFC fixado em um commit e traz em seguida o texto completo da RFC, com os
    links relativos trocados por links absolutos fixados no mesmo commit.
34. A Discussion da RFC-0001 deve estar fechada, já que a RFC nasce encerrada.
35. A seção "Como criar uma RFC" e o processo de revisão de `docs/rfc/README.md` devem
    incluir o passo de abrir a Discussion na categoria **RFC**, registrar o link no índice e
    fechar a Discussion quando a RFC for encerrada.

## Acceptance criteria

1. Dado o repositório na branch `docs/rfc-adr-structure`, quando se lista `docs/`, então
   aparecem `adr/` e `rfc/`, cada um com `README.md` e `template.md`. (FR 1)
2. Dado `docs/adr/template.md`, quando comparado ao template do `techchallenge-ofisy`,
   então tem as mesmas seções, a mesma linha de data e a mesma convenção `(+)`/`(-)`.
   (FR 2)
3. Dado `docs/rfc/template.md`, quando comparado ao template do `techchallenge-ofisy`,
   então tem as mesmas seções, incluindo **Autor** e **Decisão registrada**. (FR 3)
4. Dado `docs/adr/README.md`, quando lido, então explica convenção de nomes, ciclo de
   status, imutabilidade do ADR aceito, quando escrever e como criar. (FR 4)
5. Dado `docs/rfc/README.md`, quando lido, então explica a diferença entre RFC e ADR,
   convenção de nomes, ciclo de status, processo de revisão, quando escrever e como criar.
   (FR 5)
6. Dados os READMEs e templates, quando se busca por "Ofisy", "oficina", "Fase 3" ou
   "Lambda", então nenhuma ocorrência fala do projeto antigo. (FR 6)
7. Dado `docs/adr/README.md`, quando lido, então não há link para um ADR de adoção dos
   ADRs. (FR 7)
8. Dado o processo de revisão em `docs/rfc/README.md`, quando lido, então não menciona
   prazo de 72 horas nem exige duas aprovações. (FR 8)
9. Dado o processo de revisão em `docs/rfc/README.md`, quando lido, então diz que a RFC é
   aprovada quando os quatro integrantes concordam e que eles são listados em
   **Aprovada por**. (FR 9)
10. Dado o ciclo de status em `docs/rfc/README.md`, quando lido, então tem os mesmos seis
    status do `techchallenge-ofisy`. (FR 10)
11. Dado `docs/rfc/0001-notificar-o-cliente-pelo-resend.md`, quando aberto, então tem
    autor `@rogerbertan`, data `20/12/2026` e status `Encerrada - Aprovada`. (FR 11)
12. Dada a proposta da RFC-0001, quando lida, então diz que o e-mail é enviado quando o
    processamento termina com sucesso ou com erro, e em nenhum outro momento. (FR 12)
13. Dada a RFC-0001, quando lida, então diz que qualquer caminho até o erro notifica e não
    cita nomes de status, filas ou componentes que não existem neste repositório. (FR 13)
14. Dada a proposta da RFC-0001, quando lida, então diz que o e-mail de concluído traz o
    link do S3 para baixar o resultado. (FR 14)
15. Dada a RFC-0001, quando lida, então diz que o link expira e lista o prazo e a forma de
    renovar o link nos pontos em aberto. (FR 15)
16. Dada a proposta da RFC-0001, quando lida, então diz que o e-mail de erro usa uma
    mensagem genérica e não mostra o `errorMessage` do processador. (FR 16)
17. Dada a proposta da RFC-0001, quando lida, então diz que o endereço do cliente vem do
    token JWT do Cognito. (FR 17)
18. Dada a proposta da RFC-0001, quando lida, então diz que o endereço é lido do token na
    criação do vídeo e guardado junto com ele. (FR 18)
19. Dada a proposta da RFC-0001, quando lida, então diz que uma falha de envio gera novas
    tentativas limitadas e, ao final, um registro em log com o identificador do vídeo e o
    motivo, e deixa o número de tentativas e o intervalo para a implementação. (FR 19)
20. Dada a proposta da RFC-0001, quando lida, então diz que o status do vídeo não muda
    por causa de uma falha no envio do e-mail. (FR 20)
21. Dadas as alternativas da RFC-0001, quando lidas, então aparecem SES, outro provedor
    por API e não notificar, cada uma com o motivo de ter sido descartada. (FR 21)
22. Dado o impacto esperado da RFC-0001, quando lido, então a parte de riscos e custos
    cita a dependência externa, a chave de API e o domínio verificado. (FR 22)
23. Dada a RFC-0001, quando lida, então nenhum nome de domínio de envio específico
    aparece. (FR 23)
24. Dada a decisão registrada da RFC-0001, quando lida, então lista `@rogerbertan`,
    `@binhajus`, `@kalelfleith` e `@Tetheugas` e tem um link que abre o ADR-0001. (FR 24)
25. Dado `docs/adr/0001-usar-o-resend-para-notificar-o-cliente.md`, quando aberto,
    então tem status `Aceito` e data `2026-12-20`. (FR 25)
26. Dada a decisão do ADR-0001, quando comparada à proposta da RFC-0001, então os eventos,
    o conteúdo dos e-mails, a origem do endereço, a política de novas tentativas e a
    independência do status são os mesmos. (FR 26)
27. Dado o contexto do ADR-0001, quando lido, então resume as alternativas e tem um link
    que abre a RFC-0001. (FR 27)
28. Dado o índice de `docs/adr/README.md`, quando lido, então lista o ADR-0001 com link
    que funciona. (FR 28)
29. Dado o índice de `docs/rfc/README.md`, quando lido, então lista a RFC-0001 com o link
    do ADR-0001 e um link na coluna **Discussão** que abre a Discussion. (FR 29)
30. Dado o `README.md` da raiz, quando lido, então tem uma seção com links para
    `docs/adr` e `docs/rfc`. (FR 30)
31. Dado o repositório no GitHub, quando se consulta `hasDiscussionsEnabled`, então o
    valor é `true`. (FR 31)
32. Dadas as categorias de Discussion do repositório, quando listadas, então aparece
    **RFC**. (FR 32)
33. Dada a Discussion da RFC-0001, quando aberta, então está na categoria **RFC**, tem o
    título da RFC, começa com o link do documento fixado em um commit e todos os links do
    corpo abrem o arquivo certo. (FR 33)
34. Dada a Discussion da RFC-0001, quando consultada, então aparece como fechada. (FR 34)
35. Dado `docs/rfc/README.md`, quando lido, então o processo e o passo a passo citam abrir,
    registrar no índice e fechar a Discussion. (FR 35)

## Non-goals

- Implementar o envio de e-mail: nenhuma dependência do Resend, nenhum cliente HTTP,
  nenhuma configuração ou variável de ambiente nova nesta entrega.
- Fixar o número de tentativas de reenvio, o intervalo entre elas ou o tempo de expiração
  do link do S3. Isso fica para a implementação.
- Escolher o domínio de envio.
- Notificar o cliente em outros momentos, como no upload ou durante o processamento.
- Outros canais além de e-mail, como SMS, push ou webhook.
- Escrever um ADR sobre a adoção dos próprios ADRs, ou ADRs retroativos para outras
  decisões (Clean Architecture, Cognito, SQS, S3 com presigned URL, Datadog).
- Criar a mesma estrutura nos outros repositórios da FIAP X.
- Definir o layout visual do e-mail.

## Technical considerations

- A estrutura copia a do `techchallenge-ofisy` em
  `/Users/rogerbertan/dev/fiap/techchallenge-ofisy/docs/adr` e `docs/rfc`. A RFC-0001
  daquele projeto serve de exemplo de tom e profundidade.
- Os documentos ficam em português, como no projeto de referência.
- Datas seguem o formato de cada template: `AAAA-MM-DD` nos ADRs e `DD/MM/AAAA` nas RFCs.
- O projeto FIAP X começa neste repositório. Nomes de status do vídeo, filas e rotas
  ainda não existem aqui, então a RFC e o ADR não devem fixá-los.
- Segundo a documentação do Resend, o remetente de testes `onboarding@resend.dev` só
  entrega para o e-mail da própria conta do Resend. Para enviar a qualquer cliente é
  preciso verificar um domínio com acesso ao DNS. Isso precisa aparecer nos riscos da
  RFC-0001.
- O Pull Request deve usar o template do repositório, com o título em português.
- A Discussion segue o modelo da #209 do `techchallenge-ofisy`: categoria **RFC**, título
  igual ao da RFC, primeira linha `> Documento versionado: [<arquivo>](<link fixado no commit>)`
  e depois o texto completo.
- A API do GitHub não cria categorias de Discussion: a categoria **RFC** tem que ser criada
  à mão em Settings > Discussions. Ligar as Discussions, abrir e fechar a Discussion podem
  ser feitos pelo `gh`.
- Para o link fixado existir, o commit com a RFC precisa estar no GitHub antes de abrir a
  Discussion. Como o repositório faz merge com commit de merge, o commit da branch continua
  válido depois do merge, e o link da Discussion entra no índice em um commit seguinte do
  mesmo Pull Request.

## Success metrics

- Os dois documentos, os dois READMEs e os dois templates entram na `main` pelo Pull
  Request da branch `docs/rfc-adr-structure`.
- A Discussion da RFC-0001 existe, fechada, na categoria **RFC**, e o índice aponta para
  ela.
- Todos os links entre RFC, ADR, índices e `README.md` abrem o arquivo certo.
- A entrega que implementar o envio pelo Resend consegue ser escrita só a partir do
  ADR-0001, sem perguntas sobre quais eventos notificar, o que cada e-mail contém, de onde
  vem o endereço ou como tratar falhas.

## Open questions

1. Se o cliente trocar o e-mail no Cognito depois de criar o vídeo, o aviso vai para o
   endereço antigo, que foi guardado na criação. Isso é aceitável, ou a RFC deve registrar
   essa limitação como risco?
