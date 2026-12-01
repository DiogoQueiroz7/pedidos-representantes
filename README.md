# Pedidos de Representantes

Projeto final da disciplina de APIs e Microsserviços - TADS IFMS.

Sistema para representantes comerciais registrarem os pedidos dos seus clientes. São três microsserviços em Java com Spring Boot, que conversam por HTTP (RestClient) e por mensagens (RabbitMQ).

Integrantes:

- Diogo Queiroz
- Fillype Oliveira
- Jonathan Patrocinio

A documentação do projeto (domínio, arquitetura, diagrama e fluxo de dados) está em [docs/documentacao.md](docs/documentacao.md).

## Microsserviços

| Serviço | Porta | Recurso | O que faz |
|---|---|---|---|
| produto | 8081 | /produtos | cadastro de produtos, preço e estoque |
| cliente | 8082 | /clientes | cadastro de clientes |
| pedido | 8083 | /pedidos | pedidos e itens do pedido |

Cada serviço tem o seu banco H2, salvo na pasta `data` do serviço.

## Tecnologias

- Java 17
- Spring Boot 4.1 (Spring Web, Spring Data JPA, H2, Lombok, DevTools)
- Spring for RabbitMQ
- RabbitMQ 4 no Docker
- Maven (cada serviço tem o `mvnw`)

## Pré-requisitos

- JDK 17 ou mais novo
- Docker
- VS Code com o Extension Pack for Java (opcional)
- Postman, Insomnia ou parecido para testar

## Como rodar

### 1. RabbitMQ

Na primeira vez:

```bash
docker run -d --name rabbitmq -p 5672:5672 -p 15672:15672 rabbitmq:4-management
```

Nas outras vezes:

```bash
docker start rabbitmq
```

Painel do RabbitMQ: http://localhost:15672 (usuário `guest` e senha `guest`). Na aba Queues aparecem as filas `estoque.baixar` e `estoque.devolver`.

### 2. Microsserviços

Pelo VS Code: abrir a pasta do projeto, ir em Run and Debug e iniciar `ProdutoApplication`, `ClienteApplication` e `PedidoApplication`.

Pelo terminal (um terminal para cada serviço):

```bash
cd produto
./mvnw spring-boot:run
```

```bash
cd cliente
./mvnw spring-boot:run
```

```bash
cd pedido
./mvnw spring-boot:run
```

No Windows, usar `mvnw.cmd spring-boot:run` no cmd ou `.\mvnw.cmd spring-boot:run` no PowerShell.

Os endereços que o pedido usa para chamar os outros serviços estão no `application.properties` do pedido (`services.produto.url` e `services.cliente.url`). A configuração do RabbitMQ (`spring.rabbitmq.*`) está no `application.properties` do produto e do pedido.

### 3. Testando

Cadastrar um produto - `POST http://localhost:8081/produtos`

```json
{ "nome": "Caderno 10 matérias", "preco": 24.90, "estoque": 100 }
```

Cadastrar um cliente - `POST http://localhost:8082/clientes`

```json
{ "razaoSocial": "Papelaria Três Lagoas LTDA", "cnpj": "12.345.678/0001-90", "cidade": "Três Lagoas", "uf": "MS" }
```

Fazer um pedido - `POST http://localhost:8083/pedidos`

```json
{
  "clienteId": 1,
  "representante": "João",
  "itens": [
    { "produtoId": 1, "quantidade": 10 }
  ]
}
```

Depois disso, o `GET http://localhost:8081/produtos/1` mostra o estoque em 90. Cancelando o pedido com `DELETE http://localhost:8083/pedidos/1`, o estoque volta para 100.

## Endpoints

### produto (8081)

| Método | Caminho | Descrição | Resposta |
|---|---|---|---|
| POST | /produtos | cadastra | 201 |
| GET | /produtos | lista todos | 200 |
| GET | /produtos/{id} | busca pelo id | 200 ou 404 |
| PUT | /produtos/{id} | atualiza | 200 ou 404 |
| DELETE | /produtos/{id} | exclui | 204 ou 404 |

### cliente (8082)

| Método | Caminho | Descrição | Resposta |
|---|---|---|---|
| POST | /clientes | cadastra | 201 |
| GET | /clientes | lista todos | 200 |
| GET | /clientes/{id} | busca pelo id | 200 ou 404 |
| PUT | /clientes/{id} | atualiza | 200 ou 404 |
| DELETE | /clientes/{id} | exclui | 204 ou 404 |

### pedido (8083)

| Método | Caminho | Descrição | Resposta |
|---|---|---|---|
| POST | /pedidos | faz o pedido | 201, 400 ou 503 |
| GET | /pedidos | lista todos | 200 |
| GET | /pedidos/{id} | busca pelo id | 200 ou 404 |
| DELETE | /pedidos/{id} | cancela e devolve o estoque | 204, 404 ou 503 |

Erros do `POST /pedidos`:

- 400: cliente ou produto que não existe, pedido sem itens, quantidade zero ou negativa, ou estoque insuficiente.
- 503: serviço de clientes, serviço de produtos ou RabbitMQ fora do ar.

## Banco de dados

Console do H2 de cada serviço:

| Serviço | Console | JDBC URL |
|---|---|---|
| produto | http://localhost:8081/h2-console | jdbc:h2:file:./data/produto |
| cliente | http://localhost:8082/h2-console | jdbc:h2:file:./data/cliente |
| pedido | http://localhost:8083/h2-console | jdbc:h2:file:./data/pedido |

Usuário `admin`, sem senha.

## Deploy no Render

Os três serviços também rodam no Render, no plano gratuito. Cada serviço tem um `Dockerfile` e o arquivo `render.yaml` na raiz descreve os três (Blueprint).

Endereços publicados:

| Serviço | Endereço |
|---|---|
| produto | https://pedidos-rep-produto.onrender.com/produtos |
| cliente | https://pedidos-rep-cliente.onrender.com/clientes |
| pedido | https://pedidos-rep-pedido.onrender.com/pedidos |

Os testes da seção "Testando" funcionam do mesmo jeito, trocando `http://localhost:808x` pelo endereço do serviço.

O Render não tem RabbitMQ, então usamos o plano gratuito do CloudAMQP. O endereço da instância (`amqps://...`) vai na variável `SPRING_RABBITMQ_ADDRESSES`, no painel do Render.

| Variável | Serviço | Valor |
|---|---|---|
| `PORT` | todos | porta do serviço (8081, 8082 e 8083) |
| `SPRING_RABBITMQ_ADDRESSES` | produto e pedido | endereço do CloudAMQP |
| `SERVICES_PRODUTO_URL` | pedido | endereço público do produto no Render |
| `SERVICES_CLIENTE_URL` | pedido | endereço público do cliente no Render |

Observações do plano gratuito:

- o serviço dorme depois de 15 minutos sem acesso, e a primeira requisição depois disso demora uns 2 minutos;
- o banco H2 volta vazio sempre que o serviço reinicia.
