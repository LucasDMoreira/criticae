package com.ads.criticae.controller;

import com.ads.criticae.exception.AcessoNegadoException;
import com.ads.criticae.exception.RegraNegocioException;
import jakarta.servlet.http.HttpSession;
import org.springframework.http.HttpStatus;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.multipart.MaxUploadSizeExceededException;

/**
 * Classe de apoio aplicada a TODOS os controllers:
 *  1. Disponibiliza em todas as páginas o usuário logado e o perfil (para menu e templates).
 *  2. Captura erros de regra de negócio e mostra a mensagem em uma página de erro.
 */
@ControllerAdvice
public class GlobalControllerAdvice {

    /** Chaves da sessão: id, nome e perfil do usuário logado. */
    public static final String SESSAO_USUARIO = "usuarioAtualId";
    public static final String SESSAO_NOME = "usuarioAtualNome";
    public static final String SESSAO_ADMIN = "usuarioAtualAdmin";

    // ---------- Dados disponíveis em todas as páginas ----------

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

    /** true se o usuário logado é administrador (usado para mostrar/esconder botões). */
    @ModelAttribute("usuarioAdmin")
    public boolean usuarioAdmin(HttpSession session) {
        return Boolean.TRUE.equals(session.getAttribute(SESSAO_ADMIN));
    }

    // ---------- Tratamento de erros ----------

    /** Usuário sem permissão: página de erro com status 403. */
    @ExceptionHandler(AcessoNegadoException.class)
    @ResponseStatus(HttpStatus.FORBIDDEN)
    public String tratarAcessoNegado(AcessoNegadoException e, Model model, HttpSession session) {
        return paginaDeErro(e.getMessage(), model, session);
    }

    /** Qualquer outra RegraNegocioException não tratada vira uma página de erro amigável. */
    @ExceptionHandler(RegraNegocioException.class)
    public String tratarRegraNegocio(RegraNegocioException e, Model model, HttpSession session) {
        return paginaDeErro(e.getMessage(), model, session);
    }

    /** Arquivo maior que o limite do application.yaml. */
    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public String tratarArquivoGrande(Model model, HttpSession session) {
        return paginaDeErro("O arquivo enviado é maior que 2MB", model, session);
    }

    /**
     * Os métodos @ModelAttribute acima NÃO rodam nos @ExceptionHandler, então
     * repassamos aqui os dados do menu (nome e perfil) para a página de erro.
     */
    private String paginaDeErro(String mensagem, Model model, HttpSession session) {
        model.addAttribute("erro", mensagem);
        model.addAttribute("usuarioAtualNome", session.getAttribute(SESSAO_NOME));
        model.addAttribute("usuarioAdmin", Boolean.TRUE.equals(session.getAttribute(SESSAO_ADMIN)));
        return "erro";
    }
}