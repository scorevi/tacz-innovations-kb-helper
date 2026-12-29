param(
    [switch]$NoPush
)

$ErrorActionPreference = 'Stop'
$repoRoot = Split-Path -Parent $MyInvocation.MyCommand.Path
Set-Location -LiteralPath $repoRoot

function Invoke-Git {
    param([string[]]$GitArgs)
    $prev = $ErrorActionPreference
    $ErrorActionPreference = 'Continue'
    try { $out = & git @GitArgs 2>&1 } finally { $ErrorActionPreference = $prev }
    if ($LASTEXITCODE -ne 0) {
        $text = ($out | ForEach-Object { [string]$_ }) -join "`n"
        throw ("git " + ($GitArgs -join ' ') + " failed: " + $text.Trim())
    }
    return (($out | ForEach-Object { [string]$_ }) -join "`n").Trim()
}

function Test-Git {
    param([string[]]$GitArgs)
    $prev = $ErrorActionPreference
    $ErrorActionPreference = 'Continue'
    try { & git @GitArgs *> $null } finally { $ErrorActionPreference = $prev }
    return ($LASTEXITCODE -eq 0)
}

$modVersion = ''
if (Test-Path -LiteralPath (Join-Path $repoRoot 'gradle.properties')) {
    foreach ($line in Get-Content -LiteralPath (Join-Path $repoRoot 'gradle.properties')) {
        if ($line -match '^\s*mod_version\s*=\s*(.+?)\s*$') {
            $modVersion = $Matches[1].Trim()
            break
        }
    }
}
if (-not $modVersion) { throw 'publish-version: mod_version not found in gradle.properties' }

$targetBranch = "v$modVersion"
$origBranch = Invoke-Git @('rev-parse', '--abbrev-ref', 'HEAD')
if (-not $origBranch -or $origBranch -eq 'HEAD') {
    throw "publish-version: detached HEAD; check out a branch before publishing $targetBranch"
}

$dirty = @(Invoke-Git @('status', '--porcelain', '--untracked-files=no') -split "`n" | Where-Object { $_ -and $_.Trim() })
$workingBranch = $origBranch

if ($dirty.Count -gt 0) {
    if ($origBranch -ne $targetBranch) {
        Invoke-Git @('checkout', '-B', $targetBranch) | Out-Null
        $workingBranch = $targetBranch
    }
    Invoke-Git @('add', '-u') | Out-Null
    Invoke-Git @('commit', '-m', "chore: update to $targetBranch") | Out-Null
} elseif ($origBranch -ne $targetBranch) {
    if (Test-Git @('show-ref', '--verify', '--quiet', "refs/heads/$targetBranch")) {
        Invoke-Git @('checkout', $targetBranch) | Out-Null
        $workingBranch = $targetBranch
        if (-not (Test-Git @('merge', '--ff-only', $origBranch))) {
            throw "publish-version: cannot fast-forward $targetBranch to $origBranch"
        }
    } else {
        Invoke-Git @('checkout', '-b', $targetBranch) | Out-Null
        $workingBranch = $targetBranch
    }
}

if ($NoPush) {
    Write-Host "publish-version: prepared branch $workingBranch locally (no push)"
    exit 0
}

Invoke-Git @('push', '-u', 'origin', $workingBranch) | Out-Null
Write-Host "publish-version: pushed branch $workingBranch"

if ($workingBranch -ne 'master') {
    Invoke-Git @('checkout', 'master') | Out-Null
    if (-not (Test-Git @('merge', '--ff-only', $workingBranch))) {
        Invoke-Git @('merge', '--no-edit', $workingBranch) | Out-Null
    }
    Invoke-Git @('push', 'origin', 'master') | Out-Null
    Write-Host 'publish-version: updated and pushed master'
}

if ($origBranch -ne 'master' -and $origBranch -ne $workingBranch) {
    try { Invoke-Git @('checkout', $origBranch) | Out-Null } catch { }
}
