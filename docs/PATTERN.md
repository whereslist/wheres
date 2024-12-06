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
