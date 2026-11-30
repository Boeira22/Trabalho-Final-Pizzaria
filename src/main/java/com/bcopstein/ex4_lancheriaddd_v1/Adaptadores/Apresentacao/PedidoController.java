package com.bcopstein.ex4_lancheriaddd_v1.Adaptadores.Apresentacao;
import java.time.LocalDate;
import java.util.List;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import com.bcopstein.ex4_lancheriaddd_v1.Adaptadores.Apresentacao.Seguranca.AutenticacaoInterceptor;
import com.bcopstein.ex4_lancheriaddd_v1.Aplicacao.CancelarPedidoUC;
import com.bcopstein.ex4_lancheriaddd_v1.Aplicacao.ConsultarStatusPedidoUC;
import com.bcopstein.ex4_lancheriaddd_v1.Aplicacao.ListarPedidosEntreguesUC;
import com.bcopstein.ex4_lancheriaddd_v1.Aplicacao.PagarPedidoUC;
import com.bcopstein.ex4_lancheriaddd_v1.Aplicacao.SubmeterPedidoUC;
import com.bcopstein.ex4_lancheriaddd_v1.Aplicacao.Requests.SubmeterPedidoRequest;
import com.bcopstein.ex4_lancheriaddd_v1.Aplicacao.Responses.PedidoEntregueResponse;
import com.bcopstein.ex4_lancheriaddd_v1.Aplicacao.Responses.StatusPedidoResponse;
import com.bcopstein.ex4_lancheriaddd_v1.Aplicacao.Responses.SubmeterPedidoResponse;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Entidades.ResultadoCancelamento;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Entidades.ResultadoPagamento;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Entidades.Sessao;


@RestController
@RequestMapping("/pedidos")
public class PedidoController {
    private SubmeterPedidoUC submeterPedidoUC;
    private PagarPedidoUC pagarPedidoUC;
    private ConsultarStatusPedidoUC consultarStatusPedidoUC;
    private CancelarPedidoUC cancelarPedidoUC;
    private ListarPedidosEntreguesUC listarPedidosEntreguesUC;

    public PedidoController(SubmeterPedidoUC submeterPedidoUC, PagarPedidoUC pagarPedidoUC,
            ConsultarStatusPedidoUC consultarStatusPedidoUC, CancelarPedidoUC cancelarPedidoUC,
            ListarPedidosEntreguesUC listarPedidosEntreguesUC) {
        this.submeterPedidoUC = submeterPedidoUC;
        this.pagarPedidoUC = pagarPedidoUC;
        this.consultarStatusPedidoUC = consultarStatusPedidoUC;
        this.cancelarPedidoUC = cancelarPedidoUC;
        this.listarPedidosEntreguesUC = listarPedidosEntreguesUC;
    }

    // UC6: POST /pedidos {"itens":[{"produtoId":1,"quantidade":2}]} -> 200 aprovado / 409 negado / 400
    // O cliente do pedido é sempre o usuário logado (o cpf vem da sessão, não do corpo da requisição)
    @PostMapping
    @CrossOrigin("*")
    public ResponseEntity<?> submeterPedido(@RequestBody SubmeterPedidoRequest request,
            @RequestAttribute(AutenticacaoInterceptor.ATRIBUTO_SESSAO) Sessao sessao) {
        try {
            SubmeterPedidoResponse resp = submeterPedidoUC.run(new SubmeterPedidoRequest(sessao.cpf(), request.itens()));
           if (resp.aprovado()) {
                return ResponseEntity.ok(resp); // 200
            } else {
                return ResponseEntity.status(HttpStatus.CONFLICT).body(resp); // 409
            }

        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());   // 400
        }
    }

    @PostMapping("/{id}/pagamento")
    @CrossOrigin("*")
    public ResponseEntity<String> pagarPedido(@PathVariable(value = "id") long id) {
        ResultadoPagamento r = pagarPedidoUC.run(id);
        return switch (r) {
            case PAGO -> ResponseEntity.ok("Pagamento confirmado. Numero do pedido: " + id);
            case NAO_ENCONTRADO -> ResponseEntity.notFound().build();
            case STATUS_INVALIDO -> ResponseEntity.status(HttpStatus.CONFLICT).body("Pedido nao esta APROVADO");
            case RECUSADO -> ResponseEntity.status(HttpStatus.PAYMENT_REQUIRED).body("Pagamento recusado");
        };
    }

    // UC7: GET /pedidos/{id}/status -> 200 {"id":1,"status":"APROVADO"} ou 404
    @GetMapping("/{id}/status")
    @CrossOrigin("*")
    public ResponseEntity<StatusPedidoResponse> consultarStatus(@PathVariable(value = "id") long id) {
        StatusPedidoResponse resp = consultarStatusPedidoUC.run(id);
        if (resp == null) {
            return ResponseEntity.notFound().build(); // 404
        }
        return ResponseEntity.ok(resp); // 200
    }

    // UC8: PUT /pedidos/{id}/cancelar -> 200 / 404 / 409
    @PutMapping("/{id}/cancelar")
    @CrossOrigin("*")
    public ResponseEntity<String> cancelarPedido(@PathVariable(value = "id") long id) {
        ResultadoCancelamento r = cancelarPedidoUC.run(id);
        return switch (r) {
            case CANCELADO -> ResponseEntity.ok("Pedido " + id + " cancelado");
            case NAO_ENCONTRADO -> ResponseEntity.notFound().build();
            case STATUS_INVALIDO -> ResponseEntity.status(HttpStatus.CONFLICT).body("So e possivel cancelar pedido APROVADO (ainda nao pago)");
        };
    }

    // UC10: GET /pedidos/entregues?inicio=2026-11-01&fim=2026-11-30
    // Lista os pedidos do usuário logado (o CPF vem da sessão do UC12)
    @GetMapping("/entregues")
    @CrossOrigin("*")
    public ResponseEntity<?> listarEntregues(@RequestAttribute(AutenticacaoInterceptor.ATRIBUTO_SESSAO) Sessao sessao,
            @RequestParam(value = "inicio") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate inicio,
            @RequestParam(value = "fim") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fim) {
        try {
            List<PedidoEntregueResponse> lista = listarPedidosEntreguesUC.run(sessao.cpf(), inicio, fim);
            return ResponseEntity.ok(lista); // 200 (lista vazia se não houver)
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage()); // 400
        }
    }
}
