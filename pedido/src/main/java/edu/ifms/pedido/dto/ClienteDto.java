package edu.ifms.pedido.dto;

public record ClienteDto(

    Long id,
    String razaoSocial,
    String cnpj,
    String cidade,
    String uf

) {}
