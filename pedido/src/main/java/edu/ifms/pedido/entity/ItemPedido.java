package edu.ifms.pedido.entity;

import jakarta.persistence.Embeddable;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

// Item do pedido (não tem id próprio)
@Getter
@Setter
@NoArgsConstructor
@Embeddable
public class ItemPedido {

  private Long produtoId;

  private String nomeProduto;

  private Integer quantidade;

  private Double precoUnitario;

}
