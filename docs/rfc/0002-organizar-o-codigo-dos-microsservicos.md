# RFC-0002. Organizar o código dos microsserviços

Data: 20/12/2026
Autor: @rogerbertan

## Status

`Encerrada - Aprovada`

## Resumo

Organizar o código dos dois microsserviços da FIAP X, o `ms-fiapx-video-api` e o
`ms-fiapx-video-processor`, pela Clean Architecture, com conceitos de DDD e a mesma
divisão em camadas: `domain`, `application`, `adapters`, `config` e `shared`.

## Problema

A FIAP X tem dois microsserviços, cada um no seu repositório: o `ms-fiapx-video-api` e o
`ms-fiapx-video-processor`. Os dois ainda são esqueletos, sem regra de negócio
implementada.

Sem uma organização comum, cada repositório tende a seguir o padrão de quem escreveu o
primeiro caso de uso. Um integrante que passa de um serviço para o outro precisa
reaprender onde fica cada coisa, e a revisão de Pull Request fica mais lenta.

A divisão convencional do Spring em `controller`, `service` e `repository`, com a entidade
JPA servindo também de modelo de domínio, acopla a regra de negócio ao framework e ao
banco. Testar uma regra passa a exigir contexto Spring ou banco. O projeto tem um gate de
cobertura mínima de 80% no CI, então esse custo se repete em cada teste.

A escolha precisa ser feita agora. Reorganizar as camadas depois que os casos de uso
existirem é uma reescrita, e nos dois repositórios.

## Proposta Técnica

Os dois microsserviços seguem a Clean Architecture, com conceitos de DDD. A regra de
dependência aponta sempre para dentro: `adapters` e `config` dependem de `application`,
que depende de `domain`, e `domain` não depende de nenhuma outra camada.

A estrutura de pacotes é a mesma nos dois repositórios, sob o pacote base de cada serviço:

```
br.com.fiapx.<servico>
├── domain/                       # Entidades, portas de repositório e exceções de domínio
├── application/                  # Casos de uso
│   └── <caso-de-uso>/                # Interface do UseCase + Service com a implementação
├── adapters/                     # Conexão do domínio/aplicação com o mundo externo
│   ├── controllers/                  # Adaptadores de entrada
│   │   └── dto/                          # DTOs de resposta
│   ├── presenters/                   # Conversão do domínio para os DTOs de resposta
│   └── gateways/                     # Adaptadores de saída
├── config/                       # Configurações do Spring e tratamento global de erros
└── shared/                       # Código compartilhado entre as camadas
```

**`domain`** guarda as entidades, os objetos de valor, as exceções de domínio e as
interfaces das portas de saída, como os repositórios. Não tem anotação de Spring nem de
JPA.

**`application`** guarda um caso de uso por operação, cada um no seu pacote, como um par de
interface `UseCase` e implementação `Service`.

**`adapters`** implementam as portas e traduzem para o mundo externo. Os adaptadores de
entrada mudam conforme o serviço: no `ms-fiapx-video-api` são controllers REST; no
`ms-fiapx-video-processor` são os pontos que disparam o processamento. Os gateways guardam
a entidade de persistência, o mapper e a implementação da porta do domínio.

**`config`** guarda a configuração do Spring e o tratamento global de erros. **`shared`**
guarda o código usado por mais de uma camada que não pertence a nenhuma delas.

Cada repositório tem a sua cópia da estrutura. Não há biblioteca compartilhada entre os
dois microsserviços.

## Impacto esperado

**Benefícios.**

- Um integrante encontra cada coisa no mesmo lugar nos dois microsserviços, o que reduz o
  tempo de revisão e de troca entre repositórios.
- O domínio não depende de Spring nem de banco, então as regras de negócio são testadas com
  testes unitários simples, o que ajuda a manter o gate de 80% de cobertura.
- Trocar a tecnologia de persistência ou de entrada afeta só os `adapters`, já que o
  `domain` conhece apenas as interfaces das portas.
- Um caso de uso por pacote deixa claro, pelo nome do pacote, o que cada serviço faz.

**Riscos e custos.**

- O volume de código cresce: cada operação exige interface, service, DTOs, mapper e
  presenter, mesmo quando é simples.
- O `ms-fiapx-video-processor` tem pouca regra de negócio e muita integração. Nele,
  algumas camadas podem ter pouco código, com casos de uso que só repassam chamadas.
- Nada na build impede que uma anotação de framework entre no `domain`. Só a revisão de
  Pull Request evita isso.
- Os mappers entre camadas são código repetitivo, sem regra de negócio, que precisa mudar
  sempre que uma das classes que ele converte muda.
- Sem biblioteca compartilhada, o mesmo código de `config` e `shared` pode ser repetido nos
  dois repositórios.

## Alternativas consideradas

- **Divisão convencional em `controller`, `service` e `repository`.** É a forma mais rápida
  de escrever e a mais familiar no Spring. Acopla a regra de negócio ao framework e ao
  banco, e testar uma regra passa a exigir contexto Spring ou banco.
- **Arquitetura hexagonal sem casos de uso individuais.** Resolve a inversão de dependência
  com menos arquivos, mas concentra várias operações por serviço e deixa menos evidente o
  que a aplicação faz.
- **Organização por funcionalidade**, agrupando tudo de um conceito em um pacote sem
  separar camadas. Gera menos arquivos por operação, mas não impede o acoplamento ao
  framework dentro de cada pacote.
- **Deixar cada microsserviço escolher a própria organização.** Dá liberdade a quem começa
  cada repositório, mas cada integrante precisa reaprender a estrutura ao trocar de serviço.

## Pontos em aberto

- Vale acrescentar uma verificação automatizada de dependências entre camadas, como o
  ArchUnit, ou a revisão de Pull Request basta enquanto o time é pequeno?
- O `ms-fiapx-video-processor` precisa de todas as camadas, inclusive `presenters`, ou pode
  omitir as que não usa?
- Se o mesmo código de `config` ou `shared` aparecer nos dois repositórios, vale extrair uma
  biblioteca comum?

## Decisão registrada

- **Resultado**: `Encerrada - Aprovada`
- **Data**: 20/12/2026
- **Aprovada por**: @rogerbertan, @binhajus, @kalelfleith, @Tetheugas
- **ADR gerado**:
  [ADR-0002](../adr/0002-adotar-clean-architecture-nos-microsservicos.md)

O time aceitou o custo em volume de código em troca de um domínio testável sem
infraestrutura e de uma estrutura igual nos dois microsserviços. Os pontos em aberto ficam
para quando os primeiros casos de uso forem implementados.
