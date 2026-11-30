package com.bcopstein.ex4_lancheriaddd_v1.Configuracao;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import com.bcopstein.ex4_lancheriaddd_v1.Adaptadores.Apresentacao.Seguranca.AutenticacaoInterceptor;

// Rotas públicas: /auth/** (UC12), POST /clientes (UC11), /h2 e /.
// As rotas do administrador e do cliente exigem login.
@Configuration
public class ConfiguracaoWeb implements WebMvcConfigurer {
    private final AutenticacaoInterceptor autenticacaoInterceptor;

    public ConfiguracaoWeb(AutenticacaoInterceptor autenticacaoInterceptor) {
        this.autenticacaoInterceptor = autenticacaoInterceptor;
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(autenticacaoInterceptor)
                .addPathPatterns("/adm/**", "/cardapio/**", "/pedidos/**");
    }
}
