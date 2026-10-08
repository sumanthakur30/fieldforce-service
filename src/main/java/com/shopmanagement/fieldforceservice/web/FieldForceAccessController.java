package com.shopmanagement.fieldforceservice.web;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.shopmanagement.fieldforceservice.api.FieldForceAccessApi.AccessResponse;
import com.shopmanagement.fieldforceservice.api.FieldForceAccessApi.SettingsUpsert;
import com.shopmanagement.fieldforceservice.service.FieldForceAccessService;

@RestController
@RequestMapping("/api/v1/fieldforce")
public class FieldForceAccessController {

    private final FieldForceAccessService accessService;

    public FieldForceAccessController(FieldForceAccessService accessService) {
        this.accessService = accessService;
    }

    @GetMapping("/access")
    public AccessResponse access() {
        return accessService.current();
    }

    @PutMapping("/settings")
    public AccessResponse updateSettings(@RequestBody(required = false) SettingsUpsert body) {
        return accessService.updateSettings(body);
    }
}
