package com.pizzaria.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Version;
import java.math.BigDecimal;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

@Entity
public class Pedido {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Version
    private Long versao;

    @ManyToOne(optional = false)
    private Cliente cliente;

    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(name = "pedido_pizza",
            joinColumns = @JoinColumn(name = "pedido_id"),
            inverseJoinColumns = @JoinColumn(name = "pizza_id"))
    @OrderBy("id ASC")
    private Set<Pizza> pizzas = new LinkedHashSet<>();

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal valorTotal;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private StatusPedido status = StatusPedido.CRIADO;

    private String motivoCancelamento;

    protected Pedido() {
    }

    public Pedido(Cliente cliente, List<Pizza> pizzas) {
        this.cliente = cliente;
        atualizarPizzas(pizzas);
    }

    public void atualizarPizzas(List<Pizza> pizzas) {
        this.pizzas.clear();
        this.pizzas.addAll(pizzas);
        valorTotal = pizzas.stream()
                .map(Pizza::getPreco)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public void cancelar(String motivo) {
        status = StatusPedido.CANCELADO;
        motivoCancelamento = motivo.strip();
    }

    public Long getId() { return id; }
    public Cliente getCliente() { return cliente; }
    public Set<Pizza> getPizzas() { return pizzas; }
    public BigDecimal getValorTotal() { return valorTotal; }
    public StatusPedido getStatus() { return status; }
    public String getMotivoCancelamento() { return motivoCancelamento; }
}
