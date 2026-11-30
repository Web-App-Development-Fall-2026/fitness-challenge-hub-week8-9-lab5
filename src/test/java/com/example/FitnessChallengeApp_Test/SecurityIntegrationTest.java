package com.example.FitnessChallengeApp_Test;

import jakarta.servlet.Filter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.WebApplicationContext;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@Transactional
class SecurityIntegrationTest {

    private static final Pattern CSRF_PATTERN = Pattern.compile("name=\"_csrf\"\\s+value=\"([^\"]+)\"");

    @Autowired
    private WebApplicationContext context;

    @Autowired
    @Qualifier("springSecurityFilterChain")
    private Filter springSecurityFilterChain;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.webAppContextSetup(context)
                .addFilters(springSecurityFilterChain)
                .build();
    }

    private String extractCsrf(String html) {
        Matcher matcher = CSRF_PATTERN.matcher(html);
        if (matcher.find()) {
            return matcher.group(1);
        }
        return "";
    }

    private MockHttpSession loginAs(String username, String password) throws Exception {
        MvcResult loginPage = mockMvc.perform(get("/login"))
                .andExpect(status().isOk())
                .andReturn();
        MockHttpSession session = (MockHttpSession) loginPage.getRequest().getSession(true);
        String csrf = extractCsrf(loginPage.getResponse().getContentAsString());
        assertFalse(csrf.isEmpty());

        MvcResult loginResult = mockMvc.perform(post("/login")
                        .session(session)
                        .param("_csrf", csrf)
                        .param("username", username)
                        .param("password", password))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/challenges"))
                .andReturn();

        MockHttpSession authSession = (MockHttpSession) loginResult.getRequest().getSession(false);
        assertNotNull(authSession);
        return authSession;
    }

    @Test
    void unauthenticatedRequestsShouldRedirectToLoginAndPermitPublicAssets() throws Exception {
        mockMvc.perform(get("/challenges"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"));

        mockMvc.perform(get("/workout-logs"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"));

        mockMvc.perform(get("/login")).andExpect(status().isOk());
        mockMvc.perform(get("/register")).andExpect(status().isOk());
        mockMvc.perform(get("/css/style.css")).andExpect(status().isOk());
    }

    @Test
    void registeredAthleteUserShouldAccessAthleteRoutesOnly() throws Exception {
        MvcResult regPage = mockMvc.perform(get("/register"))
                .andExpect(status().isOk())
                .andReturn();
        MockHttpSession regSession = (MockHttpSession) regPage.getRequest().getSession(true);
        String csrf = extractCsrf(regPage.getResponse().getContentAsString());

        mockMvc.perform(post("/register")
                        .session(regSession)
                        .param("_csrf", csrf)
                        .param("username", "alex_test")
                        .param("password", "pass123"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login?registered"));

        MockHttpSession session = loginAs("alex_test", "pass123");

        mockMvc.perform(get("/challenges").session(session))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("alex_test")))
                .andExpect(content().string(containsString("/logout")))
                .andExpect(content().string(not(containsString("/create-challenge"))))
                .andExpect(content().string(not(containsString("/create-coach"))))
                .andExpect(content().string(not(containsString("/h2-console"))));

        mockMvc.perform(get("/coaches").session(session))
                .andExpect(status().isOk())
                .andExpect(content().string(not(containsString("/create-coach"))));

        mockMvc.perform(get("/workout-logs").session(session)).andExpect(status().isOk());
        mockMvc.perform(get("/log-workout").session(session)).andExpect(status().isOk());
        mockMvc.perform(get("/create-challenge").session(session)).andExpect(status().isForbidden());
        mockMvc.perform(get("/create-coach").session(session)).andExpect(status().isForbidden());
        mockMvc.perform(get("/h2-console").session(session)).andExpect(status().isForbidden());
    }

    @Test
    void registeredCoachShouldAccessCreateChallengeButNotAdminRoutes() throws Exception {
        MvcResult regPage = mockMvc.perform(get("/register"))
                .andExpect(status().isOk())
                .andReturn();
        MockHttpSession regSession = (MockHttpSession) regPage.getRequest().getSession(true);
        String csrf = extractCsrf(regPage.getResponse().getContentAsString());

        mockMvc.perform(post("/register")
                        .session(regSession)
                        .param("_csrf", csrf)
                        .param("username", "coach_maya_test")
                        .param("password", "pass123")
                        .param("registerAsCoach", "true"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login?registered"));

        MockHttpSession session = loginAs("coach_maya_test", "pass123");

        mockMvc.perform(get("/challenges").session(session))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("coach_maya_test")))
                .andExpect(content().string(containsString("/create-challenge")))
                .andExpect(content().string(not(containsString("/create-coach"))))
                .andExpect(content().string(not(containsString("/h2-console"))));

        mockMvc.perform(get("/create-challenge").session(session)).andExpect(status().isOk());
        mockMvc.perform(get("/create-coach").session(session)).andExpect(status().isForbidden());
        mockMvc.perform(get("/h2-console").session(session)).andExpect(status().isForbidden());
    }

    @Test
    void seededAdminShouldAccessAllRoutesAndLogoutSafely() throws Exception {
        MockHttpSession session = loginAs("admin", "admin123");

        MvcResult challengesResult = mockMvc.perform(get("/challenges").session(session))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("admin")))
                .andExpect(content().string(containsString("/create-challenge")))
                .andExpect(content().string(containsString("/create-coach")))
                .andExpect(content().string(containsString("/h2-console")))
                .andReturn();

        mockMvc.perform(get("/coaches").session(session))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("/create-coach")));

        mockMvc.perform(get("/create-challenge").session(session)).andExpect(status().isOk());
        mockMvc.perform(get("/create-coach").session(session)).andExpect(status().isOk());

        String csrf = extractCsrf(challengesResult.getResponse().getContentAsString());
        mockMvc.perform(post("/logout").session(session).param("_csrf", csrf))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login?logout"));
    }
}
