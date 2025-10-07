Write-Host "🗑️ Starting data clearing process..." -ForegroundColor Yellow

# Try to find MySQL installation
$mysqlPath = $null
$possiblePaths = @(
    "C:\Program Files\MySQL\MySQL Server 8.0\bin\mysql.exe",
    "C:\Program Files (x86)\MySQL\MySQL Server 8.0\bin\mysql.exe",
    "C:\xampp\mysql\bin\mysql.exe",
    "mysql.exe"
)

foreach ($path in $possiblePaths) {
    if (Test-Path $path) {
        $mysqlPath = $path
        break
    }
}

if (-not $mysqlPath) {
    Write-Host "❌ MySQL not found in common locations" -ForegroundColor Red
    Write-Host "Please make sure MySQL is installed and add it to your PATH" -ForegroundColor Red
    Read-Host "Press Enter to exit"
    exit 1
}

Write-Host "✅ Found MySQL at: $mysqlPath" -ForegroundColor Green

# SQL commands to execute
$sqlCommands = "USE meal_prep_db; SET FOREIGN_KEY_CHECKS = 0; DELETE FROM order_items; DELETE FROM orders; DELETE FROM expenses; DELETE FROM staff; DELETE FROM inventory_items; DELETE FROM recipe_tags; DELETE FROM recipe_steps; DELETE FROM recipe_ingredients; DELETE FROM nutrition; DELETE FROM steps; DELETE FROM ingredients; DELETE FROM recipes; ALTER TABLE order_items AUTO_INCREMENT = 1; ALTER TABLE orders AUTO_INCREMENT = 1; ALTER TABLE expenses AUTO_INCREMENT = 1; ALTER TABLE staff AUTO_INCREMENT = 1; ALTER TABLE inventory_items AUTO_INCREMENT = 1; ALTER TABLE recipes AUTO_INCREMENT = 1; ALTER TABLE ingredients AUTO_INCREMENT = 1; ALTER TABLE steps AUTO_INCREMENT = 1; ALTER TABLE nutrition AUTO_INCREMENT = 1; SET FOREIGN_KEY_CHECKS = 1; SELECT 'Data cleared successfully!' as status;"

Write-Host "📝 Executing SQL commands..." -ForegroundColor Cyan

try {
    $result = & $mysqlPath -u root -p -e $sqlCommands
    if ($LASTEXITCODE -eq 0) {
        Write-Host "🎉 Data clearing completed successfully!" -ForegroundColor Green
        Write-Host "🔒 Users, roles, and user_roles have been preserved" -ForegroundColor Green
        Write-Host $result
    } else {
        Write-Host "❌ Error during data clearing" -ForegroundColor Red
    }
} catch {
    Write-Host "❌ Error executing MySQL command: $($_.Exception.Message)" -ForegroundColor Red
}

Read-Host "Press Enter to exit"