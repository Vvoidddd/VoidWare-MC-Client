param([switch]$Strict, [switch]$SelfTest)
$ErrorActionPreference = 'Stop'
function Get-Unreviewed($Findings, $Baseline, [datetime]$Today) {
    if ($Baseline.minecraft -ne '1.21.11' -or $Today -ge [datetime]$Baseline.expires) {
        throw 'Inherited dependency review expired or targets a different Minecraft version.'
    }
    $Findings | Where-Object { "$($_.Package)|$($_.Version)|$($_.Id)" -cnotin $Baseline.matches }
}
if ($SelfTest) {
    $known = [pscustomobject]@{ Package='a:b'; Version='1'; Id='GHSA-known' }
    $changed = [pscustomobject]@{ Package='a:b'; Version='2'; Id='GHSA-known' }
    $new = [pscustomobject]@{ Package='a:b'; Version='1'; Id='GHSA-new' }
    $baseline = [pscustomobject]@{ minecraft='1.21.11'; expires='2026-12-27'; matches=@('a:b|1|GHSA-known') }
    $actual = @(Get-Unreviewed @($known, $changed, $new) $baseline ([datetime]'2026-11-27'))
    if ($actual.Count -ne 2 -or $actual[0] -ne $changed -or $actual[1] -ne $new) { throw 'Exact-match regression gate failed.' }
    $expired = $false
    try { Get-Unreviewed @($known) $baseline ([datetime]'2026-12-27') } catch { $expired = $true }
    if (-not $expired) { throw 'Expired baseline accepted.' }
    Write-Output 'Dependency gate self-test passed (known, new advisory, changed version, expiry).'
    exit 0
}
$projectRoot = Split-Path -Parent $PSScriptRoot
$inventory = Join-Path $projectRoot 'build/reports/security/dependencies.json'
if (-not (Test-Path -LiteralPath $inventory)) { throw 'Run gradlew dependencyInventory first.' }
$request = Get-Content -LiteralPath $inventory -Raw
$response = Invoke-RestMethod -Method Post -Uri 'https://api.osv.dev/v1/querybatch' -ContentType 'application/json' -Body $request
$report = Join-Path $projectRoot 'build/reports/security/osv-results.json'
$response | ConvertTo-Json -Depth 30 | Set-Content -LiteralPath $report -Encoding utf8
$queries = ($request | ConvertFrom-Json).queries
if ($queries.Count -eq 0) { throw 'Empty dependency inventory.' }
if ($null -eq $response.results -or $response.results.Count -ne $queries.Count) { throw 'Incomplete OSV response.' }
$findings = @()
for ($index = 0; $index -lt $response.results.Count; $index++) {
    foreach ($vulnerability in $response.results[$index].vulns) {
        $findings += [pscustomobject]@{ Package=$queries[$index].package.name; Version=$queries[$index].version; Id=$vulnerability.id }
    }
}
Write-Output "OSV queried $($queries.Count) resolved Maven coordinates; $($findings.Count) matches. Report: $report"
if ($findings.Count -gt 0) { $findings | Format-Table }
if ($Strict -and $findings.Count -gt 0) { exit 1 }
$baseline = Get-Content (Join-Path $PSScriptRoot 'inherited-advisories.json') -Raw | ConvertFrom-Json
$unreviewed = @(Get-Unreviewed $findings $baseline ([datetime]::UtcNow))
$summary = "OSV: $($findings.Count) findings; $($unreviewed.Count) unreviewed. Inherited Minecraft findings remain unresolved; see SECURITY-DEPENDENCIES.md. Review expires $($baseline.expires)."
Write-Output $summary
if ($env:GITHUB_STEP_SUMMARY) { Add-Content -LiteralPath $env:GITHUB_STEP_SUMMARY -Value $summary }
if ($unreviewed.Count -gt 0) { $unreviewed | Format-Table; exit 1 }
if ($findings.Count -gt 0) { Write-Warning 'Known inherited vulnerabilities remain. Passing the regression gate is not a clean security scan. Use -Strict for release assessment.' }
