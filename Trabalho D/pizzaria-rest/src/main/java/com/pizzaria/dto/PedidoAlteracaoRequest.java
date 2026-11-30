package com.pizzaria.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import java.util.Set;

public record PedidoAlteracaoRequest(
        @NotEmpty(message = "Informe pelo menos uma pizza.")
        @Size(max = 30, message = "O pedido aceita até 30 pizzas diferentes.")
        @Schema(example = "[1, 2]", description = "Substitui as pizzas do pedido e recalcula o total.")
        Set<@NotNull @Positive Long> pizzaIds) {
}
