# 🧪 **DEBUGGING POTATO DEDUCTION ISSUE**

## 📋 **Your Scenario:**
- **Recipe**: Sambar (serves 5 people)
- **Ingredient**: 50 grams potatoes total
- **Per serving**: 50g ÷ 5 = 10 grams per serving
- **Order**: 1 serving
- **Expected deduction**: 10 grams

## 🔍 **Let's Debug Step by Step:**

### **Step 1: Check Current Inventory**
```sql
-- Check if potatoes exist in inventory
SELECT id, name, stock, unit, type, status 
FROM inventory_items 
WHERE name LIKE '%potato%' OR name LIKE '%Potato%';
```

### **Step 2: Check Recipe Ingredients**
```sql
-- Check the Sambar recipe ingredients
SELECT r.title, i.name, i.quantity, i.unit, r.servings
FROM recipes r
JOIN ingredients i ON r.id = i.recipe_id
WHERE r.title LIKE '%Sambar%' OR r.title LIKE '%sambar%';
```

### **Step 3: Test Order Creation**
```json
{
  "orderItems": [
    {
      "recipeId": [SAMBAR_RECIPE_ID],
      "servings": 1
    }
  ],
  "customerName": "Test Customer",
  "totalAmount": 25.00,
  "paymentMethod": "CASH"
}
```

---

## 🚨 **Possible Issues:**

### **Issue 1: Unit Mismatch**
- **Recipe**: 50 G potatoes
- **Inventory**: Potatoes in KG
- **Problem**: Conversion might be wrong

### **Issue 2: Name Matching**
- **Recipe**: "Potato" or "Potatoes"
- **Inventory**: Different name (e.g., "Potato", "Potatoes", "Aloo")
- **Problem**: No match found

### **Issue 3: Calculation Error**
- **Expected**: 50g ÷ 5 = 10g per serving
- **Actual**: Wrong calculation

---

## 🔧 **Debug Commands:**

### **Test CORS:**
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

### **Check Recipes:**
```bash
curl -X GET "http://localhost:3002/recipes" \
  -H "Authorization: Bearer [JWT_TOKEN]" \
  -H "Origin: http://localhost:3000" -v
```

### **Check Inventory:**
```bash
curl -X GET "http://localhost:3002/inventory" \
  -H "Authorization: Bearer [JWT_TOKEN]" \
  -H "Origin: http://localhost:3000" -v
```

---

## 📊 **Expected Debug Output:**

When you place the order, you should see:
```
=== UNIT CONVERSION DEBUG ===
Converting: 10 from 'G' to 'G' for Potato
Unit conversion - Original: 10 G, Converted: 10 G

=== DEDUCTION DEBUG ===
Potato: Potato
Stock before: 1000 G
Quantity to deduct: 10 G
Stock after will be: 990 G
```

---

## 🎯 **Next Steps:**

1. **Check Inventory**: Verify potatoes exist with correct units
2. **Check Recipe**: Verify Sambar recipe has 50g potatoes for 5 servings
3. **Place Test Order**: Create order for 1 serving of Sambar
4. **Monitor Logs**: Check console for debug messages
5. **Verify Deduction**: Check if inventory was updated correctly

**Let's debug this step by step!** 🔍
