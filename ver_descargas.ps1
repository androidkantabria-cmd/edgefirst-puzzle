# Consulta el contador real de descargas desde GitHub Releases
$headers = @{ "User-Agent" = "EdgeFirstPuzzle-Stats/1.0" }
$releases = Invoke-RestMethod -Uri "https://api.github.com/repos/androidkantabria-cmd/edgefirst-puzzle/releases" -Headers $headers

$totalApk = 0
$totalDesktop = 0

Write-Host "`n=== CONTADOR DE DESCARGAS - EDGEFIRST PUZZLE ===" -ForegroundColor Yellow
foreach ($rel in $releases) {
    Write-Host "`nRelease: $($rel.tag_name) ($($rel.name))" -ForegroundColor Cyan
    foreach ($asset in $rel.assets) {
        Write-Host ("  - {0,-28} {1,6} descargas" -f $asset.name, $asset.download_count)
        if ($asset.name -like "*.apk") { $totalApk += $asset.download_count }
        if ($asset.name -like "*.jar" -or $asset.name -like "*.msi" -or $asset.name -like "*.dmg") {
            $totalDesktop += $asset.download_count
        }
    }
}

$total = $totalApk + $totalDesktop
Write-Host "`n--------------------------------------------" -ForegroundColor DarkGray
Write-Host "Total descargas APK (Android): $totalApk" -ForegroundColor Green
Write-Host "Total descargas PC (.JAR):     $totalDesktop" -ForegroundColor Green
Write-Host "TOTAL DESCARGAS:               $total" -ForegroundColor White
Write-Host "============================================`n" -ForegroundColor Yellow
