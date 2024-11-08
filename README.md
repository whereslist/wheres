
<h1 align="center">
 
<img src="https://github.com/user-attachments/assets/b50ed1d8-8452-46fd-8384-da34b09d3bba" alt="WHERESlogo" width="50%"/>

Wheres - List
</h1>

## Português-BR

### Sobre

O Wheres é uma plataforma abrangente que facilita a descoberta de lugares, pessoas, eventos, serviços, produtos e atividades. Além de fornecer informações detalhadas como endereços e formas de contato, o Wheres permite a troca de notícias em tempo real e conecta usuários a seus interesses.

### Objetivos
Conectar pessoas aos seus interesses, facilitando a descoberta de lugares, serviços, produtos, eventos e atividades de forma precisa e dinâmica.
### Status do projeto
MVP1 em progresso. [Ir para milestone do MVP1](https://github.com/WheresList/wheres-list/milestone/1)

### Este repositório
Neste repositório, você encontrará a versão atual do projeto List do Wheres (Ondes) no código e a documentação das histórias de usuário na forma de issues.

### Tecnologias

#### Backend

| Nome                             | Versão   | Uso                           | Configuração                             |
| -------------------------------- | -------- | ----------------------------- | ---------------------------------------- |
| **Java**                         | 21 (LTS) | Linguagem                     | [Setup](doc/setup.md)                    |
| **Spring Boot**                  | 3.3.2    | Framework web                 | Automática                               |
| **Maven**                        | 3.9.9    | Dependências                  | [Setup](doc/setup.md)                    |
| **MySQL**                        | 8.1.0    | Banco de dados relacional     | Automática                               |
| **Redis**                        | 7.2.2    | Banco de dados cache          | Automática                               |
| **Elasticsearch**                | 8.0      | Banco de dados não-relacional | Automática                               |
| **H2**                           | -        | Banco de dados de desenvolvimento | Automática                           |
| **Lombok**                       | -        | Código boilerplate            | Automática                               |
| **Open API Swagger**             | -        | Documentação                  | Automática                               |
| **Jakarta Persistence API (JPA)**| -        | Conexão com banco de dados    | Automática                               |
| **Jakarta Bean Validation**      | -        | Validação das requisições     | Automática                               |
| **Jackson**                      | -        | Controle do JSON              | Automática                               |
| **AWS**                          | -        | Nuvem                         | -                                        |
| **Docker**                       | -        | Imagem, container             | [Site oficial](https://docs.docker.com/desktop/)   |

#### Frontend:

| Nome                 | Versão                      | Uso                           | Configuração                        |
| -------------------- | --------------------------- | ----------------------------- | ----------------------------------- |
| **Angular**          | 18.2.8 (Última)             | Framework web                 | Automática                          |
| **Angular Material** | Mesma que versão do Angular | Biblioteca                    | Automática                          |
| **TypeScript**       | 5.4 ou superior             | Linguagem                     | Automática                          |
| **nvm**              | Última                      | Gerenciador de versões do Node | [nvm](https://github.com/nvm-sh/nvm) |
| **Node**             | v18.19.0 até  LTS           | Somente para ter o npm        | **Pelo nvm** ou [Site oficial](https://nodejs.org) |
| **npm**              | Compatível com Node         | Gerenciador de pacotes        | Automático com nvm                 |
| **HTML**             | 5                           | Estrutura                     | Automática                          |
| **CSS**              | 3                           | Estilo                        | Automática                          |
| **SCSS**             | -                           | Estilo                        | Automática                          |

Para dúvidas de instalação de alguma das tecnologias, consulte [Setup](doc/setup.md).

#### Rotas principais:

**Documentação da API:**
http://localhost:8080/swagger-ui/index.html

**API:**
http://localhost:8080/api

**Banco de desenvolvimento:**
http://localhost:8080/h2-console

**Elasticsearch:**
https://localhost:9200

**Kibana (não utilizado ainda):**
http://localhost:5601

**Frontend:**
http://localhost:4200

### Como subir o backend pela primeira vez (Linux OS) 

Você também pode seguir estes mesmos passos para Windows usando o WSL.

Leia atentamente:

1. Primeiro, interrompa qualquer processo que esteja usando os portos 8080, 6379, 5601, 9200 e 4200. Depois vá para a pasta `wheres-list/api` e digite o comando: `docker-compose up -d --build`. Isto irá gerar uma imagem do MySQL e do Redis.
   
Observação: Após gerar as imagens dos bancos, sempre que você precisar iniciar o projeto novamente, só precisa usar `docker-compose up -d`;

2. Após gerar as imagens no docker e com ele ainda rodando, será necessário copiar os certificados do Elasticsearch para a pasta do Java. Para isso, ainda na raiz `wheres-list/api`, digite o comando:

```shell
docker cp api_es01_1:/usr/share/elasticsearch/config/certs/ca/ca.crt src/main/resources/
```

2. Abra outro terminal, se necessário, e digite:

```shell
mvn clean install
```

3. Isso irá instalar todas as dependências do backend pela primeira vez.

4. Após instalar todas as dependências, pode ser que o servidor tenha sido encerrado. Se este for o caso, no mesmo terminal digite o comando:

```shell
mvn clean spring-boot:run
```

Isso irá iniciar o servidor backend.

Pronto, o servidor já está rodando.

### Como subir o backend nas próximas vezes (Linux OS) 

Para subir o backend nas pŕoximas vezes, basta iniciar as imagens no docker pelo Docker Desktop e, na pasta  `wheres-list/api` do terminal, digitar o comando:

```shell
mvn clean spring-boot:run
```

Apenas garanta que você não tenha nenhum serviço usando os portos 8080, 6379, 5601, 9200 e 4200. 
### Como subir o frontend (Linux OS) 

Para subir o frontend, em outro terminal vá para a pasta `wheres-list/frontend` e:

1. Instale todas as dependências do frontend pela primeira vez com o comando `npm install`;
2. Suba o frontend com o comando `npm run start`.

### Estrutura da Arquitetura: Clean Architecture

#### Introdução

Clean Architecture é um conceito arquitetônico criado por Robert C. Martin (Uncle Bob), que visa proporcionar um design de software que é independente de frameworks, testável e de fácil manutenção. O objetivo é criar sistemas que possam se adaptar facilmente a novas demandas e tecnologias, mantendo a integridade do código ao longo do tempo.

#### Princípios da Clean Architecture

1. **Separação de Preocupações**: A Clean Architecture promove a separação de responsabilidades, onde cada parte do sistema tem uma função claramente definida. Isso facilita a compreensão, teste e manutenção do código.

2. **Dependências Direcionais**: As dependências no sistema devem fluir de fora para dentro. Isso significa que as camadas mais internas (domínio) não devem depender das camadas externas (apresentação, infraestrutura). As camadas externas podem depender das internas, mas não o contrário.

3. **Independência de Frameworks**: O design da arquitetura não deve ser dependente de nenhum framework específico. Isso permite que você mude de framework sem afetar a lógica de negócios do sistema.

4. **Testabilidade**: A arquitetura deve ser projetada de forma que cada parte do sistema possa ser testada de maneira isolada, facilitando a criação de testes unitários e de integração.

5. **Independência de Interface do Usuário**: A interface do usuário deve ser separada da lógica de negócios, permitindo que diferentes interfaces (web, mobile, etc.) utilizem a mesma lógica de negócios sem modificações.

#### Estrutura da Clean Architecture

A Clean Architecture é frequentemente representada por círculos concêntricos, onde cada camada tem uma responsabilidade específica. A estrutura típica é a seguinte:

<img src="doc/img/clean_architecture.jpg" alt="clean architecture" width="100%">

#### Camadas

- **Interface do Usuário**: A camada mais externa, que inclui todos os elementos visíveis para o usuário, como páginas da web e aplicativos móveis. Essa camada se comunica com a camada de Casos de Uso.

- **Casos de Uso**: Esta camada contém a lógica de aplicação, que orquestra a interação entre a interface do usuário e o domínio. Ela é responsável por executar as operações do sistema, utilizando as regras de negócio definidas no domínio.

- **Domínio**: A camada central que contém as entidades e as regras de negócio. Esta camada não deve ter conhecimento de nenhuma outra camada externa, mantendo a lógica de negócio isolada.

- **Adapters/Ports**: Interfaces que definem como as camadas externas interagem com as camadas internas. Os adaptadores implementam essas interfaces, permitindo que as camadas externas se comuniquem com a lógica de negócios sem acoplamento direto.

- **Infraestrutura**: A camada mais externa, que inclui implementações específicas de tecnologia, como bancos de dados, serviços de rede e outras dependências externas. Esta camada pode depender de todas as camadas internas, mas não deve influenciar as camadas internas.

### Estrutura de Pacotes: Package by Feature

#### Introdução

Este documento descreve a estrutura de pacotes utilizada no projeto, seguindo o padrão Package by Feature. Essa abordagem visa organizar o código de forma a facilitar a manutenção, escalabilidade e entendimento do sistema.

#### Estrutura de Pacotes do backend: Boundary-Control-Entity (BCE)

A estrutura de pacotes está organizada por funcionalidade, onde cada funcionalidade (feature) tem seus componentes agrupados em três camadas: Boundary, Control e Entity.

```css
└── [feature-name]/
    ├── boundary/
    ├── control/
    └── entity/
```

##### Descrição das Camadas

- **Boundary (Limite)**: Esta camada é responsável pela interação do sistema com o mundo externo, como interfaces de usuário e APIs. Ela lida com a entrada e saída de dados, garantindo que as informações recebidas estejam validadas antes de serem processadas.

- **Control (Controle)**: A camada de controle gerencia a lógica de negócios do aplicativo. Ela atua como intermediária entre as camadas de Boundary e Entity, coordenando a execução das operações e interagindo com os repositórios para persistência de dados.

- **Entity (Entidade)**: Esta camada contém as classes que representam os modelos de dados do sistema, encapsulando tanto os atributos quanto os comportamentos associados às entidades. Aqui, também são implementadas regras de validação específicas de cada entidade.

##### Exemplo de Estrutura de Pacotes

Aqui está um exemplo de como a estrutura de pacotes pode ser implementada para uma feature chamada `Account`:

```css
account/
│
├── boundary/
│   ├── AccountController.java         # Controlador para gerenciar requisições relacionadas a contas
│   ├── AccountRequestDTO.java         # DTO para entrada de dados de conta
│   ├── AccountResponseDTO.java        # DTO para saída de dados de conta
│   └── AccountService.java            # Interface de serviço para operações de conta
│
├── control/
│   ├── AccountServiceImpl.java         # Implementação do serviço de conta
│   └── AccountRepository.java          # Repositório para acesso a dados de conta
│
└── entity/
    ├── Account.java                    # Classe que representa a entidade Account
    └── Role.java                       # Enum que representa os papéis do usuário
```

#### Estrutura de Pacotes do frontend: RxJs

A estrutura de pacotes está organizada por funcionalidade, onde cada funcionalidade (feature) tem seus componentes agrupados em três camadas: Data Access, Feature e UI.

```css
└── [feature-name]/
    ├── data-access/
    ├── feature/
    └── ui/
```

##### Descrição das Camadas

- **data-access**: Contém serviços e modelos que interagem diretamente com APIs ou fontes de dados. Essa camada é responsável por gerenciar a comunicação com o backend, encapsulando a lógica de acesso a dados.

- **feature**: Contém componentes que são específicos de cada funcionalidade do sistema.

- **ui**: Contém componentes reutilizáveis e layouts que podem ser utilizados em diversas partes do aplicativo. Essa camada é responsável pela apresentação visual e pela interface do usuário.

### Estrutura do código: Princípios SOLID

Os princípios SOLID são cinco princípios fundamentais que visam facilitar o design e a manutenção de sistemas de software. Abaixo, explicamos como cada um desses princípios é aplicado em nossa estrutura:

- **S - Single Responsibility Principle (SRP)**: Princípio da Responsabilidade Única: Uma classe deve ter uma única razão para mudar, ou seja, deve ter apenas uma responsabilidade.

- **O - Open/Closed Principle (OCP)**: Princípio Aberto/Fechado: As classes devem ser abertas para extensão, mas fechadas para modificação.

- **L - Liskov Substitution Principle (LSP)**: Princípio da Substituição de Liskov: As subclasses devem ser substituíveis por suas classes base.

- **I - Interface Segregation Principle (ISP)**: Princípio da Segregação de Interfaces: Os clientes não devem ser forçados a depender de interfaces que não utilizam.

- **D - Dependency Inversion Principle (DIP)**: Princípio da Inversão de Dependência: Dependências devem ser de abstrações, não de implementações.

