package com.bcopstein.ex4_lancheriaddd_v1.Dominio.Servicos;
import org.springframework.stereotype.Service;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Dados.EstoqueRepository;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Entidades.Ingrediente;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Entidades.ItemPedido;
import java.util.*;

@Service
public class EstoqueService {
    private EstoqueRepository estoqueRepository;

    public EstoqueService(EstoqueRepository estoqueRepository) {
        this.estoqueRepository = estoqueRepository;
    }

    private Map<Long, Integer> porcoesNecessarias(List<ItemPedido> itens) {
         Map<Long, Integer> necessidade = new HashMap<>();
    for (ItemPedido item : itens) {
        for (Ingrediente ing : item.getItem().getReceita().getIngredientes()) {
            long id = ing.getId();
            necessidade.put(id, necessidade.getOrDefault(id, 0) + item.getQuantidade());
        }
    }
    return necessidade;
}

    public List<ItemPedido> itensIndisponiveis(List<ItemPedido> itens) {
    List<ItemPedido> indisponiveis = new ArrayList<>();
    Map<Long, Integer> necessidade = porcoesNecessarias(itens);
    for (ItemPedido item : itens) {
        for (Ingrediente ing : item.getItem().getReceita().getIngredientes()) {
            long id = ing.getId();
            if (estoqueRepository.quantidadeDisponivel(id) < necessidade.get(id)) {
                indisponiveis.add(item);
                break;   // já sabemos que esse item falha, vai pro próximo item
            }
        }
    }
    return indisponiveis;
}

    public void baixa(List<ItemPedido> itens) {
        Map<Long, Integer> necessidade = porcoesNecessarias(itens);
        for (Map.Entry<Long, Integer> entry : necessidade.entrySet()) {
            long ingredienteId = entry.getKey();
            int quantidadeAtual = estoqueRepository.quantidadeDisponivel(ingredienteId);
            int novaQuantidade = quantidadeAtual - entry.getValue();
            estoqueRepository.atualizaQuantidade(ingredienteId, novaQuantidade);
        }
    }

    // UC8: inverso do baixa - devolve ao estoque as porções que o pedido tinha consumido
    public void devolve(List<ItemPedido> itens) {
        Map<Long, Integer> necessidade = porcoesNecessarias(itens);
        for (Map.Entry<Long, Integer> entry : necessidade.entrySet()) {
            long ingredienteId = entry.getKey();
            int quantidadeAtual = estoqueRepository.quantidadeDisponivel(ingredienteId);
            int novaQuantidade = quantidadeAtual + entry.getValue();
            estoqueRepository.atualizaQuantidade(ingredienteId, novaQuantidade);
        }
    }
}
