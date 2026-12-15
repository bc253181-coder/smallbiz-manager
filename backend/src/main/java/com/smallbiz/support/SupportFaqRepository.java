package com.smallbiz.support;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.smallbiz.billing.PlanPolicy;

public interface SupportFaqRepository extends JpaRepository<SupportFaq, Long> {

    List<SupportFaq> findByEnabledTrueOrderBySortOrderAsc();

    /** 介绍会员、激活码的话术分类：只在启用收费时显示。 */
    String BILLING_CATEGORY = "套餐";
    /** 介绍「免费开源」的话术分类：只在没有启用收费时显示。 */
    String OPEN_CATEGORY = "开源";

    static boolean visible(SupportFaq f) {
        return !(PlanPolicy.billingEnabled() ? OPEN_CATEGORY : BILLING_CATEGORY).equals(f.getCategory());
    }

    /** 启用且适合当前收费模式的话术。 */
    default List<SupportFaq> findVisible() {
        return findByEnabledTrueOrderBySortOrderAsc().stream().filter(SupportFaqRepository::visible).toList();
    }

    List<SupportFaq> findAllByOrderBySortOrderAscIdAsc();
}
