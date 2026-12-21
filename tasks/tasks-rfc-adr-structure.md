## Relevant Files

- `docs/adr/template.md` - modelo de ADR no formato Nygard (novo).
- `docs/adr/README.md` - processo, convenções e índice dos ADRs (novo).
- `docs/adr/0001-usar-o-resend-para-notificar-o-cliente.md` - ADR da decisão do Resend (novo).
- `docs/rfc/template.md` - modelo de RFC (novo).
- `docs/rfc/README.md` - processo de revisão, convenções e índice das RFCs (novo).
- `docs/rfc/0001-notificar-o-cliente-pelo-resend.md` - RFC da notificação pelo Resend (novo).
- `README.md` - ganha a seção que aponta para `docs/adr` e `docs/rfc`.
- `/Users/rogerbertan/dev/fiap/techchallenge-ofisy/docs/adr/` - referência de estrutura, template e README dos ADRs.
- `/Users/rogerbertan/dev/fiap/techchallenge-ofisy/docs/rfc/` - referência de estrutura, template, README e da RFC-0001 como exemplo de tom e profundidade.
- `tasks/prd-rfc-adr-structure.md` - requisitos (FR) e critérios de aceite (AC) desta lista.
- `15SOAT-FIAP/techchallenge-ofisy#209` - modelo de corpo da Discussion de RFC.

## Tasks

- [x] 0.0 Criar a branch `docs/rfc-adr-structure` (já criada)
- [ ] 1.0 Criar a estrutura de ADRs em `docs/adr`
  - [ ] 1.1 Copiar `template.md` dos ADRs do `techchallenge-ofisy` para `docs/adr/template.md`, sem mudar seções, linha de data nem a convenção `(+)`/`(-)` (FR 2, AC 2)
  - [ ] 1.2 Copiar `README.md` dos ADRs do `techchallenge-ofisy` para `docs/adr/README.md` (FR 4, AC 4)
  - [ ] 1.3 Remover do `docs/adr/README.md` a frase que aponta para o ADR de adoção dos ADRs (FR 7, AC 7)
  - [ ] 1.4 Trocar no `docs/adr/README.md` as citações ao Ofisy (repositórios, Fase 3, oficina) pelo contexto da FIAP X, ajustando o passo "Como criar um ADR" ao template de PR deste repositório (FR 6, AC 6)
  - [ ] 1.5 Esvaziar a tabela do índice, mantendo só o cabeçalho, para receber o ADR-0001 na tarefa 4.0
- [ ] 2.0 Criar a estrutura de RFCs em `docs/rfc`
  - [ ] 2.1 Copiar `template.md` das RFCs do `techchallenge-ofisy` para `docs/rfc/template.md`, mantendo **Autor** e **Decisão registrada** (FR 3, AC 3)
  - [ ] 2.2 Copiar `README.md` das RFCs do `techchallenge-ofisy` para `docs/rfc/README.md` (FR 5, AC 5)
  - [ ] 2.3 Reescrever a seção "Processo de revisão": tirar o prazo de 72 horas e o mínimo de duas aprovações, e dizer que a RFC é aprovada quando os quatro integrantes concordam, listados em **Aprovada por** (FR 8, FR 9, AC 8, AC 9)
  - [ ] 2.4 Manter os seis status do ciclo de vida sem alteração (FR 10, AC 10)
  - [ ] 2.5 Trocar as citações ao Ofisy pelo contexto da FIAP X e esvaziar a tabela do índice, mantendo só o cabeçalho (FR 6, AC 6)
  - [ ] 2.6 Manter a coluna **Discussão** no índice, que vai receber o link da Discussion na tarefa 5.0 (FR 29)
  - [ ] 2.7 Incluir no processo de revisão e em "Como criar uma RFC" os passos de abrir a Discussion na categoria **RFC**, registrar o link no índice e fechar a Discussion quando a RFC for encerrada (FR 35, AC 35)
- [ ] 3.0 Escrever a RFC-0001 em `docs/rfc/0001-notificar-o-cliente-pelo-resend.md`, a partir de `docs/rfc/template.md`
  - [ ] 3.1 Preencher o cabeçalho: título `RFC-0001. Notificar o cliente pelo Resend`, `Data: 20/12/2026`, `Autor: @rogerbertan`, status `Encerrada - Aprovada` (FR 11, AC 11)
  - [ ] 3.2 Escrever **Resumo** e **Problema**: o processamento é assíncrono e o cliente não fica sabendo quando o vídeo termina ou falha, e o enunciado pede que o usuário seja avisado em caso de erro
  - [ ] 3.3 Na **Proposta Técnica**, definir os eventos: e-mail só quando o processamento termina com sucesso ou com erro (FR 12, AC 12)
  - [ ] 3.4 Dizer que qualquer caminho até o erro notifica, sem citar nomes de status, filas ou componentes que não existem neste repositório (FR 13, AC 13)
  - [ ] 3.5 Descrever o e-mail de concluído: traz o link do S3 para baixar o resultado; o link expira, e o prazo e a renovação ficam em **Pontos em aberto** (FR 14, FR 15, AC 14, AC 15)
  - [ ] 3.6 Descrever o e-mail de erro: diz qual vídeo falhou, com mensagem genérica, sem o `errorMessage` do processador (FR 16, AC 16)
  - [ ] 3.7 Descrever a origem do endereço: lido do token JWT do Cognito na criação do vídeo e guardado junto com ele, porque o envio acontece fora de uma requisição do cliente (FR 17, FR 18, AC 17, AC 18)
  - [ ] 3.8 Descrever a falha de envio: novas tentativas limitadas e, ao final, log com o identificador do vídeo e o motivo; número de tentativas e intervalo ficam para a implementação (FR 19, AC 19)
  - [ ] 3.9 Deixar explícito que a falha no envio não altera o status do vídeo (FR 20, AC 20)
  - [ ] 3.10 Escrever **Impacto esperado**, com benefícios e com riscos e custos: dependência de serviço externo fora da AWS, chave de API como segredo, domínio próprio verificado (o remetente de testes só entrega ao e-mail da conta), e-mail antigo se o cliente trocar o endereço no Cognito depois de criar o vídeo (FR 22, AC 22)
  - [ ] 3.11 Escrever **Alternativas consideradas**: Amazon SES, outro provedor de e-mail transacional por API e não notificar, cada uma com o motivo do descarte (FR 21, AC 21)
  - [ ] 3.12 Escrever **Pontos em aberto** com as questões deixadas para a implementação (tentativas, intervalo, expiração do link, domínio)
  - [ ] 3.13 Preencher **Decisão registrada**: `Encerrada - Aprovada`, `20/12/2026`, aprovada por `@rogerbertan`, `@binhajus`, `@kalelfleith`, `@Tetheugas`, ADR gerado com link para `../adr/0001-usar-o-resend-para-notificar-o-cliente.md` (FR 24, AC 24)
  - [ ] 3.14 Conferir que nenhum nome de domínio de envio específico aparece no texto (FR 23, AC 23)
