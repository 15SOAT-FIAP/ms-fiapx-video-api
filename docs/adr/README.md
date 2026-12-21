# Architecture Decision Records (ADRs)

Um ADR registra uma decisão de arquitetura relevante do `ms-fiapx-video-api`: o contexto
que a motivou, as alternativas avaliadas, o que foi decidido e as consequências
assumidas. O objetivo é preservar o **porquê** das escolhas, que o código e o `README.md`
não contam, e deixar rastro do que foi descartado no caminho.

O ADR registra a decisão **depois** de tomada. Quando a mudança ainda está em aberto e
precisa ser discutida pelo time, o instrumento é uma RFC, em
[`docs/rfc`](../rfc/README.md); uma RFC aceita normalmente gera o ADR correspondente.

## Índice

| ADR                                                                  | Título                                               | Status | Data       |
|----------------------------------------------------------------------|------------------------------------------------------|--------|------------|
| [0001](0001-usar-o-resend-para-notificar-o-cliente.md)               | Usar o Resend para notificar o cliente               | Aceito | 2026-12-20 |
| [0002](0002-adotar-clean-architecture-nos-microsservicos.md)         | Adotar Clean Architecture nos microsserviços         | Aceito | 2026-12-20 |
| [0003](0003-armazenar-os-videos-no-s3.md)                            | Armazenar os vídeos no S3                            | Aceito | 2026-12-20 |
| [0004](0004-usar-sqs-para-comunicar-o-resultado-do-processamento.md) | Usar SQS para comunicar o resultado do processamento | Aceito | 2026-12-20 |

## Formato

Os ADRs seguem o formato proposto por Michael Nygard, com as seções **Status**,
**Contexto**, **Decisão** e **Consequências**. O modelo a ser copiado está em
[`template.md`](template.md).

Nas **Consequências**, cada item é prefixado com `(+)` quando é positivo e `(-)` quando
é negativo, deixando explícitos os custos assumidos junto com os ganhos.

As alternativas descartadas são descritas dentro da seção **Contexto**. O formato Nygard
não tem uma seção própria para elas, e é importante que não se percam.

## Convenção de nomes

Cada ADR é um arquivo `NNNN-titulo-em-kebab-case.md`, com numeração sequencial de quatro
dígitos a partir de `0001`.

Números não são reaproveitados. Se um ADR for descontinuado ou substituído, o arquivo
permanece no diretório com o status atualizado e o número morre com ele.

## Ciclo de vida do status

```
Proposto  ->  Aceito  ->  Substituído por ADR-XXXX
                      ->  Descontinuado
```

- **Proposto**: decisão em discussão, ainda em revisão no Pull Request.
- **Aceito**: decisão vigente. Quando um ADR posterior substitui só parte dela, o status
  continua `Aceito` e aponta o ADR que revisou essa parte.
- **Substituído por ADR-XXXX**: outra decisão tomou o lugar desta.
- **Descontinuado**: a decisão deixou de valer e nada a substituiu.

Um ADR aceito é imutável. Se a decisão mudar, escreva um ADR novo e edite apenas a linha
de Status do antigo, com o link para o sucessor. Reescrever a decisão original apaga o
histórico, que é justamente o que o registro existe para guardar.

## Quando escrever um ADR

Escreva um ADR quando a decisão:

- for cara de reverter depois de implementada;
- afetar mais de um módulo ou mais de um dos repositórios da FIAP X;
- ou for previsivelmente questionada meses depois, por quem não participou da discussão.

A escolha de uma biblioteca utilitária pontual, restrita a um ponto do código e trocável
sem impacto, não precisa de ADR.

## Como criar um ADR

1. Copie [`template.md`](template.md) para `NNNN-titulo-em-kebab-case.md`, usando o
   próximo número livre do índice acima.
2. Preencha as seções, começando com o status `Proposto`.
3. Acrescente a linha correspondente na tabela do índice.
4. Abra um Pull Request, marque os impactos no template de PR e referencie a issue
   relacionada.
5. Após a aprovação, altere o status para `Aceito`.
