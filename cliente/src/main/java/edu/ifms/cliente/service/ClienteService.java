package edu.ifms.cliente.service;

import java.util.List;

import org.springframework.stereotype.Service;

import edu.ifms.cliente.entity.Cliente;
import edu.ifms.cliente.repository.ClienteRepository;

@Service
public class ClienteService {

  private final ClienteRepository clienteRepository;

  public ClienteService(ClienteRepository clienteRepository) {
    this.clienteRepository = clienteRepository;
  }

  public Cliente cadastrar(Cliente cliente) {
    return clienteRepository.save(cliente);
  }

  public List<Cliente> buscarTodos() {
    return clienteRepository.findAll();
  }

  public Cliente buscarPorId(Long id) {
    return clienteRepository.findById(id).orElse(null);
  }

  public Cliente atualizar(Long id, Cliente cliente) {
    Cliente clienteExistente = buscarPorId(id);

    if (clienteExistente == null)
      return null;

    clienteExistente.setRazaoSocial(cliente.getRazaoSocial());
    clienteExistente.setCnpj(cliente.getCnpj());
    clienteExistente.setCidade(cliente.getCidade());
    clienteExistente.setUf(cliente.getUf());

    return clienteRepository.save(clienteExistente);
  }

  public boolean excluir(Long id) {
    if (! clienteRepository.existsById(id))
      return false;

    clienteRepository.deleteById(id);

    return true;
  }

}
