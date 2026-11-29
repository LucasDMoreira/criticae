-- =====================================================================
-- Criticae: estrutura do banco (PostgreSQL)
-- Executado a cada start (mode: always), por isso usa IF NOT EXISTS.
-- =====================================================================

-- Usuários. O login é por e-mail + senha.
CREATE TABLE IF NOT EXISTS usuario (
    id            SERIAL PRIMARY KEY,
    nome          VARCHAR(100) NOT NULL,
    email         VARCHAR(150) NOT NULL UNIQUE,
    data_cadastro TIMESTAMP NOT NULL DEFAULT NOW()
);

-- Hash da senha (PBKDF2). Nulo = conta antiga, criada antes do sistema de senha.
-- ALTER separado para funcionar em bancos que já tinham a tabela usuario.
ALTER TABLE usuario ADD COLUMN IF NOT EXISTS senha_hash VARCHAR(255);

-- Filmes. poster_url é opcional (link externo da imagem).
CREATE TABLE IF NOT EXISTS filme (
    id         SERIAL PRIMARY KEY,
    titulo     VARCHAR(200) NOT NULL,
    sinopse    TEXT,
    ano        INTEGER NOT NULL CHECK (ano >= 1888),
    duracao    INTEGER CHECK (duracao > 0),
    poster_url VARCHAR(500)
);

-- Pôster em PNG enviado por arquivo (relação 1:1 com filme).
-- Tabela separada: as listagens não carregam os bytes das imagens.
CREATE TABLE IF NOT EXISTS filme_poster (
    filme_id INTEGER PRIMARY KEY REFERENCES filme(id) ON DELETE CASCADE,
    tipo     VARCHAR(50) NOT NULL,
    dados    BYTEA NOT NULL
);

-- Gêneros.
CREATE TABLE IF NOT EXISTS genero (
    id   SERIAL PRIMARY KEY,
    nome VARCHAR(50) NOT NULL UNIQUE
);

-- Ligação N:N entre filme e gênero.
CREATE TABLE IF NOT EXISTS filme_genero (
    filme_id  INTEGER NOT NULL REFERENCES filme(id) ON DELETE CASCADE,
    genero_id INTEGER NOT NULL REFERENCES genero(id) ON DELETE CASCADE,
    PRIMARY KEY (filme_id, genero_id)
);

-- Avaliações: nota de 1 a 5, no máximo uma por usuário em cada filme.
CREATE TABLE IF NOT EXISTS avaliacao (
    id         SERIAL PRIMARY KEY,
    usuario_id INTEGER NOT NULL REFERENCES usuario(id) ON DELETE CASCADE,
    filme_id   INTEGER NOT NULL REFERENCES filme(id) ON DELETE CASCADE,
    nota       INTEGER NOT NULL CHECK (nota BETWEEN 1 AND 5),
    comentario TEXT,
    data       TIMESTAMP NOT NULL DEFAULT NOW(),
    UNIQUE (usuario_id, filme_id)
);

-- Perfil do usuário: TRUE = administrador (gerencia filmes e gêneros).
-- Todo cadastro novo entra como FALSE; o admin é definido manualmente no banco.
ALTER TABLE usuario ADD COLUMN IF NOT EXISTS admin BOOLEAN NOT NULL DEFAULT FALSE;