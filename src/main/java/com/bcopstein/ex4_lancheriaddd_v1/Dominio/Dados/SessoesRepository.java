package com.bcopstein.ex4_lancheriaddd_v1.Dominio.Dados;

import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Entidades.Sessao;

// Guarda as sessões abertas. Hoje fica em memória; pode ser trocado por banco/Redis sem mexer no domínio.
public interface SessoesRepository {
    void salvar(Sessao sessao);
    Sessao buscarPorToken(String token); // null se não existe
    void remover(String token);
}
