package com.bcopstein.ex4_lancheriaddd_v1.Adaptadores.Dados.JPA;

import java.util.List;

import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Entidades.Cliente;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Entidades.Ingrediente;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Entidades.ItemPedido;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Entidades.MudancaStatus;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Entidades.Pedido;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Entidades.Produto;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Entidades.Receita;

// Converte as entidades JPA (formato do banco) nas entidades de domínio.
// É isso que mantém o domínio livre de anotações JPA: só a camada de dados conhece estas classes.
public final class MapeadorJPA {
    private MapeadorJPA() {}

    public static Ingrediente ingrediente(IngredienteJPA jpa) {
        return new Ingrediente(jpa.getId(), jpa.getDescricao());
    }

    public static Receita receita(ReceitaJPA jpa) {
        List<Ingrediente> ingredientes = jpa.getIngredientes().stream().map(MapeadorJPA::ingrediente).toList();
        return new Receita(jpa.getId(), jpa.getTitulo(), ingredientes);
    }

    public static Produto produto(ProdutoJPA jpa) {
        return new Produto(jpa.getId(), jpa.getDescricao(), receita(jpa.getReceita()), jpa.getPreco());
    }

    public static Cliente cliente(ClienteJPA jpa) {
        return new Cliente(jpa.getCpf(), jpa.getNome(), jpa.getCelular(), jpa.getEndereco(), jpa.getEmail(),
            jpa.getUsuario(), jpa.getSenha());
    }

    public static Pedido pedido(PedidoJPA jpa) {
        List<ItemPedido> itens = jpa.getItens().stream()
            .map(i -> new ItemPedido(produto(i.getProduto()), i.getQuantidade()))
            .toList();
        List<MudancaStatus> historico = jpa.getHistorico().stream()
            .map(m -> new MudancaStatus(Pedido.Status.valueOf(m.getStatus()), m.getDataHora()))
            .toList();
        return new Pedido(jpa.getId(), cliente(jpa.getCliente()), jpa.getDataHora(), itens,
            jpa.getValor(), jpa.getImpostos(), jpa.getDesconto(), jpa.getValorCobrado(),
            Pedido.Status.valueOf(jpa.getStatus()), historico);
    }

    public static MudancaStatusJPA mudancaStatus(MudancaStatus m) {
        return new MudancaStatusJPA(m.status().name(), m.dataHora());
    }
}
