package com.ads.criticae.repository;

import com.ads.criticae.model.Avaliacao;
import org.springframework.data.repository.ListCrudRepository;

import java.util.List;

public interface AvaliacaoRepository extends ListCrudRepository<Avaliacao, Long> {

    // Avaliações de um filme, da mais recente para a mais antiga
    List<Avaliacao> findByFilmeIdOrderByDataDesc(Long filmeId);

    // Usado na regra "um usuário avalia cada filme uma vez só"
    boolean existsByUsuarioIdAndFilmeId(Long usuarioId, Long filmeId);
}