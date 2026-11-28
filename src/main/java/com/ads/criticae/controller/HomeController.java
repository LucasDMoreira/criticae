package com.ads.criticae.controller;

import com.ads.criticae.service.FilmeService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

/** Página inicial: ranking dos filmes mais bem avaliados. */
@Controller
public class HomeController {

    private final FilmeService filmeService;

    public HomeController(FilmeService filmeService) {
        this.filmeService = filmeService;
    }

    @GetMapping("/")
    public String home(Model model) {
        // "ranking" fica disponível no template home.html
        model.addAttribute("ranking", filmeService.ranking());
        return "home"; // templates/home.html
    }
}