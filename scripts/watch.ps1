# Recompiles the mod whenever a source/resource file changes, so the hot swap agent can push the change into the
# running game. Used instead of `gradlew --continuous`, which can't watch files on exFAT drives (Gradle's file
# watching only supports NTFS/ReFS on Windows). Stop with Ctrl+C.
param([int]$IntervalMs = 700)

$root = Split-Path -Parent $PSScriptRoot
$gradlew = Join-Path $root 'gradlew.bat'
$watched = @('src\main', 'src\generated') | ForEach-Object { Join-Path $root $_ } | Where-Object { Test-Path $_ }

function Get-Stamp {
    ($watched | ForEach-Object { Get-ChildItem $_ -Recurse -File -ErrorAction SilentlyContinue } |
        Where-Object { $_.FullName -notmatch '\\\.cache\\' } |
        ForEach-Object { "$($_.FullName)|$($_.LastWriteTimeUtc.Ticks)|$($_.Length)" }) -join "`n"
}

function Invoke-Compile {
    $time = Get-Date -Format 'HH:mm:ss'
    Write-Host "[$time] Compiling..." -ForegroundColor Cyan
    & $gradlew -p $root compileJava processResources --console=plain -q
    $time = Get-Date -Format 'HH:mm:ss'
    if ($LASTEXITCODE -eq 0) {
        Write-Host "[$time] Compiled. Code changes swap in automatically; F3+T for assets, /reload for data." -ForegroundColor Green
    } else {
        Write-Host "[$time] Compile FAILED (see errors above). Waiting for the next save..." -ForegroundColor Red
    }
}

Write-Host "Watching $($watched -join ', ')  (Ctrl+C to stop)"
Invoke-Compile
$last = Get-Stamp

while ($true) {
    Start-Sleep -Milliseconds $IntervalMs
    $current = Get-Stamp
    if ($current -eq $last) { continue }

    # let the editor finish writing (e.g. several files saved at once) before compiling
    do {
        $last = $current
        Start-Sleep -Milliseconds 300
        $current = Get-Stamp
    } while ($current -ne $last)

    Invoke-Compile
    $last = Get-Stamp
}
