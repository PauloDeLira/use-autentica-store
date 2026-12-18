# Projeto: Plataforma Web para Loja de Roupas

## 1. Contexto

Desenvolver uma aplicação web para uma pequena loja de roupas, inicialmente funcionando como uma **vitrine digital com gerenciamento administrativo de produtos e estoque**.

O projeto possui dois objetivos principais:

1. Resolver uma necessidade real de uma loja de roupas.
2. Servir como projeto de estudo e portfólio para demonstrar conhecimentos de desenvolvimento backend com Java/Spring, frontend com React e banco de dados PostgreSQL.

A aplicação deverá ser desenvolvida de forma incremental, utilizando sprints bem definidas.

A primeira versão será um **MVP**, sem gateway de pagamento, cálculo de frete ou checkout completo.

O cliente poderá visualizar os produtos e iniciar uma compra através do WhatsApp da loja.

O sistema deverá ser arquitetado de forma que funcionalidades futuras possam ser adicionadas sem necessidade de reescrever completamente a aplicação.

---

# 2. Stack tecnológica

## Backend

* Java
* Spring Boot
* Spring Web
* Spring Data JPA
* Spring Security
* PostgreSQL
* Bean Validation
* Flyway
* JWT
* JUnit
* Mockito
* Testcontainers
* OpenAPI/Swagger

## Frontend

* React
* TypeScript
* React Router
* HTML
* CSS
* Axios ou Fetch API

## Infraestrutura

Inicialmente:

* Git
* GitHub
* Docker
* Docker Compose

A infraestrutura poderá ser aprofundada nas versões futuras.

---

# 3. Arquitetura

Utilizar arquitetura baseada em API REST.

Fluxo principal:

Frontend React
↓
REST API
↓
Spring Boot
↓
PostgreSQL

As imagens dos produtos não devem ser armazenadas diretamente no PostgreSQL como regra geral.

A aplicação deve utilizar uma abstração para armazenamento de imagens, permitindo inicialmente uma implementação simples e posteriormente uma migração para serviços de armazenamento em nuvem.

---

# 4. Conceito do domínio

A aplicação representa uma loja de roupas.

O sistema deverá trabalhar com **produtos e suas variações**, pois uma mesma peça pode possuir diferentes tamanhos, cores e quantidades em estoque.

Exemplo:

Produto:

Camiseta Oversized

Variações:

* Preta / P
* Preta / M
* Preta / G
* Branca / P
* Branca / M
* Branca / G

Cada combinação de características deverá possuir seu próprio controle de estoque.

Evitar modelar estoque simplesmente como um campo `quantity` pertencente diretamente ao produto.

---

# 5. Entidades iniciais

A modelagem deverá considerar, inicialmente:

## User

Representa usuários administrativos.

Campos sugeridos:

* id
* name
* email
* password
* role
* createdAt
* updatedAt

Roles inicialmente:

* ADMIN

---

## Product

Representa uma peça de roupa.

Campos sugeridos:

* id
* name
* description
* price
* active
* category
* createdAt
* updatedAt

---

## Category

Representa a categoria do produto.

Exemplos:

* Camisetas
* Calças
* Vestidos
* Saias
* Acessórios

Campos:

* id
* name
* description
* active

---

## ProductImage

Representa as imagens de um produto.

Campos sugeridos:

* id
* product
* url
* altText
* displayOrder

Um produto poderá possuir várias imagens.

---

## ProductVariant

Representa uma variação específica do produto.

Campos sugeridos:

* id
* product
* size
* color
* sku
* stockQuantity
* active

Exemplo:

Produto: Camiseta Oversized

Variantes:

P / Preta / SKU-CAM-001-P-PT / 5
M / Preta / SKU-CAM-001-M-PT / 10
G / Preta / SKU-CAM-001-G-PT / 4

---

## Size

Representa os tamanhos disponíveis.

Exemplos:

* PP
* P
* M
* G
* GG
* XG

---

## Color

Representa as cores disponíveis.

Exemplos:

* Preto
* Branco
* Azul
* Vermelho

A modelagem poderá ser adaptada conforme as necessidades reais do domínio.

---

# 6. Regras de negócio importantes

Implementar as regras de negócio na camada de serviço, evitando concentrar regras diretamente nos controllers.

### Produtos

* Produto deve possuir nome.
* Produto deve possuir preço maior que zero.
* Produto pode possuir várias imagens.
* Produto pode possuir várias variações.
* Produto pode ser ativado/desativado.
* Produto inativo não deve aparecer no catálogo público.

### Estoque

* Estoque nunca pode ser negativo.
* Cada variação possui estoque independente.
* Uma variação sem estoque deve ser identificada como indisponível.
* O sistema deve evitar operações que resultem em estoque negativo.
* A atualização do estoque deve possuir regras claras e testáveis.

### Catálogo

* Apenas produtos ativos aparecem para clientes.
* Produtos sem estoque continuam podendo aparecer, mas devem ser identificados como indisponíveis.
* O cliente deve conseguir visualizar as variações disponíveis.

---

# 7. Funcionalidades do MVP

## Área pública

### Home

Exibir:

* Nome/logo da loja
* Destaques
* Categorias
* Produtos recentes ou em destaque
* Link para catálogo

### Catálogo

Permitir:

* Listar produtos
* Filtrar por categoria
* Filtrar por tamanho
* Filtrar por cor
* Ordenar por preço
* Visualizar disponibilidade

### Detalhes do produto

Exibir:

* Nome
* Descrição
* Preço
* Imagens
* Cores
* Tamanhos
* Disponibilidade
* Quantidade disponível quando apropriado

### WhatsApp

Criar botão:

"Comprar pelo WhatsApp"

Ao clicar:

1. Cliente seleciona a variação.
2. Cliente informa a quantidade.
3. Frontend monta uma mensagem.
4. Sistema abre o WhatsApp da loja.

Exemplo de mensagem:

"Olá! Tenho interesse no seguinte produto:

Produto: Camiseta Oversized
Cor: Preta
Tamanho: M
Quantidade: 1
Valor: R$ 89,90

Gostaria de verificar a disponibilidade."

A integração inicial não deverá utilizar a API oficial do WhatsApp.

---

# 8. Área administrativa

A área administrativa deverá exigir autenticação.

Funcionalidades:

### Login

* Email
* Senha
* JWT
* Controle de acesso

### Dashboard

Inicialmente apresentar informações simples:

* Total de produtos
* Produtos ativos
* Produtos sem estoque
* Quantidade total de itens disponíveis

### Produtos

Permitir:

* Criar produto
* Editar produto
* Ativar/desativar produto
* Excluir produto quando apropriado
* Cadastrar imagens
* Cadastrar variações
* Definir preços
* Definir estoque

### Categorias

Permitir:

* Criar categoria
* Editar categoria
* Ativar/desativar categoria
* Listar categorias

### Estoque

Permitir:

* Visualizar estoque
* Alterar estoque
* Identificar produtos sem estoque
* Identificar produtos com estoque baixo

---

# 9. API REST

A API deverá seguir boas práticas REST.

Endpoints iniciais esperados:

## Autenticação

POST /api/auth/login

## Produtos públicos

GET /api/products
GET /api/products/{id}

## Produtos administrativos

POST /api/admin/products
PUT /api/admin/products/{id}
DELETE /api/admin/products/{id}
PATCH /api/admin/products/{id}/active

## Imagens

POST /api/admin/products/{id}/images
DELETE /api/admin/products/{id}/images/{imageId}

## Variações

POST /api/admin/products/{id}/variants
PUT /api/admin/products/{id}/variants/{variantId}
DELETE /api/admin/products/{id}/variants/{variantId}

## Categorias

GET /api/categories
POST /api/admin/categories
PUT /api/admin/categories/{id}
PATCH /api/admin/categories/{id}/active

## Estoque

GET /api/admin/inventory
PATCH /api/admin/inventory/{variantId}

Os endpoints podem ser ajustados conforme a implementação e as decisões arquiteturais tomadas durante o desenvolvimento.

---

# 10. DTOs

Não expor diretamente entidades JPA nos controllers.

Utilizar DTOs para:

* Requests
* Responses
* Autenticação
* Produtos
* Categorias
* Variações
* Imagens

Exemplo conceitual:

ProductRequest
ProductResponse
ProductSummaryResponse
ProductVariantRequest
ProductVariantResponse
LoginRequest
LoginResponse

Utilizar Bean Validation nos DTOs de entrada.

---

# 11. Organização do backend

Utilizar uma estrutura organizada por responsabilidade/domínio.

Uma possibilidade:

src/main/java/.../

├── config
├── controller
├── dto
│   ├── product
│   ├── category
│   ├── auth
│   └── inventory
├── entity
├── repository
├── service
├── security
├── exception
└── mapper

A estrutura poderá evoluir para uma organização por feature/domínio caso isso faça mais sentido durante o desenvolvimento.

O objetivo não é criar complexidade arquitetural artificial.

---

# 12. Tratamento de erros

Criar tratamento global de exceções utilizando `@RestControllerAdvice`.

A API deverá retornar respostas padronizadas para erros.

Exemplo:

{
"timestamp": "...",
"status": 404,
"error": "PRODUCT_NOT_FOUND",
"message": "Produto não encontrado",
"path": "/api/products/10"
}

Criar exceções específicas quando fizer sentido.

Exemplos:

* ResourceNotFoundException
* BusinessException
* InvalidStockOperationException

---

# 13. Banco de dados

Utilizar PostgreSQL.

Utilizar Flyway para versionamento das migrations.

Não depender de `ddl-auto=create` em ambientes reais.

As migrations deverão ser versionadas no Git.

Exemplo:

V1__create_users.sql
V2__create_categories.sql
V3__create_products.sql
V4__create_product_variants.sql
V5__create_product_images.sql

A estrutura real deverá acompanhar a evolução do domínio.

---

# 14. Testes

Os testes devem fazer parte do desenvolvimento e não ser adicionados somente ao final.

Implementar:

### Unitários

Testar principalmente:

* Services
* Regras de estoque
* Validações
* Regras de negócio

### Integração

Utilizar Testcontainers para testar integração com PostgreSQL.

Testar:

* Persistência
* Repositories
* Migrations
* Endpoints importantes

O objetivo não é atingir uma porcentagem arbitrária de cobertura, mas testar principalmente comportamentos relevantes do sistema.

---

# 15. Documentação

Utilizar OpenAPI/Swagger.

Documentar:

* Endpoints
* Parâmetros
* Requests
* Responses
* Erros
* Autenticação

O README do projeto deverá explicar:

* Objetivo
* Funcionalidades
* Tecnologias
* Arquitetura
* Como executar
* Como configurar
* Como executar testes
* Estrutura do projeto
* Decisões técnicas relevantes
* Roadmap

---

# 16. Sprints

O desenvolvimento deverá seguir as seguintes sprints.

---

# SPRINT 01 — Planejamento e modelagem

Objetivo:

Definir claramente o domínio antes de começar a implementação.

Tarefas:

* Definir requisitos funcionais.
* Definir requisitos não funcionais.
* Definir entidades.
* Definir relacionamentos.
* Definir regras de negócio.
* Criar modelo inicial do banco.
* Definir endpoints.
* Definir arquitetura do projeto.
* Criar repositório Git.
* Criar README inicial.

Entregáveis:

* Diagrama ER.
* Modelo inicial do domínio.
* Lista de requisitos.
* Lista inicial de endpoints.
* Estrutura inicial dos projetos backend/frontend.

Não implementar funcionalidades ainda sem necessidade.

---

# SPRINT 02 — Configuração do Backend

Objetivo:

Criar a fundação do backend.

Tarefas:

* Criar projeto Spring Boot.
* Configurar PostgreSQL.
* Configurar Docker Compose.
* Configurar Flyway.
* Configurar profiles.
* Criar estrutura de pacotes.
* Configurar tratamento global de exceções.
* Configurar validações.
* Criar primeira migration.
* Criar configuração básica da API.

Entregável:

Backend iniciando corretamente e conectando ao PostgreSQL.

---

# SPRINT 03 — Autenticação e segurança

Objetivo:

Criar autenticação para a área administrativa.

Tarefas:

* Criar User.
* Criar Role.
* Implementar Spring Security.
* Implementar autenticação.
* Implementar JWT.
* Criar login.
* Criar proteção das rotas administrativas.
* Implementar autorização por role.
* Criar testes de autenticação.

Entregável:

Usuário ADMIN consegue fazer login e acessar endpoints protegidos.

---

# SPRINT 04 — Categorias e produtos

Objetivo:

Implementar o núcleo do catálogo.

Tarefas:

* Criar Category.
* Criar Product.
* Criar repositories.
* Criar services.
* Criar DTOs.
* Criar controllers.
* Implementar CRUD.
* Implementar ativação/desativação.
* Implementar validações.
* Implementar tratamento de erros.
* Criar testes unitários.
* Criar testes de integração.

Entregável:

Administrador consegue gerenciar produtos e categorias através da API.

---

# SPRINT 05 — Variações e estoque

Objetivo:

Implementar corretamente o domínio específico de uma loja de roupas.

Tarefas:

* Criar Size.
* Criar Color.
* Criar ProductVariant.
* Relacionar variações aos produtos.
* Implementar estoque por variação.
* Implementar atualização de estoque.
* Implementar validações de estoque.
* Impedir estoque negativo.
* Criar consultas de disponibilidade.
* Criar testes para regras de estoque.
* Criar testes de concorrência quando necessário.

Entregável:

Um produto poderá possuir múltiplos tamanhos, cores e estoques independentes.

---

# SPRINT 06 — Imagens

Objetivo:

Permitir que os produtos possuam imagens.

Tarefas:

* Criar ProductImage.
* Criar abstração para armazenamento.
* Implementar upload.
* Associar imagens aos produtos.
* Implementar ordenação.
* Implementar exclusão.
* Validar formatos.
* Validar tamanho dos arquivos.

