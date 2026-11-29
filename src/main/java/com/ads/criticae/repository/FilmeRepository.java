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
}