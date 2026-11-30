# Pizzaria REST | Trabalho D

API da pizzaria feita com Java 17, Spring Boot, Spring Data JPA, H2 e Spring Security. O Swagger permite executar as chamadas pelo navegador.

## Como rodar

1. No IntelliJ, abra a pasta que contém este `pom.xml`, importe como projeto Maven e use o JDK 17 ou 21.
2. Na configuração de execução de `PizzariaApplication`, inclua a variável de ambiente `PIZZARIA_ADMIN_SENHA` com uma senha escolhida por você. Use de 8 a 72 caracteres ASCII visíveis e sem espaços. Essa variável é usada quando o banco cria a conta inicial `admin`. Nas próximas execuções, a conta e a senha vêm do banco.
3. Execute `PizzariaApplication`. Se o SOAP ou o Trabalho B estiver usando a porta 8080, encerre-o primeiro.
4. Abra o [Swagger](http://localhost:8080/swagger-ui.html), clique em **Authorize** e informe `admin` e a senha que você escolheu. A especificação está em [OpenAPI](http://localhost:8080/v3/api-docs).

Com Maven disponível no terminal, também é possível iniciar pelo PowerShell 7 na pasta do `pom.xml`.

```powershell
$env:PIZZARIA_ADMIN_SENHA = Read-Host "Escolha a senha do primeiro administrador" -MaskInput
mvn spring-boot:run
```

O servidor roda no próprio computador. O banco H2 cria `dados/pizzaria.mv.db` na pasta de execução e mantém os cadastros ao reiniciar. O banco novo recebe um cliente de exemplo e duas pizzas. O Maven obtém as dependências na primeira execução.

Se o Java no Windows apresentar `Unable to establish loopback connection`, crie uma pasta local temporária com caminho curto e configure `-Djdk.net.unixdomain.tmpdir=C:/caminho/da/pasta` em **VM options** no IntelliJ, apontando para a pasta criada.

## Roteiro para a apresentação

1. Autentique-se como `admin`. Execute `GET /clientes` e `GET /pizzas` para ver os IDs disponíveis.
2. Crie um pedido em `POST /pedidos` usando o ID do cliente e dois IDs de pizza. Este é um corpo de exemplo para o banco novo.

```json
{"clienteId": 1, "pizzaIds": [1, 2]}
```

3. Crie outro pedido com a mesma pizza de ID 1. Execute `GET /pedidos/busca/pizza?pizzaId=1`. A mesma pizza aparece em dois pedidos, e o primeiro pedido contém duas pizzas. Isso demonstra o N:N nos dois sentidos.
4. Em `POST /usuarios`, crie um usuário de perfil `LEITOR`. Escolha uma senha de teste que cumpra a regra de tamanho. Troque as credenciais no **Authorize**. Uma consulta funciona e uma tentativa de criar ou alterar deve retornar **403**. Uma chamada protegida sem credenciais retorna **401**.
5. Se quiser demonstrar uma regra de negócio, volte para `admin` e use `PATCH /pedidos/{id}/cancelar` com `{"motivo":"Cliente pediu o cancelamento"}`. O pedido continua registrado. Uma tentativa de alterar um pedido cancelado retorna **409**.

Se o navegador reutilizar credenciais numa requisição feita pelo Swagger, o teste sem autenticação pode ser feito no PowerShell com `curl.exe -i http://localhost:8080/clientes`.

## Rotas e requisitos

Cada recurso tem `GET /recurso`, `GET /recurso/{id}`, `POST /recurso`, `PUT /recurso/{id}` e `DELETE /recurso/{id}`. O Swagger exibe o corpo JSON de cada operação.

| Recurso | Consultas extras |
|---|---|
| `/clientes` | `/clientes/busca/nome?nome=jo` e `/clientes/busca/telefone?telefone=...` |
| `/pedidos` | `/pedidos/busca/status?status=CRIADO` e `/pedidos/busca/pizza?pizzaId=1` |
| `/pizzas` | `/pizzas/busca/nome?nome=cal` e `/pizzas/busca/preco?maximo=50` |
| `/usuarios` | `/usuarios/busca/login?login=adm` e `/usuarios/busca/perfil?perfil=LEITOR` |

Também existem `GET /clientes/{id}/pedidos` e `PATCH /pedidos/{id}/cancelar`.

As consultas retornam **200** e um resultado vazio aparece como `[]` nas listas. Cadastros retornam **201**. Exclusões retornam **204**. Os erros tratados usam JSON com `status`, `mensagem` e `timestamp`.

| Código | Exemplo |
|---|---|
| `400` | Campo inválido, preço menor ou igual a zero ou pedido sem pizzas |
| `401` | Chamada protegida sem autenticação válida |
| `403` | Usuário LEITOR tentando cadastrar, alterar, cancelar ou excluir |
| `404` | Cliente, pizza, pedido ou usuário referenciado não existe |
| `409` | Login duplicado, pedido cancelado ou tentativa de excluir pizza usada em pedido |

## Como explicar o código

- **MVC e DAO.** O controller recebe HTTP e retorna JSON. As entidades guardam o modelo. As interfaces em `repository` fazem o papel de DAO e o Spring Data JPA implementa os métodos de acesso ao banco.
- **N:N.** `Pedido.pizzas` tem `@ManyToMany`. `@JoinTable` configura `pedido_pizza`, com `pedido_id` e `pizza_id`. Cada linha liga um pedido a uma pizza. Por simplicidade, cada sabor aparece uma vez no mesmo pedido. A tabela de junção é gerenciada pelo pedido.
- **Total do pedido.** O servidor soma os preços do cardápio ao criar ou alterar o pedido. O total salvo só é recalculado quando se alteram as pizzas do pedido. `PUT /pedidos/{id}` recebe apenas `pizzaIds` e mantém o cliente do pedido.
- **Autenticação e autorização.** HTTP Basic envia as credenciais em cada chamada. Spring Security busca o usuário no H2, verifica o hash BCrypt e aplica o perfil. `ADMIN` tem acesso às operações de escrita e à gestão de usuários. `LEITOR` consulta clientes, pedidos e pizzas. O JSON de usuários contém apenas ID, login e perfil.
- **H2.** A URL `jdbc:h2:file:./dados/pizzaria` indica que o H2 está embutido e grava em arquivo. O Hibernate cria as tabelas a partir das entidades. A aplicação deste trabalho atende pelo endereço local.
