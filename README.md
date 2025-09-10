## Challenge API - Sistema de Gerenciamento de Agências

API REST para gerenciamento de agências bancárias baseada em coordenadas X e Y. O sistema permite cadastro de agências e consulta de distâncias entre usuários e agências, utilizando cache Redis para otimização de performance.

##  Arquitetura

O projeto segue os princípios da **Clean Architecture** com separação de responsabilidades:

```
src/main/java/com/gustavo/challenge/
├── ChallengeApplication.java     # Classe principal da aplicação
├── application/                  # Lógica da aplicação
│   ├── port/                    # Portas (interfaces)
│   │   ├── out/                 # Portas de saída
│   │   │   ├── AgencyRepositoryPort.java
│   │   │   └── UserRepositoryPort.java
│   │   └── shared/              # Portas compartilhadas
│   │       ├── CachePort.java
│   │       └── TokenGeneratorPort.java
│   ├── shared/                  # Classes compartilhadas
│   │   ├── Paginator.java
│   │   └── UseCase.java
│   └── usecase/                 # Casos de uso
│       ├── CalculateDistanceUseCase.java
│       ├── LoginUseCase.java
│       ├── RefreshTokenUseCase.java
│       ├── RegisterAgencyUseCase.java
│       └── RegisterUserUseCase.java
├── domain/                      # Camada de domínio
│   ├── exception/               # Exceções de negócio
│   │   ├── AlreadyExistsException.java
│   │   ├── AuthenticationException.java
│   │   ├── BusinessException.java
│   │   ├── DomainException.java
│   │   ├── InvalidTokenException.java
│   │   └── NotFoundException.java
│   ├── model/                   # Entidades (Agency, User, Role)
│   │   ├── Agency.java
│   │   ├── Role.java
│   │   └── User.java
│   └── repository/              # Interfaces de repositórios
│       ├── AgencyRepository.java
│       └── UserRepository.java
└── infrastructure/              # Detalhes de infraestrutura
    ├── adapter/                 # Adaptadores
    │   ├── repository/          # Adaptadores de repositório
    │   │   ├── AgencyJpaRepositoryAdapter.java
    │   │   └── UserJpaRepositoryAdapter.java
    │   └── service/             # Adaptadores de serviço
    │       ├── JwtAdapter.java
    │       └── RedisAdapter.java
    ├── config/                  # Configurações (Redis, Security, Metrics)
    │   ├── GlobalExceptionHandler.java
    │   ├── JacksonConfig.java
    │   ├── MetricsConfig.java
    │   ├── OpenApiConfig.java
    │   └── RedisConfig.java
    ├── security/                # Segurança JWT e CORS
    │   ├── CorsConfig.java
    │   ├── JwtAuthenticationFilter.java
    │   └── SecurityConfig.java
    └── web/                     # Controllers, DTOs e Mappers
        ├── controller/          # Controladores REST
        │   ├── AgencyController.java
        │   ├── AuthController.java
        │   └── CacheController.java
        ├── dto/                 # Objetos de transferência de dados
        │   ├── request/         # DTOs de requisição
        │   │   ├── AgencyRequest.java
        │   │   ├── DistanceRequest.java
        │   │   ├── LoginRequest.java
        │   │   ├── RefreshTokenRequest.java
        │   │   └── RegisterRequest.java
        │   └── response/        # DTOs de resposta
        │       ├── AgencyResponse.java
        │       ├── AuthResponse.java
        │       ├── DistancePageResponse.java
        │       ├── DistanceResponse.java
        │       ├── ErrorResponse.java
        │       └── UserResponse.java
        └── mapper/              # Mapeadores de entidades
            ├── AgencyMapper.java
            └── UserMapper.java
```

## Diagrama

