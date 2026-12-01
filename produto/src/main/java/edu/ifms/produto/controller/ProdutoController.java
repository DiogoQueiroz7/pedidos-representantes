package edu.ifms.produto.controller;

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

import edu.ifms.produto.entity.Produto;
import edu.ifms.produto.service.ProdutoService;

@RestController
@RequestMapping("/produtos")
public class ProdutoController {

  private final ProdutoService produtoService;

  public ProdutoController(ProdutoService produtoService) {
    this.produtoService = produtoService;
  }

  @PostMapping
  public ResponseEntity<Produto> create(@RequestBody Produto produto) {
    Produto produtoSalvo = produtoService.cadastrar(produto);

    return ResponseEntity.status(HttpStatus.CREATED).body(produtoSalvo);
  }

  @GetMapping
  public ResponseEntity<List<Produto>> readAll() {
    return ResponseEntity.ok(produtoService.buscarTodos());
  }

  @GetMapping("/{id}")
  public ResponseEntity<Produto> readById(@PathVariable Long id) {
    Produto produto = produtoService.buscarPorId(id);

    if (produto == null)
      return ResponseEntity.notFound().build();

    return ResponseEntity.ok(produto);
  }

  @PutMapping("/{id}")
  public ResponseEntity<Produto> update(@PathVariable Long id, @RequestBody Produto produto) {
    Produto produtoAtualizado = produtoService.atualizar(id, produto);

    if (produtoAtualizado == null)
      return ResponseEntity.notFound().build();

    return ResponseEntity.ok(produtoAtualizado);
  }

  @DeleteMapping("/{id}")
  public ResponseEntity<Void> excluir(@PathVariable Long id) {
    boolean excluido = produtoService.excluir(id);

    if (! excluido)
      return ResponseEntity.notFound().build();

    return ResponseEntity.noContent().build();
  }

}
