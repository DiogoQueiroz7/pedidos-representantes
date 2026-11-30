package edu.ifms.pedido.dto;

public record ProdutoDto(

    Long id,
    String nome,
    Double preco,
    Integer estoque

) {}
