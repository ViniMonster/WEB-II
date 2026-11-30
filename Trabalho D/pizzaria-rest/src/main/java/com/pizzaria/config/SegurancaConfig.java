package com.pizzaria.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.pizzaria.dto.ErroResposta;
import com.pizzaria.repository.UsuarioRepository;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.time.LocalDateTime;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SegurancaConfig {

    @Bean
    PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    UserDetailsService userDetailsService(UsuarioRepository usuarios) {
        return login -> usuarios.findByLogin(login)
                .map(usuario -> User.withUsername(usuario.getLogin())
                        .password(usuario.getSenhaHash())
                        .roles(usuario.getPerfil().name())
                        .build())
                .orElseThrow(() -> new UsernameNotFoundException("Usuário não encontrado."));
    }

    @Bean
    SecurityFilterChain securityFilterChain(HttpSecurity http, ObjectMapper json) throws Exception {
        AuthenticationEntryPoint naoAutenticado = (req, resp, ex) -> {
            resp.setHeader(HttpHeaders.WWW_AUTHENTICATE, "Basic realm=\"pizzaria\"");
            escreverErro(resp, json, 401, "Informe um login e uma senha válidos.");
        };

        return http
                .csrf(AbstractHttpConfigurer::disable)
                .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .httpBasic(basic -> basic.authenticationEntryPoint(naoAutenticado))
                .exceptionHandling(erros -> erros.authenticationEntryPoint(naoAutenticado)
                        .accessDeniedHandler((req, resp, ex) ->
                                escreverErro(resp, json, 403, "Seu perfil não permite esta operação.")))
                .authorizeHttpRequests(rotas -> rotas
                        .requestMatchers("/swagger-ui.html", "/swagger-ui/**", "/v3/api-docs", "/v3/api-docs/**").permitAll()
                        .requestMatchers("/usuarios", "/usuarios/**").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.POST).hasRole("ADMIN")
                        .requestMatchers(HttpMethod.PUT).hasRole("ADMIN")
                        .requestMatchers(HttpMethod.PATCH).hasRole("ADMIN")
                        .requestMatchers(HttpMethod.DELETE).hasRole("ADMIN")
                        .anyRequest().authenticated())
                .build();
    }

    private void escreverErro(HttpServletResponse resposta, ObjectMapper json, int status, String mensagem)
            throws IOException {
        resposta.setStatus(status);
        resposta.setContentType(MediaType.APPLICATION_JSON_VALUE);
        json.writeValue(resposta.getOutputStream(), new ErroResposta(status, mensagem, LocalDateTime.now()));
    }
}
