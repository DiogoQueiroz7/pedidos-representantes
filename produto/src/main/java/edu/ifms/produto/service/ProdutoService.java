package edu.ifms.produto.service;

import java.util.List;

import org.springframework.stereotype.Service;

import edu.ifms.produto.entity.Produto;
import edu.ifms.produto.repository.ProdutoRepository;

@Service
public class ProdutoService {

  private final ProdutoRepository produtoRepository;

  public ProdutoService(ProdutoRepository produtoRepository) {
    this.produtoRepository = produtoRepository;
  }

  public Produto cadastrar(Produto produto) {
    return produtoRepository.save(produto);
  }

  public List<Produto> buscarTodos() {
    return produtoRepository.findAll();
  }

  public Produto buscarPorId(Long id) {
    return produtoRepository.findById(id).orElse(null);
  }

  public Produto atualizar(Long id, Produto produto) {
    Produto produtoExistente = buscarPorId(id);

    if (produtoExistente == null)
      return null;

    produtoExistente.setNome(produto.getNome());
    produtoExistente.setPreco(produto.getPreco());
    produtoExistente.setEstoque(produto.getEstoque());

    return produtoRepository.save(produtoExistente);
  }

  public boolean excluir(Long id) {
    if (! produtoRepository.existsById(id))
      return false;

    produtoRepository.deleteById(id);

    return true;
  }

  // Chamado pelo EstoqueConsumer
  public void baixarEstoque(Long id, Integer quantidade) {
    Produto produto = buscarPorId(id);

    // Produto pode ter sido excluído
    if (produto == null)
      return;

    produto.setEstoque(produto.getEstoque() - quantidade);
    produtoRepository.save(produto);

    System.out.println("Estoque do produto " + id + " baixado em " + quantidade + ". Estoque atual: " + produto.getEstoque());
  }

  // Chamado pelo EstoqueConsumer
  public void devolverEstoque(Long id, Integer quantidade) {
    Produto produto = buscarPorId(id);

    if (produto == null)
      return;

    produto.setEstoque(produto.getEstoque() + quantidade);
    produtoRepository.save(produto);

    System.out.println("Estoque do produto " + id + " devolvido em " + quantidade + ". Estoque atual: " + produto.getEstoque());
  }

}
