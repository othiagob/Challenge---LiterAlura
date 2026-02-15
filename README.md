# LiterAlura

Catálogo de livros desenvolvido com Spring Boot que busca informações na API Gutendex e salva em um banco de dados PostgreSQL.

## O que é

Este projeto foi criado como parte de um desafio de programação para aprender Spring Boot e integração com APIs. Ele permite buscar livros por título, salvar no banco de dados e fazer consultas locais.

## Funcionalidades

- Buscar livros pelo título na API Gutendex
- Salvar livros e autores no banco PostgreSQL
- Listar todos os livros cadastrados
- Filtrar livros por idioma
- Listar autores cadastrados
- Buscar autores vivos em um ano específico
- Ver estatísticas de quantos livros existem por idioma

## Tecnologias usadas

- Java 17
- Spring Boot 3.2.3
- Spring Data JPA
- PostgreSQL
- Jackson (para processar JSON)
- Maven

## Como usar

### Requisitos

- Java 17 ou superior
- PostgreSQL instalado
- Maven

### Configuração

1. Crie o banco de dados:
```sql
CREATE DATABASE literalura;
```

2. Configure suas credenciais no arquivo `src/main/resources/application.properties`:
```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/literalura
spring.datasource.username=postgres
spring.datasource.password=sua_senha
```

### Executar o projeto

```bash
mvn spring-boot:run
```

O programa vai abrir um menu no terminal onde você pode escolher as opções.

## API usada

O projeto consome a API pública do [Gutendex](https://gutendex.com/), que disponibiliza informações sobre livros do Projeto Gutenberg.

## Observações

- As tabelas do banco são criadas automaticamente
- O projeto evita salvar livros ou autores duplicados
- Foi desenvolvido como projeto de estudo

# Challenge---LiterAlura
