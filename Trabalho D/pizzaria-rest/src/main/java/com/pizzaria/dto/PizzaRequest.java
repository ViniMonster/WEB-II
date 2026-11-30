package com.pizzaria.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;

public record PizzaRequest(
        @NotBlank(message = "Informe o nome da pizza.")
        @Size(max = 120, message = "O nome da pizza deve ter até 120 caracteres.")
        String nome,

        @NotNull(message = "Informe o preço da pizza.")
        @DecimalMin(value = "0.01", message = "O preço deve ser maior que zero.")
        @Digits(integer = 6, fraction = 2, message = "Use até seis dígitos inteiros e duas casas decimais.")
        BigDecimal preco) {
}