- [ ] 4.0 Escrever o ADR-0001 e ligar os documentos
  - [ ] 4.1 Criar `docs/adr/0001-usar-o-resend-para-notificar-o-cliente.md` a partir de `docs/adr/template.md`, com `Data: 2026-12-20` e status `Aceito` (FR 25, AC 25)
  - [ ] 4.2 Escrever o **Contexto** com o resumo das alternativas descartadas e o link para `../rfc/0001-notificar-o-cliente-pelo-resend.md` (FR 27, AC 27)
  - [ ] 4.3 Escrever a **Decisão** com os mesmos pontos da RFC: eventos, conteúdo dos e-mails, origem do endereço, novas tentativas e status independente do envio (FR 26, AC 26)
  - [ ] 4.4 Escrever as **Consequências** com itens `(+)` e `(-)`, coerentes com o impacto esperado da RFC
  - [ ] 4.5 Adicionar o ADR-0001 ao índice de `docs/adr/README.md`, com título, status e data (FR 28, AC 28)
  - [ ] 4.6 Adicionar a RFC-0001 ao índice de `docs/rfc/README.md`, com título, status, data e link do ADR-0001, deixando a coluna **Discussão** para a tarefa 5.0 (FR 29)
  - [ ] 4.7 Adicionar ao `README.md` da raiz uma seção com links para `docs/adr` e `docs/rfc` (FR 30, AC 30)
- [ ] 5.0 Criar as Discussions e a da RFC-0001
  - [x] 5.1 Ligar as Discussions com `gh repo edit 15SOAT-FIAP/ms-fiapx-video-api --enable-discussions` (FR 31, AC 31)
  - [ ] 5.2 Criar a categoria **RFC** à mão em Settings > Discussions do repositório, já que a API do GitHub não cria categorias (FR 32, AC 32)
  - [ ] 5.3 Commitar as tarefas 1.0 a 4.0 e fazer push da branch, para que o commit da RFC exista no GitHub
  - [ ] 5.4 Montar o corpo da Discussion: primeira linha `> Documento versionado: [docs/rfc/0001-notificar-o-cliente-pelo-resend.md](<link fixado no SHA do commit>)`, depois o texto completo da RFC com os links relativos trocados por links absolutos no mesmo SHA, no modelo da Discussion #209 do `techchallenge-ofisy` (FR 33)
  - [ ] 5.5 Criar a Discussion na categoria **RFC** com o título `RFC-0001. Notificar o cliente pelo Resend`, pela mutation `createDiscussion` do `gh api graphql` (FR 33, AC 33)
  - [ ] 5.6 Fechar a Discussion, já que a RFC nasce encerrada (mutation `closeDiscussion`) (FR 34, AC 34)
  - [ ] 5.7 Colocar o link da Discussion na coluna **Discussão** do índice de `docs/rfc/README.md`, em um novo commit da mesma branch (FR 29, AC 29)
- [ ] 6.0 Revisar a entrega
  - [ ] 6.1 Confirmar que `docs/adr` e `docs/rfc` têm `README.md` e `template.md` (FR 1, AC 1)
  - [ ] 6.2 Buscar `Ofisy`, `oficina`, `Fase 3` e `Lambda` em `docs/` e corrigir qualquer ocorrência que fale do projeto antigo (FR 6, AC 6)
  - [ ] 6.3 Abrir cada link relativo dos READMEs, da RFC, do ADR e do `README.md` da raiz e confirmar que aponta para um arquivo que existe
  - [ ] 6.4 Abrir cada link do corpo da Discussion e confirmar que aponta para o arquivo certo (AC 33)
  - [ ] 6.5 Ler a RFC-0001 e o ADR-0001 lado a lado e confirmar que a decisão é a mesma nos dois (AC 26)
  - [ ] 6.6 Percorrer os AC 1 a 35 do PRD e marcar cada um como atendido

## Open Questions

- Nenhum teste automatizado cobre esta entrega, porque ela é só documentação e configuração do GitHub; a verificação dos critérios de aceite é a revisão manual da tarefa 6.0.
- A categoria **RFC** depende de alguém com permissão de administração no repositório criá-la pela interface do GitHub (tarefa 5.2).
