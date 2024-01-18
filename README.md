
<h1 align="center">
 
<img src="WHERESlogo.png" alt="WheresInc" width="100%">

Wheres List
</h1>

### Status do projeto (Português-BR)
MVP1 em progresso.

### Este repositório
Neste repositório, você encontrará a versão atual da Wheres List (Lista de Ondes) no código e a documentação das histórias de usuário na forma de issues.

### Como subir o backend (Linux OS) 

Você também pode seguir estes mesmos passos para Windows usando o WSL.

Leia atentamente:

1. Primeiro, interrompa qualquer processo que esteja usando os portos 8080 e 6379. Depois vá para a pasta `wheres-list/api` e rode o comando: `docker-compose up --build`. Isto irá gerar uma imagem do MySQL e do Redis.
   
Observação: Após gerar as imagens do bancos, sempre que você precisar iniciar o projeto novamente, só precisa usar `docker-compose up`;

2. Abra outro terminal e rode: `mvn clean install`. Isso irá instalar todas as dependências do projeto pela primeira vez.

3. Após instalar todas as dependências, pode ser que o servidor tenha sido encerrado. Se isto for o caso, no mesmo terminal rode o comando: `mvn clean spring-boot:run`. Isso irá iniciar o servidor backend.

Pronto, o servidor já está rodando.
