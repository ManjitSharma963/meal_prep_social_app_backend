# 🧪 **INVENTORY DEDUCTION TEST WITH UNIT CONVERSION**

## 📋 **Test Plan:**

### **Test Case 1: Weight Conversion (G ↔ KG)**
- **Recipe**: Uses 500 G of flour
- **Inventory**: Has flour in KG
- **Expected**: Convert 500 G → 0.5 KG and deduct from inventory

### **Test Case 2: Volume Conversion (ML ↔ L)**
- **Recipe**: Uses 250 ML of oil
- **Inventory**: Has oil in L
- **Expected**: Convert 250 ML → 0.25 L and deduct from inventory

### **Test Case 3: Same Units**
- **Recipe**: Uses 1 KG of rice
- **Inventory**: Has rice in KG
- **Expected**: No conversion needed, direct deduction

---

## 🔍 **Let's Test the Deduction:**

### **Step 1: Check Current Inventory**
```sql
-- Check current inventory items and their units
SELECT id, name, stock, unit, type, status 
FROM inventory_items 
ORDER BY name;
```

### **Step 2: Create Test Order**
```json
{
  "orderItems": [
    {
      "recipeId": 1,
      "servings": 2
    }
  ],
  "customerName": "Test Customer",
  "totalAmount": 25.00,
  "paymentMethod": "CASH"
}
```

### **Step 3: Monitor Deduction Logs**
Look for these debug messages in the console:
```
=== UNIT CONVERSION DEBUG ===
Converting: [quantity] from '[fromUnit]' to '[toUnit]' for [ingredient]
Unit conversion - Original: [quantity] [fromUnit], Converted: [converted] [toUnit]
```

---

## 📊 **Expected Results:**

### **Weight Conversion Example:**
```
Recipe: 500 G flour
Inventory: 5 KG flour
Conversion: 500 G → 0.5 KG
Deduction: 5 KG - 0.5 KG = 4.5 KG
```

### **Volume Conversion Example:**
```
Recipe: 250 ML oil
Inventory: 2 L oil
Conversion: 250 ML → 0.25 L
Deduction: 2 L - 0.25 L = 1.75 L
```

---

## 🚨 **Common Issues to Check:**

1. **Unit Mismatch**: Recipe uses G, inventory uses KG
2. **Conversion Errors**: Wrong conversion rates
3. **Precision Issues**: Decimal places in calculations
4. **Stock Validation**: Stock going negative
5. **Transaction Recording**: Proper transaction logs

---

## ✅ **Success Criteria:**

- ✅ **Unit Conversion**: Correct conversion between G↔KG, ML↔L
- ✅ **Stock Deduction**: Accurate deduction from inventory
- ✅ **Transaction Logs**: Proper transaction records created
- ✅ **Status Updates**: Inventory status updated correctly
- ✅ **Error Handling**: Graceful handling of edge cases

---

## 🧪 **Test Commands:**

### **Test CORS (if needed):**
```bash
curl -X GET "http://localhost:3002/test/cors" \
  -H "Origin: http://localhost:3000" -v
```

### **Test Login:**
```bash
curl -X POST "http://localhost:3002/auth/login" \
  -H "Content-Type: application/json" \
  -H "Origin: http://localhost:3000" \
  -d '{"username":"admin","password":"password123"}' -v
```

### **Test Order Creation:**
```bash
curl -X POST "http://localhost:3002/pos/orders" \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer [JWT_TOKEN]" \
  -d '{
    "orderItems": [{"recipeId": 1, "servings": 2}],
    "customerName": "Test Customer",
    "totalAmount": 25.00,
    "paymentMethod": "CASH"
  }' -v
```

---

## 📝 **Next Steps:**

1. **Start Application**: Ensure Spring Boot is running
2. **Check Inventory**: Verify current stock and units
3. **Create Test Order**: Place order with known recipe
4. **Monitor Logs**: Check unit conversion debug messages
5. **Verify Deduction**: Confirm inventory was updated correctly
6. **Check Transactions**: Review transaction logs

**Let's test the deduction functionality!** 🚀
