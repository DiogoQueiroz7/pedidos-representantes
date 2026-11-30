package edu.ifms.pedido.client;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import edu.ifms.pedido.dto.ClienteDto;

@Component
public class ClienteClient {

  private final RestClient restClient;

  public ClienteClient(@Value("${services.cliente.url}") String baseUrl) {
    restClient = RestClient.builder()
        .baseUrl(baseUrl)
        .build();
  }

  public ClienteDto buscarCliente(Long id) {
    return restClient.get()
        .uri("/clientes/{id}", id)
        .retrieve()
        .body(ClienteDto.class);
  }

}
