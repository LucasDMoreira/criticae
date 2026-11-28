package com.ads.criticae.model;

/**
 * Tabela "genero": categoria de filme (Ação, Drama...).
 * HERANÇA: estende EntidadeBase e herda o id, sem precisar declará-lo aqui.
 */
public class Genero extends EntidadeBase {

    private String nome;

    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }
}