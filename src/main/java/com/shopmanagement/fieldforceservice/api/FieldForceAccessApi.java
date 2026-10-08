package com.shopmanagement.fieldforceservice.api;

/** Combined subscription entitlement and tenant Field Force settings. */
public final class FieldForceAccessApi {

    private FieldForceAccessApi() {
    }

    public record SettingsUpsert(
            Boolean enabled,
            Boolean promotersEnabled,
            Boolean salesmenEnabled,
            String defaultStateCode,
            String defaultCityCode) {
    }

    public record AccessResponse(
            boolean subscriptionEnabled,
            String subscriptionPlan,
            String shopId,
            String shopName,
            Long maxPromoters,
            Long maxSalesmen,
            Long maxFieldUsers,
            long promoterCount,
            long salesmanCount,
            long activePromoters,
            long activeSalesmen,
            boolean tenantEnabled,
            boolean promotersEnabled,
            boolean salesmenEnabled,
            String defaultStateCode,
            String defaultCityCode) {
    }
}
