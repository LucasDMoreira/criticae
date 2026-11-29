package com.ads.criticae.config;

import com.ads.criticae.controller.GlobalControllerAdvice;
import com.ads.criticae.exception.AcessoNegadoException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.web.servlet.HandlerInterceptor;

/**
 * Roda ANTES das rotas de administração (criar, editar e excluir filmes; gêneros).
 * Se o usuário logado não for admin, interrompe com AcessoNegadoException,
 * que o GlobalControllerAdvice transforma em uma página de erro (HTTP 403).
 */
public class AdminInterceptor implements HandlerInterceptor {

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response,
                             Object handler) {
        HttpSession session = request.getSession(false);
        boolean admin = session != null
                && Boolean.TRUE.equals(session.getAttribute(GlobalControllerAdvice.SESSAO_ADMIN));

        if (!admin) {
            throw new AcessoNegadoException("Acesso restrito a administradores");
        }
        return true;
    }
}