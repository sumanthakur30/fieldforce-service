package com.shopmanagement.fieldforceservice.model;

import java.time.Instant;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "fieldforce_tenant_settings")
@Getter
@Setter
public class FieldforceTenantSettings {

    @Id
    private Long tenantId;

    @Column(nullable = false)
    private boolean enabled = true;

    @Column(nullable = false)
    private boolean promotersEnabled = true;

    @Column(nullable = false)
    private boolean salesmenEnabled = true;

    @Column(length = 10)
    private String defaultStateCode;

    @Column(length = 100)
    private String defaultCityCode;

    @Column(nullable = false)
    private Instant updatedAt = Instant.now();
}
