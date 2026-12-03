<img src =".github/assets/banner_github.png" style="border-radius: 30px" />

<br/>

<h2 align="start"> 
  <img src=".github/assets/icon_identificacao.png" width="25"/> 
  <b>Identificação</b>
</h2>

- **Projeto:** Greenhouse
- **Grupo:** Lovelace
- **Repositório do Github:** https://github.com/TheLovelace/Greenhouse
- **Projeto no Wokwi (IoT):** https://wokwi.com/projects/480619363426077697

[![Demonstração Greenhouse 3min](https://img.shields.io/badge/DEMONSTRAÇÃO%203min-ASSISTIR%20VÍDEO-2E7D32?style=for-the-badge&logo=youtube&logoColor=white)](https://youtu.be/-uFIPkfv35Q)
[![Demonstração Greenhouse 5min](https://img.shields.io/badge/DEMONSTRAÇÃO%205min-ASSISTIR%20VÍDEO-2E7D32?style=for-the-badge&logo=youtube&logoColor=white)](https://youtu.be/fpcPsd4fr4A)
[![Plano de Testes](https://img.shields.io/badge/PLANO%20DE%20TESTES-ASSISTIR%20VÍDEO-2E7D32?style=for-the-badge&logo=youtube&logoColor=white)](https://youtu.be/B6qbX6iOMUo)

<h2 align="start"> 
  <img src=".github/assets/icon_integrantes.png" width="25"/> 
  <b>Integrantes e Responsabilidades</b>
</h2>

Abaixo, estão listadas  as integrantes da equipe e suas respectivas responsabilidades:

| ✿ | Integrante | RA | Bloco | Entidades/CRUDs sob responsabilidade | GitHub |
|---|---|---|---|---|---|
| <img src="https://github.com/Amanda-Brit0.png" width="30" alt="Amanda"> | Amanda Brito | 1111392411036 | Plantas/IoT | Espécie e configuração de Alertas | [GitHub][link-amanda] |
| <img src="https://github.com/AnahiMamani.png" width="30" alt="Anahi"> | Anahi Mamani | 1111392411027 | Compras | Fornecedor e Compra  | [GitHub][link-anahi] |
| <img src="https://github.com/Debora-Carvalho.png" width="30" alt="Débora"> | Débora Carvalho | 1111392411046 | Estoque/Comercial | Estoque e Desconto | [GitHub][link-debora] |
| <img src="https://github.com/IsabellaSGoncalves.png" width="30" alt="Isabella"> | Isabella Gonçalves | 1111392411043 | Catálogo | Categoria e Produto | [GitHub][link-isabella] |
| <img src="https://github.com/BONJIU.png" width="30" alt="Julia"> | Julia Bongiovani | 1111392411028 | Vendas | Cliente e Pedido | [GitHub][link-julia] |
| <img src="https://github.com/LunaLeao.png" width="30" alt="Luna"> | Luna Leão | 1111392421043 | Acesso | Funcionário, Forma de pagamento, Autenticação | [GitHub][link-luna] |

[link-amanda]: https://github.com/Amanda-Brit0
[link-anahi]: https://github.com/AnahiMamani
[link-debora]: https://github.com/Debora-Carvalho
[link-isabella]: https://github.com/IsabellaSGoncalves
[link-julia]: https://github.com/BONJIU
[link-luna]: https://github.com/LunaLeao

As tabelas auxiliares são utilizadas pelos respectivos fluxos, como itens de pedido, itens de compra e relações entre produtos, categorias e espécies.

<h2 align="start"> 
  <img src=".github/assets/icon_sobre.png" width="25"/> 
  <b>Sobre a aplicação</b>
</h2>

**Greenhouse** é uma plataforma para apoiar a gestão de floriculturas. O backend oferece uma API para operações de cadastro e gerenciamento de dados como funcionários, clientes, fornecedores, categorias, produtos, formas de pagamento, descontos e estoque. O modelo do banco também contempla pedidos e compras, espécies de plantas, dispositivos IoT, leituras ambientais e configuração de alertas.

A centralização desses dados e regras ajuda a reduzir controles manuais e inconsistências entre catálogo, estoque e operações da loja. As validações de domínio e persistência ficam no backend, enquanto o banco aplica restrições de integridade. O estoque, por exemplo, controla quantidades físicas e reservadas; os descontos aceitam percentuais ou valores fixos sujeitos às regras cadastradas.

O backend é a camada de API e persistência. As aplicações Android, iOS, Desktop e Web compartilham a interface Compose Multiplatform. O Swagger/OpenAPI pode ser utilizado para explorar a API.

### Objetivos de Desenvolvimento Sustentável (ODS)

O Greenhouse busca contribuir para os Objetivos de Desenvolvimento Sustentável da ONU por meio da digitalização e do aprimoramento da gestão de floriculturas.

**ODS 12** - Consumo e produção responsáveis: apoio ao controle de estoque e às condições de conservação das plantas, contribuindo para a redução de perdas e desperdícios.

**ODS 9** - Indústria, inovação e infraestrutura: utilização de tecnologias digitais e IoT para modernizar o gerenciamento e o monitoramento das plantas.

**ODS 8** - Trabalho decente e crescimento econômico: organização dos processos comerciais e operacionais, incluindo vendas, compras, fornecedores e estoque.

<h2 align="start"> 
  <img src=".github/assets/icon_tecnologias.png" width="25"/> 
  <b>Tecnologias</b>
</h2>

- Kotlin e Gradle
- Kotlin Multiplatform e Compose Multiplatform
- Spring Boot e Spring Data JPA
- PostgreSQL
- Flyway para versionamento de migrations
- Spring Security e JWT para autenticação/autorização
- OpenAPI/Swagger para documentação da API
- Docker e Jib para empacotamento do backend
- Android, iOS, Desktop (JVM), JavaScript e Kotlin/Wasm como targets cliente

<h2 align="start"> 
  <img src=".github/assets/icon_arquitetura.png" width="25"/> 
  <b>Arquiteturas e pastas</b>
</h2>

O repositório do projeto está organizado da seguinte forma:

```txt
Greenhouse/
├── serverApp/                                  # Backend Kotlin/JVM
│   └── src/main/
│       ├── kotlin/org/greenhouse/
│       │   ├── controller/                    # Endpoints REST
│       │   ├── service/                        # Regras de aplicação e domínio
│       │   ├── repository/                     # Consultas e persistência
│       │   ├── model/                          # Entidades JPA
│       │   ├── dto/                            # Contratos de entrada e saída
│       │   │   ├── request/
│       │   │   └── response/
│       │   ├── mapper/                         # Conversão entre entidades e DTOs
│       │   ├── security/                       # Configuração JWT e segurança
│       │   ├── adapter/                        # Configurações e tratamento de exceções
│       │   ├── enums/                          # Enumerações de domínio
│       │   └── Main.kt                         # Inicialização do backend
│       └── resources/
│           ├── db/migration/                   # Migrations do Flyway
│           ├── openapi/                        # Arquivos relacionados à OpenAPI
│           ├── openapi.yaml                    # Contrato OpenAPI
│           └── application.properties          # Configuração da aplicação
│
├── shared/                                     # Código multiplataforma compartilhado
│   └── src/
│       ├── commonMain/
│       │   ├── kotlin/org/greenhouse/
│       │   │   ├── App.kt                      # Raiz da interface e navegação local
│       │   │   └── ui/
│       │   │       ├── screens/                # Home e telas de cadastro
│       │   │       │   ├── home/               # Tela inicial e menu
│       │   │       │   ├── categoria/
│       │   │       │   ├── cliente/
│       │   │       │   ├── desconto/
│       │   │       │   ├── estoque/
│       │   │       │   ├── pedido/
│       │   │       │   └── produto/
│       │   │       └── theme/                  # Cores, fontes e tema
│       │   └── composeResources/drawable/      # Ícones e imagens compartilhados
│       ├── androidMain/                        # Implementações específicas do Android
│       ├── iosMain/                            # Implementações específicas do iOS
│       ├── jvmMain/                            # Implementações para JVM/Desktop
│       ├── jsMain/                             # Implementações para Web/JS
│       ├── wasmJsMain/                         # Implementações para WebAssembly
│       ├── commonTest/                         # Testes comuns
│       ├── androidHostTest/                    # Testes executados na JVM para Android
│       ├── iosTest/                            # Testes do target iOS
│       ├── jvmTest/                            # Testes JVM; atualmente também contém testes do backend
│       └── webTest/                            # Testes do target Web
│
├── androidApp/                                 # Aplicação Android
│   └── src/main/                               # Entrada Android (MainActivity.kt)
├── iosApp/                                     # Projeto nativo iOS aberto pelo Xcode
├── desktopApp/                                 # Aplicação Desktop JVM
│   └── src/main/                               # Entrada Desktop (main.kt)
└── webApp/                                     # Aplicação Web
    └── src/webMain/                            # Entrada Web (main.kt)
```

### Backend (`serverApp`)

O backend é uma aplicação Kotlin/JVM independente. Seu código principal está em `serverApp/src/main/kotlin/org/greenhouse/`:

| Pasta | Responsabilidade |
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

As migrations Flyway ficam em `serverApp/src/main/resources/db/migration/`. A configuração da aplicação está em `serverApp/src/main/resources/application.properties`; os contratos OpenAPI ficam em `serverApp/src/main/resources/openapi/` e no arquivo `serverApp/src/main/resources/openapi.yaml`.


### Fluxo geral do Backend

```mermaid
flowchart LR
    A[Requisição HTTP] --> B[Controller]
    B --> C[Service]
    C --> D[Repository]
    D --> E[(PostgreSQL)]

    B <--> F[DTO]
    F <--> G[Mapper]
    G <--> H[Model]

    I[Security / JWT] -.-> B
    J[Flyway] -.-> E
```

O Flyway gerencia a evolução do schema e o Hibernate está configurado para validar o mapeamento (`ddl-auto=validate`), sem alterar o schema automaticamente.

### Frontend e código multiplataforma (`shared`)

O frontend usa **Compose Multiplatform**. A interface e o código que podem ser compartilhados ficam no módulo `shared`, enquanto cada aplicação tem seu próprio módulo de entrada.

Dentro de `shared/src/`, o código está dividido por source set:

| Source set | Responsabilidade |
|---|---|
| `commonMain` | Interface Compose compartilhada e código comum a várias plataformas |
| `androidMain` | Implementações específicas do Android |
| `iosMain` | Implementações específicas do iOS |
| `jvmMain` | Implementações para a plataforma JVM, usada pelo Desktop |
| `jsMain` e `wasmJsMain` | Implementações específicas dos targets Web |

A interface compartilhada está em `shared/src/commonMain/kotlin/org/greenhouse/`. Atualmente, inclui:

| Pasta/arquivo | Responsabilidade |
|---|---|
| `App.kt` | Raiz da interface: aplica o tema e gerencia a navegação local |
| `ui/screens/` | Telas e formulários de cadastro organizados por funcionalidade |
| `ui/screens/home/HomeScreen.kt` | Home, menu e opções de navegação |
| `ui/screens/{categoria,cliente,desconto,estoque,pedido,produto}/` | Formulários de cadastro disponíveis |
| `ui/screens/<funcionalidade>/model/` | Modelos dos formulários e dados de cadastro, quando aplicável |
| `ui/screens/<funcionalidade>/validation/` | Formatação e validação dos campos, quando aplicável |
| `ui/screens/<funcionalidade>/<Nome>Cadastro.kt` | Página Compose do formulário, quando implementada |
| `ui/theme/` | Cores, tipografia e configuração do tema |
| `shared/src/commonMain/composeResources/drawable/` | Imagens e ícones compartilhados pela interface |

Nas telas de cadastro que separam essas responsabilidades, `model/` e `validation/` ficam dentro da pasta da funcionalidade, junto à página do formulário. Essa organização não se aplica à Home, que é uma tela de navegação, nem deve ser presumida para telas que ainda não tenham formulário implementado.

Os testes também são organizados por source set em `shared/src/`: `commonTest`, `androidHostTest`, `iosTest`, `jvmTest` e `webTest`.

Os módulos de entrada das aplicações ficam fora de `shared`:

| Módulo | Responsabilidade |
|---|---|
| `androidApp` | Aplicação Android |
| `iosApp` | Projeto nativo iOS, aberto pelo Xcode |
| `desktopApp` | Aplicação Desktop para JVM |
| `webApp` | Aplicação Web |

Assim, as **camadas do frontend** estão distribuídas da seguinte forma:

| Camada | Pasta/Localização | Responsabilidade |
|---|---|---|
| Apresentação | `shared/src/commonMain/kotlin/org/greenhouse/ui/` | Telas e componentes da interface |
| Tema | `shared/src/commonMain/kotlin/org/greenhouse/ui/theme/` | Cores, tipografia e tema |
| Aplicação | `shared/src/commonMain/kotlin/org/greenhouse/App.kt` | Inicialização da interface e composição principal |
| Plataforma | `shared/src/{androidMain,iosMain,jvmMain,jsMain,wasmJsMain}/` | Implementações específicas de cada plataforma |

### Fluxo geral do Frontend

```mermaid
flowchart TD
    Plataforma[Módulo de entrada da plataforma] --> App[App compartilhado]
    App --> Tema[GreenhouseTheme envolve a interface]
    Tema --> Sessao{Sessão restaurada?}

    Sessao -->|Sim| Home[Home]
    Sessao -->|Não| Acesso[Boas-vindas e Login]
    Acesso -->|Autenticar| AuthVM[AuthViewModel]
    AuthVM --> AuthRepo[AuthRepositorioRemoto]
    AuthRepo <--> AuthAPI[API de autenticação]
    AuthVM -->|Login válido| GerenciadorSessao[AuthSessionManager]
    GerenciadorSessao --> Home

    Home --> Ajuda[Central de Ajuda]
    Home --> Confirmacao{Confirmar logout?}
    Confirmacao -->|Cancelar| Home
    Confirmacao -->|Confirmar| LimparSessao[Limpar sessão local]
    LimparSessao --> Acesso

    Home --> Destino{Opção do menu}
    Destino --> Catalogo[Catálogo]
    Catalogo --> Nav3[Navigation 3: listagens e formulários]
    Nav3 --> ViewModels[ViewModels e repositórios]
    Destino --> Telas[Telas dos demais módulos]
    Telas --> ViewModels
    ViewModels -->|Quando integrado| API[API REST]
    Telas -.-> Callbacks[Callbacks do App para alguns fluxos]
```

A Home envia a opção escolhida ao roteamento interno de `App.kt`. Categorias, Produtos, Descontos, Estoque, Funcionários, Fornecedores, Formas de pagamento e Compras são exibidos no `CatalogoScreen`, com navegação por módulos e acesso à listagem e ao formulário. Compras também mantém a tela de detalhes e as ações de recebimento e cancelamento. A autenticação usa a API e mantém a sessão por meio de `AuthSessionManager`; o logout pede confirmação e, quando confirmado, limpa a sessão local. As telas usam ViewModels e repositórios remotos quando a integração está implementada; callbacks do `App` continuam disponíveis para fluxos específicos.

<h2 align="start"> 
  <img src=".github/assets/icon_requisitos.png" width="25"/> 
  <b>Requisitos</b>
</h2>

- Git.
- JDK compatível com o Gradle do projeto (o workflow de CI utiliza JDK 17).
- Acesso a um banco PostgreSQL de desenvolvimento/teste para executar o backend e os testes de integração.
- Docker Desktop, somente para executar o backend pelo container local `runTest`.
- Android SDK e dispositivo/emulador para executar no Android.
- macOS e Xcode para compilar/executar o aplicativo iOS.

<h2 align="start"> 
  <img src=".github/assets/icon_instalacao.png" width="25"/> 
  <b>Instalação</b>
</h2>

Clone o repositório e entre na pasta:

```sh
git clone https://github.com/TheLovelace/Greenhouse.git
cd Greenhouse
```

Use os comandos da seção correspondente ao seu sistema: PowerShell no Windows ou Bash no macOS/Linux.

<h2 align="start"> 
  <img src=".github/assets/icon_banco_dados.png" width="25"/> 
  <b>Configuração local: Banco de dados e JWT</b>
</h2>

O backend precisa de `DATABASE_URL`, uma URL JDBC para PostgreSQL e usa `JWT_SECRET` como chave de assinatura dos tokens JWT. Use o banco de dados fornecido pela equipe e uma chave aleatória com pelo menos 32 bytes (vide `.env.test.local`). Os exemplos abaixo contêm apenas marcadores: substitua-os localmente. Nunca publique credenciais ou a chave real no README, no código-fonte ou em commits.

### Arquivo de exemplo de variáveis de ambiente

O arquivo [`.env.example`](.env.example) documenta as variáveis utilizadas pelo backend e pelos testes opcionais de MQTT e e-mail. Este é o conteúdo de referência:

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

# Servico de e-mail
MAIL_HOST=
MAIL_PORT=587
MAIL_USERNAME=
MAIL_PASSWORD=

# Alertas IoT
ALERTA_EMAIL_REMETENTE=
ALERTA_EMAIL_DESTINO=
```

Para criar o arquivo local usado pelos testes JVM e pelo container de teste, copie o exemplo para `.env.test.local` e preencha as credenciais localmente:

PowerShell (Windows):

```powershell
Copy-Item .env.example .env.test.local
```

Bash (macOS/Linux):

```bash
cp .env.example .env.test.local
```

`DATABASE_URL` e `JWT_SECRET` são necessários para iniciar o backend e executar os testes de integração. As variáveis MQTT e de e-mail podem permanecer vazias se esses serviços não forem utilizados; os testes específicos da fila IoT e de envio de e-mail exigem que sejam configuradas. Os valores vazios do exemplo são marcadores, não credenciais prontas para uso. O `.env.example` não é carregado automaticamente pelo `bootRun`: ao iniciar o backend diretamente, configure as variáveis no ambiente do terminal. As tasks de teste e `runTest` leem `.env.test.local`.

Para iniciar o backend diretamente com Gradle, configure as duas variáveis no terminal antes de executar `bootRun`.

PowerShell (Windows):

```powershell
$env:DATABASE_URL = "jdbc:postgresql://<host>:5432/<banco>?user=<usuario>&password=<senha>&sslmode=require&channel_binding=require"
$env:JWT_SECRET = "<chave-aleatoria-do-jwt>"
```

Bash (macOS/Linux):

```bash
export DATABASE_URL="jdbc:postgresql://<host>:5432/<banco>?user=<usuario>&password=<senha>&sslmode=require&channel_binding=require"
export JWT_SECRET="<chave-aleatoria-do-jwt>"
```

O Flyway aplica as migrations disponíveis na inicialização e o Hibernate valida o schema. Não execute contra produção para testes locais.

Para os testes JVM e para o container local de teste, crie `.env.test.local` na raiz com as duas variáveis abaixo. O arquivo é ignorado pelo Git; mantenha nele somente credenciais locais e não o compartilhe.

```env
DATABASE_URL=jdbc:postgresql://<host>:5432/<banco>?user=<usuario>&password=<senha>&sslmode=require&channel_binding=require
JWT_SECRET=<chave-aleatoria-do-jwt>
```

Substitua todos os marcadores por valores locais válidos e não use aspas no arquivo. O Gradle carrega esse arquivo para os testes do módulo `shared`; a task Docker `runTest` também o passa ao container via `--env-file`. O `bootRun` local não carrega esse arquivo automaticamente: configure as variáveis no terminal, como mostrado acima. O backend ainda possui um valor padrão de JWT no código; defina `JWT_SECRET` explicitamente para usar uma chave privada, sobretudo em ambientes compartilhados, de teste ou produção.

<h2 align="start"> 
  <img src=".github/assets/icon_execucao.png" width="25"/> 
  <b>Execução</b>
</h2>

Para configurar a placa, iniciar o backend com MQTT e conferir as leituras físicas, consulte o [guia do ESP32 da estufa 1](firmware/README.md).

### Backend local

Em um primeiro terminal, configure `DATABASE_URL` e `JWT_SECRET` conforme a seção anterior e inicie o backend:

PowerShell (Windows):

```powershell
.\gradlew.bat :serverApp:bootRun
```

Bash (macOS/Linux):

```bash
./gradlew :serverApp:bootRun
```

O backend inicia na porta `8080`. Mantenha esse terminal aberto enquanto usa o frontend.

### Backend em container de teste

Como alternativa, inicie o Docker Desktop e configure `.env.test.local` na raiz conforme a seção anterior. Em um terminal:

PowerShell (Windows):

```powershell
.\gradlew.bat --no-configuration-cache :serverApp:runTest
```

Bash (macOS/Linux):

```bash
./gradlew --no-configuration-cache :serverApp:runTest
```

A task constrói a imagem local e inicia o container mapeando a porta `8081` da máquina para a porta `8080` do container. Para pará-lo:

PowerShell (Windows):

```powershell
.\gradlew.bat :serverApp:stopTest
```

Bash (macOS/Linux):

```bash
./gradlew :serverApp:stopTest
```

O container expõe o backend em `http://localhost:8081`. Essa também é a porta padrão configurada nos clientes: `http://localhost:8081/api` (Android Emulator: `http://10.0.2.2:8081/api`). Para o backend iniciado por `bootRun`, que usa a porta `8080`, configure a URL correspondente antes de compilar/iniciar o cliente.

Para usar o container, as URLs padrão já apontam para a porta `8081`; os comandos abaixo podem ser usados para defini-las explicitamente:

PowerShell (Windows):

```powershell
$env:API_URL = "http://localhost:8081/api"
$env:API_URL_ANDROID = "http://10.0.2.2:8081/api"
```

Bash (macOS/Linux):

```bash
export API_URL="http://localhost:8081/api"
export API_URL_ANDROID="http://10.0.2.2:8081/api"
```

### Aplicações cliente

Em um segundo terminal, escolha o cliente que deseja executar. O comando inicia/builda apenas o frontend; o backend precisa estar rodando separadamente. Por padrão, os clientes apontam para `runTest` na porta `8081`. Se estiver usando `bootRun`, configure `API_URL` para `http://localhost:8080/api` e `API_URL_ANDROID` para `http://10.0.2.2:8080/api` no Android Emulator.

PowerShell (Windows):

```powershell
$env:API_URL = "http://localhost:8080/api"
$env:API_URL_ANDROID = "http://10.0.2.2:8080/api"
```

Bash (macOS/Linux):

```bash
export API_URL="http://localhost:8080/api"
export API_URL_ANDROID="http://10.0.2.2:8080/api"
```

PowerShell (Windows):

```powershell
# Web em modo de desenvolvimento
.\gradlew.bat devWeb

# Desktop
.\gradlew.bat devDesktop

# Instala o app Android debug em dispositivo ou emulador conectado
.\gradlew.bat devMobile
```

Bash (macOS/Linux):

```bash
# Web em modo de desenvolvimento
./gradlew devWeb

# Desktop
./gradlew devDesktop

# Instala o app Android debug em dispositivo ou emulador conectado
./gradlew devMobile
```

No Android Emulator, o endereço `10.0.2.2` aponta para o host da máquina. Em um dispositivo físico, configure `API_URL_ANDROID` com um endereço do host acessível pela rede local. As URLs são incorporadas ao código gerado pelo Gradle; se alterá-las, execute novamente o comando do cliente para recompilar.

Para iOS, abra `iosApp/iosApp.xcodeproj` no Xcode em um Mac e execute pelo Xcode.

### Demonstração em vídeo

O vídeo de apresentação da aplicação está disponibilizado no YouTube:

[![Demonstração Greenhouse 3min](https://img.shields.io/badge/DEMONSTRAÇÃO%203min-ASSISTIR%20VÍDEO-2E7D32?style=for-the-badge&logo=youtube&logoColor=white)](https://youtu.be/-uFIPkfv35Q)
[![Demonstração Greenhouse 5min](https://img.shields.io/badge/DEMONSTRAÇÃO%205min-ASSISTIR%20VÍDEO-2E7D32?style=for-the-badge&logo=youtube&logoColor=white)](https://youtu.be/fpcPsd4fr4A)
[![Plano de Testes](https://img.shields.io/badge/PLANO%20DE%20TESTES-ASSISTIR%20VÍDEO-2E7D32?style=for-the-badge&logo=youtube&logoColor=white)](https://youtu.be/B6qbX6iOMUo)

<h2 align="start"> 
  <img src=".github/assets/icon_doc_api.png" width="25"/> 
  <b>Acesso à API e ao Swagger</b>
</h2>

Com o backend local:

- **Swagger UI:** http://localhost:8080/swagger-ui/index.html
- **OpenAPI YAML:** http://localhost:8080/api/openapi.yaml
- **Status da API:** http://localhost:8080/api/status

Com o container de teste, use `http://localhost:8081` no lugar de `http://localhost:8080`.

As rotas de negócio exigem autenticação JWT. As rotas de login, status e documentação OpenAPI são públicas. Para testar os endpoints protegidos, autentique-se pelo endpoint de login e informe o token como `Bearer` no Swagger.

Com a aplicação da Greenhouse em execução, utilize as seguintes credenciais para login:

> 🔒 **Faça Login**
>
>**Login**: ghseed.admin
>
>**Senha**: admin.c0ntr0l3
>

<h2 align="start"> 
  <img src=".github/assets/icon_testes.png" width="25"/> 
  <b>Testes e qualidade</b>
</h2>

PowerShell (Windows):

```powershell
# Testes JVM, incluindo os testes de integração do backend
.\gradlew.bat testDesktop

# Testes Android host
.\gradlew.bat :shared:testAndroidHostTest

# Testes Web (JavaScript e Wasm)
.\gradlew.bat testWeb

# Verificação de formatação e lint
.\gradlew.bat lintCheck

# Validar a mensagem do último commit
.\gradlew.bat checkCommitMessage
```

Bash (macOS/Linux):

```bash
# Testes JVM, incluindo os testes de integração do backend
./gradlew testDesktop

# Testes Android host
./gradlew :shared:testAndroidHostTest

# Testes Web (JavaScript e Wasm)
./gradlew testWeb

# Verificação de formatação e lint
./gradlew lintCheck

# Validar a mensagem do último commit
./gradlew checkCommitMessage
```

Os testes de integração JVM dependem de `DATABASE_URL` para acessar o banco PostgreSQL. O workflow atual do CI fornece essa variável pelos secrets do GitHub; `JWT_SECRET` pode ser configurada separadamente quando for necessário usar uma chave de assinatura específica nos testes.

<h2 align="start"> 
  <img src=".github/assets/icon_software_license.png" width="25"/> 
  <b>Licença</b>
</h2>

O Greenhouse é um projeto proprietário disponibilizado publicamente para fins de estudo, consulta e avaliação de portfólio.
Seu código-fonte e demais materiais não podem ser utilizados comercialmente, modificados ou redistribuídos sem autorização prévia. Para mais informações, veja o arquivo de licença em **[LICENSE](LICENSE)**.

Desenvolvido por [Amanda][link-amanda], [Anahi][link-anahi], [Débora][link-debora], [Isabella][link-isabella], [Julia][link-julia] e [Luna][link-luna].

Todos os direitos reservados. © 2026 Lovelace.