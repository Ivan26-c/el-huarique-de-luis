package com.huarique.app.config;

import com.huarique.app.service.PlatoApiService;
import com.huarique.app.service.ReservaApiService;
import com.huarique.app.repository.SedeRepository;
import com.huarique.app.seguridad.JwtService;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestBuilders.formLogin;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.authenticated;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.unauthenticated;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrlPattern;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
@TestPropertySource(properties = {
        "TRABAJADOR_PASSWORD=clave-trabajador",
        "ADMIN_PASSWORD=clave-admin"
})
class SecurityConfigTest {

    @Autowired
    private MockMvc mvc;

    @Autowired
    private UserDetailsService usuarios;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private PlatoApiService platoService;

    @Autowired
    private ReservaApiService reservaService;

    @Autowired
    private SedeRepository sedes;

    @Autowired
    private JwtService jwt;

    private MockHttpSession iniciarSesion(String usuario, String clave) throws Exception {
        MvcResult resultado = mvc.perform(formLogin("/login").user("usuario", usuario).password("clave", clave))
                .andExpect(redirectedUrl("/"))
                .andExpect(authenticated().withUsername(usuario))
                .andReturn();
        return (MockHttpSession) resultado.getRequest().getSession(false);
    }

    // Rutas públicas

    @Test
    void visitanteVeLaCartaSinPanel() throws Exception {
        mvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(view().name("index"))
                .andExpect(model().attribute("esTrabajador", false))
                .andExpect(model().attribute("esAdmin", false))
                .andExpect(model().attributeDoesNotExist("reservas", "clientesFrecuentes"));
    }

    @Test
    void archivosEstaticosYEstadoSonPublicos() throws Exception {
        mvc.perform(get("/style.css")).andExpect(status().isOk());
        mvc.perform(get("/main.js")).andExpect(status().isOk());
        mvc.perform(get("/img/ceviche-mixto.jpg")).andExpect(status().isOk());
        mvc.perform(get("/status")).andExpect(status().isOk()).andExpect(content().string("OK"));
    }

