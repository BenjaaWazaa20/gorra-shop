
package com.gorrashop.gorra_shop;

import java.util.UUID;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.test.context.support.WithMockUser;

import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import com.gorrashop.gorra_shop.model.User;
import com.gorrashop.gorra_shop.model.UserRole;
import com.gorrashop.gorra_shop.repository.UserRepository;

import static org.junit.jupiter.api.Assertions.*;

import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.*;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
class AuthIntegrationTests {

    @Autowired
    private WebApplicationContext context;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    private MockMvc mockMvc;

    private String email;

    private static final String PASSWORD =
            "PruebaAutomatica2026!";

    @BeforeEach
    void setUp() {

        mockMvc = MockMvcBuilders
                .webAppContextSetup(context)
                .apply(springSecurity())
                .build();

        email = "test-" + UUID.randomUUID()
                + "@example.com";
    }

    @AfterEach
    void cleanUp() {

        userRepository.findByEmail(email)
                .ifPresent(userRepository::delete);
    }

    private MockHttpServletRequestBuilder registration(
            String password,
            String confirmation
    ) {

        return post("/register")
                .with(csrf())
                .param("name", "Cliente Automatico")
                .param("email", email)
                .param("phone", "4151234567")
                .param("address", "Calle de Prueba 123")
                .param("password", password)
                .param("confirmPassword", confirmation);
    }

    private User registerTestUser() throws Exception {

        mockMvc.perform(
                    registration(PASSWORD, PASSWORD)
                )
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"));

        return userRepository.findByEmail(email)
                .orElseThrow();
    }

    // 1. REGISTRO CORRECTO

    @Test
    void shouldRegisterUser() throws Exception {

        User user = registerTestUser();

        assertNotNull(user.getId());
        assertEquals(email, user.getEmail());
        assertEquals("Cliente Automatico", user.getName());
        assertEquals(UserRole.USER, user.getRole());
        assertTrue(Boolean.TRUE.equals(user.getEnabled()));
    }

    // 2. CONTRASENA PROTEGIDA

    @Test
    void shouldStoreEncodedPassword() throws Exception {

        User user = registerTestUser();

        assertNotNull(user.getPasswordHash());

        assertNotEquals(
                PASSWORD,
                user.getPasswordHash()
        );

        assertTrue(
                passwordEncoder.matches(
                    PASSWORD,
                    user.getPasswordHash()
                )
        );
    }

    // 3. CORREO DUPLICADO

    @Test
    void shouldRejectDuplicateEmail() throws Exception {

        User original = registerTestUser();

        mockMvc.perform(
                    registration(PASSWORD, PASSWORD)
                )
                .andExpect(status().isOk())
                .andExpect(view().name("register"))
                .andExpect(model().attributeHasFieldErrors(
                    "registerDto", "email"
                ));

        User current = userRepository.findByEmail(email)
                .orElseThrow();

        assertEquals(original.getId(), current.getId());
        assertEquals(
                original.getPasswordHash(),
                current.getPasswordHash()
        );
    }

    // 4. CONTRASENAS DIFERENTES

    @Test
    void shouldRejectDifferentPasswords() throws Exception {

        mockMvc.perform(
                    registration(
                        PASSWORD,
                        "OtraContrasena2026!"
                    )
                )
                .andExpect(status().isOk())
                .andExpect(view().name("register"))
                .andExpect(model().hasErrors());

        assertFalse(userRepository.existsByEmail(email));
    }

    // 5. CONTRASENA DEMASIADO CORTA

    @Test
    void shouldRejectShortPassword() throws Exception {

        mockMvc.perform(
                    registration("12345", "12345")
                )
                .andExpect(status().isOk())
                .andExpect(model().attributeHasFieldErrors(
                    "registerDto", "password"
                ));

        assertFalse(userRepository.existsByEmail(email));
    }

    // 6. LOGIN CORRECTO

    @Test
    void shouldAuthenticateValidUser() throws Exception {

        registerTestUser();

        mockMvc.perform(
                    post("/login")
                        .with(csrf())
                        .param("email", email)
                        .param("password", PASSWORD)
                )
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/"))
                .andExpect(
                    authenticated()
                        .withUsername(email)
                        .withRoles("USER")
                );
    }

    // 7. CONTRASENA INCORRECTA

    @Test
    void shouldRejectInvalidPassword() throws Exception {

        registerTestUser();

        mockMvc.perform(
                    post("/login")
                        .with(csrf())
                        .param("email", email)
                        .param("password", "Incorrecta2026!")
                )
                .andExpect(redirectedUrl("/login?error"))
                .andExpect(unauthenticated());
    }

    // 8. USUARIO DESHABILITADO

    @Test
    void shouldRejectDisabledUser() throws Exception {

        User user = registerTestUser();

        user.setEnabled(false);

        userRepository.save(user);

        mockMvc.perform(
                    post("/login")
                        .with(csrf())
                        .param("email", email)
                        .param("password", PASSWORD)
                )
                .andExpect(redirectedUrl("/login?error"))
                .andExpect(unauthenticated());
    }

    // 9. IMPEDIR REGISTRO COMO ADMINISTRADOR

    @Test
    void shouldNotAllowAdminSelfRegistration()
            throws Exception {

        mockMvc.perform(
                    registration(PASSWORD, PASSWORD)
                        .param("role", "ADMIN")
                )
                .andExpect(redirectedUrl("/login"));

        User user = userRepository.findByEmail(email)
                .orElseThrow();

        assertEquals(UserRole.USER, user.getRole());
    }

    // 10. NO EXPONER EL HASH EN LA API

    @Test
    @WithMockUser(roles = "ADMIN")
    void shouldNotExposePasswordHash() throws Exception {

        User user = new User();

        user.setName("Cliente Automatico");
        user.setEmail(email);
        user.setPhone("4151234567");
        user.setAddress("Calle de Prueba 123");
        user.setCreatedAt(java.time.Instant.now());
        user.setRole(UserRole.USER);
        user.setEnabled(true);
        user.setPasswordHash(
                passwordEncoder.encode(PASSWORD)
        );

        user = userRepository.save(user);

        String response = mockMvc.perform(
                    get("/api/users/"
                        + user.getId().toHexString())
                )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value(email))
                .andExpect(jsonPath("$.passwordHash")
                    .doesNotHaveJsonPath())
                .andReturn()
                .getResponse()
                .getContentAsString();

        assertFalse(
                response.contains(user.getPasswordHash())
        );

        assertFalse(response.contains(PASSWORD));
    }
}
