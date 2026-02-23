package com.example.microservice.inventory_service.service;

import com.example.microservice.inventory_service.model.Inventory;
import com.example.microservice.inventory_service.repository.InventoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class InventoryService {
    private final InventoryRepository inventoryRepository;

    public boolean isInStock(String skuCode, Integer quantity) {
// Find an inventory for a given skuCode where quantity >= 0
        return  inventoryRepository.existsBySkuCodeAndQuantityIsGreaterThanEqual(skuCode, quantity);


}

    public void saveInventory(Inventory inventory) {
        inventoryRepository.save(inventory);
    }
}
