
<h1 align="center">
 
<img src="WHERESlogo.png" alt="WheresInc" width="100%">

Wheres List
</h1>

### Project status
In progress.

### Este repositório (Português-BR)
Neste repositório, você encontrará a versão atual da Wheres List (Lista de Ondes) no código e a documentação das histórias de usuário na forma de issues.

### Como subir o backend (Linux OS) (Português-BR)

Leia atentamente:

1. Vá para a pasta wheres-list-backend e rode o comando: `docker-compose up --build`. Isto irá gerar uma imagem do Redis.
   
Observação: Após gerar a imagem do Redis, sempre que você precisar iniciar (caso tenha fechado) o projeto, só precisa usar `docker-compose up`;

2. Abra outra janela do terminal e rode: `mvn clean install`. Isso irá instalar todas as dependências do projeto pela primeira vez.

3. Na mesma janela, caso a aplicação não esteja rodando, digite o comando: `mvn clean spring-boot:run`. Isso vai iniciar o backend.

Pronto, o servidor já está rodando.
