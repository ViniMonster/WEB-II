package com.pizzaria.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import java.math.BigDecimal;

@Entity
public class Pizza {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 120)
    private String nome;

    @Column(nullable = false, precision = 8, scale = 2)
    private BigDecimal preco;

    protected Pizza() {
    }

    public Pizza(String nome, BigDecimal preco) {
        atualizar(nome, preco);
    }

    public void atualizar(String nome, BigDecimal preco) {
        this.nome = nome.strip();
        this.preco = preco;
    }

    public Long getId() { return id; }
    public String getNome() { return nome; }
    public BigDecimal getPreco() { return preco; }
}
