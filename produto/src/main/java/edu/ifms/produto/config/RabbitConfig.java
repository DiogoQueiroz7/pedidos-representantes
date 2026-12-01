package edu.ifms.produto.config;

import org.springframework.amqp.core.Queue;
import org.springframework.amqp.support.converter.JacksonJsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitConfig {

  public static final String FILA_BAIXAR_ESTOQUE = "estoque.baixar";
  public static final String FILA_DEVOLVER_ESTOQUE = "estoque.devolver";

  @Bean
  public Queue filaBaixarEstoque() {
    return new Queue(FILA_BAIXAR_ESTOQUE);
  }

  @Bean
  public Queue filaDevolverEstoque() {
    return new Queue(FILA_DEVOLVER_ESTOQUE);
  }

  // Mensagens em JSON
  @Bean
  public MessageConverter messageConverter() {
    return new JacksonJsonMessageConverter();
  }

}
