package com.pizzaria.dto;

import com.pizzaria.model.Perfil;
import com.pizzaria.model.Usuario;

public record UsuarioResposta(Long id, String login, Perfil perfil) {

    public static UsuarioResposta de(Usuario usuario) {
        return new UsuarioResposta(usuario.getId(), usuario.getLogin(), usuario.getPerfil());
    }
}
