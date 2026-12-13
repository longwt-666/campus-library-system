package com.longwt.library;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class WebSecurityAndTemplateTest {
    @Autowired MockMvc mvc;

    @Test void catalogueAndAuthenticationPagesArePublic() throws Exception {
        mvc.perform(get("/books")).andExpect(status().isOk()).andExpect(view().name("books/list"));
        mvc.perform(get("/login")).andExpect(status().isOk());
        mvc.perform(get("/register")).andExpect(status().isOk());
    }
    @Test void anonymousUserIsRedirectedFromProtectedPages() throws Exception {
        mvc.perform(get("/cart")).andExpect(status().is3xxRedirection());
        mvc.perform(get("/admin")).andExpect(status().is3xxRedirection());
    }
    @Test @WithMockUser(roles = "READER") void readerCannotOpenAdminDashboard() throws Exception {
        mvc.perform(get("/admin")).andExpect(status().isForbidden());
    }
    @Test @WithMockUser(username = "reader", roles = "READER") void readerPagesRequirePersistentAccount() throws Exception {
        // 全局模型会读取当前账户；未创建账户时应明确报错，而不是泄露管理数据。
        mvc.perform(get("/cart")).andExpect(status().is4xxClientError());
    }
    @Test @WithMockUser(username = "admin", roles = "ADMIN") void adminEndpointsRejectUnknownPrincipal() throws Exception {
        mvc.perform(get("/admin")).andExpect(status().is4xxClientError());
    }
    @Test void registrationRequiresCsrfToken() throws Exception {
        mvc.perform(post("/register").param("username", "reader1").param("displayName", "读者")
                .param("email", "reader1@example.com").param("password", "TestPass!234").param("confirmPassword", "TestPass!234"))
                .andExpect(status().isForbidden());
    }
    @Test void validRegistrationWithCsrfRedirectsToLogin() throws Exception {
        mvc.perform(post("/register").with(csrf()).param("username", "reader1").param("displayName", "读者")
                .param("email", "reader1@example.com").param("password", "TestPass!234").param("confirmPassword", "TestPass!234"))
                .andExpect(status().is3xxRedirection()).andExpect(redirectedUrl("/login"));
    }
}
