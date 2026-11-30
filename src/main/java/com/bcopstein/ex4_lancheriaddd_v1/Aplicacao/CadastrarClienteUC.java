package com.bcopstein.ex4_lancheriaddd_v1.Aplicacao;

import org.springframework.stereotype.Component;

import com.bcopstein.ex4_lancheriaddd_v1.Aplicacao.Requests.CadastrarClienteRequest;
import com.bcopstein.ex4_lancheriaddd_v1.Aplicacao.Responses.ClienteResponse;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Entidades.Cliente;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Servicos.ClienteService;

@Component
public class CadastrarClienteUC {
    private ClienteService clienteService;

    public CadastrarClienteUC(ClienteService clienteService) {
        this.clienteService = clienteService;
    }

    public ClienteResponse run(CadastrarClienteRequest req) {
        Cliente cliente = clienteService.cadastrar(req.usuario(), req.senha(), req.nome(), req.cpf(),
                                                   req.celular(), req.endereco(), req.email());
        // a resposta não leva a senha
        return new ClienteResponse(cliente.getUsuario(), cliente.getNome(), cliente.getCpf(),
                                   cliente.getCelular(), cliente.getEndereco(), cliente.getEmail());
    }
}
