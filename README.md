# 🎬 Criticae

Plataforma web para catalogar filmes e publicar críticas e avaliações, com um ranking dos filmes mais bem avaliados.

Projeto da disciplina de Programação Orientada a Objetos, curso de Análise e Desenvolvimento de Sistemas, desenvolvido em dupla.

- Aplicação online: https://criticae.onrender.com
- Autores: Lucas Dantas e Pedro.

## Funcionalidades

**Qualquer usuário cadastrado**
- Criar conta e entrar com e-mail e senha
- Ver o ranking dos filmes mais bem avaliados
- Buscar filmes por título e filtrar por gênero
- Ver o detalhe de um filme (sinopse, pôster, média e críticas)
- Avaliar um filme (nota de 1 a 5 e comentário), **editar** e **excluir** a própria avaliação

**Administrador**
- CRUD de filmes (com gêneros e pôster por URL e/ou arquivo PNG)
- CRUD de gêneros

## Tecnologias

- Java 21 e Spring Boot 4.1.3 (Maven)
- Spring Web MVC, Spring Data JDBC e `JdbcClient`
- Thymeleaf (templates) e CSS próprio (tema escuro)
- PostgreSQL
- Docker (imagem em dois estágios) e Render

## Modelo de dados

```mermaid
erDiagram
    USUARIO ||--o{ AVALIACAO : escreve
    FILME ||--o{ AVALIACAO : recebe
    FILME ||--o| FILME_POSTER : "tem (opcional)"
    FILME ||--o{ FILME_GENERO : classificado
    GENERO ||--o{ FILME_GENERO : classifica

    USUARIO {
        int id PK
        varchar nome
        varchar email UK
        varchar senha_hash
        boolean admin
        timestamp data_cadastro
    }
    FILME {
        int id PK
        varchar titulo
        text sinopse
        int ano
        int duracao
        varchar poster_url
    }
    FILME_POSTER {
        int filme_id PK, FK
        varchar tipo
        bytea dados
    }
    GENERO {
        int id PK
        varchar nome UK
    }
    FILME_GENERO {
        int filme_id PK, FK
        int genero_id PK, FK
    }
    AVALIACAO {
        int id PK
        int usuario_id FK
        int filme_id FK
        int nota
        text comentario
        timestamp data
    }
```

- `filme` e `genero` têm relação N:N, resolvida por `filme_genero`.
- `avaliacao` tem `UNIQUE (usuario_id, filme_id)`: um usuário avalia cada filme uma vez.
- O banco também garante nota entre 1 e 5 (`CHECK`) e remoção em cascata.
- O pôster enviado por arquivo fica em `filme_poster` (coluna `bytea`), porque o disco do servidor de hospedagem é apagado a cada deploy.

## Regras de negócio

1. **Ranking:** filmes ordenados pela média das notas; desempate pela quantidade de avaliações e, por fim, pelo título. Só entram filmes com **pelo menos 3 avaliações** (evita uma única nota 5 liderar). Mostra o top 10.
2. **Uma avaliação por usuário em cada filme** (validado no service e por `UNIQUE` no banco).
3. **Nota de 1 a 5** e comentário de até **1000 caracteres**.
4. **Só o autor** edita ou exclui a própria avaliação.
5. **Perfis:** apenas administradores criam, editam e excluem filmes e gêneros. O bloqueio é feito no servidor (interceptor), não só escondendo botões. Todo cadastro novo entra como usuário comum.
6. **Média única:** toda média (ranking e página do filme) é calculada no banco, no mesmo lugar.
7. **Pôster:** URL (`http`/`https`) e/ou arquivo PNG de até 2 MB. O PNG é validado pelo conteúdo real do arquivo (assinatura), não só pela extensão. Se houver os dois, o arquivo tem prioridade.

## Arquitetura

```
src/main/java/com/ads/criticae
├── config/        Interceptors (login obrigatório e perfil admin) e WebConfig
├── controller/    Recebem as requisições e escolhem a página (sem regra de negócio)
├── service/       Regras de negócio e validações
├── repository/    Acesso ao banco (Spring Data JDBC e JdbcClient)
├── model/         Entidades (mapeiam as tabelas)
├── dto/           Objetos de consulta (ranking, imagem do pôster)
├── exception/     Exceções de regra de negócio e de acesso negado
└── util/          Hash de senha
src/main/resources
├── templates/     Páginas Thymeleaf
├── static/css/    Estilo
├── schema.sql     Criação das tabelas (roda a cada início)
└── data.sql       Gêneros iniciais
```

Fluxo: `Controller → Service → Repository → PostgreSQL`.

## Princípios de POO aplicados

**Herança:** a classe `EntidadeBase` concentra o atributo `id` e seus métodos de acesso. `Genero`, `Filme`, `Usuario` e `Avaliacao` a estendem (`extends EntidadeBase`), reaproveitando esse código. `RegraNegocioException` estende `RuntimeException`, e `AcessoNegadoException` estende `RegraNegocioException`.

**Sobrecarga:** `FilmeService.salvar(Filme)` e `FilmeService.salvar(Filme, MultipartFile, boolean)` têm o mesmo nome e parâmetros diferentes; a segunda também trata o pôster.

## Como rodar localmente

**Pré-requisitos:** Java 21 e PostgreSQL.

1. Crie o banco:
   ```sql
   CREATE DATABASE criticae;
   ```
2. Copie `.env.example` para `.env` e preencha a senha do seu PostgreSQL.
3. Rode a aplicação.
   - **VS Code:** crie `.vscode/launch.json` com `"envFile": "${workspaceFolder}/.env"` e rode pela configuração criada.
   - **Terminal (PowerShell):**
     ```powershell
     $env:DB_PASSWORD="sua_senha"
     .\mvnw.cmd spring-boot:run
     ```
     **Terminal (Linux/macOS):**
     ```bash
     export DB_PASSWORD=sua_senha
     ./mvnw spring-boot:run
     ```
4. Acesse http://localhost:8080 e crie uma conta em **Cadastre-se**.
5. As tabelas e os gêneros iniciais são criados automaticamente.

## Rotas principais

| Rota | Acesso | Função |
|---|---|---|
| `/login`, `/cadastro` | Público | Entrar e criar conta |
| `/` | Logado | Ranking |
| `/filmes`, `/filmes/{id}` | Logado | Lista e detalhe |
| `/filmes/{id}/avaliacoes` (POST) | Logado | Avaliar |
| `/avaliacoes/{id}/editar` e `/excluir` | Autor | Gerenciar a própria avaliação |
| `/filmes/novo`, `/{id}/editar`, `/{id}/excluir` | Admin | Gerenciar filmes |
| `/generos/**` | Admin | Gerenciar gêneros |
