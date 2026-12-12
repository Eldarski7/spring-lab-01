package kz.iitu.springlab.member;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

/**
 * Integration test: the WHOLE application context (security, controller, service, JPA, Flyway)
 * against a real PostgreSQL in Docker. Flyway runs V1 and V2 on an empty database on every build.
 * Needs Docker running.
 *
 * Authentication: this project (lab 10) uses form login + sessions, not JWT, so the request is sent
 * as an ADMIN with user("admin").roles("ADMIN") and the CSRF token with csrf().
 * The security filter chain is still fully active.
 */
@SpringBootTest
@AutoConfigureMockMvc
@Testcontainers
class MemberApiIntegrationTest {

    @Container
    @ServiceConnection
    static PostgreSQLContainer postgres = new PostgreSQLContainer("postgres:17-alpine");

    @Autowired MockMvc mockMvc;

    @Test
    void createsThenReadsBackAMember() throws Exception {
        mockMvc.perform(post("/api/members")
                        .with(user("admin").roles("ADMIN"))
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Aigerim\",\"membershipExpires\":\"2027-03-01\"}"))
                .andExpect(status().isCreated());

        mockMvc.perform(get("/api/members").with(user("admin").roles("ADMIN")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("Aigerim"));
    }
}
