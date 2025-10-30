package com.mealprep.service;

import com.mealprep.dto.InventoryItemRequest;
import com.mealprep.dto.InventorySummaryResponse;
import com.mealprep.dto.StockUpdateRequest;
import com.mealprep.entity.InventoryItem;
import com.mealprep.entity.InventoryStatus;
import com.mealprep.entity.Business;
import com.mealprep.entity.Ingredient;
import com.mealprep.repository.InventoryItemRepository;
import com.mealprep.repository.IngredientRepository;
import com.mealprep.security.JwtUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
@Transactional
public class InventoryService {
    
    @Autowired
    private InventoryItemRepository inventoryItemRepository;
    
    @Autowired
    private IngredientRepository ingredientRepository;
    
    @Autowired
    private JwtUtils jwtUtils;
    
    // Get current business ID from JWT token
    private Long getCurrentBusinessId() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.getCredentials() instanceof String) {
            String token = (String) authentication.getCredentials();
            return jwtUtils.getBusinessIdFromJwtToken(token);
        }
        return null;
    }
    
    // Get all inventory items merged with ingredients for current business
    public List<InventoryItem> getAllItems() {
        Long businessId = getCurrentBusinessId();
        if (businessId == null) {
            return new ArrayList<>();
        }
        
        // First, ensure all ingredients are saved to inventory_items table
        ensureIngredientsInInventory(businessId);
        
        // Then return all inventory items for current business
        return inventoryItemRepository.findByBusinessId(businessId);
    }
    
    // Ensure all ingredients are saved to inventory_items table with default values
    private void ensureIngredientsInInventory(Long businessId) {
        // First, fix any existing invalid inventory items
        fixInvalidInventoryItems(businessId);
        
        // Get all ingredients for current business
        List<Ingredient> ingredients = ingredientRepository.findByBusinessId(businessId);
        
        // Get all existing inventory items for current business
        List<InventoryItem> existingInventoryItems = inventoryItemRepository.findByBusinessId(businessId);
        
        // Create a map of existing inventory items by name for quick lookup
        Map<String, InventoryItem> inventoryMap = new HashMap<>();
        for (InventoryItem item : existingInventoryItems) {
            inventoryMap.put(item.getName().toLowerCase(), item);
        }
        
        // Process each ingredient and save to inventory if not exists
        for (Ingredient ingredient : ingredients) {
            String ingredientName = ingredient.getName();
            String lowerCaseName = ingredientName.toLowerCase();
            
            if (!inventoryMap.containsKey(lowerCaseName)) {
                // Ingredient doesn't exist in inventory - create and save inventory item
                InventoryItem inventoryItem = createAndSaveInventoryItem(ingredient, businessId);
            } else {
                // Ingredient exists in inventory - update it if needed
                InventoryItem existingItem = inventoryMap.get(lowerCaseName);
                updateInventoryItemFromIngredient(existingItem, ingredient);
            }
        }
    }
    
    // Create and save inventory item for ingredient
    private InventoryItem createAndSaveInventoryItem(Ingredient ingredient, Long businessId) {
        InventoryItem inventoryItem = new InventoryItem();
        
        // Set basic info from ingredient
        inventoryItem.setName(ingredient.getName());
        inventoryItem.setProductId(generateProductIdFromIngredient(ingredient));
        inventoryItem.setUnit(ingredient.getUnit() != null && !ingredient.getUnit().trim().isEmpty() 
            ? ingredient.getUnit().trim() 
            : "pieces");
        
        // Set default values
        inventoryItem.setPrice(BigDecimal.ZERO);
        inventoryItem.setStock(BigDecimal.ZERO);
        inventoryItem.setStatus(InventoryStatus.OUT_OF_STOCK);
        
        // Determine type based on ingredient name
        inventoryItem.setType(determineIngredientType(ingredient.getName()));
        
        // Set timestamps
        inventoryItem.setCreatedAt(java.time.LocalDateTime.now());
        inventoryItem.setUpdatedAt(java.time.LocalDateTime.now());
        
        // Set business
        Business business = new Business();
        business.setId(businessId);
        inventoryItem.setBusiness(business);
        
        // Save to database
        return inventoryItemRepository.save(inventoryItem);
    }
    
    // Create virtual inventory item for ingredient that doesn't exist in inventory
    private InventoryItem createVirtualInventoryItem(Ingredient ingredient, Long businessId) {
        InventoryItem virtualItem = new InventoryItem();
        
        // Set ID to null for virtual items (not persisted in database)
        virtualItem.setId(null);
        
        // Set basic info from ingredient
        virtualItem.setName(ingredient.getName());
        virtualItem.setProductId(generateProductIdFromIngredient(ingredient));
        virtualItem.setUnit(ingredient.getUnit() != null ? ingredient.getUnit() : "pieces");
        
        // Set default values
        virtualItem.setPrice(BigDecimal.ZERO);
        virtualItem.setStock(BigDecimal.ZERO);
        virtualItem.setStatus(InventoryStatus.OUT_OF_STOCK);
        
        // Determine type based on ingredient name (you can customize this logic)
        virtualItem.setType(determineIngredientType(ingredient.getName()));
        
        // Set timestamps to current time for virtual items
        virtualItem.setCreatedAt(java.time.LocalDateTime.now());
        virtualItem.setUpdatedAt(java.time.LocalDateTime.now());
        
        // Set business
        Business business = new Business();
        business.setId(businessId);
        virtualItem.setBusiness(business);
        
        return virtualItem;
    }
    
    // Generate product ID from ingredient name with number
    private String generateProductIdFromIngredient(Ingredient ingredient) {
        String ingredientName = ingredient.getName();
        // Convert to uppercase, replace spaces with underscores, and add number
        String baseName = ingredientName.toUpperCase().replaceAll("\\s+", "_");
        // Add a random number to make it unique
        int randomNum = (int) (Math.random() * 1000) + 1;
        return baseName + "_" + String.format("%03d", randomNum);
    }
    
    // Determine ingredient type based on name with specific categories
    private String determineIngredientType(String ingredientName) {
        String lowerName = ingredientName.toLowerCase();
        
        // GRAIN category
        if (lowerName.contains("rice") || lowerName.contains("wheat") || lowerName.contains("pasta") || 
            lowerName.contains("bread") || lowerName.contains("flour") || lowerName.contains("grain") ||
            lowerName.contains("barley") || lowerName.contains("oats") || lowerName.contains("quinoa")) {
            return "GRAIN";
        }
        
        // VEGETABLE category
        else if (lowerName.contains("onion") || lowerName.contains("potato") || lowerName.contains("ginger") || 
                 lowerName.contains("coriander") || lowerName.contains("tomato") || lowerName.contains("garlic") || 
                 lowerName.contains("carrot") || lowerName.contains("vegetable") || lowerName.contains("cabbage") ||
                 lowerName.contains("cauliflower") || lowerName.contains("spinach") || lowerName.contains("lettuce")) {
            return "VEGETABLE";
        }
        
        // DAAL category
        else if (lowerName.contains("moong") || lowerName.contains("daal") || lowerName.contains("dal") ||
                 lowerName.contains("urad") || lowerName.contains("udid") || lowerName.contains("masoor") ||
                 lowerName.contains("chana") || lowerName.contains("rajma") || lowerName.contains("lentil")) {
            return "DAAL";
        }
        
        // SPICES category
        else if (lowerName.contains("coriander") && lowerName.contains("powder") || 
                 lowerName.contains("turmeric") || lowerName.contains("cumin") || lowerName.contains("garam") ||
                 lowerName.contains("masala") || lowerName.contains("chili") || lowerName.contains("pepper") ||
                 lowerName.contains("salt") || lowerName.contains("spice") || lowerName.contains("cardamom") ||
                 lowerName.contains("cinnamon") || lowerName.contains("cloves") || lowerName.contains("bay")) {
            return "SPICES";
        }
        
        // SEEDS category
        else if (lowerName.contains("mustard") && lowerName.contains("seed") || 
                 lowerName.contains("sesame") || lowerName.contains("cumin") && lowerName.contains("seed") ||
                 lowerName.contains("fennel") || lowerName.contains("seed") || lowerName.contains("ajwain")) {
            return "SEEDS";
        }
        
        // PROTEIN category
        else if (lowerName.contains("chicken") || lowerName.contains("beef") || lowerName.contains("pork") || 
                 lowerName.contains("fish") || lowerName.contains("lamb") || lowerName.contains("meat") ||
                 lowerName.contains("egg") || lowerName.contains("paneer") || lowerName.contains("tofu")) {
            return "PROTEIN";
        }
        
        // FRUIT category
        else if (lowerName.contains("apple") || lowerName.contains("banana") || lowerName.contains("fruit") ||
                 lowerName.contains("mango") || lowerName.contains("orange") || lowerName.contains("lemon") ||
                 lowerName.contains("lime") || lowerName.contains("grapes") || lowerName.contains("berry")) {
            return "FRUIT";
        }
        
        // DAIRY category
        else if (lowerName.contains("milk") || lowerName.contains("cheese") || lowerName.contains("yogurt") || 
                 lowerName.contains("dairy") || lowerName.contains("cream") || lowerName.contains("butter") ||
                 lowerName.contains("ghee")) {
            return "DAIRY";
        }
        
        // OIL category
        else if (lowerName.contains("oil") || lowerName.contains("ghee") || lowerName.contains("butter")) {
            return "OIL";
        }
        
        // Default to OTHER
        else {
            return "OTHER";
        }
    }
    
    // Get inventory item by ID (only if it belongs to current business)
    public Optional<InventoryItem> getItemById(Long id) {
        Long businessId = getCurrentBusinessId();
        if (businessId != null) {
            return inventoryItemRepository.findById(id)
                    .filter(item -> item.getBusiness() != null && item.getBusiness().getId().equals(businessId));
        }
        return Optional.empty();
    }
    
    // Get inventory item by product ID (only if it belongs to current business)
    public Optional<InventoryItem> getItemByProductId(String productId) {
        Long businessId = getCurrentBusinessId();
        if (businessId != null) {
            return inventoryItemRepository.findByProductIdAndBusinessId(productId, businessId);
        }
        return Optional.empty();
    }
    
    // Create new inventory item
    public InventoryItem createItem(InventoryItemRequest request) {
        Long businessId = getCurrentBusinessId();
        if (businessId == null) {
            throw new RuntimeException("Business ID not found in token");
        }
        
        // Check if product ID already exists in current business
        if (inventoryItemRepository.findByProductIdAndBusinessId(request.getProductId(), businessId).isPresent()) {
            throw new RuntimeException("Product ID already exists: " + request.getProductId());
        }
        
        InventoryItem item = new InventoryItem(
            request.getName(),
            request.getProductId(),
            request.getPrice(),
            request.getStock(),
            request.getUnit(),
            request.getType()
        );
        
        // Set low stock threshold if provided
        if (request.getLowStockThreshold() != null) {
            item.setLowStockThreshold(request.getLowStockThreshold());
        }
        
        // Assign business to the item
        Business business = new Business();
        business.setId(businessId);
        item.setBusiness(business);
        
        return inventoryItemRepository.save(item);
    }
    
    // Update inventory item (only if it belongs to current business)
    public InventoryItem updateItem(Long id, InventoryItemRequest request) {
        Long businessId = getCurrentBusinessId();
        if (businessId == null) {
            throw new RuntimeException("Business ID not found in token");
        }
        
        InventoryItem item = inventoryItemRepository.findById(id)
            .filter(i -> i.getBusiness() != null && i.getBusiness().getId().equals(businessId))
            .orElseThrow(() -> new RuntimeException("Inventory item not found with id: " + id));
        
        // Check if product ID is being changed and if it already exists in current business
        if (!item.getProductId().equals(request.getProductId())) {
            if (inventoryItemRepository.findByProductIdAndBusinessId(request.getProductId(), businessId).isPresent()) {
                throw new RuntimeException("Product ID already exists: " + request.getProductId());
            }
        }
        
        item.setName(request.getName());
        item.setProductId(request.getProductId());
        item.setPrice(request.getPrice());
        item.setStock(request.getStock());
        item.setUnit(request.getUnit());
        item.setType(request.getType());
        item.setLowStockThreshold(request.getLowStockThreshold());
        
        return inventoryItemRepository.save(item);
    }
    
    // Update stock for specific item (only if it belongs to current business)
    public InventoryItem updateStock(String productId, StockUpdateRequest request) {
        Long businessId = getCurrentBusinessId();
        if (businessId == null) {
            throw new RuntimeException("Business ID not found in token");
        }
        
        InventoryItem item = inventoryItemRepository.findByProductIdAndBusinessId(productId, businessId)
            .orElseThrow(() -> new RuntimeException("Inventory item not found with product ID: " + productId));
        
        item.setPrice(request.getPrice());
        item.setStock(request.getStock());
        item.setUnit(request.getUnit());
        
        return inventoryItemRepository.save(item);
    }
    
    // Delete inventory item by ID (only if it belongs to current business)
    public void deleteItem(Long id) {
        Long businessId = getCurrentBusinessId();
        if (businessId == null) {
            throw new RuntimeException("Business ID not found in token");
        }
        
        InventoryItem item = inventoryItemRepository.findById(id)
            .filter(i -> i.getBusiness() != null && i.getBusiness().getId().equals(businessId))
            .orElseThrow(() -> new RuntimeException("Inventory item not found with id: " + id));
        
        inventoryItemRepository.deleteById(id);
    }
    
    // Delete inventory item by product ID (only if it belongs to current business)
    public void deleteItemByProductId(String productId) {
        Long businessId = getCurrentBusinessId();
        if (businessId == null) {
            throw new RuntimeException("Business ID not found in token");
        }
        
        InventoryItem item = inventoryItemRepository.findByProductIdAndBusinessId(productId, businessId)
            .orElseThrow(() -> new RuntimeException("Inventory item not found with product ID: " + productId));
        inventoryItemRepository.deleteById(item.getId());
    }
    
    // Get inventory summary (for current business)
    public InventorySummaryResponse getInventorySummary() {
        Long businessId = getCurrentBusinessId();
        if (businessId == null) {
            return new InventorySummaryResponse(0L, 0L, 0L, 0L, BigDecimal.ZERO, new ArrayList<>());
        }
        
        Long totalItems = inventoryItemRepository.countByStatusAndBusinessId(InventoryStatus.IN_STOCK, businessId) +
                          inventoryItemRepository.countByStatusAndBusinessId(InventoryStatus.OUT_OF_STOCK, businessId) +
                          inventoryItemRepository.countByStatusAndBusinessId(InventoryStatus.LOW_STOCK, businessId);
        Long inStockItems = inventoryItemRepository.countByStatusAndBusinessId(InventoryStatus.IN_STOCK, businessId);
        Long outOfStockItems = inventoryItemRepository.countByStatusAndBusinessId(InventoryStatus.OUT_OF_STOCK, businessId);
        
        // Get low stock items (stock <= 5) for current business
        List<InventoryItem> lowStockItemsList = inventoryItemRepository.findLowStockItemsByBusiness(BigDecimal.valueOf(5), businessId);
        Long lowStockItems = (long) lowStockItemsList.size();
        
        BigDecimal totalInventoryValue = inventoryItemRepository.getTotalInventoryValueByBusinessId(businessId);
        if (totalInventoryValue == null) {
            totalInventoryValue = BigDecimal.ZERO;
        }
        
        List<Object[]> itemsByTypeData = inventoryItemRepository.getItemCountByTypeAndBusinessId(businessId);
        List<Map<String, Object>> itemsByType = itemsByTypeData.stream()
            .map(row -> {
                Map<String, Object> typeData = new HashMap<>();
                typeData.put("type", row[0]);
                typeData.put("count", row[1]);
                return typeData;
            })
            .toList();
        
        return new InventorySummaryResponse(
            totalItems,
            inStockItems,
            outOfStockItems,
            lowStockItems,
            totalInventoryValue,
            itemsByType
        );
    }
    
    // Get items by status
    public List<InventoryItem> getItemsByStatus(InventoryStatus status) {
        return inventoryItemRepository.findByStatus(status);
    }
    
    // Get items by type
    public List<InventoryItem> getItemsByType(String type) {
        return inventoryItemRepository.findByType(type);
    }
    
    // Get low stock items
    public List<InventoryItem> getLowStockItems(BigDecimal threshold) {
        return inventoryItemRepository.findLowStockItems(threshold);
    }
    
    // Sync inventory items with ingredients (called when recipe is updated)
    public void syncInventoryWithIngredients() {
        Long businessId = getCurrentBusinessId();
        if (businessId != null) {
            ensureIngredientsInInventory(businessId);
        }
    }
    
    // Fix any existing invalid inventory items
    private void fixInvalidInventoryItems(Long businessId) {
        List<InventoryItem> allItems = inventoryItemRepository.findByBusinessId(businessId);
        boolean needsSave = false;
        
        for (InventoryItem item : allItems) {
            boolean itemNeedsUpdate = false;
            
            // Fix null or empty unit
            if (item.getUnit() == null || item.getUnit().trim().isEmpty()) {
                item.setUnit("pieces");
                itemNeedsUpdate = true;
            }
            
            // Fix null or empty name
            if (item.getName() == null || item.getName().trim().isEmpty()) {
                item.setName("Unknown Item");
                itemNeedsUpdate = true;
            }
            
            // Fix null or empty product ID
            if (item.getProductId() == null || item.getProductId().trim().isEmpty()) {
                item.setProductId("UNKNOWN_" + System.currentTimeMillis());
                itemNeedsUpdate = true;
            }
            
            // Fix null or empty type
            if (item.getType() == null || item.getType().trim().isEmpty()) {
                item.setType("OTHER");
                itemNeedsUpdate = true;
            }
            
            if (itemNeedsUpdate) {
                item.setUpdatedAt(LocalDateTime.now());
                inventoryItemRepository.save(item);
                needsSave = true;
            }
        }
        
        if (needsSave) {
            System.out.println("Fixed invalid inventory items for business: " + businessId);
        }
    }
    
    // Update existing inventory item from ingredient
    private void updateInventoryItemFromIngredient(InventoryItem inventoryItem, Ingredient ingredient) {
        boolean needsUpdate = false;
        
        // Only update name if it's actually different
        if (!inventoryItem.getName().equals(ingredient.getName())) {
            inventoryItem.setName(ingredient.getName());
            needsUpdate = true;
        }
        
        // Don't update unit from ingredients - let inventory items maintain their own units
        // String ingredientUnit = ingredient.getUnit() != null && !ingredient.getUnit().trim().isEmpty() 
        //     ? ingredient.getUnit().trim() 
        //     : "pieces";
        // if (!inventoryItem.getUnit().equals(ingredientUnit)) {
        //     inventoryItem.setUnit(ingredientUnit);
        //     needsUpdate = true;
        // }
        
        // Only update type if it's actually different
        String newType = determineIngredientType(ingredient.getName());
        if (!inventoryItem.getType().equals(newType)) {
            inventoryItem.setType(newType);
            needsUpdate = true;
        }
        
        // Only update product ID if name changed (to maintain consistency)
        String newProductId = generateProductIdFromIngredient(ingredient);
        if (!inventoryItem.getProductId().equals(newProductId)) {
            inventoryItem.setProductId(newProductId);
            needsUpdate = true;
        }
        
        // Save if any changes were made
        if (needsUpdate) {
            inventoryItem.setUpdatedAt(LocalDateTime.now());
            inventoryItemRepository.save(inventoryItem);
        }
    }
}
