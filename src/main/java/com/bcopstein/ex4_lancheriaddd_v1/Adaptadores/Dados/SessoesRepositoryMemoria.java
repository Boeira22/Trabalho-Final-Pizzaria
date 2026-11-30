package com.bcopstein.ex4_lancheriaddd_v1.Adaptadores.Dados;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.stereotype.Repository;

import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Dados.SessoesRepository;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Entidades.Sessao;

@Repository
public class SessoesRepositoryMemoria implements SessoesRepository {
    private final Map<String, Sessao> sessoes = new ConcurrentHashMap<>();

    @Override
    public void salvar(Sessao sessao) {
        sessoes.put(sessao.token(), sessao);
    }

    @Override
    public Sessao buscarPorToken(String token) {
        return token == null ? null : sessoes.get(token);
    }

    @Override
    public void remover(String token) {
        if (token != null) sessoes.remove(token);
    }
}
