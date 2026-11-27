$ErrorActionPreference = 'Stop'
$projectRoot = Split-Path -Parent $PSScriptRoot
$inventory = Join-Path $projectRoot 'build/reports/security/dependencies.json'
if (-not (Test-Path -LiteralPath $inventory)) { throw 'Run gradlew dependencyInventory first.' }
$request = Get-Content -LiteralPath $inventory -Raw
$response = Invoke-RestMethod -Method Post -Uri 'https://api.osv.dev/v1/querybatch' -ContentType 'application/json' -Body $request
$report = Join-Path $projectRoot 'build/reports/security/osv-results.json'
$response | ConvertTo-Json -Depth 30 | Set-Content -LiteralPath $report -Encoding utf8
$queries = ($request | ConvertFrom-Json).queries
$findings = @()
for ($index = 0; $index -lt $response.results.Count; $index++) {
    foreach ($vulnerability in $response.results[$index].vulns) {
        $findings += [pscustomobject]@{ Package=$queries[$index].package.name; Version=$queries[$index].version; Id=$vulnerability.id }
    }
}
Write-Output "OSV queried $($queries.Count) resolved Maven coordinates; $($findings.Count) matches. Report: $report"
if ($findings.Count -gt 0) { $findings | Format-Table; exit 1 }
