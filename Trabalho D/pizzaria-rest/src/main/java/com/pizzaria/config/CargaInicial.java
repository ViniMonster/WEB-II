package com.pizzaria.config;

import com.pizzaria.model.Cliente;
import com.pizzaria.model.Perfil;
import com.pizzaria.model.Pizza;
import com.pizzaria.model.Usuario;
import com.pizzaria.dto.UsuarioRequest;
import com.pizzaria.repository.ClienteRepository;
import com.pizzaria.repository.PizzaRepository;
import com.pizzaria.repository.UsuarioRepository;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class CargaInicial {

    @Bean
    CommandLineRunner iniciarBanco(ClienteRepository clientes, PizzaRepository pizzas,
            UsuarioRepository usuarios, PasswordEncoder senhas, @Value("${pizzaria.admin.senha}") String senha) {
        return args -> {
            if (usuarios.existsByLogin(Usuario.ADMIN_INICIAL)) {
                return;
            }
            if (!senha.matches(UsuarioRequest.FORMATO_SENHA)) {
                throw new IllegalStateException("Se for definida, PIZZARIA_ADMIN_SENHA deve ter de 8 a 72 caracteres ASCII visíveis.");
            }

            Cliente exemplo = new Cliente();
            exemplo.setNome("João Silva");
            exemplo.setTelefone("(47) 99999-9999");
            exemplo.setEndereco("Rua A, 123 - Blumenau");
            if (clientes.count() == 0) {
                clientes.save(exemplo);
            }
            if (pizzas.count() == 0) {
                pizzas.saveAll(List.of(
                        new Pizza("Calabresa", new BigDecimal("45.00")),
                        new Pizza("Portuguesa", new BigDecimal("50.00"))));
            }
            usuarios.save(new Usuario(Usuario.ADMIN_INICIAL, senhas.encode(senha), Perfil.ADMIN));
        };
    }
}
