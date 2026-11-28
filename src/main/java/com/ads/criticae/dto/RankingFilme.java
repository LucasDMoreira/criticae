package com.ads.criticae.dto;

import java.math.BigDecimal;

/** Linha do ranking: não é tabela, é o resultado de uma consulta agregada. */
public record RankingFilme(
        Long id,
        String titulo,
        Integer ano,
        BigDecimal media,
        Long totalAvaliacoes
) {}