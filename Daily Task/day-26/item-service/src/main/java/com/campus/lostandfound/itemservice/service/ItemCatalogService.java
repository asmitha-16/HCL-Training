package com.campus.lostandfound.itemservice.service;

import com.campus.lostandfound.itemservice.config.ItemPortalProperties;
import com.campus.lostandfound.itemservice.model.ItemRecord;
import com.campus.lostandfound.itemservice.repository.ItemCatalogRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ItemCatalogService {

    private final ItemCatalogRepository repository;
    private final ItemPortalProperties properties;

    public ItemCatalogService(ItemCatalogRepository repository, ItemPortalProperties properties) {
        this.repository = repository;
        this.properties = properties;
    }

    public ItemPortalProperties getActiveProperties() {
        return properties;
    }

    public List<ItemRecord> listItems() {
        return repository.findAll().stream()
                .limit(properties.maxCatalogPageSize())
                .toList();
    }
}
