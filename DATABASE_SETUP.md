# Database Setup Guide

## 🗄️ **MySQL Setup**

### **1. Install MySQL**
- Download and install MySQL from [https://dev.mysql.com/downloads/mysql/](https://dev.mysql.com/downloads/mysql/)
- Or use Docker: `docker run --name mysql-db -e MYSQL_ROOT_PASSWORD=password -p 3306:3306 -d mysql:8.0`

### **2. Create Database**
```sql
-- Run this in MySQL command line or MySQL Workbench
CREATE DATABASE IF NOT EXISTS meal_prep_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

### **3. Update Database Credentials**
Edit `src/main/resources/application.properties` or `src/main/resources/application-mysql.properties`:

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/meal_prep_db?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC
spring.datasource.username=your_username
spring.datasource.password=secret
```

## 🔄 **Running with Different Profiles**

### **MySQL (Production)**
```bash
mvn spring-boot:run -Dspring.profiles.active=mysql
```

### **H2 (Development)**
```bash
mvn spring-boot:run -Dspring.profiles.active=h2
```

## 📊 **Database Tables**
The following tables will be created automatically by Hibernate:

- `recipes` - Main recipe table
- `nutrition` - Nutrition information
- `ingredients` - Recipe ingredients
- `steps` - Cooking steps
- `recipe_tags` - Recipe tags (many-to-many)

## 🔧 **Troubleshooting**

### **Connection Issues**
1. Ensure MySQL is running on port 3306
2. Check username/password in application.properties
3. Verify database exists: `SHOW DATABASES;`

### **Table Creation Issues**
1. Check Hibernate logs for SQL errors
2. Ensure user has CREATE privileges
3. Verify character set is utf8mb4

### **Port Conflicts**
- Change server port in application.properties if 3001 is occupied
- Update curl commands accordingly

## 🚀 **Quick Start**

1. **Start MySQL service**
2. **Create database**: `CREATE DATABASE meal_prep_db;`
3. **Run application**: `mvn spring-boot:run`
4. **Test API**: `curl http://localhost:3001/recipes/health`
