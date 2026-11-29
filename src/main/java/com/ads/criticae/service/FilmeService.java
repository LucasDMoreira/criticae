package com.ads.criticae.service;

import com.ads.criticae.dto.PosterImagem;
import com.ads.criticae.dto.RankingFilme;
import com.ads.criticae.exception.RegraNegocioException;
import com.ads.criticae.model.Filme;
import com.ads.criticae.repository.FilmeRepository;
import com.ads.criticae.repository.PosterRepository;
import com.ads.criticae.repository.RankingRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

@Service
public class FilmeService {

    // Regras do ranking (em constantes para ficar fácil de ajustar)
    private static final int MIN_AVALIACOES_RANKING = 3;  // evita 1 nota 5 liderar o ranking
    private static final int TAMANHO_RANKING = 10;

    // Regras do pôster enviado por arquivo
    private static final long TAMANHO_MAX_POSTER = 2L * 1024 * 1024; // 2MB
    // Todo PNG verdadeiro começa com estes 8 bytes (a "assinatura" do formato)
    private static final byte[] ASSINATURA_PNG =
            {(byte) 0x89, 0x50, 0x4E, 0x47, 0x0D, 0x0A, 0x1A, 0x0A};

    private final FilmeRepository repository;
    private final RankingRepository rankingRepository;
    private final PosterRepository posterRepository;

    public FilmeService(FilmeRepository repository,
                        RankingRepository rankingRepository,
                        PosterRepository posterRepository) {
        this.repository = repository;
        this.rankingRepository = rankingRepository;
        this.posterRepository = posterRepository;
    }

    // ---------- Consultas ----------

    public List<Filme> listar() {
        return repository.findAll();
    }

    public List<Filme> buscarPorTitulo(String titulo) {
        return repository.buscarPorTitulo(titulo);
    }

    public List<Filme> buscarPorGenero(Long generoId) {
        return repository.buscarPorGenero(generoId);
    }

    public Filme buscar(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new RegraNegocioException("Filme não encontrado"));
    }

    /** Regra de negócio principal: filmes mais bem avaliados. */
    public List<RankingFilme> ranking() {
        return rankingRepository.buscar(MIN_AVALIACOES_RANKING, TAMANHO_RANKING);
    }

    /**
     * Média das notas de um filme (null se não houver avaliações).
     * Usa o mesmo cálculo do ranking (feito no banco), para os dois nunca divergirem.
     */
    public BigDecimal mediaDoFilme(Long filmeId) {
        return rankingRepository.mediaDoFilme(filmeId);
    }

    // ---------- Escrita ----------

    /** Salva o filme sem mexer no pôster enviado por arquivo. */
    @Transactional
    public Filme salvar(Filme filme) {
        return salvar(filme, null, false);
    }

    /**
     * SOBRECARGA: mesmo nome, parâmetros diferentes. Esta versão também trata o PNG.
     *
     * @param poster        arquivo PNG enviado (null ou vazio = não enviou)
     * @param removerPoster true = apaga o PNG atual (ignorado se enviou um novo)
     */
    @Transactional
    public Filme salvar(Filme filme, MultipartFile poster, boolean removerPoster) {
        validar(filme);

        // Valida a imagem ANTES de gravar o filme, para não deixar dados pela metade
        boolean enviouPoster = poster != null && !poster.isEmpty();
        byte[] bytes = enviouPoster ? lerPng(poster) : null;

        Filme salvo = repository.save(filme);

        if (enviouPoster) {
            posterRepository.salvar(salvo.getId(), "image/png", bytes); // novo ou substitui
        } else if (removerPoster) {
            posterRepository.excluir(salvo.getId());
        }
        return salvo;
    }

    @Transactional
    public void excluir(Long id) {
        repository.deleteById(id); // avaliações, gêneros e pôster caem em cascata
    }

    // ---------- Pôster (PNG guardado no banco) ----------

    public Optional<PosterImagem> buscarPoster(Long filmeId) {
        return posterRepository.buscar(filmeId);
    }

    public boolean temPoster(Long filmeId) {
        return posterRepository.existe(filmeId);
    }

    /** Valida tamanho e formato do arquivo e devolve os bytes. */
    private byte[] lerPng(MultipartFile arquivo) {
        if (arquivo.getSize() > TAMANHO_MAX_POSTER) {
            throw new RegraNegocioException("O pôster deve ter no máximo 2MB");
        }
        byte[] bytes;
        try {
            bytes = arquivo.getBytes();
        } catch (IOException e) {
            throw new RegraNegocioException("Não foi possível ler a imagem enviada");
        }
        // Confere o conteúdo real: renomear um .jpg para .png não passa
        boolean ehPng = bytes.length >= ASSINATURA_PNG.length
                && Arrays.equals(Arrays.copyOf(bytes, ASSINATURA_PNG.length), ASSINATURA_PNG);
        if (!ehPng) {
            throw new RegraNegocioException("O pôster deve ser uma imagem PNG válida");
        }
        return bytes;
    }

    // ---------- Validação ----------

    private void validar(Filme f) {
        if (f.getTitulo() == null || f.getTitulo().isBlank()) {
            throw new RegraNegocioException("O título é obrigatório");
        }
        if (f.getTitulo().length() > 200) {
            throw new RegraNegocioException("O título deve ter no máximo 200 caracteres");
        }
        if (f.getAno() == null || f.getAno() < 1888) {
            throw new RegraNegocioException("Informe um ano válido (1888 ou posterior)");
        }
        if (f.getDuracao() != null && f.getDuracao() <= 0) {
            throw new RegraNegocioException("A duração deve ser maior que zero");
        }

        // URL do pôster é opcional; se preenchida, precisa ser um link http(s)
        if (f.getPosterUrl() != null) {
            String url = f.getPosterUrl().trim();
            if (url.isEmpty()) {
                f.setPosterUrl(null);                       // vazio vira null
            } else {
                if (url.length() > 500) {
                    throw new RegraNegocioException("A URL do pôster deve ter no máximo 500 caracteres");
                }
                if (!url.matches("^https?://\\S+$")) {
                    throw new RegraNegocioException("A URL do pôster deve começar com http:// ou https://");
                }
                f.setPosterUrl(url);
            }
        }
    }
}