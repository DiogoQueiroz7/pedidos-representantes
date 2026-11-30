package edu.ifms.pedido.service;

import java.time.LocalDate;
import java.util.List;

import org.springframework.amqp.AmqpException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.server.ResponseStatusException;

import edu.ifms.pedido.client.ClienteClient;
import edu.ifms.pedido.client.ProdutoClient;
import edu.ifms.pedido.dto.ClienteDto;
import edu.ifms.pedido.dto.ProdutoDto;
import edu.ifms.pedido.entity.ItemPedido;
import edu.ifms.pedido.entity.Pedido;
import edu.ifms.pedido.mensageria.EstoqueProducer;
import edu.ifms.pedido.repository.PedidoRepository;

@Service
public class PedidoService {

  private final PedidoRepository pedidoRepository;
  private final ProdutoClient produtoClient;
  private final ClienteClient clienteClient;
  private final EstoqueProducer estoqueProducer;

  public PedidoService(PedidoRepository pedidoRepository, ProdutoClient produtoClient,
      ClienteClient clienteClient, EstoqueProducer estoqueProducer
  ) {
    this.pedidoRepository = pedidoRepository;
    this.produtoClient = produtoClient;
    this.clienteClient = clienteClient;
    this.estoqueProducer = estoqueProducer;
  }

  public Pedido cadastrar(Pedido pedido) {
    ClienteDto cliente = buscarCliente(pedido.getClienteId());

    if (pedido.getItens() == null || pedido.getItens().isEmpty())
      throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "O pedido precisa ter pelo menos um item.");

    double total = 0;

    for (ItemPedido item : pedido.getItens()) {
      if (item.getQuantidade() == null || item.getQuantidade() <= 0)
        throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "A quantidade de cada item deve ser maior que zero.");

      ProdutoDto produto = buscarProduto(item.getProdutoId());

      if (produto.estoque() == null || produto.estoque() < item.getQuantidade())
        throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
            "Estoque insuficiente para o produto " + produto.nome() + ".");

      // Guarda o nome e o preço da hora da venda
      item.setNomeProduto(produto.nome());
      item.setPrecoUnitario(produto.preco());

      total += produto.preco() * item.getQuantidade();
    }

    pedido.setNomeCliente(cliente.razaoSocial());
    pedido.setDataPedido(LocalDate.now());
    pedido.setValorTotal(Math.round(total * 100) / 100.0);

    Pedido pedidoSalvo = pedidoRepository.save(pedido);

    // Baixa o estoque pelo RabbitMQ
    try {
      estoqueProducer.baixarEstoque(pedidoSalvo.getItens());
    } catch (AmqpException e) {
      // Se o RabbitMQ estiver fora, apaga o pedido
      pedidoRepository.delete(pedidoSalvo);
      throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "O RabbitMQ está indisponível. O pedido não foi gravado.");
    }

    return pedidoSalvo;
  }

  public List<Pedido> buscarTodos() {
    return pedidoRepository.findAll();
  }

  public Pedido buscarPorId(Long id) {
    return pedidoRepository.findById(id).orElse(null);
  }

  // Cancela o pedido e devolve o estoque
  public boolean excluir(Long id) {
    Pedido pedido = buscarPorId(id);

    if (pedido == null)
      return false;

    try {
      estoqueProducer.devolverEstoque(pedido.getItens());
    } catch (AmqpException e) {
      throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "O RabbitMQ está indisponível. O pedido não foi cancelado.");
    }

    pedidoRepository.delete(pedido);

    return true;
  }

  // Verifica se o cliente existe
  private ClienteDto buscarCliente(Long id) {
    try {
      return clienteClient.buscarCliente(id);
    } catch (HttpClientErrorException.NotFound e) {
      throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "O cliente informado não existe.");
    } catch (ResourceAccessException e) {
      throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "O serviço de clientes está indisponível.");
    }
  }

  // Verifica se o produto existe
  private ProdutoDto buscarProduto(Long id) {
    try {
      return produtoClient.buscarProduto(id);
    } catch (HttpClientErrorException.NotFound e) {
      throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "O produto " + id + " não existe.");
    } catch (ResourceAccessException e) {
      throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "O serviço de produtos está indisponível.");
    }
  }

}
