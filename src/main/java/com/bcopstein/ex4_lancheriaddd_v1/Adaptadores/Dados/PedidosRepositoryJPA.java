package com.bcopstein.ex4_lancheriaddd_v1.Adaptadores.Dados;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.bcopstein.ex4_lancheriaddd_v1.Adaptadores.Dados.JPA.ClienteJpaRepository;
import com.bcopstein.ex4_lancheriaddd_v1.Adaptadores.Dados.JPA.ItemPedidoJPA;
import com.bcopstein.ex4_lancheriaddd_v1.Adaptadores.Dados.JPA.MapeadorJPA;
import com.bcopstein.ex4_lancheriaddd_v1.Adaptadores.Dados.JPA.MudancaStatusJPA;
import com.bcopstein.ex4_lancheriaddd_v1.Adaptadores.Dados.JPA.PedidoJPA;
import com.bcopstein.ex4_lancheriaddd_v1.Adaptadores.Dados.JPA.PedidoJpaRepository;
import com.bcopstein.ex4_lancheriaddd_v1.Adaptadores.Dados.JPA.ProdutoJpaRepository;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Dados.PedidosRepository;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Entidades.Pedido;

@Repository
public class PedidosRepositoryJPA implements PedidosRepository {
    private final PedidoJpaRepository pedidoJpa;
    private final ClienteJpaRepository clienteJpa;
    private final ProdutoJpaRepository produtoJpa;

    public PedidosRepositoryJPA(PedidoJpaRepository pedidoJpa, ClienteJpaRepository clienteJpa,
            ProdutoJpaRepository produtoJpa) {
        this.pedidoJpa = pedidoJpa;
        this.clienteJpa = clienteJpa;
        this.produtoJpa = produtoJpa;
    }

    @Override
    @Transactional(readOnly = true)
    public int countPedidosByCliente(String clienteCpf, LocalDateTime desde) {
        return (int) pedidoJpa.countByClienteCpfAndDataHoraGreaterThanEqual(clienteCpf, desde);
    }

    @Override
    @Transactional
    public Pedido salvar(Pedido pedido) {
        List<ItemPedidoJPA> itens = pedido.getItens().stream()
            .map(i -> new ItemPedidoJPA(produtoJpa.getReferenceById(i.getItem().getId()), i.getQuantidade()))
            .toList();
        List<MudancaStatusJPA> historico = pedido.getHistorico().stream().map(MapeadorJPA::mudancaStatus).toList();
        PedidoJPA jpa = new PedidoJPA(clienteJpa.getReferenceById(pedido.getCliente().getCpf()),
            pedido.getDataHoraPagamento(), pedido.getStatus().name(), pedido.getValor(), pedido.getImpostos(),
            pedido.getDesconto(), pedido.getValorCobrado(), itens, historico);
        PedidoJPA salvo = pedidoJpa.save(jpa);
        pedido.atribuiId(salvo.getId()); // o banco gera o id; o pedido de domínio passa a conhecê-lo
        return pedido;
    }

    @Override
    @Transactional(readOnly = true)
    public Pedido buscarPorId(long id) {
        return pedidoJpa.findById(id).map(MapeadorJPA::pedido).orElse(null); // não encontrado = null
    }

    @Override
    @Transactional
    public void atualizar(Pedido pedido) {
        // depois de criado, o que muda no pedido é o status e o histórico de status
        PedidoJPA jpa = pedidoJpa.findById(pedido.getId())
            .orElseThrow(() -> new IllegalArgumentException("Pedido não encontrado: " + pedido.getId()));
        jpa.setStatus(pedido.getStatus().name());
        jpa.getHistorico().clear();
        jpa.getHistorico().addAll(pedido.getHistorico().stream().map(MapeadorJPA::mudancaStatus).toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<Pedido> listarPorCliente(String cpf) {
        // converte para domínio aqui dentro, enquanto a transação está aberta (evita LazyInitializationException)
        return pedidoJpa.findByClienteCpf(cpf).stream().map(MapeadorJPA::pedido).toList();
    }
}
