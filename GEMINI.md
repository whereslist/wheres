# Contexto e Regras do Projeto

## Stack Técnica
- **Back-end:** Java 21 com Spring Boot.
- **Front-end:** Angular 21 com TypeScript.
- **Comunicação:** REST API seguindo o padrão JSON.

## Diretrizes de Back-end (Java/Spring)
1. **Arquitetura:** Siga o padrão Clean Architecture + SOLID.
2. **DTOs:** Sempre utilize DTOs para entrada e saída de dados; nunca exponha entidades JPA diretamente na Controller.
3. **Lombok:** Utilize anotações do Lombok (`@Data`, `@AllArgsConstructor`, `@Builder`) para reduzir código boilerplate.

## Diretrizes de Front-end (Angular)
1. **Componentização:** Prefira componentes "Standalone".
2. **Services:** Toda lógica de acesso a dados deve estar em Services, nunca nos Componentes.
3. **Tipagem:** Crie interfaces TypeScript que espelhem exatamente os DTOs do Java.

## Regras de "Pense-antes-de-Codar"
1. **Sincronia:** Se você alterar um campo em uma entidade Java, verifique se precisa atualizar o DTO e a interface TypeScript no Angular.
2. **Comandos de Teste:** 
   - Back-end: `./mvnw test`
   - Front-end: `ng test`
3. **Mensagens de Commit:** Use o padrão Conventional Commits (ex: `feat(api): add user endpoint`).

## Estrutura de Pastas Chave
- Java: `api/src/main/java/com/wheres/api/`
- Angular: `frontend/src/app/`