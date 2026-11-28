package com.ads.criticae.controller;

import com.ads.criticae.exception.RegraNegocioException;
import com.ads.criticae.model.Avaliacao;
import com.ads.criticae.model.Filme;
import com.ads.criticae.model.Genero;
import com.ads.criticae.model.GeneroRef;
import com.ads.criticae.model.Usuario;
import com.ads.criticae.service.AvaliacaoService;
import com.ads.criticae.service.FilmeService;
import com.ads.criticae.service.GeneroService;
import com.ads.criticae.service.UsuarioService;
import jakarta.servlet.http.HttpSession;
import org.springframework.http.CacheControl;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.OptionalDouble;
import java.util.Set;
import java.util.stream.Collectors;

/** CRUD de filmes: listar (com busca e filtro), detalhe, criar, editar, excluir e pôster. */
@Controller
@RequestMapping("/filmes")
public class FilmeController {

    private final FilmeService filmeService;
    private final GeneroService generoService;
    private final AvaliacaoService avaliacaoService;
    private final UsuarioService usuarioService;

    public FilmeController(FilmeService filmeService, GeneroService generoService,
                           AvaliacaoService avaliacaoService, UsuarioService usuarioService) {
        this.filmeService = filmeService;
        this.generoService = generoService;
        this.avaliacaoService = avaliacaoService;
        this.usuarioService = usuarioService;
    }

    // ---------- READ: lista com busca por título e filtro por gênero ----------

    @GetMapping
    public String listar(@RequestParam(required = false) String titulo,
                         @RequestParam(required = false) Long generoId,
                         Model model) {
        // 1) Busca por título (se preenchido) ou traz todos
        List<Filme> filmes = (titulo != null && !titulo.isBlank())
                ? filmeService.buscarPorTitulo(titulo.trim())
                : filmeService.listar();

        // 2) Filtro por gênero (se escolhido): mantém só os filmes que têm aquele gênero.
        //    GeneroRef é um record, então o equals compara pelo generoId.
        if (generoId != null) {
            GeneroRef ref = new GeneroRef(generoId);
            filmes = filmes.stream().filter(f -> f.getGeneros().contains(ref)).toList();
        }

        model.addAttribute("filmes", filmes);
        model.addAttribute("generos", generoService.listar());   // opções do filtro
        model.addAttribute("generoNomes", mapaGeneros());         // id -> nome, para as etiquetas
        model.addAttribute("titulo", titulo);                     // mantém o que foi digitado
        model.addAttribute("generoId", generoId);                 // mantém o filtro escolhido
        return "filmes/lista";
    }

    // ---------- READ: detalhe do filme + avaliações ----------

    @GetMapping("/{id}")
    public String detalhe(@PathVariable Long id, HttpSession session, Model model) {
        Filme filme = filmeService.buscar(id); // lança RegraNegocioException se não existir
        List<Avaliacao> avaliacoes = avaliacaoService.listarPorFilme(id);

        // Média calculada na hora a partir das notas (vazio se não há avaliações)
        OptionalDouble media = avaliacoes.stream().mapToInt(Avaliacao::getNota).average();

        // O usuário atual já avaliou? Se sim, o formulário de nova avaliação não aparece.
        Long usuarioAtualId = (Long) session.getAttribute(GlobalControllerAdvice.SESSAO_USUARIO);
        boolean jaAvaliou = usuarioAtualId != null
                && avaliacoes.stream().anyMatch(a -> a.getUsuarioId().equals(usuarioAtualId));

        model.addAttribute("filme", filme);
        model.addAttribute("avaliacoes", avaliacoes);
        model.addAttribute("media", media.isPresent() ? Double.valueOf(media.getAsDouble()) : null);
        model.addAttribute("jaAvaliou", jaAvaliou);
        model.addAttribute("generoNomes", mapaGeneros());
        model.addAttribute("usuarioNomes", mapaUsuarios()); // id -> nome do autor da crítica
        model.addAttribute("temPoster", filmeService.temPoster(id)); // há PNG enviado?
        return "filmes/detalhe";
    }

    // ---------- Imagem do pôster (PNG guardado no banco) ----------

