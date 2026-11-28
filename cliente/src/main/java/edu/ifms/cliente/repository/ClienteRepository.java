package edu.ifms.cliente.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import edu.ifms.cliente.entity.Cliente;

public interface ClienteRepository extends JpaRepository<Cliente, Long> {

}
