# ms-fiapx-video-api

FIAP 15SOAT, Projeto FIAP X

Microsserviço responsável pela **API de vídeos** da FIAP X.

---

## Estrutura do projeto

O código segue **Clean Architecture** com conceitos de **DDD**, na mesma organização em camadas dos demais microsserviços.

```
br.com.fiapx.ms_fiapx_video_api
├── domain/                       # Entidades, portas de repositório e exceções de domínio
├── application/                  # Casos de uso
│   └── <caso-de-uso>/                # Interface do UseCase + Service com a implementação
├── adapters/                     # Conexão do domínio/aplicação com o mundo externo
│   ├── controllers/                  # Adaptadores de entrada: API REST
│   │   └── dto/                          # DTOs de resposta
│   ├── presenters/                   # Conversão do domínio para os DTOs de resposta
│   └── gateways/                     # Adaptadores de saída: Entity JPA, Mapper, RepositoryImpl e interface Spring Data
├── config/                       # Configurações do Spring, Swagger e tratamento global de erros
└── shared/                       # Código compartilhado entre as camadas
```

---

## Stack do projeto

| Tecnologia  | Versão   | Uso                                                     |
|-------------|----------|---------------------------------------------------------|
| Java        | 25 (LTS) | Linguagem da aplicação                                  |
| Spring Boot | 4.2.0    | Framework base                                          |
| PostgreSQL  | 18       | Banco de dados                                          |
| Maven       | 3.9.x    | Build e gerenciamento de dependências                   |
| Docker      | Qualquer | Containerização da aplicação e dos serviços dependentes |

---

## Dependências

| Dependência          | Descrição                                                        | Artefato                              |
|----------------------|------------------------------------------------------------------|---------------------------------------|
| Spring Web MVC       | Servidor web e API REST                                          | `spring-boot-starter-webmvc`          |
| OpenAPI / Swagger    | Documentação da API e Swagger UI                                 | `springdoc-openapi-starter-webmvc-ui` |
| Spring Data JPA      | Persistência e mapeamento ORM                                    | `spring-boot-starter-data-jpa`        |
| Spring Validation    | Validação de DTOs e beans                                        | `spring-boot-starter-validation`      |
| Spring Actuator      | Endpoint de saúde (`/actuator/health`)                           | `spring-boot-starter-actuator`        |
| Micrometer Datadog   | Exportação de métricas para o Datadog                            | `micrometer-registry-datadog`         |
| PostgreSQL           | Driver JDBC                                                      | `postgresql`                          |
| Flyway               | Migrations do banco, aplicadas ao subir a aplicação              | `spring-boot-starter-flyway`          |
| Spring Cloud AWS     | URLs pré-assinadas do S3                                         | `spring-cloud-aws-starter-s3`         |
| Testcontainers       | PostgreSQL e LocalStack em container para os testes              | `testcontainers-postgresql`, `testcontainers-localstack`, `spring-cloud-aws-testcontainers` |
| Lombok               | Redução de código boilerplate                                    | `lombok`                              |
| Spring Boot DevTools | Reinício automático durante o desenvolvimento                    | `spring-boot-devtools`                |
| JaCoCo               | Relatório de cobertura e gate mínimo de 80%                      | `jacoco-maven-plugin`                 |

---

## Arquivos de configuração

### Aplicação e build

- `application.yaml`: configuração base da aplicação;
- `application-dev.yaml`: ambiente local, com o S3 do LocalStack. É o perfil padrão;
- `application-k8s.yaml`: ambiente na AWS. O deploy precisa definir `SPRING_PROFILES_ACTIVE=k8s`;
- `db/migration/`: migrations do Flyway;
- `pom.xml`: dependências e plugins do Maven.

### Docker

- `Dockerfile`: build multi-stage da aplicação;
- `compose.yaml`: PostgreSQL, LocalStack e aplicação. O `make dev-up` sobe só os dois primeiros, para rodar a aplicação na IDE;
- `localstack/init/ready.d/`: script que cria o bucket local e a regra de CORS;
- `.dockerignore`: arquivos ignorados no build da imagem.