Inicialmente pode ser utilizado armazenamento local para desenvolvimento, desde que a arquitetura permita substituição posterior por armazenamento externo.

Entregável:

Administrador consegue adicionar e remover fotos dos produtos.

---

# SPRINT 07 — Frontend público

Objetivo:

Criar a experiência do cliente.

Tarefas:

* Configurar React + TypeScript.
* Configurar React Router.
* Criar layout.
* Criar Home.
* Criar catálogo.
* Criar cards de produtos.
* Criar filtros.
* Criar página de detalhes.
* Integrar API.
* Criar estados de loading.
* Criar estados de erro.
* Criar estados de produto indisponível.
* Criar layout responsivo.

Entregável:

Cliente consegue navegar pelo catálogo e visualizar os produtos.

---

# SPRINT 08 — Compra via WhatsApp

Objetivo:

Permitir que o cliente inicie a compra.

Tarefas:

* Seleção de tamanho.
* Seleção de cor.
* Seleção de quantidade.
* Validação de disponibilidade.
* Geração da mensagem.
* Geração do link do WhatsApp.
* Botão de compra.
* Tratamento de produto indisponível.

Entregável:

Cliente consegue selecionar uma peça e iniciar uma conversa no WhatsApp com os dados do produto.

---

# SPRINT 09 — Frontend administrativo

Objetivo:

Criar a interface para gerenciamento da loja.

Tarefas:

* Criar tela de login.
* Criar proteção de rotas.
* Criar dashboard.
* Criar listagem de produtos.
* Criar formulário de produto.
* Criar gerenciamento de categorias.
* Criar gerenciamento de variações.
* Criar gerenciamento de estoque.
* Criar gerenciamento de imagens.
* Criar feedbacks de sucesso/erro.

Entregável:

A proprietária consegue administrar a loja através da interface web.

---

# SPRINT 10 — Qualidade e documentação

Objetivo:

Transformar o MVP em um projeto apresentável para portfólio.

Tarefas:

* Revisar arquitetura.
* Revisar código.
* Melhorar tratamento de erros.
* Revisar validações.
* Adicionar testes faltantes.
* Configurar Testcontainers.
* Configurar Swagger/OpenAPI.
* Melhorar README.
* Criar documentação da arquitetura.
* Criar documentação das decisões técnicas.
* Criar Docker Compose completo.
* Configurar variáveis de ambiente.
* Revisar segurança.
* Revisar CORS.
* Revisar autenticação.
* Revisar gerenciamento de secrets.

Entregável:

MVP completo, documentado e reproduzível.

---

# 17. Roadmap futuro

Não implementar essas funcionalidades no MVP.

Elas fazem parte do roadmap de evolução.

## V2 — Gestão comercial

Adicionar:

* Pedidos.
* Clientes.
* Histórico de pedidos.
* Status do pedido.
* Histórico de estoque.
* Dashboard mais completo.
* Relatórios.
* Auditoria.
* Melhor gerenciamento de variações.

Fluxo:

Cliente
→ Produto
→ Interesse
→ WhatsApp
→ Pedido registrado
→ Status do pedido

---

# V3 — Infraestrutura e produção

Adicionar:

* Docker mais completo.
* CI/CD.
* Deploy.
* HTTPS.
* Cloud storage para imagens.
* Banco PostgreSQL gerenciado.
* Logs estruturados.
* Monitoramento.
* Health checks.
* Métricas.
* Cache quando houver necessidade real.
* Gestão adequada de secrets.
* Melhorias de performance.
* Testes automatizados no pipeline.

---

# V4 — E-commerce completo

Somente quando as versões anteriores estiverem estáveis.

Adicionar:

* Carrinho.
* Checkout.
* Gateway de pagamento.
* Webhooks.
* Cupons.
* Frete.
* Endereço de entrega.
* E-mail transacional.
* Confirmação de pedido.
* Integrações externas.

---

# 18. Regras de desenvolvimento

Durante todo o desenvolvimento:

1. Não implementar todas as sprints de uma vez.
2. Trabalhar uma sprint por vez.
3. Antes de implementar uma funcionalidade, explicar brevemente o objetivo e as decisões técnicas.
4. Evitar overengineering.
5. Não adicionar bibliotecas sem necessidade.
6. Manter separação clara entre Controller, Service e Repository.
7. Não colocar regras de negócio nos Controllers.
8. Não expor entidades JPA diretamente pela API.
9. Utilizar DTOs.
10. Validar dados recebidos pela API.
11. Criar migrations com Flyway.
12. Escrever testes para regras de negócio relevantes.
13. Priorizar código legível em vez de abstrações excessivas.
14. Manter commits pequenos e relacionados a uma única mudança.
15. Atualizar documentação conforme o projeto evolui.
16. Toda nova funcionalidade deve considerar impacto no domínio, banco, API, testes e frontend.
17. Não antecipar funcionalidades das versões futuras sem necessidade.
18. Sempre considerar segurança nas funcionalidades administrativas.
19. Não armazenar secrets diretamente no código ou Git.
20. Quando existir mais de uma solução válida, apresentar os trade-offs antes de escolher.

---

# 19. Objetivo técnico do projeto

O projeto deve demonstrar domínio prático de:

* Java
* Spring Boot
* Spring Security
* REST API
* JPA/Hibernate
* PostgreSQL
* Modelagem relacional
* Migrations
* JWT
* Validação
* Tratamento de exceções
* Testes unitários
* Testes de integração
* Testcontainers
* React
* TypeScript
* Integração frontend/backend
* Docker
* Git
* Documentação de API
* Arquitetura de software
* Modelagem de domínio
* Regras de negócio

O projeto não deve ser tratado apenas como um CRUD.

O foco principal deve ser demonstrar capacidade de construir uma aplicação completa, considerando **domínio, arquitetura, segurança, persistência, regras de negócio, testes, frontend e evolução do sistema**.

---

# 20. Critério de conclusão do MVP

O MVP será considerado concluído quando:

* Administrador conseguir fazer login.
* Administrador conseguir cadastrar categorias.
* Administrador conseguir cadastrar produtos.
* Administrador conseguir cadastrar imagens.
* Administrador conseguir cadastrar tamanhos e cores.
* Administrador conseguir criar variações.
* Administrador conseguir controlar estoque por variação.
* Cliente conseguir visualizar o catálogo.
* Cliente conseguir filtrar produtos.
* Cliente conseguir visualizar detalhes.
* Cliente conseguir selecionar uma variação.
* Cliente conseguir iniciar compra via WhatsApp.
* API estiver documentada.
* Banco estiver versionado via Flyway.
* Testes das principais regras de negócio estiverem implementados.
* Projeto puder ser executado através de Docker Compose.
* README explicar como executar e utilizar o projeto.

Depois disso, o projeto deverá ser considerado **V1/MVP** e somente então deverá avançar para V2.


#Contexto Atual do Projeto

# Contexto do Projeto — Use Autentica (Loja de Roupas)

Você está dando continuidade a um projeto já em andamento. Leia este documento
inteiro antes de responder qualquer coisa. Ele resume tudo que já foi
decidido e implementado até agora, para você não repetir perguntas já
respondidas nem contradizer decisões já tomadas.

---

## 1. O que é o projeto

Aplicação web para uma loja de roupas real chamada **Use Autentica**,
funcionando inicialmente como vitrine digital com gerenciamento
administrativo de produtos e estoque. Repositório: `use-autentica-store`
(contém `backend/` e `frontend/`).

Dois objetivos:
1. Resolver uma necessidade real da loja.
2. Servir como projeto de estudo e portfólio (Java/Spring, React,
   PostgreSQL) — não deve ser tratado como CRUD simples.

MVP sem gateway de pagamento, frete ou checkout completo. O cliente navega
pelo catálogo e inicia a compra via WhatsApp. Área administrativa autenticada
gerencia produtos, categorias, variações (tamanho/cor) e estoque.

O desenvolvimento segue **sprints, uma de cada vez**, com o objetivo e as
decisões técnicas explicados brevemente antes de implementar qualquer coisa
nova. Evitar overengineering e bibliotecas desnecessárias.

Há um documento de especificação completo do projeto (fornecido pelo dono
original) com todas as entidades, regras de negócio, endpoints REST
esperados, sprints 01–10 e roadmap V2/V3/V4. Se você não tem esse documento
em mãos, peça para o usuário reenviá-lo — ele é a fonte da verdade para
regras de negócio e escopo, e este resumo não o substitui integralmente.

---

## 2. Stack e versões confirmadas

- **Backend:** Java 21, **Spring Boot 4.1.1** (confirmado via busca — release
  de agosto/2026, baseado em Spring Framework 7, requer Java 17+).
- Atenção: no Spring Boot 4, `spring-boot-starter-web` foi renomeado para
  **`spring-boot-starter-webmvc`** (o nome antigo ainda funciona como alias
  deprecated). Isso NÃO foi validado com build real — se der erro de
  dependência, é o primeiro lugar a olhar.
- **Frontend:** React + TypeScript + React Router (ainda não iniciado —
  Sprint 07).
- **Banco:** PostgreSQL 16 (via Docker), Flyway para migrations.
- **Sem Lombok** (decisão explícita — tudo escrito à mão, para fins
  didáticos de portfólio).
- **Com Spring Boot DevTools** (hot reload em dev).
- **Sem Spring Boot Actuator por enquanto** (health check manual e simples
  em `/api/health`, decisão explícita para não adicionar dependência sem
  necessidade real ainda).
- **Sem MapStruct** — mapeamento entity↔DTO será manual (decisão adiada
  para Sprint 04, mas provável manter manual pelo motivo didático).

## 3. Convenções de nomenclatura confirmadas

- Group ID: `br.com.useautentica`
- Artifact ID / nome do módulo: `backend`
- Pacote raiz Java: `br.com.useautentica.backend`
- Classe principal: `BackendApplication.java`
- Nome do repositório: `use-autentica-store`
- Nome da loja: **Use Autentica**

---

## 4. Modelagem de domínio — decisões fechadas

| Ponto | Decisão |
|---|---|
| Size / Color | Entidades próprias (tabelas), **não** enums — permite cadastrar novos tamanhos/cores pela área admin sem deploy |
| SKU | Gerado automaticamente pelo sistema (regra de geração ainda não definida em detalhe — ficou para a Sprint 05) |
| Exclusão de ProductVariant | **Soft delete** apenas (`active = false`), nunca hard delete — preserva histórico |
| Categoria por produto | Uma única categoria por produto (relação N:1, não N:N) |
| Preço | Único por produto, **não** varia por variação (tamanho/cor) |

### Modelo de entidades

```
User (id, name, email, password, role, createdAt, updatedAt)
Category (id, name, description, active)
Product (id, name, description, price, active, category [N:1], createdAt, updatedAt)
ProductImage (id, product [N:1], url, altText, displayOrder)
Size (id, name, displayOrder, active)
Color (id, name, hexCode, active)
ProductVariant (id, product [N:1], size [N:1], color [N:1], sku, stockQuantity, active)
  — constraint: unique(product, size, color)
```

---

## 5. O que já foi entregue

### Sprint 01 — Planejamento e modelagem ✅ Concluída

Entregáveis gerados (arquivos `.md` na raiz do repo):
- `README.md` — objetivo, funcionalidades, arquitetura, decisões técnicas,
  roadmap, tabela de status das sprints.
- `diagrama-er.md` — diagrama ER em Mermaid (7 entidades, ver seção 4).
- `requisitos.md` — RFs (RF01–RF19) e RNFs (RNF01–RNF13) numerados.
- `estrutura-projeto.md` — árvore de pastas backend/frontend.

### Sprint 02 — Configuração do backend ✅ Concluída e validada (2026-09-10)

Projeto Spring Boot gerado com a seguinte estrutura em `backend/`:

```
backend/
├── pom.xml                          # Spring Boot 4.1.1, sem Lombok/Actuator, com DevTools
├── .gitignore / .dockerignore
├── .env.example
├── docker-compose.yml               # PostgreSQL 16 + backend
├── Dockerfile                       # multi-stage (Maven build → JRE run)
├── src/main/java/br/com/useautentica/backend/
│   ├── BackendApplication.java
│   ├── config/CorsConfig.java       # libera localhost:5173 (Vite) e :3000
│   ├── controller/publicapi/HealthController.java   → GET /api/health
│   ├── controller/admin/            (vazia, Sprint 03+)
│   ├── exception/
│   │   ├── GlobalExceptionHandler.java   (@RestControllerAdvice)
│   │   ├── ErrorResponse.java            (record — formato padronizado)
│   │   ├── ResourceNotFoundException.java
│   │   ├── BusinessException.java
│   │   └── InvalidStockOperationException.java  (não usada ainda, prep. p/ Sprint 05)
│   └── dto/ entity/ repository/ service/ security/ mapper/   (vazias, com .gitkeep)
├── src/main/resources/
│   ├── application.yml       # ddl-auto: validate (schema 100% via Flyway)
│   ├── application-dev.yml   # show-sql true, log DEBUG
│   ├── application-prod.yml  # placeholder, detalhar na V3
│   └── db/migration/V1__create_users.sql
└── src/test/java/.../BackendApplicationTests.java   # smoke test (@SpringBootTest)
```

**Status real:** validado via `docker compose up --build` em 2026-09-10.
`spring-boot-starter-webmvc` funcionou sem precisar trocar para o nome
antigo. `/api/health` responde 200 e a migration `V1__create_users.sql`
é aplicada com sucesso.

Bug encontrado e corrigido nessa validação: no Spring Boot 4 o autoconfigure
do Flyway foi extraído para o starter `spring-boot-starter-flyway` — com
apenas `flyway-core` no `pom.xml` (como estava originalmente), nenhuma
migration rodava e nenhuma tabela era criada, sem nenhum erro visível nos
logs. Fix aplicado em `backend/pom.xml`: usar `spring-boot-starter-flyway`
+ manter `flyway-database-postgresql` explícito (o starter não traz suporte
a Postgres por padrão). Commitado separadamente (`fix(backend): ...`).

