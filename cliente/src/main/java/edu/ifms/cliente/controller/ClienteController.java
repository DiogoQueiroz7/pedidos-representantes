package edu.ifms.cliente.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import edu.ifms.cliente.entity.Cliente;
import edu.ifms.cliente.service.ClienteService;

@RestController
@RequestMapping("/clientes")
public class ClienteController {

  private final ClienteService clienteService;

  public ClienteController(ClienteService clienteService) {
    this.clienteService = clienteService;
  }

  @PostMapping
  public ResponseEntity<Cliente> create(@RequestBody Cliente cliente) {
    Cliente clienteSalvo = clienteService.cadastrar(cliente);

    return ResponseEntity.status(HttpStatus.CREATED).body(clienteSalvo);
  }

  @GetMapping
  public ResponseEntity<List<Cliente>> readAll() {
    return ResponseEntity.ok(clienteService.buscarTodos());
  }

  @GetMapping("/{id}")
  public ResponseEntity<Cliente> readById(@PathVariable Long id) {
    Cliente cliente = clienteService.buscarPorId(id);

    if (cliente == null)
      return ResponseEntity.notFound().build();

    return ResponseEntity.ok(cliente);
  }

  @PutMapping("/{id}")
  public ResponseEntity<Cliente> update(@PathVariable Long id, @RequestBody Cliente cliente) {
    Cliente clienteAtualizado = clienteService.atualizar(id, cliente);

    if (clienteAtualizado == null)
      return ResponseEntity.notFound().build();

    return ResponseEntity.ok(clienteAtualizado);
  }

  @DeleteMapping("/{id}")
  public ResponseEntity<Void> excluir(@PathVariable Long id) {
    boolean excluido = clienteService.excluir(id);

    if (! excluido)
      return ResponseEntity.notFound().build();

    return ResponseEntity.noContent().build();
  }

}
