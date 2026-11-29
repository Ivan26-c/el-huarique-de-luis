package com.huarique.app.config;

import com.huarique.app.seguridad.FiltroJwt;
import com.huarique.app.seguridad.JwtService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.annotation.Order;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;
import org.springframework.security.web.authentication.LoginUrlAuthenticationEntryPoint;
import org.springframework.security.web.csrf.XorCsrfTokenRequestAttributeHandler;
import org.springframework.security.web.savedrequest.HttpSessionRequestCache;
import org.springframework.security.web.util.matcher.OrRequestMatcher;
import org.springframework.util.StringUtils;

import static org.springframework.security.web.servlet.util.matcher.PathPatternRequestMatcher.pathPattern;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    private static final String TRABAJADOR = "TRABAJADOR";
    private static final String ADMIN = "ADMIN";

    @Bean
    public AuthenticationManager autenticacion(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }

    @Bean
    @Order(1)
    public SecurityFilterChain api(HttpSecurity http, JwtService jwt, UserDetailsService usuarios) throws Exception {
        return http.securityMatcher("/api/**")
                .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .csrf(csrf -> csrf.disable())
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(HttpMethod.POST, "/api/auth/token").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/**").hasAnyRole(TRABAJADOR, ADMIN)
                        .requestMatchers("/api/reservas", "/api/reservas/**").hasAnyRole(TRABAJADOR, ADMIN)
                        .anyRequest().hasRole(ADMIN))
                .exceptionHandling(ex -> ex.authenticationEntryPoint(new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED)))
                .addFilterBefore(new FiltroJwt(jwt, usuarios), UsernamePasswordAuthenticationFilter.class)
                .build();
    }

    @Bean
    public SecurityFilterChain webSecurityFilterChain(HttpSecurity http) throws Exception {
        http
                .authorizeHttpRequests(auth -> auth
                        // Público: carta, reserva de mesa, login y archivos estáticos
                        .requestMatchers("/style.css", "/main.js", "/img/**", "/favicon.ico").permitAll()
                        .requestMatchers("/error", "/status").permitAll()
                        .requestMatchers(HttpMethod.GET, "/", "/login", "/login-invitado").permitAll()
                        .requestMatchers(HttpMethod.POST, "/reservas/registrar").permitAll()
                        // Crear, editar y eliminar platos: solo administrador
                        .requestMatchers("/productos/**").hasRole(ADMIN)
                        // Atender, cancelar o eliminar reservas: trabajador y administrador
                        .requestMatchers("/reservas/**").hasAnyRole(TRABAJADOR, ADMIN)
                        .anyRequest().authenticated())
                .formLogin(form -> form
                        .loginPage("/login")
                        .usernameParameter("usuario")
                        .passwordParameter("clave")
                        .defaultSuccessUrl("/")
                        .failureUrl("/?error")
                        .permitAll())
                .logout(logout -> logout
                        .logoutRequestMatcher(pathPattern(HttpMethod.POST, "/logout"))
                        .logoutSuccessUrl("/")
                        .deleteCookies("JSESSIONID"))
                .csrf(csrf -> csrf.csrfTokenRequestHandler(tokenCsrfAlInicio()))
                .requestCache(cache -> cache.requestCache(paginasParaVolver()))
                .exceptionHandling(ex -> ex.authenticationEntryPoint(new LoginUrlAuthenticationEntryPoint("/login")));

        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    // Cuentas de demostración. Las claves llegan desde variables de entorno
    // y se guardan en memoria ya cifradas con BCrypt.
    @Bean
    public UserDetailsService usuarios(PasswordEncoder passwordEncoder,
                                       @Value("${app.seguridad.clave-trabajador}") String claveTrabajador,
                                       @Value("${app.seguridad.clave-admin}") String claveAdmin) {
        return new InMemoryUserDetailsManager(
                User.withUsername("trabajador")
                        .password(passwordEncoder.encode(claveRequerida(claveTrabajador, "TRABAJADOR_PASSWORD")))
                        .roles(TRABAJADOR)
                        .build(),
                User.withUsername("admin")
                        .password(passwordEncoder.encode(claveRequerida(claveAdmin, "ADMIN_PASSWORD")))
                        .roles(ADMIN)
                        .build());
    }

    static String claveRequerida(String clave, String variable) {
        if (!StringUtils.hasText(clave)) {
            throw new IllegalStateException("Defina la variable de entorno " + variable + " antes de iniciar la aplicación");
        }
        return clave;
    }

    // index.html es grande y Tomcat empieza a enviarlo antes de que Thymeleaf
    // llegue a los formularios. Si el token CSRF se creara recién ahí ya no se
    // podría abrir la sesión, así que se genera al inicio de cada petición.
    private XorCsrfTokenRequestAttributeHandler tokenCsrfAlInicio() {
        XorCsrfTokenRequestAttributeHandler handler = new XorCsrfTokenRequestAttributeHandler();
        handler.setCsrfRequestAttributeName(null);
        return handler;
    }

    // Después del login solo se vuelve a los formularios de platos.
    // Las rutas que cambian datos (eliminar, cambiar estado) no se repiten.
    private HttpSessionRequestCache paginasParaVolver() {
        HttpSessionRequestCache cache = new HttpSessionRequestCache();
        cache.setRequestMatcher(new OrRequestMatcher(
                pathPattern(HttpMethod.GET, "/productos/nuevo"),
                pathPattern(HttpMethod.GET, "/productos/editar/**")));
        cache.setMatchingRequestParameterName(null);
        return cache;
    }

}
