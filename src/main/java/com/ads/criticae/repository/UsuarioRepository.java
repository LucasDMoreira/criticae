package com.ads.criticae.repository;

import com.ads.criticae.model.Usuario;
import org.springframework.data.repository.ListCrudRepository;

import java.util.Optional;

public interface UsuarioRepository extends ListCrudRepository<Usuario, Long> {

    // Consulta derivada do nome do método: WHERE LOWER(email) = LOWER(?)
    Optional<Usuario> findByEmailIgnoreCase(String email);
}