### Utilitários locais

- `Makefile`: atalhos para subir o ambiente, rodar os testes e acessar o banco. Rode `make help` para listar os comandos.

### Git e ambiente

- `.gitignore` e `.gitattributes`;
- `.env`: variáveis sensíveis. **Não é versionado**;
- `env.example`: modelo do `.env`.

### CI/CD (GitHub Actions)

- `.github/workflows/ci.yml`: build, testes e gate de cobertura;
- `.github/workflows/notify-pr.yml`: notifica abertura e fechamento de Pull Requests no Discord.

---

## Configuração do ambiente para execução

### 1. Clone o repositório

```bash
git clone <url-do-repositorio>
```

### 2. Crie o arquivo `.env`

```bash
cp env.example .env
```

---

## Subindo a aplicação

### Opção 1: dependências no Docker e aplicação na IDE

```bash
make dev-up   # PostgreSQL em localhost:5433 e S3 (LocalStack) em localhost:4566
make run      # aplicação em localhost:8080
```

### Opção 2: ambiente completo via Docker

```bash
make up       # ou: docker compose up --build
```

A aplicação fica disponível em `http://localhost:8081`.

### Health check

- `GET /actuator/health`

### API

A documentação interativa fica no Swagger UI, em `http://localhost:8080/swagger-ui.html`. Pelo `compose.yaml`, use a porta `8081`.

### Envio de um vídeo

O arquivo não passa pela API. O envio tem duas etapas:

1. `POST /api/v1/videos` com `originalFilename` e `sizeBytes`. A API registra o vídeo e devolve a URL temporária em `upload`;
2. `PUT` do arquivo direto para `upload.url`, com os cabeçalhos de `upload.headers`. O tamanho precisa ser igual ao `sizeBytes` informado.

São aceitos MP4, MOV, AVI e MKV de até 500 MB. No ambiente local, a API e o bucket aceitam chamadas do navegador a partir de `http://localhost:5173`.

Para ver todos os comandos disponíveis, rode `make help`.

---

## Testes

Os testes com o sufixo `IT` usam o Testcontainers para subir um PostgreSQL. Os que usam o S3 também sobem um LocalStack. Por isso, o Docker precisa estar rodando.

```bash
make test     # testes unitários, sem Docker
make verify   # todos os testes, inclusive os *IT, e o gate de cobertura
```

---

## Variáveis de ambiente

| Variável            | Descrição              |
|---------------------|------------------------|
| `POSTGRES_DB`       | Nome do banco de dados |
| `POSTGRES_USER`     | Usuário do banco       |
| `POSTGRES_PASSWORD` | Senha do banco         |
| `UPLOAD_MAX_SIZE` | Tamanho máximo do vídeo, `500MB` por padrão |
| `UPLOAD_URL_EXPIRATION` | Validade da URL de upload, `1h` por padrão |
| `PROVISIONAL_USER_ID`, `PROVISIONAL_USER_EMAIL` | Dono dos vídeos enquanto não há autenticação |
| `SPRING_PROFILES_ACTIVE` | Perfil da aplicação: `dev` (padrão) ou `k8s` |
| `POSTGRES_HOST`, `S3_BUCKET` | Endereço do banco e nome do bucket. Obrigatórias no perfil `k8s` |
| `AWS_REGION` | Região da AWS, `us-east-1` por padrão |
| `DD_METRICS_ENABLED`, `DD_API_KEY` | Exportação de métricas para o Datadog, desligada por padrão |

---

## Documentação adicional

### Arquitetura

- **[Diagrama de Sequência](docs/SEQUENCE_DIAGRAM.md)** - Passos do processamento de um vídeo, do login ao download do `.zip`, com os casos de erro e as filas
- **[Architecture Decision Records (ADRs)](docs/adr/README.md)** - Registro das decisões arquiteturais do projeto, sua motivação e consequências
- **[Requests for Comments (RFCs)](docs/rfc/README.md)** - Propostas de mudança discutidas pelo time antes de virarem decisão
