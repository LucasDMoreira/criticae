package com.ads.criticae.repository;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Consulta leve de nomes de usuários, escrita com JdbcClient.
 * Traz só "id" e "nome" (nunca o e-mail nem o hash da senha) e apenas
 * dos usuários que avaliaram o filme informado.
 */
@Repository
public class UsuarioNomeRepository {

    private final JdbcClient jdbc;

    public UsuarioNomeRepository(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    /** Mapa id -> nome dos autores das avaliações de um filme. */
    public Map<Long, String> nomesDosAutores(Long filmeId) {
        List<Map.Entry<Long, String>> linhas = jdbc.sql("""
                        SELECT u.id, u.nome
                        FROM usuario u
                        WHERE u.id IN (SELECT a.usuario_id FROM avaliacao a WHERE a.filme_id = :filmeId)
                        """)
                .param("filmeId", filmeId)
                .query((rs, n) -> Map.entry(rs.getLong("id"), rs.getString("nome")))
                .list();

        Map<Long, String> nomes = new HashMap<>();
        for (Map.Entry<Long, String> linha : linhas) {
            nomes.put(linha.getKey(), linha.getValue());
        }
        return nomes;
    }
}