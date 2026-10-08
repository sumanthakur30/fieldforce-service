package com.shopmanagement.fieldforceservice.integration;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import com.shopmanagement.fieldforceservice.exception.EntitlementUnavailableException;

/** Reads Field Force entitlement from shop-service. Fail closed when shop-service cannot answer. */
@Component
public class ShopFieldForceEntitlementClient {

    private static final Logger log = LoggerFactory.getLogger(ShopFieldForceEntitlementClient.class);

    private final RestClient restClient;
    private final String internalApiKey;

    public ShopFieldForceEntitlementClient(
            @Value("${fieldforce.shop-integration.base-url:http://shop-service:8080}") String baseUrl,
            @Value("${fieldforce.shop-integration.internal-api-key:${SECURITY_INVITE_INTERNAL_KEY:}}") String internalApiKey) {
        this.restClient = RestClient.builder().baseUrl(baseUrl).build();
        this.internalApiKey = internalApiKey == null ? "" : internalApiKey;
    }

    public ShopFieldForceEntitlement fetch(long tenantId) {
        try {
            ShopFieldForceEntitlement body = restClient.get()
                    .uri(uri -> uri.path("/api/v1/internal/fieldforce/entitlement")
                            .queryParam("tenantId", tenantId)
                            .build())
                    .header("X-Internal-Api-Key", internalApiKey)
                    .retrieve()
                    .body(ShopFieldForceEntitlement.class);
            if (body == null) {
                throw new EntitlementUnavailableException(
                        "Could not verify the Field Force subscription. Try again in a moment.");
            }
            return body;
        } catch (EntitlementUnavailableException ex) {
            throw ex;
        } catch (RestClientException ex) {
            log.warn("Field Force entitlement lookup failed for tenant {}: {}", tenantId, ex.getMessage());
            throw new EntitlementUnavailableException(
                    "Could not verify the Field Force subscription. Try again in a moment.");
        }
    }
}
