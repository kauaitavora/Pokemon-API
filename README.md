# 🎮 PokéManager API

![Clojure](https://img.shields.io/badge/Clojure-1.12.2-green)
![PostgreSQL](https://img.shields.io/badge/PostgreSQL-17-blue)
![Docker](https://img.shields.io/badge/Docker-Compose-blue)

API RESTful para gerenciamento de treinadores, capturas e times de Pokémon,
desenvolvida na disciplina de **Desenvolvimento de APIs Modernas**.

**Universidade Federal Fluminense**  
Instituto de Ciência e Tecnologia (ICT)  
Departamento de Ciência da Computação (RCM)

📖 **Swagger local:** http://localhost:3000/api/docs

## 🛠️ Tecnologias utilizadas

- Clojure e Leiningen
- Ring, Reitit e HTTP Kit
- HoneySQL, next.jdbc e PostgreSQL
- Malli para validação de dados e variáveis de ambiente
- Buddy para hashing de senhas com Argon2id e autenticação JWT
- Docker e Docker Compose
- clojure.test para testes unitários e de integração HTTP
- PokéAPI para consulta de dados dos Pokémon

## 🚀 Como executar localmente

### Pré-requisitos

- Git
- Docker e Docker Compose

### Inicialização

Clone o repositório:

    git clone https://github.com/kauaitavora/Pokemon-API.git
    cd Pokemon-API

Opcionalmente, defina um segredo JWT próprio no arquivo `.env`:

    JWT_SECRET=coloque-aqui-um-segredo-aleatorio-de-pelo-menos-32-caracteres

O Compose fornece valores padrão para desenvolvimento.

Suba a API e o PostgreSQL:

    docker compose up --build -d

Acesse:

- **API:** http://localhost:3000
- **Swagger:** http://localhost:3000/api/docs
