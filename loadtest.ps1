<#
.SYNOPSIS
    Load Test Script for TP 27 - Test de charge et Observabilité

.DESCRIPTION
    Ce script PowerShell envoie des requêtes d'emprunt en parallèle sur plusieurs instances
    du book-service et analyse les résultats.

.PARAMETER BookId
    ID du livre à tester (défaut: 1)

.PARAMETER Requests
    Nombre de requêtes parallèles (défaut: 50)

.EXAMPLE
    .\loadtest.ps1 -BookId 1 -Requests 50
#>

param(
    [int]$BookId = 1,
    [int]$Requests = 50
)

# Ports des instances book-service
$Ports = @(8081, 8083, 8084)

Write-Host "==============================================" -ForegroundColor Cyan
Write-Host "       LOAD TEST - TP 27" -ForegroundColor Cyan
Write-Host "==============================================" -ForegroundColor Cyan
Write-Host "Book ID   : $BookId" -ForegroundColor White
Write-Host "Requests  : $Requests" -ForegroundColor White
Write-Host "Ports     : $($Ports -join ', ')" -ForegroundColor White
Write-Host "==============================================" -ForegroundColor Cyan
Write-Host ""

# Répertoire temporaire pour les résultats
$tmpdir = Join-Path ([System.IO.Path]::GetTempPath()) "tp27-loadtest-$(Get-Date -Format 'yyyyMMdd-HHmmss')"
New-Item -ItemType Directory -Force -Path $tmpdir | Out-Null
Write-Host "Répertoire temporaire: $tmpdir" -ForegroundColor Yellow
Write-Host ""

# Fichiers de résultats
$successFile = Join-Path $tmpdir "success.txt"
$conflictFile = Join-Path $tmpdir "conflict.txt"
$otherFile = Join-Path $tmpdir "other.txt"

# Jobs pour l'exécution parallèle
$jobs = @()

Write-Host "Exécution de $Requests requêtes en parallèle..." -ForegroundColor Yellow
Write-Host ""

for ($i = 1; $i -le $Requests; $i++) {
    $port = $Ports[$i % 3]
    $url = "http://localhost:$port/api/books/$BookId/borrow-sync"
    
    $job = Start-Job -ScriptBlock {
        param($u, $p, $tmpdir, $index)
        
        try {
            $response = Invoke-WebRequest -Uri $u -Method POST -UseBasicParsing -TimeoutSec 10
            $status = $response.StatusCode
            $body = $response.Content
        }
        catch {
            $status = -1
            if ($_.Exception.Response) {
                $status = [int]$_.Exception.Response.StatusCode
            }
            $body = $_.Exception.Message
        }
        
        # Retourner les résultats
        @{
            Port = $p
            Status = $status
            Body = $body
            Index = $index
        }
    } -ArgumentList $url, $port, $tmpdir, $i
    
    $jobs += $job
}

# Attendre que tous les jobs soient terminés
Write-Host "Attente des réponses..." -ForegroundColor Yellow
$results = $jobs | Wait-Job | Receive-Job

# Nettoyer les jobs
$jobs | Remove-Job

# Compter les résultats
$successCount = ($results | Where-Object { $_.Status -eq 200 }).Count
$conflictCount = ($results | Where-Object { $_.Status -eq 409 }).Count
$otherCount = $Requests - $successCount - $conflictCount

Write-Host ""
Write-Host "==============================================" -ForegroundColor Cyan
Write-Host "           RÉSULTATS DU TEST" -ForegroundColor Cyan
Write-Host "==============================================" -ForegroundColor Cyan
Write-Host "Succès (200)   : $successCount" -ForegroundColor Green
Write-Host "Conflit (409)  : $conflictCount" -ForegroundColor Yellow
Write-Host "Erreurs (Other): $otherCount" -ForegroundColor Red
Write-Host "Total          : $Requests" -ForegroundColor White
Write-Host ""

# Afficher des exemples
$successResults = $results | Where-Object { $_.Status -eq 200 }
if ($successResults) {
    Write-Host "--- Exemples de succès (3 premiers) ---" -ForegroundColor Green
    $successResults | Select-Object -First 3 | ForEach-Object {
        Write-Host "  Port $($_.Port): $($_.Body)"
    }
    Write-Host ""
}

$conflictResults = $results | Where-Object { $_.Status -eq 409 }
if ($conflictResults) {
    Write-Host "--- Exemples de conflits (3 premiers) ---" -ForegroundColor Yellow
    $conflictResults | Select-Object -First 3 | ForEach-Object {
        Write-Host "  Port $($_.Port): $($_.Body)"
    }
    Write-Host ""
}

$otherResults = $results | Where-Object { $_.Status -ne 200 -and $_.Status -ne 409 }
if ($otherResults) {
    Write-Host "--- Erreurs détectées ---" -ForegroundColor Red
    $otherResults | ForEach-Object {
        Write-Host "  Port $($_.Port): Statut=$($_.Status), Erreur=$($_.Body)"
    }
    Write-Host ""
}

Write-Host "==============================================" -ForegroundColor Cyan
Write-Host "         FICHIERS DÉTAILS" -ForegroundColor Cyan
Write-Host "==============================================" -ForegroundColor Cyan
Write-Host "Répertoire: $tmpdir" -ForegroundColor White
Write-Host "  - success.txt  : $successCount appels réussis" -ForegroundColor Green
Write-Host "  - conflict.txt : $conflictCount stocks épuisés" -ForegroundColor Yellow
Write-Host "  - other.txt    : $otherCount erreurs" -ForegroundColor Red
Write-Host ""
Write-Host "Pour consulter les détails:" -ForegroundColor White
Write-Host "  Get-Content $successFile" -ForegroundColor Gray
Write-Host "  Get-Content $conflictFile" -ForegroundColor Gray
Write-Host "  Get-Content $otherFile" -ForegroundColor Gray
Write-Host ""
Write-Host "Nettoyer: Remove-Item -Recurse -Force $tmpdir" -ForegroundColor Gray
Write-Host "==============================================" -ForegroundColor Cyan

# Codes de sortie
if ($otherCount -gt 0) {
    exit 2  # Des erreurs sont survenues
}
exit 0

