package com.campus.lostandfound.itemservice.controller;

import com.campus.lostandfound.itemservice.config.ItemPortalProperties;
import com.campus.lostandfound.itemservice.model.ItemRecord;
import com.campus.lostandfound.itemservice.service.ItemCatalogService;
import org.springframework.core.env.Environment;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/items")
public class ItemServiceController {

    private final ItemCatalogService itemService;
    private final Environment environment;

    public ItemServiceController(ItemCatalogService itemService, Environment environment) {
        this.itemService = itemService;
        this.environment = environment;
    }

    @GetMapping("/config-info")
    public Map<String, Object> getConfigInfo() {
        ItemPortalProperties props = itemService.getActiveProperties();
        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("service", "campus-item-service");
        payload.put("activeProfiles", Arrays.asList(environment.getActiveProfiles()));
        payload.put("environmentLabel", props.environmentLabel());
        payload.put("expiryDays", props.expiryDays());
        payload.put("defaultLockerPrefix", props.defaultLockerPrefix());
        payload.put("privacyMaskEnabled", props.privacyMaskEnabled());
        payload.put("maxCatalogPageSize", props.maxCatalogPageSize());
        return payload;
    }

    @GetMapping("/summary")
    public List<ItemRecord> getCatalogSummary() {
        return itemService.listItems();
    }
}
