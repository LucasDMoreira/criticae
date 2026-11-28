package com.ads.criticae.repository;

import com.ads.criticae.model.Filme;
import org.springframework.data.jdbc.repository.query.Query;
import org.springframework.data.repository.ListCrudRepository;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface FilmeRepository extends ListCrudRepository<Filme, Long> {

    /** Busca por parte do título, sem diferenciar maiúsculas de minúsculas. */
    @Query("""
            SELECT * FROM filme
            WHERE LOWER(titulo) LIKE LOWER(CONCAT('%', :titulo, '%'))
            ORDER BY titulo
            """)
    List<Filme> buscarPorTitulo(@Param("titulo") String titulo);

    /** Filmes de um gênero (usa a tabela de ligação filme_genero). */
    @Query("""
            SELECT f.* FROM filme f
            JOIN filme_genero fg ON fg.filme_id = f.id
            WHERE fg.genero_id = :generoId
            ORDER BY f.titulo
            """)
    List<Filme> buscarPorGenero(@Param("generoId") Long generoId);
}