param(
    [string] $ProjectRoot = (Split-Path -Parent $PSScriptRoot),
    [string] $BuildRoot = (Join-Path $env:TEMP 'wdtoggle-build')
)

$ErrorActionPreference = 'Stop'

$tools = Join-Path $ProjectRoot 'tools'
$jdkRoot = Join-Path $tools 'jdk17'
$gradle = Join-Path $tools 'gradle-8.10.2\bin\gradle.bat'

if (-not (Test-Path -LiteralPath $gradle)) {
    New-Item -ItemType Directory -Force -Path $tools | Out-Null
    $gradleZip = Join-Path $tools 'gradle-8.10.2-bin.zip'
    if (-not (Test-Path -LiteralPath $gradleZip)) {
        Invoke-WebRequest -Uri 'https://services.gradle.org/distributions/gradle-8.10.2-bin.zip' -OutFile $gradleZip
    }
    Expand-Archive -Path $gradleZip -DestinationPath $tools -Force
}

if (-not (Test-Path -LiteralPath $jdkRoot)) {
    New-Item -ItemType Directory -Force -Path $jdkRoot | Out-Null
    $jdkZip = Join-Path $tools 'jdk17.zip'
    if (-not (Test-Path -LiteralPath $jdkZip)) {
        Invoke-WebRequest -Uri 'https://api.adoptium.net/v3/binary/latest/17/ga/windows/x64/jdk/hotspot/normal/eclipse' -OutFile $jdkZip
    }
    Expand-Archive -Path $jdkZip -DestinationPath $jdkRoot -Force
}

$jdkHome = Get-ChildItem -Path $jdkRoot -Directory -ErrorAction Stop | Select-Object -First 1 -ExpandProperty FullName
$env:JAVA_HOME = $jdkHome
$env:ANDROID_HOME = 'C:\Users\micha\AppData\Local\Android\Sdk'
$env:ANDROID_SDK_ROOT = $env:ANDROID_HOME
$env:GRADLE_USER_HOME = Join-Path $env:TEMP 'wdtoggle-gradle-home'

if (-not (Test-Path -LiteralPath (Join-Path $env:ANDROID_HOME 'platforms\android-35\android.jar'))) {
    throw "Android SDK platform android-35 is missing under $env:ANDROID_HOME. Install it with sdkmanager 'platforms;android-35' 'build-tools;35.0.0'."
}

$stage = Join-Path $BuildRoot 'src'
Remove-Item -Recurse -Force -Path $BuildRoot -ErrorAction SilentlyContinue
New-Item -ItemType Directory -Force -Path $stage | Out-Null

Copy-Item -LiteralPath (Join-Path $ProjectRoot 'settings.gradle') -Destination $stage
Copy-Item -LiteralPath (Join-Path $ProjectRoot 'build.gradle') -Destination $stage
Copy-Item -LiteralPath (Join-Path $ProjectRoot 'app') -Destination $stage -Recurse

Push-Location $stage
try {
    & $gradle --no-daemon assembleDebug
    if ($LASTEXITCODE -ne 0) {
        throw "Gradle build failed with exit code $LASTEXITCODE."
    }
} finally {
    Pop-Location
}

$builtApk = Join-Path $stage 'app\build\outputs\apk\debug\app-debug.apk'
$finalApkDir = Join-Path $ProjectRoot 'app\build\outputs\apk\debug'
New-Item -ItemType Directory -Force -Path $finalApkDir | Out-Null
Copy-Item -LiteralPath $builtApk -Destination (Join-Path $finalApkDir 'app-debug.apk') -Force
Get-Item -LiteralPath (Join-Path $finalApkDir 'app-debug.apk')
