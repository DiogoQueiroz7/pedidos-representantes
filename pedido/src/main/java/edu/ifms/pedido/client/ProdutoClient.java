package edu.ifms.pedido.client;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import edu.ifms.pedido.dto.ProdutoDto;

@Component
public class ProdutoClient {

  private final RestClient restClient;

  public ProdutoClient(@Value("${services.produto.url}") String baseUrl) {
    restClient = RestClient.builder()
        .baseUrl(baseUrl)
        .build();
  }

  public ProdutoDto buscarProduto(Long id) {
    return restClient.get()
        .uri("/produtos/{id}", id)
        .retrieve()
        .body(ProdutoDto.class);
  }

}
