# ========================================
# Test PowerShell - Système de Réservation
# ========================================

Write-Host "========================================" -ForegroundColor Cyan
Write-Host "Tests REST API - PowerShell" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""

# Test 1: Vérifier disponibilité
Write-Host "[1/6] Test disponibilité salle 1..." -ForegroundColor Yellow
try {
    $result = Invoke-RestMethod -Uri "http://localhost:8081/api/salles/disponible?id=1&date=2026-01-25&debut=14:00&fin=15:00" -Method GET
    Write-Host "Résultat: $result" -ForegroundColor Green
} catch {
    Write-Host "Erreur: $_" -ForegroundColor Red
}
Write-Host ""

Start-Sleep -Seconds 1

# Test 2: Créer une réservation
Write-Host "[2/6] Créer une nouvelle réservation..." -ForegroundColor Yellow
$reservation = @{
    utilisateur = "testuser"
    salleId = 1
    date = "2026-01-25"
    heureDebut = "14:00"
    heureFin = "15:00"
} | ConvertTo-Json

try {
    $result = Invoke-RestMethod -Uri "http://localhost:8081/api/reservations" -Method POST -Body $reservation -ContentType "application/json"
    Write-Host "Réservation créée avec succès!" -ForegroundColor Green
} catch {
    Write-Host "Erreur: $($_.Exception.Message)" -ForegroundColor Red
}
Write-Host ""

Start-Sleep -Seconds 1

# Test 3: Vérifier à nouveau la disponibilité (devrait être false maintenant)
Write-Host "[3/6] Vérifier disponibilité après réservation..." -ForegroundColor Yellow
try {
    $result = Invoke-RestMethod -Uri "http://localhost:8081/api/salles/disponible?id=1&date=2026-01-25&debut=14:00&fin=15:00" -Method GET
    Write-Host "Résultat: $result (devrait être False)" -ForegroundColor Green
} catch {
    Write-Host "Erreur: $_" -ForegroundColor Red
}
Write-Host ""

Start-Sleep -Seconds 1

# Test 4: Lister les réservations d'Alice
Write-Host "[4/6] Lister les réservations d'Alice..." -ForegroundColor Yellow
try {
    $reservations = Invoke-RestMethod -Uri "http://localhost:8081/api/reservations/user/alice" -Method GET
    Write-Host "Nombre de réservations: $($reservations.Count)" -ForegroundColor Green
    $reservations | Format-Table -AutoSize
} catch {
    Write-Host "Erreur: $_" -ForegroundColor Red
}
Write-Host ""

Start-Sleep -Seconds 1

# Test 5: Tester un conflit (devrait échouer)
Write-Host "[5/6] Tester réservation en conflit..." -ForegroundColor Yellow
$conflictReservation = @{
    utilisateur = "bob"
    salleId = 1
    date = "2026-01-25"
    heureDebut = "14:30"
    heureFin = "15:30"
} | ConvertTo-Json

try {
    $result = Invoke-RestMethod -Uri "http://localhost:8081/api/reservations" -Method POST -Body $conflictReservation -ContentType "application/json"
    Write-Host "Réservation créée (inattendu!)" -ForegroundColor Red
} catch {
    if ($_.Exception.Response.StatusCode -eq 409) {
        Write-Host "Conflit détecté correctement! (409 Conflict)" -ForegroundColor Green
    } else {
        Write-Host "Erreur: $($_.Exception.Message)" -ForegroundColor Red
    }
}
Write-Host ""

Start-Sleep -Seconds 1

# Test 6: Vérifier le WSDL SOAP
Write-Host "[6/6] Vérifier service SOAP..." -ForegroundColor Yellow
try {
    $wsdl = Invoke-WebRequest -Uri "http://localhost:8080/soap/reservation?wsdl" -Method GET
    if ($wsdl.Content -like "*wsdl:definitions*") {
        Write-Host "Service SOAP disponible!" -ForegroundColor Green
    } else {
        Write-Host "Service SOAP non trouvé" -ForegroundColor Red
    }
} catch {
    Write-Host "Erreur: Service SOAP non disponible" -ForegroundColor Red
}
Write-Host ""

Write-Host "========================================" -ForegroundColor Cyan
Write-Host "Tests terminés!" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""
Write-Host "Pour voir le guide complet: cat TESTING_GUIDE.md" -ForegroundColor Yellow
