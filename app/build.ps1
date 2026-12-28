param([string]$Tools = "$env:TEMP\Satyavan-USB", [switch]$Legacy)
$ErrorActionPreference = "Stop"
$env:JAVA_HOME = "$Tools\jdk-17.0.21.1+2"
$env:Path = "$env:JAVA_HOME\bin;$Tools\android-14;$env:Path"
$platform = if ($Legacy) { "android-5.1.1" } else { "android-33-ext5" }
$minApi = if ($Legacy) { 22 } else { 29 }
$manifest = if ($Legacy) { "app/AndroidManifest.xml" } else { "lenovo/AndroidManifest.xml" }
$jar = "$Tools\$platform\android.jar"
function Invoke-BuildTool {
    $program, $options = $args
    & $program @options
    if ($LASTEXITCODE) { throw "$program failed" }
}
Push-Location (Split-Path $PSScriptRoot)
try {
    $out = New-Item -ItemType Directory -Path "app/build/$([guid]::NewGuid())" -Force
    $classes = New-Item -ItemType Directory "$out/classes"
    $sources = @(Get-Item app/Shell.java) + @(Get-ChildItem modules -Recurse -Filter *.java)
    if (!$Legacy) { $sources += @(Get-ChildItem lenovo/src -Recurse -Filter *.java) }
    $bridgeKey = Join-Path (Get-Location) "private-backup/bridge/debug.keystore"
    Invoke-BuildTool javac -encoding UTF-8 --release 8 -classpath $jar -d $classes @($sources.FullName)
    Invoke-BuildTool jar cf "$out/code.jar" -C $classes .
    Invoke-BuildTool java -cp "$Tools/android-14/lib/d8.jar" com.android.tools.r8.D8 --min-api $minApi --lib $jar --output $out "$out/code.jar"
    Invoke-BuildTool aapt package -M $manifest -I $jar -F "$out/base.apk"
    Push-Location $out
    try {
        Invoke-BuildTool aapt add base.apk classes.dex
        Invoke-BuildTool zipalign -f 4 base.apk aligned.apk
        $key = if ($Legacy) { "$Tools/prototype.jks" } else { $bridgeKey }
        if (!(Test-Path $key)) {
            New-Item -Force -ItemType Directory (Split-Path $key) | Out-Null
            Invoke-BuildTool keytool -genkeypair -alias prototype -keystore $key -storepass android -keypass android -dname CN=Prototype -keyalg RSA -validity 3650
        }
        $signer = "$Tools/android-14/lib/apksigner.jar"
        Invoke-BuildTool java -jar $signer sign --ks $key --ks-pass pass:android --out satyavan.apk aligned.apk
        Invoke-BuildTool java -jar $signer verify --verbose satyavan.apk
        Invoke-BuildTool aapt dump badging satyavan.apk
        Write-Output "$out\satyavan.apk"
    } finally { Pop-Location }
} finally { Pop-Location }
