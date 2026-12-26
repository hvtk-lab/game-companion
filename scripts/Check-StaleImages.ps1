<#
.SYNOPSIS
Checks workshop/images/annotations.json against git diff in game-bridge to flag stale screenshots.

.EXAMPLE
./scripts/Check-StaleImages.ps1 -BridgeRepo "..\game-bridge" -SinceTag "v1.3.0"
#>
[CmdletBinding()]
param(
    [Parameter(Mandatory = $false)]
    [string]$BridgeRepo = "..\game-bridge",

    [Parameter(Mandatory = $true)]
    [string]$SinceTag,

    [Parameter(Mandatory = $false)]
    [string]$TargetRef = "HEAD",

    [Parameter(Mandatory = $false)]
    [string]$ManifestPath = "workshop\images\annotations.json"
)

Set-StrictMode -Version Latest
$ErrorActionPreference = "Stop"

$repoRoot = Split-Path -Parent $PSScriptRoot
$resolvedManifest = if ([System.IO.Path]::IsPathRooted($ManifestPath)) { $ManifestPath } else { Join-Path $repoRoot $ManifestPath }
$resolvedBridge = if ([System.IO.Path]::IsPathRooted($BridgeRepo)) { $BridgeRepo } else { Join-Path $repoRoot $BridgeRepo }

if (-not (Test-Path $resolvedManifest)) { throw "Manifest not found: $resolvedManifest" }
if (-not (Test-Path $resolvedBridge)) { throw "Bridge repo not found: $resolvedBridge" }

$changedFiles = @(git -C $resolvedBridge diff --name-only "$SinceTag..$TargetRef")
if ($LASTEXITCODE -ne 0) { throw "git diff failed for $SinceTag..$TargetRef in $resolvedBridge" }

$entries = Get-Content -Path $resolvedManifest -Raw -Encoding UTF8 | ConvertFrom-Json
$staleCount = 0

Write-Output "Checking $($entries.Count) screenshots against $SinceTag..$TargetRef ($($changedFiles.Count) changed files in bridge)..."
Write-Output ""

foreach ($entry in $entries) {
    $uiFiles = @()
    if ($null -ne $entry.PSObject.Properties['uiFiles']) {
        $uiFiles = @($entry.uiFiles)
    }
    $capturedAt = if ($null -ne $entry.PSObject.Properties['capturedAt']) { $entry.capturedAt } else { 'unknown' }

    $hits = @()
    foreach ($pattern in $uiFiles) {
        foreach ($cf in $changedFiles) {
            if ($cf -like "*$pattern*") {
                $hits += $cf
            }
        }
    }
    $hits = @($hits | Sort-Object -Unique)

    if ($hits.Count -gt 0) {
        $staleCount++
        Write-Output ("[STALE]  {0} (captured: {1})" -f $entry.file, $capturedAt)
        foreach ($h in $hits) {
            Write-Output ("         matched: {0}" -f $h)
        }
    } else {
        Write-Output ("[OK]     {0} (captured: {1})" -f $entry.file, $capturedAt)
    }
}

Write-Output ""
Write-Output ("Summary: {0} stale / {1} total screenshots." -f $staleCount, $entries.Count)
