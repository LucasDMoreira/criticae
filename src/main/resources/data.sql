-- Dados iniciais. ON CONFLICT evita duplicar a cada start.
-- Não há mais usuários de exemplo: eles não teriam senha.
-- As contas são criadas pela tela de cadastro.
INSERT INTO genero (nome) VALUES
  ('Ação'), ('Comédia'), ('Drama'), ('Ficção Científica'), ('Terror'), ('Animação')
ON CONFLICT (nome) DO NOTHING;