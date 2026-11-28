package com.ads.criticae.model;

import org.springframework.data.annotation.Id;

/**
 * HERANÇA: classe base das entidades do sistema.
 * Guarda o que todas têm em comum (o identificador "id"), para não
 * repetir esse código em cada classe. Genero, Filme, Usuario e Avaliacao
 * estendem esta classe (extends) e herdam o id e seus getters/setters.
 */
public class EntidadeBase {

    @Id // chave primária; null = registro novo, o banco gera o valor (SERIAL)
    private Long id;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
}