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

<img src="docs/img/clean_architecture.jpg" alt="clean architecture" width="100%">

#### Camadas

- **Interface do Usuário**: A camada mais externa, que inclui todos os elementos visíveis para o usuário, como páginas da web e aplicativos móveis. Essa camada se comunica com a camada de Casos de Uso.

- **Casos de Uso**: Esta camada contém a lógica de aplicação, que orquestra a interação entre a interface do usuário e o domínio. Ela é responsável por executar as operações do sistema, utilizando as regras de negócio definidas no domínio.

- **Domínio**: A camada central que contém as entidades e as regras de negócio. Esta camada não deve ter conhecimento de nenhuma outra camada externa, mantendo a lógica de negócio isolada.

- **Adapters/Ports**: Interfaces que definem como as camadas externas interagem com as camadas internas. Os adaptadores implementam essas interfaces, permitindo que as camadas externas se comuniquem com a lógica de negócios sem acoplamento direto.

- **Infraestrutura**: A camada mais externa, que inclui implementações específicas de tecnologia, como bancos de dados, serviços de rede e outras dependências externas. Esta camada pode depender de todas as camadas internas, mas não deve influenciar as camadas internas.
