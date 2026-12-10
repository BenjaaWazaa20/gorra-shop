
package com.gorrashop.gorra_shop;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import org.springframework.security.test.context.support.WithMockUser;

import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import org.springframework.web.context.WebApplicationContext;

import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.unauthenticated;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
class SecurityIntegrationTests {

    @Autowired
    private WebApplicationContext context;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {

        mockMvc = MockMvcBuilders
                .webAppContextSetup(context)
                .apply(springSecurity())
                .build();
    }

    // RUTAS PUBLICAS

    @Test
    void homeShouldBePublic() throws Exception {

        mockMvc.perform(get("/"))
                .andExpect(status().isOk());
    }

    @Test
    void catalogShouldBePublic() throws Exception {

        mockMvc.perform(get("/catalog"))
                .andExpect(status().isOk());
    }

    @Test
    void cartShouldBePublic() throws Exception {

        mockMvc.perform(get("/cart"))
                .andExpect(status().isOk());
    }

    @Test
    void loginShouldBePublic() throws Exception {

        mockMvc.perform(get("/login"))
                .andExpect(status().isOk());
    }

    @Test
    void registerShouldBePublic() throws Exception {

        mockMvc.perform(get("/register"))
                .andExpect(status().isOk());
    }

    // RUTAS PROTEGIDAS

    @Test
    void accountShouldRequireAuthentication()
            throws Exception {

        mockMvc.perform(get("/account"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"));
    }

    @Test
    void adminShouldRequireAuthentication()
            throws Exception {

        mockMvc.perform(get("/admin"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"));
    }

    @Test
    void apiShouldRequireAuthentication()
            throws Exception {

        mockMvc.perform(get("/api/caps"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"));
    }

    // PERMISOS DEL CLIENTE

    @Test
    @WithMockUser(roles = "USER")
    void customerShouldNotAccessAdmin()
            throws Exception {

        mockMvc.perform(get("/admin"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "USER")
    void customerShouldNotAccessUsersApi()
            throws Exception {

        mockMvc.perform(get("/api/users"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "USER")
    void customerShouldNotAccessCapsApi()
            throws Exception {

        mockMvc.perform(get("/api/caps"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "USER")
    void customerShouldNotAccessOrdersApi()
            throws Exception {

        mockMvc.perform(get("/api/orders"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "USER")
    void customerShouldNotAccessReports()
            throws Exception {

        mockMvc.perform(
                    get("/api/reports/sales-summary")
                )
                .andExpect(status().isForbidden());
    }

    // PERMISOS DEL ADMINISTRADOR

    @Test
    @WithMockUser(roles = "ADMIN")
    void adminShouldAccessUsersApi()
            throws Exception {

        mockMvc.perform(get("/api/users"))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void adminShouldAccessCapsApi()
            throws Exception {

        mockMvc.perform(get("/api/caps"))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void adminShouldAccessReports()
            throws Exception {

        mockMvc.perform(
                    get("/api/reports/sales-summary")
                )
                .andExpect(status().isOk());
    }

    // PROTECCION CSRF

    @Test
    void registerWithoutCsrfShouldBeRejected()
            throws Exception {

        mockMvc.perform(post("/register"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "USER")
    void logoutWithoutCsrfShouldBeRejected()
            throws Exception {

        mockMvc.perform(post("/logout"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "USER")
    void cartModificationWithoutCsrfShouldBeRejected()
            throws Exception {

        mockMvc.perform(post("/cart/clear"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "USER")
    void logoutWithCsrfShouldSucceed()
            throws Exception {

        mockMvc.perform(
                    post("/logout").with(csrf())
                )
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login?logout"))
                .andExpect(unauthenticated());
    }
}
