package com.shopmanagement.fieldforceservice.integration;

/** Subscription snapshot from shop-service. Null limits are unlimited. */
public record ShopFieldForceEntitlement(
        boolean enabled,
        Long tenantId,
        String shopId,
        String shopName,
        String subscriptionPlan,
        Long maxPromoters,
        Long maxSalesmen,
        Long maxFieldUsers) {
}
