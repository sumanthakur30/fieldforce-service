package com.shopmanagement.fieldforceservice.service;

import java.time.Instant;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.shopmanagement.fieldforceservice.api.FieldForceAccessApi.AccessResponse;
import com.shopmanagement.fieldforceservice.api.FieldForceAccessApi.SettingsUpsert;
import com.shopmanagement.fieldforceservice.exception.ForbiddenException;
import com.shopmanagement.fieldforceservice.integration.ShopFieldForceEntitlement;
import com.shopmanagement.fieldforceservice.integration.ShopFieldForceEntitlementClient;
import com.shopmanagement.fieldforceservice.model.FieldPersonStatus;
import com.shopmanagement.fieldforceservice.model.FieldforceTenantSettings;
import com.shopmanagement.fieldforceservice.repository.FieldforceTenantSettingsRepository;
import com.shopmanagement.fieldforceservice.repository.PromoterRepository;
import com.shopmanagement.fieldforceservice.repository.SalesmanRepository;
import com.shopmanagement.fieldforceservice.support.TenantIds;

/**
 * Subscription decides whether Field Force is available and what the caps are.
 * Tenant settings decide how that shop uses it. Neither path deletes workforce rows.
 */
@Service
public class FieldForceAccessService {

    private static final Logger log = LoggerFactory.getLogger(FieldForceAccessService.class);

    private final ShopFieldForceEntitlementClient entitlementClient;
    private final FieldforceTenantSettingsRepository settingsRepository;
    private final PromoterRepository promoterRepository;
    private final SalesmanRepository salesmanRepository;

    public FieldForceAccessService(
            ShopFieldForceEntitlementClient entitlementClient,
            FieldforceTenantSettingsRepository settingsRepository,
            PromoterRepository promoterRepository,
            SalesmanRepository salesmanRepository) {
        this.entitlementClient = entitlementClient;
        this.settingsRepository = settingsRepository;
        this.promoterRepository = promoterRepository;
        this.salesmanRepository = salesmanRepository;
    }

    @Transactional(readOnly = true)
    public AccessResponse current() {
        long tenantId = TenantIds.require();
        ShopFieldForceEntitlement subscription = entitlementClient.fetch(tenantId);
        FieldforceTenantSettings settings = settingsOrDefault(tenantId);
        long promoters = promoterRepository.countByTenantId(tenantId);
        long salesmen = salesmanRepository.countByTenantId(tenantId);
        long activePromoters = promoterRepository.countByTenantIdAndStatus(tenantId, FieldPersonStatus.ACTIVE);
        long activeSalesmen = salesmanRepository.countByTenantIdAndStatus(tenantId, FieldPersonStatus.ACTIVE);
        return new AccessResponse(
                subscription.enabled(),
                subscription.subscriptionPlan(),
                subscription.shopId(),
                subscription.shopName(),
                subscription.maxPromoters(),
                subscription.maxSalesmen(),
                subscription.maxFieldUsers(),
                promoters,
                salesmen,
                activePromoters,
                activeSalesmen,
                settings.isEnabled(),
                settings.isPromotersEnabled(),
                settings.isSalesmenEnabled(),
                settings.getDefaultStateCode(),
                settings.getDefaultCityCode());
    }

    @Transactional
    public AccessResponse updateSettings(SettingsUpsert body) {
        long tenantId = TenantIds.require();
        FieldforceTenantSettings settings = settingsRepository.findById(tenantId).orElseGet(() -> {
            FieldforceTenantSettings created = new FieldforceTenantSettings();
            created.setTenantId(tenantId);
            return created;
        });
        if (body != null) {
            if (body.enabled() != null) {
                settings.setEnabled(body.enabled());
            }
            if (body.promotersEnabled() != null) {
                settings.setPromotersEnabled(body.promotersEnabled());
            }
            if (body.salesmenEnabled() != null) {
                settings.setSalesmenEnabled(body.salesmenEnabled());
            }
            if (body.defaultStateCode() != null) {
                settings.setDefaultStateCode(blankToNull(body.defaultStateCode()));
            }
            if (body.defaultCityCode() != null) {
                settings.setDefaultCityCode(blankToNull(body.defaultCityCode()));
            }
        }
        settings.setUpdatedAt(Instant.now());
        settingsRepository.save(settings);
        log.info(
                "Field Force tenant settings updated tenant={} enabled={} promoters={} salesmen={}",
                tenantId,
                settings.isEnabled(),
                settings.isPromotersEnabled(),
                settings.isSalesmenEnabled());
        return current();
    }

    public void assertWorkforceWritable() {
        AccessResponse access = current();
        if (!access.subscriptionEnabled()) {
            throw notIncluded(access);
        }
        if (!access.tenantEnabled()) {
            throw new ForbiddenException(
                    "Field Force is turned off for this shop. Turn it on to continue. Promoters and salesmen are kept.");
        }
    }

    public void assertCanCreatePromoter() {
        AccessResponse access = requireOperational(true);
        FieldForceLimitPolicy.assertRoom("Promoter", access.promoterCount(), access.maxPromoters(), access.subscriptionPlan());
        long fieldUsers = access.promoterCount() + access.salesmanCount();
        FieldForceLimitPolicy.assertRoom("Field user", fieldUsers, access.maxFieldUsers(), access.subscriptionPlan());
    }

    public void assertCanCreateSalesman() {
        AccessResponse access = requireOperational(false);
        FieldForceLimitPolicy.assertRoom("Salesman", access.salesmanCount(), access.maxSalesmen(), access.subscriptionPlan());
        long fieldUsers = access.promoterCount() + access.salesmanCount();
        FieldForceLimitPolicy.assertRoom("Field user", fieldUsers, access.maxFieldUsers(), access.subscriptionPlan());
    }

    private AccessResponse requireOperational(boolean promoter) {
        AccessResponse access = current();
        if (!access.subscriptionEnabled()) {
            throw notIncluded(access);
        }
        if (!access.tenantEnabled()) {
            throw new ForbiddenException(
                    "Field Force is turned off for this shop. Turn it on to continue. Promoters and salesmen are kept.");
        }
        if (promoter && !access.promotersEnabled()) {
            throw new ForbiddenException("Promoters are turned off in Field Force settings for this shop.");
        }
        if (!promoter && !access.salesmenEnabled()) {
            throw new ForbiddenException("Salesmen are turned off in Field Force settings for this shop.");
        }
        return access;
    }

    private static ForbiddenException notIncluded(AccessResponse access) {
        String plan = access.subscriptionPlan() == null || access.subscriptionPlan().isBlank()
                ? "the current plan"
                : access.subscriptionPlan();
        return new ForbiddenException(
                "Field Force is not included in " + plan
                        + ". Ask Platform Admin to enable the Field Force add-on for this shop.");
    }

    private FieldforceTenantSettings settingsOrDefault(long tenantId) {
        return settingsRepository.findById(tenantId).orElseGet(() -> {
            FieldforceTenantSettings defaults = new FieldforceTenantSettings();
            defaults.setTenantId(tenantId);
            defaults.setEnabled(true);
            defaults.setPromotersEnabled(true);
            defaults.setSalesmenEnabled(true);
            return defaults;
        });
    }

    private static String blankToNull(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}
