package com.ads.criticae.model;

import java.time.LocalDateTime;

/**
 * Tabela "usuario". Sem login nesta versão; serve para identificar o autor da avaliação.
 * HERANÇA: o id vem de EntidadeBase.
 */
public class Usuario extends EntidadeBase {

    private String nome;
    private String email;
    private String senhaHash;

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
}