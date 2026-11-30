package com.pizzaria.dto;

import com.pizzaria.model.Perfil;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

public record UsuarioRequest(
        @NotNull(message = "Informe o login.")
        @Pattern(regexp = "[a-z0-9._-]{3,30}", message = "Use de 3 a 30 caracteres minúsculos, números ou . _ - no login.")
        String login,

        @NotNull(message = "Informe a senha.")
        @Pattern(regexp = UsuarioRequest.FORMATO_SENHA, message = "Use de 8 a 72 caracteres ASCII visíveis na senha.")
        @Schema(accessMode = Schema.AccessMode.WRITE_ONLY)
        String senha,

        @NotNull(message = "Informe o perfil.")
        Perfil perfil) {

    public static final String FORMATO_SENHA = "[!-~]{8,72}";
}
