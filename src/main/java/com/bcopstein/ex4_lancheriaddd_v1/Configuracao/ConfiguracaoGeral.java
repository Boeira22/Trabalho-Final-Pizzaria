package com.bcopstein.ex4_lancheriaddd_v1.Configuracao;

import java.time.Clock;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class ConfiguracaoGeral {

    // Relógio do sistema (usado pelo PromocaoVerao). Nos testes é trocado por Clock.fixed(...)
    @Bean
    public Clock clock() {
        return Clock.systemDefaultZone();
    }

    // Criptografia das senhas (UC11). O login do UC12 usa este mesmo bean: passwordEncoder.matches(senha, hash)
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
