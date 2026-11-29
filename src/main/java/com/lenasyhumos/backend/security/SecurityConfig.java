package com.lenasyhumos.backend.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.http.HttpMethod;
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(
    		HttpSecurity http,
            JwtAuthenticationFilter jwtAuthenticationFilter)
            throws Exception {

        http
            .csrf(csrf -> csrf.disable())
            .cors(cors -> {})
            .sessionManagement(session ->
                session.sessionCreationPolicy(SessionCreationPolicy.STATELESS)
            )
            .authorizeHttpRequests(auth -> auth
            	    .requestMatchers("/api/auth/**", "/api/health").permitAll()

            	    .requestMatchers("/api/admin/**").hasRole("ADMIN")
            	    .requestMatchers("/api/cliente/**").hasRole("CLIENTE")

            	    // Consultar productos: acceso público
            	    .requestMatchers(HttpMethod.GET, "/api/productos", "/api/productos/**").permitAll()

            	    // Administrar productos: solo ADMIN
            	    .requestMatchers(HttpMethod.POST, "/api/productos", "/api/productos/**").hasRole("ADMIN")
            	    .requestMatchers(HttpMethod.PUT, "/api/productos", "/api/productos/**").hasRole("ADMIN")
            	    .requestMatchers(HttpMethod.PATCH, "/api/productos", "/api/productos/**").hasRole("ADMIN")
            	    
            	    .requestMatchers(HttpMethod.DELETE, "/api/productos", "/api/productos/**").hasRole("ADMIN")
            	    .requestMatchers(HttpMethod.POST, "/api/imagenes/**").hasRole("ADMIN")
            	 // PEDIDOS

            	 // Crear pedidos: clientes autenticados o invitados.
            	 .requestMatchers(HttpMethod.POST, "/api/pedidos").permitAll()

            	 // Consultar pedidos propios: solo CLIENTE.
            	 .requestMatchers(HttpMethod.GET, "/api/pedidos/mis-pedidos").hasRole("CLIENTE")

            	 // Consultar todos los pedidos: solo ADMIN.
            	 .requestMatchers(HttpMethod.GET, "/api/pedidos").hasRole("ADMIN")

            	 // Actualizar estado: solo ADMIN.
            	 .requestMatchers(HttpMethod.PUT, "/api/pedidos/*/estado").hasRole("ADMIN")
            	 
            	 
            	 // PAGOS
            	 // Registrar pagos: permitido para clientes y compras como invitado
            	 .requestMatchers(HttpMethod.POST, "/api/pagos").permitAll()

            	 // Consultar todos los pagos: solo ADMIN
            	 .requestMatchers(HttpMethod.GET, "/api/pagos").hasRole("ADMIN")

            	 // Consultar un pago: solo ADMIN
            	 .requestMatchers(HttpMethod.GET, "/api/pagos/*").hasRole("ADMIN")

            	 // Verificar pagos: solo ADMIN
            	 .requestMatchers(HttpMethod.POST, "/api/pagos/*/verificar").hasRole("ADMIN")

            	 .anyRequest().permitAll()
            	);

        	http.addFilterBefore(
        			jwtAuthenticationFilter,
        			UsernamePasswordAuthenticationFilter.class
        		);


        return http.build();
    }
}