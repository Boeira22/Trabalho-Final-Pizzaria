package com.bcopstein.ex4_lancheriaddd_v1.Dominio.Servicos.Descontos;

import org.springframework.stereotype.Component;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Entidades.ItemPedido;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Entidades.Cliente;
import java.util.List;
import java.time.Clock;
import java.time.LocalDateTime;

@Component 
public class PromocaoVerao implements PoliticaDescontos{
    private final Clock clock;

    // O Clock vem por injeção (bean em ConfiguracaoGeral) para os testes poderem fixar a data
    public PromocaoVerao(Clock clock) {
        this.clock = clock;
    }

    @Override
    public double calcular(Cliente cliente, List<ItemPedido> itens) {
        LocalDateTime agora = LocalDateTime.now(clock);
        if (agora.getMonthValue() == 12 || agora.getMonthValue() <= 2) { //dezembro, janeiro, fevereiro
            return 0.1; //10% de desconto
        }
        return 0.0; //0% de desconto
    }

    public String getCodigo(){
        return "PromocaoVerao";
    }
}
