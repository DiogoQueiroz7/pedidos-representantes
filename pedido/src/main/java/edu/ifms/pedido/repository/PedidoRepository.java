package edu.ifms.pedido.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import edu.ifms.pedido.entity.Pedido;

public interface PedidoRepository extends JpaRepository<Pedido, Long> {

}
