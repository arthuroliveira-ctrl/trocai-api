# Trocaí API

![CI](https://github.com/arthuroliveira-ctrl/trocai-api/actions/workflows/ci.yml/badge.svg)
![Java](https://img.shields.io/badge/Java-21-1A2B4C?style=flat-square&logo=openjdk)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-4-E85D44?style=flat-square&logo=springboot&logoColor=white)

**API REST do [Trocaí](https://github.com/arthuroliveira-ctrl/trocai)**, o marketplace onde estudantes do Centro Universitário Dom Helder Câmara trocam, vendem e doam livros e materiais de estudo. O front-end nasceu num trabalho de faculdade; esta API é o back-end dele.

🇺🇸 [English below](#english)

## O que já funciona

| Método | Rota | Login? | O que faz |
|---|---|---|---|
| `POST` | `/auth/cadastro` | não | Cria a conta do estudante |
| `POST` | `/auth/login` | não | Devolve um token JWT válido por 2 horas |
| `GET` | `/anuncios` | não | Lista anúncios. Filtros opcionais: `?tipo=TROCA\|VENDA\|DOACAO` e `?busca=livro` |
| `GET` | `/anuncios/{id}` | não | Detalhe de um anúncio |
| `POST` | `/anuncios` | sim | Cria um anúncio em nome de quem está logado |
| `PUT` | `/anuncios/{id}` | sim, dono | Edita um anúncio |
| `DELETE` | `/anuncios/{id}` | sim, dono | Remove um anúncio |

Nas rotas com login, envie o cabeçalho `Authorization: Bearer <token>`. No Swagger, use o botão **Authorize**.

Documentação interativa (Swagger) em **`/docs`** com a aplicação rodando.

Exemplo de criação:

```json
POST /anuncios
{ "titulo": "Livro Cálculo I", "descricao": "Stewart, 8ª edição", "tipo": "VENDA", "precoCentavos": 4500 }
```

## Decisões de projeto

- **Autenticação stateless com JWT** (Spring Security + OAuth2 Resource Server, HS256). O token carrega o id do estudante; a API não guarda sessão.
- **Senha com BCrypt**, nunca em texto puro. O login devolve a mesma mensagem para e-mail inexistente e senha errada, para não revelar quem tem conta.
- **Só o dono edita ou remove** o próprio anúncio (403 para os outros).

- **Dinheiro em centavos, como inteiro.** R$ 45,00 é `4500`. Nada de `double` para valor monetário.
- **Regra de preço em duas camadas:** só anúncio de venda tem preço. O serviço valida e o banco garante com uma `CHECK constraint`.
- **Banco versionado com Flyway.** O Hibernate só valida o esquema (`ddl-auto=validate`), nunca altera tabela sozinho.
- **Erros no padrão RFC 9457** (`application/problem+json`): 400 para dados inválidos, 404 para anúncio inexistente, 422 para regra de negócio.
- **DTOs com `record`**: a entidade JPA nunca sai pela API.

## Tecnologias

Java 21 · Spring Boot 4 · Spring Security + JWT · Spring Data JPA · Bean Validation · PostgreSQL 16 · Flyway · springdoc-openapi (Swagger) · JUnit 5 + MockMvc + H2 · Docker Compose · GitHub Actions

## Como rodar

Pré-requisitos: Java 21 e Docker.

```bash
git clone https://github.com/arthuroliveira-ctrl/trocai-api.git
cd trocai-api
docker compose up -d      # sobe o PostgreSQL
./mvnw spring-boot:run    # sobe a API em http://localhost:8080
```

Abra http://localhost:8080/docs para testar as rotas pelo navegador.

> Em produção, defina a variável `JWT_SEGREDO` com pelo menos 32 caracteres aleatórios. O valor padrão do `application.properties` serve só para desenvolvimento.

### Testes

```bash
./mvnw test
```

Os testes sobem a aplicação inteira com um banco H2 em memória e testam a API de ponta a ponta. Rodam também a cada push, no GitHub Actions.

## Estrutura

```
src/main/java/br/com/trocai/api/
├── anuncio/     # entidade, repositório, serviço, controller e DTOs de anúncios
├── estudante/   # entidade e repositório de estudantes
├── seguranca/   # cadastro, login, geração do JWT e regras de acesso
└── erro/        # exceções e tratamento global de erros
src/main/resources/db/migration/   # migrações do Flyway
```

## Próximos passos

- [x] Cadastro e login de estudantes com Spring Security + JWT
- [x] Cada anúncio pertencer a um estudante (só o dono edita ou remove)
- [ ] Paginação na listagem
- [ ] Ligar o front-end do Trocaí a esta API

---

<a id="english"></a>
## 🇺🇸 English

**REST API for [Trocaí](https://github.com/arthuroliveira-ctrl/trocai)**, a marketplace where university students trade, sell or donate books and study materials.

- Sign-up and login with Spring Security, BCrypt and stateless JWT; only the owner can edit or delete a listing.
- CRUD for listings with filters by type and title search.
- Java 21, Spring Boot 4, Spring Data JPA, PostgreSQL, Flyway migrations, Swagger docs at `/docs`.
- Money stored as integer cents; price rule enforced in the service and by a database constraint.
- RFC 9457 error responses; end-to-end tests with MockMvc and H2, run on every push via GitHub Actions.

Run it with `docker compose up -d` and `./mvnw spring-boot:run`.
