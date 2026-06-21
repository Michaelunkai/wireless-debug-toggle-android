param(
    [string] $ProjectRoot = (Split-Path -Parent $PSScriptRoot),
    [string] $Adb = 'C:\Users\micha\AppData\Local\Android\platform-tools\adb.exe',
    [string] $Serial = '',
    [string] $TransportId = ''
)

$ErrorActionPreference = 'Stop'

$package = 'com.michaelovsky.wirelessdebugtoggle'
$apk = Join-Path $ProjectRoot 'app\build\outputs\apk\debug\app-debug.apk'

if (-not (Test-Path -LiteralPath $apk)) {
    throw "APK not found: $apk"
}

if (-not $TransportId -and -not $Serial) {
    $line = & $Adb devices -l | Select-String -Pattern '\sdevice\s.*transport_id:(\d+)' | Select-Object -First 1
    if ($line -and $line.Line -match 'transport_id:(\d+)') {
        $TransportId = $Matches[1]
    }
}
if (-not $TransportId -and -not $Serial) {
    throw 'No connected Android device found.'
}

$target = if ($TransportId) { @('-t', $TransportId) } else { @('-s', $Serial) }

& $Adb @target install -r $apk
if ($LASTEXITCODE -ne 0) { throw "adb install failed with exit code $LASTEXITCODE." }

& $Adb @target shell pm grant $package android.permission.WRITE_SECURE_SETTINGS
if ($LASTEXITCODE -ne 0) { throw "permission grant failed with exit code $LASTEXITCODE." }

& $Adb @target shell dumpsys package $package | Select-String -Pattern 'versionName|WRITE_SECURE_SETTINGS|granted=true' -Context 0,1
& $Adb @target shell am start -n "$package/.MainActivity"
