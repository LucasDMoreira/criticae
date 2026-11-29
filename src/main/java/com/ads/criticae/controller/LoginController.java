package com.ads.criticae.controller;

import com.ads.criticae.exception.RegraNegocioException;
import com.ads.criticae.model.Usuario;
import com.ads.criticae.service.UsuarioService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

/** Login (e-mail + senha), logout e cadastro. */
@Controller
public class LoginController {

    private final UsuarioService usuarioService;

    public LoginController(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    // ---------- LOGIN ----------

    /** Mostra o formulário de login (se já logado, vai direto para a home). */
    @GetMapping("/login")
    public String formularioLogin(HttpSession session) {
        if (session.getAttribute(GlobalControllerAdvice.SESSAO_USUARIO) != null) {
            return "redirect:/";
        }
        return "login";
    }

    /** Valida e-mail + senha e grava o usuário na sessão. */
    @PostMapping("/login")
    public String entrar(@RequestParam String email,
                         @RequestParam String senha,
                         HttpServletRequest request,
                         Model model) {
        try {
            Usuario usuario = usuarioService.entrar(email, senha);
            iniciarSessao(request, usuario);
            return "redirect:/";
        } catch (RegraNegocioException e) {
            model.addAttribute("erro", e.getMessage());
            model.addAttribute("email", email); // mantém o e-mail; a senha nunca volta para a tela
            return "login";
        }
    }

    // ---------- LOGOUT ----------

    /** Encerra a sessão e volta para o login. */
    @PostMapping("/logout")
    public String sair(HttpSession session) {
        session.invalidate();
        return "redirect:/login";
    }

    // ---------- CADASTRO ----------

    @GetMapping("/cadastro")
    public String formularioCadastro() {
        return "cadastro";
    }

    /** Cria o usuário (com senha) e já o deixa logado. */
    @PostMapping("/cadastro")
    public String cadastrar(@RequestParam String nome,
                            @RequestParam String email,
                            @RequestParam String senha,
                            @RequestParam String confirmacao,
                            HttpServletRequest request,
                            Model model) {
        try {
            Usuario usuario = usuarioService.cadastrar(nome, email, senha, confirmacao);
            iniciarSessao(request, usuario);
            return "redirect:/";
        } catch (RegraNegocioException e) {
            model.addAttribute("erro", e.getMessage());
            model.addAttribute("nome", nome);   // mantém nome e e-mail; as senhas nunca voltam
            model.addAttribute("email", email);
            return "cadastro";
        }
    }

    // ---------- Auxiliar ----------

    /** Guarda id, nome e perfil do usuário na sessão (é isso que os interceptors conferem). */
    private void iniciarSessao(HttpServletRequest request, Usuario usuario) {
        // Troca o id da sessão ao logar (boa prática de segurança: evita "session fixation")
        request.getSession(true);
        request.changeSessionId();
        HttpSession session = request.getSession();
        session.setAttribute(GlobalControllerAdvice.SESSAO_USUARIO, usuario.getId());
        session.setAttribute(GlobalControllerAdvice.SESSAO_NOME, usuario.getNome());
        session.setAttribute(GlobalControllerAdvice.SESSAO_ADMIN, usuario.isAdmin());
    }
}