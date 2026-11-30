package com.pizzaria.repository;

import com.pizzaria.model.Pedido;
import com.pizzaria.model.StatusPedido;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PedidoRepository extends JpaRepository<Pedido, Long> {

    List<Pedido> findByClienteId(Long clienteId);
    List<Pedido> findByStatus(StatusPedido status);
    List<Pedido> findDistinctByPizzas_Id(Long pizzaId);
    boolean existsByClienteId(Long clienteId);
    boolean existsByPizzas_Id(Long pizzaId);
}
