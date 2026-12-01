package edu.ifms.produto.mensageria;

import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

import edu.ifms.produto.config.RabbitConfig;
import edu.ifms.produto.dto.MovimentoEstoqueDto;
import edu.ifms.produto.service.ProdutoService;

@Component
public class EstoqueConsumer {

  private final ProdutoService produtoService;

  public EstoqueConsumer(ProdutoService produtoService) {
    this.produtoService = produtoService;
  }

  // Lê a fila estoque.baixar
  @RabbitListener(queues = RabbitConfig.FILA_BAIXAR_ESTOQUE)
  public void baixarEstoque(MovimentoEstoqueDto movimento) {
    produtoService.baixarEstoque(movimento.produtoId(), movimento.quantidade());
  }

  // Lê a fila estoque.devolver
  @RabbitListener(queues = RabbitConfig.FILA_DEVOLVER_ESTOQUE)
  public void devolverEstoque(MovimentoEstoqueDto movimento) {
    produtoService.devolverEstoque(movimento.produtoId(), movimento.quantidade());
  }

}