### Sprint 03 — Autenticação e segurança ✅ Concluída e validada (2026-09-10)

Adicionado em `backend/`:
- `entity/User.java`, `entity/Role.java` (enum, só `ADMIN` por enquanto).
- `repository/UserRepository.java`.
- `security/JwtService.java` (geração/validação JWT via `jjwt`),
  `security/JwtAuthenticationFilter.java`, `security/UserDetailsServiceImpl.java`,
  `security/SecurityConfig.java` (`SecurityFilterChain` stateless, `/api/admin/**`
  exige `ROLE_ADMIN`, resto `permitAll`).
- `dto/auth/LoginRequest.java`, `dto/auth/LoginResponse.java`.
- `service/AuthService.java`, `controller/publicapi/AuthController.java`
  → `POST /api/auth/login`.
- `config/AdminUserSeeder.java` — cria o usuário ADMIN inicial no startup a
  partir de `ADMIN_EMAIL`/`ADMIN_PASSWORD` (só se ainda não existir).
- Testes: `security/JwtServiceTest.java` (unitário) e
  `controller/publicapi/AuthControllerTest.java` (login ok/senha errada/rota
  admin sem token), usando profile `test` próprio
  (`src/test/resources/application-test.yml`) pra não depender de env vars
  externas.

**Decisões tomadas:**
- Biblioteca JWT: `jjwt` (não `spring-security-oauth2-resource-server`) —
  emitimos e validamos nosso próprio token, não tem Authorization Server
  externo envolvido.
- Sem refresh token no MVP: só access token de ~24h.
- `Role` como enum, não entidade — já confirmado pela migration `V1`
  (`role VARCHAR(30)`).

**Armadilhas do Spring Boot 4 encontradas nesta sprint** (útil se aparecer
algo parecido de novo):
- `@AutoConfigureMockMvc` mudou de pacote para
  `org.springframework.boot.webmvc.test.autoconfigure` e passou a exigir a
  dependência `spring-boot-webmvc-test` (não vem mais em
  `spring-boot-starter-test`).
- O bean de `ObjectMapper` autoconfigurado pelo Jackson não é mais garantido
  — Boot 4 expõe `jacksonJsonMapper`/`jsonMapperBuilder`. Em `SecurityConfig`
  (usado fora do fluxo normal do Spring MVC, no `authenticationEntryPoint`/
  `accessDeniedHandler`) foi necessário instanciar um `ObjectMapper` próprio
  em vez de injetar, e registrar `findAndRegisterModules()` +
  `disable(WRITE_DATES_AS_TIMESTAMPS)` manualmente pra manter o formato de
  data e os módulos (ex: `java.time`) consistentes com o resto da API.
- `target/test-classes` pode reter arquivos de resource órfãos entre builds
  (ex: um `application.yml` de teste renomeado); isso já causou um bug real
  (datasource vazio) que só um `mvn clean test` resolveu. Se um teste falhar
  de um jeito que não bate com o código atual, vale rodar `clean` antes de
  investigar mais fundo.
- `GlobalExceptionHandler` tinha um `@ExceptionHandler(Exception.class)`
  genérico que interceptava `NoResourceFoundException` (rota não mapeada) e
  devolvia 500 em vez do 404 esperado — corrigido com um handler específico
  para essa exceção. Vale lembrar disso ao adicionar novos catch-alls.

### Sprint 04 — Categorias e produtos ✅ Concluída e validada (2026-09-10)

Adicionado em `backend/`:
- `entity/Category.java` (id, name único, description, active — sem
  timestamps, conforme seção 5 do doc original) e `entity/Product.java`
  (id, name, description, price, active, category [N:1], createdAt,
  updatedAt).
- Migrations `V2__create_categories.sql`, `V3__create_products.sql`
  (`products.category_id` com FK + índice).
- `repository/CategoryRepository.java`, `repository/ProductRepository.java`.
- `dto/category/CategoryRequest.java`/`CategoryResponse.java`,
  `dto/product/ProductRequest.java`/`ProductResponse.java`/
  `ProductSummaryResponse.java`, `dto/ActiveStatusRequest.java`
  (compartilhado entre os PATCH `.../active` de categoria e produto).
- `service/CategoryService.java`, `service/ProductService.java`.
- Controllers públicos (`controller/publicapi/CategoryController.java` →
  `GET /api/categories`; `controller/publicapi/ProductController.java` →
  `GET /api/products`, `GET /api/products/{id}`) e administrativos
  (`controller/admin/CategoryAdminController.java`,
  `controller/admin/ProductAdminController.java`) cobrindo
  POST/PUT/PATCH `active` para categoria e POST/PUT/DELETE/PATCH `active`
  para produto, todos sob `/api/admin/**` (protegido por `ROLE_ADMIN`, já
  coberto pelo `SecurityConfig` da Sprint 03).
- Testes: `service/CategoryServiceTest.java`, `service/ProductServiceTest.java`
  (unitários, Mockito) e testes de integração via `MockMvc` para os 4
  controllers novos (`CategoryAdminControllerTest`, `ProductAdminControllerTest`,
  `CategoryControllerTest`, `ProductControllerTest`). 26 testes passando
  no total (incluindo os da Sprint 03).

**Decisões tomadas (trade-offs apresentados e escolhidos nesta sessão):**
- Categoria inativa **bloqueia** associação a produto — `ProductService`
  chama `CategoryService.findActiveByIdOrThrow`, que lança
  `BusinessException("CATEGORY_INACTIVE", ...)` (HTTP 422) se a categoria
  não estiver ativa. Vale tanto para criar quanto para editar produto.
- `DELETE /api/admin/products/{id}` implementado como **hard delete**
  real já nesta sprint, porque `Product` ainda não tem nenhuma FK
  apontando para ele (variantes/imagens só chegam nas Sprints 05/06).
  Reavaliar a estratégia de exclusão quando essas relações existirem.
- `GET /api/categories` (público) retorna **todas** as categorias, ativas
  e inativas — não existe endpoint de listagem separado para admin na
  seção 9 do doc original, então filtrar por `active` aqui deixaria o
  admin sem forma de ver/reativar categorias inativas pela API.
- Nome de categoria é único (constraint no banco + checagem no service,
  inclusive na edição, usando `existsByNameAndIdNot` para não conflitar
  consigo mesma).
- Sem `ResponseEntity` nos controllers novos — mesmo padrão do
  `AuthController` da Sprint 03 (`@ResponseStatus` fixo por endpoint:
  `201` no create, `204` no delete, `200` implícito no resto).
  `ResponseEntity` fica reservado para quando o status precisa ser
  decidido em runtime, como no `GlobalExceptionHandler`.

**Validação real:** rodado via container Maven (`maven:3.9-eclipse-temurin-21`)
conectado à rede do `docker compose` (não há Maven wrapper nem Maven
instalado localmente na máquina) contra o Postgres do compose — 26 testes,
`BUILD SUCCESS`. Build de produção (`docker compose build backend`)
também validado, e a aplicação subiu com `/api/health` OK e
`/api/categories`, `/api/products` respondendo `[]` após limpeza dos
dados de teste que ficaram no banco de dev (ainda não há Testcontainers
isolando os testes — isso é Sprint 10).

### Sprint 05 — Variações e estoque ✅ Concluída e validada (2026-09-10)

Adicionado em `backend/`:
- `entity/Size.java` (id, name único max 20, displayOrder, active — sem
  timestamps), `entity/Color.java` (id, name único max 50, hexCode
  `#RRGGBB`, active), `entity/ProductVariant.java` (id, product N:1,
  size N:1, color N:1, sku único, stockQuantity, active — sem
  timestamps). Constraint `unique(product_id, size_id, color_id)` e
  `CHECK (stock_quantity >= 0)` no banco.
- Migrations `V4__create_sizes.sql`, `V5__create_colors.sql`,
  `V6__create_product_variants.sql`.
- `repository/SizeRepository.java`, `repository/ColorRepository.java`,
  `repository/ProductVariantRepository.java`.
- `dto/size/*`, `dto/color/*`, `dto/productvariant/*`
  (`ProductVariantRequest`, `ProductVariantResponse` completo p/ admin,
  `ProductVariantSummary` enxuto p/ catálogo público),
  `dto/inventory/StockUpdateRequest.java`.
- `service/SizeService.java`, `service/ColorService.java` (mesmo padrão
  do `CategoryService`: nome único, `findActiveByIdOrThrow`),
  `service/ProductVariantService.java` (gera SKU, valida combinação
  tamanho+cor única, soft delete, `updateStock` absoluto).
- Controllers públicos: `GET /api/sizes`, `GET /api/colors`,
  `GET /api/products/{id}/variants` (só variantes ativas de produto
  ativo). Controllers admin: `SizeAdminController`,
  `ColorAdminController` (POST/PUT/PATCH active),
  `ProductVariantAdminController` (`/api/admin/products/{id}/variants`,
  POST/PUT/DELETE — DELETE é soft delete), `InventoryAdminController`
  (`GET/PATCH /api/admin/inventory`).
- `ProductService.findByIdOrThrow` teve a visibilidade alterada para
  `public` (era `private`) para ser reaproveitado por
  `ProductVariantService`, mesmo padrão já usado com
  `CategoryService.findActiveByIdOrThrow`.
- Testes: `SizeServiceTest`, `ColorServiceTest`, `ProductVariantServiceTest`
  (unitários) e testes de integração para os 6 controllers novos, mais
  extensão do `ProductControllerTest` para o endpoint de variantes.
  56 testes passando no total.

**Decisões tomadas (trade-offs apresentados e escolhidos nesta sessão):**
- **SKU determinístico**: `{6 primeiros chars do productId sem hífen, maiúsculo}-{size.name}-{color.name}`
  (ex: `A3F2C1-M-PRETO`). Garante unicidade sozinho, sem contador extra.
  A coluna `sku` foi dimensionada como `VARCHAR(100)` (não 50) porque o
  pior caso (`size` até 20 chars + `color` até 50 chars) passava de 50 —
  bug real encontrado e corrigido durante a validação com dados de teste
  no limite de tamanho.
- **Update de estoque via `PATCH /api/admin/inventory/{variantId}`
  define valor absoluto** (`{stockQuantity: N}`), não delta — suficiente
  porque no MVP o estoque só muda por ação manual do admin (sem
  carrinho/checkout automático descontando estoque).
- **Tamanho/cor inativos bloqueiam criação de variação**, mesmo padrão
  já usado para categoria inativa bloqueando produto (Sprint 04):
  `ProductVariantService` chama `SizeService.findActiveByIdOrThrow` e
  `ColorService.findActiveByIdOrThrow`.
- **Exclusão de variação é soft delete real** (`active = false`, nunca
  `DELETE` no banco) — já era uma decisão fechada no doc original desta
  sprint. Sem endpoint dedicado de reativação por enquanto (fora do
  escopo explícito da sprint); reativar/trocar tamanho-cor continua
  possível via `PUT`.
- `GET /api/sizes` e `GET /api/colors` (público) não estão na lista de
  endpoints da seção 9 do doc original, mas foram criados espelhando o
  padrão do `CategoryController`, já que "Criar Size"/"Criar Color" são
  tarefas explícitas da sprint e a modelagem como entidade (não enum)
  só faz sentido se houver como cadastrá-las pela API.
- `ProductResponse` (Sprint 04) **não** foi alterado para embutir
  variantes — em vez disso, endpoint próprio
  `GET /api/products/{id}/variants` (só produto ativo, só variantes
  ativas), para não mexer no contrato já existente e não antecipar a
  integração de frontend da Sprint 07.

**Validação real:** mesmo processo das sprints anteriores (container
Maven na rede do `docker compose`, sem Maven local na máquina) — 56
testes, `BUILD SUCCESS`. Durante a validação, um teste com nomes de
tamanho/cor no limite máximo revelou que o SKU podia estourar
`VARCHAR(50)`; corrigido para `VARCHAR(100)` na migration e na entidade,
com reset do volume Postgres de dev (só continha dado de teste) para o
Flyway reaplicar as 6 migrations do zero. Build de produção
(`docker compose build backend`) também validado, aplicação subiu e
`/api/health`, `/api/sizes`, `/api/colors`, `/api/products` responderam
corretamente antes da limpeza final dos dados de teste.

### Sprint 06 — Imagens ✅ Concluída e validada (2026-09-10)

Adicionado em `backend/`:
- `entity/ProductImage.java` (id, product N:1, storageKey, url, altText,
  displayOrder — sem `active`/soft delete, exclusão é hard delete real
  do registro e do arquivo).
- Migration `V7__create_product_images.sql`.
- `repository/ProductImageRepository.java`.
- `storage/ImageStorageService.java` (interface: `store(MultipartFile)` /
  `delete(storageKey)`) + `storage/LocalImageStorageService.java`
  (implementação em disco local, caminho configurável via
  `app.storage.local.base-path` / env `STORAGE_LOCAL_BASE_PATH`).
- `dto/productimage/ProductImageResponse.java`.
- `service/ProductImageService.java` (valida formato — jpeg/png/webp —,
  rejeita arquivo vazio, calcula `displayOrder` automático pela contagem
  de imagens do produto, apaga arquivo + registro no delete).
- `controller/admin/ProductImageAdminController.java` →
  `POST /api/admin/products/{id}/images` (multipart, campo `file` +
  `altText` opcional) e `DELETE /api/admin/products/{id}/images/{imageId}`.
- `config/WebConfig.java` — expõe `/uploads/**` como resource handler
  apontando pro `base-path` local (já cai no `permitAll` do
  `SecurityConfig`, que só protege `/api/admin/**`).
- `GlobalExceptionHandler` ganhou handler pra
  `MaxUploadSizeExceededException` → 413 `IMAGE_TOO_LARGE`.
- `ProductResponse` (Sprint 04) passou a incluir `List<ProductImageResponse> images`;
  `ProductService` ganhou dependência de `ProductImageRepository` pra
  popular essa lista.
