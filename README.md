
<h1 align="center">
 
<img src="docs/img/WHERES.png" alt="Wheres" width="50%">

Wheres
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
- Para dúvidas da arquitetura, consulte [Arquitetura](docs/ARCHITECTURE.md)
- Para dúvidas de padrões, consulte [Padrões](docs/PATTERN.md)

### Como rodar o projeto em ambiente de desenvolvimento

#### Pré-requisitos

- Docker e Docker Compose instalados.
- Portas 8080, 4200, 9200 e 6379 livres.
- Arquivo .env configurado (já fornecido no repositório).

#### Subir todos os serviços (backend, frontend, redis e elasticsearch)

Na raiz do projeto, execute:

```
docker-compose up -d --build
```

Isso irá:

- Subir o backend (Spring Boot) em http://localhost:8080
- Subir o frontend (Angular) em http://localhost:4200
- Subir o Elasticsearch em http://localhost:9200
- Subir o Redis em localhost:6379

Use `--build` apenas na primeira vez ou quando houver mudanças nos Dockerfiles.

#### Acessos úteis

- Swagger (API docs): http://localhost:8080/swagger-ui/index.html
- Console H2 (banco em memória): http://localhost:8080/h2-console
- Frontend (Angular app): http://localhost:4200

### ⚠️ Observação:
Este guia é apenas para ambiente de desenvolvimento. O processo de deploy em produção é restrito aos mantenedores.

### Políticas do Projeto

- Para ver como contribuir, consulte [O guia de contribuição](docs/CONTRIBUTING.md)
