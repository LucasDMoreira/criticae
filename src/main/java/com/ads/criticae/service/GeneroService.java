package com.ads.criticae.service;

import com.ads.criticae.exception.RegraNegocioException;
import com.ads.criticae.model.Genero;
import com.ads.criticae.repository.GeneroRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class GeneroService {

    private final GeneroRepository repository;

    public GeneroService(GeneroRepository repository) {
        this.repository = repository;
    }

    public List<Genero> listar() {
        return repository.findAll();
    }

    public Genero buscar(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new RegraNegocioException("Gênero não encontrado"));
    }

    /** Cria ou atualiza (se o id já existir). */
    @Transactional
    public Genero salvar(Genero genero) {
        // Validações
        if (genero.getNome() == null || genero.getNome().isBlank()) {
            throw new RegraNegocioException("O nome do gênero é obrigatório");
        }
        genero.setNome(genero.getNome().trim());
        if (genero.getNome().length() > 50) {
            throw new RegraNegocioException("O nome do gênero deve ter no máximo 50 caracteres");
        }

        // Regra: não pode haver dois gêneros com o mesmo nome.
        // Na edição, o próprio registro não conta como duplicado.
        repository.findByNomeIgnoreCase(genero.getNome()).ifPresent(existente -> {
            if (!existente.getId().equals(genero.getId())) {
                throw new RegraNegocioException("Já existe um gênero com esse nome");
            }
        });

        return repository.save(genero);
    }

    @Transactional
    public void excluir(Long id) {
        repository.deleteById(id); // ON DELETE CASCADE limpa filme_genero
    }
}