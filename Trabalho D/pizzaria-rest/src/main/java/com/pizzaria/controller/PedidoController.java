package com.pizzaria.controller;

import com.pizzaria.dto.CancelamentoRequest;
import com.pizzaria.dto.PedidoAlteracaoRequest;
import com.pizzaria.dto.PedidoRequest;
import com.pizzaria.exception.RecursoNaoEncontradoException;
import com.pizzaria.exception.RegraDeNegocioException;
import com.pizzaria.model.Cliente;
import com.pizzaria.model.Pedido;
import com.pizzaria.model.Pizza;
import com.pizzaria.model.StatusPedido;
import com.pizzaria.repository.ClienteRepository;
import com.pizzaria.repository.PedidoRepository;
import com.pizzaria.repository.PizzaRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import java.util.List;
import java.util.Set;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/pedidos")
@Tag(name = "Pedidos")
public class PedidoController {

    private final PedidoRepository pedidos;
    private final ClienteRepository clientes;
    private final PizzaRepository pizzas;

    public PedidoController(PedidoRepository pedidos, ClienteRepository clientes, PizzaRepository pizzas) {
        this.pedidos = pedidos;
        this.clientes = clientes;
        this.pizzas = pizzas;
    }

    @GetMapping
    @Operation(summary = "Listar todos os pedidos")
    public List<Pedido> listar() {
        return pedidos.findAll();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Buscar pedido por ID")
    public Pedido buscar(@PathVariable Long id) {
        return pedidos.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Pedido " + id + " não encontrado."));
    }

    @GetMapping("/busca/status")
    @Operation(summary = "Buscar pedidos pelo status")
    public List<Pedido> buscarPorStatus(@RequestParam StatusPedido status) {
        return pedidos.findByStatus(status);
    }

    @GetMapping("/busca/pizza")
    @Operation(summary = "Buscar pedidos que contêm uma pizza do cardápio")
    public List<Pedido> buscarPorPizza(@RequestParam @Positive Long pizzaId) {
        return pedidos.findDistinctByPizzas_Id(pizzaId);
    }

    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Criar pedido para um cliente existente")
    public Pedido criar(@Valid @RequestBody PedidoRequest dados) {
        Cliente cliente = clientes.findById(dados.clienteId())
                .orElseThrow(() -> new RecursoNaoEncontradoException("Cliente " + dados.clienteId() + " não encontrado."));
        return pedidos.save(new Pedido(cliente, buscarPizzas(dados.pizzaIds())));
    }

    @PutMapping(value = "/{id}", consumes = MediaType.APPLICATION_JSON_VALUE)
    @Operation(summary = "Alterar as pizzas de um pedido")
    public Pedido atualizar(@PathVariable Long id, @Valid @RequestBody PedidoAlteracaoRequest dados) {
        Pedido pedido = buscar(id);
        if (pedido.getStatus() == StatusPedido.CANCELADO) {
            throw new RegraDeNegocioException("Pedido cancelado não pode ser alterado.");
        }
        pedido.atualizarPizzas(buscarPizzas(dados.pizzaIds()));
        return pedidos.save(pedido);
    }

    @PatchMapping(value = "/{id}/cancelar", consumes = MediaType.APPLICATION_JSON_VALUE)
    @Operation(summary = "Cancelar pedido e registrar o motivo")
    public Pedido cancelar(@PathVariable Long id, @Valid @RequestBody CancelamentoRequest dados) {
        Pedido pedido = buscar(id);
        if (pedido.getStatus() == StatusPedido.CANCELADO) {
            throw new RegraDeNegocioException("Pedido já cancelado.");
        }
        pedido.cancelar(dados.motivo());
        return pedidos.save(pedido);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Excluir pedido")
    public void excluir(@PathVariable Long id) {
        pedidos.delete(buscar(id));
    }

    private List<Pizza> buscarPizzas(Set<Long> ids) {
        List<Pizza> encontradas = pizzas.findAllById(ids);
        if (encontradas.size() != ids.size()) {
            throw new RecursoNaoEncontradoException("Pelo menos uma pizza informada não existe no cardápio.");
        }
        return encontradas;
    }
}
