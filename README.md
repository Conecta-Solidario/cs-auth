# CS Auth - CRUD de Usuários

Serviço de CRUD de usuários para o projeto Conecta Solidário.

## Tecnologias

- Java 17
- Spring Boot 3.2.0
- PostgreSQL
- OpenAPI Generator 7.2.0
- Lombok
- JPA/Hibernate

## Estrutura do Projeto

```
cs-auth/
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   └── br/edu/faculdade/cs/auth/
│   │   │       ├── api/              # Interfaces geradas pelo OpenAPI
│   │   │       ├── model/            # Modelos gerados pelo OpenAPI
│   │   │       ├── controller/      # Implementação dos controllers
│   │   │       ├── service/         # Lógica de negócio
│   │   │       ├── repository/      # Repositórios JPA
│   │   │       ├── entity/         # Entidades JPA
│   │   │       └── config/         # Configurações
│   │   └── resources/
│   │       ├── api.yml              # Especificação OpenAPI
│   │       ├── templates/          # Templates Mustache
│   │       │   ├── api.mustache
│   │       │   ├── model.mustache
│   │       │   ├── pojo.mustache
│   │       │   └── generatedAnnotation.mustache
│   │       └── application.properties
└── pom.xml
```

## Configuração

### PostgreSQL

1. Crie o banco de dados:
```sql
CREATE DATABASE conecta_solidario;
```

2. Configure as credenciais no `application.properties`:
```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/conecta_solidario
spring.datasource.username=postgres
spring.datasource.password=postgres
```

### Gerando Código com OpenAPI Generator

Para gerar as interfaces e modelos a partir do `api.yml`:

```bash
mvn clean compile
```

O OpenAPI Generator irá:
- Gerar interfaces em `br.edu.faculdade.cs.auth.api`
- Gerar modelos em `br.edu.faculdade.cs.auth.model`

Os templates Mustache personalizados garantem que:
- `api.mustache`: Gera interfaces de API
- `pojo.mustache`: Gera DTOs (POJOs) para request/response
- `model.mustache`: Gera entidades JPA (se necessário)

## Endpoints

- `GET /api/usuarios` - Lista todos os usuários
- `GET /api/usuarios/{id}` - Busca usuário por ID
- `POST /api/usuarios` - Cria novo usuário
- `PUT /api/usuarios/{id}` - Atualiza usuário
- `DELETE /api/usuarios/{id}` - Remove usuário

## Executando

**Importante:** Este projeto requer Java 17 ou superior. O Maven deve estar configurado para usar Java 21.

### Usando o script helper (recomendado)

```bash
./mvnw.sh clean compile
./mvnw.sh spring-boot:run
```

### Configurando Java manualmente

Se não usar o script, configure o JAVA_HOME:

```bash
export JAVA_HOME=$(/usr/libexec/java_home -v 21)
mvn -s .mvn/settings.xml clean compile
mvn -s .mvn/settings.xml spring-boot:run
```

A API estará disponível em `http://localhost:8081/api`

**Nota:** O arquivo `.mvn/settings.xml` foi criado para usar o Maven Central em vez dos repositórios corporativos configurados no `settings.xml` global do Maven.

## Observações

- Este serviço é **apenas CRUD de usuários**
- Autenticação, JWT e regras de negócio complexas ficam no `cs-auth-orch`
- As senhas são armazenadas em texto plano (não é responsabilidade deste serviço fazer hash)
- O serviço orchestra (`cs-auth-orch`) deve chamar este serviço para operações CRUD