package br.com.baozistore.controller;

import br.com.baozistore.dto.PedidoRequest;
import br.com.baozistore.model.Cliente;
import br.com.baozistore.model.Pedido;
import br.com.baozistore.model.Produto;
import br.com.baozistore.repository.ClienteRepository;
import br.com.baozistore.repository.PedidoRepository;
import br.com.baozistore.repository.ProdutoRepository;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/pedidos")
public class PedidoController {

    private final PedidoRepository pedidoRepository;
    private final ClienteRepository clienteRepository;
    private final ProdutoRepository produtoRepository;

    public PedidoController(PedidoRepository pedidoRepository,
                            ClienteRepository clienteRepository,
                            ProdutoRepository produtoRepository) {
        this.pedidoRepository = pedidoRepository;
        this.clienteRepository = clienteRepository;
        this.produtoRepository = produtoRepository;
    }

    @PostMapping
    public ResponseEntity<?> criar(@RequestBody PedidoRequest req) {
        if (req.getClienteId() == null || req.getProdutoId() == null
                || req.getQuantidade() == null || req.getQuantidade() <= 0) {
            return ResponseEntity.badRequest()
                    .body("Informe clienteId, produtoId e quantidade maior que zero.");
        }
        Optional<Cliente> cliente = clienteRepository.findById(req.getClienteId());
        Optional<Produto> produto = produtoRepository.findById(req.getProdutoId());
        if (cliente.isEmpty() || produto.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Cliente ou produto não encontrado.");
        }
        Pedido pedido = new Pedido();
        pedido.setCliente(cliente.get());
        pedido.setProduto(produto.get());
        pedido.setQuantidade(req.getQuantidade());
        return ResponseEntity.status(HttpStatus.CREATED).body(pedidoRepository.save(pedido));
    }

    @GetMapping
    public List<Pedido> listar() {
        return pedidoRepository.findAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Pedido> buscar(@PathVariable Long id) {
        return pedidoRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> atualizar(@PathVariable Long id, @RequestBody PedidoRequest req) {
        Optional<Pedido> existente = pedidoRepository.findById(id);
        if (existente.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        Pedido pedido = existente.get();
        if (req.getClienteId() != null) {
            Optional<Cliente> c = clienteRepository.findById(req.getClienteId());
            if (c.isEmpty()) return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Cliente não encontrado.");
            pedido.setCliente(c.get());
        }
        if (req.getProdutoId() != null) {
            Optional<Produto> p = produtoRepository.findById(req.getProdutoId());
            if (p.isEmpty()) return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Produto não encontrado.");
            pedido.setProduto(p.get());
        }
        if (req.getQuantidade() != null && req.getQuantidade() > 0) {
            pedido.setQuantidade(req.getQuantidade());
        }
        return ResponseEntity.ok(pedidoRepository.save(pedido));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> apagar(@PathVariable Long id) {
        if (!pedidoRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        pedidoRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}
