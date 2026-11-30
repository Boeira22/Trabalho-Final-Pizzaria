package com.bcopstein.ex4_lancheriaddd_v1.Dominio.Dados;

public interface EstoqueRepository {
    public int quantidadeDisponivel(long ingredienteId);
    public void atualizaQuantidade(long ingredienteId, int novaQuantidade);
}