- `application.yml`: `spring.servlet.multipart.max-file-size`/`max-request-size`
  em `5MB`, `app.storage.local.base-path`.
- `docker-compose.yml`: volume novo `use-autentica-uploads-data` montado
  em `/app/uploads` no serviço `backend`, pra persistir uploads entre
  reinícios do container (mesmo motivo do volume do Postgres).
- Testes: `ProductImageServiceTest` (unitário) e
  `ProductImageAdminControllerTest` (integração, incluindo upload real
  via `MockMultipartFile` e verificação de que a imagem aparece embutida
  no `GET /api/products/{id}` público). 66 testes passando no total.

**Decisões tomadas (trade-offs apresentados e escolhidos nesta sessão):**
- **Imagens embutidas em `ProductResponse`** (não endpoint próprio como
  fizemos pra variações na Sprint 05) — a seção 7 do doc original lista
  "Imagens" junto com nome/preço/etc no mesmo detalhe do produto, e não
  existe um GET público dedicado pra imagens na seção 9.
- **Upload real via multipart** (`file`), não só uma URL de referência —
  as tarefas da sprint pedem explicitamente "implementar upload",
  "validar formatos" e "validar tamanho dos arquivos", o que só faz
  sentido recebendo o arquivo de fato.
- **Limite de tamanho delegado ao Spring** (`multipart.max-file-size: 5MB`)
  em vez de checagem manual no service — fonte única de verdade; o
  `GlobalExceptionHandler` traduz o erro do Spring pra um
  `ErrorResponse` no mesmo formato do resto da API.
- **Exclusão de imagem é hard delete real** (apaga registro e arquivo em
  disco) — diferente da decisão de soft delete pra `ProductVariant`
  (Sprint 05); aqui não há necessidade de preservar histórico de imagem
  removida.
- **Sem endpoint de reordenação** — a seção 9 só lista POST e DELETE
  pra imagens; ordenação é resolvida com `displayOrder` automático
  (posição de chegada) no upload.

**Validação real:** mesmo processo das sprints anteriores — 66 testes via
container Maven, `BUILD SUCCESS`. Build de produção
(`docker compose build backend`) validado, e smoke test end-to-end real
com `curl` (login → criar categoria/produto → upload de um JPEG via
multipart → `GET /api/products/{id}` retornando a imagem embutida →
`GET /uploads/{arquivo}` servindo o arquivo com `Content-Type: image/jpeg`
correto → `DELETE` da imagem confirmando remoção do arquivo do disco,
`/uploads/{arquivo}` passou a responder 404). Dados de teste limpos do
banco e do volume de uploads ao final.

---

### Sprint 07 — Frontend público ✅ Concluída e validada (2026-09-11)

Criado o módulo `frontend/` (Vite + React 19 + TypeScript, antes vazio):

```
frontend/
├── index.html                 # título "Use Autêntica", Google Fonts (Cormorant Garamond + Montserrat)
├── .env                        # VITE_API_BASE_URL=http://localhost:8080 (sem segredo, commitado)
├── .oxlintrc.json              # linter padrão do template Vite atual (oxlint, não ESLint)
├── src/
│   ├── main.tsx / App.tsx      # BrowserRouter + rotas (/, /catalogo, /produtos/:id, 404)
│   ├── pages/                  # Home, Catalog, ProductDetail, NotFound (+ .module.css cada)
│   ├── components/
│   │   ├── layout/              # Header, Footer, Layout (Outlet)
│   │   ├── product/              # ProductCard, ImageGallery, VariantList
│   │   └── common/                # LoadingIndicator, ErrorMessage
│   ├── api/                    # client.ts (fetch wrapper + ApiError), products/categories/sizes/colors.ts
│   ├── types/                  # product, category, size, color, variant
│   ├── hooks/useAsync.ts       # hook genérico de fetch com loading/error
│   ├── utils/currency.ts       # formatPrice (Intl BRL)
│   └── styles/variables.css    # paleta e tipografia da identidade visual (seção 9)
```

**Decisões técnicas (trade-offs apresentados e escolhidos nesta sessão):**
- **Vite** (não Create React App, descontinuado) — HMR rápido, é o padrão atual;
  o `CorsConfig` do backend já liberava `localhost:5173`.
- **CSS Modules puro**, sem Tailwind — alinhado à stack original ("HTML, CSS"),
  zero dependência nova.
- **Fetch API nativa**, sem Axios — suficiente para os poucos endpoints públicos
  do MVP, zero dependência nova.
- **Google Fonts via `<link>`** no `index.html`, não `@fontsource` — zero
  dependência npm.
- Template do Vite atual gera **oxlint** por padrão (não mais ESLint/
  `eslint.config.js`) — mantido como está por ser a escolha própria do time
  do Vite e não exigir dependências extras; extensão do VS Code trocada de
  ESLint para `oxc.oxc-vscode` para bater com a ferramenta real do projeto.
- Cliente HTTP (`api/client.ts`) traduz o formato de erro padronizado do
  backend (`ErrorResponse`) numa classe `ApiError` própria no frontend.

**Lacuna de API descoberta durante a integração (resolvida nesta sessão,
mexendo no backend fora do escopo original da sprint):** `GET /api/products`
(`ProductSummaryResponse`) só trazia `id, name, price, active, categoryName`
— sem imagem, disponibilidade de estoque ou tamanho/cor, o que impedia 3
tarefas da sprint (card com foto, estado de indisponível na listagem, filtro
por tamanho/cor). Corrigido no backend:
- `ProductSummaryResponse` ganhou `coverImageUrl` (primeira imagem por
  `displayOrder`, ou `null`) e `available` (true se existir ao menos uma
  variação ativa com estoque > 0), calculados em lote (uma query extra para
  todos os produtos da página, não uma por produto) em
  `ProductService.findActiveForCatalog`.
- `GET /api/products` passou a aceitar `categoryId`, `sizeId`, `colorId`
  como query params opcionais, via nova query JPQL em `ProductRepository`
  (`EXISTS` subquery contra `ProductVariant` para tamanho/cor, independentes
  entre si — não exige que seja a mesma variação).
- Filtro por categoria e ordenação por preço no Catálogo do frontend usam
  esses parâmetros/campo já existentes; a ordenação em si continua sendo
  feita no cliente (não precisa de suporte do backend).

**Bug real encontrado e corrigido nesta sessão (não relacionado à lacuna
acima):** `DELETE /api/admin/products/{id}` retornava 500 genérico quando o
produto tinha qualquer variação (mesmo soft-deleted), porque a FK de
`product_variants` bloqueava o hard delete — risco que já estava anotado na
Sprint 04 ("reavaliar quando essas relações existirem"). Corrigido com uma
checagem explícita em `ProductService.delete` (`ProductVariantRepository
.existsByProductId`) lançando `BusinessException("PRODUCT_HAS_VARIANTS", ...)`
→ 422, em vez de deixar a constraint do banco estourar como 500. A estratégia
de exclusão continua sendo hard delete quando não há variação; produtos com
variação devem ser desativados, não excluídos.

**Testes:** 3 novos (2 unitários em `ProductServiceTest`, 1 de integração em
`ProductAdminControllerTest` cobrindo o 422 de `PRODUCT_HAS_VARIANTS`) — 69
testes passando no total, `BUILD SUCCESS` via container Maven.

**Validação real:** backend rebuildado (`docker compose build backend`) e
validado rodando; frontend rodado com `npm run dev` e testado de ponta a
ponta com Playwright (Chromium headless e Edge, desktop 1280px e mobile
390px) contra a API real — Home (categorias + destaques), Catálogo (filtros
de categoria/tamanho/cor + ordenação, card com imagem real e badge
"Indisponível", estado vazio), Detalhe do produto (galeria de imagens,
lista de variações com disponibilidade) — sem erros de console, TypeScript
e `oxlint` limpos. Dados de teste usados na validação foram desativados/
removidos ao final (a limpeza completa do banco de dev — poluído por dados
de teste acumulados de sprints anteriores, não só desta sessão, já que ainda
não há Testcontainers isolando os testes — ficou pendente de aprovação
manual do usuário para uma operação de `TRUNCATE`).

---

### Sprint 08 — Compra via WhatsApp ✅ Concluída e validada (2026-09-11)

Adicionado em `frontend/`:
- `utils/whatsapp.ts` — `buildWhatsAppLink(productName, variant, quantity, price)`
  monta a mensagem (mesmo formato do exemplo da seção 7 do doc original) e
  o link `https://wa.me/{numero}?text=...`. Número lido de
  `VITE_WHATSAPP_NUMBER` (`.env`).
- `components/product/VariantList.tsx` deixou de ser só leitura: cada linha
  virou um `<button>` clicável (seleciona a variação), desabilitado quando
  `available` é `false`, com destaque visual (borda) na variação
  selecionada.
- `components/product/PurchaseWhatsApp.tsx` (+ `.module.css`) — aparece só
  depois de uma variação selecionada: campo de quantidade (`min=1`,
  `max=stockQuantity` da variação, clampado no `onChange`) e botão "Comprar
  pelo WhatsApp" (`<a target="_blank">` com o link montado).
- `pages/ProductDetail.tsx` passou a guardar a variação selecionada em
  estado local; se **nenhuma** variação do produto está disponível, mostra
  "Produto indisponível no momento." em vez do seletor (tratamento de
  produto indisponível pedido pela sprint).

**Decisão técnica (trade-off apresentado e escolhido nesta sessão):**
- **Seleção por variação única** (a linha já combina tamanho+cor+estoque),
  em vez de dois `<select>` separados de tamanho e cor — o doc original
  descreve o fluxo como "cliente seleciona a variação" (uma ação), a
  estrutura de dados já vem pronta da Sprint 05
  (`GET /api/products/{id}/variants`) e evita ter que calcular/desenhar
  combinações tamanho×cor inválidas na tela.

**Número de WhatsApp:** por pedido do dono do projeto, usado o número
pessoal dele **como placeholder de teste** (`VITE_WHATSAPP_NUMBER` no
`.env` do frontend) — troca para o número real da loja era uma tarefa
pendente para quando o MVP fosse pra deploy. Já foi trocado pelo número
real da dona da loja (`55 87 9 9990-1960`) numa sessão posterior.

**Testes:** funcionalidade validada manualmente via Playwright (Edge,
desktop e mobile) contra a API real — seleção de variação, ajuste de
quantidade, geração do link `wa.me` com o texto correto (conferido
decodificando a URL), e o estado de "produto indisponível" quando nenhuma
variação tem estoque. Sem testes automatizados novos (é lógica só de
frontend, sem regra de negócio no backend) — `tsc` e `oxlint` limpos.

---

### Sprint 09 — Frontend administrativo ✅ Concluída e validada (2026-09-11)

Adicionado em `frontend/`:
- `auth/session.ts` — guarda a sessão (`token`, `tokenType`, `name`, `email`,
  `role`) em `localStorage`; `auth/AuthContext.tsx` expõe `login`/`logout`/
  `session` via React Context; `admin/ProtectedRoute.tsx` redireciona pra
  `/admin/login` quando não há sessão.
- `api/client.ts` ganhou `apiPost`/`apiPut`/`apiPatch`/`apiDelete`/
  `apiUpload`, todos anexando `Authorization: Bearer` quando `auth: true`
  (padrão pras rotas admin) — em 401 limpa a sessão e redireciona pro
  login automaticamente.
- `api/admin/*.ts` (products, categories, sizes, colors, inventory,
  variants, images) — um módulo por recurso administrativo.
- `admin/AdminLayout.tsx` — sidebar com navegação (Dashboard, Produtos,
  Categorias, Estoque) e botão de logout.
- `admin/pages/Login.tsx`, `Dashboard.tsx`, `Categories.tsx`,
  `ProductsList.tsx`, `ProductForm.tsx`, `Inventory.tsx`.
- `admin/components/VariantManager.tsx` e `ImageManager.tsx` — usados
  dentro do `ProductForm` (só aparecem depois do produto já criado, já
  que variação/imagem exigem um `productId`).

**Lacuna de API descoberta e corrigida nesta sessão (igual ao padrão da
Sprint 07):** não existia nenhum jeito de listar/ver produtos inativos
pela API — só o público `GET /api/products` (só ativos). Sem isso, a tela
"Produtos" do admin não conseguia mostrar nem editar produtos desativados.
Adicionado `GET /api/admin/products` (todos os produtos, reaproveitando o
`ProductSummaryResponse` da Sprint 07) e `GET /api/admin/products/{id}`
(qualquer produto, ativo ou não) em `ProductAdminController` +
`ProductService` (`findAllForAdmin`, `findByIdForAdmin`; a lógica de
enriquecimento com imagem de capa/disponibilidade foi extraída pra um
método privado `toSummaries` compartilhado com o catálogo público).
`GET /api/admin/inventory` (Sprint 05) já listava todas as variações de
todos os produtos, então os números de estoque do dashboard não precisaram
de nenhuma mudança no backend.

**Decisões técnicas (trade-offs apresentados e escolhidos nesta sessão):**
- **Token em `localStorage`**, lido por um Context no boot da aplicação —
  simples, sem refresh token (mesma decisão da Sprint 03: só access token).
- **Formulários com `useState` simples**, sem `react-hook-form`/`zod` — a
  validação de verdade já é o Bean Validation do backend; os formulários
  admin não são complexos o bastante pra justificar a dependência.
- **Sem tela própria de tamanhos/cores** — o doc original não lista essa
  tela na Sprint 09, mas sem cadastrar tamanho/cor não dá pra criar
  variação nenhuma; resolvido cadastrando-os inline dentro do
  `VariantManager` do próprio formulário de produto, sem inventar uma tela
  nova fora do escopo descrito.
- **Confirmação de exclusão via `window.confirm`** (produto e variação) —
  suficiente para o MVP, evita construir um componente de modal só pra
  isso.