```mermaid
graph TB
    %% Camada de Apresentação (Web)
    subgraph "Infrastructure - Web Layer"
        AC[AgencyController]
        AuthC[AuthController]
        CC[CacheController]
        
        subgraph "DTOs"
            REQ[Request DTOs]
            RES[Response DTOs]
        end
        
        subgraph "Mappers"
            AM[AgencyMapper]
            UM[UserMapper]
        end
    end
    
    %% Camada de Segurança
    subgraph "Infrastructure - Security"
        JWT[JwtAuthenticationFilter]
        SEC[SecurityConfig]
        CORS[CorsConfig]
    end
    
    %% Camada de Aplicação
    subgraph "Application Layer"
        subgraph "Use Cases"
            RUC[RegisterUserUseCase]
            LUC[LoginUseCase]
            RAUC[RegisterAgencyUseCase]
            CDUC[CalculateDistanceUseCase]
            RTUC[RefreshTokenUseCase]
        end
        
        subgraph "Ports"
            ARP[AgencyRepositoryPort]
            URP[UserRepositoryPort]
            CP[CachePort]
            TGP[TokenGeneratorPort]
        end
        
        subgraph "Shared"
            PAG[Paginator]
            UC[UseCase Interface]
        end
    end
    
    %% Camada de Domínio
    subgraph "Domain Layer"
        subgraph "Models"
            USER[User]
            AGENCY[Agency]
            ROLE[Role]
        end
        
        subgraph "Repository Interfaces"
            AR[AgencyRepository]
            UR[UserRepository]
        end
        
        subgraph "Exceptions"
            AEE[AlreadyExistsException]
            AE[AuthenticationException]
            BE[BusinessException]
            DE[DomainException]
            ITE[InvalidTokenException]
            NE[NotFoundException]
        end
    end
    
    %% Camada de Infraestrutura - Adaptadores
    subgraph "Infrastructure - Adapters"
        subgraph "Repository Adapters"
            AJRA[AgencyJpaRepositoryAdapter]
            UJRA[UserJpaRepositoryAdapter]
        end
        
        subgraph "Service Adapters"
            JA[JwtAdapter]
            RA[RedisAdapter]
        end
    end
    
    %% Camada de Configuração
    subgraph "Infrastructure - Config"
        RC[RedisConfig]
        JC[JacksonConfig]
        MC[MetricsConfig]
        OC[OpenApiConfig]
        GEH[GlobalExceptionHandler]
    end
    
    %% Banco de Dados e Cache
    subgraph "External Systems"
        DB[(PostgreSQL Database)]
        REDIS[(Redis Cache)]
    end
    
    %% Fluxo de Requisições
    CLIENT[Client] --> JWT
    JWT --> AC
    JWT --> AuthC
    JWT --> CC
    
    %% Controllers para Use Cases
    AC --> RAUC
    AC --> CDUC
    AuthC --> RUC
    AuthC --> LUC
    AuthC --> RTUC
    CC --> CP
    
    %% Use Cases para Ports
    RAUC --> ARP
    RAUC --> CP
    CDUC --> ARP
    CDUC --> CP
    RUC --> URP
    LUC --> URP
    LUC --> TGP
    RTUC --> TGP
    
    %% Ports para Adapters
    ARP --> AJRA
    URP --> UJRA
    CP --> RA
    TGP --> JA
    
    %% Adapters para External Systems
    AJRA --> DB
    UJRA --> DB
    RA --> REDIS
    
    %% Mappers
    AC --> AM
    AuthC --> UM
    
    %% Domain Models
    RAUC --> AGENCY
    RUC --> USER
    LUC --> USER
    CDUC --> AGENCY
    
    %% Repository Interfaces
    ARP -.-> AR
    URP -.-> UR
    
    %% Styling Melhorado
    classDef webLayer fill:#2196F3,stroke:#1976D2,stroke-width:2px,color:#fff
    classDef appLayer fill:#9C27B0,stroke:#7B1FA2,stroke-width:2px,color:#fff
    classDef domainLayer fill:#4CAF50,stroke:#388E3C,stroke-width:2px,color:#fff
    classDef infraLayer fill:#FF9800,stroke:#F57C00,stroke-width:2px,color:#fff
    classDef externalLayer fill:#F44336,stroke:#D32F2F,stroke-width:2px,color:#fff
    classDef securityLayer fill:#607D8B,stroke:#455A64,stroke-width:2px,color:#fff
    
    class AC,AuthC,CC,REQ,RES,AM,UM webLayer
    class RUC,LUC,RAUC,CDUC,RTUC,ARP,URP,CP,TGP,PAG,UC appLayer
    class USER,AGENCY,ROLE,AR,UR,AEE,AE,BE,DE,ITE,NE domainLayer
    class AJRA,UJRA,JA,RA,RC,JC,MC,OC,GEH infraLayer
    class DB,REDIS externalLayer
    class JWT,SEC,CORS securityLayer
```

##  Tecnologias

- **Framework:** Spring Boot 3.5.5
- **Java:** 21
- **Banco de Dados:** PostgreSQL com Flyway para migrações
- **Cache:** Redis
- **Segurança:** JWT (Auth0)
- **Documentação:** OpenAPI/Swagger
- **Métricas:** Prometheus + Grafana
- **Containerização:** Docker
- **Build:** Maven
- **Testes:** JUnit 5, H2 (in-memory), Embedded Redis

##  Sistema de Cache

O cache Redis é implementado com as seguintes características:

- **Renovação automática:** A cada 10 acessos ou 5 minutos
- **Otimização:** Reduz carga no banco de dados
- **Configuração:** `CacheService` com TTL configurável
- **Monitoramento:** Endpoint `/cache/clear-all` para limpeza manual

##  Métricas e Monitoramento

### Prometheus
- **Endpoint:** `/actuator/prometheus`
- **Coleta:** Métricas da aplicação a cada 5 segundos
- **Configuração:** `MetricsConfig` com LogbackMetrics

### Grafana
- **Dashboard:** Visualização das métricas coletadas
- **Acesso:** http://localhost:3000

### Health Check
- **Endpoint:** `/actuator/health`
- **Docker:** Health check configurado no container

##  Autenticação e Autorização

