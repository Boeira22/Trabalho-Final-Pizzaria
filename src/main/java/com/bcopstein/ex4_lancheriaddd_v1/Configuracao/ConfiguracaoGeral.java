package com.bcopstein.ex4_lancheriaddd_v1.Configuracao;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class ConfiguracaoGeral {

    // Criptografia das senhas (UC11). O login do UC12 usa este mesmo bean: passwordEncoder.matches(senha, hash)
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
