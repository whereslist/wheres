
<h1 align="center">
 
<img src="docs/img/WHERES.png" alt="Wheres" width="50%">

Wheres-List
</h1>

## Português-BR

### Sobre

O Wheres é uma plataforma abrangente que facilita a descoberta de lugares, pessoas, eventos, serviços, produtos e atividades. Além de fornecer informações detalhadas como endereços e formas de contato, o Wheres permite a troca de notícias em tempo real e conecta usuários a seus interesses.

### Objetivos
Conectar pessoas aos seus interesses, facilitando a descoberta de lugares, serviços, produtos, eventos e atividades de forma precisa e interativa.

### Status do projeto
MVP1 em progresso. [Ir para milestone do MVP1](https://github.com/WheresList/wheres-list/milestone/1)

### Este repositório
Neste repositório, você encontrará a versão atual do projeto List do Wheres (Ondes) no código e a documentação das histórias de usuário na forma de issues.

### Requisitos

#### Backend

| Nome                             | Versão   | Uso                           | Configuração                                        |
| -------------------------------- | -------- | ----------------------------- | --------------------------------------------------- |
| **Java**                         | 21 (LTS) | Linguagem de Programação      | [Setup](docs/SETUP.md)                              |
| **Maven**                        | 3.9.9    | Dependências                  | [Setup](docs/SETUP.md)                              |
| **Docker**                       | Última   | Container                     | [Site oficial](https://docs.docker.com/desktop/)    |

#### Frontend:

| Nome                             | Versão             | Uso                               | Configuração                                       |
| -------------------------------- | ------------------ | --------------------------------- | -------------------------------------------------- |
| **nvm**                          | Última             | Gerenciador de versões do Node    | [nvm](https://github.com/nvm-sh/nvm)               |
| **Node**                         | v18.19.0 até  LTS  | Somente para ter o npm            | Pelo nvm preferencialmente                         |
| **npm**                          | Compatível com Node| Gerenciador de pacotes            | Automático com nvm                                 |


- Para dúvidas de instalação de alguma das dependências, consulte [Setup](docs/SETUP.md).
- Para dúvidas da arquitetura, consulte [Arquitetura](docs/ARCHITECTURE.md.md)
- Para dúvidas de padrões, consulte [Padrões](docs/PATTERN.md)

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

1. Primeiro, interrompa qualquer processo que esteja usando os portos 8080, 6379, 5601, 9200 e 4200. Depois vá para a pasta `wheres-list/api` e digite o comando: 

```shell
docker-compose up -d --build
``` 

Isto irá gerar uma imagem do MySQL e do Redis.

Observação: Após gerar as imagens dos bancos, sempre que você precisar iniciar o projeto novamente, só precisa usar `docker-compose up -d`;

2. Após gerar as imagens no docker e com ele ainda rodando, será necessário copiar os certificados do Elasticsearch para a pasta do Java. Para isso, ainda na raiz `wheres-list/api`, digite o comando:

```shell
docker cp api_es01_1:/usr/share/elasticsearch/config/certs/ca/ca.crt src/main/resources/certificates
```

Observação: Pode ser que o Docker crie a imagem do es01 como api-es01-1, neste caso baste atualizar o comando acima usando api-es01-1 no lugar de api_es01_1.

3. Se necessário for, abra outro terminal e digite:

```shell
mvn clean install
```

Isso irá instalar todas as dependências do backend pela primeira vez.

3. Após instalar todas as dependências, pode ser que o servidor tenha sido encerrado. Se este for o caso, no mesmo terminal digite o comando:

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

1. Instale todas as dependências do frontend pela primeira vez com o comando:

```
npm install
```

2. Suba o frontend com o comando:

```
npm run start
```

### Políticas do Projeto

- Para ver como contribuir, consulte [O guia de contribuição](docs/CONTRIBUTING.md)