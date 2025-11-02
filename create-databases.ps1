# PowerShell Script zum Erstellen der PostgreSQL-Datenbanken
# Führt init-databases.sql aus

$env:PGPASSWORD='Htkaneone1!'

Write-Host "Erstelle Datenbanken auf PostgreSQL (Port 5432)..." -ForegroundColor Green

# Suche psql in typischen PostgreSQL-Installationspfaden
$psqlPaths = @(
    "C:\Program Files\PostgreSQL\*\bin\psql.exe",
    "C:\Program Files (x86)\PostgreSQL\*\bin\psql.exe",
    "$env:LOCALAPPDATA\Programs\PostgreSQL\*\bin\psql.exe"
)

$psqlPath = $null
foreach ($path in $psqlPaths) {
    $found = Get-ChildItem -Path $path -ErrorAction SilentlyContinue | Select-Object -First 1
    if ($found) {
        $psqlPath = $found.FullName
        break
    }
}

# Prüfe ob psql im PATH ist
if (-not $psqlPath) {
    $psqlCmd = Get-Command psql -ErrorAction SilentlyContinue
    if ($psqlCmd) {
        $psqlPath = $psqlCmd.Path
    }
}

if (-not $psqlPath) {
    Write-Host "FEHLER: psql wurde nicht gefunden!" -ForegroundColor Red
    Write-Host "Bitte installiere PostgreSQL Client Tools oder verwende pgAdmin." -ForegroundColor Yellow
    Write-Host "Alternative: Führe die SQL-Befehle aus init-databases.sql manuell aus." -ForegroundColor Yellow
    Write-Host ""
    Write-Host "SQL-Befehle zum manuellen Ausführen:" -ForegroundColor Cyan
    Write-Host "CREATE DATABASE authdb;" -ForegroundColor White
    Write-Host "CREATE DATABASE bookingdb;" -ForegroundColor White
    Write-Host "CREATE DATABASE notificationdb;" -ForegroundColor White
    exit 1
}

Write-Host "Gefunden: $psqlPath" -ForegroundColor Green

# Erstelle Datenbanken
Write-Host "Erstelle authdb..." -ForegroundColor Cyan
& $psqlPath -U postgres -h localhost -p 5432 -c "CREATE DATABASE authdb;" 2>&1
if ($LASTEXITCODE -ne 0) {
    Write-Host "Warnung: authdb konnte nicht erstellt werden (existiert möglicherweise bereits)" -ForegroundColor Yellow
}

Write-Host "Erstelle bookingdb..." -ForegroundColor Cyan
& $psqlPath -U postgres -h localhost -p 5432 -c "CREATE DATABASE bookingdb;" 2>&1
if ($LASTEXITCODE -ne 0) {
    Write-Host "Warnung: bookingdb konnte nicht erstellt werden (existiert möglicherweise bereits)" -ForegroundColor Yellow
}

Write-Host "Erstelle notificationdb..." -ForegroundColor Cyan
& $psqlPath -U postgres -h localhost -p 5432 -c "CREATE DATABASE notificationdb;" 2>&1
if ($LASTEXITCODE -ne 0) {
    Write-Host "Warnung: notificationdb konnte nicht erstellt werden (existiert möglicherweise bereits)" -ForegroundColor Yellow
}

Write-Host "`nPrüfe erstellte Datenbanken..." -ForegroundColor Green
& $psqlPath -U postgres -h localhost -p 5432 -c "\l" | Select-String -Pattern "authdb|bookingdb|notificationdb"

Write-Host "`n✅ Fertig! Datenbanken sollten jetzt erstellt sein." -ForegroundColor Green
Write-Host "Falls Fehler aufgetreten sind, führe die SQL-Befehle aus init-databases.sql manuell in pgAdmin aus." -ForegroundColor Yellow

# Lösche das Passwort aus der Umgebung
Remove-Item Env:\PGPASSWORD

