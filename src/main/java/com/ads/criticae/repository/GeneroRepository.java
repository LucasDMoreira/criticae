package com.ads.criticae.repository;

import com.ads.criticae.model.Genero;
import org.springframework.data.repository.ListCrudRepository;

import java.util.Optional;

public interface GeneroRepository extends ListCrudRepository<Genero, Long> {

    // Consulta derivada do nome do método: WHERE LOWER(nome) = LOWER(?)
    Optional<Genero> findByNomeIgnoreCase(String nome);
}