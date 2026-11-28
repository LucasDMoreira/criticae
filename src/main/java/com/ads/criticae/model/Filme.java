package com.ads.criticae.model;

import org.springframework.data.relational.core.mapping.MappedCollection;

import java.util.HashSet;
import java.util.Set;

/**
 * Tabela "filme". Os gêneros ficam na tabela de ligação "filme_genero".
 * HERANÇA: o id vem de EntidadeBase.
 */
public class Filme extends EntidadeBase {

    private String titulo;
    private String sinopse;
    private Integer ano;
    private Integer duracao;   // em minutos
    private String posterUrl;

    // Mapeia as linhas de filme_genero onde filme_id = id deste filme.
    // Ao salvar o Filme, o Spring regrava essas linhas automaticamente.
    @MappedCollection(idColumn = "filme_id")
    private Set<GeneroRef> generos = new HashSet<>();

    public String getTitulo() { return titulo; }
    public void setTitulo(String titulo) { this.titulo = titulo; }
    public String getSinopse() { return sinopse; }
    public void setSinopse(String sinopse) { this.sinopse = sinopse; }
    public Integer getAno() { return ano; }
    public void setAno(Integer ano) { this.ano = ano; }
    public Integer getDuracao() { return duracao; }
    public void setDuracao(Integer duracao) { this.duracao = duracao; }
    public String getPosterUrl() { return posterUrl; }
    public void setPosterUrl(String posterUrl) { this.posterUrl = posterUrl; }
    public Set<GeneroRef> getGeneros() { return generos; }
    public void setGeneros(Set<GeneroRef> generos) { this.generos = generos; }
}