package com.ads.criticae.repository;

import com.ads.criticae.dto.PosterImagem;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/** Acesso à tabela filme_poster, escrito com JdbcClient (bytes não combinam com @MappedCollection). */
@Repository
public class PosterRepository {

    private final JdbcClient jdbc;

    public PosterRepository(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    /** Insere o pôster ou, se o filme já tiver um, substitui (upsert). */
    public void salvar(Long filmeId, String tipo, byte[] dados) {
        jdbc.sql("""
                INSERT INTO filme_poster (filme_id, tipo, dados)
                VALUES (:filmeId, :tipo, :dados)
                ON CONFLICT (filme_id) DO UPDATE SET tipo = :tipo, dados = :dados
                """)
            .param("filmeId", filmeId)
            .param("tipo", tipo)
            .param("dados", dados)
            .update();
    }

    /** Busca o pôster do filme (vazio se não tiver). */
    public Optional<PosterImagem> buscar(Long filmeId) {
        return jdbc.sql("SELECT tipo, dados FROM filme_poster WHERE filme_id = :filmeId")
                .param("filmeId", filmeId)
                .query((rs, n) -> new PosterImagem(rs.getString("tipo"), rs.getBytes("dados")))
                .optional();
    }

    /** Só verifica se existe, sem carregar os bytes da imagem. */
    public boolean existe(Long filmeId) {
        return jdbc.sql("SELECT COUNT(*) FROM filme_poster WHERE filme_id = :filmeId")
                .param("filmeId", filmeId)
                .query(Long.class)
                .single() > 0;
    }

    public void excluir(Long filmeId) {
        jdbc.sql("DELETE FROM filme_poster WHERE filme_id = :filmeId")
            .param("filmeId", filmeId)
            .update();
    }
}