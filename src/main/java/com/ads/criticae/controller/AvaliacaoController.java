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
 * CRUD de avaliações. O autor é o usuário escolhido no menu (guardado na sessão).
 * As regras (nota 1-5, uma avaliação por filme, só o autor altera) estão no AvaliacaoService.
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

    /** UPDATE: grava a edição. */
    @PostMapping("/avaliacoes/{id}/atualizar")
    public String atualizar(@PathVariable Long id,
                            @RequestParam Integer nota,
                            @RequestParam(required = false) String comentario,
                            HttpSession session,
                            RedirectAttributes redirect) {
        Avaliacao atual = service.buscarDoAutor(id, usuarioAtual(session)); // garante o autor
        try {
            service.atualizar(id, usuarioAtual(session), nota, comentario);
            redirect.addFlashAttribute("sucesso", "Avaliação atualizada!");
        } catch (RegraNegocioException e) {
            redirect.addFlashAttribute("erro", e.getMessage());
        }
        return "redirect:/filmes/" + atual.getFilmeId();
    }

    /** DELETE: exclui a avaliação (só o autor). */
    @PostMapping("/avaliacoes/{id}/excluir")
    public String excluir(@PathVariable Long id, HttpSession session, RedirectAttributes redirect) {
        Long usuarioId = usuarioAtual(session);
        Avaliacao atual = service.buscarDoAutor(id, usuarioId); // guarda o filme para o redirect
        service.excluir(id, usuarioId);
        redirect.addFlashAttribute("sucesso", "Avaliação excluída.");
        return "redirect:/filmes/" + atual.getFilmeId();
    }

    /** Lê o usuário escolhido no menu; sem escolha, lança erro de regra de negócio. */
    private Long usuarioAtual(HttpSession session) {
        Long id = (Long) session.getAttribute(GlobalControllerAdvice.SESSAO_USUARIO);
        if (id == null) {
            throw new RegraNegocioException("Escolha quem você é no menu antes de avaliar");
        }
        return id;
    }
}