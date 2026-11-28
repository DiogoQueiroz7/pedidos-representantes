# Documentação - Pedidos de Representantes

## 1. Domínio

O domínio escolhido é a venda feita por representantes comerciais. Em muitas indústrias e distribuidoras, quem faz o pedido não é o próprio cliente: o representante visita as lojas da região, anota o que cada cliente quer comprar e envia o pedido para a empresa.

Escolhemos esse domínio porque um dos integrantes trabalha com um sistema de pedidos desse tipo, então já conhecemos o processo e as regras do dia a dia (cliente cadastrado, preço do produto, estoque).

## 2. Propósito

O sistema serve para o representante registrar o pedido de um cliente com um ou mais produtos. Antes de salvar, ele confere se o cliente e os produtos existem e se tem estoque, e calcula o valor total. Depois de salvar, o estoque dos produtos é baixado. Se o pedido for cancelado, o estoque volta.

Com isso a empresa não recebe pedido de cliente ou produto que não existe, e o estoque fica sempre atualizado com as vendas.

## 3. Arquitetura

São três microsserviços separados. Cada um roda na sua porta, tem o seu banco H2 e pode ser iniciado ou parado sem depender dos outros para compilar. O RabbitMQ roda em um container Docker.

```mermaid
flowchart LR
    U["Representante<br/>(Postman / Insomnia)"]

    subgraph PRODUTO["produto :8081"]
        P["API /produtos"]
        PC["EstoqueConsumer"]
        PDB[("H2 produto")]
    end

    subgraph CLIENTE["cliente :8082"]
        C["API /clientes"]
        CDB[("H2 cliente")]
    end

    subgraph PEDIDO["pedido :8083"]
        PE["API /pedidos"]
        PP["EstoqueProducer"]
        PEDB[("H2 pedido")]
    end

    subgraph RABBIT["RabbitMQ :5672 (Docker)"]
        Q1[["fila estoque.baixar"]]
        Q2[["fila estoque.devolver"]]
    end

    U -->|HTTP| P
    U -->|HTTP| C
    U -->|HTTP| PE

    PE -->|"GET /clientes/{id} (RestClient)"| C
    PE -->|"GET /produtos/{id} (RestClient)"| P

    PE --> PP
    PP -->|publica| Q1
    PP -->|publica| Q2
    Q1 -->|consome| PC
    Q2 -->|consome| PC

    P --- PDB
    PC --- PDB
    C --- CDB
    PE --- PEDB
```

Os três serviços usam as mesmas camadas: Controller (recebe as requisições), Service (regras), Repository (banco) e Entity (dados salvos). O pedido tem também os pacotes `client` (chamadas HTTP aos outros serviços), `dto` (records com os dados que vêm dos outros serviços) e `mensageria` (envio das mensagens para o RabbitMQ).

## 4. Microsserviços

### produto (8081)

Cadastro de produtos com nome, preço e estoque. Tem o CRUD completo em `/produtos`.

Também lê duas filas do RabbitMQ, na classe `EstoqueConsumer`:

- `estoque.baixar`: tira do estoque quando um pedido é feito;
- `estoque.devolver`: devolve ao estoque quando um pedido é cancelado.

### cliente (8082)

Cadastro de clientes com razão social, CNPJ, cidade e UF. Tem o CRUD completo em `/clientes`. O pedido consulta esse serviço para saber se o cliente existe.

### pedido (8083)

Registra os pedidos em `/pedidos`. Cada pedido tem o cliente, o nome do representante, a data, o valor total e a lista de itens (produto, quantidade e preço unitário).

O pedido guarda só o id do cliente e dos produtos, porque esses dados são dos outros serviços. Ele guarda também o nome e o preço do produto na hora da venda, para que o pedido antigo não mude se o preço do produto mudar depois.

Para conferir cliente e produtos usa o RestClient (`ClienteClient` e `ProdutoClient`). Para mexer no estoque usa o RabbitMQ (`EstoqueProducer`).

## 5. Fluxo de dados

### 5.1. Fazer um pedido

```mermaid
sequenceDiagram
    actor R as Representante
    participant PE as pedido (8083)
    participant C as cliente (8082)
    participant P as produto (8081)
    participant MQ as RabbitMQ

    R->>PE: POST /pedidos
    PE->>C: GET /clientes/{id}
    C-->>PE: 200 + cliente
    loop para cada item
        PE->>P: GET /produtos/{id}
        P-->>PE: 200 + nome, preço e estoque
    end
    PE->>PE: confere estoque, calcula o total e salva
    PE-)MQ: uma mensagem por item na fila estoque.baixar
    PE-->>R: 201 + pedido
    MQ-)P: entrega as mensagens
    P->>P: baixa o estoque
```

1. O representante manda o pedido para `POST /pedidos`.
2. Parte síncrona: o pedido chama o serviço de clientes (`GET /clientes/{id}`) e espera a resposta. Depois, para cada item, chama o serviço de produtos (`GET /produtos/{id}`) e recebe nome, preço e estoque.
3. Se o cliente ou algum produto não existir, ou se faltar estoque, a resposta é 400 e nada é salvo. Se o serviço de clientes ou de produtos estiver fora do ar, a resposta é 503.
4. Estando tudo certo, o pedido calcula o total, salva e responde 201.
5. Parte assíncrona: depois de salvar, o pedido publica uma mensagem por item na fila `estoque.baixar`. O serviço de produtos lê essas mensagens e baixa o estoque. O pedido não fica esperando essa parte.
6. Se o RabbitMQ estiver fora do ar, o pedido é apagado e a resposta é 503, para não ficar pedido salvo sem baixar o estoque.

### 5.2. Cancelar um pedido

1. O representante chama `DELETE /pedidos/{id}`.
2. O pedido publica uma mensagem por item na fila `estoque.devolver`, apaga o pedido e responde 204.
3. O serviço de produtos lê as mensagens e devolve o estoque.

Como essa parte é assíncrona, se o serviço de produtos estiver parado na hora do cancelamento, as mensagens ficam esperando na fila. Quando ele volta, lê as mensagens e o estoque é atualizado.

### 5.3. Resumo

| De | Para | Como | Para quê |
|---|---|---|---|
| pedido | cliente | HTTP síncrono (RestClient) | ver se o cliente existe |
| pedido | produto | HTTP síncrono (RestClient) | ver produto, preço e estoque |
| pedido | produto | RabbitMQ assíncrono (estoque.baixar) | baixar o estoque depois do pedido |
| pedido | produto | RabbitMQ assíncrono (estoque.devolver) | devolver o estoque no cancelamento |
