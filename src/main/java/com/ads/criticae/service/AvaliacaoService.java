package com.ads.criticae.service;

import com.ads.criticae.exception.RegraNegocioException;
import com.ads.criticae.model.Avaliacao;
import com.ads.criticae.repository.AvaliacaoRepository;
import com.ads.criticae.repository.FilmeRepository;
import com.ads.criticae.repository.UsuarioRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Regras de negócio das avaliações:
 *  1. Nota de 1 a 5
 *  2. Um usuário avalia cada filme apenas uma vez
 *  3. Só o autor edita ou exclui a própria avaliação
 */
@Service
public class AvaliacaoService {

    private final AvaliacaoRepository avaliacoes;
    private final FilmeRepository filmes;
    private final UsuarioRepository usuarios;

    public AvaliacaoService(AvaliacaoRepository avaliacoes,
                            FilmeRepository filmes,
                            UsuarioRepository usuarios) {
        this.avaliacoes = avaliacoes;
        this.filmes = filmes;
        this.usuarios = usuarios;
    }

    public List<Avaliacao> listarPorFilme(Long filmeId) {
        return avaliacoes.findByFilmeIdOrderByDataDesc(filmeId);
    }

    @Transactional
    public Avaliacao criar(Long usuarioId, Long filmeId, Integer nota, String comentario) {
        validarNota(nota);

        if (!filmes.existsById(filmeId)) {
            throw new RegraNegocioException("Filme não encontrado");
        }
        if (!usuarios.existsById(usuarioId)) {
            throw new RegraNegocioException("Usuário não encontrado");
        }
        // Regra 2
        if (avaliacoes.existsByUsuarioIdAndFilmeId(usuarioId, filmeId)) {
            throw new RegraNegocioException("Você já avaliou este filme");
        }

        Avaliacao a = new Avaliacao();
        a.setUsuarioId(usuarioId);
        a.setFilmeId(filmeId);
        a.setNota(nota);
        a.setComentario(comentario);
        a.setData(LocalDateTime.now());

        try {
            return avaliacoes.save(a);
        } catch (DataIntegrityViolationException e) {
            // Rede de segurança: se dois cliques simultâneos passarem pela checagem
            // acima, o UNIQUE do banco barra o segundo.
            throw new RegraNegocioException("Você já avaliou este filme");
        }
    }

    @Transactional
    public Avaliacao atualizar(Long avaliacaoId, Long usuarioId, Integer nota, String comentario) {
        validarNota(nota);
        Avaliacao a = buscarDoAutor(avaliacaoId, usuarioId); // Regra 3
        a.setNota(nota);
        a.setComentario(comentario);
        return avaliacoes.save(a);
    }

    @Transactional
    public void excluir(Long avaliacaoId, Long usuarioId) {
        Avaliacao a = buscarDoAutor(avaliacaoId, usuarioId); // Regra 3
        avaliacoes.delete(a);
    }

    /** Busca a avaliação e garante que pertence ao usuário informado. */
    public Avaliacao buscarDoAutor(Long avaliacaoId, Long usuarioId) {
        Avaliacao a = avaliacoes.findById(avaliacaoId)
                .orElseThrow(() -> new RegraNegocioException("Avaliação não encontrada"));
        if (!a.getUsuarioId().equals(usuarioId)) {
            throw new RegraNegocioException("Você só pode alterar suas próprias avaliações");
        }
        return a;
    }

    /** Regra 1 */
    private void validarNota(Integer nota) {
        if (nota == null || nota < 1 || nota > 5) {
            throw new RegraNegocioException("A nota deve ser de 1 a 5");
        }
    }
}