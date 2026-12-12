package kz.iitu.springlab.web;

import static org.mockito.BDDMockito.given;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalDate;
import kz.iitu.springlab.SecurityConfiguration;
import kz.iitu.springlab.member.Member;
import kz.iitu.springlab.member.MemberController;
import kz.iitu.springlab.member.MemberNotFoundException;
import kz.iitu.springlab.member.MemberService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

/**
 * Security is NOT switched off: the real SecurityConfiguration is imported, and every request is sent
 * through that filter chain as an authenticated ADMIN via user(...), with csrf() for POST (CSRF is on).
 */
@WebMvcTest(MemberController.class)
@Import(SecurityConfiguration.class)
class MemberControllerTest {

    @Autowired MockMvc mockMvc;
    @MockitoBean MemberService service;

    @Test
    void existingMemberIsReturnedWith200AndItsName() throws Exception {
        given(service.byId(1L)).willReturn(new Member("Aigerim", LocalDate.of(2027, 3, 1)));

        mockMvc.perform(get("/api/members/1").with(user("admin").roles("ADMIN")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Aigerim"));
    }

    @Test
    void missingMemberBecomes404WithProblemDetail() throws Exception {
        given(service.byId(7L)).willThrow(new MemberNotFoundException(7L));

        mockMvc.perform(get("/api/members/7").with(user("admin").roles("ADMIN")))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value("Member 7 not found"));
    }

    @Test
    void blankNameIsRejectedWith400() throws Exception {
        mockMvc.perform(post("/api/members")
                        .with(user("admin").roles("ADMIN"))
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"\"}"))
                .andExpect(status().isBadRequest());
    }
}
