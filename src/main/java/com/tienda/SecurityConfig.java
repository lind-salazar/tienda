/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.tienda;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {
    //Se establecen las rutas que se deben autorizar

    //Rutas que todos pueden acceder o utilizar    
    public static final String[] PUBLIC_URL = {
        "/", "/index", "/carrito/**", "/consultas/**", "/registro/**",
        "/fav/**", "/login", "/acceso_denegado", "/js/**", "/webjars/**"
    };

    //Rutas que un USUARIO puede acceder -autenticado-
    public static final String[] USUARIO_URLS = {
        "/facturar/carrito"
    };

    //Rutas que un VENDEDOR o ADMIN pueden acceder 
    public static final String[] VENDEDOR_OR_ADMIN_URL = {
        "/categoria/listado", "/producto/listado", "/usuario/listado"
    };

    //Rutas que un ADMIN puede acceder 
    public static final String[] ADMIN_URL = {
        "/categoria/**", "/producto/**", "/usuario/**"
    };

    //Define el proceso de autorización y parte de autenticación
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http.authorizeHttpRequests(request -> request
                .requestMatchers(PUBLIC_URL).permitAll()
                .requestMatchers(USUARIO_URLS).hasRole("USUARIO")
                .requestMatchers(VENDEDOR_OR_ADMIN_URL).hasAnyRole("VENDEDOR", "ADMIN")
                .requestMatchers(ADMIN_URL).hasRole("ADMIN")
                .anyRequest().authenticated()
        ).formLogin(form -> form
                .loginPage("/login")
                .loginProcessingUrl("/login")
                .defaultSuccessUrl("/", true)
                .failureUrl("/login?error=true")
                .permitAll()
        ).logout(logout -> logout
                .logoutUrl("/logout")
                .logoutSuccessUrl("/login?logout=true")
                .invalidateHttpSession(true)
                .deleteCookies("JSESSIONID")
                .permitAll()
        ).exceptionHandling(exception -> exception
                .accessDeniedPage("/acceso_denegado")
        ).sessionManagement(session -> session
                .maximumSessions(1)
                .maxSessionsPreventsLogin(false)
        );

        return http.build();
    }

    //Método para generar claves encriptadas
    @Bean
    public PasswordEncoder passwordEncoder(){
        return new BCryptPasswordEncoder();
    }
    
    //Método temporal para crear usuarios en memoria
    @Bean
    public UserDetailsService users(PasswordEncoder passwordEncoder){
        UserDetails usuario1 = User.builder()
                .username("juan")
                .password(passwordEncoder.encode("123"))
                .roles("ADMIN")
                .build();
        
        UserDetails usuario2 = User.builder()
                .username("rebeca")
                .password(passwordEncoder.encode("456"))
                    .roles("VENDEDOR")
                .build();
        
        UserDetails usuario3 = User.builder()
                .username("pedro")
                .password(passwordEncoder.encode("789"))
                    .roles("USUARIO")
                .build();
        
        return new InMemoryUserDetailsManager(usuario1, usuario2, usuario3);
    }    
}
