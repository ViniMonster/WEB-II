package com.pizzaria.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Schema(description = "Dados para cancelar um pedido")
public record CancelamentoRequest(
        @NotBlank(message = "O motivo do cancelamento é obrigatório.")
        @Size(max = 255, message = "O motivo deve ter até 255 caracteres.")
        @Schema(description = "Motivo do cancelamento ou da reclamação", example = "Pizza veio errada")
        String motivo) {
}
