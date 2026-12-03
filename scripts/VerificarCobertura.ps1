param([double]$Minimo = 80)
$ErrorActionPreference = 'Stop'
$root = Split-Path -Parent $PSScriptRoot
$coverage = Join-Path $root 'app\build\reports\coverage'
if (!(Test-Path $coverage)) { throw 'No hay reporte de cobertura. Ejecuta createDebugUnitTestCoverageReport.' }
# Solo informe de pruebas unitarias de debug, no el de instrumentadas ni un paquete individual.
$xmls = Get-ChildItem $coverage -Recurse -File -Filter '*.xml' | Where-Object { $_.FullName -match '(?i)debug' -and $_.FullName -notmatch '(?i)androidTest|connected' }
$totals = @{}
foreach ($file in ($xmls | Sort-Object LastWriteTime -Descending)) {
    [xml]$report = Get-Content $file.FullName -Raw
    if ($report.DocumentElement.Name -ne 'report') { continue }
    foreach ($type in @('INSTRUCTION','LINE','BRANCH')) {
        $counter = $report.SelectSingleNode("/report/counter[@type='$type']")
        if ($counter) {
            $missed = [long]$counter.missed; $covered = [long]$counter.covered
            if (($missed + $covered) -gt 0) { $totals[$type] = 100.0 * $covered / ($missed + $covered) }
        }
    }
    if ($totals.ContainsKey('LINE') -and $totals.ContainsKey('INSTRUCTION')) { Write-Host "Reporte: $($file.FullName)"; break }
    $totals = @{}
}
# Algunas versiones de AGP generan solamente HTML. Leer el TOTAL, no un paquete.
if (!$totals.ContainsKey('LINE')) {
    $htmls = Get-ChildItem $coverage -Recurse -File -Filter 'index.html' | Where-Object { $_.FullName -match '(?i)debug' -and $_.FullName -notmatch '(?i)androidTest|connected' }
    foreach ($file in ($htmls | Sort-Object LastWriteTime -Descending)) {
        $html = Get-Content $file.FullName -Raw
        if ($html -notmatch 'class="el_package"') { continue }
        $footer = [regex]::Match($html,'(?is)<tfoot>\s*<tr>(.*?)</tr>\s*</tfoot>')
        if (!$footer.Success) { continue }
        $cells = @([regex]::Matches($footer.Groups[1].Value,'(?is)<td\b[^>]*>(.*?)</td>') | ForEach-Object { [Net.WebUtility]::HtmlDecode(($_.Groups[1].Value -replace '<[^>]+>','')).Trim() })
        if ($cells.Count -lt 13 -or $cells[0] -ne 'Total') { continue }
        $m = [regex]::Match($cells[1],'^([0-9,.\s]+)\s+of\s+([0-9,.\s]+)$')
        if (!$m.Success) { continue }
        $missed = [long]($m.Groups[1].Value -replace '\D',''); $all = [long]($m.Groups[2].Value -replace '\D','')
        $lineMissed = [long]($cells[7] -replace '\D',''); $lineAll = [long]($cells[8] -replace '\D','')
        if ($all -eq 0 -or $lineAll -eq 0) { continue }
        $totals['INSTRUCTION'] = 100.0 * ($all - $missed) / $all
        $totals['LINE'] = 100.0 * ($lineAll - $lineMissed) / $lineAll
        Write-Host "Reporte: $($file.FullName)"; break
    }
}
if (!$totals.ContainsKey('LINE') -or !$totals.ContainsKey('INSTRUCTION')) { throw 'No se pudo leer el total real del informe JaCoCo. No se certifica cobertura.' }
foreach ($type in @('INSTRUCTION','LINE','BRANCH')) { if ($totals.ContainsKey($type)) { Write-Host ('{0}: {1:N2}%' -f $type,$totals[$type]) } }
if ($totals['LINE'] -lt $Minimo -or $totals['INSTRUCTION'] -lt $Minimo) {
    Write-Error "Cobertura insuficiente: se exige $Minimo% de líneas e instrucciones de toda la app."
    exit 1
}
Write-Host 'UMBRAL SUPERADO con datos reales de JaCoCo.' -ForegroundColor Green
