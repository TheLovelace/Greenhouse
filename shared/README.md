# Greenhouse - Frontend

Documentação do frontend multiplataforma do Greenhouse. As aplicações cliente usam este módulo e compartilham interface e lógica sempre que possível.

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

O frontend fornece as aplicações Android, iOS, Desktop e Web, compartilhando interface por meio do Compose Multiplatform. Ele se comunica com o backend por uma API REST; consulte [serverApp/README.md](../serverApp/README.md) para sua configuração e execução.

### Objetivos de Desenvolvimento Sustentável (ODS)

O Greenhouse busca contribuir para os Objetivos de Desenvolvimento Sustentável da ONU por meio da digitalização e do aprimoramento da gestão de floriculturas.

- **ODS 12 — Consumo e produção responsáveis:** apoio ao controle de estoque e às condições de conservação das plantas, contribuindo para a redução de perdas e desperdícios.
- **ODS 9 — Indústria, inovação e infraestrutura:** utilização de tecnologias digitais e IoT para modernizar o gerenciamento e o monitoramento das plantas.
- **ODS 8 — Trabalho decente e crescimento econômico:** organização dos processos comerciais e operacionais, incluindo vendas, compras, fornecedores e estoque.

## Tecnologias

- Kotlin e Gradle
- Kotlin Multiplatform e Compose Multiplatform
- Material 3 para componentes de interface
- Ktor Client para comunicação HTTP com a API
- Navigation 3 para navegação nas aplicações
- Android, iOS, Desktop (JVM), JavaScript e Kotlin/Wasm como targets cliente
- OpenAPI/Swagger para consultar os contratos e endpoints do backend

## Arquitetura do frontend

O módulo `shared` contém a interface Compose e o código multiplataforma. Os módulos `androidApp`, `iosApp`, `desktopApp` e `webApp` fornecem os pontos de entrada das aplicações.

```text
shared/
└── src/
    ├── commonMain/
    │   ├── kotlin/org/greenhouse/
    │   │   ├── App.kt                         # Composição principal e roteamento local
    │   │   ├── app/
    │   │   │   ├── model/                     # Modelos compartilhados
    │   │   │   ├── repository/                # Comunicação com APIs e armazenamento
    │   │   │   └── viewmodel/                 # Estado e lógica de apresentação
    │   │   └── ui/
    │   │       ├── components/                # Componentes reutilizáveis
    │   │       ├── navigation/                # Rotas e navegação
    │   │       ├── screens/                   # Telas organizadas por funcionalidade
    │   │       └── theme/                     # Cores, tipografia e tema
    │   └── composeResources/drawable/         # Imagens e ícones compartilhados
    ├── androidMain/                           # Implementações Android
    ├── iosMain/                               # Implementações iOS
    ├── jvmMain/                               # Implementações Desktop/JVM
    ├── jsMain/                                # Implementações Web/JavaScript
    ├── wasmJsMain/                            # Implementações WebAssembly
    ├── commonTest/                            # Testes compartilhados
    ├── androidHostTest/                       # Testes Android executados na JVM
    ├── iosTest/                               # Testes do target iOS
    ├── jvmTest/                               # Testes JVM; também contém testes integrados do backend
    └── webTest/                               # Testes Web

androidApp/                                    # Entrada da aplicação Android
iosApp/                                        # Projeto nativo iOS, aberto pelo Xcode
desktopApp/                                    # Entrada da aplicação Desktop
webApp/                                        # Entrada da aplicação Web
```

O código de interface e de aplicação compartilhado fica em `shared/src/commonMain/kotlin/org/greenhouse/`. Telas, modelos de formulário e validações são organizados por funcionalidade quando aplicável. As dependências ou APIs específicas de uma plataforma ficam no source set correspondente.

Fluxo geral:

```mermaid
flowchart TD
    Plataforma[Módulo de entrada da plataforma] --> App[App compartilhado]
    App --> Tema[GreenhouseTheme]
    Tema --> Sessao{Sessão restaurada?}
    Sessao -->|Sim| Home[Home]
    Sessao -->|Não| Acesso[Boas-vindas e Login]
    Acesso --> AuthVM[AuthViewModel]
    AuthVM --> AuthRepo[AuthRepositorioRemoto]
    AuthRepo <--> API[API REST]
    AuthVM -->|Login válido| SessaoManager[AuthSessionManager]
    SessaoManager --> Home
    Home --> Destino{Opção do menu}
    Destino --> Catalogo[Catálogo e módulos]
    Destino --> Telas[Telas de outros fluxos]
    Catalogo --> ViewModels[ViewModels e repositórios]
    Telas --> ViewModels
    ViewModels --> API
```

