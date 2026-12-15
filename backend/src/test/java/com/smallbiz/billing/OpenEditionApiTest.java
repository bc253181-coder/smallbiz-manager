package com.smallbiz.billing;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpServletResponse;

import com.smallbiz.support.IntegrationTest;

/** 默认的免费开源版（BILLING_ENABLED 不设置）：新注册的账号直接拥有全部功能，收费接口关闭。 */
class OpenEditionApiTest extends IntegrationTest {

    @BeforeEach
    void openEdition() {
        PlanPolicy.setBillingEnabled(false);
    }

    @AfterEach
    void restore() {
        PlanPolicy.setBillingEnabled(true); // application-test.yml 的默认值
    }

    @Test
    void newStoreHasEveryFeatureAndNoLimits() throws Exception {
        Session s = registerWithFreeTenant("open-all", "免费店");
        MockHttpServletResponse plan = send(get("/api/v1/billing/current"), s, null);
        Map<String, Boolean> features = read(plan, "$.features");
        assertThat(features).hasSize(Feature.values().length);
        assertThat(features.values()).containsOnly(true);
        assertThat((Object) read(plan, "$.maxProducts")).isNull();
        assertThat((Object) read(plan, "$.membership.storesMax")).isNull();
        assertThat((Object) read(plan, "$.membership.reportDays")).isNull();

        // 收费版普通会员最多 3 个商品、2 家店；免费版不限
        for (int i = 1; i <= 5; i++) {
            MockHttpServletResponse p = send(post("/api/v1/products"), s,
                    "{\"name\":\"商品%d\",\"unit\":\"件\",\"costPrice\":\"1\",\"retailPrice\":\"10\",\"lowStockThreshold\":0,\"initialStock\":1}".formatted(i));
            assertThat(p.getStatus()).as(p.getContentAsString()).isEqualTo(201);
        }
        for (int i = 2; i <= 4; i++) {
            MockHttpServletResponse t = send(post("/api/v1/tenants"), s,
                    "{\"name\":\"分店%d\",\"businessType\":\"RETAIL\"}".formatted(i));
            assertThat(t.getStatus()).as(t.getContentAsString()).isEqualTo(201);
            assertThat((Boolean) read(t, "$.billingEnabled")).isFalse();
        }

        // 原来的高级功能逐个可用
        assertThat(send(get("/api/v1/customers"), s, null).getStatus()).isEqualTo(200);
        assertThat(send(get("/api/v1/suppliers"), s, null).getStatus()).isEqualTo(200);
        assertThat(send(get("/api/v1/purchase-orders"), s, null).getStatus()).isEqualTo(200);
        assertThat(send(get("/api/v1/exports/products"), s, null).getStatus()).isEqualTo(200);
        for (int i = 1; i <= 6; i++) {
            MockHttpServletResponse w = send(post("/api/v1/warehouses"), s, "{\"name\":\"仓库%d\"}".formatted(i));
            assertThat(w.getStatus()).as(w.getContentAsString()).isEqualTo(201);
        }
        MockHttpServletResponse invite = send(post("/api/v1/invitations"), s, "{\"role\":\"STAFF\",\"note\":\"店员\"}");
        assertThat(invite.getStatus()).as(invite.getContentAsString()).isEqualTo(201);
    }

    @Test
    void purchaseAndCodeEndpointsAreClosed() throws Exception {
        Session s = registerWithFreeTenant("open-pay", "免费店");
        for (String path : List.of("/api/v1/billing/redeem", "/api/v1/billing/payment-orders",
                "/api/v1/billing/online-payments", "/api/v1/quick-code")) {
            MockHttpServletResponse r = send(post(path), s, "{}");
            assertThat(r.getStatus()).as(path).isEqualTo(404);
            assertThat((String) read(r, "$.code")).as(path).isEqualTo("BILLING_DISABLED");
        }
    }

    @Test
    void supportAnswersDoNotMentionMembership() throws Exception {
        MockHttpServletResponse res = mvc.perform(post("/api/v1/support/ask").contentType(MediaType.APPLICATION_JSON)
                .content("{\"message\":\"这个要多少钱\"}").with(r -> {
                    r.setRemoteAddr("10.9.0.1");
                    return r;
                })).andReturn().getResponse();
        assertThat((String) read(res, "$.question")).isEqualTo("这个系统收费吗？");

        List<String> answers = jdbcTemplate.queryForList(
                "select answer from support_faqs where enabled and category not in ('套餐', '开源')", String.class);
        assertThat(answers).isNotEmpty().noneMatch(a -> a.contains("会员") || a.contains("标准版") || a.contains("专业版")
                || a.contains("激活码") || a.contains("小红书"));
    }
}
