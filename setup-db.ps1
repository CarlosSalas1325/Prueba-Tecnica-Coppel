$psqlExe = "C:\Program Files\PostgreSQL\17\bin\psql.exe"
$dbName = "portal_denuncias"
$dbUser = "postgres"
$dbDir = "C:\Users\carlos\Downloads\portal-denuncias\database"

Write-Host "========================================"
Write-Host "Configurando Base de Datos PostgreSQL"
Write-Host "========================================"
Write-Host ""

# Paso 1: Crear base de datos
Write-Host "1. Creando base de datos..."
& $psqlExe -U $dbUser -c "CREATE DATABASE $dbName;"
Write-Host ""

# Paso 2: Ejecutar script 1
Write-Host "2. Ejecutando 01_schema.sql..."
& $psqlExe -U $dbUser -d $dbName -f "$dbDir\01_schema.sql"
Write-Host ""

# Paso 3: Ejecutar script 2
Write-Host "3. Ejecutando 02_seed.sql..."
& $psqlExe -U $dbUser -d $dbName -f "$dbDir\02_seed.sql"
Write-Host ""

# Paso 4: Ejecutar script 3
Write-Host "4. Ejecutando 03_datos_demo.sql..."
& $psqlExe -U $dbUser -d $dbName -f "$dbDir\03_datos_demo.sql"
Write-Host ""

# Paso 5: Verificar
Write-Host "5. Verificando tablas..."
& $psqlExe -U $dbUser -d $dbName -c "\dt"

Write-Host ""
Write-Host "Done!"
