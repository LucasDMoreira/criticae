package com.ads.criticae.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/** Registra o interceptor de autenticação e define quais caminhos são públicos. */
@Configuration
public class WebConfig implements WebMvcConfigurer {

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(new AutenticacaoInterceptor())
                .addPathPatterns("/**")                        // protege tudo...
                .excludePathPatterns("/login", "/cadastro",    // ...menos login e cadastro
                        "/css/**", "/error");                  // e arquivos estáticos/erro
    }
}