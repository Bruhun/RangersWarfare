# Starts a dedicated server with the mod, waits until it is ready, then opens a client that
# joins it in Creative. Closing the client also stops the server. Run from the project folder:
#   .\test-server.ps1
# In IntelliJ, run the Gradle task runServerAndClient instead.
#
# The server allows offline logins because development clients have no Minecraft account.
# It only listens on 127.0.0.1, so nobody outside this PC can join. Don't change one without
# the other.

$ErrorActionPreference = 'Stop'
$port = 25565
$serverDir = Join-Path $PSScriptRoot 'run\test-server'
$log = Join-Path $serverDir 'logs\latest.log'
$gradle = Join-Path $PSScriptRoot 'gradlew.bat'

function Test-ServerPort {
    [bool](Get-NetTCPConnection -LocalPort $port -State Listen -ErrorAction SilentlyContinue)
}

if (Test-ServerPort) {
    Write-Host "Port $port is already in use. Close the other Minecraft server first." -ForegroundColor Red
    exit 1
}

# These settings are written again on every run. To change them, edit them here.
New-Item -ItemType Directory -Force $serverDir | Out-Null
Set-Content (Join-Path $serverDir 'server.properties') -Encoding ascii -Value @"
server-ip=127.0.0.1
server-port=$port
online-mode=false
enforce-secure-profile=false
gamemode=creative
force-gamemode=true
motd=Rangers Warfare test server
"@

# Lets TestPlayer use commands such as /gamemode and /give.
$ops = Join-Path $serverDir 'ops.json'
if (-not (Test-Path $ops)) {
    Set-Content $ops -Encoding ascii -Value '[{"uuid":"bb77495a-a740-3169-a238-69654c8bd2c1","name":"TestPlayer","level":4,"bypassesPlayerLimit":false}]'
}

Write-Host 'Starting the server...' -ForegroundColor Cyan
$start = New-Object System.Diagnostics.ProcessStartInfo
$start.FileName = $gradle
# --no-daemon: a background Gradle process started from here would inherit this script's
# output, and runServerAndClient would wait for it for hours after the game closed.
$start.Arguments = 'runTestServer --console=plain --no-daemon'
$start.WorkingDirectory = $PSScriptRoot
$start.UseShellExecute = $false
$start.RedirectStandardInput = $true
$server = [System.Diagnostics.Process]::Start($start)

$exitCode = 0
try {
    # The port check comes first, so an old log can't make the server look ready.
    $deadline = (Get-Date).AddMinutes(5)
    while (-not ((Test-ServerPort) -and (Select-String -Path $log -Pattern 'Done \(' -Quiet))) {
        if ($server.HasExited) { throw "The server stopped before it was ready. Check $log" }
        if ((Get-Date) -gt $deadline) { throw "The server wasn't ready after 5 minutes. Check $log" }
        Start-Sleep -Seconds 1
    }

    Write-Host 'The server is ready. Opening the client...' -ForegroundColor Green
    & $gradle runTestClient --console=plain --no-daemon
    $exitCode = $LASTEXITCODE
}
catch {
    Write-Host $_ -ForegroundColor Red
    $exitCode = 1
}
finally {
    if (-not $server.HasExited) {
        Write-Host 'Stopping the server and saving its world...' -ForegroundColor Cyan
        $server.StandardInput.WriteLine('stop')
        $server.StandardInput.Flush()
        if (-not $server.WaitForExit(60000)) {
            Write-Host "The server is still running. Close it before you run this again." -ForegroundColor Red
            $exitCode = 1
        }
    }
}
exit $exitCode
