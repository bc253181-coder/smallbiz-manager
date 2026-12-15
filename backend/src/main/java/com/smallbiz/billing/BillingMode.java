package com.smallbiz.billing;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import com.smallbiz.common.ApiException;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * 收费开关（smallbiz.billing.enabled / 环境变量 BILLING_ENABLED，默认 false）。
 *
 * <p>关闭时全部功能免费开放，兑换、付款、发码接口返回 404 BILLING_DISABLED（拦截路径见 WebConfig）。
 */
@Component
public class BillingMode implements HandlerInterceptor {

    private static final Logger log = LoggerFactory.getLogger(BillingMode.class);

    public BillingMode(@Value("${smallbiz.billing.enabled:false}") boolean enabled) {
        PlanPolicy.setBillingEnabled(enabled);
        log.info(enabled ? "收费功能已启用（BILLING_ENABLED=true）" : "免费版：全部功能开放，收费功能未启用");
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        if (!PlanPolicy.billingEnabled() && !"GET".equals(request.getMethod()) && !"OPTIONS".equals(request.getMethod())) {
            throw new ApiException(HttpStatus.NOT_FOUND, "BILLING_DISABLED", "本站全部功能免费，未启用收费功能");
        }
        return true;
    }
}
