package com.ads.criticae.config;

import com.ads.criticae.controller.GlobalControllerAdvice;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.web.servlet.HandlerInterceptor;

/**
 * Roda ANTES de cada requisição protegida.
 * Se não houver usuário na sessão, redireciona para /login.
 */
public class AutenticacaoInterceptor implements HandlerInterceptor {

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response,
                             Object handler) throws Exception {
        HttpSession session = request.getSession(false); // não cria sessão nova
        boolean logado = session != null
                && session.getAttribute(GlobalControllerAdvice.SESSAO_USUARIO) != null;

        if (!logado) {
            response.sendRedirect(request.getContextPath() + "/login");
            return false; // interrompe: o controller não é executado
        }
        return true; // segue normalmente
    }
}