package com.pizzaria.controller;

import com.pizzaria.dto.UsuarioRequest;
import com.pizzaria.dto.UsuarioResposta;
import com.pizzaria.exception.RecursoNaoEncontradoException;
import com.pizzaria.exception.RegraDeNegocioException;
import com.pizzaria.model.Perfil;
import com.pizzaria.model.Usuario;
import com.pizzaria.repository.UsuarioRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/usuarios")
@Tag(name = "Usuários", description = "Operações disponíveis para administradores.")
public class UsuarioController {

    private final UsuarioRepository usuarios;
    private final PasswordEncoder senhas;

    public UsuarioController(UsuarioRepository usuarios, PasswordEncoder senhas) {
        this.usuarios = usuarios;
        this.senhas = senhas;
    }

    @GetMapping
    @Operation(summary = "Listar usuários")
    public List<UsuarioResposta> listar() {
        return usuarios.findAll().stream().map(UsuarioResposta::de).toList();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Buscar usuário por ID")
    public UsuarioResposta buscar(@PathVariable Long id) {
        return UsuarioResposta.de(buscarUsuario(id));
    }

    @GetMapping("/busca/login")
    @Operation(summary = "Buscar usuários por parte do login")
    public List<UsuarioResposta> buscarPorLogin(@RequestParam @NotBlank String login) {
        return usuarios.findByLoginContainingIgnoreCase(login.strip()).stream()
                .map(UsuarioResposta::de).toList();
    }

    @GetMapping("/busca/perfil")
    @Operation(summary = "Buscar usuários por perfil")
    public List<UsuarioResposta> buscarPorPerfil(@RequestParam Perfil perfil) {
        return usuarios.findByPerfil(perfil).stream().map(UsuarioResposta::de).toList();
    }

    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Cadastrar usuário com perfil ADMIN ou LEITOR")
    public UsuarioResposta criar(@Valid @RequestBody UsuarioRequest dados) {
        verificarLoginDisponivel(dados.login());
        Usuario usuario = new Usuario(dados.login(), senhas.encode(dados.senha()), dados.perfil());
        return UsuarioResposta.de(usuarios.save(usuario));
    }

    @PutMapping(value = "/{id}", consumes = MediaType.APPLICATION_JSON_VALUE)
    @Operation(summary = "Alterar login, senha e perfil de um usuário")
    public UsuarioResposta atualizar(@PathVariable Long id, @Valid @RequestBody UsuarioRequest dados) {
        Usuario usuario = buscarUsuario(id);
        if (Usuario.ADMIN_INICIAL.equals(usuario.getLogin())
                && (!Usuario.ADMIN_INICIAL.equals(dados.login()) || dados.perfil() != Perfil.ADMIN)) {
            throw new RegraDeNegocioException("O login e o perfil do administrador inicial são fixos.");
        }
        if (!usuario.getLogin().equals(dados.login())) {
            verificarLoginDisponivel(dados.login());
        }
        usuario.atualizar(dados.login(), senhas.encode(dados.senha()), dados.perfil());
        return UsuarioResposta.de(usuarios.save(usuario));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Excluir usuário")
    public void excluir(@PathVariable Long id) {
        Usuario usuario = buscarUsuario(id);
        if (Usuario.ADMIN_INICIAL.equals(usuario.getLogin())) {
            throw new RegraDeNegocioException("O administrador inicial é necessário para gerenciar o sistema.");
        }
        usuarios.delete(usuario);
    }

    private Usuario buscarUsuario(Long id) {
        return usuarios.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Usuário " + id + " não encontrado."));
    }

    private void verificarLoginDisponivel(String login) {
        if (usuarios.existsByLogin(login)) {
            throw new RegraDeNegocioException("Este login já está em uso.");
        }
    }
}