    /** Devolve os bytes do PNG; o <img> do detalhe aponta para cá. */
    @GetMapping("/{id}/poster")
    public ResponseEntity<byte[]> poster(@PathVariable Long id) {
        return filmeService.buscarPoster(id)
                .map(p -> ResponseEntity.ok()
                        .contentType(MediaType.parseMediaType(p.tipo()))
                        .cacheControl(CacheControl.noCache()) // sempre confere se mudou
                        .body(p.dados()))
                .orElse(ResponseEntity.notFound().build());
    }

    // ---------- CREATE: abrir formulário vazio ----------

    @GetMapping("/novo")
    public String novo(Model model) {
        return abrirFormulario(new Filme(), model);
    }

    // ---------- UPDATE: abrir formulário preenchido ----------

    @GetMapping("/{id}/editar")
    public String editar(@PathVariable Long id, Model model) {
        return abrirFormulario(filmeService.buscar(id), model);
    }

    // ---------- CREATE/UPDATE: gravar (id vazio = novo; id preenchido = edição) ----------

    @PostMapping("/salvar")
    public String salvar(@ModelAttribute Filme filme,            // campos do formulário -> objeto Filme
                         BindingResult binding,                   // precisa vir logo após o @ModelAttribute
                         @RequestParam(required = false) List<Long> generoIds,  // checkboxes marcados
                         @RequestParam(required = false) MultipartFile poster,  // arquivo PNG (opcional)
                         @RequestParam(defaultValue = "false") boolean removerPoster,
                         Model model,
                         RedirectAttributes redirect) {

        // Converte os ids marcados nos checkboxes em GeneroRef (tabela filme_genero)
        Set<GeneroRef> refs = new HashSet<>();
        if (generoIds != null) {
            generoIds.forEach(gid -> refs.add(new GeneroRef(gid)));
        }
        filme.setGeneros(refs);

        // Erro de conversão (ex.: texto em campo numérico)
        if (binding.hasErrors()) {
            model.addAttribute("erro", "Dados inválidos: confira os campos numéricos.");
            return abrirFormulario(filme, model);
        }

        try {
            // Validações do filme, da URL e do PNG ficam no service
            Filme salvo = filmeService.salvar(filme, poster, removerPoster);
            redirect.addFlashAttribute("sucesso", "Filme salvo com sucesso!");
            return "redirect:/filmes/" + salvo.getId();
        } catch (RegraNegocioException e) {
            // Mostra o erro e mantém o que foi digitado (o arquivo precisa ser escolhido de novo)
            model.addAttribute("erro", e.getMessage());
            return abrirFormulario(filme, model);
        }
    }

    // ---------- DELETE ----------

    @PostMapping("/{id}/excluir")
    public String excluir(@PathVariable Long id, RedirectAttributes redirect) {
        filmeService.excluir(id);
        redirect.addFlashAttribute("sucesso", "Filme excluído.");
        return "redirect:/filmes";
    }

    // ---------- Métodos auxiliares ----------

    /** Prepara os dados comuns do formulário (filme, gêneros disponíveis e marcados). */
    private String abrirFormulario(Filme filme, Model model) {
        Set<Long> selecionados = filme.getGeneros().stream()
                .map(GeneroRef::generoId)
                .collect(Collectors.toSet());
        model.addAttribute("filme", filme);
        model.addAttribute("generos", generoService.listar());
        model.addAttribute("selecionados", selecionados);
        // Só filmes já salvos podem ter PNG (id != null)
        model.addAttribute("temPoster", filme.getId() != null && filmeService.temPoster(filme.getId()));
        return "filmes/form";
    }

    /** Mapa id -> nome dos gêneros, para mostrar nomes em vez de ids nas páginas. */
    private Map<Long, String> mapaGeneros() {
        return generoService.listar().stream()
                .collect(Collectors.toMap(Genero::getId, Genero::getNome));
    }

    /** Mapa id -> nome dos usuários, para mostrar o autor de cada avaliação. */
    private Map<Long, String> mapaUsuarios() {
        return usuarioService.listar().stream()
                .collect(Collectors.toMap(Usuario::getId, Usuario::getNome));
    }
}