@echo off
echo 🗑️ Starting data clearing process...

REM Try to find MySQL installation
set MYSQL_PATH=""
if exist "C:\Program Files\MySQL\MySQL Server 8.0\bin\mysql.exe" (
    set MYSQL_PATH="C:\Program Files\MySQL\MySQL Server 8.0\bin\mysql.exe"
) else if exist "C:\Program Files (x86)\MySQL\MySQL Server 8.0\bin\mysql.exe" (
    set MYSQL_PATH="C:\Program Files (x86)\MySQL\MySQL Server 8.0\bin\mysql.exe"
) else if exist "C:\xampp\mysql\bin\mysql.exe" (
    set MYSQL_PATH="C:\xampp\mysql\bin\mysql.exe"
) else (
    echo ❌ MySQL not found in common locations
    echo Please make sure MySQL is installed and add it to your PATH
    pause
    exit /b 1
)

echo ✅ Found MySQL at: %MYSQL_PATH%

REM Execute the SQL commands
echo 📝 Executing SQL commands...

%MYSQL_PATH% -u root -p -e "USE meal_prep_db; SET FOREIGN_KEY_CHECKS = 0; DELETE FROM order_items; DELETE FROM orders; DELETE FROM expenses; DELETE FROM staff; DELETE FROM inventory_items; DELETE FROM recipe_tags; DELETE FROM recipe_steps; DELETE FROM recipe_ingredients; DELETE FROM nutrition; DELETE FROM steps; DELETE FROM ingredients; DELETE FROM recipes; ALTER TABLE order_items AUTO_INCREMENT = 1; ALTER TABLE orders AUTO_INCREMENT = 1; ALTER TABLE expenses AUTO_INCREMENT = 1; ALTER TABLE staff AUTO_INCREMENT = 1; ALTER TABLE inventory_items AUTO_INCREMENT = 1; ALTER TABLE recipes AUTO_INCREMENT = 1; ALTER TABLE ingredients AUTO_INCREMENT = 1; ALTER TABLE steps AUTO_INCREMENT = 1; ALTER TABLE nutrition AUTO_INCREMENT = 1; SET FOREIGN_KEY_CHECKS = 1; SELECT 'Data cleared successfully!' as status;"

if %ERRORLEVEL% EQU 0 (
    echo 🎉 Data clearing completed successfully!
    echo 🔒 Users, roles, and user_roles have been preserved
) else (
    echo ❌ Error during data clearing
)

pause
