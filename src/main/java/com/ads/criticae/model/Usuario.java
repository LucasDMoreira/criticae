package com.ads.criticae.model;

import java.time.LocalDateTime;

/**
 * Tabela "usuario": conta de acesso (e-mail + senha).
 * Também identifica o autor das avaliações.
 * HERANÇA: o id vem de EntidadeBase.
 */
public class Usuario extends EntidadeBase {

    private String nome;
    private String email;
    private String senhaHash;

    // true = administrador (gerencia filmes e gêneros). Definido direto no banco.
    private boolean admin = false;

    // Valor inicial no código: o Spring envia o campo no INSERT (mesmo null),
    // então o DEFAULT NOW() do banco não seria aplicado.
    private LocalDateTime dataCadastro = LocalDateTime.now();

    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public LocalDateTime getDataCadastro() { return dataCadastro; }
    public void setDataCadastro(LocalDateTime dataCadastro) { this.dataCadastro = dataCadastro; }

    // Hash da senha (nunca a senha em texto). Nunca exiba este campo nas páginas.
    public String getSenhaHash() { return senhaHash; }
    public void setSenhaHash(String senhaHash) { this.senhaHash = senhaHash; }

    public boolean isAdmin() { return admin; }
    public void setAdmin(boolean admin) { this.admin = admin; }
}