    @Test
    void visitantePuedeRegistrarUnaReserva() throws Exception {
        mvc.perform(post("/reservas/registrar").with(csrf())
                        .param("nombre", "Ana Ruiz")
                        .param("telefono", "987654321")
                        .param("sede.id", sedes.findAll().getFirst().getId().toString())
                        .param("fecha", LocalDate.now().plusDays(1).toString())
                        .param("hora", "13:00")
                        .param("personas", "2"))
                .andExpect(status().isFound())
                .andExpect(redirectedUrl("/#reservas"))
                .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash().attributeExists("reservaExitosa"));
    }

    @Test
    void elTokenCsrfSeCreaAntesDeResponder() throws Exception {
        // /status no tiene formularios: si la sesión existe es porque el token
        // se generó al inicio, antes de que la vista empiece a escribirse
        MvcResult resultado = mvc.perform(get("/status")).andReturn();

        assertThat(resultado.getRequest().getSession(false)).isNotNull();
    }

    @Test
    void reservaSinCsrfNoSeRegistra() throws Exception {
        int antes = reservaService.listar().size();

        mvc.perform(post("/reservas/registrar")
                        .param("nombre", "Sin Token")
                        .param("telefono", "987654321")
                        .param("personas", "2"))
                .andExpect(status().isForbidden());

        assertThat(reservaService.listar()).hasSize(antes);
    }

    // Login y logout

    @Test
    void loginCorrectoDelTrabajador() throws Exception {
        mvc.perform(formLogin("/login").user("usuario", "trabajador").password("clave", "clave-trabajador"))
                .andExpect(status().isFound())
                .andExpect(redirectedUrl("/"))
                .andExpect(authenticated().withUsername("trabajador").withRoles("TRABAJADOR"));
    }

    @Test
    void loginCorrectoDelAdministrador() throws Exception {
        mvc.perform(formLogin("/login").user("usuario", "admin").password("clave", "clave-admin"))
                .andExpect(redirectedUrl("/"))
                .andExpect(authenticated().withUsername("admin").withRoles("ADMIN"));
    }

    @Test
    void loginConClaveIncorrectaVuelveConError() throws Exception {
        mvc.perform(formLogin("/login").user("usuario", "trabajador").password("clave", "1234"))
                .andExpect(status().isFound())
                .andExpect(redirectedUrl("/?error"))
                .andExpect(unauthenticated());
    }

    @Test
    void loginSinCsrfSeRechaza() throws Exception {
        mvc.perform(post("/login")
                        .param("usuario", "trabajador")
                        .param("clave", "clave-trabajador"))
                .andExpect(status().isForbidden())
                .andExpect(unauthenticated());
    }

    @Test
    void rutaLoginAbreElModalOVuelveAlInicio() throws Exception {
        mvc.perform(get("/login")).andExpect(redirectedUrl("/?login"));

        MockHttpSession sesion = iniciarSesion("trabajador", "clave-trabajador");
        mvc.perform(get("/login").session(sesion)).andExpect(redirectedUrl("/"));
    }

    @Test
    void logoutPorPostCierraLaSesion() throws Exception {
        MockHttpSession sesion = iniciarSesion("trabajador", "clave-trabajador");

        mvc.perform(post("/logout").with(csrf()).session(sesion))
                .andExpect(status().isFound())
                .andExpect(redirectedUrl("/"))
                .andExpect(unauthenticated());

        mvc.perform(get("/").session(sesion))
                .andExpect(model().attribute("esTrabajador", false));
    }

    @Test
    void logoutPorGetNoCierraLaSesion() throws Exception {
        MockHttpSession sesion = iniciarSesion("trabajador", "clave-trabajador");

        mvc.perform(get("/logout").session(sesion)).andExpect(status().isNotFound());

        mvc.perform(get("/").session(sesion))
                .andExpect(model().attribute("esTrabajador", true));
    }

    // Indicadores para Thymeleaf

    @Test
    void trabajadorVeReservasPeroNoGestionaPlatos() throws Exception {
        MockHttpSession sesion = iniciarSesion("trabajador", "clave-trabajador");

        mvc.perform(get("/").session(sesion))
                .andExpect(status().isOk())
                .andExpect(model().attribute("esTrabajador", true))
                .andExpect(model().attribute("esAdmin", false))
                .andExpect(model().attributeExists("reservas", "clientesFrecuentes"));
    }

    @Test
    void administradorVeElPanelCompleto() throws Exception {
        MockHttpSession sesion = iniciarSesion("admin", "clave-admin");

        mvc.perform(get("/").session(sesion))
                .andExpect(status().isOk())
                .andExpect(model().attribute("esTrabajador", true))
                .andExpect(model().attribute("esAdmin", true))
                .andExpect(model().attributeExists("reservas", "clientesFrecuentes"));
    }

    // Comprobación del avance: /productos/nuevo con tres perfiles

    @Test
    void visitanteQueAbreProductosNuevoVaAlLogin() throws Exception {
        mvc.perform(get("/productos/nuevo"))
                .andExpect(status().isFound())
                .andExpect(redirectedUrl("/login"));
    }

    @Test
    void trabajadorRecibe403EnProductosNuevo() throws Exception {
        MockHttpSession sesion = iniciarSesion("trabajador", "clave-trabajador");

        mvc.perform(get("/productos/nuevo").session(sesion))
                .andExpect(status().isForbidden());
    }

    @Test
    void administradorVeElFormularioDeProductos() throws Exception {
        MockHttpSession sesion = iniciarSesion("admin", "clave-admin");

        mvc.perform(get("/productos/nuevo").session(sesion))
                .andExpect(status().isOk())
                .andExpect(view().name("producto-nuevo"));
    }

    @Test
    void despuesDelLoginVuelveAlFormularioPedido() throws Exception {
        MockHttpSession sesion = new MockHttpSession();
        mvc.perform(get("/productos/nuevo").session(sesion)).andExpect(redirectedUrl("/login"));

        mvc.perform(post("/login").with(csrf()).session(sesion)
                        .param("usuario", "admin")
                        .param("clave", "clave-admin"))
                .andExpect(redirectedUrlPattern("http://*/productos/nuevo"));
    }

    @Test
    void despuesDelLoginNoSeRepiteUnaEliminacion() throws Exception {
        MockHttpSession sesion = new MockHttpSession();
        mvc.perform(get("/productos/eliminar/2").session(sesion)).andExpect(redirectedUrl("/login"));

        mvc.perform(post("/login").with(csrf()).session(sesion)
                        .param("usuario", "admin")
                        .param("clave", "clave-admin"))
                .andExpect(redirectedUrl("/"));

        assertThat(platoService.buscarPorId(2L)).isPresent();
    }

    @Test
    void trabajadorNoPuedeEliminarPlatos() throws Exception {
        MockHttpSession sesion = iniciarSesion("trabajador", "clave-trabajador");

        mvc.perform(post("/productos/eliminar/3").with(csrf()).session(sesion))
                .andExpect(status().isForbidden());

        assertThat(platoService.buscarPorId(3L)).isPresent();
    }

    // Reservas del panel

    @Test
    void cambiarEstadoDeReservaSoloParaElPersonal() throws Exception {
        mvc.perform(get("/reservas/estado/2/Confirmada"))
                .andExpect(redirectedUrl("/login"));
        assertThat(reservaService.buscarPorId(2L).orElseThrow().getEstado()).isEqualTo("Pendiente");

        MockHttpSession sesion = iniciarSesion("trabajador", "clave-trabajador");
        mvc.perform(post("/reservas/estado/2/Confirmada").with(csrf()).session(sesion))
                .andExpect(status().isOk())
                .andExpect(content().string("Confirmada"));
    }

    // La API requiere Bearer aunque exista una sesión web

    @Test
    void apiSinSesionResponde401() throws Exception {
        mvc.perform(get("/api/reservas")).andExpect(status().isUnauthorized());
        mvc.perform(post("/api/categorias").with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nombre\":\"Postres\"}"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void trabajadorNoPuedeCrearCategoriasEnLaApi() throws Exception {
        MockHttpSession sesion = iniciarSesion("trabajador", "clave-trabajador");

        mvc.perform(get("/api/reservas").session(sesion)).andExpect(status().isUnauthorized());

        mvc.perform(post("/api/categorias").header("Authorization", "Bearer " + jwt.emitir("trabajador"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nombre\":\"Postres\"}"))
                .andExpect(status().isForbidden());
    }

    @Test
    void jwtAlteradoOVencidoRecibe401() throws Exception {
        String valido = jwt.emitir("trabajador");
        var clave = io.jsonwebtoken.security.Keys.hmacShaKeyFor(
                io.jsonwebtoken.io.Decoders.BASE64.decode("MjIyMjIyMjIyMjIyMjIyMjIyMjIyMjIyMjIyMjIyMjI="));
        String vencido = io.jsonwebtoken.Jwts.builder().issuer("el-huarique").subject("trabajador")
                .expiration(java.util.Date.from(java.time.Instant.now().minusSeconds(60))).signWith(clave).compact();
        for (String token : java.util.List.of(valido + "xyz", vencido)) {
            mvc.perform(get("/api/reservas").header("Authorization", "Bearer " + token))
                    .andExpect(status().isUnauthorized());
        }
    }

    @Test
    void cambiosPorGetNoSeEjecutan() throws Exception {
        var sesion = iniciarSesion("admin", "clave-admin");
        for (String ruta : java.util.List.of("/productos/eliminar/2", "/reservas/eliminar/2", "/reservas/estado/2/Cancelada")) {
            mvc.perform(get(ruta).session(sesion)).andExpect(status().isMethodNotAllowed());
        }
    }

    // Cuentas y claves

    @Test
    void lasClavesSeGuardanCifradasConBCrypt() {
        UserDetails trabajador = usuarios.loadUserByUsername("trabajador");
        UserDetails admin = usuarios.loadUserByUsername("admin");

        assertThat(passwordEncoder).isInstanceOf(BCryptPasswordEncoder.class);
        assertThat(trabajador.getPassword()).startsWith("$2").isNotEqualTo("clave-trabajador");
        assertThat(passwordEncoder.matches("clave-trabajador", trabajador.getPassword())).isTrue();
        assertThat(passwordEncoder.matches("clave-admin", admin.getPassword())).isTrue();
        assertThat(trabajador.getAuthorities()).extracting(GrantedAuthority::getAuthority)
                .containsExactly("ROLE_TRABAJADOR");
        assertThat(admin.getAuthorities()).extracting(GrantedAuthority::getAuthority)
                .containsExactly("ROLE_ADMIN");
    }

    @Test
    void sinVariableDeEntornoLaClaveSeRechaza() {
        assertThatThrownBy(() -> SecurityConfig.claveRequerida("", "ADMIN_PASSWORD"))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("ADMIN_PASSWORD");
        assertThatThrownBy(() -> SecurityConfig.claveRequerida(null, "TRABAJADOR_PASSWORD"))
                .isInstanceOf(IllegalStateException.class);
    }
}
