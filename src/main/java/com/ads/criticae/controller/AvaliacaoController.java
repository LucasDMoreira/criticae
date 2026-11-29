package com.ads.criticae.controller;

import com.ads.criticae.exception.RegraNegocioException;
import com.ads.criticae.model.Avaliacao;
import com.ads.criticae.service.AvaliacaoService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * CRUD de avaliações. O autor é o usuário logado (guardado na sessão).
 * As regras (nota 1-5, comentário até 1000 caracteres, uma avaliação por filme,
 * só o autor altera) estão no AvaliacaoService.
 */
@Controller
public class AvaliacaoController {

    private final AvaliacaoService service;

    public AvaliacaoController(AvaliacaoService service) {
        this.service = service;
    }

    /** CREATE: nova avaliação para o filme. */
    @PostMapping("/filmes/{filmeId}/avaliacoes")
    public String criar(@PathVariable Long filmeId,
                        @RequestParam Integer nota,
                        @RequestParam(required = false) String comentario,
                        HttpSession session,
                        RedirectAttributes redirect) {
        try {
            service.criar(usuarioAtual(session), filmeId, nota, comentario);
            redirect.addFlashAttribute("sucesso", "Avaliação publicada!");
        } catch (RegraNegocioException e) {
            redirect.addFlashAttribute("erro", e.getMessage());
        }
        return "redirect:/filmes/" + filmeId;
    }

    /** UPDATE: abre o formulário de edição (só para o autor). */
    @GetMapping("/avaliacoes/{id}/editar")
    public String editar(@PathVariable Long id, HttpSession session, Model model) {
        Avaliacao avaliacao = service.buscarDoAutor(id, usuarioAtual(session));
        model.addAttribute("avaliacao", avaliacao);
        return "avaliacoes/form";
    }

    /** UPDATE: grava a edição. O service já confere se o usuário é o autor. */
    @PostMapping("/avaliacoes/{id}/atualizar")
    public String atualizar(@PathVariable Long id,
                            @RequestParam Integer nota,
                            @RequestParam(required = false) String comentario,
                            HttpSession session,
                            RedirectAttributes redirect) {
        try {
            Avaliacao salva = service.atualizar(id, usuarioAtual(session), nota, comentario);
            redirect.addFlashAttribute("sucesso", "Avaliação atualizada!");
            return "redirect:/filmes/" + salva.getFilmeId();
        } catch (RegraNegocioException e) {
            // Volta para o formulário de edição mostrando o erro
            redirect.addFlashAttribute("erro", e.getMessage());
            return "redirect:/avaliacoes/" + id + "/editar";
        }
    }

    /** DELETE: exclui a avaliação (só o autor). O service devolve o id do filme para o redirect. */
    @PostMapping("/avaliacoes/{id}/excluir")
    public String excluir(@PathVariable Long id, HttpSession session, RedirectAttributes redirect) {
        Long filmeId = service.excluir(id, usuarioAtual(session));
        redirect.addFlashAttribute("sucesso", "Avaliação excluída.");
        return "redirect:/filmes/" + filmeId;
    }

    /** Lê o usuário logado; sem login, lança erro de regra de negócio. */
    private Long usuarioAtual(HttpSession session) {
        Long id = (Long) session.getAttribute(GlobalControllerAdvice.SESSAO_USUARIO);
        if (id == null) {
            throw new RegraNegocioException("Faça login para avaliar");
        }
        return id;
    }
}