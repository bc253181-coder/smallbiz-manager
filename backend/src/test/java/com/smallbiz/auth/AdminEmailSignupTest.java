package com.smallbiz.auth;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.test.context.TestPropertySource;

import com.smallbiz.support.IntegrationTest;

/** 默认配置下，管理员邮箱不能被公开注册抢走。 */
@TestPropertySource(properties = "smallbiz.platform.allow-admin-signup=false")
class AdminEmailSignupTest extends IntegrationTest {

    @Autowired
    UserRepository users;

    @Test
    void adminEmailCannotBeRegisteredPublicly() throws Exception {
        mvc.perform(post("/api/v1/auth/register").contentType(MediaType.APPLICATION_JSON)
                .content("{\"email\":\"Reserved@Platform.test\",\"password\":\"Secret123\",\"displayName\":\"x\",\"agreeTerms\":true}"))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.code").value("ADMIN_EMAIL_RESERVED"));
        assertThat(users.existsByEmail("reserved@platform.test")).isFalse();
    }
}
