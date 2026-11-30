package com.pizzaria.controller;

import com.pizzaria.dto.PizzaRequest;
import com.pizzaria.exception.RecursoNaoEncontradoException;
import com.pizzaria.exception.RegraDeNegocioException;
import com.pizzaria.model.Pizza;
import com.pizzaria.repository.PedidoRepository;
import com.pizzaria.repository.PizzaRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/pizzas")
@Tag(name = "Pizzas")
public class PizzaController {

    private final PizzaRepository pizzas;
    private final PedidoRepository pedidos;

    public PizzaController(PizzaRepository pizzas, PedidoRepository pedidos) {
        this.pizzas = pizzas;
        this.pedidos = pedidos;
    }

    @GetMapping
    @Operation(summary = "Listar todas as pizzas")
    public List<Pizza> listar() {
        return pizzas.findAll();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Buscar pizza por ID")
    public Pizza buscar(@PathVariable Long id) {
        return pizzas.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Pizza " + id + " não encontrada."));
    }

    @GetMapping("/busca/nome")
    @Operation(summary = "Buscar pizzas por parte do nome")
    public List<Pizza> buscarPorNome(@RequestParam @NotBlank String nome) {
        return pizzas.findByNomeContainingIgnoreCase(nome.strip());
    }

    @GetMapping("/busca/preco")
    @Operation(summary = "Listar pizzas até um preço máximo")
    public List<Pizza> buscarPorPreco(@RequestParam @DecimalMin("0.01") BigDecimal maximo) {
        return pizzas.findByPrecoLessThanEqual(maximo);
    }

    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Cadastrar pizza no cardápio")
    public Pizza criar(@Valid @RequestBody PizzaRequest dados) {
        return pizzas.save(new Pizza(dados.nome(), dados.preco()));
    }

    @PutMapping(value = "/{id}", consumes = MediaType.APPLICATION_JSON_VALUE)
    @Operation(summary = "Alterar nome e preço da pizza")
    public Pizza atualizar(@PathVariable Long id, @Valid @RequestBody PizzaRequest dados) {
        Pizza pizza = buscar(id);
        pizza.atualizar(dados.nome(), dados.preco());
        return pizzas.save(pizza);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Excluir pizza que não está em nenhum pedido")
    public void excluir(@PathVariable Long id) {
        Pizza pizza = buscar(id);
        if (pedidos.existsByPizzas_Id(id)) {
            throw new RegraDeNegocioException("A pizza está em um pedido e não pode ser excluída.");
        }
        pizzas.delete(pizza);
    }
}
