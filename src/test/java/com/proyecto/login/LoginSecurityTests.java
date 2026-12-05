package com.proyecto.login;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestBuilders.formLogin;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestBuilders.logout;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.authenticated;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.unauthenticated;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class LoginSecurityTests {

    @Autowired
    private MockMvc mvc;

    @Test
    void loginPageIsPublic() throws Exception {
        mvc.perform(get("/login")).andExpect(status().isOk());
    }

    @Test
    void dashboardRedirectsToLoginWhenAnonymous() throws Exception {
        mvc.perform(get("/dashboard"))
           .andExpect(status().is3xxRedirection())
           .andExpect(redirectedUrlPattern("**/login"));
    }

    @Test
    void validCredentialsAuthenticate() throws Exception {
        mvc.perform(formLogin("/login").user("usuario").password("Usuario123*"))
           .andExpect(authenticated().withUsername("usuario"))
           .andExpect(redirectedUrl("/dashboard"));
    }

    @Test
    void wrongPasswordFails() throws Exception {
        mvc.perform(formLogin("/login").user("usuario").password("incorrecta"))
           .andExpect(unauthenticated())
           .andExpect(redirectedUrl("/login?error"));
    }

    @Test
    @WithMockUser(username = "usuario", roles = "USER")
    void userCannotAccessAdminArea() throws Exception {
        mvc.perform(get("/admin/users")).andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = "admin", roles = "ADMIN")
    void adminCanAccessAdminArea() throws Exception {
        mvc.perform(get("/admin/users")).andExpect(status().isOk());
    }

    @Test
    @WithMockUser
    void logoutRedirectsToLogin() throws Exception {
        mvc.perform(logout()).andExpect(redirectedUrl("/login?logout"));
    }
}
