package com.ads.criticae.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/** Registra os interceptors: 1º exige login, 2º exige perfil admin nas rotas de gestão. */
@Configuration
public class WebConfig implements WebMvcConfigurer {

    @Override
    public void addInterceptors(InterceptorRegistry registry) {

        // 1) Login obrigatório em tudo, menos login, cadastro, estáticos e erro
        registry.addInterceptor(new AutenticacaoInterceptor())
                .addPathPatterns("/**")
                .excludePathPatterns("/login", "/cadastro", "/css/**", "/error");

        // 2) Só admin: gestão de filmes e de gêneros.
        //    /filmes, /filmes/{id}, /filmes/{id}/poster e as avaliações continuam abertos.
        registry.addInterceptor(new AdminInterceptor())
                .addPathPatterns(
                        "/generos/**",
                        "/filmes/novo",
                        "/filmes/salvar",
                        "/filmes/*/editar",
                        "/filmes/*/excluir");
    }
}