A Home encaminha as opções ao roteamento interno de `App.kt`. Categorias, Produtos, Descontos, Estoque, Funcionários, Fornecedores, Formas de pagamento e Compras são exibidos no catálogo com navegação entre listagens e formulários. Compras também mantém a tela de detalhes e as ações de recebimento e cancelamento. A autenticação usa a API e mantém a sessão por meio de `AuthSessionManager`; o logout pede confirmação e, quando confirmado, limpa a sessão local. As telas usam ViewModels e repositórios remotos quando a integração está implementada; callbacks do `App` continuam disponíveis para fluxos específicos.

## Requisitos

- Git
- JDK compatível com o Gradle do projeto (o workflow de CI utiliza JDK 17)
- Backend Greenhouse em execução e acessível pela aplicação
- Android SDK e dispositivo/emulador para executar no Android
- macOS e Xcode para compilar/executar o aplicativo iOS

## Instalação e configuração

Clone o repositório e entre na raiz:

```sh
git clone https://github.com/TheLovelace/Greenhouse.git
cd Greenhouse
```

Os comandos Gradle deste guia devem ser executados na raiz do repositório, pois os módulos cliente fazem parte do build multiprojeto.

O frontend não requer credenciais de banco de dados. Ele precisa que o backend esteja em execução e que a URL da API esteja configurada antes de compilar ou iniciar o cliente. Por padrão, os clientes apontam para o backend em container na porta `8081`:

- `API_URL`: URL da API para Desktop e Web; padrão `http://localhost:8081/api`.
- `API_URL_ANDROID`: URL da API para Android; padrão `http://10.0.2.2:8081/api`, endereço usado pelo emulador Android para acessar o host.

Se estiver usando o backend local via `bootRun`, a porta padrão é `8080`.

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

Em dispositivo Android físico, use em `API_URL_ANDROID` um endereço do computador acessível pela rede local. As URLs são incorporadas ao código gerado pelo Gradle; se alterá-las, execute novamente a task do cliente para recompilar.

Para iniciar o backend e configurar seu banco, consulte [serverApp/README.md](../serverApp/README.md).

## Execução

Com o backend ativo, execute o cliente desejado a partir da raiz do repositório.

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

Para iOS, abra `iosApp/iosApp.xcodeproj` no Xcode em um Mac e execute pelo Xcode.

### Acesso à API

A aplicação cliente consome os endpoints do backend. Para explorar a API, use o Swagger:

- Backend local: `http://localhost:8080/swagger-ui/index.html`
- Backend no container de teste: `http://localhost:8081/swagger-ui/index.html`

As rotas de negócio exigem autenticação JWT. Consulte [serverApp/README.md](../serverApp/README.md) para detalhes de execução e autenticação.

### Demonstração em vídeo

[![Demonstração Greenhouse](https://img.shields.io/badge/DEMONSTRAÇÃO-ASSISTIR%20VÍDEO-2E7D32?style=for-the-badge&logo=youtube&logoColor=white)](https://youtu.be/-uFIPkfv35Q)
[![Plano de Testes](https://img.shields.io/badge/PLANO%20DE%20TESTES-ASSISTIR%20VÍDEO-2E7D32?style=for-the-badge&logo=youtube&logoColor=white)](https://youtu.be/B6qbX6iOMUo)

## Testes e qualidade

Execute os comandos na raiz do repositório.

PowerShell (Windows):

```powershell
# Testes JVM, incluindo testes integrados do backend
.\gradlew.bat testDesktop

# Testes Android host
.\gradlew.bat :shared:testAndroidHostTest

# Testes Web (JavaScript e Wasm)
.\gradlew.bat testWeb

# Verificação de formatação e lint
.\gradlew.bat lintCheck
```

Bash (macOS/Linux):

```bash
# Testes JVM, incluindo testes integrados do backend
./gradlew testDesktop

# Testes Android host
./gradlew :shared:testAndroidHostTest

# Testes Web (JavaScript e Wasm)
./gradlew testWeb

# Verificação de formatação e lint
./gradlew lintCheck
```

Os testes JVM integrados dependem de `DATABASE_URL` para acessar o PostgreSQL. O workflow de CI fornece essa variável pelos secrets do GitHub.

## Licença

O Greenhouse é um projeto proprietário disponibilizado publicamente para fins de estudo, consulta e avaliação de portfólio. Seu código-fonte e demais materiais não podem ser utilizados comercialmente, modificados ou redistribuídos sem autorização prévia. Para mais informações, veja [LICENSE](../LICENSE).

Desenvolvido por Amanda, Anahi, Débora, Isabella, Julia e Luna. Todos os direitos reservados. © 2026 Lovelace.
