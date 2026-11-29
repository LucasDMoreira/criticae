package com.ads.criticae.service;

import com.ads.criticae.exception.RegraNegocioException;
import com.ads.criticae.model.Usuario;
import com.ads.criticae.repository.UsuarioNomeRepository;
import com.ads.criticae.repository.UsuarioRepository;
import com.ads.criticae.util.SenhaUtil;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;

/** Regras de usuário: entrar (e-mail + senha), cadastrar (com senha) e nomes dos autores. */
@Service
public class UsuarioService {

    private static final int SENHA_MIN = 6;
    private static final int SENHA_MAX = 100;

    private final UsuarioRepository repository;
    private final UsuarioNomeRepository nomeRepository;

    public UsuarioService(UsuarioRepository repository, UsuarioNomeRepository nomeRepository) {
        this.repository = repository;
        this.nomeRepository = nomeRepository;
    }

    /** Mapa id -> nome dos usuários que avaliaram o filme (para exibir o autor de cada crítica). */
    public Map<Long, String> nomesDosAutores(Long filmeId) {
        return nomeRepository.nomesDosAutores(filmeId);
    }

    /**
     * Login: confere e-mail e senha.
     * A mensagem de erro é a mesma em todos os casos (e-mail inexistente, senha errada
     * ou senha longa demais), para não revelar a quem está de fora quais e-mails têm conta.
     */
    @Transactional
    public Usuario entrar(String email, String senha) {
        String emailLimpo = normalizar(email);
        if (emailLimpo.isEmpty() || senha == null || senha.isEmpty()) {
            throw new RegraNegocioException("Informe o e-mail e a senha");
        }

        // Senha acima do limite nunca é válida: recusa ANTES de calcular o hash (que é lento),
        // evitando que alguém sobrecarregue o servidor enviando senhas gigantes.
        if (senha.length() > SENHA_MAX) {
            throw new RegraNegocioException("E-mail ou senha incorretos");
        }

        Usuario usuario = repository.findByEmailIgnoreCase(emailLimpo)
                .orElseThrow(() -> new RegraNegocioException("E-mail ou senha incorretos"));

        // TODO(DEPLOY): REMOVER ESTE BLOCO ANTES DE PUBLICAR.
        // CONTA ANTIGA (criada antes da senha existir): a primeira senha digitada vira a
        // senha da conta. Solução TEMPORÁRIA de migração; é uma brecha de segurança.
        if (usuario.getSenhaHash() == null) {
            validarSenha(senha);
            usuario.setSenhaHash(SenhaUtil.gerarHash(senha));
            return repository.save(usuario);
        }

        if (!SenhaUtil.conferir(senha, usuario.getSenhaHash())) {
            throw new RegraNegocioException("E-mail ou senha incorretos");
        }
        return usuario;
    }

    /** Cadastro com nome, e-mail e senha (com confirmação). O novo usuário nunca nasce admin. */
    @Transactional
    public Usuario cadastrar(String nome, String email, String senha, String confirmacao) {
        if (nome == null || nome.isBlank()) {
            throw new RegraNegocioException("O nome é obrigatório");
        }
        if (nome.trim().length() > 100) {
            throw new RegraNegocioException("O nome deve ter no máximo 100 caracteres");
        }

        String emailLimpo = normalizar(email);
        // Validação simples de formato: algo@algo.algo, sem espaços
        if (!emailLimpo.matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")) {
            throw new RegraNegocioException("E-mail inválido");
        }
        if (emailLimpo.length() > 150) {
            throw new RegraNegocioException("O e-mail deve ter no máximo 150 caracteres");
        }

        validarSenha(senha);
        if (!senha.equals(confirmacao)) {
            throw new RegraNegocioException("As senhas não conferem");
        }

        // Regra: e-mail único (o UNIQUE do banco é a segunda barreira)
        if (repository.findByEmailIgnoreCase(emailLimpo).isPresent()) {
            throw new RegraNegocioException("Já existe uma conta com esse e-mail");
        }

        Usuario u = new Usuario();
        u.setNome(nome.trim());
        u.setEmail(emailLimpo);
        u.setSenhaHash(SenhaUtil.gerarHash(senha)); // só o hash é gravado
        return repository.save(u);                  // admin = false (padrão)
    }

    /** Regra de tamanho da senha. */
    private void validarSenha(String senha) {
        if (senha == null || senha.length() < SENHA_MIN) {
            throw new RegraNegocioException("A senha deve ter pelo menos " + SENHA_MIN + " caracteres");
        }
        if (senha.length() > SENHA_MAX) {
            throw new RegraNegocioException("A senha deve ter no máximo " + SENHA_MAX + " caracteres");
        }
    }

    /** Remove espaços e deixa em minúsculas, para "Ana@Email.com " = "ana@email.com". */
    private String normalizar(String email) {
        return email == null ? "" : email.trim().toLowerCase();
    }
}