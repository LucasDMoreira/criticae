package com.ads.criticae.controller;

import com.ads.criticae.exception.RegraNegocioException;
import jakarta.servlet.http.HttpSession;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.multipart.MaxUploadSizeExceededException;

/**
 * Classe de apoio aplicada a TODOS os controllers:
 *  1. Disponibiliza em todas as páginas o usuário logado (para o menu e os templates).
 *  2. Captura RegraNegocioException e mostra a mensagem em uma página de erro.
 */
@ControllerAdvice
public class GlobalControllerAdvice {

    /** Chaves da sessão: id e nome do usuário logado. */
    public static final String SESSAO_USUARIO = "usuarioAtualId";
    public static final String SESSAO_NOME = "usuarioAtualNome";

    /** Id do usuário logado (null se não houver). */
    @ModelAttribute("usuarioAtualId")
    public Long usuarioAtualId(HttpSession session) {
        return (Long) session.getAttribute(SESSAO_USUARIO);
    }

    /** Nome do usuário logado, exibido no menu. */
    @ModelAttribute("usuarioAtualNome")
    public String usuarioAtualNome(HttpSession session) {
        return (String) session.getAttribute(SESSAO_NOME);
    }

    /** Qualquer RegraNegocioException não tratada vira uma página de erro amigável. */
    @ExceptionHandler(RegraNegocioException.class)
    public String tratarRegraNegocio(RegraNegocioException e, Model model) {
        model.addAttribute("erro", e.getMessage());
        return "erro";
    }

    /** Arquivo maior que o limite do application.yml. */
    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public String tratarArquivoGrande(Model model) {
        model.addAttribute("erro", "O arquivo enviado é maior que 2MB");
        return "erro";
    }
}