package edu.ifms.pedido.mensageria;

import java.util.List;

import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

import edu.ifms.pedido.config.RabbitConfig;
import edu.ifms.pedido.dto.MovimentoEstoqueDto;
import edu.ifms.pedido.entity.ItemPedido;

@Component
public class EstoqueProducer {

  private final RabbitTemplate rabbitTemplate;

  public EstoqueProducer(RabbitTemplate rabbitTemplate) {
    this.rabbitTemplate = rabbitTemplate;
  }

  // Uma mensagem para cada item
  public void baixarEstoque(List<ItemPedido> itens) {
    for (ItemPedido item : itens) {
      MovimentoEstoqueDto movimento = new MovimentoEstoqueDto(item.getProdutoId(), item.getQuantidade());

      rabbitTemplate.convertAndSend(RabbitConfig.FILA_BAIXAR_ESTOQUE, movimento);
    }
  }

  // Usado no cancelamento do pedido
  public void devolverEstoque(List<ItemPedido> itens) {
    for (ItemPedido item : itens) {
      MovimentoEstoqueDto movimento = new MovimentoEstoqueDto(item.getProdutoId(), item.getQuantidade());

      rabbitTemplate.convertAndSend(RabbitConfig.FILA_DEVOLVER_ESTOQUE, movimento);
    }
  }

}