- **Estoque "baixo"** definido como `stockQuantity <= 5` (constante no
  frontend, `LOW_STOCK_THRESHOLD`) — o doc pede identificar estoque baixo
  mas não define o limiar; 5 é um valor de partida razoável, fácil de
  ajustar depois se a proprietária achar melhor outro número.

**Testes:** 3 novos no backend (2 unitários em `ProductServiceTest`
cobrindo `findAllForAdmin`/`findByIdForAdmin`, 1 de integração em
`ProductAdminControllerTest`) — 72 testes passando no total, `BUILD
SUCCESS`. Sem testes automatizados novos no frontend (mesma decisão da
Sprint 08).

**Validação real:** backend rebuildado e validado rodando; frontend
testado de ponta a ponta com Playwright (Edge) contra a API real —
redirecionamento de rota protegida sem sessão, login, dashboard com os 4
números, CRUD de categoria, criação de produto com redirecionamento pro
formulário de edição, cadastro de variação, upload de imagem, alteração
de estoque na tela de Estoque (conferida via API depois), logout e
reproteção da rota — sem erros de console, `tsc` e `oxlint` limpos. Dados
de teste (da validação manual e dos testes automatizados do backend, que
ainda rodam contra o banco de dev compartilhado) limpos com `TRUNCATE` ao
final.

---

## 6. Regras de processo que devem continuar sendo seguidas

(vindas do documento de especificação original, seção 18 — reforçar sempre)

1. Uma sprint por vez, nunca implementar tudo de uma vez.
2. Antes de implementar algo novo, explicar brevemente objetivo e decisões
   técnicas.
3. Evitar overengineering e bibliotecas sem necessidade real.
4. Separação clara Controller → Service → Repository; regra de negócio
   nunca no Controller.
5. Nunca expor entidades JPA diretamente pela API — sempre DTOs.
6. Validar dados recebidos (Bean Validation).
7. Migrations sempre via Flyway.
8. Escrever testes para regras de negócio relevantes.
9. Commits pequenos, um assunto por commit.
10. Quando houver mais de uma solução válida, apresentar os trade-offs
    antes de escolher (isso já vem sendo feito ativamente na conversa —
    ex: Lombok, DevTools, Actuator, MapStruct, Size/Color como
    entidade vs enum).

---

### Sprint 10 — Qualidade e documentação ✅ Concluída e validada (2026-09-11)

Antes de iniciar, foi feita uma auditoria real do projeto (não só por
memória — leitura de código, execução de testes, checagem de config) pra
levantar o que precisava entrar na sprint. Achados e o que foi feito:

**Testcontainers** — `AbstractIntegrationTest` (nova classe base em
`src/test/java/br/com/useautentica/backend/`) sobe um `PostgreSQLContainer`
único ("padrão singleton", iniciado uma vez em bloco estático e
reaproveitado por todas as ~21 classes de teste, sem restart por classe).
Todas as classes que usavam `@SpringBootTest` passaram a estender essa
base; `@ActiveProfiles("test")` saiu de cada arquivo e migrou pra lá
(é herdado). O banco de dev **nunca mais é tocado pelos testes** — o
problema de poluição documentado nas Sprints 07/08/09 está resolvido.

Achado real no caminho: rodar Testcontainers de dentro do container Maven
(sem Maven local instalado, mesmo padrão de todas as sprints anteriores)
no Docker Desktop for Windows exige duas variáveis de ambiente —
`TESTCONTAINERS_RYUK_DISABLED=true` (o container "Ryuk" de limpeza
automática não é alcançável nesse cenário de Docker-fora-de-Docker) e
`TESTCONTAINERS_HOST_OVERRIDE=host.docker.internal` (sem isso, o driver
tenta `172.17.0.1`, que não roteia pro Postgres efêmero nesse ambiente).
Comando completo documentado no README raiz.

Dependências adicionadas (versões geridas pelo próprio
`spring-boot-starter-parent` 4.1.1, sem precisar fixar manualmente):
`spring-boot-testcontainers`, `org.testcontainers:testcontainers-junit-jupiter`,
`org.testcontainers:testcontainers-postgresql` (nomes de artefato com
prefixo `testcontainers-` — mudou no Testcontainers 2.x).

**Swagger/OpenAPI** — `springdoc-openapi-starter-webmvc-ui` 3.1.1 (a
versão 2.x é pra Spring Boot 3; a série 3.x acompanha o Boot 4). UI em
`/swagger-ui/index.html`, documento em `/v3/api-docs` (26 endpoints
documentados automaticamente a partir dos controllers/DTOs existentes,
sem anotação manual endpoint a endpoint — decisão consciente pra não
overengenheirar uma sprint de "qualidade"). `OpenApiConfig` define só
metadados (título/descrição) e o esquema de autenticação Bearer, o que já
habilita o botão "Authorize" pra testar rotas `/api/admin/**` direto pela
UI colando o token do login.

**Testes faltantes** — os endpoints de edição (`PUT`) de produto,
categoria, tamanho, cor e variação não tinham nenhum teste (só
criar/excluir/estoque tinham). Adicionados 7 testes de integração cobrindo
o caminho de sucesso e as validações de conflito de cada um
(`updatesProduct`, `rejectsUpdateWithInactiveCategory`, `updatesCategory`,
`rejectsUpdateWithDuplicateName`, `updatesSize`, `updatesColor`,
`rejectsUpdateWithDuplicateSizeColorCombination`). 79 testes no total.

**Tratamento de erros** — o projeto não tinha um único `Logger` em lugar
nenhum; o catch-all genérico do `GlobalExceptionHandler` (`Exception.class`
→ 500) engolia qualquer erro inesperado sem deixar rastro. Adicionado
`log.error(...)` com a exceção completa nesse handler.

**Revisão de arquitetura/código** — removido o pacote `mapper/` (só tinha
um `.gitkeep`, nunca foi usado — o mapeamento DTO↔entidade sempre foi
manual, inline nos services, consistente com a decisão de não usar
MapStruct). CORS, `SecurityConfig` e JWT revisados e considerados
adequados pro estágio atual (CORS já tinha comentário pra revisão antes
de deploy real; sem alteração necessária agora, já que não existe origem
de produção ainda). Upload de imagem valida só o `Content-Type` enviado
pelo cliente (spoofável) — risco aceito por ora por ser endpoint
admin-only, registrado aqui como limitação conhecida em vez de
resolvido silenciosamente.

**`.env.example`** do backend ganhou `STORAGE_LOCAL_BASE_PATH`, que
faltava desde a Sprint 06.

**README** — não existia um README na raiz do repositório (apesar do
registro da Sprint 01 mencionar um "README inicial" como entregável, ele
nunca chegou a ser commitado). Criado do zero, cobrindo objetivo,
funcionalidades, tecnologias, arquitetura, estrutura do projeto, como
rodar, como configurar, como testar (com o comando completo do
Testcontainers) e decisões técnicas relevantes. `frontend/README.md`
também trocado do boilerplate padrão do Vite por um README específico do
projeto. Documentação de arquitetura e decisões técnicas **não** ganhou
um arquivo dedicado separado — decisão consciente de manter tudo em dois
lugares (README pro resumo, `docs/historico-do-projeto.md` pro histórico
completo) em vez de um terceiro documento redundante.

**Docker Compose** considerado completo pro escopo do MVP como está
(Postgres + backend) — o frontend roda via `npm run dev` por decisão de
projeto (SPA em modo dev), não foi containerizado.

**Validação real:** 79 testes via Testcontainers, `BUILD SUCCESS`;
`docker compose build backend` + restart validados; Swagger UI e
`/v3/api-docs` conferidos batendo 26 paths documentados; `tsc`/`oxlint`
do frontend limpos.

---

### Preparação para deploy (em andamento, 2026-09-11)

Antes de publicar o MVP, o usuário decidiu resolver primeiro os dois
pontos que já estavam sinalizados como "revisar antes de produção":

- **CORS configurável** — `CorsConfig` tinha as origens permitidas
  hardcoded (`localhost:5173`/`localhost:3000`), o que impediria o
  front-end publicado de acessar a API sem uma alteração de código. Agora
  lê de `app.cors.allowed-origins` (env `CORS_ALLOWED_ORIGINS`, lista
  separada por vírgula), com o mesmo default de dev quando a variável não
  é definida. `docker-compose.yml` e `.env.example` atualizados. Em
  produção, basta definir `CORS_ALLOWED_ORIGINS` com o domínio real do
  front-end — sem precisar recompilar.

- **Upload de imagem validado pelo conteúdo real, não pelo Content-Type
  declarado** — `ProductImageService` confiava em `file.getContentType()`,
  valor enviado pelo próprio cliente no multipart e portanto forjável (um
  arquivo malicioso podia se declarar `image/jpeg` e ser aceito). Agora a
  validação lê os primeiros bytes do arquivo e reconhece a assinatura
  real (magic numbers) de JPEG, PNG e WEBP; a extensão salva em disco
  também passou a vir dessa detecção, não mais do nome original enviado
  pelo cliente (fechando outra brecha: um arquivo podia se chamar
  `foto.svg` e ainda assim ser salvo com essa extensão, mesmo que o
  conteúdo real fosse outra coisa). `ImageStorageService.store` mudou de
  assinatura pra receber a extensão já resolvida. Validado ao vivo contra
  o container real: arquivo com bytes de PDF declarando `image/jpeg` foi
  rejeitado (422); JPEG real com nome `fake_name.svg` foi aceito e salvo
  como `.jpg`.

- **Dois bugs de tratamento de erro encontrados durante essa validação
  manual e corrigidos de imediato:**
  - `DELETE` de produto com imagens cadastradas quebrava com 500 bruto
    (`ConstraintViolationException` por FK), a mesma classe de problema já
    resolvida antes para variações (`PRODUCT_HAS_VARIANTS`). Adicionado o
    mesmo tipo de guarda em `ProductService.delete`, agora retornando 422
    `PRODUCT_HAS_IMAGES` com mensagem orientando a remover as imagens
    antes de excluir.
  - Chamar um método HTTP não suportado numa rota existente (ex.: `DELETE`
    em `/api/admin/categories/{id}`, que só aceita `PATCH .../active`,
    já que categoria não tem exclusão definitiva) também caía no
    catch-all genérico e virava 500 em vez do 405 correto. Adicionado um
    `@ExceptionHandler(HttpRequestMethodNotSupportedException.class)`
    dedicado em `GlobalExceptionHandler`.

  Os dois só ficaram visíveis com clareza graças ao logging adicionado
  antes (etapa de qualidade e documentação) — sem log, o 500 genérico não
  dava nenhuma pista da causa real.

---

### Deploy em produção (2026-09-12) ✅ No ar

MVP publicado, 100% em serviços com tier gratuito:

- **Banco:** [Neon](https://neon.tech) (Postgres serverless). Connection
  string convertida pro formato JDBC (`DB_URL`/`DB_USER`/`DB_PASSWORD`
  separados, `channel_binding` removido da URL por não ser reconhecido
  pelo driver pgjdbc). As 7 migrations do Flyway rodaram limpas no
  primeiro boot.
- **Imagens:** migrado de disco local para **Cloudinary** (25GB grátis)
  especificamente por causa do deploy — a maioria dos provedores free
  tier (Render incluso) tem disco efêmero, que seria apagado a cada
  redeploy. `ImageStorageService` ganhou uma segunda implementação,
  `CloudinaryImageStorageService`, ativada via `@Profile("prod")`
  (`LocalImageStorageService` passou a ser `@Profile("!prod")`,
  continua valendo pra dev/test). `resolveAssetUrl` no frontend agora
  aceita URLs absolutas (Cloudinary) além de relativas (storage local).
- **Backend:** [Render](https://render.com), Web Service Docker, usando
  o `Dockerfile` já existente sem alterações. Precisou de um ajuste real:
  `server.port` passou a ler `${PORT:${APP_PORT:8080}}` — Render injeta
  a porta via `PORT`, diferente da `APP_PORT` usada localmente; sem
  isso o health check do provedor teria falhado.
- **Frontend:** [Vercel](https://vercel.com), build estático do Vite
  (`VITE_API_BASE_URL` apontando pro Render, `VITE_WHATSAPP_NUMBER`
  mantido).
- **CORS:** `CORS_ALLOWED_ORIGINS` no Render atualizado com o domínio
  real do Vercel, mantendo os `localhost` de dev na lista.
- **Credenciais de produção:** email do admin mantido
  (`admin@useautentica.com`), senha e `JWT_SECRET` trocados por valores
  novos, específicos de produção (nunca reaproveitar segredo de dev em
  prod). Validado ao vivo: upload de imagem real (Render → Cloudinary,
  confirmado via API administrativa do Cloudinary, não só o CDN — o CDN
  cacheia com `immutable`, então continua respondendo 200 por um tempo
  mesmo depois do arquivo já ter sido removido na origem) e exclusão,
  de ponta a ponta contra o ambiente real antes de liberar pro uso.
- **Banco de dados de produção zerado de propósito** — as categorias e
  produtos de teste usados ao longo de todo o desenvolvimento (fotos
  placeholder, nomes tipo "Vestido Caro") foram removidos direto via
  SQL (a API não permite hard delete de produto/categoria com
  variação/vínculo, por design). A dona da loja cadastra tudo do zero.
  Tamanhos padrão (PP/P/M/G/Único) continuam seedados automaticamente.
- **Cold start do Render free tier** — o serviço dorme após 15 min sem
  tráfego; a primeira visita depois disso pode levar até ~1 min pra
  responder. A primeira tentativa de mitigação foi um workflow do GitHub
  Actions (`.github/workflows/keep-alive.yml`), abandonado porque o
  gatilho `schedule` simplesmente não disparava (a documentação do
  próprio GitHub trata execuções agendadas como "best-effort"). Foi
  substituído por um job no **cron-job.org** batendo em `/api/health` a
  cada 10 minutos, dentro do limite de 750h/mês grátis do Render.
  Como isso nunca é 100% garantido, `LoadingIndicator` também passou a
  mostrar, depois de 4s de espera, uma mensagem explicando que o
  servidor pode estar "acordando" — antes disso a tela só girava sem
  explicação nenhuma, parecendo travada.
- **CI** — `.github/workflows/ci.yml` roda a suíte de testes do backend
  (Testcontainers funciona nativamente no runner do GitHub, sem os
  contornos de Docker-em-Docker necessários localmente) e lint+build do
  frontend a cada push/PR nas branches `main`/`develop`.
- **Branch `develop`** criada a partir da `main` como preparação para o
  fluxo de trabalho pós-deploy (a `main` passa a ser a branch que os
  provedores observam pra redeploy automático) — a troca efetiva de
  fluxo de trabalho para usar a `develop` no dia a dia ainda não
  aconteceu, fica a critério do usuário quando retomar o desenvolvimento.

URLs de produção: `https://use-autentica-store.onrender.com` (API) e
`https://use-autentica-store.vercel.app` (loja).

### Consumo indevido da cota de compute do Neon (2026-09-25) ✅ Corrigido

O Neon avisou por e-mail que 80,3 das 100 CU-hours mensais do plano free
já tinham sido consumidas — com a loja **sem nenhum produto cadastrado e
sem nenhum cliente acessando**. Investigação e correção:

- **Sintoma enganoso** — o gráfico de monitoramento do Neon parecia
  mostrar só 3 picos isolados por dia, sugerindo uso esporádico. Era
  leitura errada: aqueles picos eram autoscaling *acima* do mínimo, e a
  linha contínua de RAM logo acima do zero era o compute ligado o tempo
  todo. Os logs do Render também não ajudavam — apareciam vazios há 7
  dias, o que na verdade é esperado, já que o Spring Boot não registra
  requisições HTTP por padrão e o app só recebia pings de health.
- **Evidência que fechou o diagnóstico** — via API do Neon, o endpoint
  tinha `started_at: 2026-09-12T15:43:32Z` e `current_state: active`, ou
  seja, ligado ininterruptamente desde o dia do deploy: 286,2h ativas de
  315,6h decorridas (90,7%). O `pg_stat_activity` mostrou uma conexão
  externa viva, `application_name = 'PostgreSQL JDBC Driver'` — o backend
  no Render. Descartados por evidência: containers Docker locais
  (parados havia 12 dias), tarefas `@Scheduled` (não existem), CI
  (usa Testcontainers descartáveis) e branches extras (só existe uma).
- **Causa raiz** — o ping do cron-job.org a cada 10 min impede o Render
  de hibernar (limite de 15 min), então a JVM nunca morre; com a JVM
  viva, o HikariCP mantinha conexão aberta com o Neon 24h por dia; e o
  Neon **não suspende o compute enquanto houver conexão de cliente
  aberta**, mesmo sem query nenhuma. Resultado: 0,25 CU (o mínimo)
  queimando continuamente, ~180 CU-hours/mês contra as 100 disponíveis.
- **Correção** — `minimum-idle: 0` e `idle-timeout: 60000` no HikariCP
  (`application.yml`). O pool passa a devolver as conexões após 1 min
  ocioso, liberando o banco para hibernar. O keep-alive do Render pode
  continuar normalmente, porque `/api/health` não consulta o banco —
  mantém-se o benefício de evitar o cold start de ~1 min do Render,
  pagando o cold start do Neon só na primeira consulta após ociosidade.
- **Validação** — localmente, após tráfego real nos endpoints de
  categorias e produtos havia 2 conexões JDBC abertas; 90s depois,
  0 conexões. Antes da mudança elas ficariam abertas indefinidamente.
  Em produção, 10 min após o merge o compute suspendeu pela primeira vez
  em 13 dias (`current_state: idle`), encerrando a sessão iniciada em
  12/09. Medido na sequência: `GET /api/categories` com o banco suspenso
  levou **3,1s**; a chamada seguinte, já com ele acordado, **0,55s** —
  ou seja, o custo real de acordar o banco é de ~2,5s, não o ~1s que a
  documentação do Neon sugere. Ainda assim é ~20x menor que o cold start
  do Render, e só afeta a primeira visita após 5 min de inatividade.

Lição que vale para qualquer serviço serverless com cobrança por tempo
ativo: manter a aplicação "quente" de propósito pode manter o banco
acordado junto, sem nenhuma query sendo executada.

## 7. Próximo passo

**MVP concluído e publicado.** Todas as 10 sprints do plano original
foram entregues, validadas e o site está no ar (ver "Deploy em produção"
acima). Os critérios de conclusão da seção 20 (topo deste documento)
estão atendidos: login, CRUD de categorias/produtos/variações/estoque,
catálogo público com filtro, compra via WhatsApp, API documentada, banco
versionado via Flyway, testes das regras de negócio principais, projeto
reproduzível via Docker Compose, README explicando como rodar.

Não há próxima sprint definida — os próximos passos possíveis são os do
roadmap (seção 17, topo do documento) e do backlog pós-MVP (seção 10
abaixo), a critério do dono do projeto: começar o roadmap V2 (pedidos,
histórico, métricas de intenção de compra via cliques no WhatsApp — já
esboçado na seção 10), passar a usar a branch `develop` no dia a dia
(criada mas ainda não adotada, ver "Deploy em produção"), ou simplesmente
deixar a loja rodando como está enquanto a dona cadastra os produtos reais.

## 8. Regras de processo combinadas ao longo das sessões

Além da seção 18 do documento original:

- Commits: usar Conventional Commits, um assunto por commit, nunca agrupar
  mudanças não relacionadas. Não incluir atribuição de IA nos commits deste
  repositório.
- Comentários no código: curtos, só quando o "porquê" não é óbvio. Não
  referenciar número de sprint nem anunciar planos futuros em comentários —
  isso apodrece; esse tipo de contexto fica neste documento, não no código.
- Ao finalizar uma sprint, atualizar este documento (seção 5 e a seção
  "Próximo passo") antes de seguir para a próxima, para ele continuar
  servindo como checklist entre sessões.
- Não escrever código, testes ou tratamento de erro que dependam de como
  vai ficar uma sprint futura ainda não implementada — nem pra "só validar
  algo agora". Se testar algo exige assumir a existência de uma rota/entidade
  que só vai existir depois, é sinal de que está fora de escopo da sprint
  atual (aconteceu na Sprint 03: um teste que assumia a ausência de
  endpoints da Sprint 04 acabou puxando uma correção de exception handler
  que não era o foco da sprint).

---

## 9. Identidade visual da marca (Use Autêntica)

Manual de marca recebido do dono do projeto em 2026-09-10, arquivo original
em `docs/identidade-visual/manual-marca.pdf` (versionado no Git). Usar
sempre como referência de cores e tipografia a partir da Sprint 07
(frontend). O resumo abaixo foi transcrito manualmente a partir do manual —
conferir o PDF original em caso de dúvida de detalhe visual (ex: variações
do logo, texturas de fundo).

### Logo

- Nome da loja: **use autêntica** (minúsculo no logo), tagline "MODA
  FEMININA".
- Monograma: "UA" com um coraçãozinho embutido.
- Versões: principal (monograma + nome + tagline), horizontal (monograma +
  nome ao lado), e versão para fundos escuros (fundo marrom profundo).

### Paleta de cores

| Nome | Hex | Uso |
|---|---|---|
| Marrom Dourado | `#8A5D16` | Logo, destaques, botões principais, elementos de destaque |
| Caramelo Elegante | `#A0783C` | Elementos secundários, ícones, detalhes, hover |
| Bege Nude | `#D8C5A8` | Fundos, áreas suaves, componentes |
| Off-White | `#F7F3EC` | Fundo principal, contraste leve |
| Marrom Profundo | `#3B2A18` | Textos, ícones, rodapés, contraste |

### Tipografia

- Títulos e destaques: **Cormorant Garamond** (serifada).
- Textos e informações: **Montserrat** (sans-serif).
- Ambas são Google Fonts — decidir na Sprint 07 se serão importadas via
  `@fontsource` (pacote npm) ou via link do Google Fonts no `index.html`
  (apresentar esse trade-off antes de escolher, como de costume).

### Estilo / conceito visual

Elegante, feminino, sofisticado e minimalista. Espaço em branco generoso,
tons neutros e quentes, detalhes em marrom dourado. Visual clean, moderno e
atemporal, com foco na experiência de compra e na beleza dos produtos.
Elementos gráficos de apoio: monograma, coraçãozinho, linha fina, moldura
simples; texturas suaves (papel, tecido) em fundos quando fizer sentido.

### Botões e componentes (referência visual, não funcional ainda)

- Botão principal: fundo `#8A5D16`, texto claro.
- Hover do botão principal: tom mais escuro de marrom.
- Botão secundário: outline, sem preenchimento.
- Card de produto: imagem, nome, preço, avaliação em estrelas, botão de
  ação.
- Ícones de referência no manual: busca, usuário, coração (favoritos),
  sacola, menu.

**Atenção de escopo:** o manual de marca mostra ícone de carrinho/sacola e
avaliação por estrelas como exemplo de estilo visual — isso **não** significa
que carrinho, favoritos ou avaliações entram no MVP. Esses recursos não
estão nas Sprints 07/08 nem no MVP (ver seção 7 e seção 17 no topo do
documento — carrinho/checkout são V4). Usar o manual só para cores,
tipografia e estilo dos componentes que já estão no escopo (cards de
produto, botões, layout).

---

## 10. Backlog pós-MVP (implementar só depois da Sprint 10)

Itens já discutidos e aprovados em conceito, mas deliberadamente adiados
para não atrasar o fechamento do MVP. Não implementar nada daqui antes da
Sprint 10 estar concluída.

### Métricas de "intenção de compra" no dashboard admin ✅ Implementado (2026-09-12, branch `develop`)

**Motivação:** o site não tem checkout próprio — a compra acontece no
WhatsApp, fora do sistema. Isso significa que a Use Autêntica nunca terá
dado de "venda concluída" dentro da aplicação. Cliques no botão de compra
são o único sinal de interesse mensurável que existe.

**O que foi implementado**, seguindo o esboço técnico original quase à
risca:
- Entidade `ProductClickEvent` (`id`, `product` N:1, `createdAt`) +
  migration `V8__create_product_click_events.sql`.
- `POST /api/products/{id}/whatsapp-click` (público, sem autenticação) —
  chamado no `onClick` do link em `PurchaseWhatsApp`, fire-and-forget
  (`.catch(() => {})`, nunca aguarda nem impede a abertura do WhatsApp).
- `GET /api/admin/dashboard/whatsapp-clicks` (admin) — cliques de hoje,
  da semana (janela rolante de 7 dias, não semana-calendário) e top 5
  produtos mais clicados (contagem histórica total, não só da semana).
- Dashboard ganhou 2 cards novos (hoje/semana) e um terceiro painel
  ("Produtos mais clicados no WhatsApp"), ao lado dos já existentes
  "Ações rápidas" e "Sem estoque".

**Bug real encontrado e corrigido durante a implementação:** a FK de
`product_click_events` para `products` não tinha `ON DELETE CASCADE` —
excluir um produto que já tivesse recebido algum clique quebraria com
500 bruto, a mesma classe de problema já vista com variações e imagens
(`PRODUCT_HAS_VARIANTS`/`PRODUCT_HAS_IMAGES`). Diferença aqui: clique é
histórico de interesse, não conteúdo do produto, então a solução não é
bloquear a exclusão (como nos outros dois casos) e sim deixar cascatear
— não faz sentido reter contagem de cliques de um produto que nem existe
mais. Testado explicitamente (`deletesProductWithWhatsAppClickHistory`).

**Trade-offs mantidos como estavam no esboço original:**
- Clique não é venda — é só um proxy de interesse; aceitável e é o padrão
  pra esse tipo de loja (comércio via WhatsApp sem checkout).
- Sem deduplicação por sessão/IP — um cliente que clica duas vezes conta
  duas vezes. Revisar se virar problema real.

Validado ao vivo (não só nos testes automatizados): clique real no botão
via navegador confirmado disparando a chamada sem bloquear a abertura do
WhatsApp, contagem refletindo corretamente no dashboard.

### Menu lateral (drawer) no admin mobile ✅ Implementado (2026-09-29, branch `develop`)

No mobile o menu do admin era uma tira horizontal com `overflow-x: auto`
e 5 itens. Num aparelho de ~390px os últimos ficavam fora da tela — tanto
que existia um `mask-image` só pra sinalizar que dava pra arrastar. Menu
que só aparece se a pessoa descobrir que precisa rolar é menu escondido.

Trocado por um drawer que abre pelo ícone de menu na barra superior:

- Todos os itens ficam visíveis de uma vez, com alvo de toque confortável.
- A barra superior caiu de duas linhas (logo + usuário, depois a nav) para
  uma faixa fina com ícone de menu e logo; o resto (nav, usuário, sair)
  foi pro drawer. A altura recuperada vai pro conteúdo, que nas telas de
  tabela do admin é onde faz falta.
- Fecha ao navegar, ao tocar no fundo escurecido e com `Esc`; rolagem do
  conteúdo travada enquanto aberto; respeita `prefers-reduced-motion`.
- Desktop segue idêntico — a sidebar fixa não mudou.

**Trade-off aceito:** drawer esconde a navegação atrás de um toque, o que
normalmente reduz descoberta. Aqui não pesa, porque quem usa o admin é uma
única pessoa que acessa todo dia — o custo de descoberta é pago uma vez.

Validado no navegador em viewport de 390x844 com o backend real: drawer
fora da tela quando fechado (`x: -280`) e alinhado quando aberto (`x: 0`),
`aria-expanded` alternando, os 5 itens visíveis simultaneamente, fechamento
confirmado nos três gestos, sidebar intacta no desktop, sem overflow
horizontal e sem erro no console.

### Correção: quantidade travada em 1 no celular ✅ Corrigido (2026-10-09, branch `develop`)

Reportado pelo usuário com a loja já em produção (21 produtos cadastrados):
no celular não dava para escolher a quantidade — o campo ficava preso em 1.

**Causa raiz:** em `PurchaseWhatsApp`, o `onChange` aplicava o limite a cada
tecla digitada:

```js
if (Number.isNaN(value)) return;
setQuantity(Math.min(Math.max(value, 1), variant.stockQuantity));
```

Ao apagar o campo para digitar outro número, o valor vira `""` — e
`Number("")` é `0`, não `NaN`, então a guarda não pegava esse caso.
`Math.max(0, 1)` devolvia 1 e, como o input era controlado, o "1"
reaparecia na hora. O campo nunca conseguia ficar vazio.

Só aparecia no celular porque no desktop se usa as setinhas do
`input type="number"`, que nunca passam pelo caminho do valor vazio —
e no iOS/Android essas setinhas não existem, deixando a digitação
(justamente o caminho quebrado) como única opção.

**Correção:** botões − / + com o valor guardado como texto, permitindo o
campo vazio durante a digitação. A quantidade válida é derivada do texto e
o limite só é aplicado no `blur`, nunca no meio da digitação. Os botões se
desabilitam no 1 e no limite do estoque, tornando a restrição visível em
vez de corrigir o número por baixo dos panos. O campo segue digitável, com
`inputMode="numeric"` para abrir o teclado numérico.

**Validado** em viewport de 390x844 contra a API de produção: − desabilitado
em 1; três cliques no + levam a 4; o campo **aceita ser apagado** (era o bug)
e digitar 7 resulta em 7; digitar 99 normaliza para 10 (o estoque) ao sair do
campo; + desabilitado no máximo; botões de 44x45px; a mensagem do WhatsApp
reflete a quantidade e o valor total (R$ 36,00 com 1 unidade, R$ 108,00 com
3); sem overflow horizontal e sem erro no console.

**Lição:** aplicar limite a cada tecla em input controlado quebra a edição.
O estado intermediário inválido (campo vazio) precisa ser permitido enquanto
se digita; normalize no `blur`.

### Exclusão definitiva de produtos, variações e cores ✅ Implementado (2026-12-09, branch `develop`)

Pedido do usuário ao voltar ao projeto: poder **excluir** de verdade — não
apenas desativar — cores e produtos já cadastrados, e que as imagens saiam
também do Cloudinary para liberar espaço na conta gratuita.

**Causa raiz do impasse.** O `DELETE /api/admin/products/{id}` existia e o
botão "Excluir" já estava na tela, mas era inalcançável na prática:

- `ProductService.delete` barrava o produto com `PRODUCT_HAS_VARIANTS` se
  houvesse qualquer variação, e com `PRODUCT_HAS_IMAGES` se houvesse
  qualquer imagem — mandando "desative o produto em vez de excluí-lo".
- `ProductVariantService.delete`, apesar do nome e do verbo HTTP `DELETE`,
  só fazia `variant.setActive(false)`. A linha continuava na tabela, então
  `existsByProductId` seguia `true` para sempre.

Ou seja: para excluir o produto era preciso remover as variações, e remover
as variações não removia nada. Nenhum produto com variação podia ser
excluído, nunca.

**O que mudou:**

- `ProductVariantService.delete` passou a excluir a linha de fato
  (`productVariantRepository.delete`). O botão da tabela de variações virou
  "Excluir" e deixou de ser escondido para variações inativas — sem isso as
  variações já desativadas pelo soft delete antigo ficariam impossíveis de
  apagar pela interface.
- `ProductService.delete` perdeu as duas guardas e passou a apagar em
  cascata: imagens, variações e o produto, com `flush()` explícito para a
  ordem das FKs falhar dentro da transação, e não no commit.
  (`product_variants` e `product_images` referenciam `products` sem
  `ON DELETE CASCADE`; só `product_click_events` cascateia.)
- As imagens saem do storage **depois** do flush, cada uma em `try/catch`
  com log. Se o Cloudinary falhar, sobra arquivo órfão — que custa espaço,
  mas é melhor que desfazer a exclusão ou deixar produto com imagem
  quebrada. O `ImageStorageService.delete` já existia e já era usado na
  exclusão de imagem individual; não precisou de código novo de storage.
- `ColorService.delete` + `DELETE /api/admin/colors/{id}` são novos, com
  guarda `COLOR_IN_USE` quando a cor está em alguma variação. Aqui a guarda
  faz sentido (ao contrário da de produto): apagar uma cor em cascata
  destruiria estoque de vários produtos de uma vez, sem o usuário ver. Como
  as variações agora são excluíveis, o caminho existe — apaga a variação,
  depois a cor.
- No admin, "Excluir cor" fica ao lado do select de cor do formulário de
  variação, reaproveitando o select que já era o seletor de cores (não há
  tela de listagem de cores). O `confirm` do produto passou a avisar que
  variações e imagens vão junto.

**Não entrou:** tamanhos continuam sem exclusão (só desativar) — mesmo
problema, não foi pedido. A coluna "Status" da tabela de variações ficou
praticamente decorativa, já que nada mais marca variação como inativa; o
campo `active` foi mantido na entidade e no DTO.

**Validado:** suíte completa contra Postgres real (Testcontainers,
`postgres:16-alpine`) — **90 testes, `BUILD SUCCESS`**. Confirma a ordem das
FKs na cascata de `ProductService.delete` (imagens e variações saem antes do
produto, forçado pelo `flush()`) e os quatro testes novos de integração:
`deletesProductWithItsVariantsAndImages`, `deletesUnusedColor`,
`rejectsDeleteWhenColorIsUsedByVariant` e `deletesVariant` (o `PUT` numa
variação já excluída agora dá 404 `VARIANT_NOT_FOUND`, antes dava 200 por
causa do soft delete). Nos unitários, dois novos em `ProductServiceTest`
(cascata com imagem + storage, e exclusão que sobrevive a falha do storage) e
dois em `ColorServiceTest`. Frontend: `tsc --noEmit` e `oxlint` limpos.

**Como rodar os testes sem o container Maven.** Existe uma alternativa ao
procedimento das sprints, útil quando o Docker está disponível mas não se quer
subir o compose: o Maven que vem com o IntelliJ, em modo offline contra o
`~/.m2` já populado, com o JDK 21 local.

```sh
cd backend
export JAVA_HOME="C:/Program Files/Java/jdk-21"
export TESTCONTAINERS_RYUK_DISABLED=true
"$HOME/AppData/Local/Programs/IntelliJ IDEA Ultimate 2025.3/plugins/maven/lib/maven3/bin/mvn" -o -B test
```

Duas pegadinhas custaram tempo aqui:

- **Não** exportar `TESTCONTAINERS_HOST_OVERRIDE=host.docker.internal`. O
  README pede essa variável, mas ela só vale quando o Maven roda *dentro* de
  um container; com o Maven no host ela faz o JDBC apontar para o lugar
  errado e todo teste de integração falha com `SQL State 08001`
  ("a tentativa de conexão falhou"). `TESTCONTAINERS_RYUK_DISABLED=true`
  continua necessário no Windows.
- O caminho do Maven muda quando o IntelliJ é atualizado (era
  `C:/Program Files/JetBrains/IntelliJ IDEA Community Edition 2025.2.3`,
  virou o Ultimate em `AppData/Local/Programs`). Se `mvn` não existir,
  procure com `find` em vez de assumir o caminho antigo.

### Tela de tamanhos e cores, e vitrine só com produto vendável ✅ Implementado (2026-12-10, branch `develop`)

Pedido do usuário: melhorar a usabilidade do fluxo de criação/exclusão de
produtos, que estava confuso. A análise do admin apontou um problema grave e
vários atritos; este round atacou os três de maior retorno.

**O produto ia para o ar antes de estar pronto, em silêncio.** `Product`
nasce `active = true` e a query do catálogo não exigia variação nenhuma. No
segundo em que a dona clicava "Criar produto", o item já estava na vitrine
pública, sem foto e com o selo "Indisponível" — e ela ainda estava na metade
do cadastro, porque variações e imagens só aparecem *depois* de salvar.

A primeira ideia foi fazer o produto nascer inativo, mas o usuário recusou:
exigir ativação manual complica o fluxo. A solução adotada é melhor e dá
menos código — **derivar a publicação da completude**: `findActiveForCatalog`
ganhou `AND EXISTS (variação ativa)`.

- Produto sem variação → fora da vitrine. Está inacabado, não escondido.
- Produto com variação e sem estoque → continua na vitrine com
  "Indisponível", que é exatamente para isso que o selo existe.
- `active` segue sendo só o interruptor manual.

Nenhum passo novo: ela cria, adiciona as variações, e o produto entra sozinho
quando vira vendável. O vazio da tabela de variações agora explica isso
("enquanto isso, o produto não aparece na loja"). `findByActiveTrue()`, que
era código morto, foi removido.

**Tela "Tamanhos e cores"** (`/admin/tamanhos-e-cores`). Antes não existia:
tamanho e cor só nasciam dentro do formulário de variação e nunca morriam.
`setSizeActive`, `updateSize`, `setColorActive` e `updateColor` existiam na
camada de API do frontend e **não eram chamados de lugar nenhum** — um
tamanho digitado errado ficava para sempre no select de todos os produtos.

A tela lista os dois, com editar / ativar / desativar / excluir, e dá uso a
essas quatro funções. No backend entrou `DELETE /api/admin/sizes/{id}` com
guarda `SIZE_IN_USE`, espelhando o que já existia para cor. Com isso saiu o
botão "Excluir cor" que tinha sido pendurado no select de cor do formulário
de variação — era um paliativo e ficava onde ninguém procuraria. O texto do
formulário passou a dizer que tamanho e cor valem para a loja inteira e a
apontar para a tela nova.

**A foto do produto novo podia falhar sem ninguém saber.** O `catch` do
upload em `ProductForm` estava vazio: o upload falhava, ela era levada para a
tela de edição sem aviso e achava que a foto tinha subido. Agora o erro viaja
no state da navegação e aparece na tela de edição ("Produto criado, mas a
foto não subiu...").

**Validado:** 96 testes, `BUILD SUCCESS`, com dois testes novos de catálogo
(`keepsProductOutOfCatalogUntilItHasAVariant` e
`keepsProductInCatalogWhenStockRunsOut`) e quatro de tamanho. Frontend com
`tsc` e `oxlint` limpos. Conferido também no navegador contra o compose
local: criar produto → vitrine vazia → adicionar variação → produto aparece;
criar/editar cor na tela nova; e a exclusão em cascata de um produto com
variação pela API (204).

**Não entrou:** escolher a foto de capa (os endpoints de imagem são só POST e
DELETE, a capa é a primeira do upload); badge de "incompleto" na lista de
produtos, que exigiria um campo novo no `ProductSummaryResponse`; e
padronizar o vocabulário de ações ("Desativar/Excluir/Remover" convivem). O
CSS da tela nova é cópia do de Categorias — é o padrão da casa, cada página
do admin tem o seu, mas é duplicação.

### Ajuste de rota: CI vermelho e validação no celular

**O CI quebrou no push.** `DashboardAdminControllerTest` falhou no Linux
(`$.clicksToday` esperava 2 e veio 3) passando no Windows. Não era regressão:
o teste afirmava totais absolutos de clique contra o banco do Testcontainers,
que é **compartilhado por toda a suite**. Os dois testes novos de catálogo
mudaram a ordem das classes no Surefire e o Dashboard passou a rodar depois
do `ProductControllerTest`, que deixa um clique a mais. O teste agora mede a
variação (lê o dashboard antes e depois dos cliques) em vez do valor
absoluto, e o ranking é conferido por ordenação, não por posição fixa.
Validado com `-Dsurefire.runOrder` em `alphabetical`, `reversealphabetical` e
`random`: 96 testes, `BUILD SUCCESS` nos três.

**O admin é usado majoritariamente no celular**, então a validação passou a
ser feita em viewport de 390x844 com o Chrome instalado dirigido por
`playwright-core` (sem baixar browser). Três defeitos reais apareceram, todos
invisíveis no desktop:

- **A tela de editar produto alargava a página** (`innerWidth` virava 438 num
  viewport de 390). O culpado era o `input[type=file]` escondido do
  `FileInput`: ele é `position: absolute`, mas as telas que usam o componente
  têm `.field input { width: 100% }` no mobile — seletor mais específico que
  o `.hiddenInput { width: 1px }`. Sem ancestral posicionado, ele se
  dimensionava pelo bloco inicial. Resolvido com `position: relative` no
  `.wrapper` do `FileInput`.
- **Os botões "Excluir" das variações mediam 41x15px.** O bloco mobile do
  `VariantManager` empilha a tabela em cartões, mas não tinha a regra de
  `.linkButton` que Categorias e Produtos já têm. O link de voltar do
  formulário de produto tinha o mesmo problema (177x18) e ganhou área de
  toque via `padding` no lugar do `margin`.
- **O estado vazio das variações aparecia indentado sem rótulo**, porque o
  `td::before { content: attr(data-label) }` também pegava a célula de
  `colSpan`. Agora o seletor é `td[data-label]::before`.

As duas únicas ocorrências restantes abaixo de 32px são o `input` invisível
do `FileInput` (quem recebe o toque é o botão visível) e o link "Tamanhos e
cores" dentro do texto de ajuda, que é um link inline em parágrafo. Nenhum
erro de console em nenhuma das quatro telas.

**A revisão do PR #8 pegou dois defeitos** no que tinha acabado de ser escrito.
O aviso de "a foto não subiu" nunca aparecia: ele era semeado no inicializador
do `useState`, mas `/admin/produtos/novo` e `/admin/produtos/:id/editar`
renderizam o mesmo `ProductForm` na mesma posição da árvore de rotas — o React
reconcilia em vez de remontar, e o inicializador não roda de novo. Passou a
vir por efeito, com `navigate(..., { replace: true, state: null })` para o
aviso não reaparecer num refresh. Verificado de ponta a ponta enviando um
`.txt` como foto: upload 422, aviso na tela de edição com o motivo do backend,
e nada de volta no reload.

O segundo: a exclusão das imagens no Cloudinary rodava depois do `flush()`,
mas ainda **dentro** da transação — o comentário afirmava uma garantia que o
código não dava. Uma falha no commit devolveria as linhas ao banco com os
arquivos já apagados, deixando produto listado apontando para imagem morta.
Agora roda em `afterCommit`, com execução direta quando não há transação ativa
(caso dos testes unitários com Mockito).

**Janela de deploy desencontrado (descoberta no merge do PR #8).** Vercel e
Render não sobem juntos: o build estático do Vite leva cerca de 1 minuto, e o
Render reconstrói a imagem Docker do Spring Boot em 5 a 15 minutos no tier
gratuito. Nesse intervalo a loja e o admin já estão na versão nova enquanto a
API ainda é a anterior — qualquer tela que chame endpoint recém-criado
responde `405 Método HTTP não suportado`, que é o que aconteceu ao tentar
excluir tamanho e cor logo após o merge. Não é bug: o 405 vem depois da
autenticação passar, quando o Spring não acha mapeamento para o método.
Antes de concluir que há defeito num endpoint novo, confirmar no painel do
Render que o build do commit terminou.

Vale registrar também o que *não* serve como verificação de deploy: contar os
produtos da vitrine não distingue versão nenhuma, justamente porque a regra
nova de catálogo é no-op em produção. Como a API não expõe versão nem build,
e os endpoints novos exigem login de admin, hoje não existe sonda externa que
confirme qual código está no ar — o painel do Render é a única fonte.

### Maven wrapper e documentação desencontrada (2026-12-10)

Duas pendências que atrapalharam a sessão do PR #8, consertadas depois do
merge.

**Rodar a suíte dependia do Maven embutido do IntelliJ**, cujo caminho
mudou no meio da sessão quando o IDE foi atualizado de Community para
Ultimate 2025.3. Entrou um `mvnw` gerado em modo `only-script` (sem jar
versionado): `JAVA_HOME=<jdk-21> TESTCONTAINERS_RYUK_DISABLED=true
./mvnw -B test` dentro de `backend/`. 96 testes, `BUILD SUCCESS`. CI e
`Dockerfile` não foram tocados — ambos usam o `mvn` do runner e da imagem,
e mexer neles só arriscaria o que já está verde. O `mvnw` precisou de
`chmod +x` no índice do Git e de um `.gitattributes` com `mvnw text
eol=lf`: versionado com CRLF, ele falha no Linux com `bad interpreter`.

**O `README.md` documentava só o caminho em container.** A receita estava
correta para aquele cenário, mas não dizia que o
`TESTCONTAINERS_HOST_OVERRIDE=host.docker.internal` é específico dele —
aplicado a um Maven rodando no host, derruba os ~54 testes de integração
com `SQL State 08001`, que foi exatamente o tempo perdido na sessão. Agora
o README abre com o caminho do host e marca a ressalva nos dois blocos.

Na mesma passada, a seção "Decisões técnicas relevantes" do README ainda
afirmava "soft delete para variações de produto" e "hard delete para
produtos sem variação (bloqueado com 422 se houver variações)" — as duas
coisas deixaram de valer no PR #8.

### Melhorias visuais da loja no celular (2026-12-10)

Primeira passada na **loja pública** (até aqui todo o trabalho recente tinha
sido no admin). Análise feita em viewport de 390x844 contra a produção, com
as 20 peças reais.

**As fotos pesavam 1,8 a 2,3 MB cada.** A dona fotografa pelo celular e sobe
PNG em resolução cheia; as URLs do Cloudinary saíam sem nenhuma
transformação, então o arquivo original ia inteiro para um slot de algumas
centenas de pixels. Medido nas 18 capas do catálogo: **19,5 MB por visita**.

`resolveAssetUrl` ganhou um parâmetro `width` opcional e insere
`f_auto,q_auto,w_<n>` na URL. Era o ponto certo: as cinco chamadas de imagem
do site inteiro já passavam por lá. As larguras pedidas valem ~2x o slot em
CSS, por causa de tela retina — card 600, galeria 1000, miniatura 220,
miniaturas do admin 150 e 400. Resultado medido: **19,5 MB → 0,57 MB, 97% a
menos**, e o `f_auto` ainda troca PNG por WebP.

A regex casa só a URL do Cloudinary que ainda **não** tem transformação
(exige `v<digitos>/` logo após `/upload/`). Numa URL já transformada o
replace vira no-op em vez de empilhar parâmetros, e qualquer outro formato
passa intacto — degrada sem quebrar. Conferido por assert em 6 casos: com e
sem largura, já transformada, caminho relativo do dev, host que não é
Cloudinary, e Cloudinary sem versão.

**O catálogo era uma coluna só no celular:** `minmax(240px, 1fr)` não cabe
duas vezes nos 342px úteis. 20 peças davam 12.752px, quase 16 telas de
rolagem. Com duas colunas fixas abaixo de 720px: **4.582px, 5,4 telas**. Card
de 156px em tela de 390 e 121px em tela de 320 — conferido que o iPhone SE
não estoura.

**A descrição perdia as quebras de linha.** O texto vem da API com `\n\n`
("Tecido Suplex Premium / 100% forrada / Veste P e M") e o CSS estava em
`white-space: normal`, emendando tudo num parágrafo. Agora é `pre-line`: o
mesmo texto passou de 2 para 5 linhas.

**O logo aparecia duas vezes seguidas na Home.** O `heroVisual` é decorativo
(`aria-hidden`) e no desktop é a metade visual do hero; no celular ele
empilha abaixo e repete o logo. Escondido abaixo de 600px — a primeira peça
subiu de 1.331px para 1.122px.

**Alvos de toque.** Ícones de WhatsApp e Instagram tinham 18px de largura;
links do rodapé, 17 a 21px de altura; "voltar ao catálogo", 18px. Todos
passaram de 32px. Detalhe que custou uma iteração: `.nav a` (classe +
elemento) vence `.iconLink` sozinho, então o padding dos ícones precisou de
`.nav .iconLink`.

**Validado** com o frontend local apontando para a API de produção (sem
Docker): 390x844 e 320x568, sem estouro horizontal, nenhum alvo abaixo de
32px nas três telas, `tsc` e `oxlint` limpos.

**Não entrou:** no catálogo os quatro filtros empilhados empurram a primeira
peça para y=701 numa tela de 844 — só uma faixa da primeira linha aparece
sem rolar. Recolher os filtros num botão "Filtrar" resolveria, mas é mudança
de interação, não de estilo, e ficou para decisão do dono. Também segue em
aberto o teste em iPhone/Safari real.

### Queda recorrente em produção: hibernate-wake-error no Render (2026-12-18)

A loja passou a cair de madrugada todo dia. O cron-job.org que mantém o
backend aquecido recebia `503` em todas as tentativas e acabava
desabilitando o job sozinho, mandando e-mail. Duas noites medidas:
22:45→01:45 e 03:40→07:50.

**Duas hipóteses testadas e descartadas antes da causa aparecer:**

- *O ping de 15 min empatado com a hibernação de 15 min do Render.* Caiu na
  medição: três pings espaçados em 15m05s mantiveram o serviço quente
  (0,45s de resposta, sem cold start).
- *Laço de spin-up, com cada ping pegando um despertar em andamento.* Caiu
  com o dado de que a noite seguinte rodou com ping de **10 minutos** e
  falhou igual — 26 pings consecutivos em 503. Com 10 min contra limite de
  15, o serviço não consegue hibernar entre pings; ele simplesmente não
  estava de pé em momento nenhum.

**Causa raiz**, capturada no header de resposta do roteador do Render:

    http=503   x-render-routing: hibernate-wake-error

Significa que o Render tentou acordar a instância hibernada e **desistiu
antes do app começar a escutar na porta**. O 503 volta em 0,2s — não é boot
lento nem timeout, é o roteador falhando de imediato. O boot do app leva
~19s no Render, e a janela de despertar é da mesma ordem de grandeza.

Dois agravantes confirmados:

- **O estado é absorvente.** Não se recupera sozinho: exige deploy manual no
  painel. As "recuperações de manhã" das noites anteriores eram intervenção
  humana, não o Render se curando.
- `GET /` chegou a devolver **429**: o Render limita por taxa as tentativas
  de despertar. Insistir com ping piora.

**Tentativa de correção: encurtar o boot. Não funcionou.** Benchmark com o
mesmo jar e o mesmo banco, 3 rodadas por configuração:

| Configuração | Média |
|---|---|
| `java -jar` puro | 10,81s |
| Flags de JIT/GC | 10,27s |
| `lazy-initialization` | 10,06s |
| Ambos | 9,79s |

Ganho máximo de ~1s (9%), com as faixas se sobrepondo — indistinguível de
ruído. O tempo é dominado por inicialização do Spring, criação do
`EntityManagerFactory` e idas ao banco; flags de JIT não tocam nisso.
**Não tentar de novo por esse caminho.**

Descartados por medição: `-XX:TieredStopAtLevel=1` (zero ganho e custa
throughput de pico para sempre) e `spring.main.lazy-initialization` (0,75s,
dentro do ruído, e faria um bean quebrado falhar na requisição do cliente em
vez de no deploy).

**O que ficou**, por mérito próprio e não por velocidade: teto de memória da
JVM no `Dockerfile` (o metaspace era ilimitado num container de 512 MB — era
o risco de OOM) e `spring.flyway.connect-retries: 3` (Neon frio não derruba
mais a subida).

**Armadilha encontrada no caminho:** o `Dockerfile` está em CRLF, e
continuação de linha com `\` seguida de `\r` quebra o parser — o linter
acusou "só pode haver um ENTRYPOINT". O `ENTRYPOINT` ficou em linha única de
propósito.

**Em aberto.** O `hibernate-wake-error` continua possível e continua
exigindo deploy manual. O plano Free hiberna por design e o próprio Render
documenta que ele não é para produção.

#### O que o painel do Render mostrou (2026-12-18)

Com acesso ao dashboard, três hipóteses caíram de uma vez:

- **Histórico de eventos vazio.** Entre o deploy do PR #9 (10/12) e hoje não
  há **nenhum** evento. Durante as duas noites de queda o Render não
  registrou restart, OOM kill, deploy falho nem suspensão — qualquer um dos
  quatro apareceria ali. O app nunca caiu: ele hibernou e o despertar falhou
  no roteador, sem gerar evento.
- **Health Check Path está vazio.** Não é um caminho errado abortando o
  despertar. Deixado vazio de propósito: com health check configurado o
  Render passa a reiniciar a instância quando a checagem falha, o que
  adiciona um modo de falha sem evidência de ganho.
- **Cota não é problema.** 133,13 h de 750 h no dia 18, com 432 h de
  calendário decorridas — o serviço esteve de pé em só 31% do mês. Dá para
  ser agressivo no keep-alive sem risco de estourar o teto.

O próprio painel avisa que o spin-up "can delay requests by 50 seconds or
more", o que explica por que um monitor com timeout de 30 s marca falha até
num despertar que daria certo.

**Recuperação automática** — `frontend/api/keepalive.js`, função serverless
no Vercel. Ela consulta `/api/health` com timeout de 5 s e, **só** quando o
header volta `x-render-routing: hibernate-wake-error`, dispara o Deploy Hook
do Render. O timeout curto é o que separa os dois casos: despertar normal
deixa a requisição pendurada (não é falha), enquanto o estado travado
responde 503 na hora.

A URL do Deploy Hook é credencial e fica na variável de ambiente
`RENDER_DEPLOY_HOOK` do Vercel — nunca no repositório.

Isso não previne a falha; corta a queda de horas para o tempo de um deploy,
sem depender de alguém acordar. A solução que elimina a classe inteira
continua sendo a instância Starter paga.

#### Estado final da recuperação automática (2026-12-18)

Ficaram **dois jobs no cron-job.org, desacoplados de propósito**:

| Job | URL | Intervalo |
|---|---|---|
| Use Autêntica - keep alive | `/api/health` no Render | 10 min |
| Use Autêntica - recuperação | `/api/keepalive` no Vercel | 10 min |

A ideia inicial era **trocar** a URL do job existente pela da função. Foi
descartada: isso colocaria o aquecimento atrás do Vercel, e uma falha lá
derrubaria keep-alive e recuperação juntos, em silêncio. Com dois jobs
separados, o aquecimento sobrevive à queda da função.

O job de recuperação tem **"Save responses in job history" ligado** — sem
isso, numa próxima falha não dá para saber se a função detectou o estado
travado e disparou o deploy. Timeout em 30 s, o máximo do plano grátis.

Descartado também deslocar um job 5 min do outro para alternarem: a interface
exige selecionar os minutos à mão e o ganho é ilusório, já que 10 min de
intervalo já fica abaixo do limite de 15 da hibernação. Os dois disparam no
mesmo minuto, como redundância pura.

**Validação end-to-end**, feita sem esperar a próxima madrugada. O Test Run do
cron-job.org devolveu 200 OK em 493 ms com:

    {"acao":"nenhuma","status":200,"routing":null,"hookConfigurado":true}

Confirma de uma vez que a função está publicada em produção, que o
cron-job.org a alcança, que ela lê o backend corretamente e que enxerga a
variável `RENDER_DEPLOY_HOOK`.

O campo `hookConfigurado` existe por causa de uma falha de projeto da primeira
versão: ela só reportava a chave ausente quando o backend já estava travado,
ou seja, um erro de configuração só apareceria na madrugada em que o deploy
precisava disparar. Agora basta abrir a URL para conferir. Só o booleano é
exposto, nunca a URL.

**Como diagnosticar a próxima ocorrência:** abrir o histórico do job de
recuperação no cron-job.org. A resposta salva diz se a função viu
`hibernate-wake-error` e se o disparo saiu.
