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
 *  4. Comentário com no máximo 1000 caracteres
 */
@Service
public class AvaliacaoService {

    private static final int COMENTARIO_MAX = 1000;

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
        String texto = validarComentario(comentario); // Regra 4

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
        a.setComentario(texto);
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
        String texto = validarComentario(comentario);         // Regra 4
        Avaliacao a = buscarDoAutor(avaliacaoId, usuarioId);  // Regra 3
        a.setNota(nota);
        a.setComentario(texto);
        return avaliacoes.save(a);
    }

    /** Exclui a avaliação e devolve o id do filme (o controller usa para o redirect). */
    @Transactional
    public Long excluir(Long avaliacaoId, Long usuarioId) {
        Avaliacao a = buscarDoAutor(avaliacaoId, usuarioId); // Regra 3
        avaliacoes.delete(a);
        return a.getFilmeId();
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

    /** Regra 4: vazio vira null; acima do limite é recusado. Devolve o texto já sem espaços nas pontas. */
    private String validarComentario(String comentario) {
        if (comentario == null || comentario.isBlank()) {
            return null;
        }
        String limpo = comentario.trim();
        if (limpo.length() > COMENTARIO_MAX) {
            throw new RegraNegocioException(
                    "O comentário deve ter no máximo " + COMENTARIO_MAX + " caracteres");
        }
        return limpo;
    }
}