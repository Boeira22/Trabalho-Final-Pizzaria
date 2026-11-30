package com.bcopstein.ex4_lancheriaddd_v1.Adaptadores.Apresentacao;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.bcopstein.ex4_lancheriaddd_v1.Aplicacao.PagarPedidoUC;
import com.bcopstein.ex4_lancheriaddd_v1.Aplicacao.SubmeterPedidoUC;
import com.bcopstein.ex4_lancheriaddd_v1.Aplicacao.Requests.SubmeterPedidoRequest;
import com.bcopstein.ex4_lancheriaddd_v1.Aplicacao.Responses.SubmeterPedidoResponse;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Entidades.ResultadoPagamento;
import org.springframework.web.bind.annotation.GetMapping;
import com.bcopstein.ex4_lancheriaddd_v1.Aplicacao.ConsultarStatusPedidoUC;
import com.bcopstein.ex4_lancheriaddd_v1.Aplicacao.Responses.StatusPedidoResponse;


@RestController
@RequestMapping("/pedidos")
public class PedidoController {
    private SubmeterPedidoUC submeterPedidoUC;
       private PagarPedidoUC pagarPedidoUC;
    private ConsultarStatusPedidoUC consultarStatusPedidoUC;

    public PedidoController(SubmeterPedidoUC submeterPedidoUC, PagarPedidoUC pagarPedidoUC,
            ConsultarStatusPedidoUC consultarStatusPedidoUC) {
        this.submeterPedidoUC = submeterPedidoUC;
        this.pagarPedidoUC = pagarPedidoUC;
        this.consultarStatusPedidoUC = consultarStatusPedidoUC;
    }

    @PostMapping
    @CrossOrigin("*")
    public ResponseEntity<?> submeterPedido(@RequestBody SubmeterPedidoRequest request) {
        try {
            SubmeterPedidoResponse resp = submeterPedidoUC.run(request);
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

}