### Endpoints Públicos
- `POST /auth/register` - Registro de usuários
- `POST /auth/login` - Autenticação
- `POST /auth/refresh` - Renovação de token

### Endpoints Protegidos
- `POST /desafio/cadastrar` - Cadastro de agências (ADMIN)
- `GET /desafio/distancia` - Consulta distâncias (USER/ADMIN)
- `DELETE /cache/clear-all` - Limpeza do cache

### Configuração JWT
- **Access Token:** 1 hora de validade
- **Refresh Token:** 2 horas de validade
- **Algoritmo:** HS256

##  Testes

### Estrutura de Testes

```
src/test/java/com/gustavo/challenge/
├── application/
│   └── usecase/          # Testes de casos de uso
└── factory/              # Factories para dados de teste
```

### Configuração de Teste
- **Banco:** H2 in-memory
- **Cache:** Desabilitado
- **Redis:** Embedded Redis
- **Perfil:** `application-test.properties`

### Executar Testes
```bash
./mvnw test
```

##  CI/CD

### GitHub Actions
- **Trigger:** Push e Pull Request para `main`
- **Build:** Compilação com Maven
- **Package:** Geração do JAR (apenas em push para main)
- **Artefatos:** Upload do JAR com retenção de 30 dias

### Pipeline
1. Checkout do código
2. Setup JDK 21
3. Cache do Maven
4. Build da aplicação
5. Package (se push para main)
6. Upload de artefatos

##  Como Rodar o Projeto

### Pré-requisitos
- Docker e Docker Compose
- Java 21 (para desenvolvimento local)
- Maven (para desenvolvimento local)

### 1. Usando Docker Compose (Recomendado)

#### Apenas Infraestrutura
```bash
cd docker
docker-compose up -d
```
Serviços disponíveis:
- PostgreSQL: `localhost:5444`
- Redis: `localhost:6379`
- Prometheus: `localhost:9090`
- Grafana: `localhost:3000`

#### Com Aplicação
```bash
cd docker
docker-compose -f docker-compose-with-app.yml up -d
```
Serviços adicionais:
- **API:** `localhost:8080`
- **Swagger:** `localhost:8080/swagger-ui.html`

### 2. Desenvolvimento Local

#### Subir infraestrutura
```bash
cd docker
docker-compose up -d
```

#### Configurar variáveis de ambiente
```bash
set SPRING_DATASOURCE_URL=jdbc:postgresql://localhost:5444/challenge
set SPRING_DATASOURCE_USERNAME=postgres
set SPRING_DATASOURCE_PASSWORD=postgres
set SPRING_DATA_REDIS_HOST=localhost
set SPRING_DATA_REDIS_PORT=6379
set SPRING_DATA_REDIS_PASSWORD=mypassword
set JWT_SECRET_ACCESS=your-super-secret-access-key-here-min-256-bits
set JWT_SECRET_REFRESH=your-super-secret-refresh-key-here-min-256-bits
```

#### Executar aplicação
```bash
./mvnw spring-boot:run
```

### 3. Build Manual

#### Compilar
```bash
./mvnw clean compile
```

#### Gerar JAR
```bash
./mvnw clean package -DskipTests
```

#### Executar JAR
```bash
java -jar target/challenge-0.0.1-SNAPSHOT.jar
```

##  Documentação da API

### Swagger UI
- **URL:** http://localhost:8080/swagger-ui.html
- **OpenAPI JSON:** http://localhost:8080/v3/api-docs

### Endpoints Principais

#### Autenticação
```http
POST /auth/register
POST /auth/login
POST /auth/refresh
```

#### Agências
```http
POST /desafio/cadastrar
GET /desafio/distancia?posX={x}&posY={y}&page={page}&size={size}
```

#### Cache
```http
DELETE /cache/clear-all
```

#### Monitoramento
```http
GET /actuator/health
GET /actuator/prometheus
```

##  Configurações Importantes

### Cache Redis
- **TTL:** 5 minutos
- **Max Requests:** 10 acessos
- **Serialização:** JSON com Jackson

### Segurança
- **CORS:** Configurado para desenvolvimento
- **JWT:** Tokens com expiração configurável
- **Roles:** USER e ADMIN

### Banco de Dados
- **Flyway:** Migrações automáticas
- **JPA:** Hibernate como provider
- **Pool:** HikariCP (padrão Spring Boot)

##  Logs

- **Localização:** `logs/application.log`
- **Configuração:** `logback-spring.xml`
- **Níveis:** Configuráveis por pacote
- **Métricas:** Integração com Prometheus

### Variáveis de Ambiente Necessárias
```env
SPRING_DATASOURCE_URL=jdbc:postgresql://host:port/database
SPRING_DATASOURCE_USERNAME=username
SPRING_DATASOURCE_PASSWORD=password
SPRING_DATA_REDIS_HOST=redis-host
SPRING_DATA_REDIS_PORT=6379
SPRING_DATA_REDIS_PASSWORD=redis-password
JWT_SECRET_ACCESS=access-secret-key
JWT_SECRET_REFRESH=refresh-secret-key
```