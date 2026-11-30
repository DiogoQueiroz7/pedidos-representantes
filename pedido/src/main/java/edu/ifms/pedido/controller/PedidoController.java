package edu.ifms.pedido.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import edu.ifms.pedido.entity.Pedido;
import edu.ifms.pedido.service.PedidoService;

@RestController
@RequestMapping("/pedidos")
public class PedidoController {

  private final PedidoService pedidoService;

  public PedidoController(PedidoService pedidoService) {
    this.pedidoService = pedidoService;
  }

  @PostMapping
  public ResponseEntity<Pedido> create(@RequestBody Pedido pedido) {
    Pedido novoPedido = pedidoService.cadastrar(pedido);

    return ResponseEntity.status(HttpStatus.CREATED).body(novoPedido);
  }

  @GetMapping
  public ResponseEntity<List<Pedido>> readAll() {
    return ResponseEntity.ok(pedidoService.buscarTodos());
  }

  @GetMapping("/{id}")
  public ResponseEntity<Pedido> readById(@PathVariable Long id) {
    Pedido pedido = pedidoService.buscarPorId(id);

    if (pedido == null)
      return ResponseEntity.notFound().build();

    return ResponseEntity.ok(pedido);
  }

  @DeleteMapping("/{id}")
  public ResponseEntity<Void> excluir(@PathVariable Long id) {
    boolean excluido = pedidoService.excluir(id);

    if (! excluido)
      return ResponseEntity.notFound().build();

    return ResponseEntity.noContent().build();
  }

}
