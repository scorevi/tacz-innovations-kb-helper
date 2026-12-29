param(
    [switch]$NoPush
)

$ErrorActionPreference = 'Stop'
$repoRoot = Split-Path -Parent $MyInvocation.MyCommand.Path
Set-Location -LiteralPath $repoRoot

function Invoke-Git {
    param([string[]]$GitArgs)
    $out = & git @GitArgs 2>&1
    if ($LASTEXITCODE -ne 0) {
        throw ("git " + ($GitArgs -join ' ') + " failed: " + (($out | Out-String).Trim()))
    }
    return (($out | Out-String).Trim())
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

$dirty = @(& git status --porcelain --untracked-files=no | Where-Object { $_ -and $_.Trim() })
$workingBranch = $origBranch

if ($dirty.Count -gt 0) {
    if ($origBranch -ne $targetBranch) {
        Invoke-Git @('checkout', '-B', $targetBranch) | Out-Null
        $workingBranch = $targetBranch
    }
    Invoke-Git @('add', '-u') | Out-Null
    Invoke-Git @('commit', '-m', "chore: update to $targetBranch") | Out-Null
} elseif ($origBranch -ne $targetBranch) {
    & git show-ref --verify --quiet "refs/heads/$targetBranch"
    $branchExists = ($LASTEXITCODE -eq 0)
    if ($branchExists) {
        Invoke-Git @('checkout', $targetBranch) | Out-Null
        $workingBranch = $targetBranch
        & git merge --ff-only $origBranch 2>&1 | Out-Null
        if ($LASTEXITCODE -ne 0) {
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
    & git merge --ff-only $workingBranch 2>&1 | Out-Null
    if ($LASTEXITCODE -ne 0) {
        & git merge --no-edit $workingBranch 2>&1 | Out-Null
        if ($LASTEXITCODE -ne 0) {
            throw "publish-version: $workingBranch was pushed, but merging into master failed"
        }
    }
    Invoke-Git @('push', 'origin', 'master') | Out-Null
    Write-Host 'publish-version: updated and pushed master'
}

if ($origBranch -ne 'master' -and $origBranch -ne $workingBranch) {
    try {
        & git checkout $origBranch 2>&1 | Out-Null
    } catch { }
}
