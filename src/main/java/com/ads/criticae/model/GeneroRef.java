package com.ads.criticae.model;

import org.springframework.data.relational.core.mapping.Table;

/**
 * Linha da tabela de ligação "filme_genero" (relação N:N).
 * No Spring Data JDBC, o Filme guarda um conjunto destas referências
 * em vez de objetos Genero completos.
 */
@Table("filme_genero")
public record GeneroRef(Long generoId) {}