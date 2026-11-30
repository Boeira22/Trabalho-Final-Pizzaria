package com.bcopstein.ex4_lancheriaddd_v1.Adaptadores.Apresentacao;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.bcopstein.ex4_lancheriaddd_v1.Aplicacao.SubmeterPedidoUC;
import com.bcopstein.ex4_lancheriaddd_v1.Aplicacao.Requests.SubmeterPedidoRequest;
import com.bcopstein.ex4_lancheriaddd_v1.Aplicacao.Responses.SubmeterPedidoResponse;


@RestController
@RequestMapping("/pedidos")
public class PedidoController {
    private SubmeterPedidoUC submeterPedidoUC;

    public PedidoController(SubmeterPedidoUC submeterPedidoUC) {
        this.submeterPedidoUC = submeterPedidoUC;
    }

    @PostMapping
    @CrossOrigin("*")
    public ResponseEntity<?> submeterPedido(@RequestBody SubmeterPedidoRequest request) {
        try {
            SubmeterPedidoResponse resp = submeterPedidoUC.run(request);
           if (resp.aprovado()) {
                return ResponseEntity.ok(resp); // 200
            } else {
                return ResponseEntity.status(HttpStatus.CONFLICT).body(resp); // 403
            }

        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());   // 400
        }
    }
}