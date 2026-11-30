package edu.ifms.pedido.entity;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@Entity
public class Pedido {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  private Long clienteId;

  private String nomeCliente;

  private String representante;

  private LocalDate dataPedido;

  private Double valorTotal;

  // Itens salvos na tabela pedido_itens
  @ElementCollection(fetch = FetchType.EAGER)
  private List<ItemPedido> itens = new ArrayList<>();

}
