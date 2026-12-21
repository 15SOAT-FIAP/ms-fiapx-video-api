# 0002. Adotar Clean Architecture nos microsserviços

Data: 2026-12-20

## Status

Aceito

## Contexto

A FIAP X tem dois microsserviços, cada um no seu repositório: o `ms-fiapx-video-api` e o
`ms-fiapx-video-processor`, ainda sem regra de negócio implementada. Sem uma organização
comum, cada repositório tende a seguir o padrão de quem escreveu o primeiro caso de uso, e
quem troca de serviço precisa reaprender a estrutura. O projeto também tem um gate de
cobertura mínima de 80% no CI, então cada regra de negócio precisa de testes, e o custo de
escrever esses testes depende de onde a regra fica.

A discussão aconteceu na
[RFC-0002](../rfc/0002-organizar-o-codigo-dos-microsservicos.md). As alternativas
avaliadas:

- **Divisão convencional em `controller`, `service` e `repository`.** Rápida e familiar,
  mas acopla a regra de negócio ao Spring e ao banco, e testar uma regra exige subir
  contexto ou banco.
- **Arquitetura hexagonal sem casos de uso individuais.** Menos arquivos, mas várias
  operações por serviço deixam menos evidente o que a aplicação faz.
- **Organização por funcionalidade.** Menos arquivos por operação, mas não impede o
  acoplamento ao framework dentro de cada pacote.
- **Cada microsserviço escolher a própria organização.** Mais liberdade, mas cada troca de
  repositório exige reaprender a estrutura.

## Decisão

Vamos organizar o código do `ms-fiapx-video-api` e do `ms-fiapx-video-processor` pela
Clean Architecture, com conceitos de DDD, nas camadas `domain`, `application`, `adapters`,
`config` e `shared`.

- A regra de dependência aponta para dentro: `adapters` e `config` dependem de
  `application`, que depende de `domain`. O `domain` não depende de nenhuma outra camada e
  não tem anotação de Spring nem de JPA.
- O `domain` guarda entidades, objetos de valor, exceções de domínio e as interfaces das
  portas de saída.
- O `application` guarda um caso de uso por operação, cada um no seu pacote, como par de
  interface `UseCase` e implementação `Service`.
- Os `adapters` se dividem em `controllers`, com os DTOs, `presenters` e `gateways`. Os
  adaptadores de entrada mudam conforme o serviço: controllers REST no
  `ms-fiapx-video-api` e os pontos que disparam o processamento no
  `ms-fiapx-video-processor`.
- O `config` guarda a configuração do Spring e o tratamento global de erros, e o `shared`
  guarda o código usado por mais de uma camada.
- Cada repositório tem a sua cópia da estrutura, sem biblioteca compartilhada entre os dois
  microsserviços.

A estrutura de pacotes de referência está no `README.md` de cada microsserviço.

## Consequências

- (+) Cada coisa fica no mesmo lugar nos dois microsserviços, o que reduz o tempo de
  revisão e de troca entre repositórios.
- (+) As regras de negócio são testadas sem Spring e sem banco, o que ajuda a manter o
  gate de 80% de cobertura.
- (+) Trocar a tecnologia de persistência ou de entrada afeta só os `adapters`.
- (+) O nome de cada pacote de caso de uso diz o que o serviço faz.
- (-) Cada operação exige interface, service, DTOs, mapper e presenter, mesmo quando é
  simples.
- (-) No `ms-fiapx-video-processor`, que tem pouca regra de negócio, algumas camadas
  podem ter pouco código, com casos de uso que só repassam chamadas.
- (-) Nada na build impede que uma anotação de framework entre no `domain`; só a revisão
  de Pull Request evita isso.
- (-) Sem biblioteca compartilhada, código de `config` e `shared` pode se repetir entre os
  dois repositórios.
