param(
    [string] $Adb = 'C:\Users\micha\AppData\Local\Android\platform-tools\adb.exe',
    [string] $Serial = '',
    [string] $TransportId = ''
)

$ErrorActionPreference = 'Stop'

$package = 'com.michaelovsky.wirelessdebugtoggle'
$action = 'com.michaelovsky.wirelessdebugtoggle.SELF_TEST'

if (-not $TransportId -and -not $Serial) {
    $line = & $Adb devices -l | Select-String -Pattern '\sdevice\s.*transport_id:(\d+)' | Select-Object -First 1
    if ($line -and $line.Line -match 'transport_id:(\d+)') {
        $TransportId = $Matches[1]
    }
}
if (-not $TransportId -and -not $Serial) { throw 'No connected Android device found.' }

$target = if ($TransportId) { @('-t', $TransportId) } else { @('-s', $Serial) }

& $Adb @target logcat -c
& $Adb @target shell am broadcast -a $action -n "$package/.SelfTestReceiver"
$broadcastExit = $LASTEXITCODE
Start-Sleep -Seconds 12

$line = & $Adb devices -l | Select-String -Pattern '\sdevice\s.*transport_id:(\d+)' | Select-Object -First 1
if ($line -and $line.Line -match 'transport_id:(\d+)') {
    $TransportId = $Matches[1]
    $target = @('-t', $TransportId)
}
if (-not $TransportId -and -not $Serial) {
    throw 'Device did not reconnect after self-test.'
}

'ADB devices:'
& $Adb devices -l
'adb_wifi_enabled:'
& $Adb @target shell settings get global adb_wifi_enabled
'self-test proof:'
& $Adb @target shell run-as $package cat files/self-test-proof.txt
if ($LASTEXITCODE -ne 0) {
    throw "self-test proof read failed; broadcast exit code was $broadcastExit."
}
'self-test logcat:'
& $Adb @target logcat -d -s WDToggleSelfTest:I
