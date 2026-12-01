package edu.ifms.produto.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import edu.ifms.produto.entity.Produto;

public interface ProdutoRepository extends JpaRepository<Produto, Long> {

}
