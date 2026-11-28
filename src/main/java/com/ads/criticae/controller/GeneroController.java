package com.ads.criticae.controller;

import com.ads.criticae.exception.RegraNegocioException;
import com.ads.criticae.model.Genero;
import com.ads.criticae.service.GeneroService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/** CRUD de gêneros. A mesma página mostra a lista e o formulário. */
@Controller
@RequestMapping("/generos")
public class GeneroController {

    private final GeneroService service;

    public GeneroController(GeneroService service) {
        this.service = service;
    }

    /** Lista + formulário vazio (para cadastrar). */
    @GetMapping
    public String listar(Model model) {
        model.addAttribute("generos", service.listar());
        model.addAttribute("genero", new Genero());
        return "generos/lista";
    }

    /** Lista + formulário preenchido com o gênero a editar. */
    @GetMapping("/{id}/editar")
    public String editar(@PathVariable Long id, Model model) {
        model.addAttribute("generos", service.listar());
        model.addAttribute("genero", service.buscar(id));
        return "generos/lista";
    }

    /** Cria ou atualiza (id vazio = novo). */
    @PostMapping("/salvar")
    public String salvar(@ModelAttribute Genero genero, RedirectAttributes redirect) {
        try {
            service.salvar(genero); // valida nome vazio e duplicado
            redirect.addFlashAttribute("sucesso", "Gênero salvo!");
        } catch (RegraNegocioException e) {
            redirect.addFlashAttribute("erro", e.getMessage());
        }
        return "redirect:/generos";
    }

    @PostMapping("/{id}/excluir")
    public String excluir(@PathVariable Long id, RedirectAttributes redirect) {
        service.excluir(id);
        redirect.addFlashAttribute("sucesso", "Gênero excluído.");
        return "redirect:/generos";
    }
}