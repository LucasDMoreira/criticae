package com.ads.criticae.repository;

import com.ads.criticae.dto.RankingFilme;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;

/**
 * Consultas de média e ranking escritas à mão com JdbcClient (já incluso no Spring Boot).
 * Usamos isto porque o resultado é um cálculo agregado (média/contagem),
 * não uma entidade mapeada. Toda média do sistema sai daqui (SQL), em um só lugar.
 */
@Repository
public class RankingRepository {

    private final JdbcClient jdbc;

    public RankingRepository(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    /**
     * @param minimoAvaliacoes só entram filmes com pelo menos X avaliações
     * @param limite           quantidade máxima de filmes no ranking
     */
    public List<RankingFilme> buscar(int minimoAvaliacoes, int limite) {
        // Desempate: média, depois quantidade de avaliações, depois título (ordem estável)
        String sql = """
                SELECT f.id, f.titulo, f.ano,
                       ROUND(AVG(a.nota), 2) AS media,
                       COUNT(a.id)           AS total_avaliacoes
                FROM filme f
                JOIN avaliacao a ON a.filme_id = f.id
                GROUP BY f.id, f.titulo, f.ano
                HAVING COUNT(a.id) >= :minimo
                ORDER BY media DESC, total_avaliacoes DESC, f.titulo ASC
                LIMIT :limite
                """;

        return jdbc.sql(sql)
                .param("minimo", minimoAvaliacoes)
                .param("limite", limite)
                .query((rs, n) -> new RankingFilme(     // converte cada linha em um RankingFilme
                        rs.getLong("id"),
                        rs.getString("titulo"),
                        rs.getInt("ano"),
                        rs.getBigDecimal("media"),
                        rs.getLong("total_avaliacoes")))
                .list();
    }

    /** Média das notas de um filme, com 2 casas decimais. Devolve null se não há avaliações. */
    public BigDecimal mediaDoFilme(Long filmeId) {
        // AVG sem linhas devolve NULL; por isso lemos como lista e tratamos o null.
        List<BigDecimal> resultado = jdbc
                .sql("SELECT ROUND(AVG(nota), 2) FROM avaliacao WHERE filme_id = :filmeId")
                .param("filmeId", filmeId)
                .query(BigDecimal.class)
                .list();
        return resultado.isEmpty() ? null : resultado.get(0);
    }
}