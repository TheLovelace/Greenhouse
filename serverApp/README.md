# Greenhouse - Backend

Documentação do backend do Greenhouse. O backend fornece a API REST, aplica regras de negócio e persiste os dados no PostgreSQL.

- **Projeto:** Greenhouse
- **Grupo:** Lovelace
- **Repositório:** https://github.com/TheLovelace/Greenhouse
- **Projeto no Wokwi:** https://wokwi.com/projects/480619363426077697
- **Documentação geral:** [README (raiz do repositório)](../README.md)

[![Demonstração Greenhouse 3min](https://img.shields.io/badge/DEMONSTRAÇÃO%203min-ASSISTIR%20VÍDEO-2E7D32?style=for-the-badge&logo=youtube&logoColor=white)](https://youtu.be/-uFIPkfv35Q)
[![Demonstração Greenhouse 5min](https://img.shields.io/badge/DEMONSTRAÇÃO%205min-ASSISTIR%20VÍDEO-2E7D32?style=for-the-badge&logo=youtube&logoColor=white)](https://youtu.be/fpcPsd4fr4A)
[![Plano de Testes](https://img.shields.io/badge/PLANO%20DE%20TESTES-ASSISTIR%20VÍDEO-2E7D32?style=for-the-badge&logo=youtube&logoColor=white)](https://youtu.be/B6qbX6iOMUo)

## Integrantes e responsabilidades

| Integrante | RA | Bloco | Entidades/CRUDs sob responsabilidade | GitHub |
|---|---|---|---|---|
| Amanda Brito | 1111392411036 | Plantas/IoT | Espécie e configuração de Alertas | [GitHub](https://github.com/Amanda-Brit0) |
| Anahi Mamani | 1111392411027 | Compras | Fornecedor e Compra | [GitHub](https://github.com/AnahiMamani) |
| Débora Carvalho | 1111392411046 | Estoque/Comercial | Estoque e Desconto | [GitHub](https://github.com/Debora-Carvalho) |
| Isabella Gonçalves | 1111392411043 | Catálogo | Categoria e Produto | [GitHub](https://github.com/IsabellaSGoncalves) |
| Julia Bongiovani | 1111392411028 | Vendas | Cliente e Pedido | [GitHub](https://github.com/BONJIU) |
| Luna Leão | 1111392421043 | Acesso | Funcionário, Forma de pagamento, Autenticação | [GitHub](https://github.com/LunaLeao) |

As tabelas auxiliares são utilizadas pelos respectivos fluxos, como itens de pedido, itens de compra e relações entre produtos, categorias e espécies.

## Sobre a aplicação

**Greenhouse** é uma plataforma para apoiar a gestão de floriculturas. O backend oferece uma API para operações de cadastro e gerenciamento de dados como funcionários, clientes, fornecedores, categorias, produtos, formas de pagamento, descontos e estoque. O modelo do banco também contempla pedidos e compras, espécies de plantas, dispositivos IoT, leituras ambientais e configuração de alertas.

A centralização desses dados e regras ajuda a reduzir controles manuais e inconsistências entre catálogo, estoque e operações da loja. As validações de domínio e persistência ficam no backend, enquanto o banco aplica restrições de integridade. O estoque, por exemplo, controla quantidades físicas e reservadas; os descontos aceitam percentuais ou valores fixos sujeitos às regras cadastradas.

O backend é a camada de API e persistência. As aplicações Android, iOS, Desktop e Web compartilham a interface Compose Multiplatform e consomem a API. O Swagger/OpenAPI pode ser utilizado para explorar os endpoints.

### Objetivos de Desenvolvimento Sustentável (ODS)

O Greenhouse busca contribuir para os Objetivos de Desenvolvimento Sustentável da ONU por meio da digitalização e do aprimoramento da gestão de floriculturas.

- **ODS 12 — Consumo e produção responsáveis:** apoio ao controle de estoque e às condições de conservação das plantas, contribuindo para a redução de perdas e desperdícios.
- **ODS 9 — Indústria, inovação e infraestrutura:** utilização de tecnologias digitais e IoT para modernizar o gerenciamento e o monitoramento das plantas.
- **ODS 8 — Trabalho decente e crescimento econômico:** organização dos processos comerciais e operacionais, incluindo vendas, compras, fornecedores e estoque.

## Tecnologias

- Kotlin e Gradle
- Spring Boot e Spring Data JPA
- PostgreSQL
- Flyway para versionamento de migrations
- Spring Security e JWT para autenticação e autorização
- OpenAPI/Swagger para documentação da API
- Docker e Jib para empacotamento do backend
- MQTT e SMTP para integrações opcionais de IoT e e-mail

## Arquitetura do backend

O backend é uma aplicação Kotlin/JVM independente. O código principal está em `serverApp/src/main/kotlin/org/greenhouse/`:

| Pacote | Responsabilidade |
|---|---|
| `controller/` | Endpoints REST e tradução de requisições/respostas HTTP |
| `service/` | Regras de aplicação e validações de domínio |
| `repository/` | Persistência e consultas Spring Data JPA |
| `model/` | Entidades JPA mapeadas para o banco |
| `dto/` | Contratos de entrada e saída da API |
| `mapper/` | Conversão entre entidades e DTOs |
| `security/` | Autenticação JWT e configuração de autorização |
| `adapter/` | Tratamento de exceções e configurações da aplicação |
| `enums/` | Enumerações de domínio |

```text
serverApp/
└── src/main/
    ├── kotlin/org/greenhouse/
    │   ├── controller/                        # Endpoints REST
    │   ├── service/                            # Regras de negócio
    │   ├── repository/                         # Consultas e persistência
    │   ├── model/                              # Entidades JPA
    │   ├── dto/                                # Contratos da API
    │   ├── mapper/                             # Conversão entre modelos e DTOs
    │   ├── security/                           # JWT e autorização
    │   └── Main.kt                             # Inicialização
    └── resources/
        ├── db/migration/                       # Migrations Flyway
        ├── openapi/                            # Definições OpenAPI por domínio
        ├── openapi.yaml                        # Contrato OpenAPI agregado
        └── application*.properties             # Configurações por ambiente
```

Fluxo de uma requisição:

```mermaid
flowchart LR
    Cliente[Frontend ou cliente HTTP] --> Seguranca[Security / JWT]
    Seguranca --> Controller[Controller]
    Controller <--> DTO[DTO]
    Controller --> Service[Service]
    Service --> Mapper[Mapper]
    Mapper <--> Model[Entidade / Model]
    Service --> Repository[Repository]
    Repository --> Banco[(PostgreSQL)]
    Flyway[Flyway migrations] -.-> Banco
```

As migrations Flyway ficam em `serverApp/src/main/resources/db/migration/`. O Hibernate usa `ddl-auto=validate`: valida os mapeamentos sem modificar o schema automaticamente. As definições OpenAPI ficam em `serverApp/src/main/resources/openapi/` e no contrato agregado `serverApp/src/main/resources/openapi.yaml`.

## Requisitos

- Git
- JDK compatível com o Gradle do projeto (o workflow de CI utiliza JDK 17)
- Banco de dados PostgreSQL acessível
- Docker Desktop apenas para executar o backend no container local de teste (`runTest`)
- Credenciais de MQTT e SMTP apenas para utilizar as integrações correspondentes

## Instalação e configuração

Clone o repositório e entre na raiz:

```sh
git clone https://github.com/TheLovelace/Greenhouse.git
cd Greenhouse
```

Os comandos Gradle abaixo devem ser executados a partir da raiz do repositório, que contém o wrapper e inclui o módulo `serverApp`.

### Variáveis de ambiente

O backend requer:

- `DATABASE_URL`: URL JDBC de conexão ao PostgreSQL.
- `JWT_SECRET`: chave de assinatura dos tokens JWT. Use uma chave aleatória com pelo menos 32 bytes.

O arquivo de exemplo [`.env.example`](../.env.example) documenta as variáveis do backend e das integrações opcionais:

```env
# Banco de dados
DATABASE_URL=
JWT_SECRET=

# MQTT - HiveMQ Cloud
MQTT_BROKER_URL=
MQTT_CLIENT_ID=
MQTT_USERNAME=
MQTT_PASSWORD=
MQTT_QOS=1

# Serviço de e-mail
MAIL_HOST=
MAIL_PORT=587
MAIL_USERNAME=
MAIL_PASSWORD=

# Alertas IoT
ALERTA_EMAIL_REMETENTE=
ALERTA_EMAIL_DESTINO=
```

Os valores vazios são marcadores, não credenciais prontas. O `.env.example` não é carregado automaticamente pelo `bootRun`; configure as variáveis no ambiente do terminal.

PowerShell (Windows):

```powershell
$env:DATABASE_URL = "jdbc:postgresql://<host>:5432/<banco>?user=<usuario>&password=<senha>&sslmode=require&channel_binding=require"
$env:JWT_SECRET = "<chave-aleatoria-com-pelo-menos-32-bytes>"
```

Bash (macOS/Linux):

```bash
export DATABASE_URL="jdbc:postgresql://<host>:5432/<banco>?user=<usuario>&password=<senha>&sslmode=require&channel_binding=require"
export JWT_SECRET="<chave-aleatoria-com-pelo-menos-32-bytes>"
```

Não publique credenciais ou a chave real no README, no código-fonte ou em commits. O Flyway aplica as migrations disponíveis na inicialização e o Hibernate valida o schema. Não execute testes locais contra produção.

Para as tasks de teste e para o container de teste, crie `.env.test.local` na raiz a partir do exemplo e preencha as credenciais localmente:

PowerShell (Windows):

```powershell
Copy-Item .env.example .env.test.local
```

Bash (macOS/Linux):

```bash
cp .env.example .env.test.local
```

Para a execução de testes e do container, `DATABASE_URL` e `JWT_SECRET` devem conter valores válidos. O arquivo `.env.test.local` é ignorado pelo Git; não o compartilhe. As variáveis MQTT e SMTP podem permanecer vazias se essas integrações não forem utilizadas.

## Execução

### Backend local

Configure `DATABASE_URL` e `JWT_SECRET` conforme a seção anterior. Em seguida, a partir da raiz:

PowerShell (Windows):

```powershell
.\gradlew.bat :serverApp:bootRun
```

Bash (macOS/Linux):

```bash
./gradlew :serverApp:bootRun
```

O backend local inicia por padrão na porta `8080`. Mantenha o processo ativo enquanto o frontend estiver em uso.

### Backend em container de teste

Como alternativa, inicie o Docker Desktop e preencha `.env.test.local` na raiz. A task constrói a imagem com Jib e inicia o container mapeando a porta `8081` do host para `8080` do container.

PowerShell (Windows):

```powershell
.\gradlew.bat --no-configuration-cache :serverApp:runTest
```

Bash (macOS/Linux):

```bash
./gradlew --no-configuration-cache :serverApp:runTest
```

Para parar o container:

PowerShell (Windows):

```powershell
.\gradlew.bat :serverApp:stopTest
```

Bash (macOS/Linux):

```bash
./gradlew :serverApp:stopTest
```

### Acesso à API e ao Swagger

Com `bootRun`:

- **Swagger UI:** [http://localhost:8080/swagger-ui/index.html](http://localhost:8080/swagger-ui/index.html)
- **OpenAPI YAML:** [http://localhost:8080/api/openapi.yaml](http://localhost:8080/api/openapi.yaml)
- **Status da API:** [http://localhost:8080/api/status](http://localhost:8080/api/status)

Com o container de teste, use a porta `8081` no lugar de `8080`.

As rotas de login, status e documentação OpenAPI são públicas; as rotas de negócio exigem autenticação JWT. Para testar endpoints protegidos, autentique-se pelo endpoint de login e informe o token como `Bearer` no Swagger.

### Capturas de tela do Swagger

As capturas mostram chamadas reais feitas pelo Swagger UI aos controllers, com a requisição (comando `curl` e URL), o código de status e o corpo da resposta. O token JWT aparece parcialmente oculto.

**[`docs/swagger/`](docs/swagger/)**: autenticação, segurança e listagens.

| Arquivos | Conteúdo |
|---|---|
| [`01-visao-geral-endpoints.png`](docs/swagger/01-visao-geral-endpoints.png) | Todos os endpoints documentados |
| [`02-get-categoria-sem-token-401.png`](docs/swagger/02-get-categoria-sem-token-401.png) | Rota protegida chamada sem token, recusada com `401` |
| [`03-post-login-200-token.png`](docs/swagger/03-post-login-200-token.png) | `POST /login` retornando o JWT |
| [`04-authorize-bearer-jwt.png`](docs/swagger/04-authorize-bearer-jwt.png) | Token informado no botão **Authorize** |
| `05` a `16` (`*-listar.png`) | `GET` de listagem das 12 entidades |
| `17` a `22` (`*-categoria-*.png`) | Ciclo completo de Categoria: `GET /{id}`, validação com `400`, `POST`, `PUT`, `DELETE` e `GET` após a exclusão (`404`) |

**[`docs/swagger/crud/`](docs/swagger/crud/)**: ciclo completo das outras 11 entidades, quatro capturas por entidade, no padrão `<entidade>-<passo>-<operação>-<status>.png`.

| Passo | Operação |
|---|---|
| `1` | `POST`: cria o registro (`201`) |
| `2` | `GET /{id}`: busca o registro criado (`200`) |
| `3` | `PUT /{id}`: atualiza o registro (`200`) |
| `4` | `DELETE /{id}`: remove o registro (`204`) |

Entidades em `crud/`: `alertas`, `cliente`, `compra-fornecedor`, `desconto`, `especies`, `estoque`, `forma-pagamento`, `fornecedor`, `funcionario`, `pedido` e `produto`. Exemplo: [`pedido-1-post-201.png`](docs/swagger/crud/pedido-1-post-201.png).

As escritas usaram registros de teste com `PRINT` no nome, criados e removidos durante a captura. Em Desconto, Forma de pagamento e Funcionário, o `DELETE` inativa o registro em vez de apagá-lo.

### Integrações IoT

As variáveis MQTT e de e-mail são opcionais para a inicialização comum da API. Para configurar a placa ESP32, iniciar o backend com MQTT e conferir leituras físicas, consulte o [guia do ESP32 da estufa 1](../firmware/README.md).

## Testes e qualidade

Execute a partir da raiz do repositório:

PowerShell (Windows):

```powershell
# Testes do módulo backend
.\gradlew.bat :serverApp:test

# Testes JVM, incluindo os testes integrados do backend
.\gradlew.bat testDesktop

# Verificação de formatação e lint
.\gradlew.bat lintCheck
```

Bash (macOS/Linux):

```bash
# Testes do módulo backend
./gradlew :serverApp:test

# Testes JVM, incluindo os testes integrados do backend
./gradlew testDesktop

# Verificação de formatação e lint
./gradlew lintCheck
```

Os testes de integração JVM dependem de `DATABASE_URL` para acessar o PostgreSQL. O workflow de CI fornece essa variável pelos secrets do GitHub.

## Licença

O Greenhouse é um projeto proprietário disponibilizado publicamente para fins de estudo, consulta e avaliação de portfólio. Seu código-fonte e demais materiais não podem ser utilizados comercialmente, modificados ou redistribuídos sem autorização prévia. Para mais informações, veja [LICENSE](../LICENSE).

Desenvolvido por Amanda, Anahi, Débora, Isabella, Julia e Luna. Todos os direitos reservados. © 2026 Lovelace.
