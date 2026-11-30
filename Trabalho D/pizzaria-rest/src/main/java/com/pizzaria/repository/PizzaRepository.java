package com.pizzaria.repository;

import com.pizzaria.model.Pizza;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PizzaRepository extends JpaRepository<Pizza, Long> {

    List<Pizza> findByNomeContainingIgnoreCase(String nome);
    List<Pizza> findByPrecoLessThanEqual(BigDecimal preco);
}
